# P01 static reference extension / P03 readiness (2027-01-01)

This checkpoint describes acceptance coverage, not a new implementation. No production source, layout XML, secrets, endpoint, song assets or original binaries are uploaded. Source-level evidence is retained locally for the owner and final review.

## Results
- Rechecked all 17 candidate H37 JS module bytes against its locked ZIP.
- Extracted 167 distinct declared main layout view IDs, 6 palettes with 38 equal named color-token slots per palette, 48 theme backgrounds from earlier audit, 3 material modes, 18 motion families, 53 icon registry identifiers. These are declaration counts, not claims of actual runtime coverage.
- Active upgraded navigation takes precedence over older fallback layout; distinguish active controls from dormant definitions. Existing older native UI is not the visual authority.
- Added per-family, per-material and per-icon trace rows without changing previous IDs. Original 354-row ledger now has 428 entries; six previously broad P03 mappings now reference concrete source declarations (chrome/miniplayer, materials/font scale, icons/modals, motion, help, responsiveness).
- The P02 ledger records real test and emulator outcomes from run 53095555585. Byte reproducibility from a second independent build and full crash/ANR/export paths are not proven. No full P03 or device PASS.

## P03 verification requirements
| Group | Required automated or visual evidence |
|---|---|
| Main shell | Active four-route nav, header and conditional miniplayer; preserve shared state when switching; compare bounds (target <=2dp on matched display), all relevant text, custom icons, active states and touch areas. |
| Theme | Every color token, 48 backgrounds and three materials; persistence and re-entry, dark/light contrast; confirm actual visible output against reference. Theme change has a distinct reveal, not generic fade. |
| Motion | Every one of the 18 families appears in seeded test orders without immediate repeats; per-control displacement/scale, no double transform of nested cards, interruption/reversal preserves current geometry; no opacity-only substitute. Verify default enter/exit and distinct theme animation, plus rapid switching. |
| Custom windows | Modal stacking, visual preview, help, system back and cancellation; keyboard focus; open/close and restore original state. No default Material dialog substitution. |
| Orientation | Portrait/landscape, system inset/gesture navigation, font scale, long labels, reflow and correct restoration; screenshots and UI tree on matched size. |
| Stage shells | All three layouts with real state contract; stage-specific audio/particle behavior is tracked by P04-P06, not passed on a placeholder. |

## Remaining gate
- Existing screenshots are useful static reference but cannot establish the current H37 device transition timing, theme animation, lyric/FX dynamics or all current control paths. Local environment has no adb/emulator; prior public CI verified only the independent lab APK. Do not use production package/server for a public CI experiment.
- Obtain short current H37 screen capture (main/nav, visual settings, theme switch and back) without personal content; optionally include landscape. One recording, no new install. Further detailed A/B evidence will be collected at the designated phase, not requested for every stage.
- Continue P01 remaining semantic mapping and take P03 implementation only after key visual basis is available. No formal publication, no changes to original app or cloud.
