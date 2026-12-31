# GDASS SARA SCHOOL APP

Android Trusted Web Activity (TWA) wrapper for the existing GDASS Sara school portal.

## App identity
- App name: GDASS SARA SCHOOL APP
- Android application ID: `je.site.gdasssara.app`
- Website origin: `https://gdass-sara.site.je`
- Portal start page: `https://gdass-sara.site.je/gdass-sara.site.je/school-portal/`
- Web app manifest: `https://gdass-sara.site.je/gdass-sara.site.je/gdass-sara-app.webmanifest`

Website accounts, roles, and school records remain on the existing WordPress site. This Android project must not create a separate school database or migrate school data.

## Build approach
The intended package is a Trusted Web Activity generated with Google's Bubblewrap tooling. Before a distributable APK can be built:
1. Confirm the web manifest and icons pass PWA validation.
2. Build and sign the Android package with a persistent release keystore.
3. Obtain the SHA-256 fingerprint of that exact signing certificate.
4. Publish Digital Asset Links at the origin-level URL:
   `https://gdass-sara.site.je/.well-known/assetlinks.json`
5. Verify that the installed app opens in verified TWA mode.

## Security
- Never commit a keystore, passwords, access tokens, or production database exports.
- Store release signing material in protected GitHub Actions secrets.
- Do not modify the live school website or database as part of Android packaging.
- Test the APK before distributing it to teachers.

## Current status
The initial TWA configuration and project documentation are present. A signed, installable APK has not yet been produced. The signing key and website Digital Asset Links setup are still required for a verified release.
