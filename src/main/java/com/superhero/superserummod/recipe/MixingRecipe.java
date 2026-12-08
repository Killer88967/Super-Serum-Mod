package com.superhero.superserummod.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.superhero.superserummod.registry.ModRecipes;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public record MixingRecipe(
  List<SizedIngredient> ingredients,
  SizedFluidIngredient fluid,
  FluidStack result,
  int mixTime
) implements Recipe<MixingInput> {
  @Override
  public boolean matches(MixingInput input, Level level) {
    return fluid.test(input.fluid()) && findSlots(input.items()) != null;
  }

  /**
   * For each ingredient, the input slot that satisfies it (each slot used once), or null if it doesn't fit
   */
  public int[] findSlots(List<ItemStack> stacks) {
    int[] assignment = new int[ingredients.size()];
    return assign(stacks, 0, new boolean[stacks.size()], assignment)
      ? assignment
      : null;
  }

  private boolean assign(
    List<ItemStack> stacks,
    int index,
    boolean[] used,
    int[] assignment
  ) {
    if (index == ingredients.size()) {
      return true;
    }
    for (int slot = 0; slot < stacks.size(); slot++) {
      if (!used[slot] && ingredients.get(index).test(stacks.get(slot))) {
        used[slot] = true;
        assignment[index] = slot;
        if (assign(stacks, index + 1, used, assignment)) {
          return true;
        }
        used[slot] = false;
      }
    }
    return false;
  }

  @Override
  public ItemStack assemble(
    MixingInput input,
    HolderLookup.Provider registries
  ) {
    return ItemStack.EMPTY; // output is a fluid
  }

  @Override
  public boolean canCraftInDimensions(int width, int height) {
    return true;
  }

  @Override
  public ItemStack getResultItem(HolderLookup.Provider registries) {
    return ItemStack.EMPTY;
  }

  @Override
  public NonNullList<Ingredient> getIngredients() {
    NonNullList<Ingredient> list = NonNullList.create();
    ingredients.forEach(sized -> list.add(sized.ingredient()));
    return list;
  }

  @Override
  public boolean isSpecial() {
    return true;
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return ModRecipes.MIXING_SERIALIZER.get();
  }

  @Override
  public RecipeType<?> getType() {
    return ModRecipes.MIXING_TYPE.get();
  }

  public static final class Serializer
    implements RecipeSerializer<MixingRecipe>
  {

    private static final MapCodec<MixingRecipe> CODEC =
      RecordCodecBuilder.mapCodec(inst ->
        inst
          .group(
            SizedIngredient.FLAT_CODEC.listOf(1, 3)
              .fieldOf("ingredients")
              .forGetter(MixingRecipe::ingredients),
            SizedFluidIngredient.FLAT_CODEC.fieldOf("fluid").forGetter(
              MixingRecipe::fluid
            ),
            FluidStack.CODEC.fieldOf("result").forGetter(MixingRecipe::result),
            Codec.INT.optionalFieldOf("mix_time", 200).forGetter(
              MixingRecipe::mixTime
            )
          )
          .apply(inst, MixingRecipe::new)
      );

    private static final StreamCodec<
      RegistryFriendlyByteBuf,
      MixingRecipe
    > STREAM_CODEC = StreamCodec.composite(
      SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list(3)),
      MixingRecipe::ingredients,
      SizedFluidIngredient.STREAM_CODEC,
      MixingRecipe::fluid,
      FluidStack.STREAM_CODEC,
      MixingRecipe::result,
      ByteBufCodecs.VAR_INT,
      MixingRecipe::mixTime,
      MixingRecipe::new
    );

    @Override
    public MapCodec<MixingRecipe> codec() {
      return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, MixingRecipe> streamCodec() {
      return STREAM_CODEC;
    }
  }
}
