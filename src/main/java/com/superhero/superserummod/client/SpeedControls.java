package com.superhero.superserummod.client;

import com.superhero.superserummod.network.SpeedLevelPayload;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.registry.ModAttachments;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Speed level: = / - keys, or hold Left Alt and scroll */
public final class SpeedControls {
  private SpeedControls() {}

  private static boolean ownsSpeed() {
    Minecraft mc = Minecraft.getInstance();
    return (
      mc.player != null &&
      mc.player.getData(ModAttachments.POWERS).has(Power.SUPER_SPEED)
    );
  }

  public static void onClientTick(ClientTickEvent.Post event) {
    int change = 0;
    while (ModKeyMappings.SPEED_UP.consumeClick()) {
      change++;
    }
    while (ModKeyMappings.SPEED_DOWN.consumeClick()) {
      change--;
    }
    send(change);
  }

  public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
    Minecraft mc = Minecraft.getInstance();
    if (
      mc.screen != null || !ModKeyMappings.SPEED_SCROLL.isDown() || !ownsSpeed()
    ) {
      return;
    }
    double delta = event.getScrollDeltaY();
    if (delta != 0) {
      send(delta > 0 ? 1 : -1);
      event.setCanceled(true); // don't also scroll the hotbar
    }
  }

  private static void send(int change) {
    if (change != 0 && ownsSpeed()) {
      PacketDistributor.sendToServer(new SpeedLevelPayload(change));
    }
  }
}
