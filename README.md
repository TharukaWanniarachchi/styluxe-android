# STYLUXE Android app — build the APK

This is a small native Android app that runs the STYLUXE web app inside it, so the
Samsung gets a real installable app. An APK installs **permanently** — no 7-day
expiry like iPhone sideloading.

You build it once in **Android Studio** (free). No coding needed.

## Build it

1. Install **Android Studio** from https://developer.android.com/studio (free).
2. **Open** this `STYLUXE-Android` folder in Android Studio (File → Open). Let it
   finish "Gradle sync" the first time (it downloads what it needs — needs internet
   and a few minutes).
3. Menu **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. When it finishes, click **locate** in the popup. The file is:
   `app/build/outputs/apk/debug/app-debug.apk`

**Easier: let GitHub build it.** Every push to this repo builds the app automatically.
Open the **Actions** tab, click the latest run, and download **STYLUXE-apk**.
Those builds are signed with the STYLUXE key (repo secrets
`STYLUXE_KEYSTORE_BASE64` and `STYLUXE_KEYSTORE_PASSWORD`), so they install over the
existing app without uninstalling. Keep a private backup of the key file — if it is
lost, the next update needs an uninstall.

## Put it on the Samsung

1. Send the APK (`STYLUXE.apk` from GitHub, or `app-debug.apk`) to the phone (USB, email, Google Drive, or WhatsApp).
2. Tap it on the phone to install. Android will ask to **allow installing from this
   source** the first time — allow it, then install.
3. Open **STYLUXE**, go to **⚙️ Settings → Sync between devices**, and enter the
   same **Project ID** and **Web API Key** you used for the iPhone.

That's it — it stays installed and syncs with the iPhone.

## Notes

- **Updating later:** if the app changes, replace `app/src/main/assets/index.html`
  with the new web app file and rebuild the APK.
- **Internet:** needed only for syncing. The PDF engine (`jspdf.umd.min.js`) is
  bundled in `assets/`, so PDFs work offline. Keep that file next to `index.html`
  when you replace it (the web copy falls back to loading it online).
- **Package name:** `com.styluxe.app`. Change it in `app/build.gradle` +
  `AndroidManifest`/`MainActivity` only if you ever publish to the Play Store.
- **Play Store (optional, later):** to publish, you'd create a signed release build
  and a Play Console account ($25 one-time). Not needed to use it on your own phones.
