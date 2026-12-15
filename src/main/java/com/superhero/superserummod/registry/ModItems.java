package com.superhero.superserummod.registry;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.item.CodexItem;
import com.superhero.superserummod.item.InjectorItem;
import com.superhero.superserummod.item.MachineBlockItem;
import com.superhero.superserummod.item.SerumItem;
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
  public static final DeferredItem<Item> SWARM_CATALYST =
    ITEMS.registerSimpleItem("swarm_catalyst");
  public static final DeferredItem<Item> REFINED_SUPERIUM =
    ITEMS.registerSimpleItem("refined_superium");
  public static final DeferredItem<Item> IRON_GEAR = ITEMS.registerSimpleItem(
    "iron_gear"
  );
  public static final DeferredItem<Item> COPPER_COIL = ITEMS.registerSimpleItem(
    "copper_coil"
  );
  public static final DeferredItem<Item> HEATING_ELEMENT =
    ITEMS.registerSimpleItem("heating_element");
  public static final DeferredItem<Item> PRESSURE_PISTON =
    ITEMS.registerSimpleItem("pressure_piston");
  public static final DeferredItem<Item> MACHINE_CASING =
    ITEMS.registerSimpleItem("machine_casing");
  public static final DeferredItem<Item> SUPERIUM_CIRCUIT =
    ITEMS.registerSimpleItem("superium_circuit");
  public static final DeferredItem<Item> GLASS_VIAL = ITEMS.registerSimpleItem(
    "glass_vial"
  );
  public static final DeferredItem<SerumItem> SUPERIUM_SERUM =
    ITEMS.registerItem(
      "superium_serum",
      SerumItem::new,
      new Item.Properties().stacksTo(1)
    );
  public static final DeferredItem<Item> NEUTRALIZER_SERUM =
    ITEMS.registerSimpleItem(
      "neutralizer_serum",
      new Item.Properties().stacksTo(16)
    );
  public static final DeferredItem<InjectorItem> INJECTOR = ITEMS.registerItem(
    "injector",
    InjectorItem::new,
    new Item.Properties().stacksTo(1)
  );
  public static final DeferredItem<CodexItem> SUPERIUM_CODEX =
    ITEMS.registerItem(
      "superium_codex",
      CodexItem::new,
      new Item.Properties().stacksTo(1)
    );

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
  public static final DeferredItem<MachineBlockItem> HYDRAULIC_PRESS =
    ITEMS.registerItem("hydraulic_press", p ->
      new MachineBlockItem(ModBlocks.HYDRAULIC_PRESS.get(), p)
    );
  public static final DeferredItem<MachineBlockItem> MIXER = ITEMS.registerItem(
    "mixer",
    p -> new MachineBlockItem(ModBlocks.MIXER.get(), p)
  );
  public static final DeferredItem<MachineBlockItem> CRYSTALLIZER =
    ITEMS.registerItem("crystallizer", p ->
      new MachineBlockItem(ModBlocks.CRYSTALLIZER.get(), p)
    );
  public static final DeferredItem<MachineBlockItem> CENTRIFUGE =
    ITEMS.registerItem("centrifuge", p ->
      new MachineBlockItem(ModBlocks.CENTRIFUGE.get(), p)
    );

  private ModItems() {}

  public static void register(IEventBus bus) {
    ITEMS.register(bus);
  }
}
