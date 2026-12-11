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
import net.minecraft.world.level.Level;

/** base + container + modifier -> result, with a chance of the result coming out botched */
public record CentrifugingRecipe(
  Ingredient base,
  Ingredient container,
  Ingredient modifier,
  ItemStack result,
  float botchChance,
  int spinTime
) implements Recipe<CentrifugingInput> {
  @Override
  public boolean matches(CentrifugingInput input, Level level) {
    return (
      base.test(input.base()) &&
      container.test(input.container()) &&
      modifier.test(input.modifier())
    );
  }

  @Override
  public ItemStack assemble(
    CentrifugingInput input,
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
    return NonNullList.of(Ingredient.EMPTY, base, container, modifier);
  }

  @Override
  public boolean isSpecial() {
    return true;
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return ModRecipes.CENTRIFUGING_SERIALIZER.get();
  }

  @Override
  public RecipeType<?> getType() {
    return ModRecipes.CENTRIFUGING_TYPE.get();
  }

  public static final class Serializer
    implements RecipeSerializer<CentrifugingRecipe>
  {

    private static final MapCodec<CentrifugingRecipe> CODEC =
      RecordCodecBuilder.mapCodec(inst ->
        inst
          .group(
            Ingredient.CODEC_NONEMPTY.fieldOf("base").forGetter(
              CentrifugingRecipe::base
            ),
            Ingredient.CODEC_NONEMPTY.fieldOf("container").forGetter(
              CentrifugingRecipe::container
            ),
            Ingredient.CODEC_NONEMPTY.fieldOf("modifier").forGetter(
              CentrifugingRecipe::modifier
            ),
            ItemStack.CODEC.fieldOf("result").forGetter(
              CentrifugingRecipe::result
            ),
            Codec.floatRange(0f, 1f)
              .optionalFieldOf("botch_chance", 0.1f)
              .forGetter(CentrifugingRecipe::botchChance),
            Codec.INT.optionalFieldOf("spin_time", 300).forGetter(
              CentrifugingRecipe::spinTime
            )
          )
          .apply(inst, CentrifugingRecipe::new)
      );

    private static final StreamCodec<
      RegistryFriendlyByteBuf,
      CentrifugingRecipe
    > STREAM_CODEC = StreamCodec.composite(
      Ingredient.CONTENTS_STREAM_CODEC,
      CentrifugingRecipe::base,
      Ingredient.CONTENTS_STREAM_CODEC,
      CentrifugingRecipe::container,
      Ingredient.CONTENTS_STREAM_CODEC,
      CentrifugingRecipe::modifier,
      ItemStack.STREAM_CODEC,
      CentrifugingRecipe::result,
      ByteBufCodecs.FLOAT,
      CentrifugingRecipe::botchChance,
      ByteBufCodecs.VAR_INT,
      CentrifugingRecipe::spinTime,
      CentrifugingRecipe::new
    );

    @Override
    public MapCodec<CentrifugingRecipe> codec() {
      return CODEC;
    }

    @Override
    public StreamCodec<
      RegistryFriendlyByteBuf,
      CentrifugingRecipe
    > streamCodec() {
      return STREAM_CODEC;
    }
  }
}
