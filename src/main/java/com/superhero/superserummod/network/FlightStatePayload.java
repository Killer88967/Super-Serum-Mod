package com.superhero.superserummod.network;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.power.FlightDimensions;
import com.superhero.superserummod.registry.ModAttachments;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client -> server: flying fast enough to tuck into the small hitbox */
public record FlightStatePayload(
  boolean streamlined
) implements CustomPacketPayload {
  public static final Type<FlightStatePayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, "flight_state")
  );

  public static final StreamCodec<
    FriendlyByteBuf,
    FlightStatePayload
  > STREAM_CODEC = StreamCodec.composite(
    ByteBufCodecs.BOOL,
    FlightStatePayload::streamlined,
    FlightStatePayload::new
  );

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(
    FlightStatePayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (context.player() instanceof ServerPlayer player) {
        player.setData(ModAttachments.STREAMLINED, payload.streamlined());
        FlightDimensions.update(player); // right away, before the next movement packet is checked
      }
    });
  }
}
