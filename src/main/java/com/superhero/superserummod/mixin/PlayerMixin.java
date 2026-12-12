package com.superhero.superserummod.mixin;

import com.superhero.superserummod.power.FlightDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While flying, vanilla doesn't get to switch us to crouching/crawling - FlightDimensions decides our size */
@Mixin(Player.class)
public abstract class PlayerMixin {
  @Inject(method = "updatePlayerPose", at = @At("HEAD"), cancellable = true)
  private void superserummod$flightPose(CallbackInfo ci) {
    Player player = (Player) (Object) this;
    if (FlightDimensions.isFlying(player)) {
      player.setPose(Pose.STANDING);
      ci.cancel();
    }
  }
}
