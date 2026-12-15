package com.superhero.superserummod.power;

import com.superhero.superserummod.registry.ModAttachments;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Tornado: spin a vortex that pulls things into a ring around you, then fling them */
public final class Tornado {
  private static final double ORBIT_RADIUS = 3.0;
  private static final double MAX_HEIGHT = 4.0;
  private static final float EXHAUSTION = 0.05f;

  private Tornado() {}

  public static boolean isActive(Player player) {
    return player
      .getData(ModAttachments.POWERS)
      .isSpeedAbilityActive(SpeedAbility.TORNADO);
  }

  private static int level(ServerPlayer player) {
    return player.getData(ModAttachments.POWERS).speedLevel();
  }

  private static double radius(ServerPlayer player) {
    return 5 + level(player) * 0.5; // 5.5 - 10
  }

  private static List<Entity> caught(ServerPlayer player) {
    double r = radius(player);
    return player
      .level()
      .getEntities(
        player,
        player.getBoundingBox().inflate(r, MAX_HEIGHT + 2, r),
        e ->
          (e instanceof LivingEntity || e instanceof ItemEntity) &&
          !e.isSpectator() &&
          !(e instanceof Player p && p.isCreative()) &&
          !(e instanceof TamableAnimal pet && pet.isOwnedBy(player)) &&
          e.position().subtract(player.position()).horizontalDistance() <= r
      );
  }

  public static void start(ServerPlayer player) {
    player
      .level()
      .playSound(
        null,
        player.getX(),
        player.getY(),
        player.getZ(),
        SoundEvents.ELYTRA_FLYING,
        SoundSource.PLAYERS,
        1f,
        0.6f
      );
  }

  /** Switching off flings everything outward */
  public static void stop(ServerPlayer player) {
    double strength = 1.5 + level(player) * 0.1;
    for (Entity e : caught(player)) {
      Vec3 offset = e.position().subtract(player.position());
      Vec3 out = new Vec3(offset.x, 0, offset.z).normalize();
      e.setDeltaMovement(out.scale(strength).add(0, 0.6, 0));
      e.hurtMarked = true;
    }
    player
      .level()
      .playSound(
        null,
        player.getX(),
        player.getY(),
        player.getZ(),
        SoundEvents.WIND_CHARGE_BURST,
        SoundSource.PLAYERS,
        1f,
        0.7f
      );
  }

  /** Server, every tick */
  public static void tick(ServerPlayer player) {
    if (!isActive(player)) {
      return;
    }
    player.causeFoodExhaustion(EXHAUSTION);
    Vec3 center = player.position();
    double spin = 0.5 + level(player) * 0.05;

    for (Entity e : caught(player)) {
      Vec3 offset = e.position().subtract(center);
      double dist = offset.horizontalDistance();
      if (dist < 0.3) {
        continue;
      }
      Vec3 out = new Vec3(offset.x, 0, offset.z).normalize();
      Vec3 around = new Vec3(-out.z, 0, out.x); // circle around us
      double toRing = (ORBIT_RADIUS - dist) * 0.15; // pulled in (or out) to the ring
      double lift = e.getY() < center.y + MAX_HEIGHT ? 0.12 : -0.02; // rise, then hover

      e.setDeltaMovement(
        around.scale(spin).add(out.scale(toRing)).add(0, lift, 0)
      );
      e.resetFallDistance(); // no fall damage while caught
      e.hurtMarked = true;
    }

    // cloud spiral
    long time = player.level().getGameTime();
    for (int i = 0; i < 6; i++) {
      double height = (i / 6.0) * MAX_HEIGHT;
      double r = ORBIT_RADIUS * (0.6 + (height / MAX_HEIGHT) * 0.6);
      double angle = time * 0.4 + i * (Math.PI / 3);
      player
        .serverLevel()
        .sendParticles(
          ParticleTypes.CLOUD,
          center.x + Math.cos(angle) * r,
          center.y + height,
          center.z + Math.sin(angle) * r,
          1,
          0,
          0,
          0,
          0
        );
    }
    if (time % 20 == 0) {
      player
        .level()
        .playSound(
          null,
          center.x,
          center.y,
          center.z,
          SoundEvents.ELYTRA_FLYING,
          SoundSource.PLAYERS,
          0.5f,
          0.6f
        );
    }
  }
}
