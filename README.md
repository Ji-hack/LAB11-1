# LAB11 — Android GPS Tracker

An Android application that tracks the device's GPS location and sends coordinates to a remote PHP/MySQL server in real time.

## Features

- Requests fine/coarse location and phone state permissions at runtime
- Listens for GPS updates (min interval: 60s, min distance: 150m)
- Displays latitude, longitude, altitude, and accuracy on screen
- Sends each position to a REST endpoint via Retrofit (HTTP POST)
- Includes a PHP back-end with PDO/MySQL for persistence

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Android | Java, Retrofit 2, OkHttp, ViewBinding |
| Back-end | PHP 8, PDO, MySQL |
| Build | Gradle (Kotlin DSL) |

## Project Structure

```
app/src/main/java/com/example/localisationsmartphone/
├── MainActivity.java       # UI + GPS logic
└── ApiService.java         # Retrofit interface

(server-side PHP)
├── createPosition.php      # Entry point (POST)
├── classe/Position.php     # Domain model
├── connexion/Connexion.php # PDO wrapper
├── dao/IDao.php            # Generic DAO interface
└── service/PositionService.php  # Business logic
```

## Setup

1. Import the project in Android Studio.
2. Set `SERVER_URL` in `MainActivity.java` to your server's IP.
3. Deploy the PHP files to your web server (Apache/Nginx + MySQL).
4. Create the database:

```sql
CREATE DATABASE localisation CHARACTER SET utf8mb4;
USE localisation;
CREATE TABLE position (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    latitude       DOUBLE        NOT NULL,
    longitude      DOUBLE        NOT NULL,
    date_position  DATETIME      NOT NULL,
    imei           VARCHAR(64)   NOT NULL
);
```

5. Build & run on a physical device (GPS doesn't work on emulator).
