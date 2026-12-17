package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Program;
import org.openjdk.jmh.annotations.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@State(Scope.Thread)
public class SimulateBattleBenchmark {

    @Param({"10", "100", "1000", "10000"})
    public int armySize;

    private SimulateBattleImpl simulator;
    private Army playerArmy;
    private Army computerArmy;

    @Setup(Level.Trial)
    public void setup() {
        simulator = new SimulateBattleImpl(
                (attacker, target) -> {});

        List<Unit> players = new ArrayList<>();
        List<Unit> computers = new ArrayList<>();

        Random random = new Random(42);

        for (int i = 0; i < armySize; i++) {
            players.add(BenchmarkUnits.create(
                    "Player-" + i,
                    "Swordsman",
                    100,
                    random.nextInt(1, 101),
                    40, 0, 0
            ));

            computers.add(BenchmarkUnits.create(
                    "Computer-" + i,
                    "Swordsman",
                    100,
                    random.nextInt(1, 101),
                    40, 0, 0
            ));
        }

        playerArmy = new Army(players);
        computerArmy = new Army(computers);

        for (int i = 0; i < armySize; i++) {
            Unit player = players.get(i);
            Unit computer = computers.get(i);

            player.setProgram(
                    new BenchmarkProgram(player, computer));

            computer.setProgram(
                    new BenchmarkProgram(computer, null));
        }
    }

    @Setup(Level.Invocation)
    public void resetArmies() {
        resetArmy(playerArmy);
        resetArmy(computerArmy);
    }

    private void resetArmy(Army army) {
        for (Unit unit : army.getUnits()) {
            unit.setHealth(100);
            unit.setAlive(true);
        }
    }

    @Benchmark
    public void simulate() throws InterruptedException {
        simulator.simulate(playerArmy, computerArmy);
    }

    private static final class BenchmarkProgram
            extends Program {

        private final Unit target;

        private BenchmarkProgram(Unit attacker, Unit target) {
            super(attacker, null, null, null);
            this.target = target;
        }

        @Override
        public Unit attack() {
            if (target != null) {
                target.setHealth(0);
                target.setAlive(false);
            }

            return target;
        }
    }
}
