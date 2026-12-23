package dev.calyren.echoes_of_the_deep.block.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

public class VaseItemHandler implements IItemHandler {
    private final VaseBlockEntity vase;

    public VaseItemHandler(VaseBlockEntity vase) {
        this.vase = vase;
    }

    @Override
    public int getSlots() {
        return vase.getStackCapacity();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        if (vase.isEmpty()) return ItemStack.EMPTY;
        int max = vase.getTemplate().getMaxStackSize();
        int inSlot = Mth.clamp(vase.getCount() - slot * max, 0, max);
        return inSlot <= 0 ? ItemStack.EMPTY : vase.getTemplate().copyWithCount(inSlot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) return stack;
        int inserted = vase.insert(stack, stack.getCount(), simulate);
        return inserted >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - inserted);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount <= 0 || vase.isEmpty()) return ItemStack.EMPTY;
        int max = vase.getTemplate().getMaxStackSize();
        int inSlot = Mth.clamp(vase.getCount() - slot * max, 0, max);
        if (inSlot <= 0) return ItemStack.EMPTY;
        return vase.extract(Math.min(amount, inSlot), simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        return vase.isEmpty() ? 64 : vase.getTemplate().getMaxStackSize();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return vase.canAccept(stack);
    }
}