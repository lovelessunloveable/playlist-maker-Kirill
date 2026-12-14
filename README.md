# Playlist Maker

Учебное Android-приложение для поиска музыкальных треков и управления медиатекой (курс Яндекс Практикума, спринты 3–6).

## Реализованная функциональность

- **Главный экран** — навигация по разделам «Поиск», «Плейлисты», «Избранное», «Настройки».
- **Поиск треков** — асинхронный поиск на `Dispatchers.IO` по локальному каталогу (`Storage`), состояния `Initial`, `Searching`, `Success` и `Fail`, очистка запроса и переход на экран деталей трека.
- **Медиатека** — экраны-заглушки для разделов «Плейлисты» и «Избранное».
- **Настройки** — переключение светлой/тёмной темы и системные `Intent`-действия («Поделиться приложением», «Написать в поддержку», «Пользовательское соглашение»).
- **Ресурсы** — все строки, цвета и размеры/отступы вынесены в XML-ресурсы (`strings.xml`, `colors.xml`, `dimens.xml`).

## Стек и архитектура

- Kotlin, Jetpack Compose, Material 3, Navigation Compose
- Clean Architecture (`data` / `domain` / `ui`)
- Внедрение зависимостей через **Koin**
- Kotlin Coroutines + `StateFlow`

## Требования к среде

- Android Studio с поддержкой Android Gradle Plugin 9.2.1
- JDK 17 или новее (рекомендуется JDK 21)
- Android SDK Platform 36 (`compileSdk = 36`, `minSdk = 29`)

## Сборка и тестирование

Сборка debug APK из терминала Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

Запуск юнит-тестов:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```
