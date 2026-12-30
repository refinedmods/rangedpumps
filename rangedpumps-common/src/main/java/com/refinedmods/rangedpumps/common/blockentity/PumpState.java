package com.refinedmods.rangedpumps.common.blockentity;

import com.refinedmods.rangedpumps.common.RangedPumps;

import net.minecraft.network.chat.Component;

public enum PumpState {
    ENERGY,
    REDSTONE,
    WORKING,
    FULL,
    DONE;

    public static Component getMessage(final AbstractPumpBlockEntity pump) {
        return switch (pump.getState()) {
            case ENERGY -> Component.translatable("block.rangedpumps.pump.state.energy");
            case REDSTONE -> Component.translatable("block.rangedpumps.pump.state.redstone");
            case WORKING -> Component.translatable(
                "block.rangedpumps.pump.state.working",
                pump.getCurrentPosition().getX(),
                pump.getCurrentPosition().getY(),
                pump.getCurrentPosition().getZ(),
                pump.getRange(),
                RangedPumps.getConfig().getRange()
            );
            case FULL -> Component.translatable("block.rangedpumps.pump.state.full");
            case DONE -> Component.translatable("block.rangedpumps.pump.state.done");
        };
    }
}
