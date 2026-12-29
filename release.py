#!/usr/bin/env python3
import sys
import re
import os
import subprocess

def bump(bump_type="patch", target=None):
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
    old_ver, old_code = f"{major}.{minor}.{patch}", int(m_code.group(1))

    if bump_type == "major":
        major += 1
        minor = patch = 0
    elif bump_type == "minor":
        minor += 1
        patch = 0
    elif bump_type == "patch":
        patch += 1

    new_ver, new_code = f"{major}.{minor}.{patch}", old_code + 1

    text = re.sub(r'versionName\s*=\s*"[^"]+"', f'versionName = "{new_ver}"', text)
    text = re.sub(r'versionCode\s*=\s*[0-9]+', f'versionCode = {new_code}', text)

    with open(path, "w", encoding="utf-8") as f:
        f.write(text)

    print(f"Updated: {old_ver} ({old_code}) -> {new_ver} ({new_code})")

    labels = {
        "firebase": "Firebase App Distribution",
        "play": "Google Play Store",
    }
    label = labels.get(target, "Release")
    commit_msg = f"{label} v{new_ver} ({new_code})"

    try:
        subprocess.run(["git", "add", path], check=True)
        subprocess.run(["git", "commit", "-m", commit_msg], check=True)
        print("Git commit created successfully! Run 'git push origin' to publish.")
    except Exception as e:
        print(f"Note: File updated, but Git commit failed ({e})")

if __name__ == "__main__":
    arg = sys.argv[1].lower() if len(sys.argv) > 1 else "patch"
    target = sys.argv[2].lower() if len(sys.argv) > 2 else None
    if arg in ["major", "minor", "patch"]:
        bump(arg, target)
    else:
        sys.exit("Usage: python release.py [patch|minor|major] [firebase|play]")
