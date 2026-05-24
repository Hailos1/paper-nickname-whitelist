# NicknameWhitelist — Paper Plugin

Плагин белого списка по **никам игроков** для **Paper 26.1.2** (актуальная ветка Minecraft **1.21.x**).

## Версия Paper

Строка **26.1.2** — это номер релиза сервера Paper (не версия Minecraft напрямую). На момент разработки:

| Paper | Minecraft | Java |
|-------|-----------|------|
| 26.1.2 | 1.21.x | 21+ |

Зависимость в сборке: `io.papermc.paper:paper-api:26.1.2.build.+`.

Для Paper 26.1.2 рекомендуется **Java 25+** (см. [документацию Paper](https://docs.papermc.io/paper/dev/project-setup/)). Сборка настроена на Java 21 toolchain — при необходимости обновите `build.gradle.kts`.

Скачать сервер: [papermc.io/downloads/paper](https://papermc.io/downloads/paper)

## Возможности

- Белый список только по никам (без UUID)
- Сохранение в `plugins/NicknameWhitelist/whitelist.json`
- Регистронезависимое сравнение ников
- Блокировка входа при включённом whitelist
- Немедленное сохранение JSON и кик при удалении / перезагрузке / включении

## Команды

Все команды используют префикс `/wln` (алиас: `/whitelistnick`).

| Команда | Описание |
|---------|----------|
| `/wln add <ник>` | Добавить игрока в белый список |
| `/wln remove <ник>` | Удалить игрока из белого списка |
| `/wln reload` | Перезагрузить JSON и кикнуть не whitelisted игроков (если whitelist включён) |
| `/wln on` | Включить whitelist |
| `/wln off` | Выключить whitelist |

## Права (permissions)

| Permission | По умолчанию | Описание |
|------------|----------------|----------|
| `whitelist.add` | op | Добавление в whitelist |
| `whitelist.remove` | op | Удаление из whitelist |
| `whitelist.reload` | op | Перезагрузка из JSON |
| `whitelist.on` | op | Включение whitelist |
| `whitelist.off` | op | Выключение whitelist |
| `whitelist.*` | op | Все права выше |

## Формат JSON

Файл: `plugins/NicknameWhitelist/whitelist.json`

```json
{
  "enabled": true,
  "players": ["Player1", "Player2"]
}
```

## Сборка

**Требуется Java 25+** — Paper API 26.1.2 совместим только с JVM 25 и новее.

1. Установите JDK 25, например: `winget install Azul.Zulu.25.JDK`
2. Соберите проект:

```bash
cd paper-nickname-whitelist
gradlew.bat build
```

Gradle Wrapper и Foojay resolver уже настроены — при наличии сети JDK 25 может быть скачан автоматически.

JAR: `build/libs/NicknameWhitelist-1.0.0.jar`

## Установка

1. Скачайте Paper **26.1.2** (или совместимую 1.21.x сборку).
2. Положите JAR в `plugins/`.
3. Перезапустите сервер.
4. Настройте `whitelist.json` или используйте команды.

## Примечания

- Ванильный whitelist сервера (`white-list.json`) **не используется** — плагин работает независимо.
- Сравнение ников **без учёта регистра** (`Player1` = `player1`).
- При `/wln remove`, `/wln reload` (если включён) и `/wln on` игроки вне списка кикаются с сообщением: «Вы не в белом списке сервера.»
