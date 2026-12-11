package com.superhero.superserummod.test;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.block.entity.CentrifugeBlockEntity;
import com.superhero.superserummod.component.SerumContents;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.registry.ModBlocks;
import com.superhero.superserummod.registry.ModDataComponents;
import com.superhero.superserummod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

@GameTestHolder(SuperSerumMod.MODID)
@PrefixGameTestTemplate(false)
public final class CentrifugeTests {
  private static final BlockPos CENTRIFUGE = new BlockPos(1, 1, 1);

  private CentrifugeTests() {}

  private static ItemStackHandler setup(
    GameTestHelper helper,
    ItemStack modifier
  ) {
    helper.setBlock(CENTRIFUGE, ModBlocks.CENTRIFUGE.get().defaultBlockState());
    CentrifugeBlockEntity centrifuge = helper.getBlockEntity(CENTRIFUGE);
    ItemStackHandler items = centrifuge.getItems();
    items.setStackInSlot(
      CentrifugeBlockEntity.BASE_SLOT,
      new ItemStack(ModItems.REFINED_SUPERIUM.get())
    );
    items.setStackInSlot(
      CentrifugeBlockEntity.CONTAINER_SLOT,
      new ItemStack(ModItems.GLASS_VIAL.get())
    );
    items.setStackInSlot(CentrifugeBlockEntity.MODIFIER_SLOT, modifier);
    items.setStackInSlot(
      CentrifugeBlockEntity.FUEL_SLOT,
      new ItemStack(Items.COAL)
    );
    return items;
  }

  @GameTest(template = "empty", timeoutTicks = 400)
  public static void spinsSpeedSerum(GameTestHelper helper) {
    ItemStackHandler items = setup(helper, new ItemStack(Items.SUGAR));

    helper.succeedWhen(() -> {
      ItemStack output = items.getStackInSlot(
        CentrifugeBlockEntity.OUTPUT_SLOT
      );
      SerumContents contents = output.get(ModDataComponents.SERUM.get());
      helper.assertTrue(
        contents != null && contents.power() == Power.SUPER_SPEED,
        "Expected a Super Speed serum, got " + output
      );
      helper.assertTrue(
        items.getStackInSlot(CentrifugeBlockEntity.BASE_SLOT).isEmpty(),
        "Superium should be used"
      );
      helper.assertTrue(
        items.getStackInSlot(CentrifugeBlockEntity.CONTAINER_SLOT).isEmpty(),
        "Vial should be used"
      );
      helper.assertTrue(
        items.getStackInSlot(CentrifugeBlockEntity.MODIFIER_SLOT).isEmpty(),
        "Sugar should be used"
      );
    });
  }

  @GameTest(template = "empty", timeoutTicks = 400)
  public static void neutralizerReturnsBucket(GameTestHelper helper) {
    ItemStackHandler items = setup(helper, new ItemStack(Items.MILK_BUCKET));

    helper.succeedWhen(() -> {
      helper.assertTrue(
        items
          .getStackInSlot(CentrifugeBlockEntity.OUTPUT_SLOT)
          .is(ModItems.NEUTRALIZER_SERUM.get()),
        "Expected a Neutralizer serum"
      );
      helper.assertTrue(
        items
          .getStackInSlot(CentrifugeBlockEntity.MODIFIER_SLOT)
          .is(Items.BUCKET),
        "Milk bucket should leave an empty bucket"
      );
    });
  }

  @GameTest(template = "empty", timeoutTicks = 400)
  public static void wrongModifierDoesNothing(GameTestHelper helper) {
    ItemStackHandler items = setup(helper, new ItemStack(Items.DIRT));

    helper.runAtTickTime(350, () -> {
      helper.assertTrue(
        items.getStackInSlot(CentrifugeBlockEntity.OUTPUT_SLOT).isEmpty(),
        "Made a serum from dirt"
      );
      helper.assertTrue(
        items.getStackInSlot(CentrifugeBlockEntity.FUEL_SLOT).getCount() == 1,
        "Burned fuel for nothing"
      );
      helper.succeed();
    });
  }

  @GameTest(template = "empty", timeoutTicks = 400)
  public static void needsAVial(GameTestHelper helper) {
    ItemStackHandler items = setup(helper, new ItemStack(Items.SUGAR));
    items.setStackInSlot(CentrifugeBlockEntity.CONTAINER_SLOT, ItemStack.EMPTY);

    helper.runAtTickTime(350, () -> {
      helper.assertTrue(
        items.getStackInSlot(CentrifugeBlockEntity.OUTPUT_SLOT).isEmpty(),
        "Made a serum without a vial"
      );
      helper.succeed();
    });
  }
}
