package dev.calyren.echoes_of_the_deep.block;

import com.mojang.serialization.MapCodec;

import dev.calyren.echoes_of_the_deep.block.entity.DeepslateChestBlockEntity;
import dev.calyren.echoes_of_the_deep.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.jetbrains.annotations.Nullable;

public class DeepslateChestBlock extends ChestBlock {
    public static final MapCodec<DeepslateChestBlock> CODEC = simpleCodec(DeepslateChestBlock::new);

    public DeepslateChestBlock(Properties properties) {
        super(properties, ModBlockEntities.DEEPSLATE_CHEST::get);
    }

    @Override
    public MapCodec<? extends ChestBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DeepslateChestBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        MenuProvider original = super.getMenuProvider(state, level, pos);
        if (original == null || state.getValue(TYPE) == ChestType.SINGLE) return original;

        return new MenuProvider() {
            @Override
            public Component getDisplayName() {
                Component name = original.getDisplayName();
                if (name.getContents() instanceof TranslatableContents contents
                        && contents.getKey().equals("container.chestDouble")) {
                    return Component.translatable("container.echoes_of_the_deep.deepslate_chest_double");
                }
                return name;
            }

            @Nullable
            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
                return original.createMenu(containerId, inventory, player);
            }
        };
    }
}