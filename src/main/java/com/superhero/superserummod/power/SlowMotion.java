package com.superhero.superserummod.power;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.registry.ModAttachments;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;

/** Slow Motion: everything around you crawls while you move at full speed */
public final class SlowMotion {
  public static final double RADIUS = 24;
  private static final double PROJECTILE_FACTOR = 0.15;
  private static final int SLOWNESS_LEVEL = 5; // Slowness VI = 90% slower
  private static final float EXHAUSTION = 0.06f;
  private static final ResourceLocation ATTACK_ID =
    ResourceLocation.fromNamespaceAndPath(
      SuperSerumMod.MODID,
      "slow_motion_attack"
    );

  // projectiles we slowed -> whether they had gravity before (server only)
  private static final Map<Projectile, Boolean> SLOWED = new WeakHashMap<>();

  private SlowMotion() {}

  public static boolean isActive(Player player) {
    return player
      .getData(ModAttachments.POWERS)
      .isSpeedAbilityActive(SpeedAbility.SLOW_MOTION);
  }

  public static void start(ServerPlayer player) {
    AttributeInstance attack = player.getAttribute(Attributes.ATTACK_SPEED);
    if (attack != null) {
      attack.addOrUpdateTransientModifier(
        new AttributeModifier(
          ATTACK_ID,
          1.0,
          AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        )
      );
    }
    player
      .level()
      .playSound(
        null,
        player.getX(),
        player.getY(),
        player.getZ(),
        SoundEvents.BEACON_ACTIVATE,
        SoundSource.PLAYERS,
        1f,
        0.5f
      );
  }

  public static void stop(ServerPlayer player) {
    AttributeInstance attack = player.getAttribute(Attributes.ATTACK_SPEED);
    if (attack != null) {
      attack.removeModifier(ATTACK_ID);
    }
    player
      .level()
      .playSound(
        null,
        player.getX(),
        player.getY(),
        player.getZ(),
        SoundEvents.BEACON_DEACTIVATE,
        SoundSource.PLAYERS,
        1f,
        0.5f
      );
  }

  /** Server, every tick */
  public static void tick(ServerPlayer player) {
    if (!isActive(player)) {
      return;
    }
    player.causeFoodExhaustion(EXHAUSTION);
    AABB area = field(player);

    for (LivingEntity target : player
      .level()
      .getEntitiesOfClass(
        LivingEntity.class,
        area,
        e -> e != player && !(e instanceof Player other && isActive(other))
      )) {
      target.addEffect(
        new MobEffectInstance(
          MobEffects.MOVEMENT_SLOWDOWN,
          10,
          SLOWNESS_LEVEL,
          false,
          false
        )
      );
    }

    for (Projectile projectile : player
      .level()
      .getEntitiesOfClass(
        Projectile.class,
        area,
        p -> !SLOWED.containsKey(p) && p.getOwner() != player
      )) {
      SLOWED.put(projectile, !projectile.isNoGravity());
      projectile.setNoGravity(true); // hang in the air
      projectile.setDeltaMovement(
        projectile.getDeltaMovement().scale(PROJECTILE_FACTOR)
      );
      projectile.hurtMarked = true; // send the new velocity to clients
    }
  }

  /** Server, every tick: let projectiles go once no slow field covers them */
  public static void restoreProjectiles() {
    Iterator<Map.Entry<Projectile, Boolean>> it = SLOWED.entrySet().iterator();
    while (it.hasNext()) {
      Map.Entry<Projectile, Boolean> entry = it.next();
      Projectile projectile = entry.getKey();
      if (projectile.isRemoved()) {
        it.remove();
      } else if (!inAnyField(projectile)) {
        projectile.setNoGravity(!entry.getValue());
        projectile.setDeltaMovement(
          projectile.getDeltaMovement().scale(1 / PROJECTILE_FACTOR)
        );
        projectile.hurtMarked = true;
        it.remove();
      }
    }
  }

  private static AABB field(Player player) {
    return player.getBoundingBox().inflate(RADIUS);
  }

  // same box check as tick(), so a projectile can't flip between slowed and fast at the edge
  private static boolean inAnyField(Projectile projectile) {
    for (Player player : projectile.level().players()) {
      if (
        isActive(player) &&
        field(player).intersects(projectile.getBoundingBox())
      ) {
        return true;
      }
    }
    return false;
  }
}
