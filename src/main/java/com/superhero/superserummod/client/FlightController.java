package com.superhero.superserummod.client;

import com.superhero.superserummod.network.FlightStatePayload;
import com.superhero.superserummod.power.FlightDimensions;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.registry.ModAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Client-side flight physics for the local player. Movement is client-authoritative in Minecraft. */
public final class FlightController {
  // ---- tuning (blocks per tick, 1 b/t = 20 m/s) ----
  private static final double CRUISE_SPEED = 0.6;
  private static final double SUPERSONIC_SPEED = 2.6; // above the 2.0 boom threshold
  private static final double VERTICAL_SPEED = 0.45;
  private static final double CRUISE_ACCEL = 0.18;
  private static final double SUPERSONIC_STEER = 0.25; // how quickly you turn while supersonic
  private static final double SLOWDOWN_ACCEL = 0.1; // supersonic -> cruise after letting go of sprint
  private static final double HOVER_BRAKE = 0.2;
  private static final double HOVER_BOB = 0.03;
  private static final double LAUNCH_SPEED = 1.3;
  private static final int WINDUP_TICKS = 4; // crouch before taking off
  private static final int LAUNCH_TICKS = 8;
  private static final int COIL_TICKS = 4; // pull back before the supersonic burst
  private static final float MAX_FOV_BOOST = 0.3f;
  private static final double SMALL_ENTER_SPEED = 1.0; // tuck into the 1x1 hitbox above this
  private static final double SMALL_EXIT_SPEED = 0.8;
  private static final double GROUND_CLEARANCE = 0.3; // never touch the ground while flying
  private static final double GROUND_LIFT = 0.12;
  private static final double SQUEEZE_MIN_SPEED = 0.3; // horizontal speed needed to auto-squeeze
  private static final int SQUEEZE_HOLD_TICKS = 10; // stay tucked this long after squeezing
  private static final double GAP_STEP = 0.125;

  // vanilla still applies air drag after our velocity is used
  private static final double AIR_DRAG = 0.91;
  private static final double VERTICAL_DRAG = 0.98;
  private static final double EXTERNAL_CHANGE = 0.08; // bigger difference = wall hit, knockback, etc.

  private static boolean wasFlying;
  private static boolean wasSprinting;
  private static boolean supersonic;
  private static boolean streamlined;
  private static int squeezeTicks;
  private static boolean skipSync; // a line-up nudge isn't a wall hit
  private static int windupTicks;
  private static int launchTicks;
  private static int coilTicks;
  private static Vec3 velocity = Vec3.ZERO; // our own velocity, so vanilla drag can't eat it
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
      coilTicks = 0;
      supersonic = false;
      wasSprinting = false;
      velocity = player.getDeltaMovement();
      currentSpeed = 0;
    }
    if (!flying) {
      squeezeTicks = 0;
      if (streamlined) {
        setStreamlined(player, false);
      }
      return;
    }

    // our flight, not vanilla's (mayFly is on so the server doesn't kick us)
    if (player.getAbilities().flying && !player.isCreative()) {
      player.getAbilities().flying = false;
      player.onUpdateAbilities(); // tell the server too
    }
    player.setNoGravity(true);
    player.resetFallDistance();

    syncWithWorld(player);

    // ---- take-off: crouch, then launch upward ----
    if (windupTicks > 0) {
      windupTicks--;
      velocity = Vec3.ZERO;
      if (windupTicks == 0) {
        launchTicks = LAUNCH_TICKS;
      }
      apply(player);
      return;
    }
    if (launchTicks > 0) {
      boolean firstTick = launchTicks == LAUNCH_TICKS;
      launchTicks--;
      velocity = new Vec3(
        velocity.x * 0.8,
        firstTick ? LAUNCH_SPEED : velocity.y * 0.9,
        velocity.z * 0.8
      );
      apply(player);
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

    // ---- supersonic burst: sprint pressed -> coil -> instant supersonic ----
    if (sprinting && !wasSprinting && !supersonic) {
      coilTicks = COIL_TICKS;
    }
    if (!sprinting) {
      coilTicks = 0;
      supersonic = false;
    }
    wasSprinting = sprinting;

    if (coilTicks > 0) {
      coilTicks--;
      velocity = velocity.scale(0.5); // brake hard while pulling back
      if (coilTicks == 0) {
        supersonic = true;
        velocity = player.getLookAngle().scale(SUPERSONIC_SPEED); // instant - crosses the boom threshold
      }
      apply(player);
      return;
    }

    // ---- normal flight ----
    Vec3 target;
    double accel;
    if (supersonic) {
      target = player.getLookAngle().scale(SUPERSONIC_SPEED);
      accel = SUPERSONIC_STEER;
    } else if (moving) {
      // forward follows where you look (including up/down), strafe stays level
      float yaw = player.getYRot() * Mth.DEG_TO_RAD;
      Vec3 left = new Vec3(Math.cos(yaw), 0, Math.sin(yaw));
      Vec3 dir = player
        .getLookAngle()
        .scale(forward)
        .add(left.scale(strafe))
        .normalize();
      target = dir.scale(CRUISE_SPEED).add(0, vertical, 0);
      accel =
        velocity.length() > CRUISE_SPEED * 1.2 ? SLOWDOWN_ACCEL : CRUISE_ACCEL;
    } else {
      // hover: brake to a stop and gently bob
      double bob = Math.sin(player.tickCount * 0.15) * HOVER_BOB;
      target = new Vec3(0, vertical + bob, 0);
      accel = HOVER_BRAKE;
    }

    velocity = velocity.add(target.subtract(velocity).scale(accel));
    apply(player);
  }

  /**
   * If the world changed our velocity in ways other than normal air drag (hit a wall, the ground,
   * knockback, explosions), use the real velocity instead of ours.
   */
  private static void syncWithWorld(LocalPlayer player) {
    if (skipSync) {
      skipSync = false;
      return;
    }
    Vec3 expected = new Vec3(
      velocity.x * AIR_DRAG,
      velocity.y * VERTICAL_DRAG,
      velocity.z * AIR_DRAG
    );
    if (player.getDeltaMovement().distanceTo(expected) > EXTERNAL_CHANGE) {
      velocity = player.getDeltaMovement();
    }
  }

  private static void apply(LocalPlayer player) {
    // hover above the ground instead of landing and walking
    if (windupTicks == 0 && nearGround(player)) {
      velocity = new Vec3(
        velocity.x,
        Math.max(velocity.y, GROUND_LIFT),
        velocity.z
      );
    }

    Vec3 move = velocity;
    if (windupTicks == 0 && launchTicks == 0) {
      Vec3 nudge = squeezeThroughGaps(player);
      if (nudge != null) {
        move = nudge; // line up this tick, keep our speed for the next
        skipSync = true;
      }
    }
    player.setDeltaMovement(move);
    currentSpeed = velocity.length();

    if (squeezeTicks > 0) {
      squeezeTicks--;
    }
    boolean small =
      squeezeTicks > 0 ||
      currentSpeed > (streamlined ? SMALL_EXIT_SPEED : SMALL_ENTER_SPEED);
    if (small != streamlined) {
      setStreamlined(player, small);
    }
  }

  /** About to hit a wall with a gap in it? Tuck in and return a nudge to line up with it */
  private static Vec3 squeezeThroughGaps(LocalPlayer player) {
    Vec3 ahead = new Vec3(velocity.x, 0, velocity.z);
    if (
      ahead.length() < SQUEEZE_MIN_SPEED ||
      pathClear(player, player.getBoundingBox(), ahead)
    ) {
      return null;
    }
    Vec3 offset = findGap(player, ahead);
    if (offset == null) {
      return null; // just a wall
    }
    squeezeTicks = SQUEEZE_HOLD_TICKS;
    if (!streamlined) {
      setStreamlined(player, true);
    }
    return offset.lengthSqr() > 1.0E-6 ? offset : null;
  }

  /** Smallest up/down/sideways shift that lets the tucked hitbox fly straight through */
  private static Vec3 findGap(LocalPlayer player, Vec3 ahead) {
    Vec3 side = new Vec3(-ahead.z, 0, ahead.x).normalize();
    AABB small = new AABB(-0.3, 0, -0.3, 0.3, 0.6, 0.3).move(player.position());
    Vec3 best = null;
    double bestDist = Double.MAX_VALUE;

    for (int iy = -4; iy <= 10; iy++) {
      // 0.5 down to 1.25 up
      for (int is = -4; is <= 4; is++) {
        // 0.5 either side
        Vec3 offset = side.scale(is * GAP_STEP).add(0, iy * GAP_STEP, 0);
        double dist = offset.lengthSqr();
        if (dist >= bestDist) {
          continue;
        }
        AABB shifted = small.move(offset);
        if (
          player.level().noCollision(player, small.move(0, offset.y, 0)) && // vanilla moves Y first
          player.level().noCollision(player, shifted) &&
          pathClear(player, shifted, ahead)
        ) {
          best = offset;
          bestDist = dist;
        }
      }
    }
    return best;
  }

  /** Checks along the move, not just the end, so fast flight can't skip past a block */
  private static boolean pathClear(LocalPlayer player, AABB box, Vec3 move) {
    int steps = Math.max(1, Mth.ceil(move.length() / 0.4));
    for (int i = 1; i <= steps; i++) {
      if (
        !player
          .level()
          .noCollision(player, box.move(move.scale(i / (double) steps)))
      ) {
        return false;
      }
    }
    return true;
  }

  private static boolean nearGround(LocalPlayer player) {
    return !player
      .level()
      .noCollision(
        player,
        player.getBoundingBox().move(0, -GROUND_CLEARANCE, 0)
      );
  }

  private static void setStreamlined(LocalPlayer player, boolean value) {
    streamlined = value;
    player.setData(ModAttachments.STREAMLINED, value);
    FlightDimensions.update(player); // shrink this tick so collision matches
    PacketDistributor.sendToServer(new FlightStatePayload(value));
  }

  /** 0..1 through the take-off crouch, 0 when not winding up */
  public static float windupProgress(float partialTick) {
    return windupTicks > 0
      ? Mth.clamp(1f - (windupTicks - partialTick) / WINDUP_TICKS, 0f, 1f)
      : 0f;
  }

  public static boolean isLaunching() {
    return launchTicks > 0;
  }

  /** 0..1 through the pull-back before a supersonic burst, 0 otherwise */
  public static float coilProgress(float partialTick) {
    return coilTicks > 0
      ? Mth.clamp(1f - (coilTicks - partialTick) / COIL_TICKS, 0f, 1f)
      : 0f;
  }

  public static boolean isSupersonic() {
    return wasFlying && supersonic;
  }

  /** Widens the view as you speed up past cruise speed */
  public static void onComputeFov(ComputeFovModifierEvent event) {
    if (wasFlying && currentSpeed > CRUISE_SPEED) {
      float t = (float) Math.min(
        (currentSpeed - CRUISE_SPEED) / (SUPERSONIC_SPEED - CRUISE_SPEED),
        1.0
      );
      event.setNewFovModifier(
        event.getNewFovModifier() * (1f + t * MAX_FOV_BOOST)
      );
    }
  }
}
