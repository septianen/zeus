# Zeus -- Portosaber Works API

Backend service providing portfolio data to the [portosaber](../AndroidStudioProjects/portosaber) Android app.

## Stack

| Concern | Choice |
|---|---|
| Language | Kotlin (JVM 21) |
| Framework | Ktor (Netty engine) |
| Database | PostgreSQL |
| ORM | Exposed (DSL) + HikariCP |
| Migrations | Flyway |
| Serialization | kotlinx.serialization (JSON) |
| Build | Gradle KTS + version catalog |
| Config | HOCON (`application.conf`) + env overrides |
| Auth | Public endpoints (no auth). `Authorization: Bearer <token>` reserved for future write endpoints. |

---

## Project Layout

```
zeus/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/libs.versions.toml
├── src/main/kotlin/com/portosaber/api/
│   ├── Application.kt
│   ├── config/AppConfig.kt
│   ├── plugins/
│   │   ├── Serialization.kt
│   │   ├── StatusPages.kt
│   │   ├── CORS.kt
│   │   ├── Routing.kt
│   │   ├── Monitoring.kt
│   │   └── Database.kt
│   ├── domain/
│   │   ├── model/Work.kt
│   │   ├── model/Category.kt
│   │   └── repository/WorkRepository.kt
│   ├── data/
│   │   ├── db/Database.kt
│   │   ├── db/WorksTable.kt
│   │   ├── db/WorkScreenshotsTable.kt
│   │   └── repository/WorkRepositoryImpl.kt
│   └── routes/
│       ├── WorkRoutes.kt
│       └── dto/
│           ├── WorkDto.kt
│           ├── ListWorksQuery.kt
│           ├── PageDto.kt
│           └── ErrorDto.kt
├── src/main/resources/
│   ├── application.conf
│   ├── logback.xml
│   └── db/migration/
│       ├── V1__init.sql
│       └── V2__seed_sample_works.sql
└── src/test/kotlin/com/portosaber/api/routes/
    └── WorkRoutesTest.kt
```

---

## Data Model

Mirrors `PortfolioWork` from the portosaber Android app.

```
Work
  id             UUID
  title          String
  description    String          (long-form)
  category       Category enum
  createdDate    LocalDate       (ISO 8601: YYYY-MM-DD)
  thumbnailUrl   String?
  videoUrl       String?
  screenshotUrls List<String>    (ordered, separate table)
```

```kotlin
enum class Category { PAINTING, SONG, MUSIC_VIDEO, ANDROID_APP }
```

---

## Database Schema

### Flyway `V1__init.sql`

```sql
CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TABLE works (
  id            UUID        PRIMARY KEY,
  title         TEXT        NOT NULL,
  description   TEXT        NOT NULL,
  category      TEXT        NOT NULL CHECK (category IN ('PAINTING','SONG','MUSIC_VIDEO','ANDROID_APP')),
  created_date  DATE        NOT NULL,
  thumbnail_url TEXT,
  video_url     TEXT,
  inserted_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE work_screenshots (
  work_id  UUID NOT NULL REFERENCES works(id) ON DELETE CASCADE,
  position INT  NOT NULL,
  url      TEXT NOT NULL,
  PRIMARY KEY (work_id, position)
);

CREATE INDEX idx_works_category     ON works(category);
CREATE INDEX idx_works_created_date ON works(created_date DESC);
CREATE INDEX idx_works_title_trgm   ON works USING gin (title gin_trgm_ops);
```

---

## API Reference

Base URL: `/api/v1`

### `GET /api/v1/works` -- List works

#### Query parameters

| Param      | Type     | Default       | Notes |
|------------|----------|---------------|-------|
| `category` | string[] | (all)         | Repeatable. Values: `PAINTING`, `SONG`, `MUSIC_VIDEO`, `ANDROID_APP` (case-insensitive). OR-combined. |
| `q`        | string   | (none)        | Case-insensitive trigram match on `title` and `description`. |
| `from`     | date     | (none)        | Inclusive lower bound on `createdDate` (`YYYY-MM-DD`). |
| `to`       | date     | (none)        | Inclusive upper bound on `createdDate`. |
| `sort`     | string   | `-createdDate` | Comma-separated. Allowed fields: `createdDate`, `title`. Prefix `-` = descending. |
| `page`     | int      | `1`           | 1-based. |
| `pageSize` | int      | `20`          | Max `100`. |

#### Response `200 OK`

```json
{
  "data": [
    {
      "id": "f5b3a1c0-...",
      "title": "Mountain Study",
      "description": "Oil on canvas...",
      "category": "PAINTING",
      "createdDate": "2025-08-12",
      "thumbnailUrl": "https://cdn.example.com/thumb.jpg",
      "videoUrl": null,
      "screenshotUrls": [
        "https://cdn.example.com/1.jpg",
        "https://cdn.example.com/2.jpg"
      ]
    }
  ],
  "page": 1,
  "pageSize": 20,
  "total": 137,
  "totalPages": 7,
  "sort": ["-createdDate"],
  "filters": {
    "category": ["PAINTING"],
    "q": "mountain",
    "from": "2025-01-01",
    "to": null
  }
}
```

#### Error `400 Bad Request`

```json
{
  "error": "invalid_query",
  "details": {
    "category": "unknown value 'music'; allowed: PAINTING, SONG, MUSIC_VIDEO, ANDROID_APP",
    "sort": "unknown field 'rating'; allowed: createdDate, title"
  }
}
```

---

### `GET /api/v1/works/{id}` -- Single work

- `200` -- Work object (same shape as item in list response).
- `404` -- `{ "error": "not_found" }`

---

### `GET /api/v1/categories` -- Category list with counts

```json
{
  "categories": [
    { "value": "PAINTING",     "label": "Painting",     "count": 42 },
    { "value": "SONG",         "label": "Song",         "count": 15 },
    { "value": "MUSIC_VIDEO",  "label": "Music Video",  "count": 7  },
    { "value": "ANDROID_APP",  "label": "Android App",  "count": 3  }
  ]
}
```

---

### `GET /healthz` -- Liveness check

```json
{ "status": "ok" }
```

---

## Validation Rules

- `category` normalized to `UPPER_SNAKE` before matching; unknown values -> `400`.
- `sort` tokens validated against allow-list; unknowns -> `400`. Stable tiebreak: `id ASC`.
- `pageSize` must be in `[1, 100]`; `page` must be >= `1`.
- If both `from` and `to` are supplied: `from <= to`, else `400`.
- `q` trimmed of whitespace; blank after trimming is treated as absent.

---

## Request Flow

```
Android app
  └─ GET /api/v1/works?category=PAINTING&sort=-createdDate&page=2
       │
       ▼
  Ktor routing
       │
       ▼
  Query parser & validator
       │ invalid ──► 400 ErrorDto
       │ valid
       ▼
  WorkRepository.list(query)
       │
       ▼
  Exposed DSL → PostgreSQL
  (works JOIN work_screenshots)
       │
       ▼
  PageDto<WorkDto>  →  JSON  →  200 OK
```

---

## Sample Requests

```
# All works, newest first (default)
GET /api/v1/works

# Songs and music videos, A-Z by title
GET /api/v1/works?category=SONG&category=MUSIC_VIDEO&sort=title

# 2025 paintings matching "mountain"
GET /api/v1/works?category=PAINTING&from=2025-01-01&to=2025-12-31&q=mountain

# Page 3, 50 per page
GET /api/v1/works?page=3&pageSize=50

# Single work
GET /api/v1/works/f5b3a1c0-4e2a-4b6d-9c8f-123456789abc
```

---

## Out of Scope (Later Phases)

- `POST / PUT / DELETE /works` -- admin-authed write endpoints.
- File upload for thumbnails, screenshots, videos.
- CDN / caching layer.
- Rate limiting.
- OpenAPI / Swagger UI generation.
