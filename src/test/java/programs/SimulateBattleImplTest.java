package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Program;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

class SimulateBattleImplTest {

    private final List<String> turns = new ArrayList<>();

    private final SimulateBattleImpl simulator =
            new SimulateBattleImpl(
                    (attacker, target) -> turns.add(attacker.getName())
            );

    @Test
    void shouldNotStartBattleWithEmptyArmy() throws InterruptedException {
        Unit player = unit("Player", 10);

        simulator.simulate(army(player), army());

        assertTrue(turns.isEmpty());
    }

    @Test
    void shouldFinishImmediatelyAfterLastEnemyDies() {
        Unit player = unit("Player", 20);
        Unit computer = unit("Computer", 10);

        program(player, () -> kill(computer));
        program(computer, () -> fail("Dead unit must not attack"));

        runBattle(army(player), army(computer));

        assertEquals(List.of("Player"), turns);
        assertFalse(computer.isAlive());
    }

    @Test
    void shouldSortUnitsByDescendingAttack() {
        Unit weak = unit("Weak", 10);
        Unit strong = unit("Strong", 50);
        Unit enemy = unit("Enemy", 20);

        program(strong, () -> kill(enemy));
        program(weak, () -> fail("Strong unit must attack first"));
        program(enemy, () -> fail("Dead unit must not attack"));

        runBattle(army(weak, strong), army(enemy));

        assertEquals(List.of("Strong"), turns);
    }

    @Test
    void shouldAlternateTurnsBetweenArmies() {
        Unit p1 = unit("P1", 50);
        Unit p2 = unit("P2", 30);
        Unit c1 = unit("C1", 40);
        Unit c2 = unit("C2", 20);

        program(p1, () -> null);
        program(c1, () -> null);
        program(p2, () -> kill(c1));
        program(c2, () -> kill(p2));

        program(p1, new Supplier<>() {
            private int attacks;

            @Override
            public Unit get() {
                return ++attacks == 2 ? kill(c2) : null;
            }
        });

        runBattle(army(p2, p1), army(c2, c1));

        assertEquals(
                List.of("P1", "C1", "P2", "C2", "P1"),
                turns
        );
    }

    @Test
    void shouldSkipUnitsKilledBeforeTheirTurn() {
        Unit p1 = unit("P1", 50);
        Unit p2 = unit("P2", 30);
        Unit c1 = unit("C1", 40);
        Unit c2 = unit("C2", 20);

        program(p1, () -> kill(c1));
        program(c1, () -> fail("Dead unit must not attack"));
        program(c2, () -> null);
        program(p2, () -> kill(c2));

        runBattle(army(p1, p2), army(c1, c2));

        assertEquals(List.of("P1", "C2", "P2"), turns);
    }

    @Test
    void shouldAllowRemainingUnitsToFinishRound() {
        Unit p1 = unit("P1", 50);
        Unit p2 = unit("P2", 30);
        Unit p3 = unit("P3", 10);
        Unit c1 = unit("C1", 40);

        program(p1, () -> null);
        program(c1, () -> null);
        program(p2, () -> null);
        program(p3, () -> kill(c1));

        runBattle(army(p1, p2, p3), army(c1));

        assertEquals(
                List.of("P1", "C1", "P2", "P3"),
                turns
        );
    }

    @Test
    void shouldIgnoreInitiallyDeadUnits() {
        Unit dead = unit("Dead", 100);
        Unit player = unit("Player", 20);
        Unit enemy = unit("Enemy", 10);

        dead.setAlive(false);

        program(dead, () -> fail("Dead unit must not attack"));
        program(player, () -> kill(enemy));

        runBattle(army(dead, player), army(enemy));

        assertEquals(List.of("Player"), turns);
    }

    @Test
    void shouldPropagateInterruptedException() {
        Unit player = unit("Player", 20);
        Unit enemy = unit("Enemy", 10);

        player.setProgram(new Program(player, null, null, null) {
            @Override
            public Unit attack() throws InterruptedException {
                throw new InterruptedException("Battle interrupted");
            }
        });

        assertThrows(
                InterruptedException.class,
                () -> simulator.simulate(army(player), army(enemy))
        );
    }

    private void runBattle(Army player, Army computer) {
        assertTimeoutPreemptively(
                Duration.ofSeconds(2),
                () -> simulator.simulate(player, computer)
        );
    }

    private void program(Unit unit, Supplier<Unit> action) {
        unit.setProgram(new Program(unit, null, null, null) {
            @Override
            public Unit attack() {
                return action.get();
            }
        });
    }

    private Unit kill(Unit unit) {
        unit.setHealth(0);
        unit.setAlive(false);
        return unit;
    }

    private Army army(Unit... units) {
        return new Army(new ArrayList<>(List.of(units)));
    }

    private Unit unit(String name, int attack) {
        return new Unit(
                name,
                "Swordsman",
                100,
                attack,
                40,
                "melee",
                Map.of(),
                Map.of(),
                0,
                0
        );
    }
}
