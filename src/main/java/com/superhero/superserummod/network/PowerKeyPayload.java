package com.superhero.superserummod.network;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.power.PowerActivation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client -> server: an ability slot key was pressed or released */
public record PowerKeyPayload(
  int slot,
  boolean pressed
) implements CustomPacketPayload {
  public static final Type<PowerKeyPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, "power_key")
  );

  public static final StreamCodec<
    FriendlyByteBuf,
    PowerKeyPayload
  > STREAM_CODEC = StreamCodec.composite(
    ByteBufCodecs.VAR_INT,
    PowerKeyPayload::slot,
    ByteBufCodecs.BOOL,
    PowerKeyPayload::pressed,
    PowerKeyPayload::new
  );

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(PowerKeyPayload payload, IPayloadContext context) {
    context.enqueueWork(() -> {
      if (context.player() instanceof ServerPlayer player) {
        PowerActivation.onKey(player, payload.slot(), payload.pressed());
      }
    });
  }
}
