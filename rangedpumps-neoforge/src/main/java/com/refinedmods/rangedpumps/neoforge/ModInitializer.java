package com.refinedmods.rangedpumps.neoforge;

import com.refinedmods.rangedpumps.common.RangedPumps;
import com.refinedmods.rangedpumps.common.block.PumpBlock;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(RangedPumps.ID)
public final class ModInitializer {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, RangedPumps.ID);
    private static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(BuiltInRegistries.BLOCK, RangedPumps.ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
        DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, RangedPumps.ID);

    static final DeferredHolder<Block, PumpBlock> PUMP_BLOCK = BLOCKS.register("pump", PumpBlock::new);
    static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PumpBlockEntityImpl>> PUMP_BLOCK_ENTITY_TYPE =
        BLOCK_ENTITY_TYPES.register("pump", () -> new BlockEntityType<>(PumpBlockEntityImpl::new, PUMP_BLOCK.get()));

    public ModInitializer(final IEventBus eventBus, final ModContainer container) {
        final ConfigImpl config = new ConfigImpl();
        RangedPumps.setPlatform(new PlatformImpl(config));
        container.registerConfig(ModConfig.Type.SERVER, config.getSpec());
        ITEMS.register("pump", () -> new BlockItem(PUMP_BLOCK.get(), new Item.Properties()
            .useBlockDescriptionPrefix()
            .setId(ResourceKey.create(Registries.ITEM, RangedPumps.createIdentifier("pump")))));
        BLOCKS.register(eventBus);
        ITEMS.register(eventBus);
        BLOCK_ENTITY_TYPES.register(eventBus);
        eventBus.addListener(ModInitializer::onRegister);
        eventBus.addListener(ModInitializer::onRegisterCapabilities);
    }

    private static void onRegisterCapabilities(final RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(
            Capabilities.Energy.BLOCK,
            PUMP_BLOCK_ENTITY_TYPE.get(),
            (be, _) -> be.getEnergy()
        );
        e.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            PUMP_BLOCK_ENTITY_TYPE.get(),
            (be, _) -> be.getTank()
        );
    }

    private static void onRegister(final RegisterEvent e) {
        e.register(Registries.CREATIVE_MODE_TAB, helper -> helper.register(
            RangedPumps.createIdentifier("general"),
            CreativeModeTab.builder()
                .title(Component.translatable("mod." + RangedPumps.ID))
                .icon(() -> new ItemStack(PUMP_BLOCK.get()))
                .displayItems((_, output) -> output.accept(PUMP_BLOCK.get()))
                .build()
        ));
    }
}
