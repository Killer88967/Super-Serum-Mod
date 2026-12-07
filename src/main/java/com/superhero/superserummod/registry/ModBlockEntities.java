package com.superhero.superserummod.registry;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.block.entity.HydraulicPressBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
  public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
    DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, SuperSerumMod.MODID);

  public static final DeferredHolder<
    BlockEntityType<?>,
    BlockEntityType<HydraulicPressBlockEntity>
  > HYDRAULIC_PRESS = BLOCK_ENTITIES.register("hydraulic_press", () ->
    BlockEntityType.Builder.of(
      HydraulicPressBlockEntity::new,
      ModBlocks.HYDRAULIC_PRESS.get()
    ).build(null)
  );

  private ModBlockEntities() {}

  public static void register(IEventBus bus) {
    BLOCK_ENTITIES.register(bus);
  }

  public static void registerCapabilities(RegisterCapabilitiesEvent event) {
    event.registerBlockEntity(
      Capabilities.ItemHandler.BLOCK,
      HYDRAULIC_PRESS.get(),
      HydraulicPressBlockEntity::getItemHandler
    );
  }
}
