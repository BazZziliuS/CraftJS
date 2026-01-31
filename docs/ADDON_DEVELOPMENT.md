# CraftJS Addon Development

This guide describes how to create an addon for CraftJS that adds support for new recipe types (e.g., Mekanism, Create, Thermal, etc.).

[Русская версия](ADDON_DEVELOPMENT_RU.md)

## Table of Contents

1. [API Overview](#api-overview)
2. [Quick Start](#quick-start)
3. [Creating a Recipe Exporter](#creating-a-recipe-exporter)
4. [Creating a Workbench Type](#creating-a-workbench-type)
5. [Registration](#registration)
6. [Full Example: Mekanism Infusing](#full-example-mekanism-infusing)
7. [Extra Slots](#extra-slots)

---

## API Overview

CraftJS provides an API for registering custom workbench types with their own recipe export logic.

### Main Interfaces

| Interface | Description |
|-----------|-------------|
| `IWorkbenchType` | Defines workbench type (grid size, slots, exporter) |
| `IRecipeExporter` | KubeJS code generation logic |
| `CraftJSAPI` | Entry point for registration |
| `WorkbenchRegistry` | Registry of all workbench types |

---

## Quick Start

### 1. Add Dependency

In `build.gradle`:

```gradle
dependencies {
    compileOnly "org.cloudea:craftjs:1.0.0"
}
```

Or use the JAR file:

```gradle
dependencies {
    compileOnly files("libs/craftjs-1.0.0.jar")
}
```

### 2. Create an Exporter

```java
public class MyRecipeExporter implements IRecipeExporter {
    @Override
    public String getRecipeType() {
        return "mymod:custom_recipe";
    }

    @Override
    public ExportResult export(ExportContext context) {
        // Code generation
        return ExportResult.success("// Your KubeJS code");
    }
}
```

### 3. Create a Workbench Type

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

### 4. Register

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

## Creating a Recipe Exporter

### IRecipeExporter Interface

```java
public interface IRecipeExporter {
    /**
     * Exports the recipe to KubeJS code.
     * @param context Context with slot data
     * @return Export result (success/error + code)
     */
    ExportResult export(ExportContext context);

    /**
     * @return Recipe type for KubeJS (e.g., "mekanism:infusing")
     */
    String getRecipeType();
}
```

### ExportContext

```java
public record ExportContext(
    ItemStack[] craftingGrid,  // Items in crafting grid
    boolean[] tagModes,        // Tag mode for each slot (true = use tag)
    ItemStack result,          // Result
    ItemStack[] extraSlots     // Extra slots (fuel, catalysts, etc.)
) {}
```

### ExportResult

```java
// Successful export
ExportResult.success("ServerEvents.recipes(event => { ... })");

// Error
ExportResult.error("Result slot is empty");
```

### Smelting Exporter Example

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

        // Find first non-empty slot as ingredient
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

## Creating a Workbench Type

### IWorkbenchType Interface

```java
public interface IWorkbenchType {
    /**
     * @return Unique identifier for the workbench type
     */
    ResourceLocation getId();

    /**
     * @return Crafting grid width (3 for standard workbench)
     */
    int getGridWidth();

    /**
     * @return Crafting grid height (3 for standard workbench)
     */
    int getGridHeight();

    /**
     * @return Number of result slots
     */
    int getResultSlots();

    /**
     * @return Extra slots (empty by default)
     */
    default List<SlotDefinition> getExtraSlots() {
        return List.of();
    }

    /**
     * @return Exporter for KubeJS code generation
     */
    IRecipeExporter getExporter();

    /**
     * @return Display name (from ID by default)
     */
    default String getDisplayName() {
        return getId().getPath();
    }
}
```

---

## Registration

### Via CraftJSAPI

```java
// In FMLCommonSetupEvent or similar event
CraftJSAPI.registerWorkbench(new MyWorkbenchType());
```

### Check Registration

```java
// Check if type is registered
boolean exists = CraftJSAPI.isWorkbenchRegistered(
    ResourceLocation.fromNamespaceAndPath("mymod", "my_workbench")
);

// Get all registered types
Collection<IWorkbenchType> all = CraftJSAPI.getAllWorkbenches();

// Get specific type
IWorkbenchType type = CraftJSAPI.getWorkbench(
    ResourceLocation.fromNamespaceAndPath("mymod", "my_workbench")
);
```

---

## Full Example: Mekanism Infusing

Example addon for Mekanism Metallurgic Infuser recipes.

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

        // Slot 0 - main ingredient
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

        // Extra slot 0 - infuse type (redstone, carbon, etc.)
        String infuseType = "mekanism:redstone"; // Default
        int infuseAmount = 10;

        if (extra.length > 0 && !extra[0].isEmpty()) {
            // Determine infuse type from item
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
        return 1; // One slot for input item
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
        // Slot for infuse type (redstone, carbon, etc.)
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

### CraftJSMekanism.java (main class)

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
            // Register all workbench types
            CraftJSAPI.registerWorkbench(new MekanismInfusingWorkbench());

            // You can add other Mekanism recipe types:
            // CraftJSAPI.registerWorkbench(new MekanismCrushingWorkbench());
            // CraftJSAPI.registerWorkbench(new MekanismEnrichingWorkbench());
        });
    }
}
```

---

## Extra Slots

### SlotDefinition

```java
public record SlotDefinition(
    int x,           // Slot X coordinate in GUI
    int y,           // Slot Y coordinate in GUI
    int maxStackSize, // Maximum stack size (default 64)
    SlotType type    // Slot type
) {
    public enum SlotType {
        INPUT,    // Input ingredient
        OUTPUT,   // Output
        FUEL,     // Fuel
        CATALYST  // Catalyst (not consumed)
    }
}
```

### Usage Example

```java
@Override
public List<SlotDefinition> getExtraSlots() {
    return List.of(
        // Fuel slot to the right of the grid
        new SlotDefinition(100, 50, 64, SlotDefinition.SlotType.FUEL),
        // Catalyst slot below
        new SlotDefinition(50, 80, 1, SlotDefinition.SlotType.CATALYST)
    );
}
```

Extra slots are available in `ExportContext.extraSlots()` in the order they were defined.

---

## Tips

1. **Check for CraftJS presence** before registration:
   ```java
   if (ModList.get().isLoaded("craftjs")) {
       CraftJSAPI.registerWorkbench(...);
   }
   ```

2. **Use soft dependencies** in `neoforge.mods.toml`:
   ```toml
   [[dependencies.craftjs_mekanism]]
       modId = "craftjs"
       type = "optional"
       versionRange = "[1.0.0,)"
   ```

3. **Test generated code** in KubeJS before release.

4. **Document supported recipe types** in your addon's README.

---

## Example Addons

- `craftjs-mekanism` — Mekanism recipes
- `craftjs-create` — Create mod recipes
- `craftjs-thermal` — Thermal Series recipes

---

## Support

If you have questions about the API, create an issue in the CraftJS repository.
