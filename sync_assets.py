import os
import shutil
import filecmp
import subprocess
import stat

REPO_URL = "https://github.com/dariusepure/car-specs-dataset.git"
TEMP_REPO_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), ".tmp_car_dataset_repo")
ASSETS_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "app", "src", "main", "assets")

ALLOWED_TOP_FOLDERS = ["data", "logos"]
ALLOWED_TOP_FILES = ["manifest.json", "index.json"]

def remove_readonly(func, path, exc_info):
    try:
        os.chmod(path, stat.S_IWRITE)
        func(path)
    except Exception:
        pass

def sync_repo():
    print("=" * 60)
    print("🚗 Auto Analytics Dataset Sync Tool")
    print("=" * 60)

    # Step 1: Clone or Pull latest dataset repo
    if os.path.exists(TEMP_REPO_DIR):
        print(f"Fetching latest dataset changes from GitHub ({REPO_URL})...")
        try:
            subprocess.run(["git", "-C", TEMP_REPO_DIR, "pull"], check=True)
        except Exception as e:
            print(f"Git pull failed: {e}. Re-cloning...")
            shutil.rmtree(TEMP_REPO_DIR, onerror=remove_readonly)
            subprocess.run(["git", "clone", REPO_URL, TEMP_REPO_DIR], check=True)
    else:
        print(f"Cloning dataset repository ({REPO_URL})...")
        subprocess.run(["git", "clone", REPO_URL, TEMP_REPO_DIR], check=True)

    if not os.path.exists(ASSETS_DIR):
        os.makedirs(ASSETS_DIR)

    # Step 2: Clean up stray folders in assets (e.g. legacy 'brands' or 'engines' folders)
    for item in os.listdir(ASSETS_DIR):
        item_path = os.path.join(ASSETS_DIR, item)
        if os.path.isdir(item_path):
            if item not in ALLOWED_TOP_FOLDERS:
                shutil.rmtree(item_path, onerror=remove_readonly)
                print(f"  [-] Removed legacy folder: {item}")
        elif os.path.isfile(item_path):
            if item not in ALLOWED_TOP_FILES:
                os.remove(item_path)
                print(f"  [-] Removed legacy file: {item}")

    updated_count = 0
    added_count = 0
    unchanged_count = 0

    # Step 3: Copy / Sync allowed items from repo_clone to assets/
    for folder in ALLOWED_TOP_FOLDERS:
        src_folder = os.path.join(TEMP_REPO_DIR, folder)
        dst_folder = os.path.join(ASSETS_DIR, folder)

        if not os.path.exists(src_folder):
            continue

        for root, dirs, files in os.walk(src_folder):
            rel_dir = os.path.relpath(root, src_folder)
            target_dir = dst_folder if rel_dir == "." else os.path.join(dst_folder, rel_dir)

            if not os.path.exists(target_dir):
                os.makedirs(target_dir)

            for filename in files:
                src_file = os.path.join(root, filename)
                dst_file = os.path.join(target_dir, filename)

                if not os.path.exists(dst_file):
                    shutil.copy2(src_file, dst_file)
                    print(f"  [+] Added:   {os.path.relpath(dst_file, ASSETS_DIR)}")
                    added_count += 1
                else:
                    if not filecmp.cmp(src_file, dst_file, shallow=False):
                        shutil.copy2(src_file, dst_file)
                        print(f"  [*] Updated: {os.path.relpath(dst_file, ASSETS_DIR)}")
                        updated_count += 1
                    else:
                        unchanged_count += 1

            # Clean up local subdirectories in assets/data that do not exist in repo
            if os.path.exists(target_dir):
                for local_item in os.listdir(target_dir):
                    local_item_path = os.path.join(target_dir, local_item)
                    remote_item_path = os.path.join(root, local_item)
                    if not os.path.exists(remote_item_path):
                        if os.path.isdir(local_item_path):
                            shutil.rmtree(local_item_path, onerror=remove_readonly)
                        else:
                            os.remove(local_item_path)
                        print(f"  [-] Purged extra local item: {os.path.relpath(local_item_path, ASSETS_DIR)}")

    # Step 4: Copy manifest.json and index.json
    for meta_file in ALLOWED_TOP_FILES:
        src_meta = os.path.join(TEMP_REPO_DIR, meta_file)
        dst_meta = os.path.join(ASSETS_DIR, meta_file)
        if os.path.exists(src_meta):
            if not os.path.exists(dst_meta) or not filecmp.cmp(src_meta, dst_meta, shallow=False):
                shutil.copy2(src_meta, dst_meta)
                print(f"  [*] Synced:  {meta_file}")
                updated_count += 1
            else:
                unchanged_count += 1

    # Step 5: Clean up temp clone directory
    if os.path.exists(TEMP_REPO_DIR):
        try:
            shutil.rmtree(TEMP_REPO_DIR, onerror=remove_readonly)
            print("  [-] Cleaned temporary directory (.tmp_car_dataset_repo)")
        except Exception:
            pass

    print("-" * 60)
    print(f"Sync Complete! Added: {added_count} | Updated: {updated_count} | Unchanged: {unchanged_count}")
    print("=" * 60)

if __name__ == "__main__":
    sync_repo()
