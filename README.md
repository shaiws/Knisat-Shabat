# כניסת שבת ומועדים 🕯

Shabbat and holiday candle lighting and havdalah times for Jerusalem, Tel Aviv, Haifa and Beer Sheva,
from the Ministry of Religious Services dataset on [data.gov.il](https://data.gov.il).
A private, unofficial app.

Version 4.0 is a native rewrite (Kotlin, Jetpack Compose) of the published app `com.knisat`,
with a countdown, reminders, two home screen widgets and a Wear OS app (tile and complication).
The React Native version is on the `master` branch.

## Modules
- `core`: data, countdown and reminders (plain Kotlin)
- `ui`: phone screens and widgets
- `app`: the phone app
- `wearui`: watch screen and tile
- `wear`: the watch app

## Build
JDK 21, Android SDK 36, Gradle 8.14.

    gradle :core:test :app:bundleRelease :wear:bundleRelease -PplayCode=N

`N` is the phone version code (the watch gets `N + 1`) and must be higher than anything in Play Console.
Release bundles are unsigned. No signing keys are kept in this repository.

Screenshot tests: `gradle :ui:recordPaparazziDebug :wearui:recordPaparazziDebug`.
Apart from the first week, the times in them are made up.

## License
MIT. The Frank Ruhl Libre font is under the SIL Open Font License (`ui/FrankRuhlLibre-OFL.txt`).
