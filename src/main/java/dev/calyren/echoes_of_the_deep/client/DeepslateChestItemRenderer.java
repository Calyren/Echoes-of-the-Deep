package dev.calyren.echoes_of_the_deep.client;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.calyren.echoes_of_the_deep.block.entity.DeepslateChestBlockEntity;
import dev.calyren.echoes_of_the_deep.init.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class DeepslateChestItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final DeepslateChestBlockEntity chest = new DeepslateChestBlockEntity(
            BlockPos.ZERO, ModBlocks.DEEPSLATE_CHEST.get().defaultBlockState());

    public DeepslateChestItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(chest, poseStack, buffer, packedLight, packedOverlay);
    }
}