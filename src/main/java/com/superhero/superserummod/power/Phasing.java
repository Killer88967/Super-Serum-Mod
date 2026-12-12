package com.superhero.superserummod.power;

import com.superhero.superserummod.registry.ModAttachments;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Phasing: walls stop colliding with you, the floor stays solid unless you sneak */
public final class Phasing {
  private static final float EXHAUSTION = 0.04f; // per tick, about twice sprinting

  // turned off while inside a block - switch off once they walk out (server only)
  private static final Set<UUID> PENDING_OFF = new HashSet<>();

  private Phasing() {}

  public static boolean isPhasing(Player player) {
    return player
      .getData(ModAttachments.POWERS)
      .isSpeedAbilityActive(SpeedAbility.PHASING);
  }

  /** Called from BlockStateBaseMixin for every block a phasing player could collide with */
  public static boolean canPhaseThrough(
    Player player,
    BlockState state,
    BlockGetter level,
    BlockPos pos
  ) {
    if (!isPhasing(player) || state.getDestroySpeed(level, pos) < 0) {
      return false; // bedrock, barriers, etc. stay solid
    }
    // blocks below our feet are the floor - keep standing on it unless we sneak
    boolean floor = pos.getY() < Mth.floor(player.getY() + 1.0E-3);
    return !floor || player.isShiftKeyDown();
  }

  /** Overlapping a solid block, using normal (non-phasing) collision */
  public static boolean isStuck(Player player) {
    return !player
      .level()
      .noCollision(null, player.getBoundingBox().deflate(1.0E-3));
  }

  /** @return true if it was turned off now, false if it has to wait until we're out of the wall */
  public static boolean tryStop(ServerPlayer player) {
    if (isStuck(player)) {
      PENDING_OFF.add(player.getUUID());
      player.displayClientMessage(
        Component.translatable("message.superserummod.phasing_stuck"),
        true
      );
      return false;
    }
    PENDING_OFF.remove(player.getUUID());
    return true;
  }

  /** Server, every tick */
  public static void tick(ServerPlayer player) {
    if (!isPhasing(player)) {
      PENDING_OFF.remove(player.getUUID());
      return;
    }
    player.causeFoodExhaustion(EXHAUSTION);
    if (PENDING_OFF.contains(player.getUUID()) && !isStuck(player)) {
      SpeedAbilities.setActive(player, SpeedAbility.PHASING, false);
    }
  }

  public static void onIncomingDamage(
    ServerPlayer player,
    LivingIncomingDamageEvent event
  ) {
    if (event.getSource().is(DamageTypes.IN_WALL) && isPhasing(player)) {
      event.setCanceled(true); // no suffocating inside blocks
    }
  }
}
