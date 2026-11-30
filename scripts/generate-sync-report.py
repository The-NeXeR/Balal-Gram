#!/usr/bin/env python3
"""
Generates readable Markdown upstream synchronization reports from a JSON sync summary.
"""

import argparse
import json
import os
from collections import defaultdict


UPSTREAM_REPO_HTML = "https://github.com/TelegramMessenger/Telegram-Android"

CATEGORY_RULES = [
    ("Encryption and security", ("boringssl", "secretchat", "passcode", "twostep", "keystore", "crypto", "protect")),
    ("Authentication", ("login", "auth", "oauth", "sms", "qr", "session")),
    ("MTProto", ("tgnet/", "mtproto", "tlrpc", "tl_")),
    ("Networking", ("connectionsmanager", "h2transport", "nghttp2", "proxy", "network", "http", "websocket")),
    ("Calls", ("voip", "tgcalls", "webrtc", "call")),
    ("Media", ("mediacontroller", "photoviewer", "video", "audio", "camera", "sticker", "lottie", "ffmpeg", "exoplayer", "media3")),
    ("Notifications", ("notification", "pushlistener", "fcm", "gcm")),
    ("Contacts", ("contacts",)),
    ("Messaging", ("messagescontroller", "sendmessageshelper", "chatactivity", "messageobject", "chatmessagecell", "dialogs")),
    ("UI", ("/ui/", "res/layout", "res/drawable", "res/mipmap", "theme")),
    ("Android compatibility", ("androidmanifest.xml", "proguard", "provider_paths", "backupagent")),
    ("Dependencies", ("gradle/libs", "third_party/", "build.gradle", "pom.xml")),
    ("Build system", ("cmakelists.txt", "gradle.properties", "settings.gradle", "buildsrc/", "gradlew")),
    ("Localization", ("res/values", "strings.xml")),
]


def categorize_file(path: str) -> str:
    low = path.lower().replace("\\", "/")
    for category, tokens in CATEGORY_RULES:
        if any(tok in low for tok in tokens):
            return category
    return "Other"


def categorize_commits_and_files(commits, file_records):
    categories = defaultdict(set)
    for rec in file_records:
        path = rec.get("path") or rec.get("new_path") or rec.get("old_path") or ""
        if path:
            categories[categorize_file(path)].add(path)
    # Also surface commit-subject hints if no file-category match caught a commit theme
    commit_categories = {}
    for c in commits:
        sha = c.get("sha", "")
        subj = (c.get("subject") or "").lower()
        tags = set()
        if any(k in subj for k in ("voip", "call", "group call", "rtmp")):
            tags.add("Calls")
        if any(k in subj for k in ("passcode", "2fa", "secret", "encrypt", "security", "key")):
            tags.add("Encryption and security")
        if any(k in subj for k in ("login", "auth", "sign in", "session")):
            tags.add("Authentication")
        if any(k in subj for k in ("notif", "push")):
            tags.add("Notifications")
        if any(k in subj for k in ("translation", "localiz", "strings")):
            tags.add("Localization")
        if any(k in subj for k in ("gradle", "ndk", "cmake", "sdk", "submodule")):
            tags.add("Build system")
        if any(k in subj for k in ("video", "photo", "sticker", "emoji", "gif", "audio", "voice")):
            tags.add("Media")
        if any(k in subj for k in ("chat", "message", "forum", "topic", "poll", "forward")):
            tags.add("Messaging")
        if any(k in subj for k in ("ui", "theme", "dialog", "animation", "icon")):
            tags.add("UI")
        commit_categories[sha] = sorted(tags) if tags else ["Other"]
        for t in commit_categories[sha]:
            categories.setdefault(t, set())
    return {k: sorted(v) for k, v in sorted(categories.items())}, commit_categories


def render_report(summary: dict) -> str:
    upstream_html = (summary.get("upstream_html_url") or UPSTREAM_REPO_HTML).rstrip("/")
    prev_up = summary.get("previous_upstream_sha", "unknown")
    new_up = summary.get("new_upstream_sha", "unknown")
    prev_base = summary.get("previous_integration_sha", "unknown")
    cur_sha = summary.get("sync_head_sha", "N/A")
    state = summary.get("state", "UNKNOWN")
    commits = summary.get("commits", [])
    changes = summary.get("file_changes", [])
    conflicts = summary.get("conflicts", [])
    shared_files = summary.get("shared_files", [])
    affected_features = summary.get("affected_features", [])
    security_hits = summary.get("security_sensitive_files", [])
    warnings = summary.get("warnings", [])
    build_status = summary.get("build_status", "not_run")
    test_status = summary.get("test_status", "not_run")

    added = [c["path"] for c in changes if c.get("status") == "A"]
    removed = [c["path"] for c in changes if c.get("status") == "D"]
    modified = [c["path"] for c in changes if c.get("status") == "M"]
    renamed = [f"{c.get('old_path')} -> {c.get('path')}" for c in changes if c.get("status", "").startswith("R")]
    all_paths = [c.get("path") for c in changes if c.get("path")]

    by_cat, commit_cats = categorize_commits_and_files(commits, changes)

    lines = [
        f"# Upstream Sync Report — `{new_up[:12]}`",
        "",
        f"- **State:** `{state}`",
        f"- **Timestamp (UTC):** `{summary.get('timestamp_utc', 'unknown')}`",
        f"- **Sync Branch:** `{summary.get('sync_branch', 'N/A')}`",
        f"- **Upstream Repository:** {upstream_html}",
        f"- **Previous Upstream SHA:** `{prev_up}`",
        f"- **New Upstream SHA:** [`{new_up}`]({upstream_html}/commit/{new_up})",
        f"- **Previous BalalGram Integration SHA:** `{prev_base}`",
        f"- **Current Synchronization SHA:** `{cur_sha}`",
        f"- **New Upstream Commits:** `{len(commits)}`",
        f"- **Build Status:** `{build_status}`",
        f"- **Test Status:** `{test_status}`",
        "",
    ]

    if security_hits:
        lines.extend([
            "> [!WARNING]",
            f"> **Security-Sensitive Changes Detected ({len(security_hits)} file(s)):** Human review is mandatory before merging or releasing.",
            "",
        ])
        for s in security_hits:
            lines.append(f"- [`{s}`]({upstream_html}/blob/{new_up}/{s})")
        lines.append("")

    if warnings:
        lines.append("## Warnings")
        lines.append("")
        for w in warnings:
            lines.append(f"- {w}")
        lines.append("")

    lines.append("## Upstream Commits")
    lines.append("")
    if commits:
        for c in commits:
            sha = c["sha"]
            sec_badge = " **[SECURITY-SENSITIVE]**" if c.get("security_sensitive") else ""
            cats = ", ".join(commit_cats.get(sha, ["Other"]))
            lines.append(f"- [`{sha[:12]}`]({upstream_html}/commit/{sha}) ({c.get('date', '')}) [{cats}]{sec_badge}: {c.get('subject', '')}")
    else:
        lines.append("- No new upstream commits recorded.")
    lines.append("")

    lines.append("## Changes by Category")
    lines.append("")
    if by_cat:
        for cat, paths in by_cat.items():
            lines.append(f"### {cat} ({len(paths)} file(s))")
            for p in paths[:40]:
                lines.append(f"- [`{p}`]({upstream_html}/blob/{new_up}/{p})")
            if len(paths) > 40:
                lines.append(f"- ... and {len(paths) - 40} more")
            lines.append("")
    else:
        lines.append("- No changed files in range.")
        lines.append("")

    lines.append("## File Change Breakdown")
    lines.append("")
    lines.append(f"- **All changed files:** {len(all_paths)}")
    lines.append(f"- **Added files:** {len(added)}")
    lines.append(f"- **Modified files:** {len(modified)}")
    lines.append(f"- **Removed files:** {len(removed)}")
    lines.append(f"- **Renamed files:** {len(renamed)}")
    lines.append(f"- **Conflicting files:** {len(conflicts)}")
    lines.append(f"- **Files shared with BalalGram customizations:** {len(shared_files)}")
    lines.append("")

    def _emit_list(title, items, limit=50):
        lines.append(f"### {title}")
        if not items:
            lines.append("- None")
        else:
            for it in items[:limit]:
                lines.append(f"- `{it}`")
            if len(items) > limit:
                lines.append(f"- ... and {len(items) - limit} more")
        lines.append("")

    _emit_list("Added Files", added)
    _emit_list("Modified Files", modified)
    _emit_list("Removed Files", removed)
    _emit_list("Renamed Files", renamed)
    _emit_list("Shared Files (Modified by Both Upstream and BalalGram)", shared_files)

    lines.append("## Potentially Affected BalalGram Features")
    lines.append("")
    if affected_features:
        for feat in affected_features:
            lines.append(f"- **{feat['name']}** (`{feat['id']}`, risk: `{feat.get('risk', 'unknown')}`): shared files: {', '.join('`'+x+'`' for x in feat['overlapping_files'])}")
    else:
        lines.append("- No overlapping customized files detected in `.github/customizations-registry.json`.")
    lines.append("")

    lines.append("## Conflicting Files & Manual Resolution Details")
    lines.append("")
    if conflicts:
        lines.append("> Manual resolution required. Automation never selects `ours` or `theirs` automatically.")
        lines.append("")
        for cf in conflicts:
            sec = " **[SECURITY-SENSITIVE - HUMAN REVIEW MANDATORY]**" if cf.get("security_sensitive") else ""
            lines.append(f"### `{cf['path']}`{sec}")
            if cf.get("affected_features"):
                lines.append(f"- Affected BalalGram features: {', '.join(cf['affected_features'])}")
            if cf.get("upstream_commits"):
                lines.append("- Implicated upstream commits: " + ", ".join(f"[`{s[:12]}`]({upstream_html}/commit/{s})" for s in cf["upstream_commits"]))
            if cf.get("snippet"):
                lines.append("- Conflict hunk preview:")
                lines.append("```text")
                lines.append(cf["snippet"])
                lines.append("```")
            lines.append("")
    else:
        lines.append("- No merge conflicts.")
        lines.append("")

    return "\n".join(lines).rstrip() + "\n"


def main():
    parser = argparse.ArgumentParser(description="Render Markdown upstream sync report from JSON summary")
    parser.add_argument("--summary-json", required=True)
    parser.add_argument("--output-md", required=True)
    args = parser.parse_args()
    with open(args.summary_json, "r", encoding="utf-8") as f:
        summary = json.load(f)
    md = render_report(summary)
    os.makedirs(os.path.dirname(os.path.abspath(args.output_md)), exist_ok=True)
    with open(args.output_md, "w", encoding="utf-8", newline="\n") as f:
        f.write(md)
    print(f"Wrote sync report: {args.output_md}")


if __name__ == "__main__":
    main()
