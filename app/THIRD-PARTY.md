# Third-party notices

Desktop Hangul and hanja are drawn with **Noto Sans KR**. The file is `app/native/shared/src/jvmMain/resources/fonts/NotoSansKR-Regular.ttf`. It is the [Google Fonts](https://github.com/google/fonts) variable font `NotoSansKR[wght].ttf` with the weight axis set to 400, so the face is Regular. The reserved font name in its licence is Source, which this file does not use. The SIL Open Font License 1.1 text is `fonts/OFL.txt` next to the font file and at https://scripts.sil.org/OFL.

Android does not bundle that file. It uses the system font, which already covers Hangul. Hangul and hanja runs are tagged `ko` so that system font is used. Gloss text on both platforms uses the system font and `TextStyle(localeList = ...)`, so Arabic, Thai, Hindi, Cyrillic and the other gloss scripts are not forced through the Korean font. Hangul and hanja stay left to right.

The app does not download study data or fonts at runtime. Study files are copied from `data/` into the build, and that copy is not committed. The font file is a source file, not a build output.

Study-list credits are in [`ATTRIBUTION.txt`](../ATTRIBUTION.txt) and on the in-app About screen:

- NIKL 2017 vocabulary and grammar: National Institute of Korean Language, Korea Open Government License type 1.
- krdict glosses, Korean definitions, and hanja 원어: Creative Commons Attribution-ShareAlike 2.0 Korea.
- Hangul readings on the unofficial hanja list: Unicode Unihan, Unicode License V3.
