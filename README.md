# Автотесты сайта и приложения Wikipedia (итоговый проект)

Итоговый проект курса **«Тестирование сервисов и приложений»**: набор автоматизированных UI-тестов для сайта **ru.wikipedia.org** (Selenium WebDriver + TestNG), мобильного приложения **Wikipedia для Android** (Appium + TestNG) и дополнительные проверки открытого **Wikipedia API** (RestAssured).

Проект организован по Page Object Model, имеет разумное разделение на пакеты (`config`, `driver`, `base`, `pages`, `tests`, `utils`) и настраивается через один файл `config.properties`.

---

## 1. Стек технологий

| Слой | Технологии |
|---|---|
| Язык | Java 11+ (проверено на Java 21) |
| Сборка | Maven 3.9+ |
| Веб-тесты | Selenium WebDriver 4.26, TestNG 7.10 |
| Мобильные тесты | Appium Java Client 9.3 (драйвер UiAutomator2), TestNG 7.10 |
| API-тесты | RestAssured 5.5 |
| Драйверы | WebDriverManager 5.9 (автоматическая загрузка) |
| Отчёты | встроенные отчёты TestNG (`test-output/`) + скриншоты при падении |

---

## 2. Структура проекта

```
final-project-autotests/
├── pom.xml                          # зависимости и профили запуска (default / api / mobile / all)
├── testng-web.xml                   # набор веб-тестов
├── testng-mobile.xml                # набор мобильных тестов
├── testng-api.xml                   # набор API-тестов
├── src/test/java/qa/autotests/
│   ├── config/Config.java           # чтение config.properties (+ переопределение через -D)
│   ├── driver/DriverFactory.java    # создание Chrome/Firefox (headless по настройке)
│   ├── driver/MobileDriverHolder.java
│   ├── driver/ScreenshotListener.java  # скриншот при падении теста
│   ├── base/BaseWebTest.java        # браузер на тестовый класс (@BeforeClass/@AfterClass)
│   ├── base/BaseMobileTest.java     # сессия Appium на каждый тест + capabilities
│   ├── base/BaseApiTest.java        # RestAssured spec (baseURI, User-Agent)
│   ├── pages/web/                   # Page Object'ы сайта
│   │   ├── MainPage.java            # главная: поиск, главное меню
│   │   ├── ArticlePage.java         # статья: заголовок, инфобокс, оглавление, языки
│   │   └── LoginPage.java           # форма входа (+ обход бот-проверки)
│   ├── pages/mobile/                # Page Object'ы приложения Wikipedia
│   │   ├── OnboardingPage.java      # пропуск онбординга (view-based и Compose-варианты)
│   │   ├── ExplorePage.java         # главный экран приложения
│   │   ├── SearchPage.java          # экран поиска: ввод, результаты, кнопка языка
│   │   ├── MobileArticlePage.java   # экран статьи: заголовок (WebView h1), прокрутка
│   │   └── LanguagesPage.java       # экраны выбора/добавления языка
│   ├── tests/web/                   # 6 веб-сценариев (11 тестовых запусков с DataProvider)
│   ├── tests/mobile/MobileTests.java# 5 мобильных сценариев
│   ├── tests/api/ApiTests.java      # 3 API-проверки
│   └── utils/                       # PageLoadRetrier (повтор при 429), ClickUtils
└── src/test/resources/config.properties  # все настройки в одном месте
```

---

## 3. Что проверяют тесты

### Веб-тесты (сайт ru.wikipedia.org, Chrome/Firefox)

| # | Класс / тест | Сценарий |
|---|---|---|
| 1 | `MainPageTests.mainPageOpensWithCoreElements` | Главная страница открывается: заголовок вкладки, логотип, строка поиска |
| 2 | `SearchTests.searchFindsArticle` (DataProvider: Собака, Москва, Солнечная система) | Поиск статьи по ключевому слову; открытие статьи с совпадающим заголовком (учтён и вариант «Результаты поиска») |
| 3 | `NavigationTests.menuOpensRandomArticle` | Главное меню → «Случайная статья»: URL ведёт на статью, заголовок непустой |
| 4 | `LoginFormTests.loginWithWrongCredentialsShowsError` | Форма входа: неверные данные → сообщение об ошибке (при необходимости проходится бот-проверка) |
| 5 | `ArticleTests.articleShowsKeyElements` | Статья «Москва»: заголовок h1, изображение в инфобоксе, первый абзац текста |
| 6 | `ArticleTests.tocNavigationScrollsToSection` | Навигация по оглавлению статьи: клик по разделу «История» меняет URL (якорь #История) |

### Мобильные тесты (приложение Wikipedia, Android + Appium)

| # | Тест | Сценарий |
|---|---|---|
| М1 | `mainScreenShowsSearchBox` | После запуска приложения главный экран загружен: строка поиска видна |
| М2 | `searchArticleByKeyword` (DataProvider: Berlin, Java, Elephant) | Поиск статьи по ключевому слову, проверка результатов |
| М3 | `openArticleAndVerifyTitle` | Открытие статьи из поиска и проверка её заголовка («Berlin») |
| М4 | `scrollArticleToSection` | Прокрутка статьи до раздела «History/История» и проверка наличия |
| М5 | `changeLanguageAndSearch` | Добавление языка (Deutsch) и проверка, что поиск работает |

Локаторы мобильных тестов сверены с исходным кодом официального приложения (репозиторий `wikimedia/apps-android-wikipedia`, версия **r/50625**) и включают резервные варианты: онбординг поддерживает и «старый» view-based, и новый Jetpack Compose вариант; поле поиска ищется по видимому `EditText`; заголовок статьи берётся из WebView (h1) с фолбэком на нативный тулбар.

### API-тесты (дополнительные)

| # | Тест | Проверка |
|---|---|---|
| 1 | `summaryEndpointReturnsArticle` | `GET /api/rest_v1/page/summary/Википедия`: код 200, поля title/extract |
| 2 | `searchApiReturnsResults` | `GET /w/api.php?action=query&list=search`: поиск возвращает результаты с полем title |
| 3 | `openSearchReturnsSuggestions` | `GET /w/api.php?action=opensearch`: подсказки для «Москва» непустые |

---

## 4. Требуемое окружение

### Для веб- и API-тестов

1. **JDK 11 или новее** (проверено на Temurin 21): `java -version`, `javac -version`.
2. **Maven 3.9+**: `mvn -version`.
3. **Google Chrome** (или Firefox — поменять `web.browser=firefox` в конфиге). Драйвер скачивается автоматически через WebDriverManager.
4. Доступ в интернет до `ru.wikipedia.org`.

### Для мобильных тестов (дополнительно)

1. **Android SDK / Android Studio**, эмулятор Android API 30+ (или реальное устройство с USB-отладкой).
2. **Node.js 18+** и **Appium Server 2** с драйвером UiAutomator2:
   ```bash
   npm install -g appium@2
   appium driver install uiautomator2
   appium -v          # проверка установки
   ```
3. **APK Wikipedia** с официального источника F-Droid:
   - страница приложения: https://f-droid.org/en/packages/org.wikipedia/
   - проект проверен на версии **r/50625** (декабрь 2026). Более свежие версии тоже подходят — базовые локаторы (поиск, результаты, статья) стабильны.
   - скачанный APK положите, например, в `apps/wikipedia.apk` и укажите путь в конфиге (`mobile.apkPath`), либо оставьте путь пустым — тогда Appium запустит уже установленное приложение по `appPackage=org.wikipedia`.
4. Запущенный **эмулятор** (`adb devices` должен показать `emulator-5554` или ваш UDID).

---

## 5. Запуск тестов

Все команды выполняются в корне проекта.

### Веб-тесты + API-тесты (профиль по умолчанию)

```bash
mvn test
```

- Если тесты падают из-за блокировки драйвера, укажите пути вручную:
  ```bash
  mvn test -Dweb.chromeBinary=/путь/к/chrome -Dweb.chromeDriver=/путь/к/chromedriver
  ```
- Запуск с окном браузера (не headless): `mvn test -Dweb.headless=false`.
- Другой язык/сайт: `mvn test -Dweb.baseUrl=https://en.wikipedia.org/` (текстовые проверки тестов рассчитаны на русскую википедию).

### Только API-тесты

```bash
mvn test -Papi
```

### Мобильные тесты

1. Запустите эмулятор (или подключите устройство), убедитесь: `adb devices` показывает устройство.
2. Запустите Appium Server в отдельном терминале:
   ```bash
   appium --address 127.0.0.1 --port 4723
   ```
3. Запустите тесты:
   ```bash
   mvn test -Pmobile
   ```

   Если APK не указан в конфиге, приложение Wikipedia должно быть установлено на эмуляторе (`adb install apps/wikipedia.apk`).

   Для конкретного устройства добавьте: `mvn test -Pmobile -Dmobile.udid=emulator-5554`.

### Все тесты вместе

```bash
mvn test -Pall
```


## 6. Конфигурация

Все параметры — в `src/test/resources/config.properties`. Любой параметр можно переопределить системным свойством Maven `-D`, например:

```bash
mvn test -Dweb.baseUrl=https://ru.wikipedia.org/ -Dweb.headless=false -Dmobile.deviceName=emulator-5554 -Dmobile.apkPath=/home/user/apps/wikipedia.apk
```

| Ключ | По умолчанию | Описание |
|---|---|---|
| `web.baseUrl` | `https://ru.wikipedia.org/` | Проверяемый сайт |
| `web.browser` | `chrome` | Браузер: `chrome` или `firefox` |
| `web.headless` | `true` | Без окна браузера (для CI) |
| `web.windowWidth/Height` | `1920/1080` | Размер окна |
| `web.timeoutSeconds` | `15` | Таймаут явных ожиданий |
| `web.chromeBinary`, `web.chromeDriver` | пусто | Ручные пути (обычно не нужны) |
| `mobile.appiumServer` | `http://127.0.0.1:4723` | Адрес Appium Server |
| `mobile.deviceName` | `emulator-5554` | Имя устройства/эмулятора |
| `mobile.udid` | пусто | UDID (для реального устройства) |
| `mobile.platformVersion` | пусто | Версия Android (необязательно) |
| `mobile.appPackage` / `mobile.appActivity` | `org.wikipedia` / `.main.MainActivity` | Запуск установленного приложения |
| `mobile.apkPath` | пусто | Путь к APK: если задан, Appium сам установит приложение |
| `mobile.timeoutSeconds` | `20` | Таймаут мобильных ожиданий |
| `api.baseUrl` | `https://ru.wikipedia.org` | База для API-тестов |
| `api.userAgent` | `QA-FinalProject-Autotests/1.0 ...` | User-Agent API-клиента (Wikipedia просит опознаваемый UA) |
