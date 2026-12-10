package com.superhero.superserummod.client;

import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.registry.ModAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Client-side flight physics for the local player. Movement is client-authoritative in Minecraft. */
public final class FlightController {
  // ---- tuning (blocks per tick, 1 b/t = 20 m/s) ----
  private static final double CRUISE_SPEED = 0.6;
  private static final double SPRINT_SPEED = 2.4;
  private static final double VERTICAL_SPEED = 0.45;
  private static final double CRUISE_ACCEL = 0.18;
  private static final double SPRINT_ACCEL = 0.05; // slow ramp, sprint speed builds up
  private static final double HOVER_BRAKE = 0.2;
  private static final double HOVER_BOB = 0.03;
  private static final double LAUNCH_SPEED = 1.3;
  private static final int WINDUP_TICKS = 4; // crouch before launching
  private static final int LAUNCH_TICKS = 8;
  private static final float MAX_FOV_BOOST = 0.25f;

  private static boolean wasFlying;
  private static int windupTicks;
  private static int launchTicks;
  private static double currentSpeed;

  private FlightController() {}

  public static void onPlayerTick(PlayerTickEvent.Pre event) {
    if (!(event.getEntity() instanceof LocalPlayer player)) {
      return;
    }
    boolean flying =
      player.getData(ModAttachments.POWERS).isActive(Power.FLIGHT) &&
      !player.isSpectator() &&
      !player.isPassenger() &&
      !player.isFallFlying();

    if (flying != wasFlying) {
      wasFlying = flying;
      player.setNoGravity(flying);
      windupTicks = flying && player.onGround() ? WINDUP_TICKS : 0;
      launchTicks = 0;
      currentSpeed = 0;
    }
    if (!flying) {
      return;
    }

    // our flight, not vanilla's (mayFly is on so the server doesn't kick us)
    if (player.getAbilities().flying && !player.isCreative()) {
      player.getAbilities().flying = false;
      player.onUpdateAbilities(); // tell the server too
    }
    player.setNoGravity(true);
    player.resetFallDistance();

    Vec3 velocity = player.getDeltaMovement();

    // wind-up: hold still in a crouch, then launch
    if (windupTicks > 0) {
      windupTicks--;
      player.setDeltaMovement(Vec3.ZERO);
      if (windupTicks == 0) {
        launchTicks = LAUNCH_TICKS;
      }
      currentSpeed = 0;
      return;
    }

    // launch: a strong upward burst that eases off, no steering for a moment
    if (launchTicks > 0) {
      boolean firstTick = launchTicks == LAUNCH_TICKS;
      launchTicks--;
      player.setDeltaMovement(
        velocity.x * 0.8,
        firstTick ? LAUNCH_SPEED : velocity.y * 0.9,
        velocity.z * 0.8
      );
      currentSpeed = player.getDeltaMovement().length();
      return;
    }

    Input input = player.input;
    float forward = input.forwardImpulse;
    float strafe = input.leftImpulse;
    boolean moving = forward != 0 || strafe != 0;
    boolean sprinting =
      forward > 0 && Minecraft.getInstance().options.keySprint.isDown();

    double vertical =
      (input.jumping ? VERTICAL_SPEED : 0) -
      (input.shiftKeyDown ? VERTICAL_SPEED : 0);

    Vec3 target;
    double accel;
    if (moving) {
      // forward follows where you look (including up/down), strafe stays level
      float yaw = player.getYRot() * Mth.DEG_TO_RAD;
      Vec3 left = new Vec3(Math.cos(yaw), 0, Math.sin(yaw));
      Vec3 dir = player
        .getLookAngle()
        .scale(forward)
        .add(left.scale(strafe))
        .normalize();
      double speed = sprinting ? SPRINT_SPEED : CRUISE_SPEED;
      target = dir.scale(speed).add(0, vertical, 0);
      accel = sprinting ? SPRINT_ACCEL : CRUISE_ACCEL;
    } else {
      // hover: brake to a stop and gently bob
      double bob = Math.sin(player.tickCount * 0.15) * HOVER_BOB;
      target = new Vec3(0, vertical + bob, 0);
      accel = HOVER_BRAKE;
    }

    Vec3 next = velocity.add(target.subtract(velocity).scale(accel));
    player.setDeltaMovement(next);
    currentSpeed = next.length();
  }

  /** 0..1 through the crouch wind-up, 0 when not winding up */
  public static float windupProgress(float partialTick) {
    return windupTicks > 0
      ? Mth.clamp(1f - (windupTicks - partialTick) / WINDUP_TICKS, 0f, 1f)
      : 0f;
  }

  public static boolean isLaunching() {
    return launchTicks > 0;
  }

  /** Widens the view as you speed up past cruise speed */
  public static void onComputeFov(ComputeFovModifierEvent event) {
    if (wasFlying && currentSpeed > CRUISE_SPEED) {
      float t = (float) Math.min(
        (currentSpeed - CRUISE_SPEED) / (SPRINT_SPEED - CRUISE_SPEED),
        1.0
      );
      event.setNewFovModifier(
        event.getNewFovModifier() * (1f + t * MAX_FOV_BOOST)
      );
    }
  }
}
