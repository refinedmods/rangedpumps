package com.refinedmods.rangedpumps.neoforge;

import com.refinedmods.rangedpumps.common.Config;
import com.refinedmods.rangedpumps.common.Platform;
import com.refinedmods.rangedpumps.common.blockentity.AbstractPumpBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidType;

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
        return FluidType.BUCKET_VOLUME;
    }

    @Override
    public AbstractPumpBlockEntity createPumpBlockEntity(final BlockPos pos, final BlockState state) {
        return new PumpBlockEntityImpl(pos, state);
    }
}
