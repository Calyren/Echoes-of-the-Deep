package dev.calyren.echoes_of_the_deep.block.entity;

import dev.calyren.echoes_of_the_deep.init.ModBlockEntities;
import dev.calyren.echoes_of_the_deep.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

public class DeepslateChestBlockEntity extends ChestBlockEntity {
    private final ContainerOpenersCounter deepslateOpeners = new ContainerOpenersCounter() {
        @Override
        protected void onOpen(Level level, BlockPos pos, BlockState state) {
            playChestSound(level, pos, state, ModSounds.DEEPSLATE_CHEST_OPEN.get());
        }

        @Override
        protected void onClose(Level level, BlockPos pos, BlockState state) {
            playChestSound(level, pos, state, ModSounds.DEEPSLATE_CHEST_CLOSE.get());
        }

        @Override
        protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int count, int openCount) {
            Block block = state.getBlock();
            level.blockEvent(pos, block, 1, openCount);
        }

        @Override
        protected boolean isOwnContainer(Player player) {
            if (player.containerMenu instanceof ChestMenu menu) {
                Container container = menu.getContainer();
                return container == DeepslateChestBlockEntity.this
                        || (container instanceof CompoundContainer compound && compound.contains(DeepslateChestBlockEntity.this));
            }
            return false;
        }
    };

    public DeepslateChestBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DEEPSLATE_CHEST.get(), pos, state);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.echoes_of_the_deep.deepslate_chest");
    }

    @Override
    public void startOpen(Player player) {
        if (!isRemoved() && !player.isSpectator()) {
            deepslateOpeners.incrementOpeners(player, getLevel(), getBlockPos(), getBlockState());
        }
    }

    @Override
    public void stopOpen(Player player) {
        if (!isRemoved() && !player.isSpectator()) {
            deepslateOpeners.decrementOpeners(player, getLevel(), getBlockPos(), getBlockState());
        }
    }

    @Override
    public void recheckOpen() {
        if (!isRemoved()) {
            deepslateOpeners.recheckOpeners(getLevel(), getBlockPos(), getBlockState());
        }
    }

    private static void playChestSound(Level level, BlockPos pos, BlockState state, SoundEvent sound) {
        ChestType type = state.getValue(ChestBlock.TYPE);
        if (type == ChestType.LEFT) return;

        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;
        if (type == ChestType.RIGHT) {
            Direction direction = ChestBlock.getConnectedDirection(state);
            x += direction.getStepX() * 0.5;
            z += direction.getStepZ() * 0.5;
        }
        level.playSound(null, x, y, z, sound, SoundSource.BLOCKS, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
    }
}