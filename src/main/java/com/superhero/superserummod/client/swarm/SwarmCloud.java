package com.superhero.superserummod.client.swarm;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** One player's voxels: peeling off into a swirling cloud and flying back */
final class SwarmCloud {
  enum Phase {
    MORPH_IN,
    SWARM,
    MORPH_OUT,
    DONE,
  }

  private static final float PEEL_TIME = 0.9f; // head to feet
  private static final float MORPH_IN_TIME = 1.6f;
  private static final float MORPH_OUT_TIME = 1.4f;
  private static final float SETTLE_TIME = 0.35f;
  private static final float LOOSEN_TIME = 0.25f; // tile -> cube after letting go
  private static final float CLOUD_HEIGHT = 0.45f;

  final VoxelBody body;
  Phase phase = Phase.MORPH_IN;
  private float time;
  private VoxelBody returnShape;

  final float[] px, py, pz;
  /** 0 = flat tile on the body, 1 = loose tumbling cube */
  final float[] loose;
  /** Tumble angle (radians) around each voxel's own axis */
  final float[] spin;
  final float[] axisX, axisY, axisZ;
  private final float[] spinSpeed;
  private final float[] vx, vy, vz;
  private final float[] delay;
  private final boolean[] released;
  private final float[] orbitAngle, orbitRadius, orbitHeight, orbitSpeed;
  private final RandomSource random = RandomSource.create();

  SwarmCloud(VoxelBody body, Vec3 feet) {
    this.body = body;
    int n = body.count;
    px = new float[n];
    py = new float[n];
    pz = new float[n];
    loose = new float[n];
    spin = new float[n];
    axisX = new float[n];
    axisY = new float[n];
    axisZ = new float[n];
    spinSpeed = new float[n];
    vx = new float[n];
    vy = new float[n];
    vz = new float[n];
    delay = new float[n];
    released = new boolean[n];
    orbitAngle = new float[n];
    orbitRadius = new float[n];
    orbitHeight = new float[n];
    orbitSpeed = new float[n];

    float bottom = body.minY();
    float span = Math.max(body.maxY() - bottom, 0.01f);
    for (int i = 0; i < n; i++) {
      px[i] = (float) feet.x + body.x[i];
      py[i] = (float) feet.y + body.y[i];
      pz[i] = (float) feet.z + body.z[i];
      float fromTop = 1 - (body.y[i] - bottom) / span;
      delay[i] = PEEL_TIME * (fromTop * 0.8f + random.nextFloat() * 0.2f);
      orbitAngle[i] = random.nextFloat() * Mth.TWO_PI;
      orbitRadius[i] = 0.1f + (float) Math.sqrt(random.nextFloat()) * 0.6f;
      orbitHeight[i] = random.nextFloat() * 0.9f;
      orbitSpeed[i] = 1.2f + random.nextFloat() * 1.6f;

      // a random tumble axis and speed for each voxel
      float ax = random.nextFloat() - 0.5f,
        ay = random.nextFloat() - 0.5f,
        az = random.nextFloat() - 0.5f;
      float length = Math.max(
        (float) Math.sqrt(ax * ax + ay * ay + az * az),
        1.0E-3f
      );
      axisX[i] = ax / length;
      axisY[i] = ay / length;
      axisZ[i] = az / length;
      spinSpeed[i] = 4f + random.nextFloat() * 8f; // radians per second
    }
  }

  boolean hidesPlayer() {
    return phase != Phase.DONE;
  }

  /** Turning the power back on while reforming */
  void resume() {
    phase = Phase.SWARM;
  }

  /** Fly back into this shape, feet first */
  void startReturn(VoxelBody shape) {
    returnShape = shape;
    phase = Phase.MORPH_OUT;
    time = 0;
    float bottom = shape.minY();
    float span = Math.max(shape.maxY() - bottom, 0.01f);
    for (int i = 0; i < body.count; i++) {
      float fromBottom = (shape.y[i % shape.count] - bottom) / span;
      delay[i] = PEEL_TIME * (fromBottom * 0.8f + random.nextFloat() * 0.2f);
    }
  }

  /** The shape whose skin facing this voxel uses right now (the new pose once it heads home) */
  VoxelBody shapeOf(int i) {
    return phase == Phase.MORPH_OUT && time >= delay[i] ? returnShape : body;
  }

  int shapeIndex(int i) {
    VoxelBody shape = shapeOf(i);
    return shape == body ? i : i % shape.count;
  }

  void update(float dt, Vec3 feet) {
    time += dt;
    for (int i = 0; i < body.count; i++) {
      switch (phase) {
        case MORPH_IN -> {
          if (time < delay[i]) {
            px[i] = (float) feet.x + body.x[i];
            py[i] = (float) feet.y + body.y[i];
            pz[i] = (float) feet.z + body.z[i];
            loose[i] = 0f;
          } else {
            if (!released[i]) {
              release(i, feet);
            }
            loose[i] = Math.min(1f, loose[i] + dt / LOOSEN_TIME);
            swirl(i, dt, feet);
          }
        }
        case SWARM -> {
          loose[i] = Math.min(1f, loose[i] + dt / LOOSEN_TIME);
          swirl(i, dt, feet);
        }
        case MORPH_OUT -> {
          if (time < delay[i]) {
            loose[i] = Math.min(1f, loose[i] + dt / LOOSEN_TIME);
            swirl(i, dt, feet);
          } else {
            int j = i % returnShape.count;
            float tx = (float) feet.x + returnShape.x[j];
            float ty = (float) feet.y + returnShape.y[j];
            float tz = (float) feet.z + returnShape.z[j];
            float settled = (time - delay[i]) / SETTLE_TIME;
            loose[i] = Mth.clamp(1f - settled, 0f, 1f); // flattens back into a tile as it lands
            if (settled >= 1f) {
              px[i] = tx;
              py[i] = ty;
              pz[i] = tz;
              vx[i] = vy[i] = vz[i] = 0;
            } else {
              spring(i, dt, tx, ty, tz, 140f, 16f);
            }
          }
        }
        case DONE -> {
        }
      }
      // tumble only while loose; kept within one turn so it unwinds smoothly when landing
      spin[i] = (spin[i] + spinSpeed[i] * dt * loose[i]) % Mth.TWO_PI;
    }
    if (phase == Phase.MORPH_IN && time >= MORPH_IN_TIME) {
      phase = Phase.SWARM;
    } else if (phase == Phase.MORPH_OUT && time >= MORPH_OUT_TIME) {
      phase = Phase.DONE;
    }
  }

  /** A little burst outward when a voxel lets go of the body */
  private void release(int i, Vec3 feet) {
    released[i] = true;
    float ox = px[i] - (float) feet.x;
    float oz = pz[i] - (float) feet.z;
    float length = Math.max((float) Math.sqrt(ox * ox + oz * oz), 0.05f);
    float burst = 0.8f + random.nextFloat() * 1.2f;
    vx[i] = (ox / length) * burst + (random.nextFloat() - 0.5f);
    vy[i] = 0.5f + random.nextFloat();
    vz[i] = (oz / length) * burst + (random.nextFloat() - 0.5f);
  }

  private void swirl(int i, float dt, Vec3 feet) {
    float angle = orbitAngle[i] + time * orbitSpeed[i];
    float wobble = Mth.sin(time * 2.5f + i) * 0.06f;
    spring(
      i,
      dt,
      (float) feet.x + Mth.cos(angle) * orbitRadius[i],
      (float) feet.y + CLOUD_HEIGHT * orbitHeight[i] + wobble + 0.05f,
      (float) feet.z + Mth.sin(angle) * orbitRadius[i],
      35f,
      5f
    );
  }

  private void spring(
    int i,
    float dt,
    float tx,
    float ty,
    float tz,
    float stiffness,
    float damping
  ) {
    vx[i] += (tx - px[i]) * stiffness * dt;
    vy[i] += (ty - py[i]) * stiffness * dt;
    vz[i] += (tz - pz[i]) * stiffness * dt;
    float drag = (float) Math.exp(-damping * dt);
    vx[i] *= drag;
    vy[i] *= drag;
    vz[i] *= drag;
    px[i] += vx[i] * dt;
    py[i] += vy[i] * dt;
    pz[i] += vz[i] * dt;
  }
}
