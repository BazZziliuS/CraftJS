package org.cloudea.craftjs.screen.widget;

import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class RecipeTypeButton extends Button {
    private final Supplier<Boolean> shapedModeSupplier;

    public RecipeTypeButton(int x, int y, int width, int height, Supplier<Boolean> shapedModeSupplier, OnPress onPress) {
        super(x, y, width, height, Component.empty(), onPress, DEFAULT_NARRATION);
        this.shapedModeSupplier = shapedModeSupplier;
    }

    @Override
    public Component getMessage() {
        return shapedModeSupplier.get()
                ? Component.translatable("button.craftjs.shaped")
                : Component.translatable("button.craftjs.shapeless");
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
    }
}
