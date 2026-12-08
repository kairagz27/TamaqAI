# TamaqAI

**Android food diary that turns a meal photo into an editable nutrition entry.** Instead of starting with a blank form, users can review estimated ingredients, correct the amounts and see how the meal affects their daily totals. They can also plan meals and turn recipes into a shopping list.

Kotlin · Jetpack Compose · Room · CameraX · FastAPI · PostgreSQL

[Watch the 33-second demo](docs/media/tamaqai-studio.mp4) · [Try the offline Android demo](#try-the-offline-android-demo) · [Architecture](docs/ARCHITECTURE.md) · [Русский](README.ru.md)

<table>
<tr>
<td><img src="docs/screenshots/studio/home-dark.png" width="210" alt="Daily energy and macronutrient summary in dark mode"/><br/><b>Today</b></td>
<td><img src="docs/screenshots/studio/editor-dark.png" width="210" alt="Meal editor with ingredients and portion controls"/><br/><b>Review a meal</b></td>
<td><img src="docs/screenshots/studio/progress-dark.png" width="210" alt="Weight progress chart"/><br/><b>Weight trend</b></td>
</tr>
</table>

Real Android screens with sample data. The app supports English, Kazakh and Russian; this recording and gallery use Russian.

## My contribution

I'm **[Agzam Kairbek](https://github.com/kairagz27)**, the developer and maintainer of TamaqAI. My focus was making food logging quick without taking away the user's ability to correct an estimate.

- **Photo-to-diary flow:** Built the Android flow from camera capture to a Room-backed draft and portion editor. A valid estimate for a new meal is saved automatically; ambiguous results stay in drafts and out of the daily total. Portion edits recalculate on-device without another model call. [Save and retry design](docs/PHOTO_QUICK_SAVE.md)
- **Offline diary and planning:** Built a standalone demo, local meal plans and a shopping list that combines compatible quantities without losing notes or manually added items. [Kotlin shopping-list logic](app/src/main/java/com/tamaqai/domain/usecase/ShoppingListCalculator.kt)
- **Backend and verification:** Implemented the FastAPI/PostgreSQL analysis flow with budget reservations and idempotent retries. The AI provider is called by the server, not the app. Added checks for offline persistence, duplicate confirmation and Android UI journeys. [Backend design decision](docs/adr/0004-idempotency-reservations.md) · [Verification workflow](.github/workflows/verify.yml)

<details>
<summary>More phone screens and the wide Android layout</summary>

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

<img src="docs/screenshots/studio/dashboard-wide.png" width="100%" alt="TamaqAI on a wide screen, with a persistent navigation rail and a multi-column daily overview"/>

</details>

## Try the offline Android demo

Runs on **Android 8.0+** without an account, API key, backend or internet connection. Try the included salad: edit one ingredient, log half a portion, then close and reopen the app to find the meal in History.

**What the demo proves:** The editor, portion calculations and local storage work with a prepared photo result. Analyzing a new photo requires the server-connected build. Photo estimates are not exact measurements.

- **Download a CI build:** Sign in to GitHub, open a successful [Verify run on main](https://github.com/kairagz27/TamaqAI/actions/workflows/verify.yml?query=branch%3Amain), and download `standalone-demo-apk-and-checks` under *Artifacts*. Extract `app-standaloneDemo.apk`. Artifacts expire after 14 days; build from source if no recent artifact is available.
- **Build it yourself:** Use JDK 21 and Android SDK 36. Run these commands from the repository root (on Windows, use `gradlew.bat`):

```sh
./gradlew :app:assembleStandaloneDemo
adb install -r app/build/outputs/apk/standaloneDemo/app-standaloneDemo.apk
```

## Explore the code

| Area | What to look for |
| --- | --- |
| Android | Compose/Material 3 UI, ViewModels and Flow, CameraX, Room migrations and owner-scoped storage |
| Backend | FastAPI, PostgreSQL migrations, analysis requests and usage accounting |
| Verification | JVM tests, Android lint and emulator checks; backend tests against PostgreSQL |

[Architecture](docs/ARCHITECTURE.md) · [Screenshots and emulator test evidence](docs/screenshots/studio/README.md) · [Development and tests](docs/DEVELOPMENT.md) · [Known limitations](docs/ROADMAP.md)

This is a portfolio build, not a hosted service. Diaries, plans and shopping lists stay on the device; there is no cloud diary sync. The public history begins with a reviewed source snapshot. [Authorship](AUTHORS.md) · [MIT license](LICENSE) · [Third-party notices](THIRD_PARTY_NOTICES.md)
