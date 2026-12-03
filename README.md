# Redraft

On-device writing app for Android. Rewrite, proofread, condense, and translate. History stays on the phone.

AI calls use DeepSeek V4 Flash. The API key is AES-GCM encrypted at build time, bound to this app’s signing certificate, never shown in Settings, and never stored as plain text.

A key that lives inside an APK can still be recovered by a skilled attacker. Encryption stops casual viewing and copy-paste theft.

## Local setup

Put your key in `local.properties` (this file is not committed):

```
DEEPSEEK_API_KEY=sk-your-key
```

Then:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
export ANDROID_HOME="$HOME/Library/Android/sdk"
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
