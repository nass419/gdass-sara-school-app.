# GDASS SARA SCHOOL APP

Android Trusted Web Activity (TWA) wrapper for the existing GDASS Sara school portal.

## App identity
- App name: GDASS SARA SCHOOL APP
- Android application ID: `je.site.gdasssara.app`
- Portal start page: `https://gdass-sara.site.je/gdass-sara.site.je/school-portal/`
- Website data, accounts, roles and school records remain on the existing WordPress site. This repository does not contain or migrate school data.

## Build approach
This project uses Google's Bubblewrap tooling to package the existing PWA as an Android Trusted Web Activity. The website must pass PWA checks and publish Digital Asset Links at:

`https://gdass-sara.site.je/gdass-sara.site.je/.well-known/assetlinks.json`

The asset links fingerprint must match the certificate used to sign the final APK. Do not publish a guessed fingerprint.

## Important
The repository is being scaffolded first. A signed, installable APK is not available yet. A persistent release keystore must be created and stored securely in GitHub Actions secrets before producing a distributable release build. Never commit the keystore or its passwords.
