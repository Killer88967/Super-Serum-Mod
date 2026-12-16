package com.superhero.superserummod.network;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.power.StrengthCarry;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client -> server: throw the mob you're carrying */
public record ThrowPayload() implements CustomPacketPayload {
  public static final ThrowPayload INSTANCE = new ThrowPayload();
  public static final Type<ThrowPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, "throw")
  );
  public static final StreamCodec<ByteBuf, ThrowPayload> STREAM_CODEC =
    StreamCodec.unit(INSTANCE);

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(ThrowPayload payload, IPayloadContext context) {
    context.enqueueWork(() -> {
      if (context.player() instanceof ServerPlayer player) {
        StrengthCarry.throwCarried(player);
      }
    });
  }
}
