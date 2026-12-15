package com.superhero.superserummod.power;

import com.superhero.superserummod.registry.ModAttachments;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Vector3f;

/** Lightning: throw a bolt of speed lightning at whatever you're looking at */
public final class SpeedLightning {
  private static final double RANGE = 40;
  private static final int COOLDOWN_TICKS = 20;
  private static final float EXHAUSTION = 2.0f;
  private static final DustParticleOptions GOLD = new DustParticleOptions(
    new Vector3f(1f, 0.85f, 0.2f),
    1.0f
  );

  private static final Map<UUID, Long> LAST_THROW = new HashMap<>(); // server only

  private SpeedLightning() {}

  /** @return false if still on cooldown */
  public static boolean fire(ServerPlayer player) {
    ServerLevel level = player.serverLevel();
    long now = level.getGameTime();
    Long last = LAST_THROW.get(player.getUUID());
    if (last != null && now - last < COOLDOWN_TICKS) {
      return false;
    }
    LAST_THROW.put(player.getUUID(), now);

    Vec3 eye = player.getEyePosition();
    Vec3 end = eye.add(player.getLookAngle().scale(RANGE));
    // empty context = normal collision, so phasing can't shoot through walls
    BlockHitResult blockHit = level.clip(
      new ClipContext(
        eye,
        end,
        ClipContext.Block.COLLIDER,
        ClipContext.Fluid.NONE,
        CollisionContext.empty()
      )
    );
    Vec3 stop = blockHit.getLocation();

    EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
      player,
      eye,
      stop,
      player.getBoundingBox().expandTowards(stop.subtract(eye)).inflate(1.0),
      e ->
        e instanceof LivingEntity &&
        e.isAlive() &&
        !e.isSpectator() &&
        !(e instanceof TamableAnimal pet && pet.isOwnedBy(player)),
      eye.distanceToSqr(stop)
    );

    if (entityHit != null) {
      stop = entityHit.getLocation();
      LivingEntity target = (LivingEntity) entityHit.getEntity();
      int speedLevel = player.getData(ModAttachments.POWERS).speedLevel();
      if (
        target.hurt(
          player.damageSources().playerAttack(player),
          6f + speedLevel
        )
      ) {
        target.igniteForSeconds(2);
        Vec3 dir = stop.subtract(eye).normalize();
        target.knockback(0.6, -dir.x, -dir.z);
      }
    }

    Vec3 hand = eye.add(player.getLookAngle().scale(0.6)).subtract(0, 0.25, 0);
    drawBolt(level, hand, stop, player.getRandom());
    level.playSound(
      null,
      player.getX(),
      player.getY(),
      player.getZ(),
      SoundEvents.LIGHTNING_BOLT_IMPACT,
      SoundSource.PLAYERS,
      0.6f,
      1.8f
    );
    level.playSound(
      null,
      stop.x,
      stop.y,
      stop.z,
      SoundEvents.LIGHTNING_BOLT_IMPACT,
      SoundSource.PLAYERS,
      0.8f,
      1.4f
    );
    player.causeFoodExhaustion(EXHAUSTION);
    return true;
  }

  private static void drawBolt(
    ServerLevel level,
    Vec3 from,
    Vec3 to,
    RandomSource random
  ) {
    Vec3 path = to.subtract(from);
    int steps = Math.max(2, (int) (path.length() * 3));
    for (int i = 0; i <= steps; i++) {
      Vec3 p = from.add(path.scale(i / (double) steps));
      double jitter = (i == 0 || i == steps) ? 0 : 0.3; // crackle, but start and end on target
      double x = p.x + (random.nextDouble() - 0.5) * jitter;
      double y = p.y + (random.nextDouble() - 0.5) * jitter;
      double z = p.z + (random.nextDouble() - 0.5) * jitter;
      level.sendParticles(GOLD, x, y, z, 1, 0, 0, 0, 0);
      if (i % 2 == 0) {
        level.sendParticles(
          ParticleTypes.ELECTRIC_SPARK,
          x,
          y,
          z,
          1,
          0,
          0,
          0,
          0
        );
      }
    }
    level.sendParticles(
      ParticleTypes.ELECTRIC_SPARK,
      to.x,
      to.y,
      to.z,
      15,
      0.3,
      0.3,
      0.3,
      0.2
    );
  }
}
