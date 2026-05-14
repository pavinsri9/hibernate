# Delhi Weather API — Spring Boot

A production-ready REST API that ingests ~100 000 hourly weather observations for Delhi
(1996–2017) from a CSV file, stores them in an H2 database, and exposes a clean query
interface.

---

## Project Structure

```
weather-api/
├── pom.xml
└── src/main/
    ├── java/com/weather/api/
    │   ├── WeatherApiApplication.java          ← Entry point
    │   ├── config/
    │   │   └── CsvDataLoader.java              ← Imports CSV on first startup
    │   ├── controller/
    │   │   └── WeatherController.java          ← REST endpoints
    │   ├── dto/
    │   │   ├── ApiResponse.java                ← Generic response envelope
    │   │   ├── WeatherDetailDTO.java           ← Weather observation DTO
    │   │   └── MonthlyTemperatureStatsDTO.java ← Temp stats DTO
    │   ├── entity/
    │   │   └── WeatherRecord.java              ← JPA entity / DB table
    │   ├── exception/
    │   │   ├── InvalidRequestException.java    ← 400 Bad Request
    │   │   └── GlobalExceptionHandler.java     ← Centralised error handling
    │   ├── repository/
    │   │   └── WeatherRepository.java          ← Data access + custom queries
    │   └── service/
    │       ├── CsvParserService.java           ← CSV → entity mapping
    │       └── WeatherService.java             ← Business logic + aggregation
    └── resources/
        ├── application.properties
        └── testset.csv                         ← Source data (~100k rows)
```

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 17+     |
| Maven | 3.8+   |

---

## Running the Application

```bash
# Build
mvn clean package -DskipTests

# Run (CSV path defaults to src/main/resources/testset.csv)
java -jar target/weather-api-1.0.0.jar

# Override CSV path at runtime
java -jar target/weather-api-1.0.0.jar --weather.csv.path=/data/testset.csv
```

On first startup the app parses the CSV and populates H2. Subsequent restarts
skip the import (idempotent check).

---

## API Reference

Base URL: `http://localhost:8080/api/weather`

All responses follow this envelope:

```json
{
  "status": "success",
  "message": "...",
  "count": 42,
  "data": [ ... ],
  "timestamp": "2024-01-01T00:00:00Z"
}
```

---

### 1. Weather for a specific date

#### 1a — Exact calendar date (all hourly observations for that day)

```
GET /api/weather/date?date=YYYY-MM-DD
```

| Parameter | Type   | Required | Description              |
|-----------|--------|----------|--------------------------|
| date      | string | yes      | Format: `YYYY-MM-DD`     |

**Example**
```
GET /api/weather/date?date=2005-06-15
```

```json
{
  "status": "success",
  "message": "Weather observations for 2005-06-15",
  "count": 8,
  "data": [
    {
      "date": "2005-06-15",
      "time": "06:00",
      "condition": "Haze",
      "temperatureCelsius": 31.0,
      "humidity": 62.0,
      "pressureHpa": 998.0,
      "heatIndexCelsius": 36.2
    }
  ]
}
```

---

#### 1b — Month-day across all years (every 15 June from 1996–2017)

```
GET /api/weather/date?month=MM&day=DD
```

| Parameter | Type | Required | Description  |
|-----------|------|----------|--------------|
| month     | int  | yes      | 1–12         |
| day       | int  | yes      | 1–31         |

**Example**
```
GET /api/weather/date?month=6&day=15
```

---

### 2. Weather for a full month across all years

```
GET /api/weather/month?month=MM
```

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| month     | int  | yes      | 1–12        |

**Example**
```
GET /api/weather/month?month=6
```

Returns all hourly observations for June across every year in the dataset.

---

### 3. Monthly temperature statistics for a given year

```
GET /api/weather/year/{year}/stats
```

| Parameter | Type | Description          |
|-----------|------|----------------------|
| year      | int  | 1996–2017            |

**Example**
```
GET /api/weather/year/2010/stats
```

```json
{
  "status": "success",
  "message": "Monthly temperature statistics for year 2010",
  "count": 12,
  "data": [
    {
      "month": 1,
      "monthName": "January",
      "highTemperatureCelsius": 25.0,
      "medianTemperatureCelsius": 14.5,
      "minTemperatureCelsius": 5.0,
      "observationCount": 744
    },
    {
      "month": 2,
      "monthName": "February",
      "highTemperatureCelsius": 28.0,
      "medianTemperatureCelsius": 18.0,
      "minTemperatureCelsius": 8.0,
      "observationCount": 672
    }
  ]
}
```

---

### Error Responses

```json
{
  "status": "error",
  "message": "Month must be between 1 and 12. Got: 13",
  "timestamp": "2024-01-01T00:00:00Z"
}
```

| HTTP Status | Trigger                              |
|-------------|--------------------------------------|
| 400         | Invalid parameter value or format    |
| 500         | Unexpected server error              |

---

## H2 Console (Development)

The H2 web console is available at `http://localhost:8080/h2-console`.

| Field    | Value                                                |
|----------|------------------------------------------------------|
| JDBC URL | `jdbc:h2:file:./data/weatherdb`                      |
| Username | `sa`                                                 |
| Password | *(empty)*                                            |

---

## Design Decisions

| Decision | Rationale |
|----------|-----------|
| H2 file-based DB | Zero infrastructure, persists between restarts, easy to swap for PostgreSQL |
| Batch insert (500 rows) | Prevents OOM on the ~100k row initial import |
| Idempotent loader | Safe to restart; checks row count before importing |
| Median in Java | H2 lacks `PERCENTILE_CONT`; computing in Java is transparent and testable |
| `@Index` on year/month/day | Keeps all three filter queries fast without full scans |
