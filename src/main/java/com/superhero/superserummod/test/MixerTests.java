package com.superhero.superserummod.test;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.block.entity.MixerBlockEntity;
import com.superhero.superserummod.registry.ModBlocks;
import com.superhero.superserummod.registry.ModFluids;
import com.superhero.superserummod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

@GameTestHolder(SuperSerumMod.MODID)
@PrefixGameTestTemplate(false)
public final class MixerTests {
  private static final BlockPos MIXER = new BlockPos(1, 1, 1);

  private MixerTests() {}

  private static MixerBlockEntity placeMixer(GameTestHelper helper) {
    helper.setBlock(MIXER, ModBlocks.MIXER.get().defaultBlockState());
    return helper.getBlockEntity(MIXER);
  }

  private static void fillWater(MixerBlockEntity mixer, int amount) {
    mixer
      .getWaterTank()
      .fill(
        new FluidStack(Fluids.WATER, amount),
        IFluidHandler.FluidAction.EXECUTE
      );
  }

  @GameTest(template = "empty", timeoutTicks = 300)
  public static void mixesSuperiumSolution(GameTestHelper helper) {
    MixerBlockEntity mixer = placeMixer(helper);
    ItemStackHandler items = mixer.getItems();
    items.setStackInSlot(0, new ItemStack(ModItems.SUPERIUM_POWDER.get(), 2));
    items.setStackInSlot(1, new ItemStack(ModItems.SUPERIUM_CATALYST.get()));
    items.setStackInSlot(MixerBlockEntity.FUEL_SLOT, new ItemStack(Items.COAL));
    items.setStackInSlot(
      MixerBlockEntity.WATER_SLOT,
      new ItemStack(Items.WATER_BUCKET)
    );

    helper.succeedWhen(() -> {
      helper.assertTrue(
        mixer.getSolutionTank().getFluidAmount() == 250,
        "Expected 250 mB solution, got " +
          mixer.getSolutionTank().getFluidAmount()
      );
      helper.assertTrue(
        mixer.getWaterTank().getFluidAmount() == 750,
        "Expected 750 mB water left, got " +
          mixer.getWaterTank().getFluidAmount()
      );
      helper.assertTrue(
        items.getStackInSlot(0).isEmpty() && items.getStackInSlot(1).isEmpty(),
        "Ingredients should be used up"
      );
      helper.assertTrue(
        items.getStackInSlot(MixerBlockEntity.WATER_SLOT).is(Items.BUCKET),
        "Water bucket should be emptied"
      );
    });
  }

  @GameTest(template = "empty", timeoutTicks = 300)
  public static void ingredientOrderDoesNotMatter(GameTestHelper helper) {
    MixerBlockEntity mixer = placeMixer(helper);
    ItemStackHandler items = mixer.getItems();
    items.setStackInSlot(0, new ItemStack(ModItems.SUPERIUM_CATALYST.get()));
    items.setStackInSlot(2, new ItemStack(ModItems.SUPERIUM_POWDER.get(), 2));
    items.setStackInSlot(MixerBlockEntity.FUEL_SLOT, new ItemStack(Items.COAL));
    fillWater(mixer, 1000);

    helper.succeedWhen(() ->
      helper.assertTrue(
        mixer.getSolutionTank().getFluidAmount() == 250,
        "Should mix in any slot order"
      )
    );
  }

  @GameTest(template = "empty", timeoutTicks = 300)
  public static void needsWater(GameTestHelper helper) {
    MixerBlockEntity mixer = placeMixer(helper);
    ItemStackHandler items = mixer.getItems();
    items.setStackInSlot(0, new ItemStack(ModItems.SUPERIUM_POWDER.get(), 2));
    items.setStackInSlot(1, new ItemStack(ModItems.SUPERIUM_CATALYST.get()));
    items.setStackInSlot(MixerBlockEntity.FUEL_SLOT, new ItemStack(Items.COAL));

    helper.runAtTickTime(250, () -> {
      helper.assertTrue(
        mixer.getSolutionTank().isEmpty(),
        "Mixed without water"
      );
      helper.assertTrue(
        items.getStackInSlot(MixerBlockEntity.FUEL_SLOT).getCount() == 1,
        "Burned fuel without water"
      );
      helper.succeed();
    });
  }

  @GameTest(template = "empty", timeoutTicks = 300)
  public static void needsEnoughPowder(GameTestHelper helper) {
    MixerBlockEntity mixer = placeMixer(helper);
    ItemStackHandler items = mixer.getItems();
    items.setStackInSlot(0, new ItemStack(ModItems.SUPERIUM_POWDER.get(), 1));
    items.setStackInSlot(1, new ItemStack(ModItems.SUPERIUM_CATALYST.get()));
    items.setStackInSlot(MixerBlockEntity.FUEL_SLOT, new ItemStack(Items.COAL));
    fillWater(mixer, 1000);

    helper.runAtTickTime(250, () -> {
      helper.assertTrue(
        mixer.getSolutionTank().isEmpty(),
        "Mixed with only 1 powder"
      );
      helper.succeed();
    });
  }

  @GameTest(template = "empty")
  public static void fillsBucketsWithSolution(GameTestHelper helper) {
    MixerBlockEntity mixer = placeMixer(helper);
    mixer
      .getSolutionTank()
      .fill(
        new FluidStack(ModFluids.SUPERIUM_SOLUTION.get(), 1000),
        IFluidHandler.FluidAction.EXECUTE
      );
    mixer
      .getItems()
      .setStackInSlot(
        MixerBlockEntity.BUCKET_IN_SLOT,
        new ItemStack(Items.BUCKET)
      );

    helper.succeedWhen(() -> {
      helper.assertTrue(
        mixer
          .getItems()
          .getStackInSlot(MixerBlockEntity.BUCKET_OUT_SLOT)
          .is(ModItems.SUPERIUM_SOLUTION_BUCKET.get()),
        "Should output a solution bucket"
      );
      helper.assertTrue(
        mixer.getSolutionTank().isEmpty(),
        "Tank should be drained by 1000 mB"
      );
    });
  }
}
