package com.refinedmods.rangedpumps.fabric;

import com.refinedmods.rangedpumps.common.RangedPumps;
import com.refinedmods.rangedpumps.common.block.PumpBlock;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.Toml4jConfigSerializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jspecify.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

public class ModInitializerImpl implements ModInitializer {
    @Nullable
    private static BlockEntityType<PumpBlockEntityImpl> pumpBlockEntityType;

    static BlockEntityType<PumpBlockEntityImpl> getPumpBlockEntityType() {
        if (pumpBlockEntityType == null) {
            throw new IllegalStateException("Pump block entity type not registered yet");
        }
        return pumpBlockEntityType;
    }

    @Override
    public void onInitialize() {
        AutoConfig.register(ConfigImpl.class, Toml4jConfigSerializer::new);
        RangedPumps.setPlatform(new PlatformImpl(ConfigImpl.get()));

        final PumpBlock pumpBlock = Registry.register(
            BuiltInRegistries.BLOCK,
            RangedPumps.createIdentifier("pump"),
            new PumpBlock()
        );
        Registry.register(
            BuiltInRegistries.ITEM,
            RangedPumps.createIdentifier("pump"),
            new BlockItem(pumpBlock, new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(ResourceKey.create(Registries.ITEM, RangedPumps.createIdentifier("pump"))))
        );
        final BlockEntityType<PumpBlockEntityImpl> blockEntityType = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            RangedPumps.createIdentifier("pump"),
            FabricBlockEntityTypeBuilder.create(PumpBlockEntityImpl::new, pumpBlock).build()
        );
        pumpBlockEntityType = blockEntityType;

        EnergyStorage.SIDED.registerForBlockEntity((pump, _) -> pump.getEnergyStorage(), blockEntityType);
        FluidStorage.SIDED.registerForBlockEntity((pump, _) -> pump.getTank(), blockEntityType);

        Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            RangedPumps.createIdentifier("general"),
            CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(Component.translatable("mod." + RangedPumps.ID))
                .icon(() -> new ItemStack(pumpBlock))
                .displayItems((_, output) -> output.accept(pumpBlock))
                .build()
        );
    }
}
