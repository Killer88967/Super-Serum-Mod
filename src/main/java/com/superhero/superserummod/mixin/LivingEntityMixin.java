package com.superhero.superserummod.mixin;

import com.superhero.superserummod.power.SpeedPassives;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Water running: the same hook striders use to walk on lava */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
  @Inject(method = "canStandOnFluid", at = @At("HEAD"), cancellable = true)
  private void superserummod$waterRunning(
    FluidState fluid,
    CallbackInfoReturnable<Boolean> cir
  ) {
    if (
      (Object) this instanceof Player player &&
      SpeedPassives.canRunOnFluid(player, fluid)
    ) {
      cir.setReturnValue(true);
    }
  }
}
