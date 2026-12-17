package com.superhero.superserummod.power;

import com.superhero.superserummod.entity.TimeRemnant;
import com.superhero.superserummod.registry.ModEntities;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Speed wheel: one Time Remnant per player, 60 s max, 60 s cooldown after it leaves */
public final class TimeRemnants {
  private static final int COOLDOWN_TICKS = 1200;
  private static final Map<UUID, TimeRemnant> ACTIVE = new HashMap<>();
  private static final Map<UUID, Long> READY_AT = new HashMap<>();

  private TimeRemnants() {}

  /** Summon one, or send the current one away */
  public static void use(ServerPlayer player) {
    TimeRemnant current = get(player);
    if (current != null) {
      vanish(current);
      return;
    }
    long now = player.level().getGameTime();
    long readyAt = READY_AT.getOrDefault(player.getUUID(), 0L);
    if (now < readyAt) {
      player.displayClientMessage(
        Component.translatable(
          "message.superserummod.remnant_cooldown",
          (readyAt - now + 19) / 20
        ),
        true
      );
      return;
    }
    ServerLevel level = player.serverLevel();
    TimeRemnant remnant = ModEntities.TIME_REMNANT.get().create(level);
    if (remnant == null) {
      return;
    }
    Vec3 pos = player
      .position()
      .add(Vec3.directionFromRotation(0, player.getYRot() - 90).scale(1.5));
    remnant.moveTo(pos.x, pos.y, pos.z, player.getYRot(), 0);
    if (!level.noCollision(remnant)) {
      remnant.moveTo(
        player.getX(),
        player.getY(),
        player.getZ(),
        player.getYRot(),
        0
      );
    }
    remnant.setYHeadRot(player.getYHeadRot());
    remnant.setOwner(player.getUUID());
    level.addFreshEntity(remnant);
    ACTIVE.put(player.getUUID(), remnant);
    effects(level, remnant.position(), SoundEvents.ILLUSIONER_MIRROR_MOVE);
  }

  @Nullable
  public static TimeRemnant get(Player player) {
    TimeRemnant remnant = ACTIVE.get(player.getUUID());
    if (remnant != null && remnant.isRemoved()) {
      ACTIVE.remove(player.getUUID());
      return null;
    }
    return remnant;
  }

  public static void vanish(TimeRemnant remnant) {
    if (remnant.level() instanceof ServerLevel level) {
      effects(level, remnant.position(), SoundEvents.ILLUSIONER_PREPARE_MIRROR);
    }
    remnant.discard();
    ended(remnant);
  }

  public static void onDied(TimeRemnant remnant) {
    ended(remnant);
  }

  public static void clear(ServerPlayer player) {
    TimeRemnant remnant = get(player);
    if (remnant != null) {
      vanish(remnant);
    }
  }

  private static void ended(TimeRemnant remnant) {
    UUID owner = remnant.getOwnerUUID();
    if (owner == null) {
      return;
    }
    ACTIVE.remove(owner, remnant);
    READY_AT.put(owner, remnant.level().getGameTime() + COOLDOWN_TICKS);
  }

  private static void effects(ServerLevel level, Vec3 pos, SoundEvent sound) {
    level.sendParticles(
      ParticleTypes.REVERSE_PORTAL,
      pos.x,
      pos.y + 1,
      pos.z,
      40,
      0.3,
      0.8,
      0.3,
      0.05
    );
    level.sendParticles(
      ParticleTypes.ELECTRIC_SPARK,
      pos.x,
      pos.y + 1,
      pos.z,
      15,
      0.3,
      0.8,
      0.3,
      0.1
    );
    level.playSound(
      null,
      pos.x,
      pos.y,
      pos.z,
      sound,
      SoundSource.PLAYERS,
      1f,
      1.2f
    );
  }
}
