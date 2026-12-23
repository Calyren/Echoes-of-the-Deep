package dev.calyren.echoes_of_the_deep.block.entity;

import javax.annotation.Nullable;

import dev.calyren.echoes_of_the_deep.block.VaseBlock;
import dev.calyren.echoes_of_the_deep.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class VaseBlockEntity extends BlockEntity {
    private ItemStack template = ItemStack.EMPTY;
    private int count;
    private static final int SUCK_INTERVAL = 8;
    private int suckCooldown;
    private boolean powered;

    private int lastSignal;

    public VaseBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VASE.get(), pos, state);
    }

    public int getStackCapacity() {
        return getBlockState().getBlock() instanceof VaseBlock vase ? vase.getStackCapacity() : 27;
    }

    public boolean isEmpty() {
        return count <= 0 || template.isEmpty();
    }

    public ItemStack getTemplate() {
        return template;
    }

    public int getCount() {
        return count;
    }

    public boolean canAccept(ItemStack stack) {
        return !stack.isEmpty() && (isEmpty() || ItemStack.isSameItemSameComponents(template, stack));
    }

    public int insert(ItemStack stack, int amount, boolean simulate) {
        if (!canAccept(stack)) return 0;
        int maxStack = isEmpty() ? stack.getMaxStackSize() : template.getMaxStackSize();
        int space = getStackCapacity() * maxStack - (isEmpty() ? 0 : count);
        int inserted = Math.min(Math.min(amount, stack.getCount()), space);
        if (inserted <= 0) return 0;
        if (!simulate) {
            if (isEmpty()) {
                template = stack.copyWithCount(1);
                count = 0;
            }
            count += inserted;
            changed();
        }
        return inserted;
    }

    public ItemStack extract(int amount, boolean simulate) {
        if (isEmpty() || amount <= 0) return ItemStack.EMPTY;
        int taken = Math.min(amount, count);
        ItemStack out = template.copyWithCount(taken);
        if (!simulate) {
            count -= taken;
            if (count <= 0) {
                count = 0;
                template = ItemStack.EMPTY;
            }
            changed();
        }
        return out;
    }

    public float fillFraction() {
        if (isEmpty()) return 0.0F;
        return (float) count / (float) (getStackCapacity() * template.getMaxStackSize());
    }

    public void dropContents(Level level, BlockPos pos) {
        if (isEmpty()) return;
        int remaining = count;
        int max = template.getMaxStackSize();
        while (remaining > 0) {
            int n = Math.min(remaining, max);
            Block.popResource(level, pos, template.copyWithCount(n));
            remaining -= n;
        }
        count = 0;
        template = ItemStack.EMPTY;
    }

    private void changed() {
        setChanged();
        if (level == null || level.isClientSide) return;
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);

        int signal = getComparatorSignal();
        if (signal != lastSignal) {
            lastSignal = signal;
            Block block = getBlockState().getBlock();
            int height = block instanceof VaseBlock vase ? vase.getSize().height : 1;
            for (int i = 1; i < height; i++) {
                level.updateNeighbourForOutputSignal(worldPosition.above(i), block);
            }
        }
    }

    public int getComparatorSignal() {
        return isEmpty() ? 0 : Math.min(count, 15);
    }

    public boolean isPowered() {
        return powered;
    }

    public void setPowered(boolean powered) {
        if (this.powered != powered) {
            this.powered = powered;
            setChanged();
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, VaseBlockEntity vase) {
        if (--vase.suckCooldown > 0) return;
        vase.suckCooldown = SUCK_INTERVAL;
        if (vase.powered) return;
        if (!(state.getBlock() instanceof VaseBlock block)) return;
        vase.suckInItems(level, pos, block);
    }
    private void suckInItems(Level level, BlockPos lowerPos, VaseBlock block) {
        BlockPos topPos = lowerPos.above(block.getSize().height - 1);
        BlockState topState = level.getBlockState(topPos);
        if (!topState.is(block)) return;

        double surface = topPos.getY() + topState.getShape(level, topPos).max(Direction.Axis.Y);
        AABB area = new AABB(topPos.getX(), surface - 0.05, topPos.getZ(),
                topPos.getX() + 1.0, surface + 1.0, topPos.getZ() + 1.0);

        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, area, ItemEntity::isAlive);
        for (ItemEntity entity : items) {
            ItemStack stack = entity.getItem();
            int inserted = insert(stack, stack.getCount(), false);
            if (inserted <= 0) continue;
            if (inserted >= stack.getCount()) {
                entity.discard();
            } else {
                entity.setItem(stack.copyWithCount(stack.getCount() - inserted));
            }
        }
    }


    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!isEmpty()) {
            tag.put("Item", template.save(registries));
            tag.putInt("Count", count);
            tag.putBoolean("Powered", powered);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        template = ItemStack.EMPTY;
        count = 0;
        if (tag.contains("Item", Tag.TAG_COMPOUND)) {
            template = ItemStack.parse(registries, tag.getCompound("Item")).orElse(ItemStack.EMPTY);
            count = template.isEmpty() ? 0 : tag.getInt("Count");
            powered = tag.getBoolean("Powered");
        }
        lastSignal = getComparatorSignal();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}