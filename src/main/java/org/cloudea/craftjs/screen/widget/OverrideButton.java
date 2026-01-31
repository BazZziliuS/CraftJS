package org.cloudea.craftjs.screen.widget;

import java.util.function.Supplier;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class OverrideButton extends Button {
    private final Supplier<Boolean> overrideModeSupplier;

    public OverrideButton(int x, int y, int width, int height, Supplier<Boolean> overrideModeSupplier, OnPress onPress) {
        super(x, y, width, height, Component.empty(), onPress, DEFAULT_NARRATION);
        this.overrideModeSupplier = overrideModeSupplier;
    }

    @Override
    public Component getMessage() {
        return overrideModeSupplier.get()
                ? Component.translatable("button.craftjs.override_on")
                : Component.translatable("button.craftjs.override_off");
    }
}
