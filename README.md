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
| multiplatform-settings | `data/local/preferences/` — прапорець знайомства, вибрана категорія, лічильник візитів |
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

Знайомство показується лише до першого проходження (прапорець зберігається в налаштуваннях).
Щоб побачити його ще раз, очистіть дані застосунку (Android: Налаштування → Застосунки → Luxury Boutique → Сховище → Очистити дані).

## Лабораторна робота №5 — Navigation 3, онбординг MVI, екран авторизації

| Пункт завдання | Де в коді |
|---|---|
| Navigation 3 | `presentation/App.kt` (`NavDisplay`), ключі екранів — `presentation/navigation/Destinations.kt` |
| Koin | `di/AppModule.kt` — модулі мережі, даних, domain і ViewModel |
| multiplatform-settings через репозиторій | `domain/preferences/PreferencesRepository.kt` (інтерфейс) → `data/local/preferences/AppPreferencesRepository.kt` |
| MVI для онбордингу + use case збереження | `presentation/onboarding/Onboarding{Action,Event,State,ViewModel}.kt`, `domain/onboarding/MarkOnboardingPassedUseCase.kt` |
| Перехід онбординг → авторизація | `App.kt`: `backStack.add(Login)` + `backStack.remove(Onboarding)` |
| ViewModel головного екрана + перевірка онбордингу | `presentation/AppViewModel.kt`, `domain/onboarding/IsOnboardingPassedUseCase.kt` |
| Стартовий екран залежно від онбордингу | `AppViewModel.startDestination` |
| Екран авторизації: дизайн і MVI | `presentation/login/Login{Action,Event,State,ViewModel,Screen}.kt` |
| Валідація імені та пароля | `presentation/login/LoginValidator.kt` |
| Дії клавіатури (Далі → пароль, Готово → вхід) | `LoginScreen.kt`, `KeyboardActions(onNext = …)` та `KeyboardActions(onDone = …)` |

**Правила валідації.** Ім’я користувача: не порожнє, 3–30 символів, лише латинські літери, цифри, `.`, `_`, `-`.
Пароль: не порожній, без пробілів, щонайменше 8 символів. Правила узгоджені з тестовими акаунтами
dummyjson (наприклад `emilys` / `emilyspass`), щоб у наступній лабі підключити справжній вхід.
Помилка з’являється після натискання «Увійти» і зникає, щойно поле стане правильним.

**Навігація:** Знайомство → Вхід → Колекція. Кнопка «Вийти» в каталозі повертає на екран входу.

## Архітектура

```
shared/src/commonMain/kotlin/com/sofiia/luxuryboutique/
├── data/
│   ├── common/Result.kt              — Success / Failure, map, safeRequest
│   ├── local/preferences/            — налаштування користувача (multiplatform-settings)
│   └── products/                     — репозиторій, моделі, Ktor-клієнт
├── domain/
│   ├── products/                     — інтерфейс репозиторію товарів, категорії, use case'и
│   ├── preferences/                  — інтерфейс репозиторію налаштувань
│   ├── onboarding/                   — чи пройдено знайомство / зберегти проходження
│   └── settings/                     — вибрана категорія, лічильник візитів
├── presentation/
│   ├── theme/                        — кольори, шрифти, форми
│   ├── navigation/                   — ключі екранів для Navigation 3
│   ├── onboarding/                   — екран знайомства (Pager, MVI)
│   ├── login/                        — екран входу (MVI, валідація)
│   ├── catalog/                      — каталог (MVI)
│   ├── AppViewModel.kt               — вибір стартового екрана
│   └── App.kt                        — NavDisplay: знайомство → вхід → каталог
└── di/AppModule.kt                   — Koin
```

## Запуск

- Android: конфігурація `androidApp` в Android Studio
- Desktop: `./gradlew :desktopApp:run`
- Web (Wasm): `./gradlew :webApp:wasmJsBrowserDevelopmentRun`
- iOS: відкрити `iosApp` у Xcode
