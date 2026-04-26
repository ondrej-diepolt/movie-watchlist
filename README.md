# Movie Watchlist

Semestrální projekt pro předmět **Základy Androidu (B0B39ZAN)** na FEL ČVUT.

Android aplikace pro správu osobního seznamu filmů. Uživatel může vyhledávat filmy v katalogu TMDB, přidávat je do watchlistu, sledovat jejich stav (Want to watch / Watching / Watched), hodnotit hvězdičkami a psát osobní recenze.

**Autor:** diepoond
**Repozitář:** `https://gitlab.fel.cvut.cz/diepoond/zan-diepoond`

---

## Funkce aplikace

- **Home** — přehled statistik (počty filmů podle stavu sledování)
- **Watchlist** — osobní seznam filmů s filtrováním podle stavu, vyhledáváním a hromadným mazáním (multi-select s long-press)
- **Discover** — vyhledávání filmů přes TMDB API
- **Movie Detail** — detail filmu, editace osobní recenze (status, hvězdičky, text)
- **Settings** — přepínání světlého/tmavého tématu, týdenní připomínky

---

## Technologický stack

| Vrstva | Technologie |
|---|---|
| Jazyk | Kotlin 2.0.21 |
| UI | Jetpack Compose + Material 3 |
| Architektura | MVVM + Repository, manuální Dependency Injection |
| Navigace | Navigation Compose |
| Lokální data | Room 2.7.0-alpha11 |
| Síťová komunikace | Retrofit 2.11 + Moshi |
| Načítání obrázků | Coil 2.7 |
| Persistence preferencí | DataStore Preferences 1.1 |
| Notifikace | AlarmManager + NotificationCompat |
| Asynchronní operace | Kotlin Coroutines + Flow / StateFlow |
| Build | Gradle + AGP 9.0.1 + KSP |
| minSdk / targetSdk | 26 / 35 |

---

## Architektura

```
UI (Compose)
   ↓ observuje state
ViewModel (StateFlow)
   ↓ volá API
Repository
   ↓                ↓
Room DB        Retrofit (TMDB)
```

---

## Datový model

Aplikace pracuje se čtyřmi entitami v Room databázi:

- **MovieEntity** — film (TMDB ID jako PK)
- **WatchlistEntryEntity** — uživatelský záznam (status, rating, review, timestamp)
- **GenreEntity** — filmový žánr
- **MovieGenreCrossRef** — junction tabulka pro M:N vazbu

Detailní popis viz `docs/application-description.md`.

---

## Struktura projektu

```
app/src/main/java/cz/cvut/fel/zan_diepoond/
├── data/
│   ├── local/           # Room (entity, DAOs, AppDatabase, TypeConverters)
│   ├── remote/          # Retrofit API + DTOs + mappers
│   ├── repository/      # MovieRepository
│   └── preferences/     # UserPreferencesRepository (DataStore)
├── di/                  # AppContainer (manuální DI)
├── notifications/       # AlarmManager scheduler + BroadcastReceiver
├── ui/
│   ├── components/      # Reusable composables (MovieCard, StarRating, PosterImage)
│   ├── navigation/      # AppRoot + Destinations
│   ├── screens/
│   │   ├── home/
│   │   ├── watchlist/
│   │   ├── discover/
│   │   ├── detail/
│   │   └── settings/
│   └── theme/
├── MovieWatchlistApp.kt # Application class (DI bootstrap)
└── MainActivity.kt
```

---

## Spuštění projektu

### Požadavky

- Android Studio Otter (2024.3) nebo novější
- JDK 17
- Android device / emulátor s API 26+
- TMDB API klíč (zdarma na [themoviedb.org](https://www.themoviedb.org/settings/api))

### Instalace

1. Naklonování repozitáře:
```bash
   git clone https://gitlab.fel.cvut.cz/diepoond/zan-diepoond.git
   cd zan-diepoond
```

2. Otevři projekt v Android Studiu (File → Open → vybrat složku)

3. Vytvoř/uprav soubor `local.properties` v rootu projektu a přidej TMDB API klíč:
```properties
   sdk.dir=C\:\\path\\to\\Android\\Sdk
   TMDB_API_KEY=tvuj_api_klic_zde
```

4. Sync Gradle (klikni "Sync Now")

5. Spusť konfiguraci `app` na emulátoru či zařízení (▶ tlačítko)

---

### Bonus features nad rozsah zadání A1-A5

- Plakáty filmů z TMDB stahovány přes Coil s memory + disk cache
- Multi-select mode s kontextovou TopAppBar
- Plurals resource pro správné množné číslo v dialogech
- Content descriptions na všech ikonách (accessibility)
- Debounced search (500 ms) v Discover - úspora API requestů
- Graceful degradation při chybě sítě (loading + error states)

---

## Externí API

Aplikace používá [The Movie Database (TMDB) API](https://developer.themoviedb.org/docs):

- `GET /search/movie` — vyhledávání filmů
- `GET /movie/{id}` — detail filmu
- `GET /genre/movie/list` — seznam žánrů (bootstrap při prvním spuštění)

API klíč je injektován z `local.properties` přes BuildConfig (není v gitu).

---

## Licence

Projekt vznikl pro studijní účely v rámci předmětu ZAN na FEL ČVUT.