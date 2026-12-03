package com.teamresourceful.resourcefulbees.common.world.workers;

import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class LevelWorkManager {
    private static final Map<ServerLevel, List<LevelWorker>> WORKERS = new IdentityHashMap<>();
    private static final Map<ServerLevel, List<LevelWorker>> PENDING_WORKERS = new IdentityHashMap<>();
    private static boolean ticking;

    private LevelWorkManager() {}

    public static void addWork(LevelWorker worker) {
        var target = ticking ? PENDING_WORKERS : WORKERS;
        target.computeIfAbsent(worker.level(), ignored -> new ArrayList<>()).add(worker);
    }

    public static void tick(ServerLevel level) {
        List<LevelWorker> workers = WORKERS.get(level);
        if (workers == null) return;
        ticking = true;
        try {
            Iterator<LevelWorker> iterator = workers.iterator();
            while (iterator.hasNext()) {
                if (!iterator.next().work()) iterator.remove();
            }
        } finally {
            ticking = false;
            if (workers.isEmpty()) WORKERS.remove(level, workers);
            PENDING_WORKERS.forEach((world, pending) ->
                    WORKERS.computeIfAbsent(world, ignored -> new ArrayList<>()).addAll(pending));
            PENDING_WORKERS.clear();
        }
    }

    public static void clear(ServerLevel level) {
        WORKERS.remove(level);
        PENDING_WORKERS.remove(level);
    }
}
