package com.superhero.superserummod.network;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.power.SpeedAbility;
import com.superhero.superserummod.registry.ModAttachments;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server -> client: one player's powers (sent to that player and everyone tracking them) */
public record SyncPowersPayload(
  int entityId,
  List<Power> owned,
  List<Optional<Power>> slots,
  List<Power> active,
  int speedLevel,
  List<SpeedAbility> speedAbilities
) implements CustomPacketPayload {
  public static final Type<SyncPowersPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, "sync_powers")
  );

  public static final StreamCodec<
    FriendlyByteBuf,
    SyncPowersPayload
  > STREAM_CODEC = StreamCodec.composite(
    ByteBufCodecs.VAR_INT,
    SyncPowersPayload::entityId,
    Power.STREAM_CODEC.apply(ByteBufCodecs.list()),
    SyncPowersPayload::owned,
    ByteBufCodecs.optional(Power.STREAM_CODEC).apply(ByteBufCodecs.list()),
    SyncPowersPayload::slots,
    Power.STREAM_CODEC.apply(ByteBufCodecs.list()),
    SyncPowersPayload::active,
    ByteBufCodecs.VAR_INT,
    SyncPowersPayload::speedLevel,
    SpeedAbility.STREAM_CODEC.apply(ByteBufCodecs.list()),
    SyncPowersPayload::speedAbilities,
    SyncPowersPayload::new
  );

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  // runs on the client; uses context.player() so this class never touches client-only code
  public static void handle(
    SyncPowersPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      Entity entity = context.player().level().getEntity(payload.entityId());
      if (entity instanceof Player player) {
        player
          .getData(ModAttachments.POWERS)
          .applySync(
            payload.owned(),
            payload.slots(),
            payload.active(),
            payload.speedLevel(),
            payload.speedAbilities()
          );
      }
    });
  }
}
