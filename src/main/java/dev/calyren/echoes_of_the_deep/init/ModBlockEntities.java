package dev.calyren.echoes_of_the_deep.init;

import dev.calyren.echoes_of_the_deep.EchoesoftheDeep;
import dev.calyren.echoes_of_the_deep.block.entity.DeepslateChestBlockEntity;
import dev.calyren.echoes_of_the_deep.block.entity.VaseBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, EchoesoftheDeep.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VaseBlockEntity>> VASE =
            BLOCK_ENTITIES.register("vase", () -> BlockEntityType.Builder.of(VaseBlockEntity::new,
                    ModBlocks.SMALL_VASE.get(), ModBlocks.BIG_VASE.get(), ModBlocks.TALL_VASE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DeepslateChestBlockEntity>> DEEPSLATE_CHEST =
            BLOCK_ENTITIES.register("deepslate_chest", () -> BlockEntityType.Builder.of(
                    DeepslateChestBlockEntity::new, ModBlocks.DEEPSLATE_CHEST.get()).build(null));
}