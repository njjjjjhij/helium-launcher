# Helium Launcher

A fast, clean Android launcher written in Kotlin with Jetpack Compose. Helium replaces your
home screen with automatically sorted apps, a swipe-up drawer, live widgets, five full themes
and **Helium AI** — a Gemini-powered assistant you open by holding any empty space.

The repo is set up so **GitHub builds the APK for you**: push to `main` (or tap *Run workflow*)
and download `Helium.apk` from the run or from the rolling **latest** release.

Landing page: <https://njjjjjhij.github.io/helium-launcher/>

---

## Features

- **Automatic app sorting** — Smart order (most opened first, recency weighted), A–Z, or Recent.
- **Swipe-up app drawer** — every app, alphabetical sections, instant search that auto-focuses.
- **Helium AI** — long-press any empty home space; chat, open apps by name, switch themes.
  Powered by Gemini, labelled Helium AI everywhere in the UI.
- **Live widgets** — automatic clock/battery/alarm cards, plus real Android widgets through
  `AppWidgetHost` with the system widget picker.
- **Five themes** — Liquid Glass, Porcelain, Minimal, Neon, Mono. Each restyles surfaces,
  borders, corners and typography.
- **Wallpapers** — built-in gradients or any photo from your gallery.
- **Default-launcher flow** — onboarding explains permissions, offers the Android home-app role
  dialog, and reminds you on the home screen until Helium is the default.
- **Built for speed** — icons decode on `Dispatchers.IO` into an LRU cache, lists are lazy,
  no background services, no wakelocks, no analytics.

## Permissions

| Permission | Why |
| --- | --- |
| `QUERY_ALL_PACKAGES` | List every launchable app so the drawer is complete on Android 11+. |
| `INTERNET` | Helium AI calls the Gemini API. |
| `SET_WALLPAPER` | Reserved for wallpaper features. |
| `EXPAND_STATUS_BAR` | Reserved for a swipe-down gesture. |
| `VIBRATE` | Haptic feedback. |
| Home role (`ROLE_HOME`) | Asked at runtime, not a manifest permission. |

No contacts, location, storage, camera or microphone access is requested.

---

## Build the APK on GitHub (no computer needed)

1. Add a repository secret: **Settings → Secrets and variables → Actions → New repository secret**
   - Name: `GEMINI_API_KEY`
   - Value: your Gemini key from <https://aistudio.google.com/app/apikey>
2. **Actions → Build Helium APK → Run workflow** (or just push to `main`).
3. When the run finishes, either:
   - download the **Helium-APK** artifact from the run, or
   - open **Releases → Helium Launcher — latest build** and download `Helium.apk`.
4. On your phone: open the APK, allow "install unknown apps" for your browser/file manager,
   install, then set Helium as your home app.

### About the API key

The workflow injects the key at build time through a Gradle property, so the key is **not**
committed to the repository. You can also skip the secret entirely and paste a key inside the
app at **Settings → Helium AI**; it is stored privately on the device.

> If a key has ever been pasted into a chat, issue, or public repo, revoke it in Google AI Studio
> and create a new one. Keys in public places are compromised.

## Build locally

```bash
# debug APK (no key baked in)
gradle :app:assembleDebug

# with a key baked in
gradle :app:assembleDebug -PgeminiApiKey="YOUR_KEY"

# output
app/build/outputs/apk/debug/app-debug.apk
```

Requirements: JDK 17, Android SDK with compileSdk 35, Gradle 8.10+ (or open the project in
Android Studio and press Run).

## Project layout

```
app/src/main/java/com/helium/launcher/
├── MainActivity.kt            # single HOME activity, edge-to-edge Compose host
├── LauncherViewModel.kt       # apps, battery, wallpaper, settings and Helium AI state
├── data/
│   ├── Models.kt              # AppEntry, settings, messages
│   ├── Prefs.kt               # SharedPreferences exposed as StateFlows
│   ├── AppRepository.kt       # installed apps, icon LRU cache, smart sorting, dock picks
│   └── GeminiClient.kt        # Gemini generateContent over HttpURLConnection
├── ui/
│   ├── HeliumRoot.kt          # three-page vertical pager + overlays
│   ├── HomePage.kt            # clock, live cards, app grid, dock, AI hint
│   ├── WidgetBoardPage.kt     # automatic cards + AppWidgetHost widgets
│   ├── AppDrawerPage.kt       # search + alphabetical app drawer
│   ├── AiOverlay.kt           # Helium AI chat
│   ├── SettingsOverlay.kt     # themes, wallpaper, layout, AI key, system status
│   ├── OnboardingOverlay.kt   # welcome + default launcher prompt
│   ├── AppMenuOverlay.kt      # long-press app actions
│   ├── components/Components.kt
│   └── theme/                 # palettes, theme wrapper, wallpaper presets
└── util/HeliumSystem.kt       # home role, app info, uninstall, links
```

## How the launcher decides what to show

- Apps are discovered with `queryIntentActivities(ACTION_MAIN + CATEGORY_LAUNCHER)`.
- Every launch is counted; the **Smart** score is `count * 2 + 6 / (1 + days since last use)`.
- Home shows pinned apps first, then the top of that sorted list (`Apps on home`, default 8).
- The dock resolves phone / messages / browser / camera by known package names, falling back
  to the top apps so it is never empty.

## Troubleshooting

**"Set as home app" doesn't appear** — some OEM skins hide the role dialog. Open
Settings → Apps → Default apps → Home app and pick Helium manually.

**Widgets won't bind** — Android only grants widget binding to the current home app on many
devices. Set Helium as home first, then add widgets.

**Helium AI says no key** — add it in Settings → Helium AI, or add the `GEMINI_API_KEY`
repository secret and rebuild.

## License

MIT. Do whatever you like with it.
