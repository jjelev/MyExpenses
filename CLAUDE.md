# MyExpenses

<!-- Project instructions for Claude Code. Keep it short: only what the agent cannot infer from the code. -->

## Personal fork (public repo)

Upstream: https://github.com/mtotschnig/MyExpenses (GPLv3, remote `upstream`, push disabled),
releases are tags `rNNN`. This repo = an upstream release + **one** commit, `personal: fork setup`,
+ whatever features are in progress. History stays linear; never merge upstream.

What the personal commit changes:
- `LicenceHandler.kt`: the licence always reads as Professional, so nothing is ever locked. Upstream
  tests that set a lower licence and expect a lock (e.g. `LicenceHandlerTest`) fail on purpose.
- `CrashHandlerModule.kt`: no crash reports to upstream. That is the only telemetry to switch off:
  this build has no analytics, Firebase or ads (they live in modules that are not included).
- `myExpenses/build.gradle`: `ID_SUFFIX` / `APP_NAME` properties, so the dev app installs next to
  the stable one.
- `.github/workflows/build.yml` and this file.

To change any of these, amend that commit instead of adding another one.

Branches, each push builds and publishes a signed APK that Obtainium picks up:
- `dev` → "My Expenses Dev" (`org.totschnig.myexpenses.dev`), pre-release, test data only. A daily
  job rebases it onto the newest upstream release. Must be GitHub's default branch: scheduled jobs
  only run from there.
- `main` → "My Expenses" (`org.totschnig.myexpenses`), release, real data, used by several people.
  Always an earlier or equal point of `dev`; nothing updates it automatically.
- `feat/<name>` branches off `dev`.
- Inner loop: build variant `externDebug` → `org.totschnig.myexpenses.debug`.

Common tasks:
- Release stable: try the dev app, then `git push --force-with-lease origin dev:main`. To leave out
  unfinished work, push the last finished commit: `git push --force-with-lease origin <sha>:main`.
- Do not press GitHub's "Sync fork" on `main` or `dev`: it merges unreleased upstream code.
  Its database upgrades cannot be undone on a phone.
- After CI rebased dev: `git fetch origin && git switch dev && git pull --rebase`.
- Sync job reports a conflict: `git fetch upstream --tags`, then
  `git rebase --onto <new tag> <personal commit>^ dev`, resolve, build, and
  `git push --force-with-lease origin dev`.
- CI: `gh run list --limit 5`, `gh run view <id> --log-failed`, `gh run rerun <id>`; sync now:
  `gh workflow run build.yml`.
- Local builds need JDK 21 or newer (the Dropbox SDK is Java 21 bytecode).

Conventions for new personal features:
- New code goes in new files (e.g. package `org.totschnig.myexpenses.personal.*`) or a new
  module. Touch upstream files only with minimal hooks — large edits to existing files
  cause rebase conflicts forever.
- Never change `versionCode` — the app's upgrade/migration logic depends on it. CI only
  sets `versionName`.
- Respect the existing licence-gating style (`ContribFeature`) rather than bypassing it
  ad hoc in new code.

Security (this repo is public): never print, echo, cat or commit keystores (`*.jks`),
passwords, tokens or GitHub secrets; never add a CI step that echoes a secret; never commit
backups, exported CSV/QIF or database copies (real financial data); synthetic data only in
issues/commits.
