package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UnitTargetPathFinderImplTest {

    private final UnitTargetPathFinderImpl finder =
            new UnitTargetPathFinderImpl();

    @Test
    void shouldFindStraightPath() {
        Unit attacker = unit(0, 0);
        Unit target = unit(5, 0);

        List<Edge> path = finder.getTargetPath(
                attacker, target, List.of(attacker, target));

        assertEquals(6, path.size());
        assertValidPath(path, attacker, target);
    }

    @Test
    void shouldFindDiagonalPath() {
        Unit attacker = unit(0, 0);
        Unit target = unit(5, 5);

        List<Edge> path = finder.getTargetPath(
                attacker, target, List.of(attacker, target));

        assertEquals(6, path.size());
        assertValidPath(path, attacker, target);
    }

    @Test
    void shouldAvoidOccupiedCells() {
        Unit attacker = unit(0, 0);
        Unit target = unit(4, 0);
        Unit obstacle = unit(2, 0);

        List<Edge> path = finder.getTargetPath(
                attacker, target,
                List.of(attacker, target, obstacle));

        assertEquals(5, path.size());
        assertValidPath(path, attacker, target);

        assertFalse(path.stream().anyMatch(
                edge -> edge.getX() == 2 && edge.getY() == 0));
    }

    @Test
    void shouldFindShortestDetourAroundWall() {
        Unit attacker = unit(0, 0);
        Unit target = unit(2, 0);

        List<Unit> units = List.of(
                attacker,
                target,
                unit(1, 0),
                unit(1, 1),
                unit(1, 2)
        );

        List<Edge> path = finder.getTargetPath(
                attacker, target, units);

        assertEquals(7, path.size());
        assertValidPath(path, attacker, target);

        for (Edge edge : path) {
            assertFalse(edge.getX() == 1 && edge.getY() <= 2);
        }
    }

    @Test
    void shouldIgnoreDeadUnits() {
        Unit attacker = unit(0, 0);
        Unit target = unit(2, 2);

        Unit dead = unit(1, 1);
        dead.setAlive(false);

        List<Edge> path = finder.getTargetPath(
                attacker, target,
                List.of(attacker, target, dead));

        assertEquals(3, path.size());
        assertValidPath(path, attacker, target);

        assertEquals(1, path.get(1).getX());
        assertEquals(1, path.get(1).getY());
    }

    @Test
    void shouldReturnEmptyPathWhenTargetIsUnreachable() {
        Unit attacker = unit(0, 0);
        Unit target = unit(2, 0);

        List<Unit> units = new ArrayList<>();
        units.add(attacker);
        units.add(target);

        for (int y = 0; y < 21; y++) {
            units.add(unit(1, y));
        }

        List<Edge> path = finder.getTargetPath(
                attacker, target, units);

        assertTrue(path.isEmpty());
    }

    @Test
    void shouldReturnSingleCellForSamePosition() {
        Unit attacker = unit(5, 5);
        Unit target = unit(5, 5);

        List<Edge> path = finder.getTargetPath(
                attacker, target, List.of(attacker, target));

        assertEquals(1, path.size());
        assertValidPath(path, attacker, target);
    }

    @Test
    void shouldFindPathBetweenOppositeCorners() {
        Unit attacker = unit(0, 0);
        Unit target = unit(26, 20);

        List<Edge> path = finder.getTargetPath(
                attacker, target, List.of(attacker, target));

        assertEquals(27, path.size());
        assertValidPath(path, attacker, target);
    }

    @Test
    void shouldReturnEmptyPathForInvalidCoordinates() {
        Unit attacker = unit(0, 0);
        Unit target = unit(27, 21);

        List<Edge> path = finder.getTargetPath(
                attacker, target, List.of(attacker, target));

        assertTrue(path.isEmpty());
    }

    private void assertValidPath(
            List<Edge> path, Unit attacker, Unit target) {

        assertFalse(path.isEmpty());

        assertEquals(attacker.getxCoordinate(),
                path.getFirst().getX());

        assertEquals(attacker.getyCoordinate(),
                path.getFirst().getY());

        assertEquals(target.getxCoordinate(),
                path.getLast().getX());

        assertEquals(target.getyCoordinate(),
                path.getLast().getY());

        for (int i = 0; i < path.size(); i++) {
            Edge current = path.get(i);

            assertTrue(current.getX() >= 0
                       && current.getX() < 27);

            assertTrue(current.getY() >= 0
                       && current.getY() < 21);

            if (i == 0) {
                continue;
            }

            Edge previous = path.get(i - 1);

            int dx = Math.abs(
                    current.getX() - previous.getX());

            int dy = Math.abs(
                    current.getY() - previous.getY());

            assertEquals(1, Math.max(dx, dy));
        }
    }

    private Unit unit(int x, int y) {
        return new Unit(
                "Unit-" + x + "-" + y,
                "Swordsman",
                100,
                10,
                40,
                "melee",
                Map.of(),
                Map.of(),
                x,
                y
        );
    }
}
