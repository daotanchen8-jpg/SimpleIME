# SimpleIME

Privacy-first Android Chinese 9-key Pinyin input method.

## Product direction
- 9-key Pinyin, Simplified and Traditional Chinese
- Offline-first dictionary; no network permission in the IME app
- Light/dark keyboard appearance follows system mode
- Minimal, modern visual direction inspired by current iOS keyboards
- Optional English correction (planned)

## Current development status
- Android input-method service and setup activity are present.
- A local T9 keypad mapping and seed Pinyin lexicon are implemented.
- Common single-character entries and everyday phrases are included.
- Unknown numeric sequences no longer produce a selectable fake candidate.
- The bottom-row language control is labelled to match its current Simplified/Traditional toggle.

The current lexicon is an early offline seed dictionary, not a full commercial-grade dictionary. Full Pinyin segmentation, broad vocabulary coverage, contextual ranking, user dictionary learning, English correction, settings, and device testing remain future work.

## Milestone 0.1.0
Initial usable-development milestone: Android IME scaffold, 9-key UI, offline T9 candidate lookup, and basic Simplified/Traditional conversion. Not yet ready to replace a daily-use keyboard.

## Build
`gradle :app:assembleDebug`
APK output: `app/build/outputs/apk/debug/app-debug.apk`.
