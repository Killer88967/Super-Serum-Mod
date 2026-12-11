package com.superhero.superserummod.registry;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.recipe.CentrifugingRecipe;
import com.superhero.superserummod.recipe.CrystallizingRecipe;
import com.superhero.superserummod.recipe.MixingRecipe;
import com.superhero.superserummod.recipe.PressingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
  public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
    DeferredRegister.create(Registries.RECIPE_SERIALIZER, SuperSerumMod.MODID);
  public static final DeferredRegister<RecipeType<?>> TYPES =
    DeferredRegister.create(Registries.RECIPE_TYPE, SuperSerumMod.MODID);

  public static final DeferredHolder<
    RecipeSerializer<?>,
    PressingRecipe.Serializer
  > PRESSING_SERIALIZER = SERIALIZERS.register(
    "pressing",
    PressingRecipe.Serializer::new
  );

  public static final DeferredHolder<
    RecipeType<?>,
    RecipeType<PressingRecipe>
  > PRESSING_TYPE = TYPES.register("pressing", () ->
    new RecipeType<PressingRecipe>() {
      @Override
      public String toString() {
        return SuperSerumMod.MODID + ":pressing";
      }
    }
  );

  public static final DeferredHolder<
    RecipeSerializer<?>,
    MixingRecipe.Serializer
  > MIXING_SERIALIZER = SERIALIZERS.register(
    "mixing",
    MixingRecipe.Serializer::new
  );

  public static final DeferredHolder<
    RecipeType<?>,
    RecipeType<MixingRecipe>
  > MIXING_TYPE = TYPES.register("mixing", () ->
    new RecipeType<MixingRecipe>() {
      @Override
      public String toString() {
        return SuperSerumMod.MODID + ":mixing";
      }
    }
  );

  public static final DeferredHolder<
    RecipeSerializer<?>,
    CrystallizingRecipe.Serializer
  > CRYSTALLIZING_SERIALIZER = SERIALIZERS.register(
    "crystallizing",
    CrystallizingRecipe.Serializer::new
  );

  public static final DeferredHolder<
    RecipeType<?>,
    RecipeType<CrystallizingRecipe>
  > CRYSTALLIZING_TYPE = TYPES.register("crystallizing", () ->
    new RecipeType<CrystallizingRecipe>() {
      @Override
      public String toString() {
        return SuperSerumMod.MODID + ":crystallizing";
      }
    }
  );

  public static final DeferredHolder<
    RecipeSerializer<?>,
    CentrifugingRecipe.Serializer
  > CENTRIFUGING_SERIALIZER = SERIALIZERS.register(
    "centrifuging",
    CentrifugingRecipe.Serializer::new
  );

  public static final DeferredHolder<
    RecipeType<?>,
    RecipeType<CentrifugingRecipe>
  > CENTRIFUGING_TYPE = TYPES.register("centrifuging", () ->
    new RecipeType<CentrifugingRecipe>() {
      @Override
      public String toString() {
        return SuperSerumMod.MODID + ":centrifuging";
      }
    }
  );

  private ModRecipes() {}

  public static void register(IEventBus bus) {
    SERIALIZERS.register(bus);
    TYPES.register(bus);
  }
}
