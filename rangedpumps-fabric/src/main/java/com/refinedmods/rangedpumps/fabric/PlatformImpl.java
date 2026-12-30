package com.refinedmods.rangedpumps.fabric;

import com.refinedmods.rangedpumps.common.Config;
import com.refinedmods.rangedpumps.common.Platform;
import com.refinedmods.rangedpumps.common.blockentity.AbstractPumpBlockEntity;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

class PlatformImpl implements Platform {
    private final Config config;

    PlatformImpl(final Config config) {
        this.config = config;
    }

    @Override
    public Config getConfig() {
        return config;
    }

    @Override
    public long getBucketAmount() {
        return FluidConstants.BUCKET;
    }

    @Override
    public AbstractPumpBlockEntity createPumpBlockEntity(final BlockPos pos, final BlockState state) {
        return new PumpBlockEntityImpl(pos, state);
    }
}
