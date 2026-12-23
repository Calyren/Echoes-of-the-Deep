package dev.calyren.echoes_of_the_deep.gameplay.lock;

import dev.calyren.echoes_of_the_deep.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

public class ChestLockEvents {

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ChestBlock)) return;

        ItemStack held = event.getItemStack();
        ChestLock lock = ChestLockHelper.getLock(level, pos);

        if (lock == null) {
            if (held.is(ModItems.CHEST_LOCK.get())) {
                lockChest(level, player, pos, held);
                consume(event);
            }
            return;
        }

        if (held.is(ItemTags.PICKAXES)) {
            if (player.getCooldowns().isOnCooldown(held.getItem())) {
                player.displayClientMessage(Component.translatable("message.echoes_of_the_deep.pick_cooldown"), true);
            } else {
                LockpickManager.start(player, level, pos, held.getItem());
            }
            consume(event);
            return;
        }

        if (held.is(Items.PAPER) && lock.hasPassword() && held.has(DataComponents.CUSTOM_NAME)) {
            if (held.getHoverName().getString().equals(lock.password())) {
                event.setUseBlock(TriState.TRUE);
                event.setUseItem(TriState.FALSE);
                return;
            }
            ChestLockHelper.alarm(level, pos, player);
            deny(level, player, pos);
            consume(event);
            return;
        }

        if (player.isSecondaryUseActive() && !held.isEmpty()) return;

        deny(level, player, pos);
        consume(event);
    }

    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getState().getBlock() instanceof ChestBlock)) return;
        Player player = event.getPlayer();
        if (player.getAbilities().instabuild) return;

        if (ChestLockHelper.isLocked(level, event.getPos())) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable("message.echoes_of_the_deep.chest_is_locked"), true);
        }
    }

    private static void lockChest(ServerLevel level, ServerPlayer player, BlockPos pos, ItemStack lockStack) {
        String password = lockStack.has(DataComponents.CUSTOM_NAME) ? lockStack.getHoverName().getString() : "";
        ChestLockHelper.setLock(level, pos, new ChestLock(true, password));

        if (!player.getAbilities().instabuild) lockStack.shrink(1);
        level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 1.2F);
        player.displayClientMessage(Component.translatable(password.isEmpty()
                ? "message.echoes_of_the_deep.chest_locked"
                : "message.echoes_of_the_deep.chest_locked_password"), true);
    }

    private static void deny(ServerLevel level, ServerPlayer player, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1.0F, 1.0F);
        player.displayClientMessage(Component.translatable("message.echoes_of_the_deep.chest_is_locked"), true);
    }

    private static void consume(PlayerInteractEvent.RightClickBlock event) {
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }
}