package com.superhero.superserummod.datagen;

import com.superhero.superserummod.SuperSerumMod;
// import com.superhero.superserummod.registry.ModBlocks;
// import com.superhero.superserummod.registry.ModItems;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public class ModRecipeProvider extends RecipeProvider {

  public ModRecipeProvider(
    PackOutput output,
    CompletableFuture<HolderLookup.Provider> registries
  ) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput output) {
    // cook(output, ModItems.RAW_SUPERIUM, ModItems.SUPERIUM_INGOT);
    // cook(output, ModBlocks.SUPERIUM_ORE, ModItems.SUPERIUM_INGOT);
    // cook(output, ModBlocks.DEEPSLATE_SUPERIUM_ORE, ModItems.SUPERIUM_INGOT);
  } // Add a new method of recipes

  /**
   * @deprecated This method is currently unused but may be reintroduced
   *             for future recipe generation.
   */
  @Deprecated(since = "0.1.0", forRemoval = false)
  @SuppressWarnings("unused")
  private static void cook(
    RecipeOutput output,
    ItemLike input,
    ItemLike result
  ) {
    String name =
      SuperSerumMod.MODID +
      ":" +
      getItemName(result) +
      "_from_" +
      getItemName(input);

    SimpleCookingRecipeBuilder.smelting(
      Ingredient.of(input),
      RecipeCategory.MISC,
      result,
      1.0f,
      200
    )
      .unlockedBy(getHasName(input), has(input))
      .save(output, name + "_smelting");

    SimpleCookingRecipeBuilder.blasting(
      Ingredient.of(input),
      RecipeCategory.MISC,
      result,
      1.0f,
      100
    )
      .unlockedBy(getHasName(input), has(input))
      .save(output, name + "_blasting");
  }
}
