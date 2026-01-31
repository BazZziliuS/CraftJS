package org.cloudea.craftjs.util;

import net.minecraft.client.Minecraft;

public class ClipboardHelper {
    public static void copyToClipboard(String text) {
        Minecraft.getInstance().keyboardHandler.setClipboard(text);
    }

    public static String getFromClipboard() {
        return Minecraft.getInstance().keyboardHandler.getClipboard();
    }
}
