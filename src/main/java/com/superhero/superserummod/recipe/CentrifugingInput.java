package com.superhero.superserummod.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record CentrifugingInput(
  ItemStack base,
  ItemStack container,
  ItemStack modifier
) implements RecipeInput {
  @Override
  public ItemStack getItem(int index) {
    return switch (index) {
      case 0 -> base;
      case 1 -> container;
      case 2 -> modifier;
      default -> ItemStack.EMPTY;
    };
  }

  @Override
  public int size() {
    return 3;
  }
}
