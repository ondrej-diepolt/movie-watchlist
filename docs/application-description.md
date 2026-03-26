# Movie Watchlist – Popis projektu

**Předmět:** Základy Androidu (ZAN)  
**Autor:** `diepoond`

---

## Popis aplikace

Movie Watchlist je mobilní aplikace pro správu osobního seznamu filmů. Umožňuje uživateli vyhledávat filmy, přidávat je do osobního seznamu a sledovat jejich stav sledování. Aplikace je určena pro casual diváky, kteří si chtějí udržet přehled o filmech, které chtějí vidět, právě sledují nebo již viděli.

Uživatel může každému filmu přiřadit stav sledování (*Chci vidět*, *Rozkoukáno* ,*Viděno*), ohodnotit ho hvězdičkami (0–5) a přidat vlastní textovou recenzi. Filmy lze procházet, filtrovat podle žánru a stavu sledování a řadit podle různých kritérií.

---

## Základní entity

### Movie
Reprezentuje film stažený z TMDB API a uložený lokálně.

| Atribut | Typ | Popis |
|---|---|---|
| id | Int | TMDB ID filmu |
| title | String | Název filmu |
| year | Int | Rok vydání |
| overview | String | Popis děje |
| posterPath | String | Relativní cesta k plakátu (prefix: `https://image.tmdb.org/t/p/w500`) |

### WatchlistEntry
Reprezentuje uživatelský záznam k danému filmu.

| Atribut | Typ | Popis |
|---|---|---|
| id | Int | Interní ID záznamu |
| movieId | Int | Cizí klíč na Movie |
| status | Enum | WANT_TO_WATCH / WATCHING / WATCHED |
| starRating | Int | Hodnocení 0–5 |
| textReview | String | Textová recenze |
| addedAt | Long | Timestamp přidání |

### Genre
Reprezentuje filmový žánr (přednačtený z TMDB API).

| Atribut | Typ | Popis |
|---|---|---|
| id | Int | TMDB ID žánru |
| name | String | Název žánru (např. Action, Drama) |

### MovieGenre
Vazební tabulka mezi filmem a žánrem (M:N vztah).

| Atribut | Typ | Popis |
|---|---|---|
| movieId | Int | Cizí klíč na Movie |
| genreId | Int | Cizí klíč na Genre |

---

## REST API – The Movie Database (TMDB)

Aplikace využívá veřejné REST API [The Movie Database (TMDB)](https://www.themoviedb.org/documentation/api).  
Základní URL: `https://api.themoviedb.org/3`  
Autentizace: API klíč jako query parametr `api_key` nebo Bearer token.

### Využívané endpointy

**Vyhledávání filmů**
```
GET /search/movie?query={query}&language=cs-CZ&api_key={key}
```
Vrací seznam filmů odpovídajících vyhledávacímu dotazu. Každý výsledek obsahuje `id`, `title`, `release_date`, `overview`, `poster_path` a pole `genre_ids`.

**Detail filmu**
```
GET /movie/{movie_id}?language=cs-CZ&api_key={key}
```
Vrací kompletní detail konkrétního filmu včetně plného seznamu žánrů jako objektů `{id, name}`.

**Seznam žánrů**
```
GET /genre/movie/list?language=cs-CZ&api_key={key}
```
Vrací kompletní seznam filmových žánrů. Používá se při inicializaci aplikace pro předplnění tabulky `Genre`.

## Ukázka UI

Níže jsou zobrazeny návrhy klíčových obrazovek aplikace.

| | | |
|---|---|---|
| ![](screen-watchlist.png) | ![](discover-screen.png) | ![](movie-detail-screen.png) |
| ![](settings-screen.png) | | |