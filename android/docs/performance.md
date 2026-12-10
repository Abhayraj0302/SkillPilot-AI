# Android Performance Verification

## Release build and Compose compiler reports

Build the minified/profileable release variant with an HTTPS API base URL:

```sh
./gradlew -PRELEASE_API_BASE_URL=https://api.example.com/api/v1/ :app:assembleRelease
```

Compose compiler reports and metrics are written under `app/build/compose_compiler/` when Kotlin compilation runs. Review these alongside the release build and check generated APK size and R8 output.

## Baseline profile and benchmarks

Use a physical low-end Android device for measured startup and frame results. Install the release app on that device and sign into a test account if Dashboard navigation coverage is required; the benchmark does not contain credentials. Confirm the device is connected before running:

```sh
adb devices -l
./gradlew -PRELEASE_API_BASE_URL=https://api.example.com/api/v1/ :baselineprofile:connectedBenchmarkReleaseAndroidTest
./gradlew -PRELEASE_API_BASE_URL=https://api.example.com/api/v1/ :app:generateBaselineProfile
```

`StartupBenchmark` measures cold startup/first-frame timing over 10 iterations and warm dashboard scroll/tab navigation over 5 iterations. `BaselineProfileGenerator` visits the available top-level destinations. Inspect the generated profile under `app/src/main/` before committing it and rerun `:app:assembleRelease` to verify it is packaged.

Instrumentation tests use the same connected-device requirement:

```sh
./gradlew :app:connectedDebugAndroidTest
```

Do not treat emulator-only numbers as low-end device measurements. Record the device model, OS version, compilation mode, cold-start timing, and frame-time percentiles with benchmark results.