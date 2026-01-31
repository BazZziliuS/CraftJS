# Разработка аддонов для CraftJS

Это руководство описывает, как создать аддон для CraftJS, добавляющий поддержку новых типов рецептов (например, Mekanism, Create, Thermal и др.).

## Содержание

1. [Обзор API](#обзор-api)
2. [Быстрый старт](#быстрый-старт)
3. [Создание экспортера рецептов](#создание-экспортера-рецептов)
4. [Создание типа верстака](#создание-типа-верстака)
5. [Регистрация](#регистрация)
6. [Полный пример: Mekanism Infusing](#полный-пример-mekanism-infusing)
7. [Дополнительные слоты](#дополнительные-слоты)

---

## Обзор API

CraftJS предоставляет API для регистрации кастомных типов верстаков с собственной логикой экспорта рецептов.

### Основные интерфейсы

| Интерфейс | Описание |
|-----------|----------|
| `IWorkbenchType` | Определяет тип верстака (размер сетки, слоты, экспортер) |
| `IRecipeExporter` | Логика генерации KubeJS кода |
| `CraftJSAPI` | Точка входа для регистрации |
| `WorkbenchRegistry` | Реестр всех типов верстаков |

---

## Быстрый старт

### 1. Добавьте зависимость

В `build.gradle`:

```gradle
dependencies {
    compileOnly "org.cloudea:craftjs:1.0.0"
}
```

Или используйте JAR файл:

```gradle
dependencies {
    compileOnly files("libs/craftjs-1.0.0.jar")
}
```

### 2. Создайте экспортер

```java
public class MyRecipeExporter implements IRecipeExporter {
    @Override
    public String getRecipeType() {
        return "mymod:custom_recipe";
    }

    @Override
    public ExportResult export(ExportContext context) {
        // Генерация кода
        return ExportResult.success("// Ваш KubeJS код");
    }
}
```

### 3. Создайте тип верстака

```java
public class MyWorkbenchType implements IWorkbenchType {
    @Override
    public ResourceLocation getId() {
        return ResourceLocation.fromNamespaceAndPath("mymod", "my_workbench");
    }

    @Override
    public int getGridWidth() { return 3; }

    @Override
    public int getGridHeight() { return 3; }

    @Override
    public int getResultSlots() { return 1; }

    @Override
    public IRecipeExporter getExporter() {
        return new MyRecipeExporter();
    }
}
```

### 4. Зарегистрируйте

```java
@Mod("mymod")
public class MyMod {
    public MyMod(IEventBus modEventBus) {
        modEventBus.addListener(this::onCommonSetup);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            CraftJSAPI.registerWorkbench(new MyWorkbenchType());
        });
    }
}
```

---

## Создание экспортера рецептов

### Интерфейс IRecipeExporter

```java
public interface IRecipeExporter {
    /**
     * Экспортирует рецепт в KubeJS код.
     * @param context Контекст с данными о слотах
     * @return Результат экспорта (успех/ошибка + код)
     */
    ExportResult export(ExportContext context);

    /**
     * @return Тип рецепта для KubeJS (например, "mekanism:infusing")
     */
    String getRecipeType();
}
```

### ExportContext

```java
public record ExportContext(
    ItemStack[] craftingGrid,  // Предметы в сетке крафта
    boolean[] tagModes,        // Режим тега для каждого слота (true = использовать тег)
    ItemStack result,          // Результат
    ItemStack[] extraSlots     // Дополнительные слоты (топливо, катализаторы и т.д.)
) {}
```

### ExportResult

```java
// Успешный экспорт
ExportResult.success("ServerEvents.recipes(event => { ... })");

// Ошибка
ExportResult.error("Result slot is empty");
```

### Пример экспортера для Smelting

```java
public class SmeltingRecipeExporter implements IRecipeExporter {
    @Override
    public String getRecipeType() {
        return "minecraft:smelting";
    }

    @Override
    public ExportResult export(ExportContext context) {
        ItemStack[] grid = context.craftingGrid();
        ItemStack result = context.result();
        boolean[] tagModes = context.tagModes();

        if (result.isEmpty()) {
            return ExportResult.error("Result slot is empty");
        }

        // Найти первый непустой слот как ингредиент
        ItemStack input = null;
        boolean useTag = false;
        for (int i = 0; i < grid.length; i++) {
            if (!grid[i].isEmpty()) {
                input = grid[i];
                useTag = tagModes[i];
                break;
            }
        }

        if (input == null) {
            return ExportResult.error("No input ingredient");
        }

        String inputStr = formatIngredient(input, useTag);
        String resultStr = formatResult(result);

        StringBuilder code = new StringBuilder();
        code.append("ServerEvents.recipes(event => {\n");
        code.append("    event.smelting(\n");
        code.append("        ").append(resultStr).append(",\n");
        code.append("        ").append(inputStr).append("\n");
        code.append("    )\n");
        code.append("})");

        return ExportResult.success(code.toString());
    }

    private String formatIngredient(ItemStack stack, boolean useTag) {
        if (useTag) {
            return stack.getTags()
                .findFirst()
                .map(tag -> "'#" + tag.location() + "'")
                .orElse("'" + getItemId(stack) + "'");
        }
        return "'" + getItemId(stack) + "'";
    }

    private String formatResult(ItemStack stack) {
        String id = getItemId(stack);
        if (stack.getCount() > 1) {
            return "Item.of('" + id + "', " + stack.getCount() + ")";
        }
        return "Item.of('" + id + "')";
    }

    private String getItemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }
}
```

---

## Создание типа верстака

### Интерфейс IWorkbenchType

```java
public interface IWorkbenchType {
    /**
     * @return Уникальный идентификатор типа верстака
     */
    ResourceLocation getId();

    /**
     * @return Ширина сетки крафта (3 для стандартного верстака)
     */
    int getGridWidth();

    /**
     * @return Высота сетки крафта (3 для стандартного верстака)
     */
    int getGridHeight();

    /**
     * @return Количество слотов результата
     */
    int getResultSlots();

    /**
     * @return Дополнительные слоты (по умолчанию пусто)
     */
    default List<SlotDefinition> getExtraSlots() {
        return List.of();
    }

    /**
     * @return Экспортер для генерации KubeJS кода
     */
    IRecipeExporter getExporter();

    /**
     * @return Отображаемое имя (по умолчанию из ID)
     */
    default String getDisplayName() {
        return getId().getPath();
    }
}
```

---

## Регистрация

### Через CraftJSAPI

```java
// В FMLCommonSetupEvent или аналогичном событии
CraftJSAPI.registerWorkbench(new MyWorkbenchType());
```

### Проверка регистрации

```java
// Проверить, зарегистрирован ли тип
boolean exists = CraftJSAPI.isWorkbenchRegistered(
    ResourceLocation.fromNamespaceAndPath("mymod", "my_workbench")
);

// Получить все зарегистрированные типы
Collection<IWorkbenchType> all = CraftJSAPI.getAllWorkbenches();

// Получить конкретный тип
IWorkbenchType type = CraftJSAPI.getWorkbench(
    ResourceLocation.fromNamespaceAndPath("mymod", "my_workbench")
);
```

---

## Полный пример: Mekanism Infusing

Пример аддона для поддержки рецептов Mekanism Metallurgic Infuser.

### MekanismInfusingExporter.java

```java
package com.example.craftjs_mekanism.export;

import org.cloudea.craftjs.api.IRecipeExporter;
import org.cloudea.craftjs.export.ExportResult;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

public class MekanismInfusingExporter implements IRecipeExporter {
    @Override
    public String getRecipeType() {
        return "mekanism:metallurgic_infusing";
    }

    @Override
    public ExportResult export(ExportContext context) {
        ItemStack[] grid = context.craftingGrid();
        ItemStack result = context.result();
        ItemStack[] extra = context.extraSlots();

        if (result.isEmpty()) {
            return ExportResult.error("Result slot is empty");
        }

        // Слот 0 - основной ингредиент
        ItemStack input = null;
        for (ItemStack stack : grid) {
            if (!stack.isEmpty()) {
                input = stack;
                break;
            }
        }

        if (input == null) {
            return ExportResult.error("No input ingredient");
        }

        // Дополнительный слот 0 - тип инфузии (redstone, carbon, etc.)
        String infuseType = "mekanism:redstone"; // По умолчанию
        int infuseAmount = 10;

        if (extra.length > 0 && !extra[0].isEmpty()) {
            // Определить тип инфузии по предмету
            infuseType = determineInfuseType(extra[0]);
        }

        String inputId = BuiltInRegistries.ITEM.getKey(input.getItem()).toString();
        String resultId = BuiltInRegistries.ITEM.getKey(result.getItem()).toString();

        StringBuilder code = new StringBuilder();
        code.append("ServerEvents.recipes(event => {\n");
        code.append("    event.recipes.mekanism.metallurgic_infusing(\n");
        code.append("        Item.of('").append(resultId).append("')");
        if (result.getCount() > 1) {
            code.append(".withCount(").append(result.getCount()).append(")");
        }
        code.append(",\n");
        code.append("        '").append(inputId).append("',\n");
        code.append("        '").append(infuseType).append("',\n");
        code.append("        ").append(infuseAmount).append("\n");
        code.append("    )\n");
        code.append("})");

        return ExportResult.success(code.toString());
    }

    private String determineInfuseType(ItemStack stack) {
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();

        if (id.contains("redstone")) return "mekanism:redstone";
        if (id.contains("coal") || id.contains("charcoal")) return "mekanism:carbon";
        if (id.contains("diamond")) return "mekanism:diamond";
        if (id.contains("gold")) return "mekanism:gold";
        if (id.contains("tin")) return "mekanism:tin";

        return "mekanism:redstone";
    }
}
```

### MekanismInfusingWorkbench.java

```java
package com.example.craftjs_mekanism;

import java.util.List;

import org.cloudea.craftjs.api.IRecipeExporter;
import org.cloudea.craftjs.api.IWorkbenchType;
import org.cloudea.craftjs.api.SlotDefinition;

import com.example.craftjs_mekanism.export.MekanismInfusingExporter;

import net.minecraft.resources.ResourceLocation;

public class MekanismInfusingWorkbench implements IWorkbenchType {
    private final MekanismInfusingExporter exporter = new MekanismInfusingExporter();

    @Override
    public ResourceLocation getId() {
        return ResourceLocation.fromNamespaceAndPath("craftjs_mekanism", "infusing");
    }

    @Override
    public int getGridWidth() {
        return 1; // Один слот для входного предмета
    }

    @Override
    public int getGridHeight() {
        return 1;
    }

    @Override
    public int getResultSlots() {
        return 1;
    }

    @Override
    public List<SlotDefinition> getExtraSlots() {
        // Слот для типа инфузии (redstone, carbon, etc.)
        return List.of(
            new SlotDefinition(50, 35, SlotDefinition.SlotType.CATALYST)
        );
    }

    @Override
    public IRecipeExporter getExporter() {
        return exporter;
    }

    @Override
    public String getDisplayName() {
        return "Metallurgic Infusing";
    }
}
```

### CraftJSMekanism.java (главный класс)

```java
package com.example.craftjs_mekanism;

import org.cloudea.craftjs.api.CraftJSAPI;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod("craftjs_mekanism")
public class CraftJSMekanism {
    public CraftJSMekanism(IEventBus modEventBus) {
        modEventBus.addListener(this::onCommonSetup);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // Регистрация всех типов верстаков
            CraftJSAPI.registerWorkbench(new MekanismInfusingWorkbench());

            // Можно добавить другие типы рецептов Mekanism:
            // CraftJSAPI.registerWorkbench(new MekanismCrushingWorkbench());
            // CraftJSAPI.registerWorkbench(new MekanismEnrichingWorkbench());
        });
    }
}
```

---

## Дополнительные слоты

### SlotDefinition

```java
public record SlotDefinition(
    int x,           // X координата слота в GUI
    int y,           // Y координата слота в GUI
    int maxStackSize, // Максимальный размер стака (по умолчанию 64)
    SlotType type    // Тип слота
) {
    public enum SlotType {
        INPUT,    // Входной ингредиент
        OUTPUT,   // Выход
        FUEL,     // Топливо
        CATALYST  // Катализатор (не расходуется)
    }
}
```

### Пример использования

```java
@Override
public List<SlotDefinition> getExtraSlots() {
    return List.of(
        // Слот топлива справа от сетки
        new SlotDefinition(100, 50, 64, SlotDefinition.SlotType.FUEL),
        // Слот катализатора снизу
        new SlotDefinition(50, 80, 1, SlotDefinition.SlotType.CATALYST)
    );
}
```

Дополнительные слоты доступны в `ExportContext.extraSlots()` в порядке их определения.

---

## Советы

1. **Проверяйте наличие CraftJS** перед регистрацией:
   ```java
   if (ModList.get().isLoaded("craftjs")) {
       CraftJSAPI.registerWorkbench(...);
   }
   ```

2. **Используйте мягкие зависимости** в `neoforge.mods.toml`:
   ```toml
   [[dependencies.craftjs_mekanism]]
       modId = "craftjs"
       type = "optional"
       versionRange = "[1.0.0,)"
   ```

3. **Тестируйте генерируемый код** в KubeJS перед релизом.

4. **Документируйте поддерживаемые типы рецептов** в README вашего аддона.

---

## Примеры аддонов

- `craftjs-mekanism` — Mekanism recipes
- `craftjs-create` — Create mod recipes
- `craftjs-thermal` — Thermal Series recipes

---

## Поддержка

Если у вас возникли вопросы по API, создайте issue в репозитории CraftJS.
