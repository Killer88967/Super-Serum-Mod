package com.superhero.superserummod.mixin;

import com.klikli_dev.modonomicon.network.Networking;
import com.klikli_dev.modonomicon.networking.Message;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Modonomicon sends without checking channels; GameTest mock players have none. */
@Mixin(value = Networking.class, remap = false)
public abstract class ModonomiconNetworkingMixin {
  @Inject(
    method = { "sendTo", "sendToSplit" },
    at = @At("HEAD"),
    cancellable = true
  )
  private static void superserummod$skipWithoutChannel(
    ServerPlayer player,
    Message message,
    CallbackInfo ci
  ) {
    if (player.connection == null || !player.connection.hasChannel(message)) {
      ci.cancel();
    }
  }
}
