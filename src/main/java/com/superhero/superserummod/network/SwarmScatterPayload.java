package com.superhero.superserummod.network;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.power.SwarmForm;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client -> server: the scatter key */
public record SwarmScatterPayload() implements CustomPacketPayload {
  public static final SwarmScatterPayload INSTANCE = new SwarmScatterPayload();
  public static final Type<SwarmScatterPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, "swarm_scatter")
  );
  public static final StreamCodec<ByteBuf, SwarmScatterPayload> STREAM_CODEC =
    StreamCodec.unit(INSTANCE);

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(
    SwarmScatterPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (context.player() instanceof ServerPlayer player) {
        SwarmForm.toggle(player);
      }
    });
  }
}
