package com.superhero.superserummod.datagen;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
  public ModItemModelProvider(PackOutput output, ExistingFileHelper efh) {
    super(output, SuperSerumMod.MODID, efh);
  }

  @SuppressWarnings("null")
  @Override
  protected void registerModels() {
    basicItem(ModItems.RAW_SUPERIUM.get());
    basicItem(ModItems.SUPERIUM_INGOT.get());
  }
}
