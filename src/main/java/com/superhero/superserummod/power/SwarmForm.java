package com.superhero.superserummod.power;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.network.ModNetworking;
import com.superhero.superserummod.registry.ModAttachments;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.EntityEvent;

/** Scattering into a swarm: tiny hitbox, faster, no fall damage. Reforms only where there's room. */
public final class SwarmForm {
  public static final EntityDimensions SCATTERED_SIZE =
    EntityDimensions.scalable(0.6f, 0.5f).withEyeHeight(0.3f);
  private static final ResourceLocation SPEED_ID =
    ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, "swarm_speed");
  private static final double SPEED_BONUS = 0.3;
  private static final float EXHAUSTION = 0.02f;
  private static final Set<UUID> WANTS_REFORM = new HashSet<>();

  private SwarmForm() {}

  public static boolean isScattered(Player player) {
    return (
      player.hasData(ModAttachments.SCATTERED) &&
      player.getData(ModAttachments.SCATTERED)
    );
  }

  /** The scatter key */
  public static void toggle(ServerPlayer player) {
    if (isScattered(player)) {
      tryReform(player);
      return;
    }
    if (
      !player.getData(ModAttachments.POWERS).isActive(Power.SWARM) ||
      player.isSpectator()
    ) {
      player.displayClientMessage(
        Component.translatable("message.superserummod.swarm_needs_power"),
        true
      );
      return;
    }
    set(player, true);
  }

  public static void tryReform(ServerPlayer player) {
    if (hasRoom(player)) {
      WANTS_REFORM.remove(player.getUUID());
      set(player, false);
    } else {
      WANTS_REFORM.add(player.getUUID());
      player.displayClientMessage(
        Component.translatable("message.superserummod.swarm_no_room"),
        true
      );
    }
  }

  /** Server, every tick */
  public static void tick(ServerPlayer player) {
    if (!isScattered(player)) {
      WANTS_REFORM.remove(player.getUUID());
      return;
    }
    player.resetFallDistance(); // a cloud doesn't get hurt by falling
    player.causeFoodExhaustion(EXHAUSTION);
    boolean powerOn = player
      .getData(ModAttachments.POWERS)
      .isActive(Power.SWARM);
    if (
      (!powerOn || WANTS_REFORM.contains(player.getUUID())) && hasRoom(player)
    ) {
      WANTS_REFORM.remove(player.getUUID());
      set(player, false);
    }
  }

  /** Logout: drop it right away */
  public static void clear(ServerPlayer player) {
    WANTS_REFORM.remove(player.getUUID());
    if (isScattered(player)) {
      set(player, false);
    }
  }

  static boolean hasRoom(Player player) {
    AABB standing = player
      .getDimensions(Pose.STANDING)
      .makeBoundingBox(player.position())
      .deflate(1.0E-7);
    return player.level().noCollision(player, standing);
  }

  private static void set(ServerPlayer player, boolean scattered) {
    player.setData(ModAttachments.SCATTERED, scattered);
    AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
    if (speed != null) {
      if (scattered) {
        speed.addOrUpdateTransientModifier(
          new AttributeModifier(
            SPEED_ID,
            SPEED_BONUS,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
          )
        );
      } else {
        speed.removeModifier(SPEED_ID);
      }
    }
    player.refreshDimensions();
    player
      .level()
      .playSound(
        null,
        player.getX(),
        player.getY(),
        player.getZ(),
        scattered
          ? SoundEvents.AMETHYST_BLOCK_BREAK
          : SoundEvents.AMETHYST_BLOCK_PLACE,
        SoundSource.PLAYERS,
        0.8f,
        scattered ? 1.6f : 1.3f
      );
    ModNetworking.syncSwarm(player);
  }

  /** Both sides */
  public static void onEntitySize(EntityEvent.Size event) {
    if (event.getEntity() instanceof Player player && isScattered(player)) {
      event.setNewSize(SCATTERED_SIZE);
    }
  }
}
