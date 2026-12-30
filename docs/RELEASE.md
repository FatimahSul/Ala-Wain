# Make a signed APK

Android installs an app only if it is signed. The signature proves that an update comes from the same person, so the key has to be kept for as long as the app lives.

## Once: create your key

1. In Android Studio: **Build > Generate Signed App Bundle or APK > APK > Next**.
2. Under the key store path, choose **Create new**.
3. Save the file **outside this project**, for example in `Documents/keys/alawain.jks`.
4. Choose your own passwords and keep them in a password manager.
5. Back up the `.jks` file somewhere safe.

Without the key or its password, you can't update an installed app. Never share either one or put them on GitHub. `.gitignore` already skips `.jks` files.

## Each release

1. Raise `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Run the checks in the README.
3. **Build > Generate Signed App Bundle or APK > APK**, pick your key, then **release**, then **Create**.
4. Drag the APK onto a running emulator, or send it to a phone, and check:
   - It opens, and the first-launch screen works in both languages.
   - An expense can be added, edited, deleted and undone.
   - Sample data opens, and going back shows your own.
   - Closing and reopening the app keeps everything.

The release build is shrunk, so it can fail in ways the debug build doesn't. Always try the release APK itself.

## Google Play, if you decide to publish

It needs a paid developer account, a privacy policy page and an app bundle (AAB) instead of an APK. Choose the application ID for good before the first upload.
