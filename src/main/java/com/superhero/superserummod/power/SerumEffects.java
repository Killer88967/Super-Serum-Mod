package com.superhero.superserummod.power;

import com.superhero.superserummod.component.SerumContents;
import com.superhero.superserummod.network.ModNetworking;
import com.superhero.superserummod.registry.ModAttachments;
import com.superhero.superserummod.registry.ModDataComponents;
import com.superhero.superserummod.registry.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

/** What happens when a serum is injected */
public final class SerumEffects {
  public static final int MAX_POWERS = PlayerPowers.SLOT_COUNT;
  private static final int BOTCH_MIN_TICKS = 12000; // 10 minutes
  private static final int BOTCH_MAX_TICKS = 24000; // 20 minutes

  public enum Result {
    GAINED(true),
    ALREADY_HAVE(false),
    BOTCHED(true),
    OVERLOAD(true),
    NEUTRALIZED(true),
    INVALID(false);

    private final boolean consumed;

    Result(boolean consumed) {
      this.consumed = consumed;
    }

    /** Whether the serum gets used up */
    public boolean consumed() {
      return consumed;
    }
  }

  private SerumEffects() {}

  public static Result inject(ServerPlayer player, ItemStack serum) {
    PlayerPowers powers = player.getData(ModAttachments.POWERS);

    if (serum.is(ModItems.NEUTRALIZER_SERUM.get())) {
      PowerActivation.deactivateAll(player);
      powers.clear();
      player.removeAllEffects(); // also clears botch debuffs
      ModNetworking.syncPowers(player);
      message(player, "neutralized");
      return Result.NEUTRALIZED;
    }

    SerumContents contents = serum.get(ModDataComponents.SERUM.get());
    if (contents == null) {
      return Result.INVALID;
    }
    if (contents.botched()) {
      applyBotch(player);
      message(player, "botched");
      return Result.BOTCHED;
    }
    if (powers.has(contents.power())) {
      message(player, "already_have", contents.power().displayName());
      return Result.ALREADY_HAVE;
    }
    if (powers.owned().size() >= MAX_POWERS) {
      applyBotch(player);
      message(player, "overload");
      return Result.OVERLOAD;
    }

    powers.grant(contents.power());
    ModNetworking.syncPowers(player);
    player
      .level()
      .playSound(
        null,
        player.getX(),
        player.getY(),
        player.getZ(),
        SoundEvents.PLAYER_LEVELUP,
        SoundSource.PLAYERS,
        0.8f,
        1.4f
      );
    message(player, "gained", contents.power().displayName());
    return Result.GAINED;
  }

  /** 10-20 minutes of nasty effects, one of five random combos */
  private static void applyBotch(ServerPlayer player) {
    RandomSource random = player.getRandom();
    int duration =
      BOTCH_MIN_TICKS + random.nextInt(BOTCH_MAX_TICKS - BOTCH_MIN_TICKS + 1);
    switch (random.nextInt(5)) {
      case 0 -> {
        effect(player, MobEffects.WEAKNESS, duration, 1);
        effect(player, MobEffects.DIG_SLOWDOWN, duration, 0);
      }
      case 1 -> {
        effect(player, MobEffects.MOVEMENT_SLOWDOWN, duration, 1);
        effect(player, MobEffects.HUNGER, duration, 0);
      }
      case 2 -> {
        effect(player, MobEffects.CONFUSION, 600, 0); // nausea for a long time is unbearable, keep it short
        effect(player, MobEffects.BLINDNESS, 200, 0);
        effect(player, MobEffects.WEAKNESS, duration, 0);
      }
      case 3 -> {
        effect(player, MobEffects.POISON, 200, 0);
        effect(player, MobEffects.MOVEMENT_SLOWDOWN, duration, 0);
      }
      default -> {
        effect(player, MobEffects.GLOWING, duration, 0);
        effect(player, MobEffects.UNLUCK, duration, 0);
        effect(player, MobEffects.DIG_SLOWDOWN, duration, 1);
      }
    }
  }

  private static void effect(
    ServerPlayer player,
    Holder<MobEffect> effect,
    int duration,
    int amplifier
  ) {
    player.addEffect(new MobEffectInstance(effect, duration, amplifier));
  }

  private static void message(ServerPlayer player, String key, Object... args) {
    player.displayClientMessage(
      Component.translatable("message.superserummod.serum." + key, args),
      true
    );
  }
}
