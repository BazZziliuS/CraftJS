package org.cloudea.craftjs.export;

import java.util.HashMap;
import java.util.Map;

import org.cloudea.craftjs.util.ItemStackHelper;

import net.minecraft.world.item.ItemStack;

public class ShapedRecipeExporter extends KubeJSExporter {
    @Override
    public String getRecipeType() {
        return "shaped";
    }

    @Override
    public ExportResult export(ItemStack[] craftingGrid, boolean[] tagModes, ItemStack result, String recipeId) {
        if (result.isEmpty()) {
            return ExportResult.error("Result slot is empty");
        }

        if (!hasAnyIngredient(craftingGrid)) {
            return ExportResult.error("No ingredients in crafting grid");
        }

        // Find the actual bounds of the pattern (trim empty rows/columns)
        int minRow = 3, maxRow = -1, minCol = 3, maxCol = -1;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int index = col + row * 3;
                if (!craftingGrid[index].isEmpty()) {
                    minRow = Math.min(minRow, row);
                    maxRow = Math.max(maxRow, row);
                    minCol = Math.min(minCol, col);
                    maxCol = Math.max(maxCol, col);
                }
            }
        }

        if (maxRow < 0) {
            return ExportResult.error("No ingredients in crafting grid");
        }

        // Build symbol mapping
        Map<String, Character> ingredientToSymbol = new HashMap<>();
        char currentSymbol = 'A';

        // First pass: collect unique ingredients
        for (int row = minRow; row <= maxRow; row++) {
            for (int col = minCol; col <= maxCol; col++) {
                int index = col + row * 3;
                ItemStack stack = craftingGrid[index];
                if (!stack.isEmpty()) {
                    String key = getIngredientKey(stack, tagModes[index]);
                    if (!ingredientToSymbol.containsKey(key)) {
                        ingredientToSymbol.put(key, currentSymbol++);
                    }
                }
            }
        }

        // Build pattern lines
        StringBuilder patternBuilder = new StringBuilder();
        patternBuilder.append("[\n");
        for (int row = minRow; row <= maxRow; row++) {
            patternBuilder.append("            '");
            for (int col = minCol; col <= maxCol; col++) {
                int index = col + row * 3;
                ItemStack stack = craftingGrid[index];
                if (stack.isEmpty()) {
                    patternBuilder.append(' ');
                } else {
                    String key = getIngredientKey(stack, tagModes[index]);
                    patternBuilder.append(ingredientToSymbol.get(key));
                }
            }
            patternBuilder.append("'");
            if (row < maxRow) {
                patternBuilder.append(",");
            }
            patternBuilder.append("\n");
        }
        patternBuilder.append("        ]");

        // Build key mapping
        StringBuilder keyBuilder = new StringBuilder();
        keyBuilder.append("{\n");
        int count = 0;
        for (Map.Entry<String, Character> entry : ingredientToSymbol.entrySet()) {
            keyBuilder.append("            ").append(entry.getValue()).append(": ").append(entry.getKey());
            count++;
            if (count < ingredientToSymbol.size()) {
                keyBuilder.append(",");
            }
            keyBuilder.append("\n");
        }
        keyBuilder.append("        }");

        // Format result
        String resultStr = ItemStackHelper.formatResultForKubeJS(result);

        // Build final code
        StringBuilder code = new StringBuilder();
        code.append("ServerEvents.recipes(event => {\n");
        code.append("    event.shaped(\n");
        code.append("        ").append(resultStr).append(",\n");
        code.append("        ").append(patternBuilder).append(",\n");
        code.append("        ").append(keyBuilder).append("\n");
        code.append("    )");

        // Add .id() if override mode is enabled
        if (recipeId != null && !recipeId.isEmpty()) {
            code.append(".id('").append(recipeId).append("')");
        }

        code.append("\n})");

        return ExportResult.success(code.toString());
    }

    private String getIngredientKey(ItemStack stack, boolean useTag) {
        return ItemStackHelper.formatForKubeJS(stack, useTag);
    }
}
