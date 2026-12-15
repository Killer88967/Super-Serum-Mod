package com.superhero.superserummod.datagen;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.registry.ModBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.ItemDisplayContext;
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
    machineItem(ModBlocks.HYDRAULIC_PRESS);
    horizontalBlock(ModBlocks.MIXER.get(), mixer);
    machineItem(ModBlocks.MIXER);
    horizontalBlock(ModBlocks.CRYSTALLIZER.get(), crystallizer);
    machineItem(ModBlocks.CRYSTALLIZER);
    horizontalBlock(ModBlocks.CENTRIFUGE.get(), centrifuge);
    machineItem(ModBlocks.CENTRIFUGE);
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

  private void machineItem(DeferredBlock<?> block) {
    itemModels()
      .getBuilder(block.getId().getPath())
      .parent(new ModelFile.UncheckedModelFile("builtin/entity"))
      .transforms()
      .transform(ItemDisplayContext.GUI)
      .rotation(30, 255, 0)
      .scale(0.625f)
      .end()
      .transform(ItemDisplayContext.GROUND)
      .translation(0, 3, 0)
      .scale(0.25f)
      .end()
      .transform(ItemDisplayContext.FIXED)
      .scale(0.5f)
      .end()
      .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
      .rotation(75, 45, 0)
      .translation(0, 2.5f, 0)
      .scale(0.375f)
      .end()
      .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
      .rotation(0, 45, 0)
      .scale(0.4f)
      .end()
      .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
      .rotation(0, 255, 0)
      .scale(0.4f)
      .end()
      .end();
  }
}
