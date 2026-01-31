# CraftJS

Инструментальный мод для Minecraft 1.21.1 (NeoForge), добавляющий верстаки-редакторы рецептов с возможностью экспорта в KubeJS код.

## Возможности

- **Визуальный редактор рецептов** — размещайте предметы в сетке 3x3 и получайте готовый KubeJS код
- **Shaped и Shapeless рецепты** — переключение одной кнопкой
- **Поддержка тегов** — Shift+клик на слот для переключения между конкретным предметом и тегом
- **Отображение результата** — предмет из слота результата отображается над блоком для быстрой идентификации
- **API для аддонов** — расширяемая система для добавления поддержки других типов рецептов

## Использование

> **Примечание:** Это административный блок, доступный только в креативном режиме или через команды.

1. Возьмите **CraftJS Workbench** в креативном режиме (вкладка CraftJS) или командой `/give @s craftjs:craftjs_workbench`
2. Разместите предметы в сетке крафта 3x3
3. Положите результат в слот справа
4. Выберите тип рецепта (Shaped/Shapeless)
5. При необходимости используйте **Shift+Click** на слотах для переключения в режим тега
6. Нажмите **Copy Recipe** — код скопируется в буфер обмена

## Пример сгенерированного кода

**Shaped рецепт:**
```javascript
ServerEvents.recipes(event => {
    event.shaped(
        Item.of('minecraft:diamond_pickaxe'),
        [
            'DDD',
            ' S ',
            ' S '
        ],
        {
            D: 'minecraft:diamond',
            S: 'minecraft:stick'
        }
    )
})
```

**Shapeless рецепт:**
```javascript
ServerEvents.recipes(event => {
    event.shapeless(
        Item.of('minecraft:flint_and_steel'),
        [
            'minecraft:iron_ingot',
            'minecraft:flint'
        ]
    )
})
```

**С тегами:**
```javascript
ServerEvents.recipes(event => {
    event.shaped(
        Item.of('minecraft:chest'),
        [
            'PPP',
            'P P',
            'PPP'
        ],
        {
            P: '#minecraft:planks'
        }
    )
})
```

## Требования

- Minecraft 1.21.1
- NeoForge 21.1.x
- (Опционально) KubeJS для использования сгенерированных рецептов

## Установка

1. Установите NeoForge для Minecraft 1.21.1
2. Поместите JAR файл мода в папку `mods`
3. Запустите игру

## Разработка аддонов

См. [ADDON_DEVELOPMENT.md](docs/ADDON_DEVELOPMENT.md) для подробной документации по созданию аддонов.

## Лицензия

All Rights Reserved

## Автор

BazZziliuS
