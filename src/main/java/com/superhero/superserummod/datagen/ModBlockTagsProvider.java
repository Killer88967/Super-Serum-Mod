package com.superhero.superserummod.datagen;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.registry.ModBlocks;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModBlockTagsProvider extends BlockTagsProvider {
  public ModBlockTagsProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> lookup,
    ExistingFileHelper efh
  ) {
    super(output, lookup, SuperSerumMod.MODID, efh);
  }

  @Override
  protected void addTags(HolderLookup.Provider provider) {
    tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
      ModBlocks.SUPERIUM_ORE.get(),
      ModBlocks.DEEPSLATE_SUPERIUM_ORE.get(),
      ModBlocks.HYDRAULIC_PRESS.get(),
      ModBlocks.MIXER.get(),
      ModBlocks.CRYSTALLIZER.get(),
      ModBlocks.CENTRIFUGE.get()
    );
    tag(BlockTags.NEEDS_IRON_TOOL).add(
      ModBlocks.SUPERIUM_ORE.get(),
      ModBlocks.DEEPSLATE_SUPERIUM_ORE.get()
    );
  }
}
