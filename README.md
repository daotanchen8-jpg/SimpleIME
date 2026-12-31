# SimpleIME

Privacy-first Android Chinese 9-key Pinyin input method.

## Product direction
- 9-key Pinyin, Simplified and Traditional Chinese
- Offline-first dictionary; no network permission in the IME app
- Light/dark keyboard appearance follows system mode
- Minimal, modern visual direction inspired by current iOS keyboards
- Optional English correction (planned)

## Dictionary
- Built-in seed Pinyin lexicon for basic offline input and common phrases.
- Local UTF-8 dictionary import is available from the app's **词库管理** section: tab-separated TXT, Rime `.dict.yaml`, Youmo curated lexicon rows, and the Youmo new-word text-pack format.
- Supported rows include `word<TAB>pinyin<TAB>frequency`, apostrophe-separated readings such as `下一条<TAB>xia'yi'tiao`, and Youmo word-pack rows with a log-probability score.
- Imported entries are stored in app-private SharedPreferences and are never uploaded.
- Duplicate word/Pinyin pairs are merged, retaining the higher frequency. Youmo log-probabilities are converted to relative integer ranks for the lightweight candidate sorter.
- Binary `.youmopack` resource bundles and SCEL binary import are not supported; a substantially expanded bundled general dictionary remains planned.

## Input and learning
- Android input-method service and setup activity are present.
- Numeric T9 input remains in the composing buffer; selected candidates are committed as text.
- Candidate generation combines exact phrase matches and bounded syllable segmentation.
- Unknown numeric sequences do not produce selectable fake candidates.
- Candidate ranking uses local word-selection frequency and recent context; context learning now stores both the preceding two-character sequence and a one-character fallback.
- Learning data stays on device and is disabled for password fields.
- The built-in lexicon is still an early seed dictionary, not a full commercial-grade dictionary. Full sentence decoding, a real n-gram language model, broad vocabulary coverage, SCEL import, English correction, complete settings, and device testing remain future work.

## Build
`gradle :app:assembleDebug`
APK output: `app/build/outputs/apk/debug/app-debug.apk`.
