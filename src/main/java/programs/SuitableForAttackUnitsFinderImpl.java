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

        boolean[][] occupied = new boolean[ARMY_WIDTH][FIELD_HEIGHT];

        for (int row = 0; row < ARMY_WIDTH; row++) {
            for (Unit unit : unitsByRow.get(row)) {
                if (unit.isAlive()) {
                    occupied[row][unit.getyCoordinate()] = true;
                }
            }
        }

        List<Unit> suitableUnits = new ArrayList<>();
        int direction = isLeftArmyTarget ? 1 : -1;

        for (int row = 0; row < ARMY_WIDTH; row++) {
            int adjacentRow = row + direction;

            for (Unit unit : unitsByRow.get(row)) {
                if (!unit.isAlive()) {
                    continue;
                }

                boolean outsideArmy =
                        adjacentRow < 0 || adjacentRow >= ARMY_WIDTH;

                if (outsideArmy
                    || !occupied[adjacentRow][unit.getyCoordinate()]) {
                    suitableUnits.add(unit);
                }
            }
        }

        return suitableUnits;
    }
}
