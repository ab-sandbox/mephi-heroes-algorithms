package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.openjdk.jmh.annotations.*;

import java.util.List;

@State(Scope.Thread)
public class GeneratePresetBenchmark {

    @Param({"100", "500", "1000", "1500", "2000"})
    public int budget;

    private GeneratePresetImpl generator;
    private List<Unit> templates;

    @Setup(Level.Trial)
    public void setup() {
        generator = new GeneratePresetImpl();

        templates = List.of(
                BenchmarkUnits.create(
                        "Archer", "Archer",
                        50, 20, 20, 0, 0),
                BenchmarkUnits.create(
                        "Pikeman", "Pikeman",
                        80, 25, 30, 0, 0),
                BenchmarkUnits.create(
                        "Swordsman", "Swordsman",
                        100, 30, 40, 0, 0),
                BenchmarkUnits.create(
                        "Knight", "Knight",
                        150, 40, 50, 0, 0)
        );
    }

    @Benchmark
    public Army generate() {
        return generator.generate(templates, budget);
    }
}
