# Task20 R15 R10 acceptance checkpoint

## Frozen local-only candidate
- DEX SHA-256: bb41ca790e6e933e89b47a8e8f4c57840b718f01cd409bcc46e3ab1cf9653e86
- 88764 bytes; 86 class definitions; 20 previously verified Kotlin symbols.
- Draft release 478048380, asset 864991004.
- Android regression: https://github.com/lingdu257/if/actions/runs/48768872068
- Read-only class compatibility diagnostic: https://github.com/lingdu257/if/actions/runs/48772302621
- Diagnostic APK SHA-256: bfc47a4c29cb380698db86c6b8b882acb95e88f4b99b6a9b3dcd95b2129a3193

## User device evidence
User supplied screenshot with exact result:
`R15_R10_ABI_EXACT_HOST_LINK_OK classes=86/86; types=10/10; no_init=true; API=36`.
This is evidence of class loading from the pinned merged host archive with no candidate initialization. The screenshot itself is not published.

## Acceptance boundaries
- PASS: offline stop regression, synthetic encoder/surface and worker release, local system overlay/notification release, shared offline fixture, fail-closed confirmation, stale status rejection, exact-host read-only class loading.
- NOT VERIFIED: actual host component lifecycle, permission/consent and stop behavior during real user-authorized sessions, complete host app behavior, performance, production installation/signing or OTA.
- Keep candidate unpublished. No production APK modification or production rollout.
- No duplicate emulator build or phone class-load check for unchanged candidate and host.
- Any revised candidate needs scoped regression and dependency review.
- Before any production acceptance: explicit per-session user authorization, visible activity indicator, immediate user-controlled disconnect, fail-closed cleanup, no silent restart, no persistent authorization, and existing V52 functional regression.
- Task20 remains open; Task21 not started.
