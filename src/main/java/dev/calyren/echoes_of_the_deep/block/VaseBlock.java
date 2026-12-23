package dev.calyren.echoes_of_the_deep.block;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.calyren.echoes_of_the_deep.block.entity.VaseBlockEntity;
import dev.calyren.echoes_of_the_deep.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VaseBlock extends HorizontalDirectionalBlock implements EntityBlock, SimpleWaterloggedBlock {
    public static final MapCodec<VaseBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            VaseSize.CODEC.fieldOf("size").forGetter(VaseBlock::getSize),
            propertiesCodec()
    ).apply(instance, VaseBlock::new));

    public static final EnumProperty<VasePart> PART = TrappedVaseBlock.PART;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape SMALL_SHAPE = Block.box(2, 0, 2, 14, 12, 14);
    private static final VoxelShape BIG_LOWER_SHAPE = Block.box(0, 0, 0, 16, 16, 16);
    private static final VoxelShape BIG_UPPER_SHAPE = Block.box(0, 0, 0, 16, 8, 16);
    private static final VoxelShape TALL_BODY_SHAPE = Block.box(3, 0, 3, 13, 16, 13);
    private static final VoxelShape TALL_UPPER_SHAPE = Block.box(3, 0, 3, 13, 9, 13);

    private final VaseSize size;

    public VaseBlock(VaseSize size, Properties properties) {
        super(properties);
        this.size = size;
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(PART, VasePart.LOWER)
                .setValue(WATERLOGGED, false));
    }

    public VaseSize getSize() {
        return size;
    }

    public int getStackCapacity() {
        return switch (size) {
            case SMALL -> 27;
            case BIG -> 54;
            case TALL -> 81;
        };
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, WATERLOGGED);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == VasePart.LOWER ? new VaseBlockEntity(pos, state) : null;
    }

    @Nullable
    public VaseBlockEntity getVaseEntity(BlockGetter level, BlockPos pos, BlockState state) {
        BlockPos lowerPos = pos.below(size.yOffset(state.getValue(PART)));
        return level.getBlockEntity(lowerPos) instanceof VaseBlockEntity vase ? vase : null;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && state.getValue(PART) == VasePart.LOWER && !level.isClientSide) {
            if (level.getBlockEntity(pos) instanceof VaseBlockEntity vase) {
                vase.dropContents(level, pos);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        VaseBlockEntity vase = getVaseEntity(level, pos, state);
        if (vase == null || !vase.canAccept(stack)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        if (!level.isClientSide) {
            int want = player.isSecondaryUseActive() ? stack.getCount() : 1;
            int inserted = vase.insert(stack, want, false);
            if (inserted > 0) {
                if (!player.getAbilities().instabuild) stack.shrink(inserted);
                level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS,
                        1.0F, 0.7F + 0.5F * vase.fillFraction());
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.DUST_PLUME,
                            pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 7, 0.0, 0.0, 0.0, 0.0);
                }
            } else {
                level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT_FAIL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        VaseBlockEntity vase = getVaseEntity(level, pos, state);
        if (vase == null || vase.isEmpty()) return InteractionResult.PASS;
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty() && vase.canAccept(off)) return InteractionResult.PASS;

        if (!level.isClientSide) {
            int amount = player.isSecondaryUseActive() ? vase.getTemplate().getMaxStackSize() : 1;
            ItemStack out = vase.extract(amount, false);
            if (!out.isEmpty()) {
                player.getInventory().placeItemBackInInventory(out);
                level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS,
                        1.0F, 0.5F + 0.5F * vase.fillFraction());
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (pos.getY() + size.height > level.getMaxBuildHeight()) return null;

        Direction facing = context.getHorizontalDirection().getOpposite();
        Player player = context.getPlayer();
        CollisionContext collision = player == null ? CollisionContext.empty() : CollisionContext.of(player);

        for (int i = 1; i < size.height; i++) {
            BlockPos partPos = pos.above(i);
            if (!level.getBlockState(partPos).canBeReplaced(context)) return null;
            BlockState partState = defaultBlockState().setValue(FACING, facing).setValue(PART, size.partAt(i));
            if (!level.isUnobstructed(partState, partPos, collision)) return null;
        }
        return defaultBlockState()
                .setValue(FACING, facing)
                .setValue(PART, VasePart.LOWER)
                .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (level.isClientSide) return;
        for (int i = 1; i < size.height; i++) {
            BlockPos partPos = pos.above(i);
            boolean water = level.getFluidState(partPos).getType() == Fluids.WATER;
            level.setBlock(partPos, state.setValue(PART, size.partAt(i)).setValue(WATERLOGGED, water), Block.UPDATE_ALL);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (direction.getAxis() == Direction.Axis.Y) {
            int neighborOffset = size.yOffset(state.getValue(PART)) + (direction == Direction.UP ? 1 : -1);
            if (neighborOffset >= 0 && neighborOffset < size.height) {
                boolean intact = neighborState.is(this) && neighborState.getValue(PART) == size.partAt(neighborOffset);
                if (!intact) return state.getFluidState().createLegacyBlock();
            }
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            BlockPos lowerPos = pos.below(size.yOffset(state.getValue(PART)));
            BlockState lowerState = level.getBlockState(lowerPos);

            if (!player.isCreative() && state.getValue(PART) != VasePart.LOWER && lowerState.is(this)) {
                Block.dropResources(lowerState, level, lowerPos, null, player, player.getMainHandItem());
            }

            for (int i = 0; i < size.height; i++) {
                BlockPos partPos = lowerPos.above(i);
                if (!partPos.equals(pos) && level.getBlockState(partPos).is(this)) {
                    level.setBlock(partPos, level.getBlockState(partPos).getFluidState().createLegacyBlock(),
                            Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VasePart part = state.getValue(PART);
        return switch (size) {
            case SMALL -> SMALL_SHAPE;
            case BIG -> part == VasePart.UPPER ? BIG_UPPER_SHAPE : BIG_LOWER_SHAPE;
            case TALL -> part == VasePart.UPPER ? TALL_UPPER_SHAPE : TALL_BODY_SHAPE;
        };
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.VASE.get(), VaseBlockEntity::serverTick);
    }

    @Nullable
    @SuppressWarnings("unchecked")
    private static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> createTickerHelper(
            BlockEntityType<A> actual, BlockEntityType<E> expected, BlockEntityTicker<? super E> ticker) {
        return expected == actual ? (BlockEntityTicker<A>) ticker : null;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (level.isClientSide) return;

        VaseBlockEntity vase = getVaseEntity(level, pos, state);
        if (vase == null) return;

        BlockPos lowerPos = pos.below(size.yOffset(state.getValue(PART)));
        boolean powered = false;
        for (int i = 0; i < size.height; i++) {
            if (level.hasNeighborSignal(lowerPos.above(i))) {
                powered = true;
                break;
            }
        }

        if (powered && !vase.isPowered()) {
            vase.setPowered(true);
            BlockState lowerState = level.getBlockState(lowerPos);
            if (lowerState.is(this)) dropStack(level, lowerPos, lowerState, vase);
        } else if (!powered && vase.isPowered()) {
            vase.setPowered(false);
        }
    }

    public double getDropHeight() {
        return switch (size) {
            case SMALL -> 0.5;
            case BIG -> 1.0;
            case TALL -> 1.5;
        };
    }

    private void dropStack(Level level, BlockPos lowerPos, BlockState lowerState, VaseBlockEntity vase) {
        if (vase.isEmpty()) return;
        ItemStack out = vase.extract(vase.getTemplate().getMaxStackSize(), false);
        if (out.isEmpty()) return;

        Direction dir = lowerState.getValue(FACING);
        double x = lowerPos.getX() + 0.5 + dir.getStepX() * 0.75;
        double y = lowerPos.getY() + getDropHeight() - 0.15625;
        double z = lowerPos.getZ() + 0.5 + dir.getStepZ() * 0.75;

        ItemEntity entity = new ItemEntity(level, x, y, z, out);
        double speed = level.random.nextDouble() * 0.1 + 0.2;
        entity.setDeltaMovement(
                level.random.triangle(dir.getStepX() * speed, 0.1034),
                level.random.triangle(0.2, 0.1034),
                level.random.triangle(dir.getStepZ() * speed, 0.1034));
        level.addFreshEntity(entity);
        level.playSound(null, lowerPos, SoundEvents.DISPENSER_DISPENSE, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        VaseBlockEntity vase = getVaseEntity(level, pos, state);
        return vase == null ? 0 : vase.getComparatorSignal();
    }
}