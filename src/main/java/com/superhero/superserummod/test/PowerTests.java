package com.superhero.superserummod.test;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.power.PlayerPowers;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.power.PowerActivation;
import com.superhero.superserummod.registry.ModAttachments;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(SuperSerumMod.MODID)
@PrefixGameTestTemplate(false)
public final class PowerTests {
  private PowerTests() {}

  @GameTest(template = "empty")
  public static void grantFillsSlotsInOrder(GameTestHelper helper) {
    PlayerPowers powers = new PlayerPowers();
    powers.grant(Power.FLIGHT);
    powers.grant(Power.SUPER_SPEED);
    powers.grant(Power.SUPER_JUMP);
    powers.grant(Power.LASER_EYES); // 4th: owned but no free slot

    helper.assertTrue(
      powers.slot(0).orElse(null) == Power.FLIGHT,
      "Slot 0 should be flight"
    );
    helper.assertTrue(
      powers.slot(1).orElse(null) == Power.SUPER_SPEED,
      "Slot 1 should be speed"
    );
    helper.assertTrue(
      powers.slot(2).orElse(null) == Power.SUPER_JUMP,
      "Slot 2 should be jump"
    );
    helper.assertTrue(
      powers.has(Power.LASER_EYES),
      "4th power should still be owned"
    );
    helper.assertTrue(
      !powers.grant(Power.FLIGHT),
      "Granting twice should do nothing"
    );
    helper.succeed();
  }

  @GameTest(template = "empty")
  public static void revokeClearsSlotAndActive(GameTestHelper helper) {
    PlayerPowers powers = new PlayerPowers();
    powers.grant(Power.FLIGHT);
    powers.setActive(Power.FLIGHT, true);
    powers.revoke(Power.FLIGHT);

    helper.assertTrue(!powers.has(Power.FLIGHT), "Should not own flight");
    helper.assertTrue(powers.slot(0).isEmpty(), "Slot should be empty");
    helper.assertTrue(!powers.isActive(Power.FLIGHT), "Flight should be off");

    powers.grant(Power.SUPER_SPEED);
    helper.assertTrue(
      powers.slot(0).orElse(null) == Power.SUPER_SPEED,
      "New power should take the freed slot"
    );
    helper.succeed();
  }

  @GameTest(template = "empty")
  public static void cannotActivateUnownedPower(GameTestHelper helper) {
    PlayerPowers powers = new PlayerPowers();
    powers.setActive(Power.LASER_EYES, true);
    helper.assertTrue(
      !powers.isActive(Power.LASER_EYES),
      "Unowned power switched on"
    );
    helper.succeed();
  }

  @GameTest(template = "empty")
  public static void savesAndLoads(GameTestHelper helper) {
    PlayerPowers original = new PlayerPowers();
    original.grant(Power.FLIGHT);
    original.grant(Power.SUPER_STRENGTH);
    original.setSlot(2, Power.FLIGHT); // move flight to the last slot
    original.setActive(Power.FLIGHT, true);

    Tag saved = PlayerPowers.CODEC.encodeStart(
      NbtOps.INSTANCE,
      original
    ).getOrThrow();
    PlayerPowers loaded = PlayerPowers.CODEC.parse(
      NbtOps.INSTANCE,
      saved
    ).getOrThrow();

    helper.assertTrue(
      loaded.has(Power.FLIGHT) && loaded.has(Power.SUPER_STRENGTH),
      "Owned powers lost"
    );
    helper.assertTrue(
      loaded.slot(0).isEmpty(),
      "Slot 0 should be empty after the move"
    );
    helper.assertTrue(
      loaded.slot(1).orElse(null) == Power.SUPER_STRENGTH,
      "Slot 1 should be strength"
    );
    helper.assertTrue(
      loaded.slot(2).orElse(null) == Power.FLIGHT,
      "Slot 2 should be flight"
    );
    helper.assertTrue(
      !loaded.isActive(Power.FLIGHT),
      "Active state should not be saved"
    );
    helper.succeed();
  }

  @GameTest(template = "empty")
  public static void flightAllowsFloatingAndCleansUp(GameTestHelper helper) {
    ServerPlayer player = helper.makeMockServerPlayerInLevel(); // deprecated: patch soon
    player.setGameMode(GameType.SURVIVAL);
    player.getData(ModAttachments.POWERS).grant(Power.FLIGHT);

    PowerActivation.setActive(player, Power.FLIGHT, true);
    helper.assertTrue(
      player.getAbilities().mayfly, // deprecated: patch soon
      "Flight should allow floating"
    );

    PowerActivation.setActive(player, Power.FLIGHT, false);
    helper.assertTrue(
      !player.getAbilities().mayfly, // deprecated: patch soon
      "Turning flight off should remove it in survival"
    );
    helper.assertTrue(
      !player.getAbilities().flying,
      "Should not be left in vanilla flight"
    );
    helper.succeed();
  }
}
