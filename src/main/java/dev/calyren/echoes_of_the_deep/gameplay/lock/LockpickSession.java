package dev.calyren.echoes_of_the_deep.gameplay.lock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;

public class LockpickSession {
    private static final int PIN_COUNT = 4;
    private static final int START_DELAY = 10;
    private static final int FLASH_TICKS = 12;
    private static final int STEP_TICKS = 18;
    private static final int INPUT_TIME_LIMIT = 20 * 20;
    private static final int DWELL_TICKS = 8;
    private static final double LOOK_RADIUS = 0.3;
    private static final double MAX_DISTANCE_SQR = 7.0 * 7.0;
    private static final int FAIL_COOLDOWN_TICKS = 30 * 20;

    private final ServerPlayer player;
    private final ServerLevel level;
    private final BlockPos chestPos;
    private final Item pickaxe;
    private final Vec3 center;
    private final Vec3[] pins = new Vec3[PIN_COUNT];
    private final int[] order = new int[PIN_COUNT];
    private final boolean[] done = new boolean[PIN_COUNT];
    private final int inputStartAge = START_DELAY + PIN_COUNT * STEP_TICKS + 10;

    private int age;
    private int progress;
    private int dwell;
    private int wrongDwell;

    public LockpickSession(ServerPlayer player, ServerLevel level, BlockPos chestPos, Item pickaxe) {
        this.player = player;
        this.level = level;
        this.chestPos = chestPos;
        this.pickaxe = pickaxe;

        BlockState state = level.getBlockState(chestPos);
        BlockPos partner = ChestLockHelper.partner(state, chestPos);
        Vec3 c = Vec3.atCenterOf(chestPos);
        if (partner != null) c = c.add(Vec3.atCenterOf(partner)).scale(0.5);
        this.center = c;

        buildPins(state);
        for (int i = 0; i < PIN_COUNT; i++) order[i] = i;
        for (int i = PIN_COUNT - 1; i > 0; i--) {
            int j = level.random.nextInt(i + 1);
            int tmp = order[i];
            order[i] = order[j];
            order[j] = tmp;
        }
        player.playNotifySound(SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 0.6F, 1.4F);
    }

    public boolean tick() {
        if (!player.isAlive() || player.isRemoved() || player.level() != level) return true;
        if (!ChestLockHelper.isLocked(level, chestPos)) return true;
        if (player.distanceToSqr(center) > MAX_DISTANCE_SQR) return fail();

        age++;
        drawPins();

        if (age < inputStartAge) {
            showSequence();
            return false;
        }
        return input();
    }

    private void showSequence() {
        int t = age - START_DELAY;
        if (t < 0 || t >= PIN_COUNT * STEP_TICKS) return;
        int step = t / STEP_TICKS;
        int within = t % STEP_TICKS;
        if (within < FLASH_TICKS) {
            int pin = order[step];
            if (within == 0) {
                player.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 1.0F, 0.6F + 0.2F * pin);
            }
            spawn(ParticleTypes.CRIT, pins[pin], 2);
        }
    }

    private boolean input() {
        if (age - inputStartAge > INPUT_TIME_LIMIT) return fail();

        int looked = lookedAtPin();
        if (looked >= 0 && age % 2 == 0) spawn(ParticleTypes.CRIT, pins[looked], 1);

        int expected = order[progress];
        if (looked == expected) {
            wrongDwell = 0;
            if (++dwell >= DWELL_TICKS) {
                done[expected] = true;
                progress++;
                dwell = 0;
                spawn(ParticleTypes.HAPPY_VILLAGER, pins[expected], 4);
                player.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F + 0.1F * progress);
                if (progress >= PIN_COUNT) return succeed();
            }
        } else if (looked >= 0 && !done[looked]) {
            dwell = 0;
            if (++wrongDwell >= DWELL_TICKS) return fail();
        } else {
            dwell = 0;
            wrongDwell = 0;
        }
        return false;
    }

    private boolean succeed() {
        ChestLockHelper.removeLock(level, chestPos);
        level.playSound(null, chestPos, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.CRIT, center.x, center.y + 0.3, center.z, 12, 0.3, 0.2, 0.3, 0.1);
        player.displayClientMessage(Component.translatable("message.echoes_of_the_deep.lock_picked"), true);
        return true;
    }

    private boolean fail() {
        ChestLockHelper.alarm(level, chestPos, player);
        player.getCooldowns().addCooldown(pickaxe, FAIL_COOLDOWN_TICKS);
        level.playSound(null, chestPos, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1.0F, 0.8F);
        player.displayClientMessage(Component.translatable("message.echoes_of_the_deep.lockpick_failed"), true);
        return true;
    }

    private void buildPins(BlockState state) {
        Direction facing = state.getValue(ChestBlock.FACING);
        Direction right = facing.getClockWise();
        boolean isDouble = state.getValue(ChestBlock.TYPE) != ChestType.SINGLE;
        double halfWidth = isDouble ? 0.9 : 0.4;

        Vec3 base = center.add(facing.getStepX() * 0.75, 0.0, facing.getStepZ() * 0.75);

        int count = 0;
        int tries = 0;
        while (count < PIN_COUNT) {
            tries++;
            double u = (level.random.nextDouble() * 2.0 - 1.0) * halfWidth;
            double v = -0.15 + level.random.nextDouble() * 0.85;
            Vec3 candidate = base.add(right.getStepX() * u, v, right.getStepZ() * u);

            boolean spaced = true;
            for (int i = 0; i < count; i++) {
                if (pins[i].distanceToSqr(candidate) < 0.45 * 0.45) {
                    spaced = false;
                    break;
                }
            }
            if (spaced || tries > 200) pins[count++] = candidate;
        }
    }

    private void drawPins() {
        if (age % 4 != 0) return;
        for (int i = 0; i < PIN_COUNT; i++) {
            if (!done[i]) spawn(ParticleTypes.ELECTRIC_SPARK, pins[i], 1);
        }
    }

    private int lookedAtPin() {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        int best = -1;
        double bestDistSqr = LOOK_RADIUS * LOOK_RADIUS;
        for (int i = 0; i < PIN_COUNT; i++) {
            Vec3 toPin = pins[i].subtract(eye);
            double along = toPin.dot(look);
            if (along < 0.3 || along > 8.0) continue;
            double distSqr = eye.add(look.scale(along)).distanceToSqr(pins[i]);
            if (distSqr <= bestDistSqr) {
                bestDistSqr = distSqr;
                best = i;
            }
        }
        return best;
    }

    private void spawn(ParticleOptions type, Vec3 pos, int count) {
        level.sendParticles(player, type, true, pos.x, pos.y, pos.z, count, 0.02, 0.02, 0.02, 0.0);
    }
}