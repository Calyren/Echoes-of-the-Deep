package dev.calyren.echoes_of_the_deep.worldgen;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import dev.calyren.echoes_of_the_deep.EchoesoftheDeep;
import dev.calyren.echoes_of_the_deep.block.TrappedVaseBlock;
import dev.calyren.echoes_of_the_deep.block.VasePart;
import dev.calyren.echoes_of_the_deep.block.VaseSize;
import dev.calyren.echoes_of_the_deep.init.ModAttachments;
import dev.calyren.echoes_of_the_deep.init.ModBlocks;
import dev.calyren.echoes_of_the_deep.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.neoforge.event.level.ChunkEvent;

public class VaseSpawner {
    private static final float CHANCE_PER_FLOOR = 0.016F;
    private static final int MAX_PER_CHUNK = 12;
    private static final int WEIGHT_SMALL = 1, WEIGHT_BIG = 1, WEIGHT_TALL = 1;
    private static final long SALT = 0x5A17ED0F1A5EL;

    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getChunk() instanceof net.minecraft.world.level.chunk.LevelChunk chunk)) return;

        ChunkPos chunkPos = chunk.getPos();
        if (chunk.getData(ModAttachments.VASES_PLACED)) return;

        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Predicate<Structure> wantsVases = s -> registry.wrapAsHolder(s).is(ModTags.HAS_TRAPPED_VASES);

        List<StructureStart> starts = level.structureManager().startsForStructure(chunkPos, wantsVases);
        if (starts.isEmpty()) return;

        chunk.setData(ModAttachments.VASES_PLACED, true);

        RandomSource random = RandomSource.create(level.getSeed() ^ chunkPos.toLong() * 341873128712L ^ SALT);

        int minX = chunkPos.getMinBlockX();
        int minZ = chunkPos.getMinBlockZ();
        Set<BlockPos> candidates = new java.util.LinkedHashSet<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (StructureStart start : starts) {
            if (!start.isValid()) continue;
            for (StructurePiece piece : start.getPieces()) {
                BoundingBox box = piece.getBoundingBox();
                if (!box.intersects(minX, minZ, minX + 15, minZ + 15)) continue;

                int x0 = Math.max(box.minX(), minX), x1 = Math.min(box.maxX(), minX + 15);
                int z0 = Math.max(box.minZ(), minZ), z1 = Math.min(box.maxZ(), minZ + 15);
                int y0 = Math.max(box.minY(), chunk.getMinBuildHeight());
                int y1 = Math.min(box.maxY(), chunk.getMaxBuildHeight() - 2);

                for (int x = x0; x <= x1; x++) {
                    for (int z = z0; z <= z1; z++) {
                        for (int y = y0; y <= y1; y++) {
                            cursor.set(x, y, z);
                            if (isFreeFloor(chunk, cursor)) {
                                candidates.add(cursor.immutable());
                            }
                        }
                    }
                }
            }
        }

        List<BlockPos> placed = new ArrayList<>();
        for (BlockPos floor : candidates) {
            if (placed.size() >= MAX_PER_CHUNK) break;
            if (random.nextFloat() >= CHANCE_PER_FLOOR) continue;
            if (tooCloseToAnother(floor, placed)) continue;

            VaseSize size = fit(chunk, floor, pickSize(random));
            if (size == null) continue;

            place(chunk, floor.above(), size, Direction.Plane.HORIZONTAL.getRandomDirection(random));
            placed.add(floor);
        }

        chunk.setUnsaved(true);
    }

    private static boolean isFreeFloor(ChunkAccess chunk, BlockPos pos) {
        BlockState floor = chunk.getBlockState(pos);
        if (floor.isAir() || floor.hasBlockEntity() || !floor.getFluidState().isEmpty()) return false;
        if (floor.getBlock() instanceof TrappedVaseBlock) return false;
        if (!floor.isFaceSturdy(chunk, pos, Direction.UP)) return false;
        return chunk.getBlockState(pos.above()).isAir();
    }

    private static boolean tooCloseToAnother(BlockPos pos, List<BlockPos> placed) {
        for (BlockPos other : placed) {
            if (Math.abs(other.getX() - pos.getX()) <= 2 && Math.abs(other.getZ() - pos.getZ()) <= 2
                    && Math.abs(other.getY() - pos.getY()) <= 3) {
                return true;
            }
        }
        return false;
    }

    private static VaseSize pickSize(RandomSource random) {
        int roll = random.nextInt(WEIGHT_SMALL + WEIGHT_BIG + WEIGHT_TALL);
        if (roll < WEIGHT_SMALL) return VaseSize.SMALL;
        if (roll < WEIGHT_SMALL + WEIGHT_BIG) return VaseSize.BIG;
        return VaseSize.TALL;
    }

    private static VaseSize fit(ChunkAccess chunk, BlockPos floor, VaseSize wanted) {
        int free = 0;
        for (int i = 1; i <= wanted.height; i++) {
            BlockPos p = floor.above(i);
            if (p.getY() >= chunk.getMaxBuildHeight() || !chunk.getBlockState(p).isAir()) break;
            free++;
        }
        if (free >= wanted.height) return wanted;
        if (free >= 2) return VaseSize.BIG;
        if (free >= 1) return VaseSize.SMALL;
        return null;
    }

    private static void place(ChunkAccess chunk, BlockPos lowerPos, VaseSize size, Direction facing) {
        Block block = switch (size) {
            case SMALL -> ModBlocks.TRAPPED_SMALL_VASE.get();
            case BIG -> ModBlocks.TRAPPED_BIG_VASE.get();
            case TALL -> ModBlocks.TRAPPED_TALL_VASE.get();
        };
        BlockState base = block.defaultBlockState().setValue(TrappedVaseBlock.FACING, facing);

        for (int i = 0; i < size.height; i++) {
            VasePart part = size.partAt(i);
            chunk.setBlockState(lowerPos.above(i), base.setValue(TrappedVaseBlock.PART, part), false);
        }
    }
}
