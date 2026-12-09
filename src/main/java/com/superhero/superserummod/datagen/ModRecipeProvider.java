package com.superhero.superserummod.datagen;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.recipe.CrystallizingRecipe;
import com.superhero.superserummod.recipe.MixingRecipe;
import com.superhero.superserummod.recipe.PressingRecipe;
import com.superhero.superserummod.registry.ModBlocks;
import com.superhero.superserummod.registry.ModFluids;
import com.superhero.superserummod.registry.ModItems;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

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

    ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.HYDRAULIC_PRESS)
      .pattern("III")
      .pattern("IPI")
      .pattern("SFS")
      .define('I', Items.IRON_INGOT)
      .define('P', Items.PISTON)
      .define('S', Items.SMOOTH_STONE)
      .define('F', Items.FURNACE)
      .unlockedBy(getHasName(ModItems.RAW_SUPERIUM), has(ModItems.RAW_SUPERIUM))
      .save(output);

    ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MIXER)
      .pattern("I I")
      .pattern("ICI")
      .pattern("SFS")
      .define('I', Items.IRON_INGOT)
      .define('C', Items.CAULDRON)
      .define('S', Items.SMOOTH_STONE)
      .define('F', Items.FURNACE)
      .unlockedBy(
        getHasName(ModItems.SUPERIUM_POWDER),
        has(ModItems.SUPERIUM_POWDER)
      )
      .save(output);

    ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CRYSTALLIZER)
      .pattern("IGI")
      .pattern("GAG")
      .pattern("SFS")
      .define('I', Items.IRON_INGOT)
      .define('G', Items.GLASS)
      .define('A', Items.AMETHYST_BLOCK)
      .define('S', Items.SMOOTH_STONE)
      .define('F', Items.FURNACE)
      .unlockedBy(
        getHasName(ModItems.SUPERIUM_SOLUTION_BUCKET),
        has(ModItems.SUPERIUM_SOLUTION_BUCKET)
      )
      .save(output);

    ShapelessRecipeBuilder.shapeless(
      RecipeCategory.MISC,
      ModItems.SUPERIUM_CATALYST,
      2
    )
      .requires(Items.AMETHYST_SHARD)
      .requires(Items.REDSTONE, 2)
      .requires(Items.GLOWSTONE_DUST)
      .unlockedBy(
        getHasName(ModItems.SUPERIUM_POWDER),
        has(ModItems.SUPERIUM_POWDER)
      )
      .save(output);

    output.accept(
      ResourceLocation.fromNamespaceAndPath(
        SuperSerumMod.MODID,
        "pressing/superium_powder"
      ),
      new PressingRecipe(
        Ingredient.of(ModItems.RAW_SUPERIUM),
        new ItemStack(ModItems.SUPERIUM_POWDER.get(), 2),
        200
      ),
      null
    );

    output.accept(
      ResourceLocation.fromNamespaceAndPath(
        SuperSerumMod.MODID,
        "mixing/superium_solution"
      ),
      new MixingRecipe(
        List.of(
          SizedIngredient.of(ModItems.SUPERIUM_POWDER.get(), 2),
          SizedIngredient.of(ModItems.SUPERIUM_CATALYST.get(), 1)
        ),
        SizedFluidIngredient.of(Fluids.WATER, 250),
        new FluidStack(ModFluids.SUPERIUM_SOLUTION.get(), 250),
        200
      ),
      null
    );

    output.accept(
      ResourceLocation.fromNamespaceAndPath(
        SuperSerumMod.MODID,
        "crystallizing/refined_superium"
      ),
      new CrystallizingRecipe(
        SizedFluidIngredient.of(ModFluids.SUPERIUM_SOLUTION.get(), 250),
        new ItemStack(ModItems.REFINED_SUPERIUM.get()),
        200
      ),
      null
    );
  }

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
