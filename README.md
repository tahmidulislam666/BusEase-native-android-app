# Bus Ease (বাস ইজ) - Dhaka Transit & Bus Guide

**Bus Ease** is a modern, responsive Android application designed to make navigating Dhaka's urban bus transit effortless for daily commuters, students, and visitors. It provides comprehensive route directories, official BRTA fare calculations, GPS-enabled nearest stop detection within 1 km, interactive Google Maps route polylines with accurate stoppage coordinates, and complete bilingual support (English & বাংলা) including native Bangla route searching.

---

## ✨ Features

### 1. 🔍 Route Search & Connecting Buses (Supports Bangla & English)
- **Bilingual Stop & Route Search**: Search connecting bus routes by entering stop names in **Bangla (বাংলা)** (e.g., *মিরপুর ১০*, *মতিঝিল*, *উত্তরা*, *ফার্মগেট*, *শাহবাগ*, *গুলিস্তান*) or **English** (*Mirpur 10*, *Motijheel*, *Uttara*, *Farmgate*).
- **Intelligent Transliteration & Normalization**: Seamlessly resolves common spelling variations, Bengali prefixes/suffixes, and accents.
- **Instant Autocomplete Suggestions**: Auto-suggests stop names as you type with bilingual subtitles (showing both English & Bengali designations).
- **One-tap Origin/Destination Swap**: Easily invert your trip route with real-time route filtering.
- **GPS Nearest Stop Detection**: Automatically detects your closest transit hub with one tap to set your departure point.

### 2. 📍 1 km Radius "Nearby Buses" Locator
- Real-time GPS location scan identifying transit hubs and bus stops within a **1 km radius** of your current location.
- Lists all buses servicing stops nearby along with exact walking distance in meters (~m).
- Interactive filter chips by specific local stoppage (e.g., Farmgate, Khamarbari, Ananda Cinema).
- Quick transit hub presets for major Dhaka intersections (Farmgate, Shahbag, Mohakhali, Motijheel, Dhanmondi, Uttara).

### 3. 🚌 Bus Fleet & Name Search
- Browse 140+ Dhaka metropolitan bus services (e.g., Bikolpo, Shikhor, প্রজাপতি, বিহঙ্গ, Victor Classic, Raida).
- Filter by service type (Local, Seating Service, Semi-Seating, AC, BRTC).
- Search in both English and Bangla script with instant live filtering.

### 4. 🗺️ Interactive Google Maps Route Polyline Visualizer
- **Accurate Route Tracing**: High-precision geographic coordinates for 300+ Dhaka bus stops, accurately following arterial thoroughfares (Mirpur Road, Airport Road, Pragati Sarani, Kazi Nazrul Islam Ave, etc.) without zig-zag anomalies.
- **Interactive Waypoint Markers**: Tap any stop marker to inspect its sequence order, terminal role, and bilingual name.
- **Map Layers**: Switch between Roadmap, Satellite Imagery, and Terrain views.
- **One-Tap Native Google Maps Navigation**: Direct intent integration to open Google Maps turn-by-turn navigation between selected transit points.
- **Forward & Reverse Direction Toggle**: Switch between forward and return trip views.

### 5. 💰 BRTA Official Fare & Route Fare Calculator
- **Interactive Fare Calculator**: Estimate bus fares between any two Dhaka stops based on BRTA distance-based rates (~৳2.45/km Non-AC, ৳4.00/km AC), passenger categories (Regular, Student 50% Half-Pass, Senior), passenger count, and one-way/round-trip trips.
- **In-Route Fare Estimator**:
  - Select pickup and drop-off stops along any specific bus route.
  - Calculates distance-based fares along the route corridor and displays intermediate stop counts, cumulative distance (~km), and student **50% Half-Pass** fare.

### 6. ⭐ Favorites & Offline Bookmarks
- Bookmark frequently used bus routes for fast offline access.
- Stored locally using **Room Database** (`FavoriteBusEntity`).

### 7. 🌐 Bilingual & Modern Material 3 Design
- Full language support for **Bangla (বাংলা)** and **English**.
- Clean Material 3 UI with adaptive cards, smooth animations, and edge-to-edge layout.

---

## 🛠️ Tech Stack & Architecture

- **Language:** Kotlin 2.x
- **UI Framework:** Jetpack Compose (Material 3)
- **Architecture:** MVVM / Clean Repository Pattern
- **Local Persistence:** Room Database (Room KSP)
- **Coroutines & Flow:** Kotlin Coroutines & StateFlow for reactive UI state management
- **Geospatial & Coordinates:** Curated Dhaka coordinate engine (`DhakaTransitCoordinates`) with 300+ surveyed stops & Haversine distance computations
- **Bilingual Processing:** `BanglaTransitHelper` bilingual dictionary and phonetic matcher for 300+ transit locations
- **Interactive Maps:** Leaflet / OpenStreetMap / Google Maps integration with hardware acceleration and external Google Maps intent launcher
- **Image Loading:** Coil Compose

---

## 📱 App Structure

```
com.example.busease/
├── MainActivity.kt                # Main entry point & bottom navigation
├── data/
│   ├── AppSettings.kt             # Preferences (Language, Themes)
│   ├── AppStrings.kt              # Bilingual localization strings (EN / BN)
│   ├── local/
│   │   ├── AppDatabase.kt         # Room database
│   │   ├── FavoriteBusDao.kt      # DAO for saved routes
│   │   └── FavoriteBusEntity.kt   # Favorite bus entity
│   ├── model/
│   │   ├── BusRoute.kt            # Bus route model
│   │   └── FareCalculatorModels.kt # Fare calculator models
│   ├── repository/
│   │   └── BusRepository.kt       # Bus routes, fare lookup, & nearby stop queries
│   └── util/
│       ├── BanglaTransitHelper.kt     # Bilingual translation & phonetic matcher
│       ├── DhakaTransitCoordinates.kt # Dhaka transit coordinates database
│       └── LocationHelper.kt          # FusedLocationProviderClient wrapper
└── ui/
    ├── components/                # Reusable UI components (BusCard, AutocompleteStopInput, GoogleMapsRouteView)
    ├── screens/                   # App screens
    │   ├── BusDetailsScreen.kt    # Route waypoints, Google Maps view & fare estimator
    │   ├── BusFareSearchScreen.kt # BRTA fare calculation screen
    │   ├── BusNameSearchScreen.kt # Bus fleet search screen
    │   ├── FavoriteBusesScreen.kt # Saved favorite routes
    │   ├── NearbyBusesScreen.kt   # 1km radius GPS locator
    │   ├── RouteSearchScreen.kt   # Point A to B route finder
    │   └── SettingsScreen.kt      # Language & app settings
    └── theme/                     # Material 3 Color Schemes & Typography
```

---

## 🚀 Getting Started

1. Clone or import the project repository into Android Studio.
2. Build the project:
   ```bash
   gradle assembleDebug
   ```
3. Run on an Android device or emulator with Location permissions enabled for GPS features.
