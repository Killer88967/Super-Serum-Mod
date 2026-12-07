package com.superhero.superserummod.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.superhero.superserummod.registry.ModRecipes;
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
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public record PressingRecipe(
  Ingredient ingredient,
  ItemStack result,
  int pressTime
) implements Recipe<SingleRecipeInput> {
  @Override
  public boolean matches(SingleRecipeInput input, Level level) {
    return ingredient.test(input.item());
  }

  @Override
  public ItemStack assemble(
    SingleRecipeInput input,
    HolderLookup.Provider registries
  ) {
    return result.copy();
  }

  @Override
  public boolean canCraftInDimensions(int width, int height) {
    return true;
  }

  @Override
  public ItemStack getResultItem(HolderLookup.Provider registries) {
    return result;
  }

  @Override
  public NonNullList<Ingredient> getIngredients() {
    return NonNullList.of(Ingredient.EMPTY, ingredient);
  }

  @Override
  public boolean isSpecial() {
    return true; // keeps it out of the vanilla recipe book
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return ModRecipes.PRESSING_SERIALIZER.get();
  }

  @Override
  public RecipeType<?> getType() {
    return ModRecipes.PRESSING_TYPE.get();
  }

  public static final class Serializer
    implements RecipeSerializer<PressingRecipe>
  {

    private static final MapCodec<PressingRecipe> CODEC =
      RecordCodecBuilder.mapCodec(inst ->
        inst
          .group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(
              PressingRecipe::ingredient
            ),
            ItemStack.CODEC.fieldOf("result").forGetter(PressingRecipe::result),
            Codec.INT.optionalFieldOf("press_time", 200).forGetter(
              PressingRecipe::pressTime
            )
          )
          .apply(inst, PressingRecipe::new)
      );

    private static final StreamCodec<
      RegistryFriendlyByteBuf,
      PressingRecipe
    > STREAM_CODEC = StreamCodec.composite(
      Ingredient.CONTENTS_STREAM_CODEC,
      PressingRecipe::ingredient,
      ItemStack.STREAM_CODEC,
      PressingRecipe::result,
      ByteBufCodecs.VAR_INT,
      PressingRecipe::pressTime,
      PressingRecipe::new
    );

    @Override
    public MapCodec<PressingRecipe> codec() {
      return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, PressingRecipe> streamCodec() {
      return STREAM_CODEC;
    }
  }
}
