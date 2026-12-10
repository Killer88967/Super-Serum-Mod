package com.superhero.superserummod.power;

import com.superhero.superserummod.network.ModNetworking;
import com.superhero.superserummod.registry.ModAttachments;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;

/** Server-side handling of ability keys and switching powers on/off */
public final class PowerActivation {
  private PowerActivation() {}

  public static void onKey(
    ServerPlayer player,
    int slotIndex,
    boolean pressed
  ) {
    PlayerPowers powers = player.getData(ModAttachments.POWERS);
    Optional<Power> slot = powers.slot(slotIndex);
    if (slot.isEmpty()) {
      return;
    }
    Power power = slot.get();

    switch (power.activation()) {
      case TOGGLE -> {
        if (pressed) {
          setActive(player, power, !powers.isActive(power));
        }
      }
      case HOLD -> setActive(player, power, pressed);
      case CHARGE -> {
        if (pressed) {
          powers.startCharge(power, player.tickCount);
          setActive(player, power, true);
        } else if (powers.isActive(power)) {
          PowerBehavior behavior = PowerBehaviors.get(power);
          int ticks = Math.min(
            player.tickCount - powers.chargeStart(power),
            behavior.maxChargeTicks()
          );
          setActive(player, power, false);
          behavior.onChargeRelease(player, ticks);
        }
      }
    }
  }

  public static void setActive(ServerPlayer player, Power power, boolean on) {
    PlayerPowers powers = player.getData(ModAttachments.POWERS);
    if (powers.isActive(power) == on || (on && !powers.has(power))) {
      return;
    }
    powers.setActive(power, on);
    PowerBehavior behavior = PowerBehaviors.get(power);
    if (on) {
      behavior.onActivate(player);
    } else {
      behavior.onDeactivate(player);
    }
    ModNetworking.syncPowers(player);
  }

  public static void deactivateAll(ServerPlayer player) {
    for (Power power : List.copyOf(
      player.getData(ModAttachments.POWERS).active()
    )) {
      setActive(player, power, false);
    }
  }

  public static void tick(ServerPlayer player) {
    for (Power power : List.copyOf(
      player.getData(ModAttachments.POWERS).active()
    )) {
      PowerBehaviors.get(power).tickServer(player);
    }
  }
}
