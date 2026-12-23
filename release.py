#!/usr/bin/env python3
import sys
import re
import os
import subprocess

def bump_version(bump_type):
    gradle_path = os.path.join("app", "build.gradle.kts")
    if not os.path.exists(gradle_path):
        print(f"Error: File {gradle_path} not found.", file=sys.stderr)
        sys.exit(1)

    with open(gradle_path, "r", encoding="utf-8") as f:
        content = f.read()

    match_name = re.search(r'versionName\s*=\s*"([0-9]+)\.([0-9]+)\.([0-9]+)"', content)
    if not match_name:
        print("Error: Could not find versionName in X.Y.Z format in build.gradle.kts", file=sys.stderr)
        sys.exit(1)

    major, minor, patch = map(int, match_name.groups())

    match_code = re.search(r'versionCode\s*=\s*([0-9]+)', content)
    if not match_code:
        print("Error: Could not find versionCode in build.gradle.kts", file=sys.stderr)
        sys.exit(1)

    version_code = int(match_code.group(1))

    if bump_type == "major":
        major += 1
        minor = 0
        patch = 0
    elif bump_type == "minor":
        minor += 1
        patch = 0
    elif bump_type == "patch":
        patch += 1
    else:
        print(f"Error: Unknown bump type '{bump_type}'. Use: major, minor, or patch", file=sys.stderr)
        sys.exit(1)

    new_version_name = f"{major}.{minor}.{patch}"
    new_version_code = version_code + 1

    new_content = re.sub(
        r'versionName\s*=\s*"[0-9]+\.[0-9]+\.[0-9]+"',
        f'versionName = "{new_version_name}"',
        content
    )
    new_content = re.sub(
        r'versionCode\s*=\s*[0-9]+',
        f'versionCode = {new_version_code}',
        new_content
    )

    with open(gradle_path, "w", encoding="utf-8") as f:
        f.write(new_content)

    print("Version updated successfully!")
    print(f"  - Version Name: {new_version_name}")
    print(f"  - Version Code: {new_version_code}")

    # Automate Git: add, commit & tag
    try:
        subprocess.run(["git", "add", gradle_path], check=True)
        commit_message = f"chore(release): bump version to {new_version_name} (code {new_version_code})"
        subprocess.run(["git", "commit", "-m", commit_message], check=True)

        tag_name = f"v{new_version_name}"
        tag_message = f"Release {tag_name}"
        subprocess.run(["git", "tag", "-a", tag_name, "-m", tag_message], check=True)

        print("  - Git: Commit and Tag created automatically successfully! 🚀")
        print(f"  - Created tag: {tag_name}")
        print("\nTo push everything to GitHub, run:")
        print("  git push origin && git push origin --tags")
    except subprocess.CalledProcessError as e:
        print(f"  - Note: Version updated in file, but some Git commands failed ({e})")
    except FileNotFoundError:
        print("  - Note: Git executable not found in PATH.")

if __name__ == "__main__":
    if len(sys.argv) < 2 or sys.argv[1] not in ["major", "minor", "patch"]:
        print("Usage: python release.py [major|minor|patch]")
        sys.exit(1)

    bump_version(sys.argv[1])
