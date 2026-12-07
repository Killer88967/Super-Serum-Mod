package com.superhero.superserummod;

import com.superhero.superserummod.registry.ModMenuTypes;
import com.superhero.superserummod.screen.HydraulicPressScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@Mod(value = SuperSerumMod.MODID, dist = Dist.CLIENT)
public class SuperSerumModClient {
  public SuperSerumModClient(IEventBus modEventBus) {
    modEventBus.addListener(SuperSerumModClient::registerScreens);
  }

  private static void registerScreens(RegisterMenuScreensEvent event) {
    event.register(
      ModMenuTypes.HYDRAULIC_PRESS.get(),
      HydraulicPressScreen::new
    );
  }
}
