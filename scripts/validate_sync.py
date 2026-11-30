#!/usr/bin/env python3
"""
Validates BalalGram repository integrity after upstream synchronization or edits.
Checks:
- No Git conflict markers in tracked source/resource files
- Valid XML syntax and no duplicate string keys across strings.xml / manifests
- BalalGram core identity & custom classes intact
- Zero secrets or local.properties tracked in Git
"""

import argparse
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ET


CONFLICT_RE = re.compile(r"^(<{7} |={7}$|>{7} )", re.MULTILINE)
SECRET_RE = re.compile(
    r"APP_ID\s*=\s*[0-9]{5,}|APP_HASH\s*=\s*[0-9a-f]{20,}|-----BEGIN [A-Z ]*PRIVATE KEY-----",
    re.IGNORECASE,
)


def main():
    parser = argparse.ArgumentParser(description="Validate BalalGram sync & repository invariants")
    parser.add_argument("--repo", default=".")
    args = parser.parse_args()
    repo = os.path.abspath(args.repo)

    errors = []
    warnings = []

    tracked = subprocess.check_output(
        ["git", "-C", repo, "ls-files"], encoding="utf-8", errors="replace"
    ).splitlines()

    # 1. Required identity & custom files
    required_files = [
        "gradle.properties",
        "TMessagesProj/src/main/AndroidManifest.xml",
        "TMessagesProj/src/main/java/org/telegram/ui/BalalSettingsActivity.java",
        "TMessagesProj/src/main/java/org/telegram/messenger/balalgram/BalalApi.java",
        "TMessagesProj/src/main/res/values/strings.xml",
    ]
    for req in required_files:
        if not os.path.exists(os.path.join(repo, req)):
            errors.append(f"Missing required BalalGram file: {req}")

    # 2. Forbidden tracked secrets
    for rel in tracked:
        norm = rel.replace("\\", "/")
        if norm == "local.properties" or norm.endswith((".jks", ".p12", ".pem", ".key")):
            errors.append(f"Forbidden secret/keystore file tracked in Git: {norm}")

    gp = os.path.join(repo, "gradle.properties")
    if os.path.exists(gp):
        gp_txt = open(gp, encoding="utf-8", errors="replace").read()
        if "APP_PACKAGE=com.balalgram.messenger" not in gp_txt:
            errors.append("gradle.properties does not define APP_PACKAGE=com.balalgram.messenger")

    # 3. Conflict markers, XML validity, duplicate keys, hardcoded credentials
    text_exts = (".java", ".kt", ".c", ".cpp", ".h", ".xml", ".gradle", ".properties", ".py", ".sh", ".json", ".yml", ".yaml", ".md")
    for rel in tracked:
        if not rel.lower().endswith(text_exts):
            continue
        full = os.path.join(repo, rel)
        if not os.path.isfile(full):
            continue
        try:
            txt = open(full, encoding="utf-8", errors="strict").read()
        except UnicodeDecodeError:
            continue

        if CONFLICT_RE.search(txt):
            errors.append(f"Unresolved conflict marker in {rel}")

        norm_rel = rel.replace("\\", "/")
        if norm_rel not in (
                "TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java",
                "TMessagesProj/jni/voip/webrtc/pc/test/fake_rtc_certificate_generator.h",
        ):
            if SECRET_RE.search(txt):
                errors.append(f"Potential API/private-key credential pattern in tracked file {rel}")

        if rel.endswith(".xml") and "res/" in rel.replace("\\", "/") or rel.endswith("AndroidManifest.xml"):
            try:
                root = ET.fromstring(txt)
                if rel.endswith("strings.xml"):
                    seen = set()
                    for child in root:
                        name = child.attrib.get("name")
                        if name:
                            if name in seen:
                                errors.append(f"Duplicate string resource '{name}' in {rel}")
                            seen.add(name)
            except ET.ParseError as exc:
                errors.append(f"Invalid XML in {rel}: {exc}")

    # 4. Verify BalalGram string resource exists
    main_strings = os.path.join(repo, "TMessagesProj/src/main/res/values/strings.xml")
    if os.path.exists(main_strings):
        st_txt = open(main_strings, encoding="utf-8", errors="replace").read()
        if 'name="BalalSettingsTitle"' not in st_txt:
            errors.append("Missing BalalSettingsTitle in TMessagesProj/src/main/res/values/strings.xml")

    if warnings:
        for w in warnings:
            print(f"WARNING: {w}")
    if errors:
        for e in errors:
            print(f"ERROR: {e}", file=sys.stderr)
        sys.exit(1)

    print(f"Sync validation passed cleanly across {len(tracked)} tracked files.")


if __name__ == "__main__":
    main()
