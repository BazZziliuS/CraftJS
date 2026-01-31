package org.cloudea.craftjs.export;

import java.util.ArrayList;
import java.util.List;

import org.cloudea.craftjs.util.ItemStackHelper;

import net.minecraft.world.item.ItemStack;

public class ShapelessRecipeExporter extends KubeJSExporter {
    @Override
    public String getRecipeType() {
        return "shapeless";
    }

    @Override
    public ExportResult export(ItemStack[] craftingGrid, boolean[] tagModes, ItemStack result, String recipeId) {
        if (result.isEmpty()) {
            return ExportResult.error("Result slot is empty");
        }

        if (!hasAnyIngredient(craftingGrid)) {
            return ExportResult.error("No ingredients in crafting grid");
        }

        // Collect all non-empty ingredients
        List<String> ingredients = new ArrayList<>();
        for (int i = 0; i < craftingGrid.length; i++) {
            ItemStack stack = craftingGrid[i];
            if (!stack.isEmpty()) {
                ingredients.add(ItemStackHelper.formatForKubeJS(stack, tagModes[i]));
            }
        }

        // Format result
        String resultStr = ItemStackHelper.formatResultForKubeJS(result);

        // Build ingredients list
        StringBuilder ingredientsBuilder = new StringBuilder();
        ingredientsBuilder.append("[\n");
        for (int i = 0; i < ingredients.size(); i++) {
            ingredientsBuilder.append("            ").append(ingredients.get(i));
            if (i < ingredients.size() - 1) {
                ingredientsBuilder.append(",");
            }
            ingredientsBuilder.append("\n");
        }
        ingredientsBuilder.append("        ]");

        // Build final code
        StringBuilder code = new StringBuilder();
        code.append("ServerEvents.recipes(event => {\n");
        code.append("    event.shapeless(\n");
        code.append("        ").append(resultStr).append(",\n");
        code.append("        ").append(ingredientsBuilder).append("\n");
        code.append("    )");

        // Add .id() if override mode is enabled
        if (recipeId != null && !recipeId.isEmpty()) {
            code.append(".id('").append(recipeId).append("')");
        }

        code.append("\n})");

        return ExportResult.success(code.toString());
    }
}
