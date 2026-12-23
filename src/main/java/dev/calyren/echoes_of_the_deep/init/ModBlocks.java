package dev.calyren.echoes_of_the_deep.init;

import dev.calyren.echoes_of_the_deep.EchoesoftheDeep;
import dev.calyren.echoes_of_the_deep.block.DeepslateChestBlock;
import dev.calyren.echoes_of_the_deep.block.TrappedVaseBlock;
import dev.calyren.echoes_of_the_deep.block.VaseBlock;
import dev.calyren.echoes_of_the_deep.block.VaseSize;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EchoesoftheDeep.MODID);

    public static final DeferredBlock<TrappedVaseBlock> TRAPPED_SMALL_VASE =
            BLOCKS.register("trapped_small_vase", () -> new TrappedVaseBlock(VaseSize.SMALL, vaseProperties()));
    public static final DeferredBlock<TrappedVaseBlock> TRAPPED_BIG_VASE =
            BLOCKS.register("trapped_big_vase", () -> new TrappedVaseBlock(VaseSize.BIG, vaseProperties()));
    public static final DeferredBlock<TrappedVaseBlock> TRAPPED_TALL_VASE =
            BLOCKS.register("trapped_tall_vase", () -> new TrappedVaseBlock(VaseSize.TALL, vaseProperties()));

    public static final DeferredBlock<VaseBlock> SMALL_VASE =
            BLOCKS.register("small_vase", () -> new VaseBlock(VaseSize.SMALL, vaseProperties()));
    public static final DeferredBlock<VaseBlock> BIG_VASE =
            BLOCKS.register("big_vase", () -> new VaseBlock(VaseSize.BIG, vaseProperties()));
    public static final DeferredBlock<VaseBlock> TALL_VASE =
            BLOCKS.register("tall_vase", () -> new VaseBlock(VaseSize.TALL, vaseProperties()));

    public static final DeferredBlock<DeepslateChestBlock> DEEPSLATE_CHEST =
            BLOCKS.register("deepslate_chest", () -> new DeepslateChestBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(3.5F, 1200.0F)
                    .sound(SoundType.DEEPSLATE)));

    private static BlockBehaviour.Properties vaseProperties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.DECORATED_POT)
                .sound(ModSounds.VASE_SOUNDS)
                .pushReaction(PushReaction.BLOCK);
    }
}
