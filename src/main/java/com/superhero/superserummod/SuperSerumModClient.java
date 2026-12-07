package com.superhero.superserummod;

import com.superhero.superserummod.client.renderer.HydraulicPressRenderer;
import com.superhero.superserummod.registry.ModBlockEntities;
import com.superhero.superserummod.registry.ModMenuTypes;
import com.superhero.superserummod.screen.HydraulicPressScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@Mod(value = SuperSerumMod.MODID, dist = Dist.CLIENT)
public class SuperSerumModClient {
  public SuperSerumModClient(IEventBus modEventBus) {
    modEventBus.addListener(SuperSerumModClient::registerScreens);
    modEventBus.addListener(SuperSerumModClient::registerRenderers);
    modEventBus.addListener(SuperSerumModClient::registerModels);
  }

  private static void registerScreens(RegisterMenuScreensEvent event) {
    event.register(
      ModMenuTypes.HYDRAULIC_PRESS.get(),
      HydraulicPressScreen::new
    );
  }

  private static void registerRenderers(
    EntityRenderersEvent.RegisterRenderers event
  ) {
    event.registerBlockEntityRenderer(
      ModBlockEntities.HYDRAULIC_PRESS.get(),
      HydraulicPressRenderer::new
    );
  }

  private static void registerModels(ModelEvent.RegisterAdditional event) {
    event.register(HydraulicPressRenderer.HEAD_MODEL); // not used by any blockstate, so load it manually
  }
}
