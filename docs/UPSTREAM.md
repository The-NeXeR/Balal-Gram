# Official Upstream Architecture (`telegram` Remote)

## Primary Upstream Policy

- **Sole Primary Upstream:** Official Telegram Android at `https://github.com/TelegramMessenger/Telegram-Android.git` (canonical redirect of `https://github.com/DrKLO/Telegram`).
- **Rule:** Other third-party clients (Forkgram, exteraGram, AyuGram, Cherrygram, etc.) are strictly forbidden as automated Git upstreams or merge remotes. Any feature inspired by another client must be reviewed, adapted cleanly into Java 8 under `org.telegram.messenger.balalgram.*`, and documented individually.

## Git Remotes

| Remote | URL | Purpose |
|---|---|---|
| `origin` | `https://github.com/The-NeXeR/Balal-Gram.git` | BalalGram development, CI, and GitHub Releases |
| `telegram` | `https://github.com/TelegramMessenger/Telegram-Android.git` | Read-only official upstream core |

Configure locally if missing:

```bash
git remote add telegram https://github.com/TelegramMessenger/Telegram-Android.git
git fetch telegram master
```

## Branch Strategy

| Branch | Purpose | Automation Policy |
|---|---|---|
| `master` | Stable & primary integration branch (`origin` HEAD) | Protected; PRs + green CI required; no direct sync pushes |
| `development` (optional) | Pre-release integration staging if adopted later | Accepts PRs from `upstream-sync/*` and `feature/*` |
| `upstream-sync/<short-sha>` | Candidate official Telegram merge created by `sync_upstream.py` | Created automatically per upstream target SHA; reviewed via PR |
| `feature/*` | Independent BalalGram features | Merged via PR into integration branch |
| `release/*` | Optional release stabilization | Built & tagged by approved maintainers |

## Checking for Updates Without Modifying Working Tree

```bash
python3 scripts/sync_upstream.py --repo . --check-only --summary-json sync-check.json
# or on Unix/Git Bash:
./scripts/check-upstream.sh
```
