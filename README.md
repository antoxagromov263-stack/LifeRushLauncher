# Life Rush Launcher (Android / Java)

Исходный проект Android-лаунчера с тёмным RP-интерфейсом и локальным списком серверов `servers.json`.

## Сборка через GitHub Actions

1. Создай пустой GitHub-репозиторий.
2. Загрузи **содержимое** этой папки в корень репозитория (вместе с папкой `.github`).
3. Открой вкладку **Actions** и разреши Actions, если GitHub попросит.
4. Workflow `Build Life Rush Launcher` запустится при push в `main`.
5. Когда сборка завершится, открой запуск workflow и скачай `LifeRushLauncher-APK` в разделе **Artifacts**.

Сборка использует JDK 17, Android SDK и Gradle 8.9. Gradle Wrapper не требуется: Gradle устанавливается на GitHub runner через `gradle/actions/setup-gradle`.

## Сборка локально

Открой проект в Android Studio с JDK 17 и Android SDK 35. Либо используй установленный Gradle 8.9:

```bash
gradle assembleDebug
```

APK появится в `app/build/outputs/apk/debug/`.

## Настройка серверов

Файл: `app/src/main/assets/servers.json`.

Пример:

```json
{
  "servers": [
    {
      "id": "main",
      "name": "Life Rush | Main",
      "host": "203.0.113.10",
      "port": 7777,
      "description": "Основной игровой сервер",
      "client_package": "com.example.gameclient"
    }
  ]
}
```

Заменяй демонстрационные адрес и package name на реальные значения своего приложения.

## Ограничение подключения

Текущая версия показывает серверы, сохраняет выбор, копирует `host:port` в буфер обмена и пытается открыть установленный клиент по `client_package`. Она не реализует игровой сетевой протокол и не подключает клиента автоматически. Для автоматического подключения нужен документированный deep link, Intent API или SDK именно твоего клиента.

Если меняешь `client_package`, обнови и `<queries>` в `app/src/main/AndroidManifest.xml`.
