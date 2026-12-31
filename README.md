# GDASS SARA SCHOOL APP

Android WebView app for the existing GDASS Sara school portal.

## App identity
- App name: GDASS SARA SCHOOL APP
- Android application ID: `je.site.gdasssara.app`
- Website origin: `https://gdass-sara.site.je`
- Portal start page: `https://gdass-sara.site.je/gdass-sara.site.je/school-portal/`

The app opens the existing school portal inside Android WebView. Existing WordPress accounts, permissions, and school records remain on the website. The Android app does not create a separate school database.

## Why WebView instead of Trusted Web Activity
The current website uses InfinityFree free hosting. Its mandatory browser security system returns an HTML JavaScript challenge containing `/aes.js` to automated manifest and Digital Asset Links requests. GitHub Actions confirmed this response on the manifest route. InfinityFree documents that this security challenge cannot be disabled or excluded for individual files on free hosting.

A Trusted Web Activity requires Digital Asset Links to be fetched directly as JSON, so it cannot be reliably verified on this hosting plan. This project therefore uses Android WebView, which can execute JavaScript and maintain browser cookies while loading the existing portal. This avoids requiring a remotely fetched PWA manifest or Digital Asset Links for the native Android app.

## Build
GitHub Actions builds a debug APK on pushes to `main` and uploads it as the artifact `GDASS-SARA-SCHOOL-APP-debug`.

## Security and deployment
- Never commit a keystore, passwords, access tokens, or production database exports.
- Do not modify the live school website or database as part of Android packaging.
- Test the APK on an Android phone before distributing it to teachers.
- The current APK is a debug/test build, not a signed production release.
- Replace the temporary app icon with the official school logo before public distribution.
