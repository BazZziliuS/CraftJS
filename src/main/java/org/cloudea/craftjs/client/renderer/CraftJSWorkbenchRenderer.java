package org.cloudea.craftjs.client.renderer;

import org.cloudea.craftjs.blockentity.CraftJSWorkbenchBlockEntity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

public class CraftJSWorkbenchRenderer implements BlockEntityRenderer<CraftJSWorkbenchBlockEntity> {
    private final ItemRenderer itemRenderer;

    public CraftJSWorkbenchRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = Minecraft.getInstance().getItemRenderer();
    }

    @Override
    public void render(CraftJSWorkbenchBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        ItemStack resultItem = blockEntity.getResultItem();

        if (resultItem.isEmpty()) {
            return;
        }

        Level level = blockEntity.getLevel();
        if (level == null) {
            return;
        }

        poseStack.pushPose();

        // Position item above the block center
        poseStack.translate(0.5, 1.2, 0.5);

        // Rotate item slowly
        long gameTime = level.getGameTime();
        float rotation = (gameTime + partialTick) * 2.0F;
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation));

        // Scale down the item
        poseStack.scale(0.5F, 0.5F, 0.5F);

        // Get proper light level
        BlockPos pos = blockEntity.getBlockPos().above();
        int blockLight = level.getBrightness(LightLayer.BLOCK, pos);
        int skyLight = level.getBrightness(LightLayer.SKY, pos);
        int lightLevel = LightTexture.pack(blockLight, skyLight);

        // Render the item
        itemRenderer.renderStatic(
                resultItem,
                ItemDisplayContext.FIXED,
                lightLevel,
                packedOverlay,
                poseStack,
                bufferSource,
                level,
                0
        );

        poseStack.popPose();
    }
}
