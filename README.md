# Lil'Pokedex

Учебное Android-приложение на **Kotlin + XML**: список первых 150 покемонов из PokeAPI и карточка покемона.

![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-minSdk%2029-3DDC84?logo=android&logoColor=white)
![UI](https://img.shields.io/badge/UI-XML%20%2B%20Material-blue)
![Unit tests](https://img.shields.io/badge/unit%20tests-2-brightgreen)
![Espresso](https://img.shields.io/badge/Espresso-2-brightgreen)

<details>
<summary>Скриншоты приложения</summary>

<p align="center">
  <img src="screenshots/pokedex1.jpg" width="230" alt="Сплэш-скрин">
  <img src="screenshots/pokedex2.jpg" width="230" alt="Экран Покедекс">
  <img src="screenshots/pokedex3.jpg" width="230" alt="Экран Сравнение">
</p>

<p align="center">
  <img src="screenshots/pokedex4.jpg" width="230" alt="Экран Коллекция">
  <img src="screenshots/pokedex5.jpg" width="230" alt="Карточка покемона">
</p>

</details>

<details>
<summary>ИИ-редизайн</summary>

<p align="center">
  <img src="screenshots/redesign1.jpg" width="230" alt="Экран Покедекс — редизайн">
  <img src="screenshots/redesign2.jpg" width="230" alt="Экран Сравнение — редизайн">
  <img src="screenshots/redesign3.jpg" width="230" alt="Экран Коллекция — редизайн">
</p>

<p align="center">
  <img src="screenshots/redesign4.jpg" width="230" alt="Карточка покемона — редизайн">
</p>

</details>

## Содержание

- [О проекте](#о-проекте)
- [Быстрый старт](#быстрый-старт)
- [Как это работает](#как-это-работает)
- [Структура проекта](#структура-проекта)
- [Архитектура](#архитектура)
- [Тесты](#тесты)
- [Сценарий демонстрации](#сценарий-демонстрации)
- [Частые проблемы](#частые-проблемы)

## О проекте

Приложение показывает список первых 150 покемонов и карточку покемона: картинка, номер, имя, типы, рост, вес, способности и характеристики. Данные приходят с PokeAPI.

### Что демонстрирует проект

- MVVM: `ViewModel` + `LiveData` + `sealed interface` состояния
- Navigation Component и нижнее меню
- `RecyclerView` на `ListAdapter` + `DiffUtil`, картинки через Coil
- Хранение избранного в `SharedPreferences` (JSON через Gson)
- Unit-тесты (JUnit) и UI-тесты (Espresso)

### Возможности

- Загружает первых 150 покемонов с PokeAPI и показывает их сеткой
- Открывает карточку покемона: картинка, номер, имя, типы, рост, вес, способности, характеристики
- Добавляет покемонов в избранное; коллекция сохраняется на устройстве
- Сравнивает двух покемонов: победитель, шанс победы, ходы до победы, таблица характеристик
- Показывает ошибку и кнопку «Повторить», если загрузка не удалась
- Нижнее меню: «Покедекс», «Сравнение», «Коллекция»

### Технологии

| Область | Технология | Версия |
|---|---|---|
| Язык | Kotlin | 2.x |
| UI | XML, Material Components | 1.14.0 |
| Сеть | Retrofit, OkHttp, Gson | 2.9.0 |
| Картинки | Coil | 2.4.0 |
| Unit-тесты | JUnit 4 | 4.13.2 |
| UI-тесты | Espresso | 3.7.0 |
| Тестовый раннер | AndroidX Test (`ext:junit`) | 1.3.0 |
| Сборка | Gradle (Kotlin DSL) | — |

## Быстрый старт

### Требования

- Android Studio (актуальная стабильная версия)
- JDK 17 или новее
- Эмулятор или телефон с Android 10+ (API 29+)
- Интернет на устройстве — данные грузятся с PokeAPI

### Запуск

1. Склонируйте репозиторий:

   ```bash
   git clone https://github.com/Kowalski-553/LilPokedex.git
   ```

2. Откройте папку проекта в Android Studio: **File → Open**.
3. Дождитесь завершения Gradle Sync.
4. Выберите конфигурацию `app` и нажмите **Run**.

## Как это работает

### Экраны

| Экран | Что показывает | Откуда данные |
|---|---|---|
| Покедекс | Сетка 2 колонки: номер, картинка, имя, кнопка избранного | `GET pokemon?limit=150&offset=0` |
| Карточка покемона | Картинка, номер, имя, типы, рост, вес, способности, 6 характеристик | `GET pokemon/{id}` |
| Сравнение | Дуэль двух покемонов: победитель, шанс победы, ходы до победы, таблица характеристик | `GET pokemon/{id}` |
| Коллекция | Избранные покемоны, хранятся на устройстве | `SharedPreferences` |

### Пример

Покемон из ответа API с `id = 25` и `name = "pikachu"` показывается как `#025` и «Pikachu»: номер дополняется нулями до трёх цифр, первая буква имени становится заглавной. Рост приходит в дециметрах, вес — в гектограммах: 4 дм → «0,4 м», 60 гектограмм → «6,0 кг».

## Структура проекта

```text
app/src
├── main
│   ├── java/com/example/lilpokedex
│   │   ├── MainActivity.kt          # нижнее меню и навигация
│   │   ├── data
│   │   │   ├── PokedexRepository.kt # загрузка списка и карточки
│   │   │   ├── api/                 # Retrofit, DTO, маппинг
│   │   │   ├── compare/             # симуляция дуэли (PokemonBattleCalculator)
│   │   │   ├── favorites/           # избранное в SharedPreferences
│   │   │   └── model/               # PokemonPreview, PokemonDetail
│   │   ├── viewmodel/               # ViewModel + LiveData (список, карточка, сравнение, избранное)
│   │   └── ui/                      # фрагменты, адаптеры, PokemonFormat
│   └── res                          # layout, menu, navigation, values
├── test/java/com/example/lilpokedex/ui      # unit-тесты (JVM)
│   └── PokemonFormatTest.kt
└── androidTest/java/com/example/lilpokedex  # Espresso-тесты (устройство)
    └── MainActivityTest.kt
```

## Архитектура

```mermaid
flowchart LR
    A[MainActivity] --> F[Фрагменты]
    F --> VM[ViewModel]
    VM --> R[PokedexRepository]
    R --> P[(PokeAPI)]
    F --> Fmt[PokemonFormat]

    U[PokemonFormatTest<br/>JUnit] -.-> Fmt
    E[MainActivityTest<br/>Espresso] -.-> A
```

Порядок загрузки списка:

```mermaid
sequenceDiagram
    participant U as Пользователь
    participant F as PokedexFragment
    participant VM as PokedexViewModel
    participant R as PokedexRepository
    participant A as PokeAPI

    U->>F: открывает экран «Покедекс»
    F->>VM: loadPokedex()
    VM->>R: loadPokedex(onSuccess, onError)
    R->>A: GET pokemon?limit=150&offset=0
    A-->>R: список покемонов
    R-->>VM: onSuccess(список покемонов)
    VM-->>F: LiveData: Success
    F-->>U: сетка покемонов
```

## Тесты

Всего 4 теста: 2 unit-теста и 2 Espresso-теста.

### Unit-тесты

Работают на JVM, устройство не нужно.

```bash
./gradlew test
```

Запуск одного класса:

```bash
./gradlew test --tests "com.example.lilpokedex.ui.PokemonFormatTest"
```

HTML-отчёт (создаётся после запуска тестов): `app/build/reports/tests/testDebugUnitTest/index.html`

| Класс | Тестов | Что проверяет |
|---|---|---|
| `PokemonFormatTest` | 2 | Заглавная буква в имени, номер с нулями до трёх цифр |

### Espresso-тесты

Запускают приложение на эмуляторе или телефоне и действуют как пользователь.

```bash
./gradlew connectedAndroidTest
```

Запуск одного класса:

```bash
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.lilpokedex.MainActivityTest
```

HTML-отчёт (создаётся после запуска тестов на устройстве): `app/build/reports/androidTests/connected/debug/index.html`

XML-результаты: `app/build/outputs/androidTest-results/connected/debug/`

Перед запуском отключите анимации в «Параметрах разработчика»: масштаб анимации окна, масштаб анимации перехода и длительность анимации. Иначе тесты могут работать нестабильно.

| Тест | Что проверяет |
|---|---|
| `startScreen_showsBottomNavigation` | На стартовом экране видно нижнее меню |
| `clickComparisonTab_selectsComparisonTab` | Нажатие на вкладку «Сравнение» делает её активной |

### Соглашения

- Имя теста: `метод_условие_ожидаемыйРезультат`
- Структура теста: Arrange → Act → Assert (подготовка, действие, проверка)
- Пакеты тестов повторяют пакеты основного кода
- Тексты в Espresso сравниваются через `R.string...`, а не через строки в коде

## Сценарий демонстрации

1. Запустите `./gradlew test`. Оба теста зелёные.
2. В `PokemonFormat.kt` замените `"#%03d"` на `"#%d"` и запустите тесты снова. Упадёт `formatPokemonNumber_twoDigitId_returnsPaddedNumber`.
3. Верните формат назад.
4. Запустите `./gradlew connectedAndroidTest` и понаблюдайте на эмуляторе, как тест сам открывает приложение и нажимает вкладку «Сравнение».

## Частые проблемы

<details>
<summary>Gradle Sync завершается с ошибкой версии JDK</summary>

Откройте **Settings → Build, Execution, Deployment → Build Tools → Gradle** и выберите JDK 17 или новее в поле **Gradle JDK**.

</details>

<details>
<summary>connectedAndroidTest пишет «No connected devices»</summary>

Запустите эмулятор или подключите телефон с включённой отладкой по USB. Проверьте, что устройство видно: `adb devices`.

</details>

<details>
<summary>Espresso-тесты иногда падают без причины</summary>

Отключите анимации на устройстве (см. раздел «Тесты»). Также убедитесь, что экран эмулятора разблокирован.

</details>

<details>
<summary>Не получается найти HTML-отчёт тестов</summary>

Отчёты лежат в папке `build` внутри модуля `app`, а Android Studio по умолчанию скрывает её в режиме **Android**. Переключитесь на режим **Project** или откройте файл из терминала:

```bash
xdg-open app/build/reports/tests/testDebugUnitTest/index.html   # Linux
open app/build/reports/tests/testDebugUnitTest/index.html       # macOS
```

Отчёт Espresso-тестов появляется только после успешного запуска `./gradlew connectedAndroidTest` на эмуляторе или телефоне.

</details>

<details>
<summary>В приложении ошибка загрузки</summary>

Проверьте интернет на эмуляторе или телефоне: список и карточка грузятся с `pokeapi.co`.

</details>

## Автор

Автор — [Kowalski-553](https://github.com/Kowalski-553).