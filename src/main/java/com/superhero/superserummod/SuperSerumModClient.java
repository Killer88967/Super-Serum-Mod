package com.superhero.superserummod;

import com.superhero.superserummod.client.AbilityHud;
import com.superhero.superserummod.client.FlightController;
import com.superhero.superserummod.client.FlightPose;
import com.superhero.superserummod.client.ModKeyMappings;
import com.superhero.superserummod.client.PhasingEffects;
import com.superhero.superserummod.client.PowerKeyHandler;
import com.superhero.superserummod.client.SpeedControls;
import com.superhero.superserummod.client.SpeedEffects;
import com.superhero.superserummod.client.SpeedMovement;
import com.superhero.superserummod.client.SpeedWheel;
import com.superhero.superserummod.client.renderer.HydraulicPressRenderer;
import com.superhero.superserummod.client.renderer.SonicBoomRenderer;
import com.superhero.superserummod.registry.ModBlockEntities;
import com.superhero.superserummod.registry.ModFluids;
import com.superhero.superserummod.registry.ModItems;
import com.superhero.superserummod.registry.ModMenuTypes;
import com.superhero.superserummod.screen.CentrifugeScreen;
import com.superhero.superserummod.screen.CrystallizerScreen;
import com.superhero.superserummod.screen.HydraulicPressScreen;
import com.superhero.superserummod.screen.MixerScreen;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.model.DynamicFluidContainerModel;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = SuperSerumMod.MODID, dist = Dist.CLIENT)
public class SuperSerumModClient {
  public SuperSerumModClient(IEventBus modEventBus) {
    modEventBus.addListener(SuperSerumModClient::registerScreens);
    modEventBus.addListener(SuperSerumModClient::registerRenderers);
    modEventBus.addListener(SuperSerumModClient::registerModels);
    modEventBus.addListener(SuperSerumModClient::clientSetup);
    modEventBus.addListener(SuperSerumModClient::registerClientExtensions);
    modEventBus.addListener(SuperSerumModClient::registerItemColors);
    modEventBus.addListener(ModKeyMappings::register);
    modEventBus.addListener(SuperSerumModClient::registerGuiLayers);
    NeoForge.EVENT_BUS.addListener(PowerKeyHandler::onClientTick);
    NeoForge.EVENT_BUS.addListener(FlightController::onPlayerTick);
    NeoForge.EVENT_BUS.addListener(FlightController::onComputeFov);
    NeoForge.EVENT_BUS.addListener(FlightPose::onClientTick);
    NeoForge.EVENT_BUS.addListener(
      EventPriority.LOWEST,
      FlightPose::onRenderPre
    );
    NeoForge.EVENT_BUS.addListener(FlightPose::onRenderPost);
    NeoForge.EVENT_BUS.addListener(SonicBoomRenderer::onRenderLevelStage);
    NeoForge.EVENT_BUS.addListener(SpeedEffects::onClientTick);
    NeoForge.EVENT_BUS.addListener(SpeedEffects::onComputeFov);
    NeoForge.EVENT_BUS.addListener(SpeedControls::onClientTick);
    NeoForge.EVENT_BUS.addListener(SpeedControls::onMouseScroll);
    NeoForge.EVENT_BUS.addListener(SpeedMovement::onPlayerTick);
    NeoForge.EVENT_BUS.addListener(SpeedWheel::onClientTick);
    NeoForge.EVENT_BUS.addListener(PhasingEffects::onClientTick);
    NeoForge.EVENT_BUS.addListener(PhasingEffects::onRenderPre);
    NeoForge.EVENT_BUS.addListener(PhasingEffects::onRenderPost);
    NeoForge.EVENT_BUS.addListener(PhasingEffects::onBlockOverlay);
  }

  private static void registerScreens(RegisterMenuScreensEvent event) {
    event.register(
      ModMenuTypes.HYDRAULIC_PRESS.get(),
      HydraulicPressScreen::new
    );
    event.register(ModMenuTypes.MIXER.get(), MixerScreen::new);
    event.register(ModMenuTypes.CRYSTALLIZER.get(), CrystallizerScreen::new);
    event.register(ModMenuTypes.CENTRIFUGE.get(), CentrifugeScreen::new);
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
    event.register(HydraulicPressRenderer.HEAD_MODEL);
  }

  private static void clientSetup(FMLClientSetupEvent event) {
    ItemBlockRenderTypes.setRenderLayer(
      ModFluids.SUPERIUM_SOLUTION.get(),
      RenderType.translucent()
    );
    ItemBlockRenderTypes.setRenderLayer(
      ModFluids.FLOWING_SUPERIUM_SOLUTION.get(),
      RenderType.translucent()
    );
  }

  private static void registerClientExtensions(
    RegisterClientExtensionsEvent event
  ) {
    event.registerFluidType(
      new IClientFluidTypeExtensions() {
        private final ResourceLocation still =
          ResourceLocation.withDefaultNamespace("block/water_still");

        private final ResourceLocation flowing =
          ResourceLocation.withDefaultNamespace("block/water_flow");

        private final ResourceLocation overlay =
          ResourceLocation.withDefaultNamespace("block/water_overlay");

        @Override
        public ResourceLocation getStillTexture() {
          return still;
        }

        @Override
        public ResourceLocation getFlowingTexture() {
          return flowing;
        }

        @Override
        public ResourceLocation getOverlayTexture() {
          return overlay;
        }

        @Override
        public int getTintColor() {
          return ModFluids.SOLUTION_COLOR;
        }
      },
      ModFluids.SUPERIUM_SOLUTION_TYPE.get()
    );
  }

  private static void registerItemColors(
    RegisterColorHandlersEvent.Item event
  ) {
    event.register(
      new DynamicFluidContainerModel.Colors(),
      ModItems.SUPERIUM_SOLUTION_BUCKET.get()
    );
  }

  private static void registerGuiLayers(RegisterGuiLayersEvent event) {
    event.registerAbove(
      VanillaGuiLayers.HOTBAR,
      ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, "abilities"),
      new AbilityHud()
    );
  }
}
