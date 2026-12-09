package com.superhero.superserummod.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.fluids.FluidStack;

public record CrystallizingInput(FluidStack fluid) implements RecipeInput {
  @Override
  public ItemStack getItem(int index) {
    return ItemStack.EMPTY;
  }

  @Override
  public int size() {
    return 0;
  }

  @Override
  public boolean isEmpty() {
    // the default checks item slots, and with 0 of them it would always say "empty"
    // and the recipe manager would never even look for a recipe
    return fluid.isEmpty();
  }
}
