# News App — Android Test Task

A modern Android application built with Jetpack Compose, Material 3, and Kotlin Coroutines/Flow. The app consumes [NewsAPI](https://newsapi.org/) to deliver top headlines, category-based news, real-time article search, and detailed article view with external link support.

---

## 📱 App Screenshots

| Home Screen | Category Screen | Article Details |
| :---: | :---: | :---: |
| ![Home Screen](screenshots/home_screen.png) | ![Category Screen](screenshots/category_screen.png) | ![Details Screen](screenshots/details_screen.png) |

*(Note: Replace image files in the `screenshots/` directory with your actual app screenshots.)*

---

## ✨ Features

- **Home Feed & Search:**
  - Displays top news headlines.
  - Real-time article search query filtering with one-tap search bar clear button.
- **Category Browsing:**
  - Browse news across multiple categories: *General, Business, Sports, Entertainment, Health, Science, Technology*.
  - Horizontal category selector grid with visual selection indicators.
- **Article Details:**
  - Full article view showing author, source, published date, high-resolution header image, description, and content.
  - Open original article link in external web browser.
- **Advanced Pagination System:**
  - Custom scrollable `PaginationBar` component with dynamic page numbers and auto-centering on current page selection.
  - Items-per-page selector dropdown menu (10, 25, 50, 100 items per page).
  - Persistent pagination state stored per screen using Room Database.
- **Robust UI State Management:**
  - Unified handling for `Loading` (centered progress indicator), `Error` (descriptive error message), and `Success` states.

---

## 🛠 Tech Stack & Architecture

- **Language:** Kotlin 2.x
- **UI Framework:** Jetpack Compose with Material 3 design system
- **Architecture Pattern:** MVVM (Model-View-ViewModel) + Unidirectional Data Flow (UDF)
- **State Management:** `StateFlow`, `MutableStateFlow`, `collectAsStateWithLifecycle()`
- **Navigation:** Navigation Compose
- **Networking:** Retrofit 2 + OkHttp + Kotlinx Serialization JSON
- **Local Persistence:** Room Database with KSP (Kotlin Symbol Processing)
- **Image Loading:** Coil 3 (Compose async image loading)
- **Date/Time:** `kotlinx-datetime`

---

## 🔑 Setup & API Key Placement

This application requires a free API key from [NewsAPI.org](https://newsapi.org/).

### Steps to configure:

1. Obtain a free API key by registering at [https://newsapi.org/register](https://newsapi.org/register).
2. Open the `local.properties` file in the root directory of the project (create it if it does not exist).
3. Add your API key as a property named `NEWS_API_KEY`:

```properties
NEWS_API_KEY=your_actual_news_api_key_here
```

4. Sync project with Gradle files.

> **How it works:**
> The `app/build.gradle.kts` file automatically reads `NEWS_API_KEY` from `local.properties` and exposes it safely in code via `BuildConfig.NEWS_API_KEY`. This keeps your private API key out of version control.

---

## 📂 Project Structure

```
com.example.vrgtest
│
├── data/
│   ├── db/                 # Room DAO, Database, and Offline Repositories
│   ├── models/             # Data classes, Enums, API Models, Entity definitions
│   ├── network/            # Retrofit NewsApiService interface
│   └── repositories/       # Repository interface & network implementation
│
├── ui/
│   ├── navigation/         # NavHost & Destination routes (NewsAppGraph)
│   ├── screens/
│   │   ├── MainScreenViewModel.kt       # ViewModel for Home screen
│   │   ├── CategoryScreenViewModel.kt   # ViewModel for Category screen
│   │   ├── MainScreen.kt                # HomeScreen composable & SearchBar
│   │   ├── CategoryScreen.kt            # CategoryScreen composable & CategorySelector
│   │   ├── NewsDetailsScreen.kt         # Article details composable
│   │   └── shared/                      # Reusable components (NewsList, PaginationBar, StatusComponents)
│   └── theme/              # Material 3 colors, typography, and theme setup
│
└── NewsApplication.kt      # Application class & AppContainer for Dependency Injection
```

---

## 🚀 Building & Running

1. Open project in **Android Studio (Ladybug or newer recommended)**.
2. Ensure JDK 11 or higher is selected for Gradle.
3. Place your `NEWS_API_KEY` in `local.properties` as described above.
4. Run `app` module on an Android Emulator or physical device (Android 13 / API 33+ recommended).
