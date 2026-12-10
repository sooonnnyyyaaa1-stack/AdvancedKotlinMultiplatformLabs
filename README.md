# Luxury Boutique — Kotlin Multiplatform

Лабораторні роботи з дисципліни «Кросплатформне програмування».
Застосунок — каталог люксового бутика (парфуми, годинники, прикраси, сумки, окуляри)
для Android, Desktop (JVM), Web (JS / Wasm) та iOS на Compose Multiplatform.
Дані — відкритий тестовий REST API [dummyjson.com](https://dummyjson.com/docs/products).

## Лабораторна робота №3 — MVI, use case'и, `Result.map`

* Презентаційний шар переведено з MVVM на MVI: `CatalogAction` → `CatalogViewModel` → `CatalogState` / `CatalogEvent` → `CatalogScreen`.
* Шар domain містить use case'и: `ObtainProductsUseCase`, `CreateProductUseCase`, `EditProductUseCase`, `RemoveProductUseCase`.
* Функція-розширення `map` для `Result` (`data/common/Result.kt`) використовується в `AppProductRepository`.

## Лабораторна робота №4 — тема, Kermit, налаштування, Pager, локалізація

| Пункт завдання | Де в коді |
|---|---|
| Дизайн за допомогою ШІ | Концепція нижче (розроблена з ШІ-асистентом Claude) |
| Кастомна тема (кольори, шрифти) | `presentation/theme/` — `Color.kt`, `Type.kt`, `Theme.kt`; шрифти в `composeResources/font/` |
| Логування Kermit | `CatalogViewModel`, `AppProductRepository`, `OnboardingScreen`, мережеві логи Ktor у `di/AppModule.kt` |
| multiplatform-settings | `data/common/preferences/` — прапорець знайомства, вибрана категорія, лічильник візитів |
| Знайомство з додатком на Pager (4 слайди) | `presentation/onboarding/OnboardingScreen.kt` |
| Локалізація uk / en | `composeResources/values/strings.xml` (англійська), `composeResources/values-uk/strings.xml` (українська) |

### Дизайн-концепція «Чорне золото»

* **Настрій:** стриманий люкс, як у бутиках ювелірних і парфумерних домів: багато повітря, тонкі золоті лінії, мінімум кольору.
* **Палітра:** світла тема — слонова кістка `#FAF7F2`, онікс `#16161A`, золото `#9C7A45`;
  темна тема — нічний чорний `#0E0E10`, перламутр `#EDE8DF`, шампанське золото `#D4B47C`.
  Тема перемикається разом із системною.
* **Шрифти:** Playfair Display (заголовки, ціни, монограми) + Montserrat (текст, кнопки, мітки з розрідженням літер).
  Обидва підтримують кирилицю, ліцензія SIL Open Font License.
* **Знайомство:** 4 слайди з круглою емблемою в подвійній золотій рамці (монограма «LB» і римські цифри I–III),
  сусідні слайди зменшуються та тьмяніють під час гортання, індикатор — золота «таблетка», що розтягується.
* **Каталог:** заголовок «Колекція», фільтр-чипи категорій, картки з монограмою бренду, назвою, ціною та знижкою.

### Як перевірити локалізацію

Змініть мову пристрою (або системи на ПК) на українську чи англійську і перезапустіть застосунок.

### Як побачити знайомство повторно

Знайомство показується лише при першому запуску (прапорець зберігається в налаштуваннях).
Щоб побачити його ще раз, натисніть «Знайомство» у верхній частині каталогу.

## Архітектура

```
shared/src/commonMain/kotlin/com/sofiia/luxuryboutique/
├── data/
│   ├── common/Result.kt              — Success / Failure, map, safeRequest
│   ├── common/preferences/           — налаштування користувача (multiplatform-settings)
│   └── products/                     — репозиторій, моделі, Ktor-клієнт
├── domain/products/                  — інтерфейс репозиторію, категорії, use case'и
├── presentation/
│   ├── theme/                        — кольори, шрифти, форми
│   ├── onboarding/                   — екран знайомства (Pager)
│   ├── catalog/                      — каталог (MVI)
│   └── App.kt                        — корінь: знайомство або каталог
└── di/AppModule.kt                   — Koin
```

## Запуск

- Android: конфігурація `androidApp` в Android Studio
- Desktop: `./gradlew :desktopApp:run`
- Web (Wasm): `./gradlew :webApp:wasmJsBrowserDevelopmentRun`
- iOS: відкрити `iosApp` у Xcode
