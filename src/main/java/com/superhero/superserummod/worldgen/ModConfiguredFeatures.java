package com.superhero.superserummod.worldgen;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

public final class ModConfiguredFeatures {
  @SuppressWarnings("null")
  public static final ResourceKey<ConfiguredFeature<?, ?>> SUPERIUM_ORE =
    ResourceKey.create(
      Registries.CONFIGURED_FEATURE,
      ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, "superium_ore")
    );

  private ModConfiguredFeatures() {}

  @SuppressWarnings("null")
  public static void bootstrap(
    BootstrapContext<ConfiguredFeature<?, ?>> context
  ) {
    RuleTest stone = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
    RuleTest deepslate = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);

    List<OreConfiguration.TargetBlockState> targets = List.of(
      OreConfiguration.target(
        stone,
        ModBlocks.SUPERIUM_ORE.get().defaultBlockState()
      ),
      OreConfiguration.target(
        deepslate,
        ModBlocks.DEEPSLATE_SUPERIUM_ORE.get().defaultBlockState()
      )
    );

    // vein size 4, 70% chance to discard blocks exposed to air
    context.register(
      SUPERIUM_ORE,
      new ConfiguredFeature<>(
        Feature.ORE,
        new OreConfiguration(targets, 4, 0.7f)
      )
    );
  }
}
