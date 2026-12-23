package dev.calyren.echoes_of_the_deep.gameplay.lock;

import dev.calyren.echoes_of_the_deep.init.ModBlocks;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public class ChestLockCapabilities {
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlock(Capabilities.ItemHandler.BLOCK,
                (level, pos, state, be, side) -> ChestLockHelper.isLocked(level, pos) ? LockedItemHandler.INSTANCE : null,
                Blocks.CHEST, Blocks.TRAPPED_CHEST, ModBlocks.DEEPSLATE_CHEST.get());
    }
}