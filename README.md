# Kiteworks

A personal Play Store for my Android apps. The phone app reads `catalog/apps.json`, shows what
is installed, and downloads, verifies, and installs APKs straight from GitHub Releases.

The repo is two things side by side:

- `app/` — the Android client (Kotlin, Compose, no Hilt/Room/Firebase)
- `catalog/`, `apps/`, `scripts/` — the catalog and the Node script that builds it

## How the client works

- **Store / Updates tabs.** The Store lists every catalog app with Install / Update / Open
  worked out from `PackageManager` (installed versionCode vs catalog versionCode). Updates lists
  installed apps with a newer release and an Update all button.
- **Install flow.** Download to cache → SHA-256 check against the catalog → `PackageInstaller`
  session → Android's own confirm dialog. Downloads are verified before anything is handed to
  the installer; a mismatch shows "Checksum mismatch" and stops.
- **Permissions.** `REQUEST_INSTALL_PACKAGES` (user must allow "Install unknown apps" for
  Kiteworks once, the app sends them to that Settings page), `POST_NOTIFICATIONS` (asked at launch
  on Android 13+), and `<queries>` so installed launcher apps are visible on API 30+.
- **Background check.** WorkManager runs `UpdateCheckWorker` about once a day; if an installed
  app has a newer catalog version it posts one "N updates available" notification that opens
  the Updates tab. It never installs anything by itself.
- **Catalog cache.** `catalog/apps.json` is fetched with `If-None-Match` and cached in
  `filesDir`; if the network fails the cached copy stays on screen.
- Missing icons fall back to a monogram of the app's first letter.

Android does not allow silent installs or updates for a normal app: every install and update
ends with one tap in the system dialog. Updates only install over a copy signed with the same
keystore.

## Add an app to the catalog

Requirements: the repo is public and its newest release has exactly one `.apk` asset. Private
repos cannot be downloaded by devices without a token, and AABs cannot be installed directly.

1. Put an optional icon at `apps/<id>/icon.webp` and screenshots under `apps/<id>/`.
2. Add an entry to `catalog/sources.json`:

```json
{
  "id": "my-app",
  "repo": "mntramos/MyApp",
  "name": "My App",
  "category": "Tools",
  "tagline": "One line for the store list.",
  "description": ["Paragraph one.", "Paragraph two."],
  "icon": "apps/my-app/icon.webp",
  "screenshots": [{ "file": "apps/my-app/home.webp", "alt": "Describe the screen" }]
}
```

`icon` is optional (omit it for a monogram). Everything release-derived — versionName,
versionCode, minSdk, apkUrl, releaseUrl, sha256, size, publish date, release notes, prerelease
flag — is filled in by the script.

3. Run `npm run catalog`, then commit and push `catalog/apps.json` and any new files under
   `apps/`.

The script needs `gh` (logged in) and uses `aapt2` from the Android SDK. It uses the newest
release even when it is marked pre-release, refuses releases with zero or several `.apk`
assets, downloads each APK to check its versionCode and hash against GitHub's asset digest, and
writes nothing if any check fails. `raw.githubusercontent.com` caches files for up to 5
minutes, so a fresh catalog may take that long to reach devices.

## Release Kiteworks

1. Bump `val version` in `app/build.gradle.kts` (versionCode follows
   `major*1_000_000 + minor*10_000 + patch`), commit, push.
2. `./gradlew testDebugUnitTest assembleRelease` → `app/build/outputs/apk/release/kiteworks-release-<version>.apk`.
3. `gh release create v<version> app/build/outputs/apk/release/kiteworks-release-<version>.apk --title "Kiteworks <version>" --notes "…"`
4. `npm run catalog` and commit the updated `catalog/apps.json`. Kiteworks lists itself, so the
   next release shows up as an in-app update.

## Signing

Release builds are signed with `keystore/kiteworks.jks`; the passwords live in the git-ignored
`local.properties` (`RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`,
`RELEASE_KEY_PASSWORD`). Both are outside the repo on purpose. **Back them up**: losing either
means Kiteworks can never be updated in place, only reinstalled under a new signature.

## Checks

```bash
npm run catalog                        # validate sources, regenerate catalog/apps.json
./gradlew testDebugUnitTest            # app status decision tests
./gradlew assembleDebug assembleRelease
```
