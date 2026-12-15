# Task20 R15 R11 Android 16 runtime QA checkpoint

## Frozen QA inputs and code change
- Base: pinned `task20-r4-local-preview.zip` plus verified `task20/r15-r11/r15-r11-android.patch.xz.b64`.
- Android 16 fix: `task20/r15-r11/android16-display-context-fix.patch`.
- Root cause: `AndroidEmergencyOrb.kt` called `createWindowContext(TYPE_APPLICATION_OVERLAY, ...)` on `applicationContext`, which has no associated display on Android 16.
- Fix: resolve `Display.DEFAULT_DISPLAY`, create a display-associated context with `createDisplayContext(display)`, then create the application-overlay window context. Keep the pre-Android-11 fallback.
- QA-only diagnostics are injected by the build workflow to capture constructor/start/stop state. They are not a production release build or a substitute for the versioned source patch.

## Verified GitHub runs
- Android build and artifact verification: https://github.com/lingdu257/if/actions/runs/49483197662 — success.
- Android 16 runtime QA (artifact reuse): https://github.com/lingdu257/if/actions/runs/49484214898 — success.
- Build artifact: Task20-R15-R11-Android-QA, artifact ID 16852945397.
- Runtime evidence: Task20-R15-R11-Android16-Runtime-Evidence, artifact ID 16852607889.
- Runtime target: Android 16 emulator, API 36.

## Runtime acceptance achieved
- App installed and launched; user-visible overlay permission flow opened and the app's overlay switch was enabled.
- `TYPE_APPLICATION_OVERLAY` emergency orb window created and reported as shown by WindowManager.
- Backup notification published.
- Emergency orb tap removed the overlay window.
- The active overlay is marked `FLAG_SECURE`; Android screenshot evidence therefore masks its view area as a black rectangle. WindowManager confirms the overlay is present, and the post-stop screenshot confirms that the masked area disappears. This is the intended screenshot-protection behavior, not a black drawable.
- Notification cancellation confirmed from app-side state: `present=false`, `outcome=CONFIRMED`, `ORB_STOP_FINISHED success=true safe=true`.
- Notification assertion checks the active `NotificationRecord`, not the persistent notification-channel label.
- Capture preview reached the Android MediaProjection consent UI.
- Consent was cancelled; `LocalCaptureService` was not started. Fail-closed cancellation check passed.
- Full runtime QA workflow completed successfully; no AndroidRuntime fatal exception was recorded.

## Test-harness corrections
- Kept the Android 16 emulator alive across the multi-step build workflow; cleanup moved to the final step.
- Overlay screenshot is blacked out by the window's `FLAG_SECURE`; the test therefore uses the live WindowManager frame when the accessibility node is not exposed.
- Notification cleanup is asynchronous; the test now polls the active notification record instead of matching the channel's persistent display name.
- Earlier red runs were diagnostic iterations; do not treat them as the final R11 result.

## Acceptance boundary / remaining work
- PASS: R15 R11 local preview build, Android 16/API 36 overlay creation, visible notification backup, user-initiated emergency stop, notification removal confirmation, MediaProjection consent cancellation and fail-closed service non-start.
- NOT VERIFIED: integration into the complete V52 host application, a real authorized screen-capture session, remote peer/session lifecycle, cross-device/OEM behavior, performance/60fps, production signing, installation, distribution or OTA.
- Candidate remains local-only QA; no production APK was modified or published.
- Task20 remains open pending host integration and remaining runtime/regression gates. Task21 has not started.
