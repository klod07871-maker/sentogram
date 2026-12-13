# SintroGram

Неофициальный клиент Telegram 13.2.2 для Android. Автор: [@dexuvu](https://t.me/dexuvu).
Основан на [exteraGram](https://github.com/exteraSquad/exteraGram), лицензия GPL-3.0 с его дополнительными условиями.

Здесь лежат только наши изменения: `patch.py` и `overlay/`. Сборка (GitHub Actions) берёт
закреплённую версию exteraGram, накладывает их и публикует APK в Releases.

- плагины `.plugin`, как в exteraGram
- режим призрака, команды в сообщениях, фирменный стиль
- галочка SintroGram: список в `verified.json`, меняется из админ-панели с GitHub-токеном автора

Ключи Telegram API: секреты `TG_API_ID`, `TG_API_HASH`.
Старая версия на AyuGram 9.6.6: ветка `v9-ayugram`.
