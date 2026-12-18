package com.superhero.superserummod.client.swarm;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** One player's voxel form: the skin pops out into cubes that keep the player's shape and copy every move */
final class SwarmCloud {

  enum Phase {
    MORPH_IN,
    SWARM,
    MORPH_OUT,
    DONE,
  }

  private static final float RIPPLE_TIME = 0.6f; // the pop travels head -> feet (and back up when leaving)
  private static final float POP_TIME = 0.35f; // one voxel popping out
  private static final float POP_HEIGHT = 0.18f; // how far it jumps off the body while popping
  private static final float MORPH_TIME = RIPPLE_TIME + POP_TIME + 0.1f;
  private static final float SHIMMER = 0.012f; // idle drift so the body looks alive
  private static final float SNAP_DISTANCE_SQR = 16f; // teleports: jump straight there
  static final float LAYER_GAP = 0.09f; // second layer floats ~1.5 pixels
  private static final float LAYER_BOB = 0.015f;
  private static final float CRACKLE_GAP = 0.07f;
  private float lastCrackle = -1;
  private float crackle;
  int scannedTick = Integer.MIN_VALUE;

  private static final float SCATTER_TIME = 0.35f; // one voxel leaving / rejoining the body
  private static final float SCATTER_SPREAD = 0.3f;
  private static final float CLOUD_RADIUS = 0.35f; // fits the 0.6 wide hitbox
  private static final float CLOUD_HEIGHT = 0.45f;

  private boolean scatterGoal;
  private float scatterClock;
  /** 0 = in the voxel body, 1 = in the cloud */
  final float[] scatter;
  private final float[] scatterDelay;
  private final float[] orbitAngle, orbitRadius, orbitHeight, orbitSpeed;
  private final float[] tumble, tumbleSpeed, tumbleX, tumbleY, tumbleZ;

  final VoxelBody body; // colors and sizes (from the first scan)
  private VoxelBody pose; // where every voxel sits this frame
  Phase phase = Phase.MORPH_IN;
  private float time;

  final float[] px, py, pz;
  /** 0 = flat tile on the body, 1 = full cube */
  final float[] loose;
  /** The drawer can tumble voxels; the voxel form keeps them lined up (0) */
  final float[] spin;
  final float[] axisX, axisY, axisZ;
  private final float[] delay;
  private final float[] drift;
  private final float[] followRate;
  private final RandomSource random = RandomSource.create();

  SwarmCloud(VoxelBody body, Vec3 feet) {
    this.body = body;
    this.pose = body;
    int n = body.count;
    px = new float[n];
    py = new float[n];
    pz = new float[n];
    loose = new float[n];
    spin = new float[n];
    axisX = new float[n];
    axisY = new float[n];
    axisZ = new float[n];
    delay = new float[n];
    drift = new float[n];
    followRate = new float[n];
    scatter = new float[n];
    scatterDelay = new float[n];
    orbitAngle = new float[n];
    orbitRadius = new float[n];
    orbitHeight = new float[n];
    orbitSpeed = new float[n];
    tumble = new float[n];
    tumbleSpeed = new float[n];
    tumbleX = new float[n];
    tumbleY = new float[n];
    tumbleZ = new float[n];

    float bottom = body.minY();
    float span = Math.max(body.maxY() - bottom, 0.01f);
    for (int i = 0; i < n; i++) {
      px[i] = (float) feet.x + body.x[i];
      py[i] = (float) feet.y + body.y[i];
      pz[i] = (float) feet.z + body.z[i];
      float fromTop = 1 - (body.y[i] - bottom) / span;
      delay[i] = RIPPLE_TIME * (fromTop * 0.85f + random.nextFloat() * 0.15f);
      drift[i] = random.nextFloat() * Mth.TWO_PI;
      followRate[i] = 25f + random.nextFloat() * 20f; // a little uneven so it reads as pieces
      axisY[i] = 1f;
      scatterDelay[i] = random.nextFloat() * SCATTER_SPREAD;
      orbitAngle[i] = random.nextFloat() * Mth.TWO_PI;
      orbitRadius[i] = (float) Math.sqrt(random.nextFloat()) * CLOUD_RADIUS;
      orbitHeight[i] = random.nextFloat() * CLOUD_HEIGHT;
      orbitSpeed[i] = 1.2f + random.nextFloat() * 1.6f;
      tumbleSpeed[i] = 4f + random.nextFloat() * 8f;
      float ax = random.nextFloat() - 0.5f,
        ay = random.nextFloat() - 0.5f,
        az = random.nextFloat() - 0.5f;
      float length = Math.max(
        (float) Math.sqrt(ax * ax + ay * ay + az * az),
        1.0E-3f
      );
      tumbleX[i] = ax / length;
      tumbleY[i] = ay / length;
      tumbleZ[i] = az / length;
    }
  }

  boolean hidesPlayer() {
    return phase != Phase.DONE;
  }

  /** Turning the power back on while changing back */
  void resume() {
    phase = Phase.SWARM;
  }

  /** Flatten back into skin, feet first */
  void startReturn() {
    phase = Phase.MORPH_OUT;
    time = 0;
    lastCrackle = -1;
    float bottom = body.minY();
    float span = Math.max(body.maxY() - bottom, 0.01f);
    for (int i = 0; i < body.count; i++) {
      float fromBottom = (body.y[i] - bottom) / span;
      delay[i] =
        RIPPLE_TIME * (fromBottom * 0.85f + random.nextFloat() * 0.15f);
    }
  }

  /** This frame's pose (same skin, so the same voxels in the same order) */
  void setPose(VoxelBody newPose) {
    if (newPose != null && newPose.count == body.count) {
      pose = newPose;
    }
  }

  void setScattered(boolean scattered) {
    if (scattered != scatterGoal) {
      scatterGoal = scattered;
      scatterClock = 0;
    }
  }

  /** The shape whose skin directions this voxel uses */
  VoxelBody shapeOf(int i) {
    return pose;
  }

  int shapeIndex(int i) {
    return i;
  }

  void update(float dt, Vec3 feet) {
    time += dt;
    scatterClock += dt;
    for (int i = 0; i < body.count; i++) {
      if (scatterClock >= scatterDelay[i]) {
        float step = dt / SCATTER_TIME;
        scatter[i] = scatterGoal
          ? Math.min(1f, scatter[i] + step)
          : Math.max(0f, scatter[i] - step);
      }
      float lift = 0; // pushed out along the skin
      float layer = 0; // extra lift for the second layer only
      switch (phase) {
        case MORPH_IN -> {
          float c = Mth.clamp((time - delay[i]) / POP_TIME, 0f, 1f);
          loose[i] = c;
          lift = POP_HEIGHT * Mth.sin(c * Mth.PI);
          layer = LAYER_GAP * c;
          flip(i, c);
        }
        case SWARM -> {
          loose[i] = Math.min(1f, loose[i] + dt / POP_TIME);
          lift = SHIMMER * Mth.sin(time * 3f + drift[i]);
          layer = LAYER_GAP + LAYER_BOB * Mth.sin(time * 2f + drift[i]);
          tumbleSpin(i, dt);
        }
        case MORPH_OUT -> {
          float c = Mth.clamp((time - delay[i]) / POP_TIME, 0f, 1f);
          loose[i] = Math.min(loose[i], 1f - c);
          lift = POP_HEIGHT * 0.6f * Mth.sin(c * Mth.PI);
          layer = LAYER_GAP * (1f - c);
          flip(i, c);
        }
        case DONE -> {
        }
      }
      if (body.outer[i]) {
        lift += layer;
      }
      float tx = (float) feet.x + pose.x[i] + pose.nx[i] * lift;
      float ty = (float) feet.y + pose.y[i] + pose.ny[i] * lift;
      float tz = (float) feet.z + pose.z[i] + pose.nz[i] * lift;
      float s = scatter[i];
      if (s > 0) {
        float angle = orbitAngle[i] + time * orbitSpeed[i];
        float e = s * s * (3 - 2 * s); // smoothstep
        tx = Mth.lerp(e, tx, (float) feet.x + Mth.cos(angle) * orbitRadius[i]);
        ty = Mth.lerp(
          e,
          ty,
          (float) feet.y +
            0.05f +
            orbitHeight[i] +
            Mth.sin(time * 2.5f + drift[i]) * 0.04f
        );
        tz = Mth.lerp(e, tz, (float) feet.z + Mth.sin(angle) * orbitRadius[i]);
      }
      follow(i, dt, tx, ty, tz);
    }
    boolean rippling =
      (phase == Phase.MORPH_IN || phase == Phase.MORPH_OUT) &&
      time < RIPPLE_TIME + POP_TIME;
    if (rippling && time - lastCrackle >= CRACKLE_GAP) {
      lastCrackle = time;
      float progress = Mth.clamp(time / (RIPPLE_TIME + POP_TIME), 0f, 1f);
      crackle =
        phase == Phase.MORPH_IN
          ? 0.9f + progress * 0.8f
          : 1.7f - progress * 0.8f;
    }
    if (phase == Phase.MORPH_IN && time >= MORPH_TIME) {
      phase = Phase.SWARM;
    } else if (phase == Phase.MORPH_OUT && time >= MORPH_TIME) {
      phase = Phase.DONE;
    }
  }

  /** Smoothly chase the target (stable at any frame rate) */
  private void follow(int i, float dt, float tx, float ty, float tz) {
    float dx = tx - px[i],
      dy = ty - py[i],
      dz = tz - pz[i];
    if (dx * dx + dy * dy + dz * dz > SNAP_DISTANCE_SQR) {
      px[i] = tx;
      py[i] = ty;
      pz[i] = tz;
      return;
    }
    float k = 1f - (float) Math.exp(-followRate[i] * dt);
    px[i] += dx * k;
    py[i] += dy * k;
    pz[i] += dz * k;
  }

  /** Peels over along the skin's rows as it pops (the drawer turns it by spin * loose) */
  private void flip(int i, float c) {
    spin[i] = c * Mth.TWO_PI;
    axisX[i] = pose.ux[i];
    axisY[i] = pose.uy[i];
    axisZ[i] = pose.uz[i];
  }

  /** Pitch of a crackle to play this frame, or 0 for none */
  float takeCrackle() {
    float pitch = crackle;
    crackle = 0;
    return pitch;
  }

  /** Tumble while in the cloud, unwinding as it rejoins the body */
  private void tumbleSpin(int i, float dt) {
    tumble[i] = (tumble[i] + tumbleSpeed[i] * dt) % Mth.TWO_PI;
    spin[i] = tumble[i] * scatter[i];
    axisX[i] = tumbleX[i];
    axisY[i] = tumbleY[i];
    axisZ[i] = tumbleZ[i];
  }
}
