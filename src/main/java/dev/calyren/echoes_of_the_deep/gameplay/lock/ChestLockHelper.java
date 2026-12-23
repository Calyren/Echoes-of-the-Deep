package dev.calyren.echoes_of_the_deep.gameplay.lock;

import javax.annotation.Nullable;

import dev.calyren.echoes_of_the_deep.init.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.gameevent.GameEvent;

public class ChestLockHelper {
    @Nullable
    public static ChestLock getLock(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ChestBlock)) return null;

        ChestLock own = read(level, pos);
        if (own != null) return own;

        BlockPos partner = partner(state, pos);
        return partner == null ? null : read(level, partner);
    }

    public static boolean isLocked(Level level, BlockPos pos) {
        return getLock(level, pos) != null;
    }

    public static void setLock(Level level, BlockPos pos, ChestLock lock) {
        write(level, pos, lock);
        BlockPos partner = partner(level.getBlockState(pos), pos);
        if (partner != null) write(level, partner, lock);
    }

    public static void removeLock(Level level, BlockPos pos) {
        write(level, pos, null);
        BlockPos partner = partner(level.getBlockState(pos), pos);
        if (partner != null) write(level, partner, null);
    }

    @Nullable
    public static BlockPos partner(BlockState state, BlockPos pos) {
        if (!state.hasProperty(ChestBlock.TYPE) || state.getValue(ChestBlock.TYPE) == ChestType.SINGLE) return null;
        return pos.relative(ChestBlock.getConnectedDirection(state));
    }

    public static void alarm(ServerLevel level, BlockPos pos, @Nullable Entity cause) {
        level.gameEvent(cause, GameEvent.BLOCK_ACTIVATE, pos);
        level.gameEvent(cause, GameEvent.RESONATE_15, pos);
    }

    @Nullable
    private static ChestLock read(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) return null;
        return be.getExistingData(ModAttachments.CHEST_LOCK).filter(ChestLock::locked).orElse(null);
    }

    private static void write(Level level, BlockPos pos, @Nullable ChestLock lock) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) return;
        if (lock == null) {
            be.removeData(ModAttachments.CHEST_LOCK);
        } else {
            be.setData(ModAttachments.CHEST_LOCK, lock);
        }
        be.setChanged();
        level.invalidateCapabilities(pos);
    }
}
