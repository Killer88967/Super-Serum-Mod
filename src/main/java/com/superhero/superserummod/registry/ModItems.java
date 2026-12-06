package com.superhero.superserummod.registry;

import com.superhero.superserummod.SuperSerumMod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
  public static final DeferredRegister.Items ITEMS =
    DeferredRegister.createItems(SuperSerumMod.MODID);

  private ModItems() {}

  @SuppressWarnings("null")
  public static void register(IEventBus bus) {
    ITEMS.register(bus);
  }
}
