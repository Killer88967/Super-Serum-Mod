package com.superhero.superserummod.power.behavior;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.power.PowerBehavior;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Super Speed: 3x movement and running straight up full blocks */
public final class SpeedBehavior implements PowerBehavior {
  public static final double SPEED_BONUS = 2.0; // +200% = 3x speed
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
    addModifier(
      player,
      Attributes.MOVEMENT_SPEED,
      SPEED_ID,
      SPEED_BONUS,
      AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
    );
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
    removeModifier(player, Attributes.MOVEMENT_SPEED, SPEED_ID);
    removeModifier(player, Attributes.STEP_HEIGHT, STEP_ID);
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
}
