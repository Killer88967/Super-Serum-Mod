package com.superhero.superserummod.registry;

import com.superhero.superserummod.SuperSerumMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
  @SuppressWarnings("null")
  public static final DeferredRegister<CreativeModeTab> TABS =
    DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SuperSerumMod.MODID);

  @SuppressWarnings("null")
  public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN =
    TABS.register("main", () ->
      CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.superserummod.main"))
        .withTabsBefore(CreativeModeTabs.COMBAT)
        .icon(() -> new ItemStack(Items.POTION))
        .displayItems((params, output) ->
          ModItems.ITEMS.getEntries().forEach(item -> output.accept(item.get()))
        )
        .build()
    );

  private ModCreativeTabs() {}

  @SuppressWarnings("null")
  public static void register(IEventBus bus) {
    TABS.register(bus);
  }
}
