package com.superhero.superserummod.power;

import net.minecraft.server.level.ServerPlayer;

/** What a power actually does. Every method is optional. All run on the server. */
public interface PowerBehavior {
  /** Toggle/hold/charge power switched on (for charge: started charging) */
  default void onActivate(ServerPlayer player) {}

  /** Switched off, also called on death, logout and when the power is removed */
  default void onDeactivate(ServerPlayer player) {}

  /** Every tick while switched on (for charge: while charging) */
  default void tickServer(ServerPlayer player) {}

  /** Charge powers only: key released after chargeTicks (already capped at maxChargeTicks) */
  default void onChargeRelease(ServerPlayer player, int chargeTicks) {}

  default int maxChargeTicks() {
    return 40; // 2 seconds
  }
}
