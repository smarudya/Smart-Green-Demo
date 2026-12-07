# Smart Green — Android demo

Native Android demo app (Kotlin + Jetpack Compose + Material 3). The UI follows
quick-commerce/food-delivery patterns (location header, service tabs, rotating
search, offer rails, value store, Farm Mart grocery grid, account hub, reorder),
skinned with Smart Green branding. It ships with in-memory mock data, so it runs
without a backend.

## Run it

**Android Studio (recommended)**

1. Android Studio Ladybug (2024.2) or newer → *File › Open* → select this `android/` folder.
2. Let Gradle sync (JDK 17+; Studio's bundled JBR works).
3. Pick an emulator/device (API 26+) and press **Run ▶** on the `app` configuration.

**Visual Studio Code**

Open the `android/` folder, install the *Kotlin* and *Gradle for Java* extensions, set `ANDROID_HOME`
to your SDK, then use the commands below from the integrated terminal. (Visual Studio 2022 has no
Kotlin/Compose support; use Android Studio or VS Code.)

**Command line**

```bash
cd android
./gradlew assembleDebug                 # APK → app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug                  # install on a connected device/emulator
./gradlew test                          # unit tests (pricing rules, cart, orders)
```

If you are not using Android Studio, create `local.properties` with
`sdk.dir=/path/to/Android/sdk` (Studio writes it for you).

## Screens

| Screen | Route | Module |
|---|---|---|
| Food home: location, service tabs, search + VEG toggle, filter chips, GreenFest offers, Top Rated / 15-min rail, ₹99 store, Freecash, "What's on your mind?", all kitchens | `home` | `feature:home` |
| Kitchen menu with add/stepper | `kitchen/{id}` | `feature:home` |
| Farm Mart: search + wishlist, Farm to Door rail, Fresh items grid, free-delivery progress strip | `mart` | `feature:mart` |
| Cart: sections by source, bill details, place order → success dialog | `cart` | `feature:cart` |
| Account: profile header, membership card, upgrade banner, quick tiles, menu, past orders (Food / Farm Mart) | `account` | `feature:account` |
| Reorder: past orders with one-tap reorder into cart | `reorder` | `feature:account` |

## Architecture

```
app ──────────────► feature:home ─┐
 │  (nav, DI,        feature:mart ─┼─► core:designsystem (theme, shared Compose components)
 │   scaffold)       feature:cart ─┤
 │                   feature:account┘─► core:data (repository contracts + in-memory impls)
 └───────────────────────────────────────► core:model (pure Kotlin domain + PricingPolicy)
```

| Module | Type | Responsibility |
|---|---|---|
| `core:model` | Kotlin/JVM | Domain types (`Kitchen`, `Dish`, `Product`, `Cart`, `Order`, `UserProfile`) and `PricingPolicy` (free-delivery threshold, fees, Freecash). No Android dependency. |
| `core:data` | Kotlin/JVM | Repository interfaces (`CatalogRepository`, `CartRepository`, `OrderRepository`, `UserRepository`), in-memory implementations and `SeedData`. |
| `core:designsystem` | Android lib | `SmartGreenTheme`, `SgColors` brand tokens, reusable components (`AddButton`, `RotatingSearchBar`, `SegmentedToggle`, `FloatingCartBar`, `SgImage`, …). |
| `feature:*` | Android lib | One ViewModel + screen(s) per feature. Features depend only on `core:*`, never on each other. |
| `app` | Application | `MainActivity`, `AppContainer` (manual DI), `NavHost`, bottom bar, global cart bar and snackbars. |

Patterns used everywhere:

- **Unidirectional data flow.** Each ViewModel exposes one `StateFlow<UiState>` built with `combine(...)` over repository flows; screens are stateless `@Composable` functions taking state + callbacks.
- **`Route` vs `Screen`.** `XxxRoute(viewModel, …)` collects state; `XxxScreen(state, …)` is pure UI and previewable.
- **Single cart source of truth.** `CartRepository.cart` is shared by home, kitchen, mart, cart and the global "View Cart" bar.
- **Business rules in one place.** All thresholds live in `PricingPolicy` and are unit-tested.

## Extending for custom development

| Goal | Where to change |
|---|---|
| Re-brand colours/typography | `core/designsystem/.../theme/Theme.kt` (`SgColors`, `SgTypography`) |
| Real backend | Implement the interfaces in `core/data/.../Repositories.kt` (e.g. Retrofit + kotlinx-serialization), then swap them in `app/.../di/AppContainer.kt`. No UI changes needed. |
| Offline cache / persisted cart | Add a Room or DataStore-backed `CartRepository` in `core:data`. |
| Hilt/Koin | Replace `AppContainer` with modules; ViewModel constructors already take only interfaces. |
| New feature (e.g. Weekly Kits, Nutri) | Copy a `feature/*` module, add it to `settings.gradle.kts` and `app/build.gradle.kts`, register a `composable(...)` in `SmartGreenApp.kt`. The "coming soon" service tabs in `SmartGreenApp` are the hook. |
| Pricing/MOV/fees | `core/model/.../Cart.kt` → `PricingPolicy`, then update `PricingPolicyTest`. |
| Account menu destinations | `AccountRoute(onMenuClick = …)` in `SmartGreenApp.kt` currently shows a snackbar; route each label to a screen. |
| Payments | Add a `PaymentGateway` interface in `core:data` and call it from `CartViewModel.placeOrder()`; switch `Rupees` to paise (`Long`) first. |

## Stack

AGP 8.7.3 · Gradle 8.11.1 · Kotlin 2.0.21 · Compose BOM 2024.12.01 · Navigation Compose 2.8.5 ·
Lifecycle 2.8.7 · Coil 2.7.0 · compileSdk/targetSdk 35 · minSdk 26.

Images are loaded from Unsplash at runtime; offline, cards fall back to flat brand-colour placeholders.
