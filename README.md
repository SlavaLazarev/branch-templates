# Branch Templates

[JetBrains Marketplace](https://plugins.jetbrains.com/plugin/37380-branch-templates) — initial release submitted for review.

Automatically prefill Git branch names from configurable source-branch rules in JetBrains IDEs.

| Source branch | Name template |
|---|---|
| `master` | `FIN-` |
| `prod` | `FIN-__-to-prod` |
| `preprod` | `FIN-__-to-preprod` |

Configure rules under **Settings → Tools → Branch Templates**. Select a branch in the Git branches menu and choose **New Branch from Selected**. The template is inserted into the standard dialog. The `__` marker is selected for replacement: type `1144` to get `FIN-1144-to-prod`.

Matching is case-sensitive. Known remote prefixes are supported; exact rules take priority. Unmatched source branches retain standard behavior. Settings persist across IDE restarts. The plugin does not create branches automatically or send network requests.

## Compatibility

IntelliJ Platform 2026.3 (263.x), with the bundled Git integration. Built against WebStorm WS-263.8311.213. Other IDE products have not been independently tested. The adapter depends on the standard Git branch dialog structure and localized GitBundle title, so compatibility is intentionally limited to 263.x.

## Build and install

Requires an installed IDE with Git and a bundled JDK containing javac.

```sh
python3 build.py /Applications/WebStorm.app/Contents
```

Install `dist/branch-templates-0.1.2.zip` via **Settings → Plugins → Install Plugin from Disk…**, then restart the IDE. Build runs locally without downloading an SDK.

## Verification

Run `python3 test.py` to build and execute rule matching and listener lifecycle checks. Version 0.1.2 was checked with JetBrains Plugin Verifier 1.411 against WebStorm WS-263.8311.213: **Compatible**, with no internal API usage reported. See [verification details](verification/0.1.2.md). Initialization uses public `ProjectActivity` and `postStartupActivity`; pending callbacks stop after disposal.

## Marketplace assets

Description, getting started, change notes and privacy statement are in `marketplace/`. Three 1600 × 1000 PNGs and editable SVG sources are in `marketplace/media/`. The settings image contains an actual IDE capture; the other two images are explanatory slides.

## License

[MIT](LICENSE)

---

Плагин подставляет шаблон в стандартное окно **Create Branch from …** в JetBrains IDE с Git.

## Установка

1. Settings → Plugins → ⚙ → Install Plugin from Disk…
2. Выберите `dist/branch-templates-0.1.2.zip`.
3. Перезапустите IDE.
4. Settings → Tools → Branch Templates.

Начальные правила:

| Исходная ветка | Шаблон |
|---|---|
| master | FIN- |
| prod | FIN-__-to-prod |
| preprod | FIN-__-to-preprod |

Имена веток чувствительны к регистру. Правила можно добавлять, редактировать и удалять. Настройки общие для IDE и сохраняются между запусками. Есть общий выключатель.

В шаблоне разрешён один маркер `__`: при открытии диалога он выделяется для ввода номера задачи. Без маркера курсор ставится в конец. Исходная ветка выбирается обычным действием Git → New Branch from Selected. Например, из prod получите FIN-__-to-prod и замените __ на 1144.

Удалённая origin/master соответствует master, если origin — известный remote открытого проекта; точное правило origin/master имеет приоритет. Неизвестные ветки остаются без подстановки. Плагин не создаёт ветки самостоятельно: создание, checkout и проверку имени выполняет стандартный Git-диалог.

## Совместимость и проверка

Собрано против локального WebStorm WS-263.8311.213 (2026.3), Java 21 bytecode. Установка ограничена веткой IDE 263.x: интеграция использует структуру стандартного GitNewBranchDialog и событие открытия окна. Локализованный заголовок берётся из GitBundle. Изменения Git-диалога в будущих версиях могут потребовать адаптации. Приватные поля и reflection не используются.

Компиляция и тесты сопоставления выполнены. Подстановку, фокус и сохранение настроек нужно проверить после установки в работающей IDE. Плагин не устанавливался автоматически.

## Сборка

```sh
python3 build.py /Applications/WebStorm.app/Contents
```

Нужна установленная IDE с bundled Git и JDK с javac. Сборка офлайн, без Gradle и скачивания SDK. Исходники находятся в src/main/java, дескриптор в src/main/resources/META-INF/plugin.xml.
