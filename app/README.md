# app

The native study app for the lists in [`data/`](../data). It is a Kotlin and Compose Multiplatform project: a shared module, plus a thin Android app and a thin desktop app (Linux, Windows, macOS). It is not a WebView. It works offline, with no account and no network.

The first launch asks for a gloss language. English is preselected. krdict's eleven translation languages are offered, plus Korean definitions from the same dictionary. German, Latin, Traditional Chinese, Greek, Hindi and Kazakh are in the picker too; krdict has no gloss file for them, so those choices show English. The choice is saved and can be changed later without clearing marks. Those six languages are not written in this app.

Home lists TOPIK levels 1 to 6, and opens References, About, Privacy and Settings. Each level is labelled unofficial, based on NIKL 2017 level n, because TOPIK publishes no word list. TOPIK I is levels 1 and 2. TOPIK II is levels 3 to 6. A level opens Vocabulary, Grammar, and Hanja. The default study depth is Consumer: the full 2017 lists, the first krdict sense, example sentences behind a tap, and hanja only when every character is in the Ministry 1,800. Expert, in Settings, adds the 1,326 words from the 2003 learner list that are not in the 2017 curriculum (a Legacy list, not a TOPIK level), every sense, example sentences on the card, hanja outside that Ministry list, and Unihan definitions. The decision is [docs/tiers.md](../docs/tiers.md). Hanja is optional and TOPIK does not test it. The character list is not a syllabus. 한자능력검정시험 grades are linked, not copied.

References lists the linked-only sources from [data/references.json](../data/references.json) and opens each one in the system browser. The app still requests no INTERNET permission.

The app follows the device light and dark setting. Swipe left goes to the previous item or back. Swipe right goes to the next item. The system back gesture does the same thing as the Back button. Korean text is tagged as Korean. Android uses the system font. Desktop keeps the bundled Noto Sans KR face.

Browse, detail, marks and flashcards work on every section. "This level and below" unions easier levels, chosen level first, and "Easiest first" reverses that. Numbers stay the file `no`, shown as `L3 · 12`. Search, filters (All / New / Learning / Known), the mark counts, and Flashcards scroll away with the rows. Only the top bar stays pinned. Known and learning marks stay on the device. Setting one clears the other.

Desktop draws Hangul and hanja with the bundled Noto Sans KR Regular face so a machine without a Korean font still shows the lists. Android uses the system font. Gloss text uses the system font. See [`THIRD-PARTY.md`](THIRD-PARTY.md).

The application id is `com.squirelworks.topik`, the name is "TOPIK Study", and `versionName` is `1.0.0`. The launcher icon is a placeholder.

Home and Settings open References, About and Privacy. About credits NIKL (KOGL type 1) and krdict (CC BY-SA 2.0 KR), including the Korean attribution sentence, and credits Unihan for the hanja readings. It shows `https://github.com/squirelworks/TOPIK-study/releases` as text you can copy. PDFs are not published yet and are not inside the app. Privacy shows [`PRIVACY.md`](PRIVACY.md) from that file, not a second copy. A public URL for the policy is not set up here. The contact address in that file is brianhack@hackingcovfefe.com.

## Layout

```
app/native/          Gradle project (Kotlin DSL)
  shared/            list loader, marks, and Compose UI
  android/           Android activity
  desktop/           desktop window
```

`shared` is the program. `android` and `desktop` only open a window and hand the shared UI a place to read the study files.

## Data

The study files stay in [`data/`](../data). They are not copied into git. The `copyStudyData` task copies the NIKL 2017 level lists, the 2003 learner list, the krdict glosses, senses, headwords and hanja tables, `unihan/characters.csv`, `references.json`, plus `app/PRIVACY.md`, into `shared/build/generated/topik-data`, which is gitignored, and the app reads those files as classpath resources. From `app/native` that directory is `../../data`.

Flashcards: the front is the headword, grammar form, or character. The gloss is on the back, with hanja when the word has it and the setting is on. Tap the card to flip. Known and learning use the same marks as the list. The deck is the filtered list at the moment Flashcards was opened, so marking a card does not remove it mid-deck.

List rows, settings, flashcards, and the level screen scroll, and buttons are at least 48 dp tall, so a large system font does not pin the primary actions off the screen. Number badges expose a stable description such as "Level L3, number 12".

## Build

JDK 17 or newer. The Android module also needs an Android SDK (compile SDK 37, minimum 24, target 36). Desktop compilation and the unit tests do not need the SDK to run, but configuring the project does, because the Android plugin is applied.

```bash
cd app/native
./gradlew :shared:jvmTest
./gradlew :desktop:run
```

`:desktop:run` opens the app on this computer. `packageDistributionForCurrentOS` is set up for a dmg, msi, or deb and is not part of the commands above. Do not commit anything under `build/`, and do not commit the APK. Do not commit generated PDFs.

### Android test APK

The release build is signed with the committed debug keystore at `app/native/android/debug.keystore` (`storePassword` `android`, `keyAlias` `androiddebugkey`, `keyPassword` `android`). The file is a byte-for-byte copy of the HSK-study debug keystore, which is the shared LanguageStudentDesk debug key, so a test build can be installed over another build signed with that key. It is not a Play upload key. There is no Play listing and no upload key in this repository. The application id is `com.squirelworks.topik` and `versionName` is `1.0.0`. Minify is off. The source manifest requests no permissions. It does declare `<queries>` for `http`, `https`, and `mailto` VIEW intents so References can open a browser and the privacy contact can open a mail app on Android 11 and newer. That is not a permission. The window theme is light in day mode and dark at night (`Theme.TopikStudy`), so the app follows the phone setting in both directions. Packaging adds AndroidX's signature-level `com.squirelworks.topik.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (pulled in with Activity Compose). The APK does not request INTERNET.

```bash
cd app/native
./gradlew :android:assembleRelease
```

The APK is `app/native/android/build/outputs/apk/release/`. That directory is gitignored.

The signing certificate SHA-256 is `cdec9f5cd92ed1608c0c9457699a25ad2101bd1e52accd11197beaf672ddb369`, the same certificate as the HSK-study test APK. The package is `com.squirelworks.topik`, `versionName` is `1.0.0`, and `minSdk` is 24.

GitHub Actions workflow [`.github/workflows/app-apk.yml`](../.github/workflows/app-apk.yml) builds the same APK. It runs the unit tests, then `assembleRelease`, names the file `topik-study-test-<short sha>.apk`, prints the SHA-256 in the job summary, and uploads that APK as an artifact kept for 7 days. It does not create a release and it uses no secrets. Hand start is `workflow_dispatch` (Actions → TOPIK study test APK → Run workflow). GitHub will not dispatch a workflow that is not yet on the default branch, so a pull request that touches `app/` or this workflow also runs the job. It does not run on push or a schedule.

Pull requests that touch `app/` or the app workflows run `:shared:jvmTest` from [`.github/workflows/app.yml`](../.github/workflows/app.yml). Data-only pull requests stay on the validator in `ci.yml`.

Settings and marks are saved on desktop in `~/.topik-study/settings.json`, and on Android in the app's private preferences (`topik-study`). The file also stores the study depth. Changing the gloss language or the study depth does not clear marks. Settings can clear every mark after confirmation. Keys look like `vocabulary/L1/1`. Legacy keys look like `legacy/2003/12`.

Privacy is [`PRIVACY.md`](PRIVACY.md). The app shows that file.

## Later

There is no shared engine extraction into `lpt-study-core`. The six gloss languages krdict does not cover are still English. PDFs are not published.
