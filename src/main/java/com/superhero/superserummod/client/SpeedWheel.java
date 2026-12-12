package com.superhero.superserummod.client;

import com.superhero.superserummod.network.SpeedAbilityPayload;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.power.SpeedAbility;
import com.superhero.superserummod.registry.ModAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Hold the wheel key to open the speedster wheel, tap it to reuse the last ability */
public final class SpeedWheel {
  private static final int HOLD_TICKS = 5; // shorter than this counts as a tap

  private static int heldTicks;
  private static SpeedAbility last;

  private SpeedWheel() {}

  public static boolean canUse(Player player) {
    return (
      player != null &&
      player.getData(ModAttachments.POWERS).isActive(Power.SUPER_SPEED)
    );
  }

  public static void onClientTick(ClientTickEvent.Post event) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.player == null) {
      heldTicks = 0;
      return;
    }

    if (ModKeyMappings.SPEED_WHEEL.isDown()) {
      heldTicks++;
      if (heldTicks == HOLD_TICKS && mc.screen == null && canUse(mc.player)) {
        mc.setScreen(new SpeedWheelScreen()); // opening a screen releases the key, the screen handles the release
      }
    } else {
      if (
        heldTicks > 0 &&
        heldTicks < HOLD_TICKS &&
        last != null &&
        canUse(mc.player)
      ) {
        use(last); // tap
      }
      heldTicks = 0;
    }
  }

  public static void use(SpeedAbility ability) {
    last = ability;
    PacketDistributor.sendToServer(new SpeedAbilityPayload(ability));
  }
}
