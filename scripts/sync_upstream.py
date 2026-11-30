#!/usr/bin/env python3
"""
BalalGram / MyTelegram Safe Upstream Synchronization Engine.

Enforces:
- Official Telegram Android as the sole upstream.
- Clean working tree, non-detached HEAD (unless overridden for read-only check),
  protected integration branches (never directly modifies main/master).
- Accurate 3-way merge when history is shared or explicitly anchored from the
  documented upstream baseline SHA (--anchor-baseline).
- Explicit conflict capture & feature impact analysis; NEVER auto-resolves
  conflicts with -X ours or -X theirs.
"""

import argparse
import datetime
import importlib.util
import json
import os
import subprocess
import sys

STATES = (
    "UPSTREAM_DETECTED",
    "SYNC_BRANCH_CREATED",
    "MERGE_SUCCESSFUL",
    "MERGE_CONFLICT",
    "BUILD_RUNNING",
    "BUILD_FAILED",
    "TESTS_FAILED",
    "READY_FOR_REVIEW",
    "APPROVED",
    "RELEASED",
)


def _git(repo, *args, check=True):
    res = subprocess.run(
        ["git", "-C", repo, *args],
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
    )
    if check and res.returncode != 0:
        raise RuntimeError(f"git {' '.join(args)} failed (exit {res.returncode}): {res.stderr.strip() or res.stdout.strip()}")
    return res


def _normalize_git_url(url: str) -> str:
    u = url.strip().rstrip("/")
    if u.endswith(".git"):
        u = u[:-4]
    return u.lower()


def load_config(repo: str, config_path: str) -> dict:
    full = config_path if os.path.isabs(config_path) else os.path.join(repo, config_path)
    if not os.path.exists(full):
        raise RuntimeError(f"Missing upstream sync config: {full}")
    with open(full, "r", encoding="utf-8") as f:
        cfg = json.load(f)
    for req in ("canonical_upstream_url", "upstream_remote", "upstream_branch", "last_synced_upstream_sha", "integration_branch"):
        if not cfg.get(req):
            raise RuntimeError(f"Invalid upstream sync config: missing '{req}'")
    return cfg


def load_registry(repo: str, rel_path: str) -> dict:
    full = rel_path if os.path.isabs(rel_path) else os.path.join(repo, rel_path)
    if not os.path.exists(full):
        return {"features": []}
    with open(full, "r", encoding="utf-8") as f:
        return json.load(f)


def is_security_sensitive(path: str, cfg: dict) -> bool:
    norm = path.replace("\\", "/")
    return any(norm.startswith(prefix) or prefix in norm for prefix in cfg.get("security_sensitive_paths", []))


def compute_affected_features(changed_paths, registry: dict):
    changed_set = {p.replace("\\", "/") for p in changed_paths}
    shared_files = set()
    affected = []
    for feat in registry.get("features", []):
        overlaps = set()
        for p in feat.get("modified_upstream_files", []) + feat.get("custom_files", []):
            norm_p = p.replace("\\", "/")
            if norm_p.endswith("/"):
                for cp in changed_set:
                    if cp.startswith(norm_p):
                        overlaps.add(cp)
            elif norm_p in changed_set:
                overlaps.add(norm_p)
        if overlaps:
            shared_files.update(overlaps)
            affected.append({
                "id": feat.get("id", "unknown"),
                "name": feat.get("name", "Unknown feature"),
                "risk": feat.get("risk", "unknown"),
                "overlapping_files": sorted(overlaps),
            })
    return sorted(shared_files), affected


def collect_commits(repo: str, base_sha: str, target_sha: str, cfg: dict):
    if base_sha == target_sha:
        return []
    res = _git(repo, "log", "--format=%H%x1f%cI%x1f%s", f"{base_sha}..{target_sha}", check=False)
    if res.returncode != 0:
        return []
    commits = []
    for line in res.stdout.splitlines():
        parts = line.split("\x1f")
        if len(parts) < 3:
            continue
        sha, date, subj = parts[0], parts[1], parts[2]
        files_res = _git(repo, "diff-tree", "--no-commit-id", "--name-only", "-r", sha, check=False)
        touched = files_res.stdout.splitlines() if files_res.returncode == 0 else []
        commits.append({
            "sha": sha,
            "date": date,
            "subject": subj,
            "security_sensitive": any(is_security_sensitive(p, cfg) for p in touched),
        })
    return commits


def collect_file_changes(repo: str, base_sha: str, target_sha: str):
    if base_sha == target_sha:
        return []
    res = _git(repo, "diff", "--name-status", "-M", f"{base_sha}..{target_sha}", check=False)
    if res.returncode != 0:
        return []
    changes = []
    for line in res.stdout.splitlines():
        cols = line.split("\t")
        if not cols:
            continue
        status = cols[0]
        if status.startswith("R") and len(cols) >= 3:
            changes.append({"status": status, "old_path": cols[1], "path": cols[2]})
        elif len(cols) >= 2:
            changes.append({"status": status, "path": cols[1]})
    return changes


def extract_conflict_snippet(repo: str, path: str, max_lines: int = 40) -> str:
    full = os.path.join(repo, path)
    if not os.path.exists(full):
        return ""
    try:
        lines = open(full, "r", encoding="utf-8", errors="replace").read().splitlines()
    except OSError:
        return ""
    out = []
    inside = False
    for idx, l in enumerate(lines, 1):
        if l.startswith("<<<<<<<"):
            inside = True
        if inside:
            out.append(f"{idx}: {l}")
            if len(out) >= max_lines:
                out.append("... (truncated)")
                break
        if l.startswith(">>>>>>>") and inside:
            inside = False
    return "\n".join(out)


def find_commits_touching(repo: str, base_sha: str, target_sha: str, path: str):
    res = _git(repo, "log", "--format=%H", f"{base_sha}..{target_sha}", "--", path, check=False)
    if res.returncode != 0:
        return []
    return [x.strip() for x in res.stdout.splitlines() if x.strip()][:10]


def verify_upstream_remote(repo: str, cfg: dict, allow_custom_remote: bool):
    remote = cfg["upstream_remote"]
    urls_res = _git(repo, "remote", "get-url", remote, check=False)
    if urls_res.returncode != 0:
        raise RuntimeError(f"Missing required Git remote '{remote}'")
    actual = _normalize_git_url(urls_res.stdout.strip())
    allowed = {_normalize_git_url(cfg["canonical_upstream_url"])}
    for alias in cfg.get("alias_upstream_urls", []):
        allowed.add(_normalize_git_url(alias))
    if not allow_custom_remote and actual not in allowed:
        raise RuntimeError(f"Upstream remote '{remote}' points to unexpected URL '{urls_res.stdout.strip()}'. Expected official Telegram Android.")


def check_preflight(repo: str, check_only: bool):
    dirty = _git(repo, "status", "--porcelain").stdout.strip()
    if dirty:
        raise RuntimeError("Working tree has uncommitted changes; refusing destructive or sync operations.")
    if not check_only:
        head_ref = _git(repo, "symbolic-ref", "--short", "-q", "HEAD", check=False)
        if head_ref.returncode != 0:
            raise RuntimeError("Repository is in detached HEAD state; check out an integration branch before syncing.")


def _load_report_module(repo: str):
    prev = sys.dont_write_bytecode
    sys.dont_write_bytecode = True
    try:
        script = os.path.join(repo, "scripts", "generate-sync-report.py")
        spec = importlib.util.spec_from_file_location("generate_sync_report", script)
        mod = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(mod)
        return mod
    finally:
        sys.dont_write_bytecode = prev


def write_outputs(repo: str, summary: dict, summary_json_path: str, report_md_path: str):
    if summary_json_path:
        os.makedirs(os.path.dirname(os.path.abspath(summary_json_path)), exist_ok=True)
        with open(summary_json_path, "w", encoding="utf-8", newline="\n") as f:
            json.dump(summary, f, indent=2)
    if report_md_path:
        report_mod = _load_report_module(repo)
        md = report_mod.render_report(summary)
        os.makedirs(os.path.dirname(os.path.abspath(report_md_path)), exist_ok=True)
        with open(report_md_path, "w", encoding="utf-8", newline="\n") as f:
            f.write(md)


def main():
    parser = argparse.ArgumentParser(description="Safe upstream synchronization engine for BalalGram")
    parser.add_argument("--repo", default=".")
    parser.add_argument("--config", default=".github/upstream-sync.json")
    parser.add_argument("--upstream-branch", default="")
    parser.add_argument("--target-sha", default="")
    parser.add_argument("--base-branch", default="")
    parser.add_argument("--check-only", action="store_true")
    parser.add_argument("--no-fetch", action="store_true")
    parser.add_argument("--retry", action="store_true", help="Replace an existing sync branch for the same target SHA")
    parser.add_argument("--anchor-baseline", action="store_true", help="Bridge orphan history by creating an -s ours anchor merge at last_synced_upstream_sha on the sync branch before 3-way merge")
    parser.add_argument("--clean-on-conflict", action="store_true", help="Abort active merge index after recording conflict metadata so working tree is not left mid-merge")
    parser.add_argument("--allow-custom-remote", action="store_true", help="Allow local/test remote URLs during automated testing")
    parser.add_argument("--summary-json", default="")
    parser.add_argument("--report-md", default="")
    args = parser.parse_args()

    repo = os.path.abspath(args.repo)
    try:
        cfg = load_config(repo, args.config)
        verify_upstream_remote(repo, cfg, args.allow_custom_remote)
        check_preflight(repo, args.check_only)
    except Exception as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        sys.exit(3)

    remote = cfg["upstream_remote"]
    up_branch = args.upstream_branch.strip() or cfg["upstream_branch"]
    base_branch = args.base_branch.strip() or cfg["integration_branch"]
    prev_up_sha = cfg["last_synced_upstream_sha"]

    if not args.no_fetch:
        if args.target_sha.strip():
            _git(repo, "fetch", remote, args.target_sha.strip())
        else:
            _git(repo, "fetch", remote, up_branch)
        if args.anchor_baseline:
            # Ensure baseline commit object is reachable for 3-way merge base
            has_base = _git(repo, "cat-file", "-e", f"{prev_up_sha}^{{commit}}", check=False).returncode == 0
            if not has_base:
                _git(repo, "fetch", remote, prev_up_sha, check=False)

    target_ref = args.target_sha.strip() or f"{remote}/{up_branch}"
    target_sha = _git(repo, "rev-parse", f"{target_ref}^{{commit}}").stdout.strip()
    base_sha = _git(repo, "rev-parse", f"{base_branch}^{{commit}}").stdout.strip()

    now_utc = datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
    commits = collect_commits(repo, prev_up_sha, target_sha, cfg)
    changes = collect_file_changes(repo, prev_up_sha, target_sha)
    registry = load_registry(repo, cfg.get("customizations_registry", ".github/customizations-registry.json"))
    all_changed_paths = [c["path"] for c in changes if c.get("path")]
    shared_files, affected_features = compute_affected_features(all_changed_paths, registry)
    sec_files = sorted(p for p in all_changed_paths if is_security_sensitive(p, cfg))

    if target_sha == prev_up_sha:
        summary = {
            "has_updates": False,
            "state": "UP_TO_DATE",
            "timestamp_utc": now_utc,
            "upstream_html_url": _normalize_git_url(cfg["canonical_upstream_url"]),
            "previous_upstream_sha": prev_up_sha,
            "new_upstream_sha": target_sha,
            "previous_integration_sha": base_sha,
            "sync_head_sha": base_sha,
            "sync_branch": "",
            "commits": [],
            "file_changes": [],
            "shared_files": [],
            "affected_features": [],
            "security_sensitive_files": [],
            "conflicts": [],
            "warnings": [],
            "build_status": "skipped_up_to_date",
            "test_status": "skipped_up_to_date",
        }
        write_outputs(repo, summary, args.summary_json, args.report_md)
        print(f"UP_TO_DATE: upstream {up_branch} is already at {target_sha[:12]}")
        sys.exit(0)

    if args.check_only:
        summary = {
            "has_updates": True,
            "state": "UPSTREAM_DETECTED",
            "timestamp_utc": now_utc,
            "upstream_html_url": _normalize_git_url(cfg["canonical_upstream_url"]),
            "previous_upstream_sha": prev_up_sha,
            "new_upstream_sha": target_sha,
            "previous_integration_sha": base_sha,
            "sync_head_sha": "",
            "sync_branch": f"{cfg.get('sync_branch_prefix', 'upstream-sync/')}{target_sha[:12]}",
            "commits": commits,
            "file_changes": changes,
            "shared_files": shared_files,
            "affected_features": affected_features,
            "security_sensitive_files": sec_files,
            "conflicts": [],
            "warnings": [],
            "build_status": "pending",
            "test_status": "pending",
        }
        write_outputs(repo, summary, args.summary_json, args.report_md)
        print(f"UPSTREAM_DETECTED: {len(commits)} new commit(s), {prev_up_sha[:12]} -> {target_sha[:12]}")
        sys.exit(0)

    sync_branch = f"{cfg.get('sync_branch_prefix', 'upstream-sync/')}{target_sha[:12]}"
    if sync_branch in cfg.get("protected_branches", ["master", "main"]):
        print(f"ERROR: Refusing protected branch name '{sync_branch}'", file=sys.stderr)
        sys.exit(3)

    exists = _git(repo, "show-ref", "--verify", "--quiet", f"refs/heads/{sync_branch}", check=False).returncode == 0
    if exists:
        if not args.retry:
            print(f"ERROR: Sync branch '{sync_branch}' already exists (pass --retry to recreate).", file=sys.stderr)
            sys.exit(4)
        cur_branch = _git(repo, "symbolic-ref", "--short", "HEAD").stdout.strip()
        if cur_branch == sync_branch:
            _git(repo, "checkout", base_branch)
        _git(repo, "branch", "-D", sync_branch)

    _git(repo, "checkout", "-b", sync_branch, base_sha)

    warnings = []
    # Check merge base between base_sha and target_sha
    mb = _git(repo, "merge-base", "HEAD", target_sha, check=False)
    if mb.returncode != 0:
        if not args.anchor_baseline:
            print(
                f"ERROR: No common Git ancestor between '{base_branch}' ({base_sha[:12]}) and upstream {target_sha[:12]}. "
                f"Re-run with --anchor-baseline to record an -s ours baseline anchor at {prev_up_sha[:12]} on the sync branch.",
                file=sys.stderr,
            )
            _git(repo, "checkout", base_branch)
            _git(repo, "branch", "-D", sync_branch)
            sys.exit(5)
        anchor = _git(
            repo,
            "merge",
            "--allow-unrelated-histories",
            "-s",
            "ours",
            "--no-ff",
            "-m",
            f"chore(sync): anchor upstream baseline {prev_up_sha[:12]}",
            prev_up_sha,
            check=False,
        )
        if anchor.returncode != 0:
            raise RuntimeError(f"Failed to anchor baseline {prev_up_sha}: {anchor.stderr.strip()}")
        warnings.append(
            f"Orphan repository history bridged cleanly using `-s ours` baseline anchor at upstream `{prev_up_sha[:12]}` before 3-way merge."
        )

    merge_res = _git(repo, "merge", "--no-commit", "--no-ff", target_sha, check=False)
    unmerged = [x.strip() for x in _git(repo, "diff", "--name-only", "--diff-filter=U", check=False).stdout.splitlines() if x.strip()]

    if merge_res.returncode != 0 or unmerged:
        conflicts = []
        for path in unmerged:
            path_features = [f["name"] for f in affected_features if path in f["overlapping_files"]]
            conflicts.append({
                "path": path,
                "security_sensitive": is_security_sensitive(path, cfg),
                "affected_features": path_features,
                "upstream_commits": find_commits_touching(repo, prev_up_sha, target_sha, path),
                "snippet": extract_conflict_snippet(repo, path),
            })
        if args.clean_on_conflict:
            _git(repo, "merge", "--abort", check=False)
        else:
            # Record conflict state commit without auto-resolving so it can be inspected/pushed if desired?
            # Leave unmerged in index unless --clean-on-conflict is explicitly set!
            pass
        report_file = args.report_md or os.path.join(repo, cfg.get("report_dir", "docs/reports/upstream-sync"), f"sync-{target_sha[:12]}.md")
        summary = {
            "has_updates": True,
            "state": "MERGE_CONFLICT",
            "timestamp_utc": now_utc,
            "upstream_html_url": _normalize_git_url(cfg["canonical_upstream_url"]),
            "previous_upstream_sha": prev_up_sha,
            "new_upstream_sha": target_sha,
            "previous_integration_sha": base_sha,
            "sync_head_sha": _git(repo, "rev-parse", "HEAD").stdout.strip(),
            "sync_branch": sync_branch,
            "commits": commits,
            "file_changes": changes,
            "shared_files": shared_files,
            "affected_features": affected_features,
            "security_sensitive_files": sec_files,
            "conflicts": conflicts,
            "warnings": warnings,
            "build_status": "blocked_by_conflict",
            "test_status": "blocked_by_conflict",
        }
        write_outputs(repo, summary, args.summary_json, report_file)
        print(f"MERGE_CONFLICT: {len(conflicts)} conflicting file(s) on {sync_branch}. Manual resolution required.")
        sys.exit(2)

    # Clean merge: update sync metadata inside the merge commit before finalizing commit
    cfg_rel = args.config if not os.path.isabs(args.config) else os.path.relpath(args.config, repo)
    cfg_abs = os.path.join(repo, cfg_rel)
    cfg["last_synced_upstream_sha"] = target_sha
    with open(cfg_abs, "w", encoding="utf-8", newline="\n") as f:
        json.dump(cfg, f, indent=2)
        f.write("\n")

    report_file = args.report_md or os.path.join(repo, cfg.get("report_dir", "docs/reports/upstream-sync"), f"sync-{target_sha[:12]}.md")
    prelim_summary = {
        "has_updates": True,
        "state": "MERGE_SUCCESSFUL",
        "timestamp_utc": now_utc,
        "upstream_html_url": _normalize_git_url(cfg["canonical_upstream_url"]),
        "previous_upstream_sha": prev_up_sha,
        "new_upstream_sha": target_sha,
        "previous_integration_sha": base_sha,
        "sync_head_sha": "pending_commit",
        "sync_branch": sync_branch,
        "commits": commits,
        "file_changes": changes,
        "shared_files": shared_files,
        "affected_features": affected_features,
        "security_sensitive_files": sec_files,
        "conflicts": [],
        "warnings": warnings,
        "build_status": "pending",
        "test_status": "pending",
    }
    write_outputs(repo, prelim_summary, "", report_file)
    files_to_stage = [cfg_rel]
    report_abs = os.path.abspath(report_file)
    repo_abs = os.path.abspath(repo)
    try:
        if os.path.commonpath([repo_abs, report_abs]) == repo_abs:
            files_to_stage.append(os.path.relpath(report_abs, repo_abs))
    except ValueError:
        pass
    _git(repo, "add", *files_to_stage)
    _git(repo, "commit", "--no-edit", "-m", f"chore(sync): merge official Telegram {up_branch} {target_sha[:12]}")
    final_head = _git(repo, "rev-parse", "HEAD").stdout.strip()
    prelim_summary["sync_head_sha"] = final_head
    write_outputs(repo, prelim_summary, args.summary_json, "")
    print(f"MERGE_SUCCESSFUL: {sync_branch} @ {final_head[:12]}")
    sys.exit(0)


if __name__ == "__main__":
    main()
