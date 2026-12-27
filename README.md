# SimpleIME

Privacy-first Android Chinese 9-key Pinyin input method.

## Product direction
- 9-key Pinyin, Simplified and Traditional Chinese
- Offline-first dictionary; no network permission in the IME app
- Light/dark keyboard appearance follows system mode
- Minimal, modern visual direction inspired by current iOS keyboards
- Optional English correction (planned)

## Dictionary
- Built-in seed Pinyin lexicon for basic offline input.
- Local UTF-8 tab-separated TXT and Rime `.dict.yaml` dictionary import is available from the app's **词库管理** section.
- Import format: `word<TAB>pinyin<TAB>frequency`; the frequency column is optional.
- Imported entries are stored in app-private SharedPreferences and are never uploaded.
- Duplicate word/Pinyin pairs are merged, retaining the higher frequency.
- SCEL binary import, a substantially expanded bundled general dictionary, personal frequency learning, and dictionary backup/restore remain planned.

## Current development status
- Android input-method service and setup activity are present.
- A local T9 keypad mapping and seed Pinyin lexicon are implemented.
- Common single-character entries and everyday phrases are included.
- Unknown numeric sequences no longer produce a selectable fake candidate.
- The bottom-row language control is labelled to match its current Simplified/Traditional toggle.

The current built-in lexicon is still an early seed dictionary, not a full commercial-grade dictionary. Contextual ranking, broad vocabulary coverage, full SCEL import, user frequency learning, English correction, complete settings, and device testing remain future work.

## Build
`gradle :app:assembleDebug`
APK output: `app/build/outputs/apk/debug/app-debug.apk`.
