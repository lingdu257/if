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

## API 36 platform declaration audit
- SDK declaration audit run: https://github.com/lingdu257/if/actions/runs/48897133745 (success).
- Exact frozen DEX SHA verified; SDK android.jar SHA-256 d9eb9da824d9e247a352f570f01e1169e725b2954bca9e283a71786c59b59f9a.
- 672 archive member references and 272 platform member references resolved in their respective static audits; 944 total. SDK type audit: 100/107 present in SDK stubs.
- Remaining seven types classified by inspecting exact DEX annotation directories: EnclosingClass, EnclosingMethod, InnerClass, MemberClasses, Signature, SourceDebugExtension, Throws. All seven found with system annotation visibility 2; none appear in ordinary class/member declaration signatures. 90 unique annotation items in total.
- Scope: declaration and annotation metadata audit only, not exhaustive instruction-level verification or runtime invocation proof. No unresolved ordinary platform declaration types among these seven.
- Static declaration phase closed for unchanged hashes. Do not rerun these checks without a candidate or SDK change. Production host lifecycle, consent/revocation, existing V52 regression, performance, signing, and OTA gates remain open. No production modifications or activation.

## V52 business candidate delivery (2026-12-12)
The independently repaired V52 business candidate and R10 native diagnostic candidate are distinct frozen baselines, not an integrated application.
- Full business source: 954663 bytes, SHA-256 a0d7c0027283f48faa43f1231a1e3f98027ed7b34ccb5d03005edc5178f58ef6.
- AutoX project ZIP: 3274119 bytes, SHA-256 0425724b658c5c0c25f59fbd185e101d82edf2edbedf08f1dbdbaf9a980e35f8.
- Unsigned business APK: 69587976 bytes, SHA-256 8e1581aa1aa33dbc4ca2386f9bacf628a17c8a4e150fd45b41bb6f16beaf2fe4.
- Local JS signing tool: 8435 bytes, SHA-256 586b726c6a598a2398795bb750a4c8963a7743d58ecef39eb2b51d96b90d0ca4.
- Verification JSON: 1104 bytes, SHA-256 3f78ff380601daf5f16f346f655027caf3abeb3a4668e0956592651ec4ccc315.
All five private cloud delivery copies matched the local file SHA-256 in metadata readback. No private cloud URLs or signing material are published here. No build was triggered intentionally, no production channel changed.
Historical Task18 and Task19 reports explicitly retain incomplete safety/lifecycle and full-device regression gates. The Task06 R3 full host and Task19 R12/Task20 R1 source archive bytes were not recovered in the present inventory. Do not substitute the business-only source for that historical integrated candidate. Task20 remains open; no production signature, installation, remote session, or OTA acceptance.
