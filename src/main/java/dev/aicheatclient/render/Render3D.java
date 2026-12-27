package dev.aicheatclient.render;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Matrix4f;

/** Shared camera-relative line and primitive renderer for Minecraft 1.19.2. */
public final class Render3D {
    private static final double MIN_LINE_LENGTH_SQUARED = 1.0E-12D;

    private Render3D() { }

    public static void line(MatrixStack matrices, VertexConsumer vertices,
                            double ax, double ay, double az,
                            double bx, double by, double bz,
                            int color, float alpha) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double lengthSquared = dx * dx + dy * dy + dz * dz;
        if (lengthSquared <= MIN_LINE_LENGTH_SQUARED) return;

        double inverseLength = 1.0D / Math.sqrt(lengthSquared);
        float nx = (float) (dx * inverseLength);
        float ny = (float) (dy * inverseLength);
        float nz = (float) (dz * inverseLength);

        float red = Palette.red(color);
        float green = Palette.green(color);
        float blue = Palette.blue(color);
        float a = Math.max(0.0F, Math.min(1.0F, alpha));
        Matrix4f positionMatrix = matrices.peek().getPositionMatrix();

        vertices.vertex(positionMatrix, (float) ax, (float) ay, (float) az)
                .color(red, green, blue, a)
                .normal(matrices.peek().getNormalMatrix(), nx, ny, nz)
                .next();
        vertices.vertex(positionMatrix, (float) bx, (float) by, (float) bz)
                .color(red, green, blue, a)
                .normal(matrices.peek().getNormalMatrix(), nx, ny, nz)
                .next();
    }

    public static void box(MatrixStack matrices, VertexConsumer vertices,
                           net.minecraft.util.math.Box box, int color, float alpha) {
        double x1 = box.minX, y1 = box.minY, z1 = box.minZ;
        double x2 = box.maxX, y2 = box.maxY, z2 = box.maxZ;
        line(matrices, vertices, x1, y1, z1, x2, y1, z1, color, alpha);
        line(matrices, vertices, x2, y1, z1, x2, y1, z2, color, alpha);
        line(matrices, vertices, x2, y1, z2, x1, y1, z2, color, alpha);
        line(matrices, vertices, x1, y1, z2, x1, y1, z1, color, alpha);
        line(matrices, vertices, x1, y2, z1, x2, y2, z1, color, alpha);
        line(matrices, vertices, x2, y2, z1, x2, y2, z2, color, alpha);
        line(matrices, vertices, x2, y2, z2, x1, y2, z2, color, alpha);
        line(matrices, vertices, x1, y2, z2, x1, y2, z1, color, alpha);
        line(matrices, vertices, x1, y1, z1, x1, y2, z1, color, alpha);
        line(matrices, vertices, x2, y1, z1, x2, y2, z1, color, alpha);
        line(matrices, vertices, x2, y1, z2, x2, y2, z2, color, alpha);
        line(matrices, vertices, x1, y1, z2, x1, y2, z2, color, alpha);
    }

    /** Smooth hue-shifting ring, still depth-tested by the caller's line layer. */
    public static void gradientCircle(MatrixStack matrices, VertexConsumer vertices,
                                      double centerX, double y, double centerZ, double radius,
                                      float alpha, double phase, int segments, double hueOffset) {
        if (segments < 3 || radius <= 0.0D) return;
        double previousX = centerX + Math.cos(phase) * radius;
        double previousZ = centerZ + Math.sin(phase) * radius;
        for (int i = 1; i <= segments; i++) {
            double angle = phase + Math.PI * 2.0D * i / segments;
            double nextX = centerX + Math.cos(angle) * radius;
            double nextZ = centerZ + Math.sin(angle) * radius;
            int color = java.awt.Color.HSBtoRGB((float) ((i / (double) segments + hueOffset) % 1.0D), 0.78F, 1.0F);
            line(matrices, vertices, previousX, y, previousZ, nextX, y, nextZ, color, alpha);
            previousX = nextX;
            previousZ = nextZ;
        }
    }

    public static void circle(MatrixStack matrices, VertexConsumer vertices,
                              double centerX, double y, double centerZ, double radius,
                              int color, float alpha, double phase, int segments) {
        if (segments < 3 || radius <= 0.0D) return;
        double previousX = centerX + Math.cos(phase) * radius;
        double previousZ = centerZ + Math.sin(phase) * radius;
        for (int i = 1; i <= segments; i++) {
            double angle = phase + Math.PI * 2.0D * i / segments;
            double nextX = centerX + Math.cos(angle) * radius;
            double nextZ = centerZ + Math.sin(angle) * radius;
            line(matrices, vertices, previousX, y, previousZ,
                    nextX, y, nextZ, color, alpha);
            previousX = nextX;
            previousZ = nextZ;
        }
    }

    public static void diamond(MatrixStack matrices, VertexConsumer vertices,
                               double x, double y, double z, double radius, double height,
                               int color, float alpha, double rotation) {
        double[][] points = new double[6][3];
        points[0] = new double[]{x, y + height, z};
        points[1] = new double[]{x, y - height, z};
        for (int i = 0; i < 4; i++) {
            double angle = rotation + Math.PI * 0.5D * i;
            points[i + 2] = new double[]{
                    x + Math.cos(angle) * radius, y, z + Math.sin(angle) * radius
            };
        }
        for (int i = 0; i < 4; i++) {
            int next = (i + 1) % 4 + 2;
            edge(matrices, vertices, points[0], points[i + 2], color, alpha);
            edge(matrices, vertices, points[1], points[i + 2], color, alpha);
            edge(matrices, vertices, points[i + 2], points[next], color, alpha);
        }
    }

    private static void edge(MatrixStack matrices, VertexConsumer vertices,
                             double[] from, double[] to, int color, float alpha) {
        line(matrices, vertices, from[0], from[1], from[2],
                to[0], to[1], to[2], color, alpha);
    }
}