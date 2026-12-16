package com.superhero.superserummod.power.behavior;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.power.PowerBehavior;
import com.superhero.superserummod.registry.ModAttachments;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;

/** Hold to charge, release to launch. Landing is safe and can cause a shockwave. */
public class SuperJumpBehavior implements PowerBehavior {
  public static final int MAX_CHARGE = 30; // 1.5 s
  private static final double MIN_LAUNCH = 0.9; // ~4 blocks
  private static final double MAX_LAUNCH = 3.0; // ~40 blocks
  private static final double MAX_FORWARD = 0.8;
  private static final float SHOCKWAVE_MIN_FALL = 8f;
  private static final ResourceLocation CHARGE_ID =
    ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, "super_jump_charge");

  /** Players in the air after a super jump (not saved) */
  private static final Set<UUID> AIRBORNE = new HashSet<>();

  @Override
  public int maxChargeTicks() {
    return MAX_CHARGE;
  }

  @Override
  public void onActivate(ServerPlayer player) {
    // slow down and block the normal jump while charging
    addModifier(player, Attributes.MOVEMENT_SPEED, -0.6);
    addModifier(player, Attributes.JUMP_STRENGTH, -1.0);
  }

  @Override
  public void onDeactivate(ServerPlayer player) {
    removeModifier(player, Attributes.MOVEMENT_SPEED);
    removeModifier(player, Attributes.JUMP_STRENGTH);
  }

  @Override
  public void tickServer(ServerPlayer player) {
    if (player.tickCount % 4 == 0 && player.level() instanceof ServerLevel level) {
      level.sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 0.1, player.getZ(),
        2, 0.3, 0, 0.3, 0.01);
    }
  }

  @Override
  public void onChargeRelease(ServerPlayer player, int chargeTicks) {
    if (!player.onGround() || player.isInWater()) {
      return;
    }
    double t = chargeTicks / (double) MAX_CHARGE;
    Vec3 look = player.getLookAngle();
    Vec3 forward = new Vec3(look.x, 0, look.z);
    if (forward.lengthSqr() > 1.0E-4) {
      forward = forward.normalize().scale(MAX_FORWARD * t);
    }
    Vec3 motion = player.getDeltaMovement();
    player.setDeltaMovement(motion.x + forward.x, Mth.lerp(t, MIN_LAUNCH, MAX_LAUNCH), motion.z + forward.z);
    player.hurtMarked = true; // sends the new motion to the client
    player.resetFallDistance();
    AIRBORNE.add(player.getUUID());

    ServerLevel level = player.serverLevel();
    level.playSound(null, player.getX(), player.getY(), player.getZ(),
      SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1f, 0.6f);
    level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY(), player.getZ(),
      12 + (int) (t * 20), 0.4, 0.05, 0.4, 0.05);
  }

  public static boolean isAirborne(Player player) {
    return AIRBORNE.contains(player.getUUID());
  }

  /** Called from PowerEvents */
  public static void onFall(LivingFallEvent event) {
    if (event.getEntity() instanceof ServerPlayer player && AIRBORNE.remove(player.getUUID())) {
      float distance = event.getDistance();
      event.setDamageMultiplier(0f);
      if (distance >= SHOCKWAVE_MIN_FALL) {
        shockwave(player, distance);
      }
    }
  }

  /** Called every player tick: forget the jump if it ended without a landing */
  public static void tick(ServerPlayer player) {
    if (isAirborne(player) && (player.isInWater() || player.isInLava() || player.isFallFlying()
      || player.getData(ModAttachments.POWERS).isActive(Power.FLIGHT))) {
      AIRBORNE.remove(player.getUUID());
    }
  }

  public static void clear(ServerPlayer player) {
    AIRBORNE.remove(player.getUUID());
  }

  public static void shockwave(ServerPlayer player, float fallDistance) {
    ServerLevel level = player.serverLevel();
    double radius = Math.min(2 + fallDistance / 6, 6);
    float damage = Math.min(fallDistance / 4f, 8f);
    AABB box = player.getBoundingBox().inflate(radius, 1, radius);

    for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box,
      e -> e != player && e.isAlive())) {
      Vec3 away = target.position().subtract(player.position());
      double distance = away.horizontalDistance();
      if (distance > radius) {
        continue;
      }
      double strength = 1 - distance / radius;
      target.hurt(player.damageSources().playerAttack(player), 1 + damage * (float) strength);
      if (distance > 0.01) {
        target.push(away.x / distance * 1.2 * strength, 0.2 + 0.4 * strength,
          away.z / distance * 1.2 * strength);
      }
      target.hurtMarked = true;
    }

    BlockState ground = level.getBlockState(player.blockPosition().below());
    if (!ground.isAir()) {
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground),
        player.getX(), player.getY() + 0.1, player.getZ(),
        (int) (radius * 15), radius / 2, 0.1, radius / 2, 0.15);
    }
    level.playSound(null, player.getX(), player.getY(), player.getZ(),
      SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.PLAYERS, 1.2f, 0.8f);
  }

  private static void addModifier(ServerPlayer player, Holder<Attribute> attribute, double amount) {
    AttributeInstance instance = player.getAttribute(attribute);
    if (instance != null && !instance.hasModifier(CHARGE_ID)) {
      instance.addTransientModifier(new AttributeModifier(CHARGE_ID, amount,
        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
  }

  private static void removeModifier(ServerPlayer player, Holder<Attribute> attribute) {
    AttributeInstance instance = player.getAttribute(attribute);
    if (instance != null) {
      instance.removeModifier(CHARGE_ID);
    }
  }
}
