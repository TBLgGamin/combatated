package io.github.tblggamin.combatated.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A Skywars map high above a superflat world, built once per run: a square middle island with stone towers and a lava
 * ring where the fights happen, and a ring of tree islands around it. The seed keeps every run identical.
 */
final class Arena {
    /** The top grass layer of every island; players stand one block higher. */
    static final int TOP = Stage.FLOOR_Y - 1;

    private static final int RING_ISLANDS = 12;
    private static final double RING_RADIUS = 34.0;
    private static final long SEED = 7L;

    private final Random random = new Random(SEED);
    private final List<String> commands = new ArrayList<>();

    private Arena() {}

    static void build(Stage stage) {
        Arena arena = new Arena();
        arena.middle();
        for (int i = 0; i < RING_ISLANDS; i++) {
            double angle = 2.0 * Math.PI * i / RING_ISLANDS;
            arena.ringIsland(
                    (int) Math.round(Math.sin(angle) * RING_RADIUS), (int) Math.round(Math.cos(angle) * RING_RADIUS));
        }
        arena.commands.add("time set 5000");
        arena.commands.add("weather clear");
        stage.commands(arena.commands);
        stage.waitTicks(60);
    }

    /** The middle island: grass with a lava ring, four stone towers and chests, over a stone underside. */
    private void middle() {
        int half = 8;
        fill(-half, TOP, -half, half, TOP, half, "grass_block");
        fill(-half, TOP - 1, -half, half, TOP - 2, half, "dirt");
        underside(0, 0, half + 0.5, 9);
        // The lava ring sits two blocks in from the edge, with a gap on every side to walk out over.
        fill(-6, TOP, -6, 6, TOP, -6, "lava");
        fill(-6, TOP, 6, 6, TOP, 6, "lava");
        fill(-6, TOP, -6, -6, TOP, 6, "lava");
        fill(6, TOP, -6, 6, TOP, 6, "lava");
        for (int gap = -1; gap <= 1; gap++) {
            set(gap, TOP, -6, "grass_block");
            set(gap, TOP, 6, "grass_block");
            set(-6, TOP, gap, "grass_block");
            set(6, TOP, gap, "grass_block");
        }
        for (int[] corner : new int[][] {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}}) {
            tower(corner[0], corner[1]);
        }
        set(-3, TOP + 1, -4, "chest[facing=east]");
        set(3, TOP + 1, 4, "chest[facing=west]");
        set(4, TOP + 1, -3, "chest[facing=south]");
        set(-4, TOP + 1, 3, "chest[facing=north]");
    }

    private void tower(int x, int z) {
        int height = 3 + random.nextInt(2);
        fill(x, TOP + 1, z, x + (x < 0 ? -1 : 1), TOP + height, z + (z < 0 ? -1 : 1), "stone_bricks");
        set(x, TOP + 1, z, "mossy_stone_bricks");
        set(x, TOP + height + 1, z, "cobblestone_wall");
        set(x + (x < 0 ? -1 : 1), TOP + height + 1, z + (z < 0 ? -1 : 1), "cobblestone_wall");
        set(x, TOP + 2, z + (z < 0 ? -1 : 1), "cracked_stone_bricks");
    }

    /** A round island with a tree, a pond and a chest. */
    private void ringIsland(int cx, int cz) {
        double radius = 4.5 + random.nextDouble() * 1.5;
        disk(cx, TOP, cz, radius, "grass_block");
        disk(cx, TOP - 1, cz, radius, "dirt");
        disk(cx, TOP - 2, cz, radius - 0.6, "dirt");
        underside(cx, cz, radius - 0.6, 7 + random.nextInt(3));
        int pondX = cx + (random.nextBoolean() ? 2 : -2);
        int pondZ = cz + (random.nextBoolean() ? 1 : -1);
        fill(pondX, TOP, pondZ, pondX + 1, TOP, pondZ + 1, "water");
        commands.add("place feature minecraft:" + (random.nextInt(3) == 0 ? "fancy_oak" : "oak") + " "
                + (cx - pondX + cx) + " " + (TOP + 1) + " " + (cz - pondZ + cz));
        set(cx, TOP + 1, cz + (pondZ > cz ? -3 : 3), "chest");
    }

    /** A rough stone cone under an island, wide at the top and narrowing to a point. */
    private void underside(int cx, int cz, double radius, int depth) {
        for (int layer = 0; layer < depth; layer++) {
            double shrink = Math.pow((layer + 1.0) / depth, 0.8);
            double layerRadius = radius * (1.0 - shrink) + random.nextDouble() * 0.8;
            if (layerRadius < 0.5) {
                break;
            }
            String block = layer < 2 ? "stone" : random.nextInt(4) == 0 ? "andesite" : "stone";
            disk(cx, TOP - 3 - layer, cz, layerRadius, block);
        }
    }

    private void disk(int cx, int y, int cz, double radius, String block) {
        int reach = (int) Math.ceil(radius);
        for (int dz = -reach; dz <= reach; dz++) {
            double span = Math.sqrt(Math.max(0.0, radius * radius - dz * dz));
            int width = (int) Math.round(span);
            if (width > 0 || Math.abs(dz) <= radius) {
                fill(cx - width, y, cz + dz, cx + width, y, cz + dz, block);
            }
        }
    }

    private void fill(int x1, int y1, int z1, int x2, int y2, int z2, String block) {
        commands.add("fill " + x1 + " " + y1 + " " + z1 + " " + x2 + " " + y2 + " " + z2 + " minecraft:" + block);
    }

    private void set(int x, int y, int z, String block) {
        commands.add("setblock " + x + " " + y + " " + z + " minecraft:" + block);
    }
}
