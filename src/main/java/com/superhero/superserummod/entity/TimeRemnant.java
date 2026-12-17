package com.superhero.superserummod.entity;

import com.superhero.superserummod.power.TimeRemnants;
import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A copy of a speedster pulled from a few seconds in the future */
public class TimeRemnant extends PathfinderMob {
  public static final int LIFETIME = 1200; // 60 s
  private static final double DEFEND_RANGE = 16;

  public enum Mode {
    FOLLOW,
    GO_TO,
    ATTACK,
    DEFEND,
  }

  private static final EntityDataAccessor<Optional<UUID>> OWNER =
    SynchedEntityData.defineId(
      TimeRemnant.class,
      EntityDataSerializers.OPTIONAL_UUID
    );
  private static final EntityDataAccessor<Byte> MODE =
    SynchedEntityData.defineId(TimeRemnant.class, EntityDataSerializers.BYTE);

  private int age;

  @Nullable
  private BlockPos goToPos;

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
    builder.define(MODE, (byte) Mode.FOLLOW.ordinal());
  }

  @Override
  protected void registerGoals() {
    goalSelector.addGoal(0, new FloatGoal(this));
    goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.6, true));
    goalSelector.addGoal(2, new GoToGoal(this));
    goalSelector.addGoal(3, new FollowSummonerGoal(this));
    goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8f));
    goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    targetSelector.addGoal(1, new HurtByTargetGoal(this));
  }

  // ---- owner ----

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

  // ---- commands ----

  public Mode mode() {
    Mode[] all = Mode.values();
    int i = entityData.get(MODE);
    return i >= 0 && i < all.length ? all[i] : Mode.FOLLOW;
  }

  private void setMode(Mode mode) {
    entityData.set(MODE, (byte) mode.ordinal());
  }

  public void follow() {
    setTarget(null);
    goToPos = null;
    setMode(Mode.FOLLOW);
  }

  public void defend() {
    setTarget(null);
    goToPos = null;
    setMode(Mode.DEFEND);
  }

  public void goTo(BlockPos pos) {
    setTarget(null);
    goToPos = pos;
    setMode(Mode.GO_TO);
  }

  public void attack(LivingEntity target) {
    goToPos = null;
    setMode(Mode.ATTACK);
    setTarget(target);
  }

  // ---- ticking ----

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
      return;
    }
    updateTarget(owner);
  }

  private void updateTarget(Player owner) {
    LivingEntity target = getTarget();
    if (target != null && (!target.isAlive() || target == owner)) {
      setTarget(null);
      target = null;
    }
    if (mode() == Mode.ATTACK && target == null) {
      setMode(Mode.FOLLOW); // job done
    }
    if (mode() == Mode.DEFEND) {
      if (
        target != null &&
        target.distanceToSqr(owner) > DEFEND_RANGE * DEFEND_RANGE
      ) {
        setTarget(null); // don't chase too far from you
      } else if (target == null) {
        setTarget(findThreat(owner));
      }
    }
  }

  @Nullable
  private LivingEntity findThreat(Player owner) {
    LivingEntity attacker = owner.getLastHurtByMob(); // clears itself after 5 s
    if (attacker != null && attacker.isAlive() && attacker != this) {
      return attacker;
    }
    for (Mob mob : level().getEntitiesOfClass(
      Mob.class,
      owner.getBoundingBox().inflate(12),
      m -> m.isAlive() && m.getTarget() == owner
    )) {
      return mob;
    }
    return null;
  }

  // ---- rules ----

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

  // ---- goals ----

  private static final class GoToGoal extends Goal {

    private final TimeRemnant remnant;
    private int retry;

    GoToGoal(TimeRemnant remnant) {
      this.remnant = remnant;
      setFlags(EnumSet.of(Flag.MOVE));
    }

    private boolean needsToMove() {
      BlockPos pos = remnant.goToPos;
      return (
        remnant.mode() == Mode.GO_TO &&
        pos != null &&
        remnant.distanceToSqr(Vec3.atBottomCenterOf(pos)) > 1.5 * 1.5
      );
    }

    @Override
    public boolean canUse() {
      if (retry > 0) {
        retry--;
        return false;
      }
      return needsToMove();
    }

    @Override
    public boolean canContinueToUse() {
      return needsToMove() && !remnant.getNavigation().isDone();
    }

    @Override
    public void start() {
      BlockPos pos = remnant.goToPos;
      remnant
        .getNavigation()
        .moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 1.6);
    }

    @Override
    public void stop() {
      remnant.getNavigation().stop();
      retry = 20; // don't re-path every tick if it can't get there
    }
  }

  private static final class FollowSummonerGoal extends Goal {

    private final TimeRemnant remnant;
    private int repath;

    FollowSummonerGoal(TimeRemnant remnant) {
      this.remnant = remnant;
      setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean following() {
      Mode mode = remnant.mode();
      return mode == Mode.FOLLOW || mode == Mode.DEFEND;
    }

    @Override
    public boolean canUse() {
      Player owner = remnant.getOwner();
      return following() && owner != null && remnant.distanceToSqr(owner) > 9;
    }

    @Override
    public boolean canContinueToUse() {
      Player owner = remnant.getOwner();
      return following() && owner != null && remnant.distanceToSqr(owner) > 4;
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
