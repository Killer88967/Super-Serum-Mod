package com.superhero.superserummod.client;

import com.superhero.superserummod.network.SwarmScatterPayload;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.power.SwarmForm;
import com.superhero.superserummod.registry.ModAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Scatter key, wall crawling, and no hands while scattered */
public final class SwarmControls {
  private static final double CLIMB_SPEED = 0.2;

  private SwarmControls() {}

  public static void onClientTick(ClientTickEvent.Post event) {
    LocalPlayer player = Minecraft.getInstance().player;
    while (ModKeyMappings.SWARM_SCATTER.consumeClick()) {
      if (
        player != null &&
        (SwarmForm.isScattered(player) ||
          player.getData(ModAttachments.POWERS).isActive(Power.SWARM))
      ) {
        PacketDistributor.sendToServer(SwarmScatterPayload.INSTANCE);
      }
    }
  }

  /** Crawl up walls while scattered */
  public static void onPlayerTick(PlayerTickEvent.Pre event) {
    if (
      event.getEntity() instanceof LocalPlayer player &&
      SwarmForm.isScattered(player) &&
      player.horizontalCollision &&
      (player.zza != 0 || player.xxa != 0)
    ) {
      Vec3 motion = player.getDeltaMovement();
      player.setDeltaMovement(motion.x, CLIMB_SPEED, motion.z);
    }
  }

  /** A cloud has no hands */
  public static void onInteract(
    InputEvent.InteractionKeyMappingTriggered event
  ) {
    LocalPlayer player = Minecraft.getInstance().player;
    if (player != null && SwarmForm.isScattered(player)) {
      event.setCanceled(true);
      event.setSwingHand(false);
    }
  }
}
