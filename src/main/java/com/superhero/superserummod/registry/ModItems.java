package com.superhero.superserummod.registry;

import com.superhero.superserummod.SuperSerumMod;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
  public static final DeferredRegister.Items ITEMS =
    DeferredRegister.createItems(SuperSerumMod.MODID);

  public static final DeferredItem<Item> RAW_SUPERIUM =
    ITEMS.registerSimpleItem("raw_superium");
  public static final DeferredItem<Item> SUPERIUM_INGOT =
    ITEMS.registerSimpleItem("superium_ingot"); // might replace with refining instead

  @SuppressWarnings("null")
  public static final DeferredItem<BlockItem> SUPERIUM_ORE =
    ITEMS.registerSimpleBlockItem(ModBlocks.SUPERIUM_ORE);

  @SuppressWarnings("null")
  public static final DeferredItem<BlockItem> DEEPSLATE_SUPERIUM_ORE =
    ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_SUPERIUM_ORE);

  private ModItems() {}

  @SuppressWarnings("null")
  public static void register(IEventBus bus) {
    ITEMS.register(bus);
  }
}
