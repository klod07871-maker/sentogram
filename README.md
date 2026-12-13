# SintroGram

Неофициальный клиент Telegram для Android на базе [AyuGram](https://github.com/AyuGram/AyuGram4A)
(через [NotSoAndroidAyuGram](https://github.com/apofeoziy/NotSoAndroidAyuGram), где восстановлены скрытые файлы) и exteraGram.

## Что умеет
- три режима интерфейса: старый, Telegram и свой SintroGram (настройки SintroGram → Режим интерфейса)
- режим призрака, история удалённых и изменённых сообщений (из AyuGram)
- команды перед отправкой: `.ru` `.en` `.mock` `.rev` `.clap` `.shrug` `.table`
- своя иконка и экран «О приложении» (Настройки SintroGram → логотип)

## Сборка
GitHub Actions → **Build APK**. APK появятся в Releases:
`armeabi-v7a` для 32-битных телефонов, `arm64-v8a` для 64-битных.

Чтобы работал вход в аккаунт, нужны свои ключи с https://my.telegram.org.
Добавь секреты репозитория `TG_API_ID` и `TG_API_HASH` и перезапусти сборку.

Push-уведомления через Firebase не подключены (в `google-services.json` заглушка).
Включи в настройках службу push или подставь свой файл Firebase.

Ключ подписи `TMessagesProj/config/extera.jks` лежит в репозитории открыто: это удобно для личных сборок,
но не подходит для публичного распространения.

## Лицензия
GPL-2.0, как у оригинала.
