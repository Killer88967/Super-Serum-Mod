package com.superhero.superserummod.test;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.block.entity.CrystallizerBlockEntity;
import com.superhero.superserummod.registry.ModBlocks;
import com.superhero.superserummod.registry.ModFluids;
import com.superhero.superserummod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

@GameTestHolder(SuperSerumMod.MODID)
@PrefixGameTestTemplate(false)
public final class CrystallizerTests {
  private static final BlockPos CRYSTALLIZER = new BlockPos(1, 1, 1);

  private CrystallizerTests() {}

  private static CrystallizerBlockEntity placeCrystallizer(
    GameTestHelper helper
  ) {
    helper.setBlock(
      CRYSTALLIZER,
      ModBlocks.CRYSTALLIZER.get().defaultBlockState()
    );
    return helper.getBlockEntity(CRYSTALLIZER);
  }

  @GameTest(template = "empty", timeoutTicks = 300)
  public static void crystallizesRefinedSuperium(GameTestHelper helper) {
    CrystallizerBlockEntity crystallizer = placeCrystallizer(helper);
    ItemStackHandler items = crystallizer.getItems();
    crystallizer
      .getSolutionTank()
      .fill(
        new FluidStack(ModFluids.SUPERIUM_SOLUTION.get(), 250),
        IFluidHandler.FluidAction.EXECUTE
      );
    items.setStackInSlot(
      CrystallizerBlockEntity.FUEL_SLOT,
      new ItemStack(Items.COAL)
    );

    helper.succeedWhen(() -> {
      ItemStack output = items.getStackInSlot(
        CrystallizerBlockEntity.OUTPUT_SLOT
      );
      helper.assertTrue(
        output.is(ModItems.REFINED_SUPERIUM.get()) && output.getCount() == 1,
        "Expected 1 refined superium, got " + output
      );
      helper.assertTrue(
        crystallizer.getSolutionTank().isEmpty(),
        "250 mB should be used up"
      );
    });
  }

  @GameTest(template = "empty")
  public static void emptiesSolutionBuckets(GameTestHelper helper) {
    CrystallizerBlockEntity crystallizer = placeCrystallizer(helper);
    crystallizer
      .getItems()
      .setStackInSlot(
        CrystallizerBlockEntity.BUCKET_SLOT,
        new ItemStack(ModItems.SUPERIUM_SOLUTION_BUCKET.get())
      );

    helper.succeedWhen(() -> {
      helper.assertTrue(
        crystallizer.getSolutionTank().getFluidAmount() == 1000,
        "Tank should hold 1000 mB, has " +
          crystallizer.getSolutionTank().getFluidAmount()
      );
      helper.assertTrue(
        crystallizer
          .getItems()
          .getStackInSlot(CrystallizerBlockEntity.BUCKET_SLOT)
          .is(Items.BUCKET),
        "Should leave an empty bucket"
      );
    });
  }

  @GameTest(template = "empty", timeoutTicks = 300)
  public static void needsSolution(GameTestHelper helper) {
    CrystallizerBlockEntity crystallizer = placeCrystallizer(helper);
    ItemStackHandler items = crystallizer.getItems();
    items.setStackInSlot(
      CrystallizerBlockEntity.FUEL_SLOT,
      new ItemStack(Items.COAL)
    );

    helper.runAtTickTime(250, () -> {
      helper.assertTrue(
        items.getStackInSlot(CrystallizerBlockEntity.OUTPUT_SLOT).isEmpty(),
        "Crystallized from nothing"
      );
      helper.assertTrue(
        items.getStackInSlot(CrystallizerBlockEntity.FUEL_SLOT).getCount() == 1,
        "Burned fuel with no solution"
      );
      helper.succeed();
    });
  }
}
