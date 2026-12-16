package com.superhero.superserummod.power;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** How Super Strength carries a mob, picked by its size */
public enum CarryPose {
  ARMS, // pig, cat, chicken: held in front of the chest
  SHOULDERS, // sheep, cow: across the shoulders
  OVERHEAD; // zombie, golem, horse: lifted over the head, on its back

  public static CarryPose of(Entity mob) {
    float width = mob.getBbWidth();
    float height = mob.getBbHeight();
    if (width <= 1.0f && height <= 1.0f) {
      return ARMS;
    }
    if (width <= 1.2f && height <= 1.6f) {
      return SHOULDERS;
    }
    return OVERHEAD;
  }

  /** Where the mob's feet sit relative to the player's feet, before turning with the player (+Z = forward) */
  public Vec3 offset(Entity mob) {
    return switch (this) {
      case ARMS -> new Vec3(
        0,
        Math.max(0.45, 1.05 - mob.getBbHeight() / 2),
        0.55
      );
      case SHOULDERS -> new Vec3(0, 1.35, -0.2);
      case OVERHEAD -> new Vec3(0, 2.0, 0);
    };
  }

  /** The mob's facing relative to the player: arms face forward, the others lie across */
  public float yawOffset() {
    return this == ARMS ? 0 : 90;
  }
}
