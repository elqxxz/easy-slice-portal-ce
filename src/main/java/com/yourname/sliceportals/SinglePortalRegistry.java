package com.yourname.sliceportals;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public class SinglePortalRegistry {
    private static final Map<ResourceKey<Level>, Set<BlockPos>> persistent = new HashMap<>();

    public static void mark(ServerLevel level, BlockPos pos) {
        persistent.computeIfAbsent(level.dimension(), k -> new HashSet<>()).add(pos.immutable());
    }

    public static void unmark(ServerLevel level, BlockPos pos) {
        Set<BlockPos> set = persistent.get(level.dimension());
        if (set != null) {
            set.remove(pos);
        }
    }

    public static boolean isPersistent(Level level, BlockPos pos) {
        Set<BlockPos> set = persistent.get(level.dimension());
        return set != null && set.contains(pos);
    }
}