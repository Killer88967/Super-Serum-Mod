package com.superhero.superserummod.network;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.power.SpeedAbilities;
import com.superhero.superserummod.power.SpeedAbility;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client -> server: an ability was picked from the speedster wheel */
public record SpeedAbilityPayload(
  SpeedAbility ability
) implements CustomPacketPayload {
  public static final Type<SpeedAbilityPayload> TYPE = new Type<>(
    ResourceLocation.fromNamespaceAndPath(SuperSerumMod.MODID, "speed_ability")
  );

  public static final StreamCodec<
    FriendlyByteBuf,
    SpeedAbilityPayload
  > STREAM_CODEC = StreamCodec.composite(
    SpeedAbility.STREAM_CODEC,
    SpeedAbilityPayload::ability,
    SpeedAbilityPayload::new
  );

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(
    SpeedAbilityPayload payload,
    IPayloadContext context
  ) {
    context.enqueueWork(() -> {
      if (context.player() instanceof ServerPlayer player) {
        SpeedAbilities.use(player, payload.ability());
      }
    });
  }
}
