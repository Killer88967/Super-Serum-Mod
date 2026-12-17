package com.superhero.superserummod.client.swarm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.registry.ModAttachments;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/** Runs every player's swarm transformation and draws the voxels */
public final class SwarmRenderer {
  private static final ResourceLocation WHITE =
    ResourceLocation.fromNamespaceAndPath(
      SuperSerumMod.MODID,
      "textures/misc/white.png"
    );
  private static final Map<UUID, SwarmCloud> CLOUDS = new HashMap<>();
  private static ClientLevel trackedLevel;
  private static long lastFrame;

  private SwarmRenderer() {}

  public static String debugInfo(Player player) {
    SwarmCloud cloud = CLOUDS.get(player.getUUID());
    return cloud == null
      ? "none"
      : cloud.phase + ", " + cloud.body.count + "voxels";
  }

  public static boolean hides(Player player) {
    SwarmCloud cloud = CLOUDS.get(player.getUUID());
    return cloud != null && cloud.hidesPlayer();
  }

  public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
    if (!BodyScanner.isScanning() && hides(event.getEntity())) {
      event.setCanceled(true);
    }
  }

  public static void onRenderHand(RenderHandEvent event) {
    Player player = Minecraft.getInstance().player;
    if (player != null && hides(player)) {
      event.setCanceled(true);
    }
  }

  public static void onRenderLevelStage(RenderLevelStageEvent event) {
    if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
      return;
    }
    Minecraft mc = Minecraft.getInstance();
    ClientLevel level = mc.level;
    if (level != trackedLevel) {
      CLOUDS.clear();
      SkinPixels.clear();
      trackedLevel = level;
    }
    if (level == null) {
      return;
    }

    long now = System.nanoTime();
    float dt = lastFrame == 0 ? 0 : Math.min((now - lastFrame) / 1.0E9f, 0.05f);
    lastFrame = now;
    if (mc.isPaused()) {
      dt = 0;
    }
    float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);

    PoseStack poseStack = event.getPoseStack();
    Vec3 camera = event.getCamera().getPosition();
    poseStack.pushPose();
    poseStack.translate(-camera.x, -camera.y, -camera.z);
    MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
    RenderType type = RenderType.entityCutoutNoCull(WHITE);
    VertexConsumer vertices = null;

    Set<UUID> present = new HashSet<>();
    for (AbstractClientPlayer player : level.players()) {
      UUID id = player.getUUID();
      present.add(id);
      boolean active =
        player.getData(ModAttachments.POWERS).isActive(Power.SWARM) &&
        !player.isSpectator();
      SwarmCloud cloud = CLOUDS.get(id);
      if (cloud != null && cloud.phase == SwarmCloud.Phase.DONE) {
        CLOUDS.remove(id); // finished last frame, the player shows from now on
        cloud = null;
      }
      Vec3 feet = player.getPosition(partial);

      if (active) {
        if (cloud == null || cloud.phase == SwarmCloud.Phase.DONE) {
          VoxelBody body = BodyScanner.scan(player, partial);
          if (body != null) {
            cloud = new SwarmCloud(body, feet);
            CLOUDS.put(id, cloud);
          }
        } else if (cloud.phase == SwarmCloud.Phase.MORPH_OUT) {
          cloud.resume();
        }
      } else if (
        cloud != null &&
        (cloud.phase == SwarmCloud.Phase.MORPH_IN ||
          cloud.phase == SwarmCloud.Phase.SWARM)
      ) {
        VoxelBody shape = BodyScanner.scan(player, partial);
        cloud.startReturn(shape != null ? shape : cloud.body);
      }

      if (cloud == null) {
        continue;
      }
      cloud.update(dt, feet);
      boolean firstPerson =
        player == mc.player && mc.options.getCameraType().isFirstPerson();
      if (!firstPerson) {
        if (vertices == null) {
          vertices = buffers.getBuffer(type);
        }
        int light = LevelRenderer.getLightColor(
          level,
          BlockPos.containing(feet.add(0, 0.5, 0))
        );
        VoxelDrawer.draw(poseStack.last(), vertices, cloud, light);
      }
    }
    CLOUDS.keySet().removeIf(id -> !present.contains(id));

    if (vertices != null) {
      buffers.endBatch(type);
    }
    poseStack.popPose();
  }
}
