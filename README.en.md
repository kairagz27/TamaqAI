# TamaqAI

**A food diary for Android.** Start with a plate of food, adjust the ingredients and the portion you ate, then see how the meal contributes to your day. Use the same app to plan a few days ahead and turn your recipes into a shopping list.

[Watch the 33-second demo](docs/media/tamaqai-studio.mp4) · [Try it on Android](#try-it-on-android) · [Architecture](docs/ARCHITECTURE.md) · [Русский](README.md)

<img src="docs/screenshots/studio/dashboard-wide.png" width="100%" alt="TamaqAI on a wide screen, with a persistent navigation rail and a multi-column daily overview"/>

On wide screens, the navigation stays on the left and the daily overview spans several columns. On a phone, the diary and meal editor give each task its own screen.

<table>
<tr>
<td><img src="docs/screenshots/studio/home-dark.png" width="210" alt="Daily energy and macronutrient summary in dark mode"/><br/><b>Today</b></td>
<td><img src="docs/screenshots/studio/editor-dark.png" width="210" alt="Meal editor with ingredients and portion controls"/><br/><b>Review a meal</b></td>
<td><img src="docs/screenshots/studio/progress-dark.png" width="210" alt="Weight progress chart"/><br/><b>Weight trend</b></td>
</tr>
</table>

Captured from the running app using demonstration data. [Full gallery and capture conditions](docs/screenshots/studio/README.md).

## From a plate to a shopping list

- **Food diary.** In server-connected builds, a photo can start a meal estimate. Ingredients and weights can be wrong. A clear estimate for a new meal saves automatically, while an ambiguous result stays in drafts. Keep all the chicken, reduce just the rice, then adjust how much of the serving you ate. These edits recalculate locally. [Photo workflow](docs/PHOTO_QUICK_SAVE.md).
- **Meals of the day.** Choose Breakfast, Lunch, Dinner or Snack when adding food. Today opens the section containing the saved dish. Each section can be collapsed. Moving a dish from breakfast to lunch in the editor keeps the original entry and its contribution to the day's total.
- **Packaged food.** Scan a barcode or search for a product, enter the amount and save a snapshot of its nutrients in the diary. The starter catalogue contains 39 Open Food Facts entries tagged for Kazakhstan. Missing nutrients are shown as incomplete. [Catalogue sources](docs/DATA_SOURCES.md).
- **Meal prep.** Choose one to seven days, add recipes to meals and adjust servings. The shopping list combines compatible quantities and shows which dishes use each ingredient. Refreshing it preserves notes and manual items. Raw and cooked ingredients stay separate. Planned meals enter the diary when you confirm what you ate. [Planning and shopping](docs/MEAL_PLANS_SHOPPING.md).
- **History and progress.** Revisit a meal through the calendar or see how weight measurements and food intake change over time. The app includes Russian, Kazakh and English, with light and dark appearances.

<details>
<summary>Meal sections, history and more</summary>

<table>
<tr>
<td><img src="docs/screenshots/studio/daily-groups-dark.png" width="210" alt="Four collapsible meal sections on Today"/><br/>Meals of the day</td>
<td><img src="docs/screenshots/studio/breakfast-open-dark.png" width="210" alt="Expanded Breakfast section with a saved dish"/><br/>Breakfast</td>
<td><img src="docs/screenshots/studio/history-dark.png" width="210" alt="Food history with a selected date at the edge of the calendar"/><br/>History</td>
</tr>
<tr>
<td><img src="docs/screenshots/studio/profile-dark.png" width="210" alt="Synthetic demonstration profile"/><br/>Profile</td>
<td><img src="docs/screenshots/studio/drawer-dark.png" width="210" alt="Application navigation drawer"/><br/>Navigation</td>
<td><img src="docs/screenshots/studio/home-light.png" width="210" alt="Daily overview in the light appearance"/><br/>Light theme</td>
</tr>
</table>

</details>

## Try it on Android

**The standalone demo** installs as `com.tamaqai.standalone` on Android 8.0 or later. It runs offline without an account or API key. Open the bundled salad photo, edit an ingredient, choose a half portion and confirm. Reopen the app and find the saved entry in History. You can also enter your own meal manually or select a catalogue product. The salad has a prepared result. Analysis of arbitrary photographs requires a server-connected build.

**Install a CI build.** Sign in to GitHub, open a successful run for the commit you want and find `standalone-demo-apk-and-checks` under *Artifacts*. Extract `app-standaloneDemo.apk` from the downloaded archive. CI retains it for 14 days. [Verify runs on main](https://github.com/kairagz27/TamaqAI-Portfolio/actions/workflows/verify.yml?query=branch%3Amain).

**Build from source.** With JDK 21 and Android SDK 36 installed, run these commands from the repository root.

```sh
./gradlew :app:assembleStandaloneDemo
adb install -r app/build/outputs/apk/standaloneDemo/app-standaloneDemo.apk
```

On Windows PowerShell use `.\gradlew.bat`. An in-place update that retains existing entries requires the same APK signing key. The standalone build runs without Docker or backend setup. [Standalone guide](docs/STANDALONE_DEMO.md).

**Historical server release v1.3.1-portfolio.1** demonstrates the HTTP workflow. **Before downloading its APK**, start the local Docker backend on port **8100** and run `adb reverse tcp:8100 tcp:8100`. This APK uses **fake AI**. [Backend setup](docs/DEVELOPMENT.md) · [Release, video and checksums](https://github.com/kairagz27/TamaqAI-Portfolio/releases/tag/v1.3.1-portfolio.1).

## Inside the product

| Layer | Implementation |
| --- | --- |
| Android | Kotlin, Jetpack Compose and Material 3. ViewModels, Coroutines and Flow connect the UI to data. CameraX handles capture and ZXing reads barcodes. |
| Local storage | Room isolates diary, plan and shopping data by owner. Confirmed meals retain a snapshot of their ingredients. Explicit migrations update existing databases. |
| Backend | A FastAPI modular monolith backed by PostgreSQL. Auth, Users, Analysis and Usage handle identity, access, inference and spend accounting. Only the server calls the AI provider. |
| Verification | GitHub Actions builds Android variants and runs JVM, lint, emulator and PostgreSQL-backed server checks. |

Android code lives in `app/`, Room schemas in `app/schemas/`, the service and its migrations in `backend/`, and verification tools in `tools/`. Two implementation details are worth exploring. On the device, recipe aggregation carries unknown quantities through to the shopping list. On the server, a request reserves its budget before inference, and a retry with the same key can reuse the result. [Shopping list calculation in Kotlin](app/src/main/java/com/tamaqai/domain/usecase/ShoppingListCalculator.kt) · [Spend reservations and idempotency](docs/adr/0004-idempotency-reservations.md) · [Development and tests](docs/DEVELOPMENT.md).

**Status.** The local app is available for evaluation. Diaries, meal plans and shopping lists stay on the device even when a server profile exists. A hosted pilot still needs verified HTTPS hosting, external email delivery and a PostgreSQL restore drill. The roadmap also records an intermittent Espresso/Compose full-journey failure. [Limitations and next steps](docs/ROADMAP.md).

Public history begins with a prepared source snapshot. Original code uses the MIT license. Fonts, example photography and catalogue data retain their own terms. [Authors](AUTHORS.md) · [Snapshot provenance](docs/export/README.md) · [MIT](LICENSE) · [Third-party notices](THIRD_PARTY_NOTICES.md).
