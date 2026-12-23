package dev.calyren.echoes_of_the_deep.event;

import dev.calyren.echoes_of_the_deep.block.VaseBlock;
import dev.calyren.echoes_of_the_deep.block.entity.VaseBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class VaseEvents {
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getEntity().isSecondaryUseActive()) return;
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        BlockPos pos = event.getPos();
        BlockState state = event.getLevel().getBlockState(pos);
        if (!(state.getBlock() instanceof VaseBlock vaseBlock)) return;

        VaseBlockEntity vase = vaseBlock.getVaseEntity(event.getLevel(), pos, state);
        if (vase == null || !vase.canAccept(stack)) return;

        event.setUseBlock(TriState.TRUE);
        event.setUseItem(TriState.FALSE);
    }
}