package dev.calyren.echoes_of_the_deep.gameplay.lock;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class LockpickManager {
    private static final Map<UUID, LockpickSession> SESSIONS = new HashMap<>();

    public static void start(ServerPlayer player, ServerLevel level, BlockPos pos, Item pickaxe) {
        if (SESSIONS.containsKey(player.getUUID())) return;
        SESSIONS.put(player.getUUID(), new LockpickSession(player, level, pos, pickaxe));
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        if (SESSIONS.isEmpty()) return;
        SESSIONS.values().removeIf(LockpickSession::tick);
    }

    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        SESSIONS.remove(event.getEntity().getUUID());
    }

    public static void onServerStopping(ServerStoppingEvent event) {
        SESSIONS.clear();
    }
}