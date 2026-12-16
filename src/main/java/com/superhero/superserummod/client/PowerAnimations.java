package com.superhero.superserummod.client;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.power.CarryPose;
import com.superhero.superserummod.power.PlayerPowers;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.registry.ModAttachments;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.animation.PlayerRawAnimationBuilder;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.animation.layered.modifier.AbstractFadeModifier;
import com.zigythebird.playeranimcore.easing.EasingType;
import com.zigythebird.playeranimcore.enums.PlayState;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Super Jump and Super Strength player animations (Player Animation Library) */
public final class PowerAnimations {
  private static final ResourceLocation LAYER = id("powers");
  private static final int FADE_TICKS = 4;

  private enum Anim {
    NONE(null),
    JUMP_CHARGE("super_jump_charge"),
    JUMP_RISE("super_jump_rise"),
    SLAM_FALL("strength_slam_fall"),
    CARRY_ARMS("strength_carry_arms"),
    CARRY_SHOULDERS("strength_carry_shoulders"),
    CARRY_OVERHEAD("strength_carry_overhead");

    private final String name;

    Anim(String name) {
      this.name = name;
    }
  }

  private static final class State {

    Anim current = Anim.NONE;
    boolean carrying;
    boolean slamming;
  }

  private static final Map<AbstractClientPlayer, State> STATES =
    new WeakHashMap<>();

  private PowerAnimations() {}

  /** Must run inside FMLClientSetupEvent.enqueueWork */
  public static void register() {
    PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(
      LAYER,
      1500,
      player ->
        new PlayerAnimationController(player, (controller, state, setter) ->
          PlayState.STOP
        )
    );
  }

  public static void onClientTick(ClientTickEvent.Post event) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.level == null || mc.isPaused()) {
      return;
    }
    for (AbstractClientPlayer player : mc.level.players()) {
      update(player);
    }
  }

  private static void update(AbstractClientPlayer player) {
    if (
      !(PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER) instanceof
          PlayerAnimationController controller)
    ) {
      return;
    }
    State state = STATES.computeIfAbsent(player, p -> new State());
    PlayerPowers powers = player.getData(ModAttachments.POWERS);
    double dy = player.getY() - player.yo;
    LivingEntity carried =
      player.getFirstPassenger() instanceof LivingEntity mob ? mob : null;
    boolean slamming =
      powers.isActive(Power.SUPER_STRENGTH) &&
      !player.onGround() &&
      player.isShiftKeyDown() &&
      dy < -0.8;

    // one-shots when something just ended
    if (state.carrying && carried == null) {
      playOnce(controller, state, "strength_throw");
    } else if (state.slamming && !slamming && player.onGround()) {
      playOnce(controller, state, "strength_slam_land");
    }
    state.carrying = carried != null;
    state.slamming = slamming;

    Anim wanted;
    if (powers.isActive(Power.SUPER_JUMP)) {
      wanted = Anim.JUMP_CHARGE;
    } else if (carried != null) {
      wanted = switch (CarryPose.of(carried)) {
        case ARMS -> Anim.CARRY_ARMS;
        case SHOULDERS -> Anim.CARRY_SHOULDERS;
        case OVERHEAD -> Anim.CARRY_OVERHEAD;
      };
    } else if (slamming) {
      wanted = Anim.SLAM_FALL;
    } else if (powers.has(Power.SUPER_JUMP) && !player.onGround() && dy > 0.5) {
      wanted = Anim.JUMP_RISE;
    } else {
      wanted = Anim.NONE;
    }

    if (wanted == state.current) {
      return;
    }
    state.current = wanted;
    if (wanted == Anim.NONE) {
      controller.replaceAnimationWithFade(
        fade(),
        (com.zigythebird.playeranimcore.animation.RawAnimation) null
      );
      controller.stopTriggeredAnimation();
    } else {
      controller.replaceAnimationWithFade(
        fade(),
        PlayerRawAnimationBuilder.begin().thenPlay(id(wanted.name)).build()
      );
    }
  }

  private static void playOnce(
    PlayerAnimationController controller,
    State state,
    String name
  ) {
    controller.replaceAnimationWithFade(
      AbstractFadeModifier.standardFadeIn(2, EasingType.EASE_OUT_QUAD),
      PlayerRawAnimationBuilder.begin().thenPlay(id(name)).build()
    );
    state.current = Anim.NONE; // nothing looping after it
  }

  private static AbstractFadeModifier fade() {
    return AbstractFadeModifier.standardFadeIn(
      FADE_TICKS,
      EasingType.EASE_IN_OUT_SINE
    );
  }

  private static ResourceLocation id(String name) {
    return ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, name);
  }
}
