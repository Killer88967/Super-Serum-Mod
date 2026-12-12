package com.superhero.superserummod.power.behavior;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.network.ModNetworking;
import com.superhero.superserummod.power.PlayerPowers;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.power.PowerBehavior;
import com.superhero.superserummod.power.SpeedAbilities;
import com.superhero.superserummod.power.SpeedPassives;
import com.superhero.superserummod.registry.ModAttachments;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Super Speed: level-based movement speed (2x-20x) and running straight up full blocks */
public final class SpeedBehavior implements PowerBehavior {
  // speed multiplier at each level, 1-10
  public static final double[] MULTIPLIERS = {
    2,
    3,
    4,
    5,
    6,
    8,
    10,
    13,
    16,
    20,
  };
  public static final double STEP_BONUS = 0.65; // 0.6 -> 1.25

  private static final ResourceLocation SPEED_ID =
    ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, "super_speed");
  private static final ResourceLocation STEP_ID =
    ResourceLocation.fromNamespaceAndPath(
      SuperSerumMod.MODID,
      "super_speed_step"
    );

  @Override
  public void onActivate(ServerPlayer player) {
    applySpeed(player);
    addModifier(
      player,
      Attributes.STEP_HEIGHT,
      STEP_ID,
      STEP_BONUS,
      AttributeModifier.Operation.ADD_VALUE
    );

    player
      .level()
      .playSound(
        null,
        player.getX(),
        player.getY(),
        player.getZ(),
        SoundEvents.WIND_CHARGE_BURST,
        SoundSource.PLAYERS,
        0.6f,
        1.6f
      );
  }

  @Override
  public void onDeactivate(ServerPlayer player) {
    SpeedAbilities.deactivateAll(player);
    removeModifier(player, Attributes.MOVEMENT_SPEED, SPEED_ID);
    removeModifier(player, Attributes.STEP_HEIGHT, STEP_ID);
  }

  @Override
  public void tickServer(ServerPlayer player) {
    SpeedPassives.ram(player);
  }

  private static void addModifier(
    ServerPlayer player,
    Holder<Attribute> attribute,
    ResourceLocation id,
    double amount,
    AttributeModifier.Operation operation
  ) {
    AttributeInstance instance = player.getAttribute(attribute);
    if (instance != null && !instance.hasModifier(id)) {
      instance.addTransientModifier(
        new AttributeModifier(id, amount, operation)
      );
    }
  }

  private static void removeModifier(
    ServerPlayer player,
    Holder<Attribute> attribute,
    ResourceLocation id
  ) {
    AttributeInstance instance = player.getAttribute(attribute);
    if (instance != null) {
      instance.removeModifier(id);
    }
  }

  /** Sets the speed modifier for the player's current level (replaces the old one) */
  private static void applySpeed(ServerPlayer player) {
    AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
    if (speed != null) {
      int level = player.getData(ModAttachments.POWERS).speedLevel();
      speed.addOrUpdateTransientModifier(
        new AttributeModifier(
          SPEED_ID,
          MULTIPLIERS[level - 1] - 1,
          AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        )
      );
    }
  }

  public static void changeLevel(ServerPlayer player, int change) {
    PlayerPowers powers = player.getData(ModAttachments.POWERS);
    if (!powers.has(Power.SUPER_SPEED)) {
      return;
    }
    int old = powers.speedLevel();
    powers.setSpeedLevel(old + change);
    if (powers.speedLevel() == old) {
      return; // already at 1 or 10
    }
    if (powers.isActive(Power.SUPER_SPEED)) {
      applySpeed(player);
    }
    ModNetworking.syncPowers(player);
  }
}
