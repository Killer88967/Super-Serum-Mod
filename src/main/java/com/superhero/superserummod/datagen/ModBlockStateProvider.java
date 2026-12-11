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
    ModelFile mixer = models().orientable(
      "mixer",
      modLoc("block/mixer_side"),
      modLoc("block/mixer_front"),
      modLoc("block/mixer_top")
    );
    ModelFile crystallizer = models().orientable(
      "crystallizer",
      modLoc("block/crystallizer_side"),
      modLoc("block/crystallizer_front"),
      modLoc("block/crystallizer_top")
    );
    ModelFile centrifuge = models().orientable(
      "centrifuge",
      modLoc("block/centrifuge_side"),
      modLoc("block/centrifuge_front"),
      modLoc("block/centrifuge_top")
    );
    cubeWithItem(ModBlocks.SUPERIUM_ORE);
    cubeWithItem(ModBlocks.DEEPSLATE_SUPERIUM_ORE);
    horizontalBlock(ModBlocks.HYDRAULIC_PRESS.get(), press);
    simpleBlockItem(ModBlocks.HYDRAULIC_PRESS.get(), press);
    horizontalBlock(ModBlocks.MIXER.get(), mixer);
    simpleBlockItem(ModBlocks.MIXER.get(), mixer);
    horizontalBlock(ModBlocks.CRYSTALLIZER.get(), crystallizer);
    simpleBlockItem(ModBlocks.CRYSTALLIZER.get(), crystallizer);
    horizontalBlock(ModBlocks.CENTRIFUGE.get(), centrifuge);
    simpleBlockItem(ModBlocks.CENTRIFUGE.get(), centrifuge);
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
