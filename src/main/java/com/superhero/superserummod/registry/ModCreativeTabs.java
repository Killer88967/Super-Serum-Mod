package com.superhero.superserummod.registry;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.item.SerumItem;
import com.superhero.superserummod.power.Power;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
  public static final DeferredRegister<CreativeModeTab> TABS =
    DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SuperSerumMod.MODID);

  public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN =
    TABS.register("main", () ->
      CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.superserummod.main"))
        .withTabsBefore(CreativeModeTabs.COMBAT)
        .icon(() -> new ItemStack(ModItems.REFINED_SUPERIUM.get()))
        .displayItems((params, output) ->
          ModItems.ITEMS.getEntries().forEach(item -> {
            if (item.get() == ModItems.SUPERIUM_SERUM.get()) {
              for (Power power : Power.values()) {
                output.accept(SerumItem.create(power));
              }
            } else {
              output.accept(item.get());
            }
          })
        )
        .build()
    );

  private ModCreativeTabs() {}

  public static void register(IEventBus bus) {
    TABS.register(bus);
  }
}
