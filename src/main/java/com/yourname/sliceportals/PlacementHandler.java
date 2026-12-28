package com.yourname.sliceportals;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;

public class PlacementHandler {
    private static final int MAX_WIDTH = 21;

    public static void register(SlicePortalsMod mod) {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClientSide()) {
                return InteractionResult.PASS;
            }

            if (!player.isShiftKeyDown()) {
                return InteractionResult.PASS;
            }

            if (!player.getItemInHand(hand).is(Items.FLINT_AND_STEEL)) {
                return InteractionResult.PASS;
            }

            BlockPos clicked = hit.getBlockPos();
            BlockState clickedState = world.getBlockState(clicked);
            if (!clickedState.is(Blocks.OBSIDIAN)) {
                return InteractionResult.PASS;
            }

            Direction face = hit.getDirection();
            if (face == Direction.UP) {
                return InteractionResult.PASS;
            }

            BlockPos target = clicked.relative(face);
            if (!world.getBlockState(target).isAir()) {
                return InteractionResult.PASS;
            }

            Direction.Axis axisToUse = detectAxis(world, target, player.getDirection());
            if (axisToUse == null) {
                return InteractionResult.PASS;
            }

            List<BlockPos> line = collectLine(world, target, axisToUse, MAX_WIDTH);
            if (line.isEmpty()) {
                return InteractionResult.PASS;
            }

            if (!hasEndCaps(world, line, axisToUse)) {
                return InteractionResult.PASS;
            }

            for (BlockPos p : line) {
                SinglePortalRegistry.mark((ServerLevel) world, p);
                world.setBlock(
                        p,
                        Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, axisToUse),
                        3
                );
            }

            world.playSound(null, target, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.8F, 1.0F);
            return InteractionResult.SUCCESS;
        });
    }

    private static Direction.Axis detectAxis(Level world, BlockPos target, Direction playerFacing) {
        boolean eastWest = world.getBlockState(target.west()).is(Blocks.OBSIDIAN)
                && world.getBlockState(target.east()).is(Blocks.OBSIDIAN)
                && world.getBlockState(target.below()).is(Blocks.OBSIDIAN);
        boolean northSouth = world.getBlockState(target.north()).is(Blocks.OBSIDIAN)
                && world.getBlockState(target.south()).is(Blocks.OBSIDIAN)
                && world.getBlockState(target.below()).is(Blocks.OBSIDIAN);
        if (eastWest) {
            return Direction.Axis.X;
        }

        if (northSouth) {
            return Direction.Axis.Z;
        }

        if (world.getBlockState(target.below()).is(Blocks.OBSIDIAN)) {
            if (world.getBlockState(target.west()).is(Blocks.OBSIDIAN)
                    || world.getBlockState(target.east()).is(Blocks.OBSIDIAN)) {
                return Direction.Axis.X;
            }

            if (world.getBlockState(target.north()).is(Blocks.OBSIDIAN)
                    || world.getBlockState(target.south()).is(Blocks.OBSIDIAN)) {
                return Direction.Axis.Z;
            }
        }

        return playerFacing.getAxis() == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
    }

    private static List<BlockPos> collectLine(Level world, BlockPos start, Direction.Axis axis, int maxWidth) {
        List<BlockPos> list = new ArrayList<>();
        if (!world.getBlockState(start.below()).is(Blocks.OBSIDIAN)) {
            return list;
        }

        list.add(start);
        Direction left = axis == Direction.Axis.X ? Direction.WEST : Direction.NORTH;
        Direction right = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;

        for (BlockPos cur = start.relative(left);
             list.size() < maxWidth && world.getBlockState(cur).isAir() && world.getBlockState(cur.below()).is(Blocks.OBSIDIAN);
             cur = cur.relative(left)
        ) {
            list.add(0, cur);
        }

        for (BlockPos cur = start.relative(right);
             list.size() < maxWidth && world.getBlockState(cur).isAir() && world.getBlockState(cur.below()).is(Blocks.OBSIDIAN);
             cur = cur.relative(right)
        ) {
            list.add(cur);
        }

        return list;
    }

    private static boolean hasEndCaps(Level world, List<BlockPos> line, Direction.Axis axis) {
        Direction leftDir = axis == Direction.Axis.X ? Direction.WEST : Direction.NORTH;
        Direction rightDir = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
        BlockPos leftEdgeNeighbor = line.get(0).relative(leftDir);
        BlockPos rightEdgeNeighbor = line.get(line.size() - 1).relative(rightDir);
        return world.getBlockState(leftEdgeNeighbor).is(Blocks.OBSIDIAN)
                && world.getBlockState(rightEdgeNeighbor).is(Blocks.OBSIDIAN);
    }
}