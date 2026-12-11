package com.superhero.superserummod.registry;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.menu.CentrifugeMenu;
import com.superhero.superserummod.menu.CrystallizerMenu;
import com.superhero.superserummod.menu.HydraulicPressMenu;
import com.superhero.superserummod.menu.MixerMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenuTypes {
  public static final DeferredRegister<MenuType<?>> MENUS =
    DeferredRegister.create(Registries.MENU, SuperSerumMod.MODID);

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<HydraulicPressMenu>
  > HYDRAULIC_PRESS = MENUS.register("hydraulic_press", () ->
    IMenuTypeExtension.create(HydraulicPressMenu::new)
  );

  public static final DeferredHolder<MenuType<?>, MenuType<MixerMenu>> MIXER =
    MENUS.register("mixer", () -> IMenuTypeExtension.create(MixerMenu::new));

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<CrystallizerMenu>
  > CRYSTALLIZER = MENUS.register("crystallizer", () ->
    IMenuTypeExtension.create(CrystallizerMenu::new)
  );

  public static final DeferredHolder<
    MenuType<?>,
    MenuType<CentrifugeMenu>
  > CENTRIFUGE = MENUS.register("centrifuge", () ->
    IMenuTypeExtension.create(CentrifugeMenu::new)
  );

  private ModMenuTypes() {}

  public static void register(IEventBus bus) {
    MENUS.register(bus);
  }
}
