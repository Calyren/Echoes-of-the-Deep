package dev.calyren.echoes_of_the_deep.block;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.calyren.echoes_of_the_deep.init.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TrappedVaseBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<TrappedVaseBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            VaseSize.CODEC.fieldOf("size").forGetter(TrappedVaseBlock::getSize),
            propertiesCodec()
    ).apply(instance, TrappedVaseBlock::new));

    public static final EnumProperty<VasePart> PART = EnumProperty.create("part", VasePart.class);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public static final int ECHO_RADIUS = 16;

    private static final VoxelShape SMALL_SHAPE = Block.box(2, 0, 2, 14, 12, 14);
    private static final VoxelShape BIG_LOWER_SHAPE = Block.box(0, 0, 0, 16, 16, 16);
    private static final VoxelShape BIG_UPPER_SHAPE = Block.box(0, 0, 0, 16, 8, 16);
    private static final VoxelShape TALL_BODY_SHAPE = Block.box(3, 0, 3, 13, 16, 13);
    private static final VoxelShape TALL_UPPER_SHAPE = Block.box(3, 0, 3, 13, 9, 13);

    private final VaseSize size;

    public TrappedVaseBlock(VaseSize size, Properties properties) {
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
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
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

            shatter(serverLevel, lowerPos, player);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    public static void shatter(ServerLevel level, BlockPos lowerPos, @Nullable Entity cause) {
        emitEcho(level, lowerPos, cause);

        List<BlockPos> nearby = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(
                lowerPos.offset(-ECHO_RADIUS, -ECHO_RADIUS, -ECHO_RADIUS),
                lowerPos.offset(ECHO_RADIUS, ECHO_RADIUS, ECHO_RADIUS))) {
            if (p.equals(lowerPos)) continue;
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof TrappedVaseBlock && s.getValue(PART) == VasePart.LOWER) {
                nearby.add(p.immutable());
            }
        }
        for (BlockPos p : nearby) {
            emitEcho(level, p, cause);
        }
    }

    private static void emitEcho(ServerLevel level, BlockPos pos, @Nullable Entity cause) {
        level.gameEvent(cause, GameEvent.BLOCK_DESTROY, pos);
        level.sendParticles(ModParticles.ECHO.get(), pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 1, 0.0, 0.0, 0.0, 0.01);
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
}
