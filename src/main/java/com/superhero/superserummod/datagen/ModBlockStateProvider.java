package com.superhero.superserummod.datagen;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.registry.ModBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class ModBlockStateProvider extends BlockStateProvider {
  public ModBlockStateProvider(PackOutput output, ExistingFileHelper efh) {
    super(output, SuperSerumMod.MODID, efh);
  }

  @Override
  protected void registerStatesAndModels() {
    ModelFile press = models().getExistingFile(modLoc("block/hydraulic_press"));
    cubeWithItem(ModBlocks.SUPERIUM_ORE);
    cubeWithItem(ModBlocks.DEEPSLATE_SUPERIUM_ORE);
    horizontalBlock(ModBlocks.HYDRAULIC_PRESS.get(), press);
    simpleBlockItem(ModBlocks.HYDRAULIC_PRESS.get(), press);
    simpleBlock(
      ModBlocks.SUPERIUM_SOLUTION.get(),
      models()
        .getBuilder("superium_solution")
        .texture("particle", mcLoc("block/water_still"))
    );
  }

  private void cubeWithItem(DeferredBlock<?> block) {
    simpleBlockWithItem(block.get(), cubeAll(block.get()));
  }
}
