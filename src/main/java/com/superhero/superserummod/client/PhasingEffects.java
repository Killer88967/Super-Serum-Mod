package com.superhero.superserummod.client;

import com.superhero.superserummod.power.Phasing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/** Phasing visuals: vibrating model, sparks, and no "inside a block" overlay */
public final class PhasingEffects {
  private static final float JITTER = 0.08f;
  private static final RandomSource RANDOM = RandomSource.create();

  private static boolean pushed;

  private PhasingEffects() {}

  public static void onClientTick(ClientTickEvent.Post event) {
    ClientLevel level = Minecraft.getInstance().level;
    if (level == null || Minecraft.getInstance().isPaused()) {
      return;
    }
    for (Player player : level.players()) {
      if (Phasing.isPhasing(player) && RANDOM.nextInt(2) == 0) {
        level.addParticle(
          ParticleTypes.ELECTRIC_SPARK,
          player.getRandomX(0.6),
          player.getRandomY(),
          player.getRandomZ(0.6),
          0,
          0,
          0
        );
      }
    }
  }

  /** Shake the model a little every frame */
  public static void onRenderPre(RenderPlayerEvent.Pre event) {
    if (Phasing.isPhasing(event.getEntity())) {
      event.getPoseStack().pushPose();
      event
        .getPoseStack()
        .translate(
          (RANDOM.nextFloat() - 0.5f) * JITTER,
          0,
          (RANDOM.nextFloat() - 0.5f) * JITTER
        );
      pushed = true;
    }
  }

  public static void onRenderPost(RenderPlayerEvent.Post event) {
    if (pushed) {
      event.getPoseStack().popPose();
      pushed = false;
    }
  }

  /** No dark block texture over the screen while inside walls */
  public static void onBlockOverlay(RenderBlockScreenEffectEvent event) {
    if (
      event.getOverlayType() ==
        RenderBlockScreenEffectEvent.OverlayType.BLOCK &&
      Phasing.isPhasing(event.getPlayer())
    ) {
      event.setCanceled(true);
    }
  }
}
