package com.superhero.superserummod.mixin;

import com.superhero.superserummod.power.CarryPose;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
  @Inject(
    method = "getPassengerAttachmentPoint",
    at = @At("HEAD"),
    cancellable = true
  )
  private void superserummod$carryPoint(
    Entity passenger,
    EntityDimensions dimensions,
    float partialTick,
    CallbackInfoReturnable<Vec3> cir
  ) {
    if (
      (Object) this instanceof Player player &&
      passenger instanceof LivingEntity
    ) {
      cir.setReturnValue(
        CarryPose.of(passenger)
          .offset(passenger)
          .yRot(-player.yBodyRot * Mth.DEG_TO_RAD)
      );
    }
  }
}
