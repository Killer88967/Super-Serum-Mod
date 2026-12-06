package com.superhero.superserummod;

import com.mojang.logging.LogUtils;
import com.superhero.superserummod.registry.ModBlocks;
import com.superhero.superserummod.registry.ModCreativeTabs;
import com.superhero.superserummod.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(SuperSerumMod.MODID)
public class SuperSerumMod {
  public static final String MODID = "superserummod";
  public static final Logger LOGGER = LogUtils.getLogger();

  public SuperSerumMod(IEventBus modEventBus) {
    ModBlocks.register(modEventBus);
    ModItems.register(modEventBus);
    ModCreativeTabs.register(modEventBus);
  }
}
