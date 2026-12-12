package com.superhero.superserummod.test;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.item.SerumItem;
import com.superhero.superserummod.power.PlayerPowers;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.power.SerumEffects;
import com.superhero.superserummod.registry.ModAttachments;
import com.superhero.superserummod.registry.ModItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(SuperSerumMod.MODID)
@PrefixGameTestTemplate(false)
@SuppressWarnings("removal")
public final class SerumTests {
  private SerumTests() {}

  private static ServerPlayer survivalPlayer(GameTestHelper helper) {
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    player.setGameMode(GameType.SURVIVAL);
    return player;
  }

  @GameTest(template = "empty")
  public static void serumGrantsPower(GameTestHelper helper) {
    ServerPlayer player = survivalPlayer(helper);
    SerumEffects.Result result = SerumEffects.inject(
      player,
      SerumItem.create(Power.FLIGHT)
    );

    helper.assertTrue(
      result == SerumEffects.Result.GAINED,
      "Expected GAINED, got " + result
    );
    helper.assertTrue(
      player.getData(ModAttachments.POWERS).has(Power.FLIGHT),
      "Should own flight"
    );
    helper.succeed();
  }

  @GameTest(template = "empty")
  public static void sameSerumTwiceIsNotUsedUp(GameTestHelper helper) {
    ServerPlayer player = survivalPlayer(helper);
    SerumEffects.inject(player, SerumItem.create(Power.FLIGHT));
    SerumEffects.Result result = SerumEffects.inject(
      player,
      SerumItem.create(Power.FLIGHT)
    );

    helper.assertTrue(
      result == SerumEffects.Result.ALREADY_HAVE,
      "Expected ALREADY_HAVE, got " + result
    );
    helper.assertTrue(!result.consumed(), "Serum should not be used up");
    helper.succeed();
  }

  @GameTest(template = "empty")
  public static void botchedSerumGivesDebuffsNotPower(GameTestHelper helper) {
    ServerPlayer player = survivalPlayer(helper);
    SerumEffects.Result result = SerumEffects.inject(
      player,
      SerumItem.create(Power.SUPER_SPEED, true)
    );

    helper.assertTrue(
      result == SerumEffects.Result.BOTCHED,
      "Expected BOTCHED, got " + result
    );
    helper.assertTrue(
      !player.getData(ModAttachments.POWERS).has(Power.SUPER_SPEED),
      "Botched serum gave a power"
    );
    helper.assertTrue(
      !player.getActiveEffects().isEmpty(),
      "Botched serum should apply effects"
    );
    helper.succeed();
  }

  @GameTest(template = "empty")
  public static void fourthPowerOverloads(GameTestHelper helper) {
    ServerPlayer player = survivalPlayer(helper);
    PlayerPowers powers = player.getData(ModAttachments.POWERS);
    powers.grant(Power.FLIGHT);
    powers.grant(Power.SUPER_SPEED);
    powers.grant(Power.SUPER_JUMP);

    SerumEffects.Result result = SerumEffects.inject(
      player,
      SerumItem.create(Power.LASER_EYES)
    );

    helper.assertTrue(
      result == SerumEffects.Result.OVERLOAD,
      "Expected OVERLOAD, got " + result
    );
    helper.assertTrue(
      !powers.has(Power.LASER_EYES),
      "4th power should not be granted"
    );
    helper.assertTrue(
      !player.getActiveEffects().isEmpty(),
      "Overload should apply effects"
    );
    helper.succeed();
  }

  @GameTest(template = "empty")
  public static void neutralizerRemovesEverything(GameTestHelper helper) {
    ServerPlayer player = survivalPlayer(helper);
    PlayerPowers powers = player.getData(ModAttachments.POWERS);
    powers.grant(Power.FLIGHT);
    SerumEffects.inject(player, SerumItem.create(Power.SUPER_JUMP, true)); // add some debuffs

    SerumEffects.Result result = SerumEffects.inject(
      player,
      new ItemStack(ModItems.NEUTRALIZER_SERUM.get())
    );

    helper.assertTrue(
      result == SerumEffects.Result.NEUTRALIZED,
      "Expected NEUTRALIZED, got " + result
    );
    helper.assertTrue(powers.owned().isEmpty(), "All powers should be gone");
    helper.assertTrue(
      player.getActiveEffects().isEmpty(),
      "Debuffs should be cleared"
    );
    helper.succeed();
  }
}
