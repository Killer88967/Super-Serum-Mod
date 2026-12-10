package com.superhero.superserummod.power;

import com.mojang.serialization.Codec;
import java.util.Arrays;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

public enum Power implements StringRepresentable {
  FLIGHT(Activation.TOGGLE),
  SUPER_SPEED(Activation.TOGGLE),
  SUPER_JUMP(Activation.CHARGE),
  SUPER_STRENGTH(Activation.TOGGLE), // power mode; ground slam gets triggered while it's on
  LASER_EYES(Activation.HOLD);

  public enum Activation {
    TOGGLE, // press to switch on/off
    CHARGE, // hold to charge, release to fire
    HOLD, // active while held
  }

  public static final Codec<Power> CODEC = StringRepresentable.fromEnum(
    Power::values
  );
  public static final StreamCodec<FriendlyByteBuf, Power> STREAM_CODEC =
    NeoForgeStreamCodecs.enumCodec(Power.class);

  private final Activation activation;

  Power(Activation activation) {
    this.activation = activation;
  }

  public Activation activation() {
    return activation;
  }

  @Override
  public String getSerializedName() {
    return name().toLowerCase();
  }

  public Component displayName() {
    return Component.translatable("power.superserummod." + getSerializedName());
  }

  /** @return the power with this name, or null */
  public static Power byName(String name) {
    return Arrays.stream(values())
      .filter(p -> p.getSerializedName().equals(name))
      .findFirst()
      .orElse(null);
  }
}
