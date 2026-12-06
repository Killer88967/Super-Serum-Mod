package com.superhero.superserummod.worldgen;

import com.superhero.superserummod.SuperSerumMod;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModBiomeModifiers {
  @SuppressWarnings("null")
  public static final ResourceKey<BiomeModifier> ADD_SUPERIUM_ORE =
    ResourceKey.create(
      NeoForgeRegistries.Keys.BIOME_MODIFIERS,
      ResourceLocation.fromNamespaceAndPath(
        SuperSerumMod.MODID,
        "add_superium_ore"
      )
    );

  private ModBiomeModifiers() {}

  @SuppressWarnings("null")
  public static void bootstrap(BootstrapContext<BiomeModifier> context) {
    HolderGetter<PlacedFeature> placed = context.lookup(
      Registries.PLACED_FEATURE
    );
    HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);

    context.register(
      ADD_SUPERIUM_ORE,
      new BiomeModifiers.AddFeaturesBiomeModifier(
        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
        HolderSet.direct(placed.getOrThrow(ModPlacedFeatures.SUPERIUM_ORE)),
        GenerationStep.Decoration.UNDERGROUND_ORES
      )
    );
  }
}
