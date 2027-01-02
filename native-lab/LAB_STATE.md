# NativeQA public build lane — 2027-01-01
Scope: independent public lab branch, P02 offline startup only. No production source, APK, endpoints, patch signing material, user data or music included. Private parity evidence stays private; existing completed checks are retained in the original audit checkpoint. Public P02 changes are independently checked, not credited with old private test results. No Release, only Actions artifacts.
- Separate app ID top.jianpushibie.hymnstudio.nativeqa; debug lab key; no network/storage permissions. No real playback or production UI is claimed.
- Previous private experiment had successful compile, unit/lint and identity checks; emulator step was still running at switch. No further private builds requested.
- Public P02 build: run static isolation, pure log rotation unit tests, lint, debug assembly, APK identity checks and API36 install/lifecycle. Only successful run yields a test APK; no P03 until reference and P02 gates met.
- Remaining P01 issue: device visual dynamic evidence and complete semantic mappings; no production data or private source published. Freeze P10 after full parity and final review.

## Public build checkpoint
- Public repo: lingdu257/if; isolated branch native-v53-lab-20270101; base public main a75f59231f29d85a1676e1075101979cf8f8684e.
- P02 source commit 7f9796cc4f99ed437f14bed630b4c1d3a7bd7ba4; CI https://github.com/lingdu257/if/actions/runs/53095555585 (job 164416620701). Completed successfully. Artifact and evidence independently downloaded and checked; see result below. Do not rerun this completed source commit.
- Public P02 uses independently authored log policy and boundary unit tests; previous private lyric parser is deliberately not included. Original source parity audit remains preserved without publishing protected/private source.
- Baseline evidence: official 5501 APK bytes match official GitHub digest; source entry and 21 modules locked. Device H37 user-confirmed. Signed public manifest sequence 36 verified with embedded RSA key; all 17 payload modules match source H37, not H36. No production release or server modification. P01 source baseline resolved; semantic and visual gates remain open. P03–P10 pending.
- On success download Actions artifact and evidence, verify actual manifest/package/signature/SHA, record PASS-A/PASS-E separately. If failure inspect first failing step/log before targeted correction. Stop at P10 for user review.

## P02 result — verified 2027-01-01
- PASS-A: source isolation, dependency/build provisioning, 2 unit tests (0 failed), Lint (0 errors, 7 warnings), debug APK build and identity checks.
- PASS-E: Android 16/API36 emulator installation, cold launch, background/foreground lifecycle, process remains alive, structured lifecycle logs, empty crash report.
- APK artifact: https://github.com/lingdu257/if/actions/runs/53095555585/artifacts/18384555656 ; evidence artifact: https://github.com/lingdu257/if/actions/runs/53095555585/artifacts/18383349013 . Links expire with Actions retention; hashes remain recorded.
- APK SHA256 3e30469391ac708fd9903a13a6e3934e3abb4afbb12dbfdd8901129c6333089d; 884438 bytes. Separate test package top.jianpushibie.hymnstudio.nativeqa, versionCode 1, versionName 0.1.0-P02-lab, minSDK 24, targetSDK 36, debug v2 signature, no requested permissions, no native .so. No Release.
- Artifact ZIP SHA256 8887b1d0ddda1f250d475e69a1a310277e442b755ea7e8c8f995d36a45dbef5e; evidence ZIP SHA256 7d02349ebb4b34208950fe689ebd14b4b829e188324ff7ec477b65d90e536a88. APK inside artifact separately hash-checked against the CI report.
- Cold launch 3121 ms, hot resume 478 ms, emulator only; no device performance claim. Lint warnings: two SDK version notices, backup extraction rules, missing test icon, three text localization notices. Track backup/branding/localization before feature build. Detailed diagnostics for future audio, GPU, patch lifecycle, ANR and native termination remain feature-integration acceptance items; startup logs are verified, not those future paths.
- P02 startup gate passed, no device install requested. P01 source identity established; remaining visual and semantic evidence OPEN. P03 visual implementation gate not claimed passed or started. Next: finish trace mappings, gather current stable reference (short recording of navigation/transition, screenshots as needed; no new APK, no production writes). Continue P03 afterward; no P04+ until P03 gate. Real-device parity remains UNVERIFIED.

## P01 reference extension — 2027-01-01
- Static source audit advanced; verified 17 candidate ZIP module bytes, recorded 167 declared R7 main view IDs, 6 palettes x 38 color slots, 3 material modes, 18 motion families, 53 icon IDs. Existing 48-background inventory retained. Ledger 354 -> 428 rows; all six formerly broad P03 mappings narrowed to concrete declarations.
- Readiness and acceptance checklist: [P03 reference checkpoint](docs/p03-reference-checkpoint.md). No production code/data uploaded. Reproducible independent rebuild and full diagnostic export/ANR/native-death tests remain unverified; P02 startup gate still verified.
- P01 dynamic reference remains blocked; P03 implementation not begun. Current stable H37 navigation/visual/theme/back capture is the next external input. No need to install P02. No fresh CI build for this docs-only checkpoint.

## Owner instruction / P03-A implementation — 2027-01-02
- Owner explicitly requires source-first functional preservation without asking for old-device recording. Source-based development proceeds; runtime visual A/B remains unverified and is not waived for final parity. P03-A is a partial increment, not a P03 pass.
- Native R7 main layout (144 expanded UI IDs); 6 exact palettes with 38 slots each; 53 mono + 39 colored icon command sets; 18-family motion math and 72 golden rows generated from actual pure H37 JS. Added native interactions and test-only diagnostics. Runtime-dependent features not implemented remain explicitly deferred.
- See [P03-A scope, tests and remaining work](docs/p03a-implementation.md). Build/CI result pending. Continue exactly from P03-A after checks, not P04. No Release, no official APK or cloud modifications.
