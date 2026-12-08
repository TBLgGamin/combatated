package io.github.tblggamin.combatated.client.reach_outline;

/**
 * The sphere of blocks you can reach, centered on your eye. It measures how far a box is and cuts the edges of a box
 * where they cross the surface of the sphere, so every part of an edge can be drawn by whether you can hit it.
 *
 * <p>Holds only the sphere, so measuring and cutting allocate nothing.
 */
final class ReachSphere {
    /** Receives the parts of the edges of a box. */
    interface Parts {
        /**
         * One part of an edge, from its first point to its second in the direction of the edge.
         *
         * @param inReach whether every point of the part is within reach
         */
        void part(boolean inReach, double x0, double y0, double z0, double x1, double y1, double z1);
    }

    private double x;
    private double y;
    private double z;
    private double radius;

    /** Centers the sphere on the point (x, y, z) and gives it the radius. */
    void set(double x, double y, double z, double radius) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.radius = radius;
    }

    /** The squared distance from the center to the closest point of the box, 0 while the center is inside it. */
    double distanceSq(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        double dx = Math.max(Math.max(minX - x, x - maxX), 0.0);
        double dy = Math.max(Math.max(minY - y, y - maxY), 0.0);
        double dz = Math.max(Math.max(minZ - z, z - maxZ), 0.0);
        return dx * dx + dy * dy + dz * dz;
    }

    /** Cuts the 12 edges of the box, each from its lower to its higher end. The box needs a size in every direction. */
    void split(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, Parts parts) {
        splitEdge(minX, minY, minZ, maxX, minY, minZ, parts);
        splitEdge(minX, maxY, minZ, maxX, maxY, minZ, parts);
        splitEdge(minX, minY, maxZ, maxX, minY, maxZ, parts);
        splitEdge(minX, maxY, maxZ, maxX, maxY, maxZ, parts);
        splitEdge(minX, minY, minZ, minX, maxY, minZ, parts);
        splitEdge(maxX, minY, minZ, maxX, maxY, minZ, parts);
        splitEdge(minX, minY, maxZ, minX, maxY, maxZ, parts);
        splitEdge(maxX, minY, maxZ, maxX, maxY, maxZ, parts);
        splitEdge(minX, minY, minZ, minX, minY, maxZ, parts);
        splitEdge(maxX, minY, minZ, maxX, minY, maxZ, parts);
        splitEdge(minX, maxY, minZ, minX, maxY, maxZ, parts);
        splitEdge(maxX, maxY, minZ, maxX, maxY, maxZ, parts);
    }

    /** Cuts the edge from the first point to the second into the parts within reach and the parts out of it. */
    void splitEdge(double x0, double y0, double z0, double x1, double y1, double z1, Parts parts) {
        double dx = x1 - x0;
        double dy = y1 - y0;
        double dz = z1 - z0;
        double ox = x0 - x;
        double oy = y0 - y;
        double oz = z0 - z;
        // The point t of the way along the edge is within reach while a * t^2 + 2 * b * t + c <= 0.
        double a = dx * dx + dy * dy + dz * dz;
        double b = ox * dx + oy * dy + oz * dz;
        double c = ox * ox + oy * oy + oz * oz - radius * radius;
        double discriminant = b * b - a * c;
        if (discriminant < 0.0) {
            parts.part(false, x0, y0, z0, x1, y1, z1);
            return;
        }
        double root = Math.sqrt(discriminant);
        double enter = Math.max((-b - root) / a, 0.0);
        double exit = Math.min((-b + root) / a, 1.0);
        if (enter >= exit) {
            parts.part(false, x0, y0, z0, x1, y1, z1);
            return;
        }
        double enterX = x0 + enter * dx;
        double enterY = y0 + enter * dy;
        double enterZ = z0 + enter * dz;
        double exitX = x0 + exit * dx;
        double exitY = y0 + exit * dy;
        double exitZ = z0 + exit * dz;
        if (enter > 0.0) {
            parts.part(false, x0, y0, z0, enterX, enterY, enterZ);
        }
        parts.part(true, enterX, enterY, enterZ, exitX, exitY, exitZ);
        if (exit < 1.0) {
            parts.part(false, exitX, exitY, exitZ, x1, y1, z1);
        }
    }
}
