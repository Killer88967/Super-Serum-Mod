package com.superhero.superserummod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.registry.ModAttachments;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import org.joml.Quaternionf;

/**
 * Flying body lean + arm/leg poses, for every flying player you can see
 */
public final class FlightPose {
  // ---- tuning ----
  private static final float DIVE_START_SPEED = 0.5f; // faster than shift-descending (0.45)
  private static final float DIVE_FULL_SPEED = 0.6f;
  private static final float TILT_RATE = 0.25f;
  private static final float DIVE_RATE = 0.07f; // tips into a dive slowly
  private static final float TILT_START_SPEED = 0.3f; // blocks/tick, starts leaning
  private static final float TILT_FULL_SPEED = 1.2f; // fully leaned
  private static final float SUPERMAN_START = 1.0f; // superman arms blend in between these speeds
  private static final float SUPERMAN_FULL = 2.0f;
  private static final float PIVOT = 0.9f; // rotate around the middle of the body
  private static final float WINDUP_LEAN = 20f;
  private static final float WINDUP_SQUAT = 0.25f;

  private static final class State {

    float prevTilt, tilt, prevSprint, sprint;
    float prevPivot = PIVOT,
      pivot = PIVOT;
  }

  private static final Map<Player, State> STATES = new WeakHashMap<>();
  private static boolean pushed;

  private FlightPose() {}

  public static boolean isFlying(Player player) {
    return (
      player.getData(ModAttachments.POWERS).isActive(Power.FLIGHT) &&
      !player.isSpectator() &&
      !player.isPassenger() &&
      !player.isFallFlying()
    );
  }

  // ---- per tick: work out how leaned / superman each flying player should be ----

  public static void onClientTick(ClientTickEvent.Post event) {
    ClientLevel level = Minecraft.getInstance().level;
    if (level == null) {
      STATES.clear();
      return;
    }
    STATES.keySet().removeIf(player -> player.isRemoved() || !isFlying(player));

    for (Player player : level.players()) {
      if (!isFlying(player)) {
        continue;
      }
      State state = STATES.computeIfAbsent(player, p -> new State());

      Vec3 motion = player.position().subtract(player.xo, player.yo, player.zo);
      float speed = (float) motion.length();
      // 0 = moving straight up, 90 = level, 180 = straight down
      float motionPitch = (float) Math.toDegrees(
        Math.atan2(motion.horizontalDistance(), motion.y)
      );
      boolean small = player.getBbHeight() < 1f; // tucked into the 1x1 hitbox

      // lean forward with speed, and tip past level into a dive when heading down
      float dive =
        motionPitch > 90f
          ? smoothstep(DIVE_START_SPEED, DIVE_FULL_SPEED, speed)
          : 0f;
      float lean = Math.max(
        smoothstep(TILT_START_SPEED, TILT_FULL_SPEED, speed),
        dive
      );
      float tiltTarget =
        lean * Math.min(motionPitch, 90f) +
        dive * Math.max(motionPitch - 90f, 0f);
      if (small) {
        // tucked: point along the direction you're flying (up, level or down), flat when stopped in a tunnel
        tiltTarget = speed > 0.3f ? motionPitch : Math.max(tiltTarget, 90f);
      }
      float sprintTarget = Math.max(
        smoothstep(SUPERMAN_START, SUPERMAN_FULL, speed),
        dive * smoothstep(100f, 160f, motionPitch) // arms forward in a nose dive
      );
      float tiltRate =
        tiltTarget > 90f && tiltTarget > state.tilt ? DIVE_RATE : TILT_RATE;

      state.prevTilt = state.tilt;
      state.tilt += (tiltTarget - state.tilt) * tiltRate;
      state.prevSprint = state.sprint;
      state.sprint += (sprintTarget - state.sprint) * 0.2f;

      // lying flat: rotate around the middle of the small hitbox. Upright: feet stay at the bottom
      float half = player.getBbHeight() * 0.5f;
      float upright = Math.abs(Mth.cos(state.tilt * Mth.DEG_TO_RAD));
      float pivotTarget = small ? half + (PIVOT - half) * upright : PIVOT;
      state.prevPivot = state.pivot;
      state.pivot += (pivotTarget - state.pivot) * 0.35f;

      player.yBodyRot = player.getYHeadRot(); // body faces where you look
    }
  }

  // ---- render: lean the whole body ----

  public static void onRenderPre(RenderPlayerEvent.Pre event) {
    Player player = event.getEntity();
    State state = STATES.get(player);
    if (state == null) {
      return;
    }
    float partial = event.getPartialTick();
    float tilt = Mth.lerp(partial, state.prevTilt, state.tilt);
    float squat = 0f;
    if (player == Minecraft.getInstance().player) {
      float windup = FlightController.windupProgress(partial);
      tilt += windup * WINDUP_LEAN;
      squat = windup * WINDUP_SQUAT;
    }
    float pivot = Mth.lerp(partial, state.prevPivot, state.pivot);
    if (tilt < 0.01f && squat == 0f && Math.abs(pivot - PIVOT) < 0.01f) {
      return;
    }

    // lean forward around the axis pointing out of the player's left side
    float yaw =
      Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot) * Mth.DEG_TO_RAD;
    PoseStack pose = event.getPoseStack();
    pose.pushPose();
    pushed = true;
    pose.translate(0, pivot - squat, 0);
    pose.mulPose(
      new Quaternionf().rotateAxis(
        tilt * Mth.DEG_TO_RAD,
        Mth.cos(yaw),
        0,
        Mth.sin(yaw)
      )
    );
    pose.translate(0, -PIVOT, 0);
  }

  /** Height above the feet that the body rotates around */
  public static float pivotHeight(Player player, float partial) {
    State state = STATES.get(player);
    return state == null
      ? PIVOT
      : Mth.lerp(partial, state.prevPivot, state.pivot);
  }

  /** Direction from the player's feet to their head, after the lean */
  public static Vec3 bodyAxis(Player player, float partial) {
    State state = STATES.get(player);
    float tilt =
      state == null
        ? 0f
        : Mth.lerp(partial, state.prevTilt, state.tilt) * Mth.DEG_TO_RAD;
    float yaw =
      Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot) * Mth.DEG_TO_RAD;
    Vec3 forward = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
    return new Vec3(0, Mth.cos(tilt), 0).add(forward.scale(Mth.sin(tilt)));
  }

  public static void onRenderPost(RenderPlayerEvent.Post event) {
    if (pushed) {
      event.getPoseStack().popPose();
      pushed = false;
    }
  }

  // ---- model: arms and legs (called from PlayerModelMixin) ----

  public static void applyPose(
    PlayerModel<?> model,
    LivingEntity entity,
    float ageInTicks
  ) {
    if (!(entity instanceof Player player)) {
      return;
    }
    State state = STATES.get(player);
    if (state == null) {
      return;
    }
    float partial = ageInTicks - player.tickCount;
    float tilt = Mth.lerp(partial, state.prevTilt, state.tilt) * Mth.DEG_TO_RAD;
    float sprint = Mth.lerp(partial, state.prevSprint, state.sprint);
    float level = Mth.clamp(tilt / Mth.HALF_PI, 0f, 1f); // 0 upright, 1 horizontal
    float sway = Mth.sin(ageInTicks * 0.1f);

    if (player.isCrouching()) {
      resetCrouch(model); // sneak = descend while flying, don't show the crouch pose
    }

    // head keeps looking forward while the body leans
    model.head.xRot -= tilt;

    // legs: together, mostly straight, gentle drift that fades as you go horizontal
    model.rightLeg.xRot = 0.05f + 0.1f * sway * (1f - level);
    model.leftLeg.xRot = 0.05f - 0.1f * sway * (1f - level);
    model.rightLeg.yRot = 0f;
    model.leftLeg.yRot = 0f;
    model.rightLeg.zRot = 0.03f;
    model.leftLeg.zRot = -0.03f;

    // arms: hover = relaxed and slightly out, cruise = angled back along the body, sprint = superman
    float relaxedX = Mth.lerp(level, 0.1f * sway, 0.35f);
    float armOut = Mth.lerp(level, 0.25f, 0.15f);
    model.rightArm.xRot = Mth.lerp(sprint, relaxedX, -Mth.PI + 0.15f); // right fist forward
    model.rightArm.zRot = Mth.lerp(sprint, armOut, 0.05f);
    model.leftArm.xRot = Mth.lerp(sprint, relaxedX, 0.2f); // left arm along the side
    model.leftArm.zRot = -Mth.lerp(sprint, armOut, 0.1f);
    model.rightArm.yRot = 0f;
    model.leftArm.yRot = 0f;

    // take-off wind-up, take-off launch, supersonic coil
    if (player == Minecraft.getInstance().player) {
      float windup = FlightController.windupProgress(partial);
      float coil = FlightController.coilProgress(partial);
      if (windup > 0f) {
        model.rightArm.xRot = 0.8f * windup;
        model.leftArm.xRot = 0.8f * windup;
      } else if (FlightController.isLaunching()) {
        model.rightArm.xRot = -Mth.PI + 0.1f;
        model.rightArm.zRot = 0.1f;
        model.leftArm.xRot = 0.1f;
        model.leftArm.zRot = -0.1f;
      } else if (coil > 0f) {
        // pull both arms back and tuck the legs, about to burst forward
        model.rightArm.xRot = Mth.lerp(coil, model.rightArm.xRot, 1.2f);
        model.leftArm.xRot = Mth.lerp(coil, model.leftArm.xRot, 1.2f);
        model.rightArm.zRot = 0.35f * coil;
        model.leftArm.zRot = -0.35f * coil;
        model.rightLeg.xRot = -0.4f * coil;
        model.leftLeg.xRot = -0.4f * coil;
      }
    }

    // the outer skin layers copy the parts they sit on
    model.hat.copyFrom(model.head);
    model.jacket.copyFrom(model.body);
    model.rightSleeve.copyFrom(model.rightArm);
    model.leftSleeve.copyFrom(model.leftArm);
    model.rightPants.copyFrom(model.rightLeg);
    model.leftPants.copyFrom(model.leftLeg);
  }

  /**
   * Puts the parts back where vanilla has them when standing
   */
  private static void resetCrouch(PlayerModel<?> model) {
    model.body.xRot = 0f;
    model.body.y = 0f;
    model.head.y = 0f;
    model.rightArm.y = 2f;
    model.leftArm.y = 2f;
    model.rightLeg.y = 12f;
    model.leftLeg.y = 12f;
    model.rightLeg.z = 0.1f;
    model.leftLeg.z = 0.1f;
  }

  private static float smoothstep(float edge0, float edge1, float x) {
    float t = Mth.clamp((x - edge0) / (edge1 - edge0), 0f, 1f);
    return t * t * (3f - 2f * t);
  }
}
