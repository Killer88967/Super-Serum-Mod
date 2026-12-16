package com.superhero.superserummod.power.behavior;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.power.PowerBehavior;
import com.superhero.superserummod.registry.ModAttachments;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;

/** Power mode: harder hits, faster mining, carrying mobs and the ground slam */
public class StrengthBehavior implements PowerBehavior {
  private static final ResourceLocation STRENGTH_ID =
    ResourceLocation.fromNamespaceAndPath(
      SuperSerumMod.MODID,
      "super_strength"
    );
  private static final float SLAM_MIN_FALL = 2.5f;
  private static final float SLAM_BONUS = 12f; // added to the fall distance for the shockwave

  /** Players slamming down right now (not saved) */
  private static final Set<UUID> SLAMMING = new HashSet<>();

  @Override
  public void onActivate(ServerPlayer player) {
    addModifier(
      player,
      Attributes.ATTACK_DAMAGE,
      8.0,
      AttributeModifier.Operation.ADD_VALUE
    );
    addModifier(
      player,
      Attributes.ATTACK_KNOCKBACK,
      2.0,
      AttributeModifier.Operation.ADD_VALUE
    );
    addModifier(
      player,
      Attributes.BLOCK_BREAK_SPEED,
      2.0,
      AttributeModifier.Operation.ADD_MULTIPLIED_BASE
    );
  }

  @Override
  public void onDeactivate(ServerPlayer player) {
    removeModifier(player, Attributes.ATTACK_DAMAGE);
    removeModifier(player, Attributes.ATTACK_KNOCKBACK);
    removeModifier(player, Attributes.BLOCK_BREAK_SPEED);
    SLAMMING.remove(player.getUUID());
    if (player.getFirstPassenger() instanceof LivingEntity) {
      player.ejectPassengers(); // drop whatever we were carrying
    }
  }

  @Override
  public void tickServer(ServerPlayer player) {
    boolean blocked =
      player.isInWater() ||
      player.isFallFlying() ||
      player.getData(ModAttachments.POWERS).isActive(Power.FLIGHT);
    if (blocked) {
      SLAMMING.remove(player.getUUID());
      return;
    }
    if (
      !SLAMMING.contains(player.getUUID()) &&
      !player.onGround() &&
      player.isShiftKeyDown() &&
      player.fallDistance > SLAM_MIN_FALL
    ) {
      startSlam(player);
    }
  }

  private static void startSlam(ServerPlayer player) {
    SLAMMING.add(player.getUUID());
    SuperJumpBehavior.clear(player); // the slam handles the landing now
    Vec3 motion = player.getDeltaMovement();
    player.setDeltaMovement(motion.x * 0.3, -2.5, motion.z * 0.3);
    player.hurtMarked = true;
    player
      .serverLevel()
      .playSound(
        null,
        player.getX(),
        player.getY(),
        player.getZ(),
        SoundEvents.MACE_SMASH_AIR,
        SoundSource.PLAYERS,
        1f,
        0.7f
      );
    player
      .serverLevel()
      .sendParticles(
        ParticleTypes.CLOUD,
        player.getX(),
        player.getY() + 1,
        player.getZ(),
        8,
        0.3,
        0.5,
        0.3,
        0.02
      );
  }

  public static boolean isSlamming(ServerPlayer player) {
    return SLAMMING.contains(player.getUUID());
  }

  /** Called from PowerEvents */
  public static void onFall(LivingFallEvent event) {
    if (
      event.getEntity() instanceof ServerPlayer player &&
      SLAMMING.remove(player.getUUID())
    ) {
      event.setDamageMultiplier(0f);
      SuperJumpBehavior.shockwave(player, event.getDistance() + SLAM_BONUS);
    }
  }

  public static void clear(ServerPlayer player) {
    SLAMMING.remove(player.getUUID());
  }

  private static void addModifier(
    ServerPlayer player,
    Holder<Attribute> attribute,
    double amount,
    AttributeModifier.Operation operation
  ) {
    AttributeInstance instance = player.getAttribute(attribute);
    if (instance != null && !instance.hasModifier(STRENGTH_ID)) {
      instance.addTransientModifier(
        new AttributeModifier(STRENGTH_ID, amount, operation)
      );
    }
  }

  private static void removeModifier(
    ServerPlayer player,
    Holder<Attribute> attribute
  ) {
    AttributeInstance instance = player.getAttribute(attribute);
    if (instance != null) {
      instance.removeModifier(STRENGTH_ID);
    }
  }
}
