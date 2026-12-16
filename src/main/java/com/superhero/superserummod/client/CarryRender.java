package com.superhero.superserummod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.superhero.superserummod.power.CarryPose;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import org.joml.Quaternionf;

/** Makes carried mobs face the right way, stop walking, and lie on their back overhead */
public final class CarryRender {
  private static final Set<LivingEntity> FLIPPED = Collections.newSetFromMap(
    new IdentityHashMap<>()
  );

  private CarryRender() {}

  public static void onRenderPre(RenderLivingEvent.Pre<?, ?> event) {
    LivingEntity mob = event.getEntity();
    if (!(mob.getVehicle() instanceof Player player)) {
      return;
    }
    CarryPose pose = CarryPose.of(mob);
    float playerYaw = Mth.rotLerp(
      event.getPartialTick(),
      player.yBodyRotO,
      player.yBodyRot
    );
    float yaw = playerYaw + pose.yawOffset();
    mob.yBodyRot = yaw;
    mob.yBodyRotO = yaw;
    mob.yHeadRot = yaw;
    mob.yHeadRotO = yaw;
    mob.setXRot(0);
    mob.xRotO = 0;
    mob.walkAnimation.setSpeed(0); // no running in mid-air

    if (pose == CarryPose.OVERHEAD) {
      PoseStack poseStack = event.getPoseStack();
      poseStack.pushPose();
      poseStack.translate(0, mob.getBbHeight(), 0);
      float r = playerYaw * Mth.DEG_TO_RAD;
      // roll it onto its back around the direction the player faces
      poseStack.mulPose(
        new Quaternionf().rotateAxis(Mth.PI, -Mth.sin(r), 0, Mth.cos(r))
      );
      FLIPPED.add(mob);
    }
  }

  public static void onRenderPost(RenderLivingEvent.Post<?, ?> event) {
    if (FLIPPED.remove(event.getEntity())) {
      event.getPoseStack().popPose();
    }
  }
}
