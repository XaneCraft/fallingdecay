package com.xanecraft.fallingdecay;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

public class FloatingBlockScanner {

    private static final int DECAY_TIME_SECONDS = 600;
    private static final int MAX_SCAN_BLOCKS = 10000;

    private static final Set<BlockPos> scannedBlocks = new HashSet<>();

    public static void scan(ServerLevel level, BlockPos start) {

        if (!level.isLoaded(start)) {
            return;
        }

        BlockState startState = level.getBlockState(start);

        if (startState.isAir()) {
            return;
        }

        ProtectedBlockData protectedData =
                ProtectedBlockData.get(level);

        if (protectedData.isProtected(start)) {
            return;
        }

        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> formation = new HashSet<>();

        queue.add(start);

        boolean connectedToGround = false;

        while (!queue.isEmpty() && formation.size() < MAX_SCAN_BLOCKS) {

            BlockPos current = queue.poll();

            if (formation.contains(current)) {
                continue;
            }

            if (!level.isLoaded(current)) {
                return;
            }

            if (protectedData.isProtected(current)) {
                return;
            }

            BlockState state = level.getBlockState(current);

            if (state.isAir() || state.getDestroySpeed(level, current) < 0) {
                continue;
            }

            formation.add(current);

            if (current.getY() <= level.getMinY()) {
                connectedToGround = true;
                break;
            }

            for (BlockPos neighbor : BlockPos.betweenClosed(
                    current.offset(-1, -1, -1),
                    current.offset(1, 1, 1))) {

                BlockPos next = neighbor.immutable();

                if (next.equals(current)) {
                    continue;
                }

                if (formation.contains(next)) {
                    continue;
                }

                if (!level.isLoaded(next)) {
                    return;
                }

                if (!level.getBlockState(next).isAir()) {
                    queue.add(next);
                }
            }
        }

        if (connectedToGround || !queue.isEmpty()) {
            return;
        }

        if (formation.size() >= MAX_SCAN_BLOCKS) {
            return;
        }

        scheduleDecay(level, formation);
    }

    private static void scheduleDecay(
            ServerLevel level,
            Set<BlockPos> formation) {

        // Decay scheduling will be handled by the persistent
        // world-data timer in the next implementation step.
    }
}
