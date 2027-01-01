# NativeQA public build lane — 2027-01-01
Scope: independent public lab branch, P02 offline startup only. No production source, APK, endpoints, patch signing material, user data or music included. Private parity evidence stays private; existing completed checks are retained in the original audit checkpoint. Public P02 changes are independently checked, not credited with old private test results. No Release, only Actions artifacts.
- Separate app ID top.jianpushibie.hymnstudio.nativeqa; debug lab key; no network/storage permissions. No real playback or production UI is claimed.
- Previous private experiment had successful compile, unit/lint and identity checks; emulator step was still running at switch. No further private builds requested.
- Public P02 build: run static isolation, pure log rotation unit tests, lint, debug assembly, APK identity checks and API36 install/lifecycle. Only successful run yields a test APK; no P03 until reference and P02 gates met.
- Remaining P01 issue: device visual dynamic evidence and complete semantic mappings; no production data or private source published. Freeze P10 after full parity and final review.

## Public build checkpoint
- Public repo: lingdu257/if; isolated branch native-v53-lab-20270101; base public main a75f59231f29d85a1676e1075101979cf8f8684e.
- P02 source commit 7f9796cc4f99ed437f14bed630b4c1d3a7bd7ba4; CI https://github.com/lingdu257/if/actions/runs/53095555585 (job 164416620701). Checkout/source isolation/JDK17 passed; SDK provisioning in progress. Continue this run; do not rerun successful jobs; no verified public APK yet.
- Public P02 uses independently authored log policy and boundary unit tests; previous private lyric parser is deliberately not included. Original source parity audit remains preserved without publishing protected/private source.
- Baseline evidence: official 5501 APK bytes match official GitHub digest; source entry and 21 modules locked. Device H37 user-confirmed. Signed public manifest sequence 36 verified with embedded RSA key; all 17 payload modules match source H37, not H36. No production release or server modification. P01 source baseline resolved; semantic and visual gates remain open. P03–P10 pending.
- On success download Actions artifact and evidence, verify actual manifest/package/signature/SHA, record PASS-A/PASS-E separately. If failure inspect first failing step/log before targeted correction. Stop at P10 for user review.
