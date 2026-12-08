package com.superhero.superserummod.recipe;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.fluids.FluidStack;

public record MixingInput(
  List<ItemStack> items,
  FluidStack fluid
) implements RecipeInput {
  @Override
  public ItemStack getItem(int index) {
    return items.get(index);
  }

  @Override
  public int size() {
    return items.size();
  }
}
