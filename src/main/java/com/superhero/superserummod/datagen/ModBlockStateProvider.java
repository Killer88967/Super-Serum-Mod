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
    ModelFile press = models().orientable(
      "hydraulic_press",
      modLoc("block/hydraulic_press_side"),
      modLoc("block/hydraulic_press_front"),
      modLoc("block/hydraulic_press_top")
    );
    cubeWithItem(ModBlocks.SUPERIUM_ORE);
    cubeWithItem(ModBlocks.DEEPSLATE_SUPERIUM_ORE);
    horizontalBlock(ModBlocks.HYDRAULIC_PRESS.get(), press);
    simpleBlockItem(ModBlocks.HYDRAULIC_PRESS.get(), press);
  }

  private void cubeWithItem(DeferredBlock<?> block) {
    simpleBlockWithItem(block.get(), cubeAll(block.get()));
  }
}
