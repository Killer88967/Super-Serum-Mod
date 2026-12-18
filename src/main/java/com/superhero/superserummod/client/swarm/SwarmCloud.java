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

  /** The shape whose skin directions this voxel uses */
  VoxelBody shapeOf(int i) {
    return pose;
  }

  int shapeIndex(int i) {
    return i;
  }

  void update(float dt, Vec3 feet) {
    time += dt;
    for (int i = 0; i < body.count; i++) {
      float lift = 0; // pushed out along the skin
      switch (phase) {
        case MORPH_IN -> {
          float c = Mth.clamp((time - delay[i]) / POP_TIME, 0f, 1f);
          loose[i] = c;
          lift = POP_HEIGHT * Mth.sin(c * Mth.PI);
        }
        case SWARM -> {
          loose[i] = Math.min(1f, loose[i] + dt / POP_TIME);
          lift = SHIMMER * Mth.sin(time * 3f + drift[i]);
        }
        case MORPH_OUT -> {
          float c = Mth.clamp((time - delay[i]) / POP_TIME, 0f, 1f);
          loose[i] = Math.min(loose[i], 1f - c);
          lift = POP_HEIGHT * 0.6f * Mth.sin(c * Mth.PI);
        }
        case DONE -> {
        }
      }
      float tx = (float) feet.x + pose.x[i] + pose.nx[i] * lift;
      float ty = (float) feet.y + pose.y[i] + pose.ny[i] * lift;
      float tz = (float) feet.z + pose.z[i] + pose.nz[i] * lift;
      follow(i, dt, tx, ty, tz);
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
}
