package com.superhero.superserummod.power;

import com.superhero.superserummod.registry.ModAttachments;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Flying fast tucks the player into a crawl-sized box so they fit through 1x1 gaps.
 * They stay small until there's room to stand again.
 */
public final class FlightDimensions {

  private static final EntityDimensions STREAMLINED = EntityDimensions.scalable(
    0.6F,
    0.6F
  ).withEyeHeight(0.4F);

  // client and server players both live here in singleplayer, so it has to be thread safe
  private static final Map<Player, Boolean> SMALL = Collections.synchronizedMap(
    new WeakHashMap<>()
  );

  private FlightDimensions() {}

  public static boolean isFlying(Player player) {
    return (
      player.getData(ModAttachments.POWERS).isActive(Power.FLIGHT) &&
      !player.isSpectator() &&
      !player.isPassenger() &&
      !player.isFallFlying()
    );
  }

  public static void onPlayerTick(PlayerTickEvent.Post event) {
    update(event.getEntity());
  }

  /** Keeps the hitbox matching what it should be, every tick */
  public static void update(Player player) {
    if (!player.isAddedToLevel()) {
      return;
    }
    boolean small = shouldBeSmall(player);
    Boolean was = SMALL.put(player, small);

    if (was != null && was && !small && player.getPose() != Pose.STANDING) {
      player.setPose(Pose.STANDING);
    }

    EntityDimensions expected = small
      ? STREAMLINED
      : player.getDimensions(player.getPose());
    if (
      Math.abs(player.getBbHeight() - expected.height()) > 1.0E-3F ||
      Math.abs(player.getBbWidth() - expected.width()) > 1.0E-3F
    ) {
      player.refreshDimensions();
    }
  }

  private static boolean shouldBeSmall(Player player) {
    if (!isFlying(player)) {
      return false;
    }
    if (player.getData(ModAttachments.STREAMLINED)) {
      return true;
    }
    // slowed down inside a tunnel - stay small until there's room to stand
    AABB standing = player
      .getDimensions(Pose.STANDING)
      .makeBoundingBox(player.position())
      .deflate(1.0E-7);
    return !player.level().noCollision(player, standing);
  }

  public static void onEntitySize(EntityEvent.Size event) {
    if (
      event.getEntity() instanceof Player player &&
      SMALL.getOrDefault(player, false)
    ) {
      event.setNewSize(STREAMLINED);
    }
  }
}
