package com.refinedmods.rangedpumps.neoforge;

import com.refinedmods.rangedpumps.common.RangedPumps;
import com.refinedmods.rangedpumps.common.blockentity.AbstractPumpBlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class PumpBlockEntityImpl extends AbstractPumpBlockEntity {
    private final PumpTank tank = new PumpTank((int) getTankCapacity());
    private final PumpEnergy energy = new PumpEnergy(RangedPumps.getConfig().getEnergyCapacity());

    public PumpBlockEntityImpl(final BlockPos pos, final BlockState state) {
        super(ModInitializer.PUMP_BLOCK_ENTITY_TYPE.get(), pos, state);
    }

    @Override
    protected long insertFluid(final Fluid fluid, final long amount, final boolean simulate) {
        try (Transaction tx = Transaction.openRoot()) {
            final int inserted = tank.internalInsert(FluidResource.of(fluid), (int) amount, tx);
            if (!simulate) {
                tx.commit();
            }
            return inserted;
        }
    }

    @Override
    protected long getFluidAmount() {
        return tank.getAmountAsLong(0);
    }

    @Override
    protected Optional<Component> getFluidName() {
        final FluidResource stored = tank.getResource(0);
        return stored.isEmpty() ? Optional.empty() : Optional.of(stored.getHoverName());
    }

    @Override
    protected void pushFluidToNeighbors() {
        final List<ResourceHandler<FluidResource>> fluidHandlers = getNeighboringFluidHandlers();
        if (fluidHandlers.isEmpty()) {
            return;
        }
        boolean movedAny = false;
        final int transfer = tank.getAmountAsInt(0) / fluidHandlers.size();
        for (final ResourceHandler<FluidResource> fluidHandler : fluidHandlers) {
            final int moved = ResourceHandlerUtil.move(tank, fluidHandler, resource -> true, transfer, null);
            movedAny |= moved > 0;
        }
        if (movedAny) {
            setChanged();
        }
    }

    private List<ResourceHandler<FluidResource>> getNeighboringFluidHandlers() {
        if (level == null) {
            return List.of();
        }
        final List<ResourceHandler<FluidResource>> fluidHandlers = new ArrayList<>();
        for (final Direction facing : Direction.values()) {
            final ResourceHandler<FluidResource> handler = level.getCapability(
                Capabilities.Fluid.BLOCK,
                worldPosition.relative(facing),
                facing.getOpposite()
            );
            if (handler != null) {
                fluidHandlers.add(handler);
            }
        }
        return fluidHandlers;
    }

    @Override
    protected long getEnergyAmount() {
        return energy.getAmountAsLong();
    }

    @Override
    protected long getEnergyCapacity() {
        return energy.getCapacityAsLong();
    }

    @Override
    protected void extractEnergy(final long amount) {
        try (Transaction tx = Transaction.openRoot()) {
            energy.internalExtract((int) Math.min(amount, Integer.MAX_VALUE), tx);
            tx.commit();
        }
    }

    @Override
    protected void fillEnergy() {
        try (Transaction tx = Transaction.openRoot()) {
            energy.insert(energy.getCapacityAsInt(), tx);
            tx.commit();
        }
    }

    FluidStacksResourceHandler getTank() {
        return tank;
    }

    SimpleEnergyHandler getEnergy() {
        return energy;
    }

    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        energy.serialize(output);
        tank.serialize(output);
    }

    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        energy.deserialize(input);
        tank.deserialize(input);
    }

    private static class PumpTank extends FluidStacksResourceHandler {
        PumpTank(final int capacity) {
            super(1, capacity);
        }

        @Override
        public int insert(final FluidResource resource, final int amount, final TransactionContext transaction) {
            // Prevent external handlers from inserting; the pump fills itself via internalInsert.
            return 0;
        }

        private int internalInsert(final FluidResource resource,
                                   final int amount,
                                   final TransactionContext transaction) {
            return super.insert(resource, amount, transaction);
        }
    }

    private static class PumpEnergy extends SimpleEnergyHandler {
        PumpEnergy(final int capacity) {
            super(capacity, capacity, capacity);
        }

        @Override
        public int extract(final int amount, final TransactionContext transaction) {
            // Prevent external handlers (e.g. cables) from draining the pump; consumption goes through internalExtract.
            return 0;
        }

        private void internalExtract(final int amount, final TransactionContext transaction) {
            super.extract(amount, transaction);
        }
    }
}
