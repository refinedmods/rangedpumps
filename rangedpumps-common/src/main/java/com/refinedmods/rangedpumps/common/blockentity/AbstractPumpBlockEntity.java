package com.refinedmods.rangedpumps.common.blockentity;

import com.refinedmods.rangedpumps.common.Config;
import com.refinedmods.rangedpumps.common.RangedPumps;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public abstract class AbstractPumpBlockEntity extends BlockEntity {
    private int ticks;

    @Nullable
    private BlockPos currentPos;
    private int range = -1;
    private int columnIndex;
    @Nullable
    private Block blockToReplaceLiquidsWith;

    protected AbstractPumpBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
    }

    protected abstract long insertFluid(Fluid fluid, long amount, boolean simulate);

    protected abstract long getFluidAmount();

    protected abstract Optional<Component> getFluidName();

    protected abstract void pushFluidToNeighbors();

    protected abstract long getEnergyAmount();

    protected abstract long getEnergyCapacity();

    protected abstract void extractEnergy(long amount);

    protected abstract void fillEnergy();

    private int getColumnCount() {
        return range == -1 ? 1 : 8 + 8 * range;
    }

    private BlockPos getColumn(int index) {
        if (range == -1) {
            return worldPosition.below();
        }
        final int hl = 3 + 2 * range;
        final int vl = 1 + 2 * range;
        if (index < hl) {
            // Top
            return worldPosition.offset(-range - 1 + index, -1, -range - 1);
        }
        index -= hl;
        if (index < vl) {
            // Right
            return worldPosition.offset(-range - 1 + vl + 1, -1, -range - 1 + index + 1);
        }
        index -= vl;
        if (index < hl) {
            // Bottom
            return worldPosition.offset(-range - 1 + hl - index - 1, -1, -range - 1 + hl - 1);
        }
        index -= hl;
        // Left
        return worldPosition.offset(-range - 1, -1, -range - 1 + vl - index);
    }

    public void tick() {
        if (level == null) {
            return;
        }
        final Config config = RangedPumps.getConfig();
        if (!config.getUseEnergy() && getEnergyAmount() < getEnergyCapacity()) {
            fillEnergy();
        }
        if (getFluidAmount() > 0) {
            pushFluidToNeighbors();
        }
        final boolean mayDrain = config.getSpeed() == 0 || (ticks % config.getSpeed() == 0);
        if (mayDrain && getState() == PumpState.WORKING) {
            drain();
        }
        ticks++;
    }

    private void drain() {
        if (level == null || !updateCurrentPosition() || currentPos == null) {
            return;
        }
        final BlockState blockState = level.getBlockState(currentPos);
        if (!(blockState.getBlock() instanceof LiquidBlock) || blockState.getValue(LiquidBlock.LEVEL) != 0) {
            return;
        }
        final Fluid fluid = blockState.getFluidState().getType();
        final long bucketAmount = RangedPumps.getPlatform().getBucketAmount();
        if (insertFluid(fluid, bucketAmount, true) != bucketAmount) {
            return;
        }
        level.setBlock(currentPos, Blocks.AIR.defaultBlockState(), 11);
        tryReplaceLiquidWithBlock();
        insertFluid(fluid, bucketAmount, false);
        extractEnergy(RangedPumps.getConfig().getEnergyUsagePerDrain());
        setChanged();
    }

    private boolean updateCurrentPosition() {
        if (level == null) {
            return false;
        }
        if (currentPos == null || currentPos.getY() == level.dimensionType().minY()) {
            if (columnIndex >= getColumnCount()) {
                range++;
                columnIndex = 0;
                setChanged();
                if (range > RangedPumps.getConfig().getRange()) {
                    return false;
                }
            }
            currentPos = getColumn(columnIndex++);
        } else {
            currentPos = currentPos.below();
        }
        extractEnergy(RangedPumps.getConfig().getEnergyUsagePerMove());
        setChanged();
        return true;
    }

    private void tryReplaceLiquidWithBlock() {
        final Config config = RangedPumps.getConfig();
        if (!config.getReplaceLiquidWithBlock() || level == null || currentPos == null) {
            return;
        }
        if (blockToReplaceLiquidsWith == null) {
            blockToReplaceLiquidsWith = BuiltInRegistries.BLOCK.getOptional(
                Identifier.parse(config.getBlockIdToReplaceLiquidsWith())
            ).orElse(null);
        }
        if (blockToReplaceLiquidsWith == null) {
            return;
        }
        level.setBlockAndUpdate(currentPos, blockToReplaceLiquidsWith.defaultBlockState());
    }

    BlockPos getCurrentPosition() {
        return currentPos == null ? worldPosition.below() : currentPos;
    }

    int getRange() {
        return range;
    }

    PumpState getState() {
        final Config config = RangedPumps.getConfig();
        final long bucketAmount = RangedPumps.getPlatform().getBucketAmount();
        if (range > config.getRange()) {
            return PumpState.DONE;
        } else if (level != null && level.hasNeighborSignal(worldPosition)) {
            return PumpState.REDSTONE;
        } else if (getEnergyAmount() == 0) {
            return PumpState.ENERGY;
        } else if (getFluidAmount() > getTankCapacity() - bucketAmount) {
            return PumpState.FULL;
        } else {
            return PumpState.WORKING;
        }
    }

    protected static long getTankCapacity() {
        return (long) RangedPumps.getConfig().getTankCapacity() * RangedPumps.getPlatform().getBucketAmount() / 1000L;
    }

    private static long toMillibuckets(final long amount) {
        return amount * 1000L / RangedPumps.getPlatform().getBucketAmount();
    }

    public Component getMessage() {
        return getFluidName()
            .map(fluidName -> Component.translatable("block." + RangedPumps.ID + ".pump.state",
                toMillibuckets(getFluidAmount()), fluidName, getEnergyAmount(), getEnergyCapacity()))
            .orElseGet(() -> Component.translatable("block." + RangedPumps.ID + ".pump.state_empty",
                getEnergyAmount(), getEnergyCapacity()));
    }

    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        if (currentPos != null) {
            output.putLong("currentPos", currentPos.asLong());
        }
        output.putInt("range", range);
        output.putInt("columnIndex", columnIndex);
    }

    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        input.getLong("currentPos").ifPresent(posAsLong -> currentPos = BlockPos.of(posAsLong));
        range = input.getInt("range").orElse(-1);
        columnIndex = input.getInt("columnIndex").orElse(0);
    }
}
