package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl
        implements SuitableForAttackUnitsFinder {

    private static final int ARMY_WIDTH = 3;
    private static final int FIELD_HEIGHT = 21;

    @Override
    public List<Unit> getSuitableUnits(
            List<List<Unit>> unitsByRow,
            boolean isLeftArmyTarget) {

        boolean[][] occupied = buildOccupancyGrid(unitsByRow);
        int direction = isLeftArmyTarget ? 1 : -1;

        List<Unit> suitableUnits = new ArrayList<>();

        for (int row = 0; row < ARMY_WIDTH; row++) {
            int adjacentRow = row + direction;

            for (Unit unit : unitsByRow.get(row)) {
                if (isExposed(unit, adjacentRow, occupied)) {
                    suitableUnits.add(unit);
                }
            }
        }

        return suitableUnits;
    }

    private boolean[][] buildOccupancyGrid(
            List<List<Unit>> unitsByRow) {

        boolean[][] occupied =
                new boolean[ARMY_WIDTH][FIELD_HEIGHT];

        for (int row = 0; row < ARMY_WIDTH; row++) {
            for (Unit unit : unitsByRow.get(row)) {
                if (unit.isAlive()) {
                    occupied[row][unit.getyCoordinate()] = true;
                }
            }
        }

        return occupied;
    }

    private boolean isExposed(
            Unit unit,
            int adjacentRow,
            boolean[][] occupied) {

        if (!unit.isAlive()) {
            return false;
        }

        return isOutsideArmy(adjacentRow)
               || !occupied[adjacentRow][unit.getyCoordinate()];
    }

    private boolean isOutsideArmy(int row) {
        return row < 0 || row >= ARMY_WIDTH;
    }
}
