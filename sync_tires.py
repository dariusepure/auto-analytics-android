import argparse
import filecmp
import os
import shutil
import stat
import subprocess

REPO_URL = "https://github.com/dariusepure/car-tires-dataset.git"
BASE_DIR = os.path.dirname(os.path.abspath(__file__))
TEMP_REPO_DIR = os.path.join(BASE_DIR, ".tmp_tires_dataset_repo")
TIRES_DIR = os.path.join(BASE_DIR, "app", "src", "main", "assets", "tires")

ALLOWED_TOP_FOLDERS = ["data", "logos"]
ALLOWED_TOP_FILES = ["manifest.json", "index.json"]


def remove_readonly(func, path, exc_info):
    try:
        os.chmod(path, stat.S_IWRITE)
        func(path)
    except Exception:
        pass


def fetch_repo() -> None:
    if os.path.exists(TEMP_REPO_DIR):
        print(f"Fetching latest tire dataset changes from GitHub ({REPO_URL})...")
        try:
            subprocess.run(["git", "-C", TEMP_REPO_DIR, "pull", "--ff-only"], check=True)
        except Exception as e:
            print(f"Git pull failed ({e}). Re-cloning...")
            shutil.rmtree(TEMP_REPO_DIR, onerror=remove_readonly)
            subprocess.run(["git", "clone", "--depth", "1", REPO_URL, TEMP_REPO_DIR], check=True)
    else:
        print(f"Cloning tire dataset repository ({REPO_URL})...")
        subprocess.run(["git", "clone", "--depth", "1", REPO_URL, TEMP_REPO_DIR], check=True)


def sync_tires(dry_run: bool = False, keep_repo: bool = False) -> None:
    print("=" * 60)
    print("Auto Analytics - Tires Dataset Sync Tool")
    if dry_run:
        print("Mode: DRY RUN (diff only, no files will be modified)")
    print("=" * 60)

    fetch_repo()

    if not dry_run and not os.path.exists(TIRES_DIR):
        os.makedirs(TIRES_DIR)

    added_count = 0
    updated_count = 0
    removed_count = 0
    unchanged_count = 0

    for folder in ALLOWED_TOP_FOLDERS:
        src_folder = os.path.join(TEMP_REPO_DIR, folder)
        dst_folder = os.path.join(TIRES_DIR, folder)

        if not os.path.exists(src_folder):
            continue

        for root, _, files in os.walk(src_folder):
            rel_dir = os.path.relpath(root, src_folder)
            target_dir = dst_folder if rel_dir == "." else os.path.join(dst_folder, rel_dir)

            if not dry_run and not os.path.exists(target_dir):
                os.makedirs(target_dir)

            for filename in sorted(files):
                src_file = os.path.join(root, filename)
                dst_file = os.path.join(target_dir, filename)
                rel_display = os.path.relpath(dst_file, TIRES_DIR)

                if not os.path.exists(dst_file):
                    if not dry_run:
                        shutil.copy2(src_file, dst_file)
                    print(f"  [+] {'Would add' if dry_run else 'Added'}:   {rel_display}")
                    added_count += 1
                elif not filecmp.cmp(src_file, dst_file, shallow=False):
                    if not dry_run:
                        shutil.copy2(src_file, dst_file)
                    print(f"  [*] {'Would update' if dry_run else 'Updated'}: {rel_display}")
                    updated_count += 1
                else:
                    unchanged_count += 1

            if os.path.exists(target_dir):
                for local_item in sorted(os.listdir(target_dir)):
                    local_item_path = os.path.join(target_dir, local_item)
                    remote_item_path = os.path.join(root, local_item)
                    if not os.path.exists(remote_item_path):
                        rel_display = os.path.relpath(local_item_path, TIRES_DIR)
                        if not dry_run:
                            if os.path.isdir(local_item_path):
                                shutil.rmtree(local_item_path, onerror=remove_readonly)
                            else:
                                os.remove(local_item_path)
                        print(f"  [-] {'Would remove' if dry_run else 'Removed'}: {rel_display}")
                        removed_count += 1

    for meta_file in ALLOWED_TOP_FILES:
        src_meta = os.path.join(TEMP_REPO_DIR, meta_file)
        dst_meta = os.path.join(TIRES_DIR, meta_file)
        if not os.path.exists(src_meta):
            continue
        if not os.path.exists(dst_meta):
            if not dry_run:
                shutil.copy2(src_meta, dst_meta)
            print(f"  [+] {'Would add' if dry_run else 'Added'}:   {meta_file}")
            added_count += 1
        elif not filecmp.cmp(src_meta, dst_meta, shallow=False):
            if not dry_run:
                shutil.copy2(src_meta, dst_meta)
            print(f"  [*] {'Would update' if dry_run else 'Updated'}: {meta_file}")
            updated_count += 1
        else:
            unchanged_count += 1

    if not keep_repo and os.path.exists(TEMP_REPO_DIR):
        try:
            shutil.rmtree(TEMP_REPO_DIR, onerror=remove_readonly)
            print("  [-] Cleaned temporary directory (.tmp_tires_dataset_repo)")
        except Exception:
            pass

    print("-" * 60)
    print(f"Sync Complete! Added: {added_count} | Updated: {updated_count} | Removed: {removed_count} | Unchanged: {unchanged_count}")
    print("=" * 60)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Sync car-tires-dataset into app/src/main/assets/tires/")
    parser.add_argument("--dry-run", action="store_true", help="Show what would change without modifying files")
    parser.add_argument("--keep-repo", action="store_true", help="Keep temporary clone directory after syncing")
    args = parser.parse_args()
    sync_tires(dry_run=args.dry_run, keep_repo=args.keep_repo)
