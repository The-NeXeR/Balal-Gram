#!/usr/bin/env python3
"""
Static security linter for GitHub Actions workflow files under .github/workflows/.
"""

import argparse
import glob
import os
import re
import sys
import yaml


UNSAFE_INTERP_RE = re.compile(r"\$\{\{\s*(?:github\.event\.|inputs\.)")
UNPINNED_USES_RE = re.compile(r"^[^@]+@(?:main|master|latest|v\d+)$")


def check_workflow(path: str):
    errors = []
    data = yaml.safe_load(open(path, "r", encoding="utf-8"))
    if not isinstance(data, dict):
        return [f"{path}: invalid YAML object"]

    # PyYAML parses bare `on:` as boolean True
    triggers = data.get("on", data.get(True, {}))
    if isinstance(triggers, dict) and "pull_request_target" in triggers:
        errors.append(f"{path}: pull_request_target is forbidden unless explicitly audited")

    if "permissions" not in data:
        errors.append(f"{path}: missing top-level least-privilege permissions block")

    if "concurrency" not in data:
        errors.append(f"{path}: missing top-level concurrency block")

    jobs = data.get("jobs", {})
    for job_name, job in jobs.items():
        if not isinstance(job, dict):
            continue
        for step in job.get("steps", []):
            if not isinstance(step, dict):
                continue
            uses = step.get("uses")
            if uses and UNPINNED_USES_RE.match(uses):
                errors.append(f"{path} ({job_name}): action '{uses}' should be pinned to a full commit SHA")
            run_cmd = step.get("run")
            if isinstance(run_cmd, str) and UNSAFE_INTERP_RE.search(run_cmd):
                errors.append(f"{path} ({job_name}): untrusted expression interpolation inside run step")
    return errors


def main():
    parser = argparse.ArgumentParser(description="Lint GitHub Actions workflows for security hardening")
    parser.add_argument("--repo", default=".")
    args = parser.parse_args()

    wf_dir = os.path.join(os.path.abspath(args.repo), ".github", "workflows")
    paths = sorted(glob.glob(os.path.join(wf_dir, "*.yml")) + glob.glob(os.path.join(wf_dir, "*.yaml")))
    if not paths:
        print(f"ERROR: No workflow files found in {wf_dir}", file=sys.stderr)
        sys.exit(1)

    all_errors = []
    for p in paths:
        all_errors.extend(check_workflow(p))

    if all_errors:
        for e in all_errors:
            print(f"ERROR: {e}", file=sys.stderr)
        sys.exit(1)
    print(f"All {len(paths)} GitHub Actions workflow(s) passed YAML & security lint.")


if __name__ == "__main__":
    main()
