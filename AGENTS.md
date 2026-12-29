# Codex project handoff instructions

This repository is an existing Android project. Continue from the current code and commit history; do not recreate it from scratch.

## Product goal
Build an Android Dou Dizhu (斗地主) card-tracking and decision-support assistant. It should provide one recommended play, but must never automatically click, play cards, or otherwise control the game.

## User constraints
- The user is not a programmer. Prefer making complete, tested changes directly in this repository rather than asking them to edit snippets.
- Target Android 14 / vivo X100 Ultra; keep compatibility broad where practical.
- Keep processing and data local where practical.
- Keep recurring infrastructure costs near zero; prefer GitHub Actions free runners.
- The first visual adapter is for the user's blue-table Dou Dizhu game. Do not claim universal platform compatibility without testing real screenshots from each platform.
- Screen capture must use Android's official MediaProjection consent flow. Never capture secretly or bypass user permission.
- The user makes the final move manually; no game automation.

## Work method
1. Inspect the repository, recent commits, Gradle configuration, and current GitHub Actions runs before changing code.
2. Run unit tests and assembleDebug after meaningful changes.
3. Fix failures before adding more features. Do not claim a build passed unless the workflow or local build confirms it.
4. Add tests for rules and probability logic. Validate all card combinations against the agreed 54-card, three-player ruleset.
5. Implement in stages: rules/tests; tracker; opponent probability model; legal AI candidate generation and ranking; MediaProjection capture; overlay; image/card recognition; blue-table layout calibration.
6. Keep permissions transparent and request runtime/system consent where Android requires it.
7. Preserve existing functionality. Avoid unverified dependencies and expensive hosted services.
8. Commit coherent changes with descriptive messages. Summarize changed files, test results, build status, remaining limitations, and the exact APK artifact link when available.
9. If a user decision, device permission, or live-game screenshot is required, stop at that dependency and ask one concise question.

## Important technical caution
The existing implementation is an early prototype, not a finished or fully validated AI. Treat current card parsing, airplane/wings classification, tracker event ordering, opponent-hand sampling, and AI candidate coverage as needing tests and review. Do not describe heuristic output as mathematically optimal until proven.

## Delivery
The intended deliverable is an installable debug APK from the GitHub Actions artifact. Explain that the user must install it and grant Android permissions on their phone for on-device validation.
