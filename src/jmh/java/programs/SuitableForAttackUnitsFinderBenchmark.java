package programs;

import com.battle.heroes.army.Unit;
import org.openjdk.jmh.annotations.*;

import java.util.ArrayList;
import java.util.List;

@State(Scope.Thread)
public class SuitableForAttackUnitsFinderBenchmark {

    @Param({"3", "12", "24", "44", "63"})
    public int unitCount;

    @Param({"true", "false"})
    public boolean leftArmyTarget;

    private SuitableForAttackUnitsFinderImpl finder;
    private List<List<Unit>> unitsByRow;

    @Setup(Level.Trial)
    public void setup() {
        finder = new SuitableForAttackUnitsFinderImpl();

        unitsByRow = List.of(
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>()
        );

        int offset = leftArmyTarget ? 0 : 24;

        for (int i = 0; i < unitCount; i++) {
            int row = i % 3;
            int y = i / 3;

            Unit unit = BenchmarkUnits.create(
                    "Unit-" + i,
                    offset + row,
                    y
            );

            unitsByRow.get(row).add(unit);
        }
    }

    @Benchmark
    public List<Unit> findSuitableUnits() {
        return finder.getSuitableUnits(
                unitsByRow, leftArmyTarget);
    }
}
