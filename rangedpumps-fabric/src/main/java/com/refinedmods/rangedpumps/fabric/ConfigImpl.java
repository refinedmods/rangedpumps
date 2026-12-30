package com.refinedmods.rangedpumps.fabric;

import com.refinedmods.rangedpumps.common.Config;
import com.refinedmods.rangedpumps.common.RangedPumps;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@SuppressWarnings({"FieldCanBeLocal", "FieldMayBeFinal", "CanBeFinal"})
@me.shedaniel.autoconfig.annotation.Config(name = RangedPumps.ID)
public class ConfigImpl implements ConfigData, Config {
    @ConfigEntry.BoundedDiscrete(min = 0, max = 1024)
    private int range = 64;

    @ConfigEntry.BoundedDiscrete(min = 0, max = 1024)
    private int speed = 8;

    private int tankCapacity = 1000 * 32;

    private int energyCapacity = 32000;

    private int energyUsagePerMove = 0;

    private int energyUsagePerDrain = 100;

    private boolean useEnergy = true;

    private boolean replaceLiquidWithBlock = true;

    private String blockIdToReplaceLiquidsWith = "minecraft:stone";

    static ConfigImpl get() {
        return AutoConfig.getConfigHolder(ConfigImpl.class).getConfig();
    }

    @Override
    public void validatePostLoad() {
        range = Math.clamp(range, 0, 1024);
        speed = Math.clamp(speed, 0, 1024);
        tankCapacity = Math.max(tankCapacity, 1000);
        energyCapacity = Math.max(energyCapacity, 0);
        energyUsagePerMove = Math.max(energyUsagePerMove, 0);
        energyUsagePerDrain = Math.max(energyUsagePerDrain, 0);
    }

    @Override
    public int getRange() {
        return range;
    }

    @Override
    public int getSpeed() {
        return speed;
    }

    @Override
    public int getTankCapacity() {
        return tankCapacity;
    }

    @Override
    public int getEnergyCapacity() {
        return energyCapacity;
    }

    @Override
    public int getEnergyUsagePerMove() {
        return energyUsagePerMove;
    }

    @Override
    public int getEnergyUsagePerDrain() {
        return energyUsagePerDrain;
    }

    @Override
    public boolean getUseEnergy() {
        return useEnergy;
    }

    @Override
    public boolean getReplaceLiquidWithBlock() {
        return replaceLiquidWithBlock;
    }

    @Override
    public String getBlockIdToReplaceLiquidsWith() {
        return blockIdToReplaceLiquidsWith;
    }
}
