
package com.superhero.superserummod.power;

import com.superhero.superserummod.registry.ModAttachments;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Changes the player's collision dimensions while flight is active.
 * <p>
 * Minecraft hitboxes remain axis-aligned. This gives flying players
 * a shorter, wider collision box without changing their rendered pose.
 */
public final class FlightDimensions {

  private static final EntityDimensions FLIGHT_DIMENSIONS =
          EntityDimensions.scalable(0.9F, 0.9F);

  private static final Map<Player, Boolean> LAST_FLIGHT_STATE =
          new WeakHashMap<>();

  private FlightDimensions() {}

  public static void onPlayerTick(PlayerTickEvent.Post event) {
    Player player = event.getEntity();

    if (!player.isAddedToLevel()) {
      return;
    }

    boolean flying = isFlying(player);
    Boolean previous = LAST_FLIGHT_STATE.put(player, flying);

    if (previous == null || previous != flying) {
      player.refreshDimensions();
    }
  }

  public static void onEntitySize(EntityEvent.Size event) {
    if (!(event.getEntity() instanceof Player player)) {
      return;
    }

    if (!player.isAddedToLevel() || !isFlying(player)) {
      return;
    }

    event.setNewSize(FLIGHT_DIMENSIONS);
  }

  private static boolean isFlying(Player player) {
    return (
            player.getData(ModAttachments.POWERS).isActive(Power.FLIGHT) &&
                    !player.isSpectator() &&
                    !player.isPassenger() &&
                    !player.isFallFlying()
    );
  }
}
