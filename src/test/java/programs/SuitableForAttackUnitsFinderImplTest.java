package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SuitableForAttackUnitsFinderImplTest {

    private final SuitableForAttackUnitsFinderImpl finder =
            new SuitableForAttackUnitsFinderImpl();

    @Test
    void shouldReturnEmptyListForEmptyArmy() {
        var result = finder.getSuitableUnits(
                List.of(List.of(), List.of(), List.of()), true);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldSelectExposedUnitFromLeftArmy() {
        Unit rear = unit(0, 5);
        Unit middle = unit(1, 5);
        Unit front = unit(2, 5);

        var result = finder.getSuitableUnits(
                List.of(List.of(rear), List.of(middle), List.of(front)),
                true);

        assertEquals(List.of(front), result);
    }

    @Test
    void shouldSelectExposedUnitFromRightArmy() {
        Unit front = unit(24, 5);
        Unit middle = unit(25, 5);
        Unit rear = unit(26, 5);

        var result = finder.getSuitableUnits(
                List.of(List.of(front), List.of(middle), List.of(rear)),
                false);

        assertEquals(List.of(front), result);
    }

    @Test
    void shouldSelectUnitsSeparatedByEmptyCell() {
        Unit rear = unit(0, 5);
        Unit front = unit(2, 5);

        var result = finder.getSuitableUnits(
                List.of(List.of(rear), List.of(), List.of(front)),
                true);

        assertEquals(List.of(rear, front), result);
    }

    @Test
    void shouldIgnoreDeadUnits() {
        Unit alive = unit(0, 5);
        Unit dead = unit(1, 5);
        dead.setAlive(false);

        var result = finder.getSuitableUnits(
                List.of(List.of(alive), List.of(dead), List.of()),
                true);

        assertEquals(List.of(alive), result);
    }

    @Test
    void shouldNotBlockUnitsAtDifferentYCoordinates() {
        Unit first = unit(0, 5);
        Unit second = unit(1, 6);

        var result = finder.getSuitableUnits(
                List.of(List.of(first), List.of(second), List.of()),
                true);

        assertEquals(List.of(first, second), result);
    }

    @Test
    void shouldSupportShufflingReturnedList() {
        Unit first = unit(2, 0);
        Unit second = unit(2, 20);

        var result = finder.getSuitableUnits(
                List.of(List.of(), List.of(), List.of(first, second)),
                true);

        assertEquals(2, result.size());
        assertDoesNotThrow(() -> Collections.shuffle(result));
        assertTrue(result.containsAll(List.of(first, second)));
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
