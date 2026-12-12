package com.superhero.superserummod.client;

import com.superhero.superserummod.power.FlightDimensions;
import com.superhero.superserummod.power.SpeedPassives;
import com.superhero.superserummod.registry.ModAttachments;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Wall running for the local player (movement is client-side in Minecraft) */
public final class SpeedMovement {
  private static final double WALL_RUN_SPEED = 0.8; // speed you need when you hit the wall

  private static boolean wallRunning;
  private static double lastSpeed;

  private SpeedMovement() {}

  public static void onPlayerTick(PlayerTickEvent.Pre event) {
    if (!(event.getEntity() instanceof LocalPlayer player)) {
      return;
    }
    if (
      !SpeedPassives.isSpeeding(player) ||
      FlightDimensions.isFlying(player) ||
      player.isPassenger()
    ) {
      wallRunning = false;
      lastSpeed = 0;
      return;
    }

    // horizontalCollision is from last tick's move - we ran into something solid
    boolean pushing =
      player.horizontalCollision &&
      !player.minorHorizontalCollision &&
      player.input.forwardImpulse > 0 &&
      !player.input.shiftKeyDown;
    if (wallRunning) {
      wallRunning = pushing; // keep going until we let go or reach the top
    } else if (pushing && lastSpeed >= WALL_RUN_SPEED) {
      wallRunning = true;
    }

    if (wallRunning) {
      int level = player.getData(ModAttachments.POWERS).speedLevel();
      double climb = Math.min(0.35 + level * 0.07, 1.0);
      Vec3 dm = player.getDeltaMovement();
      player.setDeltaMovement(dm.x, climb, dm.z);
      player.resetFallDistance();
      player
        .level()
        .addParticle(
          ParticleTypes.CLOUD,
          player.getX(),
          player.getY(),
          player.getZ(),
          0,
          -0.05,
          0
        );
    }

    lastSpeed = player.getDeltaMovement().horizontalDistance();
  }
}
