# SimpleIME

Privacy-first Android Chinese 9-key Pinyin input method.

## Product direction
- 9-key Pinyin, Simplified and Traditional Chinese
- Offline-first dictionary; no network permission in the IME app
- Light/dark keyboard appearance follows system mode
- Minimal, modern visual direction inspired by current iOS keyboards
- Optional English correction (planned)

## Milestone 0.1.0
Initial Android project scaffold with an input-method service, setup screen, 9-key keyboard UI, and tiny demonstration lexicon. This is **not yet a complete daily-use keyboard**. Full pinyin segmentation, dictionary coverage/ranking, English correction, settings, and device testing remain in progress.

## Build
`gradle :app:assembleDebug`
APK output: `app/build/outputs/apk/debug/app-debug.apk`.
