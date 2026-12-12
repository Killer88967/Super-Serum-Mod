package com.superhero.superserummod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;

/**
 * Geometry helpers for the flight vapor cone and its initial shockwave.
 */
public final class SonicBoomMesh {
  private static final int CONE_SEGMENTS = 48;
  private static final int CONE_RINGS = 6;
  private static final double CONE_FRONT = 0.6; // starts at the shoulders
  private static final double CONE_LENGTH = 1.6; // ends around the knees
  private static final int SHOCKWAVE_SEGMENTS = 64;

  private SonicBoomMesh() {}

  public static void renderCone(
    PoseStack poseStack,
    VertexConsumer vertices,
    Vec3 center,
    Vec3 axis,
    double speed
  ) {
    if (axis.lengthSqr() < 1.0E-5) {
      return;
    }

    Vec3 forward = axis.normalize();
    Vec3 side = getSideVector(forward);
    Vec3 up = side.cross(forward).normalize();

    double speedFactor = Math.min(Math.max((speed - 2.0) / 2.0, 0.0), 1.0);
    double length = CONE_LENGTH + speedFactor * 0.4;
    double frontRadius = 0.45;
    double backRadius = 1.15 + speedFactor * 0.3;
    Vec3 front = center.add(forward.scale(CONE_FRONT));

    PoseStack.Pose pose = poseStack.last();

    for (int ring = 0; ring < CONE_RINGS - 1; ring++) {
      double t0 = ring / (double) (CONE_RINGS - 1);
      double t1 = (ring + 1) / (double) (CONE_RINGS - 1);

      // straight sides, no swept-back curve
      double radius0 = frontRadius + (backRadius - frontRadius) * t0;
      double radius1 = frontRadius + (backRadius - frontRadius) * t1;

      Vec3 center0 = front.subtract(forward.scale(length * t0));
      Vec3 center1 = front.subtract(forward.scale(length * t1));

      int alpha = (int) (60.0 * (1.0 - t0 * 0.85)); // strongest at the shoulders, fades back

      for (int segment = 0; segment < CONE_SEGMENTS; segment++) {
        double angle0 = (segment * Math.PI * 2.0) / CONE_SEGMENTS;
        double angle1 = ((segment + 1) * Math.PI * 2.0) / CONE_SEGMENTS;

        Vec3 a = ringPoint(center0, side, up, radius0, angle0);
        Vec3 b = ringPoint(center0, side, up, radius0, angle1);
        Vec3 c = ringPoint(center1, side, up, radius1, angle1);
        Vec3 d = ringPoint(center1, side, up, radius1, angle0);

        emitQuad(vertices, pose, a, b, c, d, alpha);
      }
    }
  }

  public static void renderShockwave(
    PoseStack poseStack,
    VertexConsumer vertices,
    Vec3 origin,
    Vec3 direction,
    float progress
  ) {
    if (direction.lengthSqr() < 1.0E-5) {
      return;
    }

    progress = Math.max(0.0F, Math.min(progress, 1.0F));

    Vec3 forward = direction.normalize();
    Vec3 side = getSideVector(forward);
    Vec3 up = side.cross(forward).normalize();

    double radius = 0.45 + progress * 2.1;
    double thickness = 0.10 + progress * 0.04;

    int alpha = (int) (190.0F * (1.0F - progress));

    Vec3 center = origin.add(forward.scale(0.25));
    PoseStack.Pose pose = poseStack.last();

    for (int segment = 0; segment < SHOCKWAVE_SEGMENTS; segment++) {
      double angle0 = (segment * Math.PI * 2.0) / SHOCKWAVE_SEGMENTS;
      double angle1 = ((segment + 1) * Math.PI * 2.0) / SHOCKWAVE_SEGMENTS;

      Vec3 innerA = ringPoint(center, side, up, radius, angle0);
      Vec3 innerB = ringPoint(center, side, up, radius, angle1);
      Vec3 outerB = ringPoint(center, side, up, radius + thickness, angle1);
      Vec3 outerA = ringPoint(center, side, up, radius + thickness, angle0);

      emitQuad(vertices, pose, innerA, innerB, outerB, outerA, alpha);
    }
  }

  private static Vec3 getSideVector(Vec3 direction) {
    Vec3 reference =
      Math.abs(direction.y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);

    return direction.cross(reference).normalize();
  }

  private static Vec3 ringPoint(
    Vec3 center,
    Vec3 side,
    Vec3 up,
    double radius,
    double angle
  ) {
    return center
      .add(side.scale(Math.cos(angle) * radius))
      .add(up.scale(Math.sin(angle) * radius));
  }

  private static void emitQuad(
    VertexConsumer vertices,
    PoseStack.Pose pose,
    Vec3 a,
    Vec3 b,
    Vec3 c,
    Vec3 d,
    int alpha
  ) {
    // front
    emitVertex(vertices, pose, a, alpha);
    emitVertex(vertices, pose, b, alpha);
    emitVertex(vertices, pose, c, alpha);
    emitVertex(vertices, pose, d, alpha);
    // back (lightning render type culls back faces)
    emitVertex(vertices, pose, d, alpha);
    emitVertex(vertices, pose, c, alpha);
    emitVertex(vertices, pose, b, alpha);
    emitVertex(vertices, pose, a, alpha);
  }

  private static void emitVertex(
    VertexConsumer vertices,
    PoseStack.Pose pose,
    Vec3 point,
    int alpha
  ) {
    vertices
      .addVertex(pose, (float) point.x, (float) point.y, (float) point.z)
      .setColor(205, 235, 255, alpha);
  }
}
