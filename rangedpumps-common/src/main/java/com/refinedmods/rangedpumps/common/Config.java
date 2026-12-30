package com.refinedmods.rangedpumps.common;

public interface Config {
    int getRange();

    int getSpeed();

    int getTankCapacity();

    int getEnergyCapacity();

    int getEnergyUsagePerMove();

    int getEnergyUsagePerDrain();

    boolean getUseEnergy();

    boolean getReplaceLiquidWithBlock();

    String getBlockIdToReplaceLiquidsWith();
}
