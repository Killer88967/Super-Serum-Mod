package com.superhero.superserummod.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.superhero.superserummod.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public record CrystallizingRecipe(
  SizedFluidIngredient fluid,
  ItemStack result,
  int crystallizeTime
) implements Recipe<CrystallizingInput> {
  @Override
  public boolean matches(CrystallizingInput input, Level level) {
    return fluid.test(input.fluid());
  }

  @Override
  public ItemStack assemble(
    CrystallizingInput input,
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
  public boolean isSpecial() {
    return true;
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return ModRecipes.CRYSTALLIZING_SERIALIZER.get();
  }

  @Override
  public RecipeType<?> getType() {
    return ModRecipes.CRYSTALLIZING_TYPE.get();
  }

  public static final class Serializer
    implements RecipeSerializer<CrystallizingRecipe>
  {

    private static final MapCodec<CrystallizingRecipe> CODEC =
      RecordCodecBuilder.mapCodec(inst ->
        inst
          .group(
            SizedFluidIngredient.FLAT_CODEC.fieldOf("fluid").forGetter(
              CrystallizingRecipe::fluid
            ),
            ItemStack.CODEC.fieldOf("result").forGetter(
              CrystallizingRecipe::result
            ),
            Codec.INT.optionalFieldOf("crystallize_time", 200).forGetter(
              CrystallizingRecipe::crystallizeTime
            )
          )
          .apply(inst, CrystallizingRecipe::new)
      );

    private static final StreamCodec<
      RegistryFriendlyByteBuf,
      CrystallizingRecipe
    > STREAM_CODEC = StreamCodec.composite(
      SizedFluidIngredient.STREAM_CODEC,
      CrystallizingRecipe::fluid,
      ItemStack.STREAM_CODEC,
      CrystallizingRecipe::result,
      ByteBufCodecs.VAR_INT,
      CrystallizingRecipe::crystallizeTime,
      CrystallizingRecipe::new
    );

    @Override
    public MapCodec<CrystallizingRecipe> codec() {
      return CODEC;
    }

    @Override
    public StreamCodec<
      RegistryFriendlyByteBuf,
      CrystallizingRecipe
    > streamCodec() {
      return STREAM_CODEC;
    }
  }
}
