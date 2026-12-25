package com.caxar72.forestdrop;

import net.minecraft.util.math.BlockPos;
import java.util.HashMap;
import java.util.Map;

public class ForestHouseManager {

    private static final Map<BlockPos, Integer> HOUSE_LEVELS =
            new HashMap<>();

    public static void registerHouse(BlockPos pos) {
        HOUSE_LEVELS.put(pos.toImmutable(), 1);
    }

    public static int getLevel(BlockPos pos) {
        return HOUSE_LEVELS.getOrDefault(pos, 1);
    }

    public static boolean upgrade(BlockPos pos) {
        int level = getLevel(pos);

        if (level >= 4) return false;

        HOUSE_LEVELS.put(pos.toImmutable(), level + 1);
        return true;
    }

    public static BlockPos getNearestHouse(BlockPos from, int radius) {
        BlockPos nearest = null;
        double bestDistance = (double) radius * radius;

        for (BlockPos pos : HOUSE_LEVELS.keySet()) {
            double distance = pos.getSquaredDistance(from);

            if (distance <= bestDistance) {
                bestDistance = distance;
                nearest = pos;
            }
        }

        return nearest;
    }
}
