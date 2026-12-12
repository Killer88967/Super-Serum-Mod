package com.superhero.superserummod.network;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.power.behavior.SpeedBehavior;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client -> server: raise or lower the Super Speed level */
public record SpeedLevelPayload(int change) implements CustomPacketPayload {
  public static final Type<SpeedLevelPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, "speed_level")
  );

  public static final StreamCodec<
    FriendlyByteBuf,
    SpeedLevelPayload
  > STREAM_CODEC = StreamCodec.composite(
    ByteBufCodecs.VAR_INT,
    SpeedLevelPayload::change,
    SpeedLevelPayload::new
  );

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(
    SpeedLevelPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (context.player() instanceof ServerPlayer player) {
        SpeedBehavior.changeLevel(player, payload.change());
      }
    });
  }
}
