package com.superhero.superserummod.network;

import com.superhero.superserummod.power.PlayerPowers;
import com.superhero.superserummod.registry.ModAttachments;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetworking {

  private ModNetworking() {}

  public static void register(RegisterPayloadHandlersEvent event) {
    PayloadRegistrar registrar = event.registrar("1");
    registrar.playToClient(
      SyncPowersPayload.TYPE,
      SyncPowersPayload.STREAM_CODEC,
      SyncPowersPayload::handle
    );
    registrar.playToServer(
      PowerKeyPayload.TYPE,
      PowerKeyPayload.STREAM_CODEC,
      PowerKeyPayload::handle
    );
  }

  public static SyncPowersPayload powersPayload(Player player) {
    PlayerPowers powers = player.getData(ModAttachments.POWERS);
    return new SyncPowersPayload(
      player.getId(),
      powers.owned(),
      powers.slots(),
      List.copyOf(powers.active())
    );
  }

  /** Sends a player's powers to themselves and everyone who can see them */
  public static void syncPowers(ServerPlayer player) {
    PacketDistributor.sendToPlayersTrackingEntityAndSelf(
      player,
      powersPayload(player)
    );
  }
}
