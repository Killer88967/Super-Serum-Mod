package com.superhero.superserummod.power.behavior;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.power.PowerBehavior;
import com.superhero.superserummod.registry.ModAttachments;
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
 * Server side of flight.
 * <p>
 * The client renders the continuous vapor cone and shockwave.
 * The server owns the sonic-boom trigger and sound.
 */
public final class FlightBehavior implements PowerBehavior {
  private static final double BOOM_SPEED = 2.0;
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
    player.setData(ModAttachments.STREAMLINED, false);
    setMayFly(player, false);
    boomed.remove(player.getUUID());
  }

  @Override
  public void tickServer(ServerPlayer player) {
    player.resetFallDistance();

    Vec3 motion = player.getKnownMovement();
    double speed = motion.length();

    if (speed > BOOM_SPEED) {
      if (boomed.add(player.getUUID())) {
        sonicBoom(player, motion);
      }
    } else if (speed < BOOM_SPEED * 0.7) {
      // The player has slowed down enough to trigger another boom.
      boomed.remove(player.getUUID());
    }
  }

  private static void launchEffects(ServerPlayer player) {
    ServerLevel level = player.serverLevel();

    double x = player.getX();
    double y = player.getY() + 0.1;
    double z = player.getZ();

    // Ring of wind bursting outward along the ground.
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
    Vec3 direction = motion.normalize();

    // Keep the sound close to the player's position.
    Vec3 center = player
      .position()
      .add(0, player.getBbHeight() * 0.55, 0)
      .add(direction.scale(0.5));

    player
      .serverLevel()
      .playSound(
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

  /**
   * Stops the server kicking the player for floating, via NeoForge's
   * creative-flight attribute.
   */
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
        player.getAbilities().flying = false;
        player.onUpdateAbilities();
      }
    }
  }
}
