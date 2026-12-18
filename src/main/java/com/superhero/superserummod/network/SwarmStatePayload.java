package com.superhero.superserummod.network;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.registry.ModAttachments;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server -> clients: a player scattered into a swarm or pulled back together */
public record SwarmStatePayload(
  int entityId,
  boolean scattered
) implements CustomPacketPayload {
  public static final Type<SwarmStatePayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, "swarm_state")
  );

  public static final StreamCodec<ByteBuf, SwarmStatePayload> STREAM_CODEC =
    StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      SwarmStatePayload::entityId,
      ByteBufCodecs.BOOL,
      SwarmStatePayload::scattered,
      SwarmStatePayload::new
    );

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(
    SwarmStatePayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (
        context.player().level().getEntity(payload.entityId()) instanceof
          Player player
      ) {
        player.setData(ModAttachments.SCATTERED, payload.scattered());
        player.refreshDimensions();
      }
    });
  }
}
