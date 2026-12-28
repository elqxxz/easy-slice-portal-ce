package com.yourname.sliceportals.mixin;

import com.yourname.sliceportals.SinglePortalRegistry;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NetherPortalBlock.class)
public class NetherPortalBlockMixin {

    @Inject(method = "updateShape", at = @At("HEAD"), cancellable = true)
    private void sliceportals$validatePortalShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess ticks,
            BlockPos pos,
            Direction directionToNeighbour,
            BlockPos neighbourPos,
            BlockState neighbourState,
            RandomSource random,
            CallbackInfoReturnable<BlockState> cir
    ) {
        if (!(level instanceof Level world)) {
            return;
        }

        if (SinglePortalRegistry.isPersistent(world, pos)) {
            if (hasNearbyOffhandFlintAndSteel(world, pos)) {
                cir.setReturnValue(state);
                return;
            }

            if (!hasValidFrame(world, pos, state)) {
                if (world instanceof ServerLevel serverLevel) {
                    SinglePortalRegistry.unmark(serverLevel, pos);
                    clearConnectedPortalBlocks(serverLevel, pos, state);
                }
                cir.setReturnValue(Blocks.AIR.defaultBlockState());
                return;
            }
            cir.setReturnValue(state);
        }
    }

    @Unique
    private static boolean hasNearbyOffhandFlintAndSteel(Level world, BlockPos pos) {
        AABB searchArea = new AABB(pos).inflate(8.0);
        for (Player player : world.getEntitiesOfClass(Player.class, searchArea)) {
            if (player.getItemInHand(InteractionHand.OFF_HAND).is(Items.FLINT_AND_STEEL)) {
                return true;
            }
        }
        return false;
    }

    @Unique
    private static boolean hasValidFrame(Level world, BlockPos pos, BlockState state) {
        Direction.Axis axis = state.hasProperty(NetherPortalBlock.AXIS)
                ? state.getValue(NetherPortalBlock.AXIS)
                : Direction.Axis.X;

        if (axis == Direction.Axis.X) {
            boolean hasHorizontalSupport = isFrameOrPortal(world, pos.west(), state)
                    && isFrameOrPortal(world, pos.east(), state);
            boolean hasVerticalSupport = isFrameOrPortal(world, pos.below(), state)
                    && isFrameOrPortal(world, pos.above(), state);
            return hasHorizontalSupport || hasVerticalSupport;
        } else {
            boolean hasDepthSupport = isFrameOrPortal(world, pos.north(), state)
                    && isFrameOrPortal(world, pos.south(), state);
            boolean hasVerticalSupport = isFrameOrPortal(world, pos.below(), state)
                    && isFrameOrPortal(world, pos.above(), state);
            return hasDepthSupport || hasVerticalSupport;
        }
    }

    @Unique
    private static boolean isFrameOrPortal(Level world, BlockPos targetPos, BlockState currentPortalState) {
        BlockState targetState = world.getBlockState(targetPos);
        if (targetState.is(Blocks.OBSIDIAN)) {
            return true;
        }
        return targetState.is(Blocks.NETHER_PORTAL)
                && targetState.getOptionalValue(NetherPortalBlock.AXIS)
                .equals(currentPortalState.getOptionalValue(NetherPortalBlock.AXIS));
    }

    @Unique
    private static void clearConnectedPortalBlocks(ServerLevel level, BlockPos startPos, BlockState referenceState) {
        Direction.Axis axis = referenceState.hasProperty(NetherPortalBlock.AXIS)
                ? referenceState.getValue(NetherPortalBlock.AXIS)
                : Direction.Axis.X;

        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(startPos);
        visited.add(startPos);

        int maxBlocks = 256;
        while (!queue.isEmpty() && visited.size() <= maxBlocks) {
            BlockPos current = queue.poll();
            BlockState currentState = level.getBlockState(current);
            if (!currentState.is(Blocks.NETHER_PORTAL)) {
                continue;
            }

            SinglePortalRegistry.unmark(level, current);
            level.setBlock(current, Blocks.AIR.defaultBlockState(), 3);

            BlockPos[] neighbors = (axis == Direction.Axis.X)
                    ? new BlockPos[]{current.west(), current.east(), current.below(), current.above()}
                    : new BlockPos[]{current.north(), current.south(), current.below(), current.above()};

            for (BlockPos next : neighbors) {
                if (!visited.contains(next) && level.getBlockState(next).is(Blocks.NETHER_PORTAL)) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }
    }
}