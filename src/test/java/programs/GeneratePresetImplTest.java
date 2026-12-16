package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GeneratePresetImplTest {

    private final GeneratePresetImpl generator =
            new GeneratePresetImpl();

    @Test
    void shouldReturnEmptyArmyForEmptyTemplates() {
        Army army = generator.generate(List.of(), 1500);

        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    void shouldReturnEmptyArmyWhenBudgetIsInsufficient() {
        Army army = generator.generate(
                List.of(unit("Knight", 100, 30, 50)), 10);

        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    void shouldNotExceedBudget() {
        Army army = generator.generate(templates(), 1500);

        int actualCost = army.getUnits().stream()
                .mapToInt(Unit::getCost)
                .sum();

        assertTrue(actualCost <= 1500);
        assertEquals(actualCost, army.getPoints());
    }

    @Test
    void shouldLimitUnitsOfEachType() {
        Army army = generator.generate(templates(), 10000);

        assertEquals(44, army.getUnits().size());

        for (Unit template : templates()) {
            long count = army.getUnits().stream()
                    .filter(unit -> unit.getUnitType()
                            .equals(template.getUnitType()))
                    .count();

            assertEquals(11, count);
        }
    }

    @Test
    void shouldPrioritizeAttackEfficiency() {
        Unit expensive = unit("Knight", 100, 30, 50);
        Unit efficient = unit("Archer", 50, 20, 20);

        Army army = generator.generate(
                List.of(expensive, efficient), 50);

        assertEquals(2, army.getUnits().size());
        assertEquals(40, army.getPoints());

        assertTrue(army.getUnits().stream()
                .allMatch(unit -> unit.getUnitType().equals("Archer")));
    }

    @Test
    void shouldUseHealthEfficiencyAsTieBreaker() {
        Unit first = unit("Archer", 40, 20, 20);
        Unit second = unit("Pikeman", 90, 30, 30);

        Army army = generator.generate(
                List.of(first, second), 30);

        assertEquals(1, army.getUnits().size());
        assertEquals("Pikeman",
                army.getUnits().getFirst().getUnitType());
    }

    @Test
    void shouldCreateIndependentUnitInstances() {
        Unit template = unit("Archer", 50, 20, 20);

        Army army = generator.generate(List.of(template), 40);

        Unit first = army.getUnits().get(0);
        Unit second = army.getUnits().get(1);

        assertNotSame(template, first);
        assertNotSame(first, second);

        first.setHealth(1);

        assertEquals(50, second.getHealth());
        assertEquals(50, template.getHealth());

        assertNotSame(first.getAttackBonuses(),
                second.getAttackBonuses());
    }

    @Test
    void shouldAssignUniqueNamesAndCoordinates() {
        Army army = generator.generate(templates(), 10000);

        List<Unit> units = army.getUnits();

        long uniqueNames = units.stream()
                .map(Unit::getName)
                .distinct()
                .count();

        long uniquePositions = units.stream()
                .map(unit -> unit.getxCoordinate()
                             + ":" + unit.getyCoordinate())
                .distinct()
                .count();

        assertEquals(units.size(), uniqueNames);
        assertEquals(units.size(), uniquePositions);

        for (Unit unit : units) {
            assertTrue(unit.getxCoordinate() >= 0);
            assertTrue(unit.getxCoordinate() <= 2);
            assertTrue(unit.getyCoordinate() >= 0);
            assertTrue(unit.getyCoordinate() <= 20);
            assertTrue(unit.isAlive());
        }
    }

    private List<Unit> templates() {
        return List.of(
                unit("Archer", 50, 20, 20),
                unit("Pikeman", 80, 25, 30),
                unit("Swordsman", 100, 30, 40),
                unit("Knight", 150, 40, 50)
        );
    }

    private Unit unit(String type, int health, int attack, int cost) {
        return new Unit(
                type,
                type,
                health,
                attack,
                cost,
                "melee",
                Map.of(),
                Map.of(),
                0,
                0
        );
    }
}
