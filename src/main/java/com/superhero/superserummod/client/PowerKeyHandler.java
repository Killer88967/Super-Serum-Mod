package com.superhero.superserummod.client;

import com.superhero.superserummod.network.PowerKeyPayload;
import com.superhero.superserummod.power.PlayerPowers;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Sends a packet whenever an ability key changes between pressed and released */
public final class PowerKeyHandler {
  private static final boolean[] wasDown = new boolean[PlayerPowers.SLOT_COUNT];

  private PowerKeyHandler() {}

  public static void onClientTick(ClientTickEvent.Post event) {
    if (Minecraft.getInstance().player == null) {
      Arrays.fill(wasDown, false);
      return;
    }
    for (int i = 0; i < PlayerPowers.SLOT_COUNT; i++) {
      // opening a screen releases all keys, so we always get the release too
      boolean down = ModKeyMappings.SLOTS[i].isDown();
      if (down != wasDown[i]) {
        wasDown[i] = down;
        PacketDistributor.sendToServer(new PowerKeyPayload(i, down));
      }
    }
  }
}
