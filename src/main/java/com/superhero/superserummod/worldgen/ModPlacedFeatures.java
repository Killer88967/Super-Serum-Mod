package com.superhero.superserummod.worldgen;

import com.superhero.superserummod.SuperSerumMod;
import java.util.List;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class ModPlacedFeatures {
  @SuppressWarnings("null")
  public static final ResourceKey<PlacedFeature> SUPERIUM_ORE =
    ResourceKey.create(
      Registries.PLACED_FEATURE,
      ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, "superium_ore")
    );

  private ModPlacedFeatures() {}

  @SuppressWarnings("null")
  public static void bootstrap(BootstrapContext<PlacedFeature> context) {
    HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(
      Registries.CONFIGURED_FEATURE
    );

    context.register(
      SUPERIUM_ORE,
      new PlacedFeature(
        configured.getOrThrow(ModConfiguredFeatures.SUPERIUM_ORE),
        List.of(
          CountPlacement.of(3),
          InSquarePlacement.spread(),
          HeightRangePlacement.triangle(
            VerticalAnchor.aboveBottom(-80),
            VerticalAnchor.aboveBottom(80)
          ),
          BiomeFilter.biome()
        )
      )
    );
  }
}
