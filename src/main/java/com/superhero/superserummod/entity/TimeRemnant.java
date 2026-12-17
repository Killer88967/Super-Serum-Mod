package com.superhero.superserummod.entity;

import com.superhero.superserummod.power.TimeRemnants;
import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** A copy of a speedster pulled from a few seconds in the future */
public class TimeRemnant extends PathfinderMob {
  public static final int LIFETIME = 1200; // 60 s
  private static final EntityDataAccessor<Optional<UUID>> OWNER =
    SynchedEntityData.defineId(
      TimeRemnant.class,
      EntityDataSerializers.OPTIONAL_UUID
    );

  private int age;

  public TimeRemnant(EntityType<? extends TimeRemnant> type, Level level) {
    super(type, level);
    setPersistenceRequired();
  }

  public static AttributeSupplier.Builder createAttributes() {
    return Mob.createMobAttributes()
      .add(Attributes.MAX_HEALTH, 20)
      .add(Attributes.MOVEMENT_SPEED, 0.35)
      .add(Attributes.ATTACK_DAMAGE, 4)
      .add(Attributes.FOLLOW_RANGE, 48);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(OWNER, Optional.empty());
  }

  @Override
  protected void registerGoals() {
    goalSelector.addGoal(0, new FloatGoal(this));
    goalSelector.addGoal(1, new FollowSummonerGoal(this));
    goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8f));
    goalSelector.addGoal(3, new RandomLookAroundGoal(this));
  }

  @Nullable
  public UUID getOwnerUUID() {
    return entityData.get(OWNER).orElse(null);
  }

  public void setOwner(UUID owner) {
    entityData.set(OWNER, Optional.of(owner));
  }

  @Nullable
  public Player getOwner() {
    UUID id = getOwnerUUID();
    return id == null ? null : level().getPlayerByUUID(id);
  }

  @Override
  public void tick() {
    super.tick();
    if (level().isClientSide) {
      if (random.nextInt(4) == 0) {
        level().addParticle(
          ParticleTypes.ELECTRIC_SPARK,
          getRandomX(0.5),
          getRandomY(),
          getRandomZ(0.5),
          0,
          0,
          0
        );
      }
      return;
    }
    age++;
    Player owner = getOwner();
    if (owner == null || !owner.isAlive() || age >= LIFETIME) {
      TimeRemnants.vanish(this);
    }
  }

  @Override
  public boolean hurt(DamageSource source, float amount) {
    if (
      source.getEntity() != null &&
      source.getEntity().getUUID().equals(getOwnerUUID())
    ) {
      return false; // you can't hit yourself
    }
    return super.hurt(source, amount);
  }

  @Override
  public boolean causeFallDamage(
    float distance,
    float multiplier,
    DamageSource source
  ) {
    return false;
  }

  @Override
  public void die(DamageSource source) {
    super.die(source);
    if (!level().isClientSide) {
      TimeRemnants.onDied(this);
    }
  }

  @Override
  public boolean removeWhenFarAway(double distance) {
    return false;
  }

  @Override
  public boolean shouldBeSaved() {
    return false; // never left behind in the save
  }

  private static final class FollowSummonerGoal extends Goal {

    private final TimeRemnant remnant;
    private int repath;

    FollowSummonerGoal(TimeRemnant remnant) {
      this.remnant = remnant;
      setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
      Player owner = remnant.getOwner();
      return owner != null && remnant.distanceToSqr(owner) > 9;
    }

    @Override
    public boolean canContinueToUse() {
      Player owner = remnant.getOwner();
      return owner != null && remnant.distanceToSqr(owner) > 4;
    }

    @Override
    public void start() {
      repath = 0;
    }

    @Override
    public void stop() {
      remnant.getNavigation().stop();
    }

    @Override
    public void tick() {
      Player owner = remnant.getOwner();
      if (owner == null) {
        return;
      }
      remnant.getLookControl().setLookAt(owner, 10f, remnant.getMaxHeadXRot());
      if (remnant.distanceToSqr(owner) > 32 * 32) {
        remnant.moveTo(
          owner.getX(),
          owner.getY(),
          owner.getZ(),
          remnant.getYRot(),
          remnant.getXRot()
        );
        remnant.getNavigation().stop();
        return;
      }
      if (--repath <= 0) {
        repath = 10;
        remnant.getNavigation().moveTo(owner, owner.isSprinting() ? 1.8 : 1.2);
      }
    }
  }
}
