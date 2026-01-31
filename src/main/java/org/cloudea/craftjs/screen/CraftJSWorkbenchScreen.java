package org.cloudea.craftjs.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.cloudea.craftjs.CraftJS;
import org.cloudea.craftjs.export.ExportResult;
import org.cloudea.craftjs.export.ShapedRecipeExporter;
import org.cloudea.craftjs.export.ShapelessRecipeExporter;
import org.cloudea.craftjs.menu.CraftJSWorkbenchMenu;
import org.cloudea.craftjs.network.SyncOverrideModePacket;
import org.cloudea.craftjs.network.SyncShapedModePacket;
import org.cloudea.craftjs.network.SyncSlotTagModePacket;
import org.cloudea.craftjs.screen.widget.CopyRecipeButton;
import org.cloudea.craftjs.screen.widget.OverrideButton;
import org.cloudea.craftjs.screen.widget.RecipeTypeButton;
import org.cloudea.craftjs.util.ClipboardHelper;
import org.cloudea.craftjs.util.ItemStackHelper;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class CraftJSWorkbenchScreen extends AbstractContainerScreen<CraftJSWorkbenchMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(CraftJS.MODID, "textures/gui/craftjs_workbench.png");
    private static final int TEXTURE_WIDTH = 176;
    private static final int TEXTURE_HEIGHT = 166;

    private final ShapedRecipeExporter shapedExporter = new ShapedRecipeExporter();
    private final ShapelessRecipeExporter shapelessExporter = new ShapelessRecipeExporter();

    private RecipeTypeButton recipeTypeButton;
    private CopyRecipeButton copyButton;
    private OverrideButton overrideButton;

    public CraftJSWorkbenchScreen(CraftJSWorkbenchMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = TEXTURE_WIDTH;
        this.imageHeight = TEXTURE_HEIGHT;
    }

    @Override
    protected void init() {
        super.init();

        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;

        int buttonY = this.topPos - 18;

        // Recipe type toggle button (Shaped/Shapeless)
        recipeTypeButton = this.addRenderableWidget(new RecipeTypeButton(
                this.leftPos,
                buttonY,
                55,
                14,
                this.menu::isShapedMode,
                button -> {
                    this.menu.toggleShapedMode();
                    PacketDistributor.sendToServer(new SyncShapedModePacket(this.menu.isShapedMode()));
                }
        ));

        // Override button
        overrideButton = this.addRenderableWidget(new OverrideButton(
                this.leftPos + 58,
                buttonY,
                55,
                14,
                this.menu::isOverrideMode,
                button -> {
                    this.menu.toggleOverrideMode();
                    syncOverrideMode();
                }
        ));

        // Copy recipe button
        copyButton = this.addRenderableWidget(new CopyRecipeButton(
                this.leftPos + 116,
                buttonY,
                60,
                14,
                button -> copyRecipe()
        ));
    }

    private void syncOverrideMode() {
        PacketDistributor.sendToServer(new SyncOverrideModePacket(this.menu.isOverrideMode()));
    }

    private void copyRecipe() {
        ItemStack[] craftingItems = menu.getCraftingItems();
        boolean[] tagModes = menu.getAllTagModes();
        ItemStack result = menu.getResultItem();

        // Auto-generate recipe ID from result item
        String recipeId = null;
        if (menu.isOverrideMode() && !result.isEmpty()) {
            recipeId = ItemStackHelper.getItemId(result);
        }

        ExportResult exportResult;
        if (menu.isShapedMode()) {
            exportResult = shapedExporter.export(craftingItems, tagModes, result, recipeId);
        } else {
            exportResult = shapelessExporter.export(craftingItems, tagModes, result, recipeId);
        }

        if (exportResult.success()) {
            ClipboardHelper.copyToClipboard(exportResult.code());
            copyButton.showSuccess();
        } else {
            copyButton.showError();
            CraftJS.LOGGER.warn("Export failed: {}", exportResult.errorMessage());
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);

        // Render tag mode indicators on crafting slots
        for (int i = 0; i < 9; i++) {
            if (menu.isTagMode(i)) {
                Slot slot = menu.getSlot(i);
                int slotX = this.leftPos + slot.x;
                int slotY = this.topPos + slot.y;

                // Draw small "#" indicator in corner
                guiGraphics.drawString(this.font, "#", slotX + 1, slotY + 1, 0xFFFF00, false);
            }
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (this.menu.getCarried().isEmpty()) {
            // Check crafting slots for tag mode tooltip
            for (int i = 0; i < 9; i++) {
                Slot slot = menu.getSlot(i);
                if (isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY) && slot.hasItem()) {
                    ItemStack stack = slot.getItem();
                    List<Component> tooltip = new ArrayList<>(getTooltipFromContainerItem(stack));

                    // Add tag mode info below item tooltip
                    if (menu.isTagMode(i)) {
                        tooltip.add(Component.empty());
                        tooltip.add(Component.translatable("tooltip.craftjs.tag_mode").withStyle(style -> style.withColor(0xFFFF00)));

                        // Show the tag that will be used
                        Optional<TagKey<Item>> tag = ItemStackHelper.getFirstTag(stack);
                        if (tag.isPresent()) {
                            tooltip.add(Component.literal("  #" + tag.get().location()).withStyle(style -> style.withColor(0xAAAAAA)));
                        }
                    }

                    // Add shift+click hint
                    tooltip.add(Component.empty());
                    tooltip.add(Component.translatable("tooltip.craftjs.shift_click").withStyle(style -> style.withColor(0x888888)));

                    guiGraphics.renderTooltip(this.font, tooltip, stack.getTooltipImage(), mouseX, mouseY);
                    return;
                }
            }

            // Default tooltip for other slots
            Slot slot = this.hoveredSlot;
            if (slot != null && slot.hasItem()) {
                guiGraphics.renderTooltip(this.font, slot.getItem(), mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Check for shift+click on crafting slots to toggle tag mode
        if (button == 0 && hasShiftDown()) {
            for (int i = 0; i < 9; i++) {
                Slot slot = menu.getSlot(i);
                if (isHovering(slot.x, slot.y, 16, 16, (int) mouseX, (int) mouseY)) {
                    if (!slot.getItem().isEmpty()) {
                        menu.toggleTagMode(i);
                        PacketDistributor.sendToServer(new SyncSlotTagModePacket(i, menu.isTagMode(i)));
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
    }

}
