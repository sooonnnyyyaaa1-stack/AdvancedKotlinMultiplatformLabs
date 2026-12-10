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

## Лабораторна робота №6 — авторизація, токени, KSafe

| Пункт завдання | Де в коді |
|---|---|
| Бібліотеки Ktor (ktor-client-auth) і KSafe | `gradle/libs.versions.toml`, `shared/build.gradle.kts`; KSafe для кожної платформи — `di/PlatformModule.*.kt` |
| Мережевий стек авторизації | `data/auth/` — запити, моделі, `AuthApiService`, `AppAuthRepository`; `domain/auth/` — `AuthRepository`, use case'и |
| Безпечне збереження токенів | `data/security/SecureStorage.kt`, `AppSecureStorage.kt` (KSafe) |
| Автоматичне оновлення токенів | `di/AppModule.kt` — плагін `Auth` / `bearer { loadTokens / refreshTokens }` |
| MVI екрана входу + use case | `presentation/login/LoginViewModel.kt` → `LoginUseCase` |
| Обробка помилок, снекбар через події | `LoginError.kt`, `LoginEvent.ShowError`, `LoginScreen.kt` |
| Домашня сторінка | `presentation/home/` |
| Навігація з ознакою авторизації | `AppViewModel.kt` (`IsAuthorizedUseCase`), `App.kt` |

**Як це працює.**
1. На екрані входу `LoginUseCase` надсилає `POST /auth/login` на dummyjson.
2. Сервер повертає `accessToken` і `refreshToken` — вони шифруються і зберігаються через KSafe.
3. Основний HTTP-клієнт сам додає `Authorization: Bearer <accessToken>` до кожного запиту.
4. Коли access-токен прострочується, сервер відповідає 401 — Ktor автоматично робить `POST /auth/refresh`,
   зберігає нову пару токенів і повторює запит. Якщо оновити не вдалося — токени видаляються, і застосунок повертає на вхід.
5. Для входу й оновлення використовується окремий клієнт без плагіна `Auth`, щоб запит оновлення не зациклився.

**Як перевірити оновлення токенів.** Access-токен навмисно живе 1 хвилину (`ACCESS_TOKEN_LIFETIME_MINUTES`).
Увійдіть, зачекайте хвилину й натисніть «Оновити профіль» на домашній сторінці — у Logcat з’являться
записи `Access token expired, refreshing…` і `Tokens refreshed`.

**Навігація:** Знайомство → Вхід → Домашня → Колекція. Якщо користувач уже входив (є збережені токени),
застосунок одразу відкриває домашню сторінку. «Вийти» видаляє токени й повертає на вхід.

Тестовий акаунт dummyjson: `emilys` / `emilyspass`.

## Лабораторна робота №7 — адаптивна розмітка (WindowSizeClass)

Бібліотека `material3-adaptive`: `currentWindowAdaptiveInfoV2().windowSizeClass` повертає клас розміру вікна.
Помічник `presentation/ui/WindowLayout.kt` перетворює його на три типи розмітки:

| Тип | Коли | Онбординг | Вхід |
|---|---|---|---|
| `COMPACT` | ширина < 600 dp (телефон у портреті) | емблема над текстом, індикатор над кнопками | одна колонка |
| `MEDIUM` | 600–840 dp (планшет у портреті) | одна колонка, більша емблема і заголовок | форма в рамці-картці по центру |
| `EXPANDED` | ≥ 840 dp (планшет у ландшафті, ПК, браузер) | дві панелі: емблема ліворуч, текст праворуч | дві панелі: бренд ліворуч, форма праворуч |
| низьке вікно | висота < 480 dp (телефон у ландшафті) | дві панелі, менша емблема, все в один рядок | дві панелі, опис бренду прихований |

Розмітка перебудовується «на льоту» — при повороті екрана або зміні розміру вікна на ПК чи в браузері.
У Android Studio всі чотири варіанти видно в прев’ю (`@PreviewWindowSizes`) у файлах `OnboardingScreen.kt` і `LoginScreen.kt`.

## Лабораторна робота №8 — Paging і розмітка «список–деталі»

Домашня сторінка (відкривається одразу після входу) — динамічний список товарів бутика, що підвантажується сторінками.

| Пункт завдання | Де в коді |
|---|---|
| Залежності paging-common, paging-compose | `gradle/libs.versions.toml`, `shared/build.gradle.kts` |
| API: одна сторінка (`limit`, `skip`, у відповіді `total`) | `ProductApiService.getProductsPage(...)` → `GET /products/category/{slug}?limit=&skip=` |
| Репозиторій без типів пагінації | `ProductRepository.getProductsPage(...)`: `Result<Products>` |
| Use case у DI | `domain/products/obtain/ObtainProductsPageUseCase.kt`, `di/AppModule.kt` |
| PagingSource | `presentation/home/paging/ProductsPagingSource.kt` |
| Pager у ViewModel | `HomeViewModel.products` — `Pager(PagingConfig(...)) { ProductsPagingSource(...) }.flow.cachedIn(viewModelScope)` |
| UI: LazyColumn, `itemKey { it.id }`, стани refresh / append, `retry()`, `refresh()` | `presentation/home/HomeScreen.kt` → `ProductList` |
| Розмітка «список–деталі» | `HomeScreen.kt` → `HomeListDetail` (`NavigableListDetailPaneScaffold`), `ProductDetail.kt` |

**Ключ сторінки.** Асортимент бутика — кілька категорій dummyjson, тому ключ `ProductsPageKey(categoryIndex, skip)`:
спочатку гортаються всі сторінки першої категорії, потім другої і так далі. `nextKey = null`, коли закінчилась остання категорія.
Розмір сторінки навмисно малий (4), щоб було видно підвантаження. Вибір категорії-фільтра перестворює `Pager`.

**Стани списку:** перше завантаження — індикатор по центру; помилка — повідомлення з кнопкою «Спробувати ще» (`retry()`);
підвантаження — «Завантажуємо ще…» внизу; помилка підвантаження — кнопка «Спробувати ще» внизу; кінець — «Це вся колекція».
Кнопка «Оновити» викликає `refresh()` (з першої сторінки).

**Список–деталі:** на телефоні — список, а по натисканню деталі відкриваються замість нього;
на широкому екрані (планшет у ландшафті, ПК, браузер) — список ліворуч, деталі праворуч.

## Архітектура

```
shared/src/commonMain/kotlin/com/sofiia/luxuryboutique/
├── data/
│   ├── common/Result.kt              — Success / Failure, map, safeRequest
│   ├── local/preferences/            — налаштування користувача (multiplatform-settings)
│   ├── security/                     — безпечне сховище токенів (KSafe)
│   ├── auth/                         — вхід, оновлення токенів, профіль (Ktor)
│   └── products/                     — репозиторій, моделі, Ktor-клієнт
├── domain/
│   ├── auth/                         — інтерфейс репозиторію авторизації, use case'и входу / виходу / сесії
│   ├── products/                     — інтерфейс репозиторію товарів, категорії, use case'и
│   ├── preferences/                  — інтерфейс репозиторію налаштувань
│   ├── onboarding/                   — чи пройдено знайомство / зберегти проходження
│   └── settings/                     — вибрана категорія, лічильник візитів
├── presentation/
│   ├── theme/                        — кольори, шрифти, форми
│   ├── navigation/                   — ключі екранів для Navigation 3
│   ├── ui/                           — WindowLayout (адаптивність), CenteredScrollColumn, прев'ю, ObserveEvents
│   ├── onboarding/                   — екран знайомства (Pager, MVI)
│   ├── login/                        — екран входу (MVI, валідація, помилки)
│   ├── home/                         — домашня сторінка: список із Paging, деталі товару, list-detail
│   ├── catalog/                      — каталог (MVI)
│   ├── AppViewModel.kt               — вибір стартового екрана
│   └── App.kt                        — NavDisplay: знайомство → вхід → домашня → каталог
└── di/                               — Koin: AppModule.kt + PlatformModule (KSafe для кожної платформи)
```

## Запуск

- Android: конфігурація `androidApp` в Android Studio
- Desktop: `./gradlew :desktopApp:run`
- Web (Wasm): `./gradlew :webApp:wasmJsBrowserDevelopmentRun`
- iOS: відкрити `iosApp` у Xcode
