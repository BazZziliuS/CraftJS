package org.cloudea.craftjs.screen.widget;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class CopyRecipeButton extends Button {
    private boolean success = false;
    private long successTime = 0;
    private static final long SUCCESS_DISPLAY_TIME = 2000; // 2 seconds

    public CopyRecipeButton(int x, int y, int width, int height, OnPress onPress) {
        super(x, y, width, height, Component.translatable("button.craftjs.copy"), onPress, DEFAULT_NARRATION);
    }

    @Override
    public Component getMessage() {
        if (success && System.currentTimeMillis() - successTime < SUCCESS_DISPLAY_TIME) {
            return Component.translatable("button.craftjs.copied");
        }
        success = false;
        return Component.translatable("button.craftjs.copy");
    }

    public void showSuccess() {
        success = true;
        successTime = System.currentTimeMillis();
    }

    public void showError() {
        success = false;
    }
}
