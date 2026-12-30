#!/usr/bin/env python3
import argparse
import os
import re
import subprocess
import sys


LABELS = {
    "firebase": "Firebase App Distribution",
    "play": "Google Play Store",
}


def write_github_output(values: dict[str, str]) -> None:
    output_path = os.environ.get("GITHUB_OUTPUT")
    if not output_path:
        return
    with open(output_path, "a", encoding="utf-8") as f:
        for key, value in values.items():
            f.write(f"{key}={value}\n")


def bump(
    bump_type: str = "patch",
    target: str | None = None,
    dry_run: bool = False,
    no_commit: bool = False,
    no_push: bool = False,
) -> None:
    path = os.path.join("app", "build.gradle.kts")
    if not os.path.exists(path):
        sys.exit(f"Error: File {path} not found.")

    with open(path, "r", encoding="utf-8") as f:
        text = f.read()

    m_name = re.search(r'versionName\s*=\s*"([0-9]+)\.([0-9]+)\.([0-9]+)"', text)
    m_code = re.search(r'versionCode\s*=\s*([0-9]+)', text)
    if not m_name or not m_code:
        sys.exit("Error: Could not find versionName or versionCode in build.gradle.kts")

    major, minor, patch = map(int, m_name.groups())
    old_ver = f"{major}.{minor}.{patch}"
    old_code = int(m_code.group(1))

    if bump_type == "major":
        major += 1
        minor = 0
        patch = 0
    elif bump_type == "minor":
        minor += 1
        patch = 0
    else:
        patch += 1

    new_ver = f"{major}.{minor}.{patch}"
    new_code = old_code + 1

    label = LABELS.get(target or "", "Release")
    commit_msg = f"{label}: v{old_ver} ({old_code}) -> v{new_ver} ({new_code})"

    print(f"Bump ({bump_type}): v{old_ver} ({old_code}) -> v{new_ver} ({new_code})")
    print(f"Commit message: {commit_msg}")

    if dry_run:
        print("DRY RUN: No files were modified and no git commit/push was created.")
        return

    updated_text = re.sub(r'versionName\s*=\s*"[^"]+"', f'versionName = "{new_ver}"', text, count=1)
    updated_text = re.sub(r'versionCode\s*=\s*[0-9]+', f'versionCode = {new_code}', updated_text, count=1)

    with open(path, "w", encoding="utf-8") as f:
        f.write(updated_text)

    write_github_output({
        "old_version": old_ver,
        "new_version": new_ver,
        "old_code": str(old_code),
        "new_code": str(new_code),
        "version_name": new_ver,
        "version_code": str(new_code),
        "commit_msg": commit_msg,
    })

    if no_commit:
        print("Updated build.gradle.kts (commit/push skipped due to --no-commit).")
        return

    try:
        subprocess.run(["git", "add", path], check=True)
        subprocess.run(["git", "commit", "-m", commit_msg], check=True)
        print("Git commit created successfully!")
        if no_push:
            print("Push skipped due to --no-push. Run 'git push' when ready.")
        else:
            subprocess.run(["git", "push"], check=True)
            print("Git push completed successfully!")
    except Exception as e:
        print(f"Note: File updated, but Git command failed ({e})")


def main() -> None:
    parser = argparse.ArgumentParser(description="Bump Android versionName and versionCode in app/build.gradle.kts")
    parser.add_argument("bump_type", nargs="?", default="patch", choices=["patch", "minor", "major"], help="Version part to bump")
    parser.add_argument("target", nargs="?", default=None, choices=["firebase", "play"], help="Optional release target label")
    parser.add_argument("--dry-run", action="store_true", help="Preview version bump without modifying files")
    parser.add_argument("--no-commit", action="store_true", help="Update build.gradle.kts without creating a git commit")
    parser.add_argument("--no-push", action="store_true", help="Create the git commit without pushing")
    args = parser.parse_args()
    bump(
        bump_type=args.bump_type,
        target=args.target,
        dry_run=args.dry_run,
        no_commit=args.no_commit,
        no_push=args.no_push,
    )


if __name__ == "__main__":
    main()
