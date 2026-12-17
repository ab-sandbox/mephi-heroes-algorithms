package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.openjdk.jmh.annotations.*;

import java.util.ArrayList;
import java.util.List;

@State(Scope.Thread)
public class UnitTargetPathFinderBenchmark {

    public enum Scenario {
        SHORT_PATH,
        OPEN_FIELD,
        DETOUR,
        UNREACHABLE
    }

    @Param({
            "SHORT_PATH",
            "OPEN_FIELD",
            "DETOUR",
            "UNREACHABLE"
    })
    public Scenario scenario;

    private UnitTargetPathFinderImpl finder;
    private Unit attacker;
    private Unit target;
    private List<Unit> units;

    @Setup(Level.Trial)
    public void setup() {
        finder = new UnitTargetPathFinderImpl();
        units = new ArrayList<>();

        switch (scenario) {
            case SHORT_PATH -> {
                attacker = BenchmarkUnits.create(
                        "Attacker", 2, 2);
                target = BenchmarkUnits.create(
                        "Target", 5, 5);
            }
            case OPEN_FIELD -> {
                attacker = BenchmarkUnits.create(
                        "Attacker", 0, 0);
                target = BenchmarkUnits.create(
                        "Target", 26, 20);
            }
            case DETOUR -> {
                createWallScenario(18);
            }
            case UNREACHABLE -> {
                createWallScenario(21);
            }
        }

        units.add(attacker);
        units.add(target);
    }

    private void createWallScenario(int wallHeight) {
        attacker = BenchmarkUnits.create(
                "Attacker", 0, 5);
        target = BenchmarkUnits.create(
                "Target", 26, 5);

        for (int y = 0; y < wallHeight; y++) {
            units.add(BenchmarkUnits.create(
                    "Obstacle-" + y, 13, y));
        }
    }

    @Benchmark
    public List<Edge> findPath() {
        return finder.getTargetPath(
                attacker, target, units);
    }
}
