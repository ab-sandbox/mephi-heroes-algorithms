package programs;

import com.battle.heroes.army.Unit;

import java.util.Map;

final class BenchmarkUnits {

    private BenchmarkUnits() {
    }

    static Unit create(
            String name,
            String type,
            int health,
            int attack,
            int cost,
            int x,
            int y) {

        return new Unit(
                name,
                type,
                health,
                attack,
                cost,
                "melee",
                Map.of(),
                Map.of(),
                x,
                y
        );
    }

    static Unit create(String name, int x, int y) {
        return create(name, "Swordsman",
                100, 20, 40, x, y);
    }
}
