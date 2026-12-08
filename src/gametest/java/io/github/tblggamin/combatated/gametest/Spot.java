package io.github.tblggamin.combatated.gametest;

/**
 * Where a player stands and which way it looks: x and z on the arena floor, yaw and pitch in degrees. Yaw 0 faces +z
 * and a positive pitch looks down.
 */
record Spot(double x, double z, float yaw, float pitch) {
    private static final double EYE_HEIGHT = 1.62;

    /** Standing at (x, z) and looking straight ahead along +z. */
    static Spot at(double x, double z) {
        return new Spot(x, z, 0.0F, 0.0F);
    }

    /** The same spot looking in the given direction. */
    Spot looking(float newYaw, float newPitch) {
        return new Spot(x, z, newYaw, newPitch);
    }

    /** The same spot looking at the point (targetX, targetZ), {@code targetHeight} blocks above the floor. */
    Spot lookingAt(double targetX, double targetHeight, double targetZ) {
        double dx = targetX - x;
        double dz = targetZ - z;
        float newYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float newPitch = (float) -Math.toDegrees(Math.atan2(targetHeight - EYE_HEIGHT, Math.hypot(dx, dz)));
        return new Spot(x, z, newYaw, newPitch);
    }
}
