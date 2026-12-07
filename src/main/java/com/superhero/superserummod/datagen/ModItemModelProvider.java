package com.superhero.superserummod.datagen;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.registry.ModFluids;
import com.superhero.superserummod.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
  public ModItemModelProvider(PackOutput output, ExistingFileHelper efh) {
    super(output, SuperSerumMod.MODID, efh);
  }

  @Override
  protected void registerModels() {
    basicItem(ModItems.RAW_SUPERIUM.get());
    basicItem(ModItems.SUPERIUM_POWDER.get());
    basicItem(ModItems.SUPERIUM_CATALYST.get());
    basicItem(ModItems.REFINED_SUPERIUM.get());

    withExistingParent(
      ModItems.SUPERIUM_SOLUTION_BUCKET.getId().getPath(),
      ResourceLocation.fromNamespaceAndPath("neoforge", "item/bucket")
    )
      .customLoader(DynamicFluidContainerModelBuilder::begin)
      .fluid(ModFluids.SUPERIUM_SOLUTION.get())
      .applyTint(true);
  }
}
