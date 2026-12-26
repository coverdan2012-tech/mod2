# Square Menu: документация для разработчиков

Папка `docs/` не входит в jar: Gradle упаковывает только `src/main`.

## Окружение
Java 21, Gradle 9.2.1, Fabric Loom 1.14, Minecraft 1.21.11, Yarn 1.21.11+build.3.
Версии зависимостей заданы в `gradle.properties`.

## Сборка
`gradle build` создаёт один файл `build/libs/squaremenu-1.1.0.jar`.
Fabric API вложен в него (строка `include` в `build.gradle`).

## Структура
- `SquareMenuClient.java`: точка входа, клавиша меню, список модулей, сохранение темы
- `ClickGuiScreen.java`: отрисовка и управление
- `Module.java`: модуль и его категория
- `Theme.java`: темы
- `src/main/resources/`: все игровые ресурсы (`fabric.mod.json`, `assets/squaremenu/`)

## Новая тема
Добавь строку в `Theme.java`: название и четыре цвета ARGB (шапка, фон, наведение, акцент).

## Новый модуль
Добавь `new Module(имя, категория, тик, выключение)` в `MODULES`.
Действия: каждый тик и при выключении. Логика лежит в `Features.java`, ESP и Velocity в `mixin/`.

## Новый ресурс
Клади файл в `src/main/resources/assets/squaremenu/` и обращайся через
`Identifier.of("squaremenu", "путь")`.
