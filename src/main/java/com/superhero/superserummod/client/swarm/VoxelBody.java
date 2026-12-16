package com.superhero.superserummod.client.swarm;

/** Skin pixels as cubes: position relative to the player's feet, size and color */
final class VoxelBody {
  int count;
  float[] x = new float[2048];
  float[] y = new float[2048];
  float[] z = new float[2048];
  float[] size = new float[2048];
  int[] color = new int[2048];

  void add(float px, float py, float pz, float voxelSize, int argb) {
    if (count == x.length) {
      int grown = count * 2;
      x = java.util.Arrays.copyOf(x, grown);
      y = java.util.Arrays.copyOf(y, grown);
      z = java.util.Arrays.copyOf(z, grown);
      size = java.util.Arrays.copyOf(size, grown);
      color = java.util.Arrays.copyOf(color, grown);
    }
    x[count] = px;
    y[count] = py;
    z[count] = pz;
    size[count] = voxelSize;
    color[count] = argb;
    count++;
  }

  float minY() {
    float min = Float.MAX_VALUE;
    for (int i = 0; i < count; i++) {
      min = Math.min(min, y[i]);
    }
    return min;
  }

  float maxY() {
    float max = -Float.MAX_VALUE;
    for (int i = 0; i < count; i++) {
      max = Math.max(max, y[i]);
    }
    return max;
  }
}
