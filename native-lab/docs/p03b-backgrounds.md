# P03-B: 48 H37 theme backgrounds
Reference source: locked hotfix H37 apk_theme_backgrounds.js (owner workspace)
Translated math function section SHA256: 1d18035a294c110455b4cae6d84eb2b5dac913fdb962892037867803fd922bb0.
- Pure Kotlin scene program and native software Canvas backend preserve drawing order, colors, deterministic RNG, paths, gradients, transforms and float boundary. Source command fixtures record typed float32 arguments and paint state. All 48 × 3 viewport dimensions asserted by hash and operation counts. This checks command equality, not pixel equivalence or screen performance.
- Source manager selection, persistence, fixed/random/song/reroll, and bake rules covered by source-run fixture. Lab settings are local to the separate test app.
- UI uses an async baked ImageView beneath controls, original center-crop and dimension signature; selection/preview choices preserve original names, preview card proportions, 2.4s change, confirm vs cancel. Parent settings design, actual song-change binding, reveal synchronization and translucent card fidelity remain unverified. The other sixteen visual menu groups are not yet implemented.
- Debug CI builds only isolated public branch; no network requested by application, official package, APK release or server operations. Compare unit tests, Lint, APK identity, Android 16 smoke. The smoke asserts actual visible background journal signals for cyber and warm; 48 raster comparisons and all preview interactions are additional open gates.
- Reference regeneration:
  python3 native-lab/qa/reference/translate_wallpaper.py /path/to/apk_theme_backgrounds.js
  node native-lab/qa/reference/record_wallpaper_source.js /path/to/apk_theme_backgrounds.js
  Review generator output and compare fixtures against the locked source; never run a whole arbitrary downloaded script in Android.
