package com.superhero.superserummod.datagen;

import com.superhero.superserummod.registry.ModBlocks;
import com.superhero.superserummod.registry.ModItems;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;

public class ModBlockLootProvider extends BlockLootSubProvider {
  public ModBlockLootProvider(HolderLookup.Provider registries) {
    super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
  }

  @Override
  protected void generate() {
    add(ModBlocks.SUPERIUM_ORE.get(), block ->
      createOreDrop(block, ModItems.RAW_SUPERIUM.get())
    );
    add(ModBlocks.DEEPSLATE_SUPERIUM_ORE.get(), block ->
      createOreDrop(block, ModItems.RAW_SUPERIUM.get())
    );
    dropSelf(ModBlocks.HYDRAULIC_PRESS.get());
    dropSelf(ModBlocks.MIXER.get());
    dropSelf(ModBlocks.CRYSTALLIZER.get());
    dropSelf(ModBlocks.CENTRIFUGE.get());
  }

  @Override
  protected Iterable<Block> getKnownBlocks() {
    return ModBlocks.BLOCKS.getEntries()
      .stream()
      .map(holder -> (Block) holder.get())
      .filter(block -> !(block instanceof LiquidBlock))::iterator;
  }
}
