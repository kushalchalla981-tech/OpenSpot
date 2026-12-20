# Releasing OpenSpot for Android

A version tag starts [Release Android](../.github/workflows/release-android.yml). It publishes signed arm64, armv7, x86_64 and universal APKs plus SHA256SUMS and android.json to the same GitHub release as Windows.

## Version

Gradle reads the version name from src-tauri/tauri.conf.json. The version code is
`(major * 1000000 + minor * 10000 + patch * 100 + stage) * 100 + revision`.
Stage is 99 for stable and the candidate number for prereleases. Keep minor and patch below 100.
Use release-revision.txt values 1 through 99, increasing for each refresh of a tag.
Reset to 1 when the public version increases. Version 1.0.4 revision 1 uses code 100049901.

## The signing key

The release job requires OPENSPOT_ANDROID_KEYSTORE (base64 PKCS12, alias openspot) and
OPENSPOT_ANDROID_PASSWORD (store and key password). Keep protected backups outside Git.
The APK certificate SHA-256 checked by scripts/ci/android-dist.sh is
`79da1c5479d038034b32233f00dc777141adfb5dcae30da2fe4f44faeb0be79b`.

Older builds used temporary debug keys. Never advise uninstalling without a verified backup.
The first permanent-key build cannot replace those APKs in place. Keep the same application ID
and signing key for all subsequent releases.

## Build and test in the cloud

[`android.yml`](../.github/workflows/android.yml): Actions › Android › Run workflow, or push a
branch named `ci/android…`. On Linux it builds the Rust core for all three ABIs in release, runs
the JVM unit tests, builds the release and debug APKs (per ABI + universal), checks signature,
ABIs, 16 KB alignment and size, then on x86_64 emulators (API 35 and API 26) runs the core's live
instrumented test and `scripts/verify-android-playback.sh`. Each emulator job keeps the logcat,
the core's log, `encore.log`, screenshots and the test reports as an artifact. Run it on the
commit before tagging: a release build does not run the emulator tests.

## Local release build

```bash
scripts/build-android-core.sh --abi arm64-v8a --release       # a Mac builds arm64; CI builds all three
set -a; . ~/.android-keys/openspot-release.properties; set +a  # ANDROID_KEYSTORE_FILE, …_PASSWORD, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD
(cd android && ./gradlew :app:assembleRelease -PabiSplits=arm64-v8a)
ABIS=arm64-v8a REQUIRE_RELEASE_KEY=true scripts/ci/android-dist.sh "$(jq -r .version src-tauri/tauri.conf.json)" ../dist
```

The four values are read from the environment or from Gradle properties (`-P…`,
`~/.gradle/gradle.properties`). Without `ANDROID_KEYSTORE_FILE` a release build is debug-signed.
Without `-PabiSplits` there is one APK with whatever ABIs are in `android/core/src/main/jniLibs`.

## In-app updates

Settings ? About ? Check for updates reads
https://github.com/kushalchalla981-tech/OpenSpot/releases/latest/download/android.json.
The feed names the version, revision and release assets. A newer build offers the matching ABI
or universal APK. The installer checks SHA256SUMS, the package ID, the installed signing
certificate and the increasing version code before asking Android to update the app.
Only temporary downloads in cache/updates are cleaned. Never clear user storage during testing.

## If a run fails

- **Tag does not match the app version**: as for the other platforms (docs/RELEASING.md).
- **"not signed with the production key"**: the secrets hold another keystore; set them again.
- **Over the size budget**: `MAX_ABI_MB` / `MAX_UNIVERSAL_MB` in `scripts/ci/android-dist.sh`.
- **Emulator tests**: download the `android-emulator-api<N>` artifact (`core-test-log.txt`,
  `playback-*.txt`, the screenshots). Both tests are live against YouTube; re-run once before digging.
