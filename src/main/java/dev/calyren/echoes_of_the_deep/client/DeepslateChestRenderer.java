package dev.calyren.echoes_of_the_deep.client;

import dev.calyren.echoes_of_the_deep.EchoesoftheDeep;
import dev.calyren.echoes_of_the_deep.block.entity.DeepslateChestBlockEntity;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.ChestType;

public class DeepslateChestRenderer extends ChestRenderer<DeepslateChestBlockEntity> {
    private static final Material SINGLE = material("entity/chest/deepslate");
    private static final Material LEFT = material("entity/chest/deepslate_left");
    private static final Material RIGHT = material("entity/chest/deepslate_right");

    public DeepslateChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Material getMaterial(DeepslateChestBlockEntity blockEntity, ChestType chestType) {
        return switch (chestType) {
            case LEFT -> LEFT;
            case RIGHT -> RIGHT;
            default -> SINGLE;
        };
    }

    private static Material material(String path) {
        return new Material(Sheets.CHEST_SHEET, ResourceLocation.fromNamespaceAndPath(EchoesoftheDeep.MODID, path));
    }
}