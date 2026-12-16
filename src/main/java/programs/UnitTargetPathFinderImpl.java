package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    private static final int[][] DIRECTIONS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1}, {0, 1},
            {1, -1}, {1, 0}, {1, 1}
    };

    @Override
    public List<Edge> getTargetPath(
            Unit attackUnit,
            Unit targetUnit,
            List<Unit> existingUnitList) {

        Cell start = Cell.from(attackUnit);
        Cell target = Cell.from(targetUnit);

        if (!start.isInsideField() || !target.isInsideField()) {
            return Collections.emptyList();
        }

        SearchGrid grid = new SearchGrid(
                attackUnit, targetUnit, existingUnitList);

        Queue<Cell> frontier = new ArrayDeque<>();

        grid.visit(start, null);
        frontier.add(start);

        while (!frontier.isEmpty()) {
            Cell current = frontier.remove();

            if (current.equals(target)) {
                return grid.restorePath(current);
            }

            for (int[] direction : DIRECTIONS) {
                Cell next = current.move(
                        direction[0], direction[1]);

                if (grid.canVisit(next)) {
                    grid.visit(next, current);
                    frontier.add(next);
                }
            }
        }

        return Collections.emptyList();
    }

    private record Cell(int x, int y) {

        private static Cell from(Unit unit) {
            return new Cell(
                    unit.getxCoordinate(),
                    unit.getyCoordinate());
        }

        private Cell move(int dx, int dy) {
            return new Cell(x + dx, y + dy);
        }

        private boolean isInsideField() {
            return x >= 0 && x < WIDTH
                   && y >= 0 && y < HEIGHT;
        }

        private Edge toEdge() {
            return new Edge(x, y);
        }
    }

    private static final class SearchGrid {

        private final boolean[][] blocked =
                new boolean[WIDTH][HEIGHT];

        private final boolean[][] visited =
                new boolean[WIDTH][HEIGHT];

        private final Cell[][] previous =
                new Cell[WIDTH][HEIGHT];

        private SearchGrid(
                Unit attacker,
                Unit target,
                List<Unit> units) {

            for (Unit unit : units) {
                if (!unit.isAlive()
                    || unit == attacker
                    || unit == target) {
                    continue;
                }

                Cell cell = Cell.from(unit);

                if (cell.isInsideField()) {
                    blocked[cell.x()][cell.y()] = true;
                }
            }
        }

        private boolean canVisit(Cell cell) {
            return cell.isInsideField()
                   && !blocked[cell.x()][cell.y()]
                   && !visited[cell.x()][cell.y()];
        }

        private void visit(Cell cell, Cell predecessor) {
            visited[cell.x()][cell.y()] = true;
            previous[cell.x()][cell.y()] = predecessor;
        }

        private List<Edge> restorePath(Cell target) {
            List<Edge> path = new ArrayList<>();

            Cell current = target;

            while (current != null) {
                path.add(current.toEdge());
                current = previous[current.x()][current.y()];
            }

            Collections.reverse(path);

            return path;
        }
    }
}
