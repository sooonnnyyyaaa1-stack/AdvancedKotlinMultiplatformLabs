# Luxury Wine — Kotlin Multiplatform

Лабораторні роботи з дисципліни «Кросплатформне програмування».
Застосунок — каталог магазину колекційних вин та елітного алкоголю
для Android, Desktop (JVM), Web (JS / Wasm) та iOS на Compose Multiplatform.

## Архітектура

```
shared/src/commonMain/kotlin/com/sofiia/luxurywine/
├── data/
│   ├── common/Result.kt            — обгортка Success / Failure, map, safeRequest
│   └── wines/
│       ├── AppWineRepository.kt    — реалізація репозиторію
│       ├── model/                  — моделі запитів і відповідей (Wine, NewWine, ...)
│       └── service/                — Ktor-клієнт (GET / POST / PUT / DELETE)
├── domain/wines/
│   ├── WineRepository.kt           — інтерфейс репозиторію
│   └── obtain | create | edit | remove — use case'и
├── presentation/                   — MVI: AppAction → AppViewModel → AppState / AppEvent → AppScreen
└── di/AppModule.kt                 — Koin
```

## Дані

* Каталог вин лежить у репозиторії: [`api/wines.json`](api/wines.json).
  Застосунок завантажує його по мережі з `raw.githubusercontent.com`.
* Додавання, редагування та видалення надсилаються на тестовий сервер
  [dummyjson.com](https://dummyjson.com/docs/products), який імітує збереження.

## Запуск

- Android: конфігурація `androidApp` в Android Studio або `./gradlew :androidApp:assembleDebug`
- Desktop: `./gradlew :desktopApp:run`
- Web (Wasm): `./gradlew :webApp:wasmJsBrowserDevelopmentRun`
- iOS: відкрити `iosApp` у Xcode
