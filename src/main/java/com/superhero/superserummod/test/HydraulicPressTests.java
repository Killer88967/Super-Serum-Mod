package com.superhero.superserummod.test;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.block.HydraulicPressBlock;
import com.superhero.superserummod.block.entity.HydraulicPressBlockEntity;
import com.superhero.superserummod.registry.ModBlocks;
import com.superhero.superserummod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

@GameTestHolder(SuperSerumMod.MODID)
@PrefixGameTestTemplate(false)
public final class HydraulicPressTests {
  private static final BlockPos PRESS = new BlockPos(1, 1, 1);

  private HydraulicPressTests() {}

  private static HydraulicPressBlockEntity placePress(GameTestHelper helper) {
    helper.setBlock(PRESS, ModBlocks.HYDRAULIC_PRESS.get().defaultBlockState());
    return helper.getBlockEntity(PRESS);
  }

  @GameTest(template = "empty", timeoutTicks = 300)
  public static void pressesRawSuperiumIntoPowder(GameTestHelper helper) {
    ItemStackHandler items = placePress(helper).getItems();
    items.setStackInSlot(
      HydraulicPressBlockEntity.INPUT_SLOT,
      new ItemStack(ModItems.RAW_SUPERIUM.get())
    );
    items.setStackInSlot(
      HydraulicPressBlockEntity.FUEL_SLOT,
      new ItemStack(Items.COAL)
    );

    helper.succeedWhen(() -> {
      ItemStack output = items.getStackInSlot(
        HydraulicPressBlockEntity.OUTPUT_SLOT
      );
      helper.assertTrue(
        output.is(ModItems.SUPERIUM_POWDER.get()) && output.getCount() == 2,
        "Expected 2 superium powder, got " + output
      );
      helper.assertTrue(
        items.getStackInSlot(HydraulicPressBlockEntity.INPUT_SLOT).isEmpty(),
        "Input should be used up"
      );
    });
  }

  @GameTest(template = "empty")
  public static void burnsFuelAndLights(GameTestHelper helper) {
    ItemStackHandler items = placePress(helper).getItems();
    items.setStackInSlot(
      HydraulicPressBlockEntity.INPUT_SLOT,
      new ItemStack(ModItems.RAW_SUPERIUM.get())
    );
    items.setStackInSlot(
      HydraulicPressBlockEntity.FUEL_SLOT,
      new ItemStack(Items.COAL)
    );

    helper.succeedWhen(() -> {
      helper.assertTrue(
        items.getStackInSlot(HydraulicPressBlockEntity.FUEL_SLOT).isEmpty(),
        "Coal should be consumed"
      );
      helper.assertTrue(
        helper.getBlockState(PRESS).getValue(HydraulicPressBlock.LIT),
        "Press should be lit"
      );
      helper.assertTrue(
        helper.getBlockState(PRESS).getValue(HydraulicPressBlock.PRESSING),
        "Press should be pressing"
      );
    });
  }

  @GameTest(template = "empty", timeoutTicks = 300)
  public static void doesNothingWithoutFuel(GameTestHelper helper) {
    ItemStackHandler items = placePress(helper).getItems();
    items.setStackInSlot(
      HydraulicPressBlockEntity.INPUT_SLOT,
      new ItemStack(ModItems.RAW_SUPERIUM.get())
    );

    helper.runAtTickTime(250, () -> {
      helper.assertTrue(
        items.getStackInSlot(HydraulicPressBlockEntity.OUTPUT_SLOT).isEmpty(),
        "Pressed without fuel"
      );
      helper.assertTrue(
        !helper.getBlockState(PRESS).getValue(HydraulicPressBlock.LIT),
        "Lit without fuel"
      );
      helper.succeed();
    });
  }

  @GameTest(template = "empty")
  public static void doesNotBurnFuelWithoutInput(GameTestHelper helper) {
    ItemStackHandler items = placePress(helper).getItems();
    items.setStackInSlot(
      HydraulicPressBlockEntity.FUEL_SLOT,
      new ItemStack(Items.COAL)
    );

    helper.runAtTickTime(40, () -> {
      helper.assertTrue(
        items.getStackInSlot(HydraulicPressBlockEntity.FUEL_SLOT).getCount() ==
          1,
        "Wasted fuel with nothing to press"
      );
      helper.succeed();
    });
  }

  @GameTest(template = "empty", timeoutTicks = 400)
  public static void worksWithHoppers(GameTestHelper helper) {
    placePress(helper);

    BlockPos top = PRESS.above(); // feeds input
    BlockPos side = PRESS.west(); // feeds fuel
    BlockPos bottom = PRESS.below(); // pulls output

    helper.setBlock(
      top,
      Blocks.HOPPER.defaultBlockState().setValue(
        HopperBlock.FACING,
        Direction.DOWN
      )
    );
    helper.setBlock(
      side,
      Blocks.HOPPER.defaultBlockState().setValue(
        HopperBlock.FACING,
        Direction.EAST
      )
    );
    helper.setBlock(
      bottom,
      Blocks.HOPPER.defaultBlockState().setValue(
        HopperBlock.FACING,
        Direction.DOWN
      )
    );

    HopperBlockEntity topHopper = helper.getBlockEntity(top);
    HopperBlockEntity sideHopper = helper.getBlockEntity(side);
    topHopper.setItem(0, new ItemStack(ModItems.RAW_SUPERIUM.get()));
    sideHopper.setItem(0, new ItemStack(Items.COAL));

    helper.succeedWhen(() -> {
      HopperBlockEntity bottomHopper = helper.getBlockEntity(bottom);
      int powder = 0;
      for (int i = 0; i < bottomHopper.getContainerSize(); i++) {
        ItemStack stack = bottomHopper.getItem(i);
        if (stack.is(ModItems.SUPERIUM_POWDER.get())) {
          powder += stack.getCount();
        }
      }
      helper.assertTrue(
        powder == 2,
        "Bottom hopper should hold 2 powder, has " + powder
      );
    });
  }
}
