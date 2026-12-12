package com.superhero.superserummod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.superhero.superserummod.client.FlightPose;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.registry.ModAttachments;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * Client-side rendering for the flight vapor cone and sonic-boom shockwave.
 */
public final class SonicBoomRenderer {
  private static final double BOOM_SPEED = 2.0;
  private static final double RESET_SPEED = BOOM_SPEED * 0.7;
  private static final int SHOCKWAVE_DURATION = 10;

  private static final Map<UUID, ShockwaveState> STATES = new HashMap<>();

  private static ClientLevel trackedLevel;

  private static final class ShockwaveState {

    boolean aboveThreshold;
    int startTick = -1;
    Vec3 direction = Vec3.ZERO;
  }

  private SonicBoomRenderer() {}

  public static void onRenderLevelStage(RenderLevelStageEvent event) {
    if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
      return;
    }

    Minecraft minecraft = Minecraft.getInstance();
    ClientLevel level = minecraft.level;

    if (level == null) {
      STATES.clear();
      trackedLevel = null;
      return;
    }

    if (trackedLevel != level) {
      STATES.clear();
      trackedLevel = level;
    }

    PoseStack poseStack = event.getPoseStack();
    float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
    Vec3 cameraPosition = event.getCamera().getPosition();

    poseStack.pushPose();
    poseStack.translate(
      -cameraPosition.x,
      -cameraPosition.y,
      -cameraPosition.z
    );

    MultiBufferSource.BufferSource buffers = minecraft
      .renderBuffers()
      .bufferSource();

    RenderType renderType = RenderType.lightning();
    VertexConsumer vertices = null;

    Set<UUID> presentPlayers = new HashSet<>();

    for (Player player : level.players()) {
      if (player.isRemoved()) {
        continue;
      }

      UUID uuid = player.getUUID();
      presentPlayers.add(uuid);

      ShockwaveState state = STATES.computeIfAbsent(uuid, ignored ->
        new ShockwaveState()
      );

      if (!isFlying(player)) {
        state.aboveThreshold = false;
        state.startTick = -1;
        state.direction = Vec3.ZERO;
        continue;
      }

      Vec3 motion = player.position().subtract(player.xo, player.yo, player.zo);
      double speed = motion.length();

      if (speed < RESET_SPEED) {
        state.aboveThreshold = false;
      }

      // Detect the transition into sonic speed.
      if (speed > BOOM_SPEED && !state.aboveThreshold) {
        state.aboveThreshold = true;
        state.startTick = player.tickCount;
        state.direction = motion.normalize();
      }

      if (speed > BOOM_SPEED && motion.lengthSqr() > 1.0E-5) {
        state.direction = motion.normalize();

        // hidden in first person, the camera would be inside it
        boolean firstPerson =
          player == minecraft.player &&
          minecraft.options.getCameraType().isFirstPerson();
        if (!firstPerson) {
          if (vertices == null) {
            vertices = buffers.getBuffer(renderType);
          }
          Vec3 center = player
            .getPosition(partial)
            .add(0, FlightPose.pivotHeight(player, partial), 0);
          SonicBoomMesh.renderCone(
            poseStack,
            vertices,
            center,
            FlightPose.bodyAxis(player, partial),
            speed
          );
        }
      }

      // Render the shockwave independently of the current speed.
      if (state.startTick >= 0 && state.direction.lengthSqr() > 1.0E-5) {
        int age = player.tickCount - state.startTick;

        if (age >= 0 && age < SHOCKWAVE_DURATION) {
          if (vertices == null) {
            vertices = buffers.getBuffer(renderType);
          }

          float progress = (age + partial) / SHOCKWAVE_DURATION;

          Vec3 origin = player
            .getPosition(partial)
            .add(0, FlightPose.pivotHeight(player, partial), 0);

          SonicBoomMesh.renderShockwave(
            poseStack,
            vertices,
            origin,
            state.direction,
            progress
          );
        } else if (age >= SHOCKWAVE_DURATION) {
          state.startTick = -1;
        }
      }
    }

    STATES.keySet().removeIf(uuid -> !presentPlayers.contains(uuid));

    if (vertices != null) {
      buffers.endBatch(renderType);
    }

    poseStack.popPose();
  }

  private static boolean isFlying(Player player) {
    return (
      player.getData(ModAttachments.POWERS).isActive(Power.FLIGHT) &&
      !player.isSpectator() &&
      !player.isPassenger() &&
      !player.isFallFlying()
    );
  }
}
