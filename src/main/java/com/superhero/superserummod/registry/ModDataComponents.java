package com.superhero.superserummod.registry;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.component.SerumContents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
  public static final DeferredRegister.DataComponents DATA_COMPONENTS =
    DeferredRegister.createDataComponents(
      Registries.DATA_COMPONENT_TYPE,
      SuperSerumMod.MODID
    );

  public static final DeferredHolder<
    DataComponentType<?>,
    DataComponentType<SerumContents>
  > SERUM = DATA_COMPONENTS.registerComponentType("serum", builder ->
    builder
      .persistent(SerumContents.CODEC)
      .networkSynchronized(SerumContents.STREAM_CODEC)
  );

  private ModDataComponents() {}

  public static void register(IEventBus bus) {
    DATA_COMPONENTS.register(bus);
  }
}
