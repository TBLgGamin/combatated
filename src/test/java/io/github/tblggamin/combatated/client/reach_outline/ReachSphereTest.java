package io.github.tblggamin.combatated.client.reach_outline;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReachSphereTest {
    private static final double DELTA = 1e-9;

    private record Part(boolean inReach, double x0, double y0, double z0, double x1, double y1, double z1) {}

    private final ReachSphere sphere = new ReachSphere();
    private final List<Part> parts = new ArrayList<>();
    private final ReachSphere.Parts recorder =
            (inReach, x0, y0, z0, x1, y1, z1) -> parts.add(new Part(inReach, x0, y0, z0, x1, y1, z1));

    @BeforeEach
    void unitSphereAtTheOrigin() {
        sphere.set(0.0, 0.0, 0.0, 1.0);
    }

    @Test
    void edgeInsideTheSphereIsOnePartInReach() {
        sphere.splitEdge(-0.5, 0.0, 0.0, 0.5, 0.0, 0.0, recorder);

        assertParts(new Part(true, -0.5, 0.0, 0.0, 0.5, 0.0, 0.0));
    }

    @Test
    void edgeOutsideTheSphereIsOnePartOutOfReach() {
        sphere.splitEdge(2.0, 2.0, 0.0, 3.0, 2.0, 0.0, recorder);

        assertParts(new Part(false, 2.0, 2.0, 0.0, 3.0, 2.0, 0.0));
    }

    @Test
    void edgeBeyondTheSphereOnALineThroughItIsOutOfReach() {
        sphere.splitEdge(2.0, 0.0, 0.0, 3.0, 0.0, 0.0, recorder);

        assertParts(new Part(false, 2.0, 0.0, 0.0, 3.0, 0.0, 0.0));
    }

    @Test
    void edgeLeavingTheSphereIsCutOnceAtItsSurface() {
        sphere.splitEdge(0.0, 0.0, 0.0, 2.0, 0.0, 0.0, recorder);

        assertParts(new Part(true, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0), new Part(false, 1.0, 0.0, 0.0, 2.0, 0.0, 0.0));
    }

    @Test
    void edgeEnteringTheSphereIsCutOnceAtItsSurface() {
        sphere.splitEdge(2.0, 0.0, 0.0, 0.0, 0.0, 0.0, recorder);

        assertParts(new Part(false, 2.0, 0.0, 0.0, 1.0, 0.0, 0.0), new Part(true, 1.0, 0.0, 0.0, 0.0, 0.0, 0.0));
    }

    @Test
    void edgeCrossingTheSphereTwiceIsCutIntoThreeParts() {
        sphere.splitEdge(-2.0, 0.0, 0.0, 2.0, 0.0, 0.0, recorder);

        assertParts(
                new Part(false, -2.0, 0.0, 0.0, -1.0, 0.0, 0.0),
                new Part(true, -1.0, 0.0, 0.0, 1.0, 0.0, 0.0),
                new Part(false, 1.0, 0.0, 0.0, 2.0, 0.0, 0.0));
    }

    @Test
    void edgeAwayFromTheCenterIsCutWhereTheSurfaceCrossesIt() {
        // 0.6^2 + 0.8^2 = 1.
        sphere.splitEdge(-2.0, 0.6, 0.0, 2.0, 0.6, 0.0, recorder);

        assertParts(
                new Part(false, -2.0, 0.6, 0.0, -0.8, 0.6, 0.0),
                new Part(true, -0.8, 0.6, 0.0, 0.8, 0.6, 0.0),
                new Part(false, 0.8, 0.6, 0.0, 2.0, 0.6, 0.0));
    }

    @Test
    void boxInsideTheSphereHasTwelveEdgesInReach() {
        sphere.split(-0.3, -0.3, -0.3, 0.3, 0.3, 0.3, recorder);

        assertEquals(12, parts.size());
        assertEquals(12, countInReach(true));
    }

    @Test
    void boxOutsideTheSphereHasTwelveEdgesOutOfReach() {
        sphere.split(2.0, 2.0, 2.0, 3.0, 3.0, 3.0, recorder);

        assertEquals(12, parts.size());
        assertEquals(12, countInReach(false));
    }

    @Test
    void boxCrossingTheSphereHasPartsOfBoth() {
        // The four edges along x leave the sphere, the four edges at x = 0.5 stay in it, the four at x = 2 stay out.
        sphere.split(0.5, -0.5, -0.5, 2.0, 0.5, 0.5, recorder);

        assertEquals(16, parts.size());
        assertEquals(8, countInReach(true));
        assertEquals(8, countInReach(false));
    }

    @Test
    void distanceToABoxAroundTheCenterIsZero() {
        assertEquals(0.0, sphere.distanceSq(-1.0, -1.0, -1.0, 1.0, 1.0, 1.0), DELTA);
    }

    @Test
    void distanceToABoxIsMeasuredToItsClosestPoint() {
        assertEquals(9.0, sphere.distanceSq(3.0, -1.0, -1.0, 4.0, 1.0, 1.0), DELTA);
        assertEquals(25.0, sphere.distanceSq(3.0, 4.0, -1.0, 4.0, 5.0, 1.0), DELTA);
    }

    private long countInReach(boolean inReach) {
        return parts.stream().filter(part -> part.inReach() == inReach).count();
    }

    private void assertParts(Part... expected) {
        assertEquals(expected.length, parts.size());
        for (int i = 0; i < expected.length; i++) {
            Part want = expected[i];
            Part got = parts.get(i);
            assertEquals(want.inReach(), got.inReach(), "part " + i);
            assertEquals(want.x0(), got.x0(), DELTA, "part " + i);
            assertEquals(want.y0(), got.y0(), DELTA, "part " + i);
            assertEquals(want.z0(), got.z0(), DELTA, "part " + i);
            assertEquals(want.x1(), got.x1(), DELTA, "part " + i);
            assertEquals(want.y1(), got.y1(), DELTA, "part " + i);
            assertEquals(want.z1(), got.z1(), DELTA, "part " + i);
        }
    }
}
