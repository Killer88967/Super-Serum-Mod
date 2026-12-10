package com.superhero.superserummod.power.behavior;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.power.PowerBehavior;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;

/**
 * Server side of flight: allows floating, cancels fall damage and spawns the effects other players see.
 * The actual movement happens on the client (see FlightController).
 */
public final class FlightBehavior implements PowerBehavior {
  private static final double TRAIL_SPEED = 1.0; // blocks/tick (~20 m/s) - cloud trails above this
  private static final double BOOM_SPEED = 2.0; // blocks/tick (~40 m/s) - sonic boom when crossing this
  private static final ResourceLocation FLIGHT_MODIFIER =
    ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, "flight_power");

  private final Set<UUID> boomed = new HashSet<>();

  @Override
  public void onActivate(ServerPlayer player) {
    setMayFly(player, true);
    if (player.onGround()) {
      launchEffects(player);
    }
  }

  @Override
  public void onDeactivate(ServerPlayer player) {
    setMayFly(player, false);
    boomed.remove(player.getUUID());
  }

  @Override
  public void tickServer(ServerPlayer player) {
    player.resetFallDistance();
    if (!player.getAbilities().mayfly) {
      setMayFly(player, true); // e.g. a gamemode change reset it
    }

    Vec3 motion = player.getKnownMovement();
    double speed = motion.length();

    if (speed > TRAIL_SPEED) {
      Vec3 behind = player.position().add(0, 1, 0).subtract(motion.normalize());
      player
        .serverLevel()
        .sendParticles(
          ParticleTypes.CLOUD,
          behind.x,
          behind.y,
          behind.z,
          2,
          0.15,
          0.15,
          0.15,
          0.01
        );
    }

    if (speed > BOOM_SPEED) {
      if (boomed.add(player.getUUID())) {
        sonicBoom(player, motion);
      }
    } else if (speed < BOOM_SPEED * 0.7) {
      boomed.remove(player.getUUID()); // slowed down enough, can boom again
    }
  }

  private static void launchEffects(ServerPlayer player) {
    ServerLevel level = player.serverLevel();
    double x = player.getX();
    double y = player.getY() + 0.1;
    double z = player.getZ();
    // ring of wind bursting outward along the ground
    for (int i = 0; i < 24; i++) {
      double angle = (i * Math.PI * 2) / 24;
      double dx = Math.cos(angle);
      double dz = Math.sin(angle);
      level.sendParticles(
        ParticleTypes.CLOUD,
        x + dx * 0.5,
        y,
        z + dz * 0.5,
        0,
        dx,
        0.05,
        dz,
        0.4
      );
    }
    level.sendParticles(ParticleTypes.GUST, x, y + 0.5, z, 1, 0, 0, 0, 0);
    level.playSound(
      null,
      x,
      y,
      z,
      SoundEvents.WIND_CHARGE_BURST,
      SoundSource.PLAYERS,
      1f,
      0.8f
    );
  }

  private static void sonicBoom(ServerPlayer player, Vec3 motion) {
    ServerLevel level = player.serverLevel();
    Vec3 dir = motion.normalize();
    Vec3 center = player.position().add(0, 1, 0).add(dir.scale(1.5));

    // two directions perpendicular to the flight direction, to draw a ring around it
    Vec3 a = dir.cross(new Vec3(0, 1, 0));
    if (a.lengthSqr() < 1.0E-4) {
      a = new Vec3(1, 0, 0); // flying straight up/down
    }
    a = a.normalize();
    Vec3 b = dir.cross(a).normalize();

    for (int i = 0; i < 32; i++) {
      double angle = (i * Math.PI * 2) / 32;
      Vec3 out = a.scale(Math.cos(angle)).add(b.scale(Math.sin(angle)));
      Vec3 pos = center.add(out.scale(1.2));
      level.sendParticles(
        ParticleTypes.CLOUD,
        pos.x,
        pos.y,
        pos.z,
        0,
        out.x,
        out.y,
        out.z,
        0.35
      );
    }
    level.sendParticles(
      ParticleTypes.SONIC_BOOM,
      center.x,
      center.y,
      center.z,
      1,
      0,
      0,
      0,
      0
    );
    level.playSound(
      null,
      center.x,
      center.y,
      center.z,
      SoundEvents.WARDEN_SONIC_BOOM,
      SoundSource.PLAYERS,
      1.5f,
      1.3f
    );
  }

  /** Stops the server kicking the player for floating, via NeoForge's creative flight attribute */
  private static void setMayFly(ServerPlayer player, boolean on) {
    AttributeInstance creativeFlight = player.getAttribute(
      NeoForgeMod.CREATIVE_FLIGHT
    );
    if (creativeFlight == null) {
      return;
    }
    if (on) {
      if (!creativeFlight.hasModifier(FLIGHT_MODIFIER)) {
        creativeFlight.addTransientModifier(
          new AttributeModifier(
            FLIGHT_MODIFIER,
            1,
            AttributeModifier.Operation.ADD_VALUE
          )
        );
      }
    } else {
      creativeFlight.removeModifier(FLIGHT_MODIFIER);
      if (!player.mayFly() && player.getAbilities().flying) {
        player.getAbilities().flying = false; // not left in vanilla flight
        player.onUpdateAbilities();
      }
    }
  }
}
