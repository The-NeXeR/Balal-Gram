import json
import os
import subprocess
import sys
import tempfile
import unittest

REPO_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SCRIPTS_DIR = os.path.join(REPO_ROOT, "scripts")
SYNC_SCRIPT = os.path.join(SCRIPTS_DIR, "sync_upstream.py")


def git(cwd, *args, check=True):
    res = subprocess.run(
        ["git", "-C", cwd, *args],
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
    )
    if check and res.returncode != 0:
        raise AssertionError(f"git {' '.join(args)} failed in {cwd}: {res.stderr or res.stdout}")
    return res


def init_shared_repos(tmp):
    """Creates bare upstream + downstream repos sharing common base history."""
    up_work = os.path.join(tmp, "up_work")
    up_bare = os.path.join(tmp, "up_bare.git")
    down = os.path.join(tmp, "down")
    os.makedirs(up_work)
    git(tmp, "init", "--bare", up_bare)
    git(up_work, "init", "-b", "master")
    git(up_work, "config", "user.name", "Tester")
    git(up_work, "config", "user.email", "test@example.com")

    os.makedirs(os.path.join(up_work, "src"))
    base_core = ["class Core {"] + [f"  int pad{i}() {{ return {i}; }}" for i in range(1, 14)] + ["  int v() { return 1; }", "}"]
    open(os.path.join(up_work, "src", "Core.java"), "w").write("\n".join(base_core) + "\n")
    open(os.path.join(up_work, "src", "ToDelete.java"), "w").write("class ToDelete {}\n")
    open(os.path.join(up_work, "src", "ToRename.java"), "w").write("class ToRename {}\n")
    git(up_work, "add", "-A")
    git(up_work, "commit", "-m", "upstream baseline")
    base_sha = git(up_work, "rev-parse", "HEAD").stdout.strip()
    git(up_work, "remote", "add", "origin", up_bare)
    git(up_work, "push", "-u", "origin", "master")

    git(tmp, "clone", up_bare, down)
    git(down, "checkout", "-B", "master")
    git(down, "config", "user.name", "Tester")
    git(down, "config", "user.email", "test@example.com")
    git(down, "remote", "add", "telegram", up_bare)

    # Copy sync scripts & minimal config into downstream
    os.makedirs(os.path.join(down, ".github"), exist_ok=True)
    os.makedirs(os.path.join(down, "scripts"), exist_ok=True)
    for fn in ("sync_upstream.py", "generate-sync-report.py"):
        src_p = os.path.join(SCRIPTS_DIR, fn)
        open(os.path.join(down, "scripts", fn), "w", encoding="utf-8").write(open(src_p, encoding="utf-8").read())

    cfg = {
        "schema_version": 1,
        "canonical_upstream_url": up_bare,
        "upstream_remote": "telegram",
        "upstream_branch": "master",
        "last_synced_upstream_sha": base_sha,
        "integration_branch": "master",
        "sync_branch_prefix": "upstream-sync/",
        "report_dir": "docs/reports/upstream-sync",
        "customizations_registry": ".github/customizations-registry.json",
        "protected_branches": ["master", "main"],
        "security_sensitive_paths": ["src/SecurityCore.java"],
    }
    open(os.path.join(down, ".github", "upstream-sync.json"), "w", encoding="utf-8").write(json.dumps(cfg, indent=2))
    reg = {
        "features": [
            {
                "id": "custom_core",
                "name": "Custom Core Feature",
                "risk": "high",
                "custom_files": ["src/BalalCustom.java"],
                "modified_upstream_files": ["src/Core.java"],
            }
        ]
    }
    open(os.path.join(down, ".github", "customizations-registry.json"), "w", encoding="utf-8").write(json.dumps(reg, indent=2))
    open(os.path.join(down, "src", "BalalCustom.java"), "w").write("class BalalCustom {}\n")
    git(down, "add", "-A")
    git(down, "commit", "-m", "balal custom setup")
    return up_work, up_bare, down, base_sha


def run_sync(repo, *extra):
    return subprocess.run(
        [sys.executable, os.path.join(repo, "scripts", "sync_upstream.py"), "--repo", repo, "--allow-custom-remote", *extra],
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
    )


class UpstreamSyncTests(unittest.TestCase):
    def test_01_no_upstream_changes(self):
        with tempfile.TemporaryDirectory() as tmp:
            _, _, down, _ = init_shared_repos(tmp)
            sjson = os.path.join(tmp, "summary.json")
            res = run_sync(down, "--summary-json", sjson)
            self.assertEqual(res.returncode, 0, res.stderr)
            s = json.load(open(sjson))
            self.assertFalse(s["has_updates"])
            self.assertEqual(s["state"], "UP_TO_DATE")

    def test_02_upstream_only_mytelegram_preserved_add_delete_rename_multi_commit(self):
        with tempfile.TemporaryDirectory() as tmp:
            up_work, _, down, base_sha = init_shared_repos(tmp)
            # Multiple upstream commits: add, modify upstream-only, delete, rename, security-sensitive
            open(os.path.join(up_work, "src", "UpstreamOnly.java"), "w").write("class UpstreamOnly {}\n")
            git(up_work, "add", "-A")
            git(up_work, "commit", "-m", "add upstream-only")

            os.remove(os.path.join(up_work, "src", "ToDelete.java"))
            git(up_work, "mv", "src/ToRename.java", "src/Renamed.java")
            open(os.path.join(up_work, "src", "SecurityCore.java"), "w").write("class SecurityCore {}\n")
            git(up_work, "add", "-A")
            git(up_work, "commit", "-m", "delete, rename, security")
            git(up_work, "push", "origin", "master")
            new_sha = git(up_work, "rev-parse", "HEAD").stdout.strip()

            sjson = os.path.join(tmp, "summary.json")
            rmd = os.path.join(tmp, "report.md")
            res = run_sync(down, "--summary-json", sjson, "--report-md", rmd)
            self.assertEqual(res.returncode, 0, res.stderr)
            s = json.load(open(sjson))
            self.assertEqual(s["state"], "MERGE_SUCCESSFUL")
            self.assertEqual(len(s["commits"]), 2)
            self.assertEqual(s["new_upstream_sha"], new_sha)
            self.assertIn("src/SecurityCore.java", s["security_sensitive_files"])
            # Check custom file preserved and upstream add/delete/rename applied
            self.assertTrue(os.path.exists(os.path.join(down, "src", "BalalCustom.java")))
            self.assertTrue(os.path.exists(os.path.join(down, "src", "UpstreamOnly.java")))
            self.assertFalse(os.path.exists(os.path.join(down, "src", "ToDelete.java")))
            self.assertTrue(os.path.exists(os.path.join(down, "src", "Renamed.java")))
            report_txt = open(rmd, encoding="utf-8").read()
            self.assertIn("SECURITY-SENSITIVE", report_txt)
            self.assertIn(base_sha[:12], report_txt)

            # Duplicate attempt on same branch without --retry must fail cleanly (exit 4)
            git(down, "checkout", "master")
            dup = run_sync(down)
            self.assertEqual(dup.returncode, 4)

            # With --retry succeeds
            retried = run_sync(down, "--retry")
            self.assertEqual(retried.returncode, 0, retried.stderr)

    def test_03_non_conflicting_shared_file_and_feature_impact_report(self):
        with tempfile.TemporaryDirectory() as tmp:
            up_work, _, down, _ = init_shared_repos(tmp)
            core_path = os.path.join(down, "src", "Core.java")
            down_lines = open(core_path).read().splitlines()
            open(core_path, "w").write("\n".join(down_lines[:-1] + ["  int balal() { return 42; }", "}"]) + "\n")
            git(down, "add", "src/Core.java")
            git(down, "commit", "-m", "balal adds method at bottom")

            up_core = os.path.join(up_work, "src", "Core.java")
            up_lines = open(up_core).read().splitlines()
            open(up_core, "w").write("\n".join(["// upstream header comment"] + up_lines) + "\n")
            git(up_work, "add", "src/Core.java")
            git(up_work, "commit", "-m", "upstream comment on Core top")
            git(up_work, "push", "origin", "master")

            sjson = os.path.join(tmp, "summary.json")
            res = run_sync(down, "--summary-json", sjson)
            self.assertEqual(res.returncode, 0, res.stderr)
            s = json.load(open(sjson))
            self.assertEqual(s["state"], "MERGE_SUCCESSFUL")
            self.assertIn("src/Core.java", s["shared_files"])
            self.assertTrue(any(f["id"] == "custom_core" for f in s["affected_features"]))

    def test_04_conflicting_changes_blocked_and_reported(self):
        with tempfile.TemporaryDirectory() as tmp:
            up_work, _, down, _ = init_shared_repos(tmp)
            open(os.path.join(down, "src", "Core.java"), "w").write("class Core { int v() { return 999; } }\n")
            git(down, "add", "src/Core.java")
            git(down, "commit", "-m", "balal changes v()")

            open(os.path.join(up_work, "src", "Core.java"), "w").write("class Core { int v() { return 2; } }\n")
            git(up_work, "add", "src/Core.java")
            git(up_work, "commit", "-m", "upstream changes v()")
            git(up_work, "push", "origin", "master")

            sjson = os.path.join(tmp, "summary.json")
            rmd = os.path.join(tmp, "conflict-report.md")
            res = run_sync(down, "--clean-on-conflict", "--summary-json", sjson, "--report-md", rmd)
            self.assertEqual(res.returncode, 2)
            s = json.load(open(sjson))
            self.assertEqual(s["state"], "MERGE_CONFLICT")
            self.assertEqual(len(s["conflicts"]), 1)
            self.assertEqual(s["conflicts"][0]["path"], "src/Core.java")
            self.assertIn("<<<<<<<", s["conflicts"][0]["snippet"])
            # BalalGram's Core.java intact after --clean-on-conflict
            self.assertIn("999", open(os.path.join(down, "src", "Core.java")).read())
            self.assertIn("Custom Core Feature", open(rmd, encoding="utf-8").read())

    def test_05_safety_guards_dirty_detached_missing_invalid_remote(self):
        with tempfile.TemporaryDirectory() as tmp:
            _, _, down, _ = init_shared_repos(tmp)

            # Dirty working tree must never be discarded
            dirty_file = os.path.join(down, "src", "Core.java")
            open(dirty_file, "w").write("DIRTY_UNCOMMITTED\n")
            r_dirty = run_sync(down)
            self.assertNotEqual(r_dirty.returncode, 0)
            self.assertEqual(open(dirty_file).read(), "DIRTY_UNCOMMITTED\n")
            git(down, "checkout", "--", "src/Core.java")

            # Detached HEAD rejected cleanly
            head_sha = git(down, "rev-parse", "HEAD").stdout.strip()
            git(down, "checkout", head_sha)
            r_det = run_sync(down)
            self.assertNotEqual(r_det.returncode, 0)
            git(down, "checkout", "master")

            # Missing remote rejected
            git(down, "remote", "remove", "telegram")
            r_miss = run_sync(down)
            self.assertNotEqual(r_miss.returncode, 0)

            # Unauthorized third-party upstream URL rejected when --allow-custom-remote is NOT passed
            git(down, "remote", "add", "telegram", "https://github.com/forkgram/TelegramAndroid.git")
            r_bad = subprocess.run(
                [sys.executable, os.path.join(down, "scripts", "sync_upstream.py"), "--repo", down],
                capture_output=True, text=True,
            )
            self.assertEqual(r_bad.returncode, 3)

    def test_06_orphan_history_anchor_baseline(self):
        with tempfile.TemporaryDirectory() as tmp:
            up_work, up_bare, down, base_sha = init_shared_repos(tmp)
            # Convert downstream into an orphan root commit preserving same tree
            orphan_down = os.path.join(tmp, "orphan_down")
            os.makedirs(orphan_down)
            git(orphan_down, "init", "-b", "master")
            git(orphan_down, "config", "user.name", "Tester")
            git(orphan_down, "config", "user.email", "test@example.com")
            for root, dirs, files in os.walk(down):
                if ".git" in dirs:
                    dirs.remove(".git")
                for fn in files:
                    src = os.path.join(root, fn)
                    rel = os.path.relpath(src, down)
                    dst = os.path.join(orphan_down, rel)
                    os.makedirs(os.path.dirname(dst), exist_ok=True)
                    open(dst, "wb").write(open(src, "rb").read())
            git(orphan_down, "add", "-A")
            git(orphan_down, "commit", "-m", "orphan import")
            git(orphan_down, "remote", "add", "telegram", up_bare)

            # Upstream adds a new commit after baseline
            open(os.path.join(up_work, "src", "NewFromUpstream.java"), "w").write("class NewFromUpstream {}\n")
            git(up_work, "add", "src/NewFromUpstream.java")
            git(up_work, "commit", "-m", "post-orphan upstream")
            git(up_work, "push", "origin", "master")

            # Without --anchor-baseline must refuse safely (exit 5)
            r_no_anchor = run_sync(orphan_down)
            self.assertEqual(r_no_anchor.returncode, 5)
            git(orphan_down, "checkout", "master")

            # With --anchor-baseline cleanly anchors and merges
            sjson = os.path.join(tmp, "orphan-summary.json")
            r_anchor = run_sync(orphan_down, "--anchor-baseline", "--summary-json", sjson)
            self.assertEqual(r_anchor.returncode, 0, r_anchor.stderr)
            s = json.load(open(sjson))
            self.assertEqual(s["state"], "MERGE_SUCCESSFUL")
            self.assertTrue(os.path.exists(os.path.join(orphan_down, "src", "NewFromUpstream.java")))
            self.assertTrue(os.path.exists(os.path.join(orphan_down, "src", "BalalCustom.java")))


if __name__ == "__main__":
    unittest.main()
