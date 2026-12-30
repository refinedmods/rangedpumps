package com.refinedmods.rangedpumps.fabric;

import com.refinedmods.rangedpumps.common.RangedPumps;
import com.refinedmods.rangedpumps.common.blockentity.AbstractPumpBlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import team.reborn.energy.api.base.SimpleEnergyStorage;

public class PumpBlockEntityImpl extends AbstractPumpBlockEntity {
    private static final String TAG_TANK = "tank";
    private static final String TAG_ENERGY = "energy";

    private final PumpTank tank = new PumpTank();
    private final PumpEnergyStorage energyStorage = new PumpEnergyStorage(
        RangedPumps.getConfig().getEnergyCapacity()
    );

    public PumpBlockEntityImpl(final BlockPos pos, final BlockState state) {
        super(ModInitializerImpl.getPumpBlockEntityType(), pos, state);
    }

    @Override
    protected long insertFluid(final Fluid fluid, final long amount, final boolean simulate) {
        try (Transaction tx = Transaction.openOuter()) {
            final long inserted = tank.internalInsert(FluidVariant.of(fluid), amount, tx);
            if (!simulate) {
                tx.commit();
            }
            return inserted;
        }
    }

    @Override
    protected long getFluidAmount() {
        return tank.getAmount();
    }

    @Override
    protected Optional<Component> getFluidName() {
        return tank.isResourceBlank()
            ? Optional.empty()
            : Optional.of(FluidVariantAttributes.getName(tank.getResource()));
    }

    @Override
    protected void pushFluidToNeighbors() {
        final List<Storage<FluidVariant>> targets = getNeighboringFluidStorages();
        if (targets.isEmpty()) {
            return;
        }
        final long transfer = tank.getAmount() / targets.size();
        for (final Storage<FluidVariant> target : targets) {
            StorageUtil.move(tank, target, variant -> true, transfer, null);
        }
    }

    private List<Storage<FluidVariant>> getNeighboringFluidStorages() {
        if (level == null) {
            return List.of();
        }
        final List<Storage<FluidVariant>> storages = new ArrayList<>();
        for (final Direction direction : Direction.values()) {
            final Storage<FluidVariant> storage = FluidStorage.SIDED.find(
                level,
                worldPosition.relative(direction),
                direction.getOpposite()
            );
            if (storage != null) {
                storages.add(storage);
            }
        }
        return storages;
    }

    @Override
    protected long getEnergyAmount() {
        return energyStorage.getAmount();
    }

    @Override
    protected long getEnergyCapacity() {
        return energyStorage.getCapacity();
    }

    @Override
    protected void extractEnergy(final long amount) {
        energyStorage.internalExtract(amount);
    }

    @Override
    protected void fillEnergy() {
        energyStorage.fill();
    }

    Storage<FluidVariant> getTank() {
        return tank;
    }

    team.reborn.energy.api.EnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.putLong(TAG_ENERGY, energyStorage.amount);
        SingleVariantStorage.writeValue(tank, FluidVariant.CODEC, output.child(TAG_TANK));
    }

    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        energyStorage.amount = Math.min(input.getLongOr(TAG_ENERGY, 0L), energyStorage.capacity);
        input.child(TAG_TANK).ifPresent(tankInput ->
            SingleVariantStorage.readValue(tank, FluidVariant.CODEC, FluidVariant::blank, tankInput));
    }

    private class PumpTank extends SingleVariantStorage<FluidVariant> {
        @Override
        protected FluidVariant getBlankVariant() {
            return FluidVariant.blank();
        }

        @Override
        protected long getCapacity(final FluidVariant variant) {
            return getTankCapacity();
        }

        @Override
        public boolean supportsInsertion() {
            return false;
        }

        @Override
        public long insert(final FluidVariant insertedVariant,
                           final long maxAmount,
                           final TransactionContext transaction) {
            // Prevent external storages from inserting; the pump fills itself via internalInsert.
            return 0;
        }

        private long internalInsert(final FluidVariant variant,
                                    final long maxAmount,
                                    final TransactionContext transaction) {
            return super.insert(variant, maxAmount, transaction);
        }

        @Override
        protected void onFinalCommit() {
            setChanged();
        }
    }

    private class PumpEnergyStorage extends SimpleEnergyStorage {
        PumpEnergyStorage(final long capacity) {
            super(capacity, capacity, capacity);
        }

        @Override
        public boolean supportsExtraction() {
            return false;
        }

        @Override
        public long extract(final long maxAmount, final TransactionContext transaction) {
            // Prevent external storages (e.g. cables) from draining the pump; consumption goes through
            // internalExtract.
            return 0;
        }

        private void internalExtract(final long maxAmount) {
            amount = Math.max(0, amount - maxAmount);
        }

        private void fill() {
            amount = capacity;
        }

        @Override
        protected void onFinalCommit() {
            setChanged();
        }
    }
}
