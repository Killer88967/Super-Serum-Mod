package com.superhero.superserummod.registry;

import com.superhero.superserummod.SuperSerumMod;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
  public static final DeferredRegister.Items ITEMS =
    DeferredRegister.createItems(SuperSerumMod.MODID);

  // Items
  public static final DeferredItem<Item> RAW_SUPERIUM =
    ITEMS.registerSimpleItem("raw_superium");
  public static final DeferredItem<Item> SUPERIUM_POWDER =
    ITEMS.registerSimpleItem("superium_powder");
  public static final DeferredItem<Item> SUPERIUM_CATALYST =
    ITEMS.registerSimpleItem("superium_catalyst");
  public static final DeferredItem<Item> REFINED_SUPERIUM =
    ITEMS.registerSimpleItem("refined_superium");

  // Bucket Item
  public static final DeferredItem<BucketItem> SUPERIUM_SOLUTION_BUCKET =
    ITEMS.register("superium_solution_bucket", () ->
      new BucketItem(
        ModFluids.SUPERIUM_SOLUTION.get(),
        new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
      )
    );

  // Block Items
  public static final DeferredItem<BlockItem> SUPERIUM_ORE =
    ITEMS.registerSimpleBlockItem(ModBlocks.SUPERIUM_ORE);
  public static final DeferredItem<BlockItem> DEEPSLATE_SUPERIUM_ORE =
    ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_SUPERIUM_ORE);
  public static final DeferredItem<BlockItem> HYDRAULIC_PRESS =
    ITEMS.registerSimpleBlockItem(ModBlocks.HYDRAULIC_PRESS);
  public static final DeferredItem<BlockItem> MIXER =
    ITEMS.registerSimpleBlockItem(ModBlocks.MIXER);
  public static final DeferredItem<BlockItem> CRYSTALLIZER =
    ITEMS.registerSimpleBlockItem(ModBlocks.CRYSTALLIZER);

  private ModItems() {}

  public static void register(IEventBus bus) {
    ITEMS.register(bus);
  }
}
