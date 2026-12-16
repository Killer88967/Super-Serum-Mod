package com.superhero.superserummod.client;

import com.superhero.superserummod.network.ThrowPayload;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.registry.ModAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Right-click with an empty hand while carrying a mob throws it */
public final class StrengthControls {
  private StrengthControls() {}

  public static void onInteract(InputEvent.InteractionKeyMappingTriggered event) {
    if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND) {
      return;
    }
    LocalPlayer player = Minecraft.getInstance().player;
    if (player == null || !player.getMainHandItem().isEmpty()
      || !(player.getFirstPassenger() instanceof LivingEntity)
      || !player.getData(ModAttachments.POWERS).isActive(Power.SUPER_STRENGTH)) {
      return;
    }
    event.setCanceled(true);
    event.setSwingHand(true);
    PacketDistributor.sendToServer(ThrowPayload.INSTANCE);
  }
}
