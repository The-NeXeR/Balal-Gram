#!/usr/bin/env python3
"""
Generates structured Markdown release notes distinguishing BalalGram changes from
official Telegram Android upstream changes.
"""

import argparse
import json
import os
import subprocess


def _git_log_subjects(repo: str, since_tag: str, max_count: int = 30):
    rng = f"{since_tag}..HEAD" if since_tag else "HEAD"
    res = subprocess.run(
        ["git", "-C", repo, "log", f"-n{max_count}", "--format=%h %s", rng],
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
    )
    if res.returncode != 0:
        return []
    return [l.strip() for l in res.stdout.splitlines() if l.strip()]


def main():
    parser = argparse.ArgumentParser(description="Generate BalalGram release notes Markdown")
    parser.add_argument("--repo", default=".")
    parser.add_argument("--channel", choices=["stable", "beta"], required=True)
    parser.add_argument("--version-name", required=True)
    parser.add_argument("--version-code", required=True)
    parser.add_argument("--previous-tag", default="")
    parser.add_argument("--checksums-file", default="")
    parser.add_argument("--output", required=True)
    args = parser.parse_args()

    repo = os.path.abspath(args.repo)
    sync_cfg = {}
    cfg_path = os.path.join(repo, ".github", "upstream-sync.json")
    if os.path.exists(cfg_path):
        sync_cfg = json.load(open(cfg_path, encoding="utf-8"))

    commits = _git_log_subjects(repo, args.previous_tag)
    balal_commits = [c for c in commits if "chore(sync):" not in c]
    sync_commits = [c for c in commits if "chore(sync):" in c]

    lines = [
        f"# BalalGram {args.version_name} (`{args.version_code}`) — {args.channel.capitalize()} Release",
        "",
        f"- **Channel:** `{args.channel}`",
        f"- **Application ID:** `com.balalgram.messenger`",
        f"- **Upstream Telegram Base Commit:** `{sync_cfg.get('last_synced_upstream_sha', 'unknown')}`",
        "",
    ]
    if args.channel == "beta":
        lines.extend([
            "> [!NOTE]",
            "> This is a **beta prerelease** intended for opted-in beta testers. Do not install over stable data without backups.",
            "",
        ])

    lines.extend([
        "## BalalGram Changes",
        "",
    ])
    if balal_commits:
        for c in balal_commits:
            lines.append(f"- {c}")
    else:
        lines.append("- Maintenance / build release.")
    lines.append("")

    lines.extend([
        "## Official Telegram Upstream Changes",
        "",
    ])
    if sync_commits:
        for c in sync_commits:
            lines.append(f"- {c}")
    else:
        lines.append(f"- Tracks official Telegram Android commit `{sync_cfg.get('last_synced_upstream_sha', '21f7d109da6a')}` (no unreviewed auto-merged upstream commits).")
    lines.append("")

    lines.extend([
        "## Migration & Upgrade Notes",
        "",
        "- Compatible upgrade over prior BalalGram installs signed with the official BalalGram release key (`APP_PACKAGE=com.balalgram.messenger`).",
        "- Only install APKs matching your device ABI and matching the pinned signing certificate.",
        "",
    ])

    if args.checksums_file and os.path.exists(args.checksums_file):
        lines.extend([
            "## SHA-256 Checksums",
            "",
            "```text",
            open(args.checksums_file, encoding="utf-8").read().strip(),
            "```",
            "",
        ])

    os.makedirs(os.path.dirname(os.path.abspath(args.output)), exist_ok=True)
    with open(args.output, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(lines))
    print(f"Wrote release notes: {args.output}")


if __name__ == "__main__":
    main()
