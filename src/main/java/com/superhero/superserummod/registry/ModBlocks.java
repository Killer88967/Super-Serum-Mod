package com.superhero.superserummod.registry;

import com.superhero.superserummod.SuperSerumMod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
  public static final DeferredRegister.Blocks BLOCKS =
    DeferredRegister.createBlocks(SuperSerumMod.MODID);

  private ModBlocks() {}

  @SuppressWarnings("null")
  public static void register(IEventBus bus) {
    BLOCKS.register(bus);
  }
}
