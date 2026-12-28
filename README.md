# CeilingCraft

**CeilingCraft** is a Kotlin + Jetpack Compose (Material 3) Android catalog of drywall (gypsum board) ceiling designs for homeowners and installers. It is built **offline-first** with MVVM clean layers, Hilt, Navigation Compose, Room, DataStore, Coil 3, Media3 ExoPlayer, and Supabase-ready backend SQL/RLS.

---

## Features (All 6 Phases Complete)

1. **Phase 1 — Foundation, Theme & Navigation**
   - Gradle Kotlin DSL + Version Catalog (`gradle/libs.versions.toml`), `minSdk 24`, `targetSdk 35`
   - Architectural **Light & Dark** Material 3 theme (warm white `#FAF8F4`, charcoal `#1C1B19` / `#141311`, amber cove light accent `#D4943A`)
   - Animated 3-layer **SplashScreen**, 3-page **OnboardingScreen** (DataStore), bottom navigation bar, and **SettingsScreen** (theme switcher, clear cache, about)
2. **Phase 2 — Home, Detail & Video**
   - 8 clearly labeled sample designs covering all 7 rooms & 7 styles
   - Featured carousel with subtle scale/parallax effect, room & style filter chips, staggered 2-column grid
   - Offline architectural Canvas artwork (`CeilingDesignArtwork`) so no broken image boxes appear offline
   - **DesignDetailScreen**: swipeable pinch-to-zoom gallery, how-to video CTA, metadata, materials/tools lists, numbered build steps, safety tips, related designs, Share intent, animated favorite button
   - **VideoPlayerScreen**: fullscreen Media3 ExoPlayer with speed control (`0.75x`–`2x`), saved resume position, and retry error state
3. **Phase 3 — Search, Favorites, Calculator & Tests**
   - **SearchScreen**: query by name/description/room/style + Room, Style, and Difficulty filter chips
   - **FavoritesScreen**: offline Room-backed saved designs
   - **CalculatorScreen**: metric estimator (1200×2500mm boards, CD 60/27, UD 28/27, hangers, screws, joint compound) with waste slider, estimate disclaimers, and expandable formulas/assumptions
   - Unit tests: `MaterialCalculatorTest` and `LocalDesignRepositoryTest`
4. **Phase 4 — Supabase Setup**
   - `supabase/schema.sql`: `profiles`, `designs`, `public.is_admin()`, triggers, and full Row Level Security
   - `supabase/storage.sql`: `design-images` & `design-videos` buckets with size/MIME limits & admin-only write RLS
   - `app/build.gradle.kts` & `SupabaseConfig.kt`: reads `SUPABASE_URL` and `SUPABASE_PUBLISHABLE_KEY` from git-ignored `local.properties`
5. **Phase 5 — Admin Panel**
   - Hidden entry: **Settings → About → tap Version 7 times**
   - **AdminLoginScreen**, **AdminDashboardScreen** (publish/draft toggle, edit, delete dialog, add FAB), and **AdminDesignFormScreen** (validated form, reorderable build steps, photo/video pickers, upload progress bar)
6. **Phase 6 — Motion Polish & Release Guide**
   - `ShimmerBox` loading placeholder and `Modifier.springPressFeedback()`, both respecting Android's **Remove animations** accessibility setting (`ANIMATOR_DURATION_SCALE`)

---

## How to Run Unit Tests

In Android Studio:
- Right-click `app/src/test/java` → **Run 'Tests in java'**.

From the command line:
```bash
./gradlew testDebugUnitTest
```

---

## How to Connect Supabase (Optional)

Follow [`supabase/README.md`](supabase/README.md). Never put the `service_role` key in the app or `local.properties`.

---

## How to Build a Signed Release APK (Beginner Guide)

### Option A: Android Studio (Recommended)
1. Open `/home/user/Dry-wall` in **Android Studio**.
2. Go to **Build → Generate Signed Bundle / APK…**
3. Select **APK** (or **Android App Bundle** for Google Play) and click **Next**.
4. Under **Key store path**, click **Create new…**:
   - Choose a safe folder *outside* the Git repo (e.g. `~/keystores/ceilingcraft-release.jks`).
   - Set strong passwords, an alias (e.g. `ceilingcraft`), and fill in at least one certificate field (e.g. your name).
   - **Back up your `.jks` file and passwords** — if you lose them, you cannot update the app on Google Play.
5. Click **Next**, select the **release** build variant, and click **Create**.
6. Your signed APK will be generated in `app/release/app-release.apk`.

### Option B: Command Line
```bash
keytool -genkeypair -v \
  -keystore ~/keystores/ceilingcraft-release.jks \
  -alias ceilingcraft \
  -keyalg RSA -keysize 2048 -validity 10000
```
Then build with `./gradlew assembleRelease` (after configuring `signingConfigs.release` locally without committing passwords).

---

## Pre-Release Testing Checklist
- [ ] Cold launch splash screen animates smoothly (and respects **Remove animations** in Developer Options / Accessibility).
- [ ] Onboarding appears once on first install and does not reappear after restart.
- [ ] Switching **Light / Dark / System** in Settings updates immediately and persists.
- [ ] Favorites saved on Home appear in **Saved** even in Airplane Mode.
- [ ] Material Calculator rejects invalid/zero inputs and updates live when dragging the waste slider.
- [ ] All unit tests pass (`MaterialCalculatorTest`, `LocalDesignRepositoryTest`).
- [ ] `local.properties` and `*.jks` keystores are **not** committed to Git.
