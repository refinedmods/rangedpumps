package com.refinedmods.rangedpumps.common;

import com.refinedmods.rangedpumps.common.blockentity.AbstractPumpBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public interface Platform {
    Config getConfig();

    long getBucketAmount();

    AbstractPumpBlockEntity createPumpBlockEntity(BlockPos pos, BlockState state);
}
