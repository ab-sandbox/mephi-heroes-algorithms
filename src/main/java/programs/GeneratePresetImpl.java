package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_UNITS_PER_TYPE = 11;
    private static final int FIELD_HEIGHT = 21;

    private static final Comparator<Unit> EFFICIENCY_ORDER =
            Comparator.<Unit>comparingDouble(
                            unit -> (double) unit.getBaseAttack() / unit.getCost())
                    .thenComparingDouble(
                            unit -> (double) unit.getHealth() / unit.getCost())
                    .reversed();

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> templates = new ArrayList<>(unitList);
        templates.sort(EFFICIENCY_ORDER);

        List<Unit> units = new ArrayList<>();
        int remainingPoints = maxPoints;

        for (Unit template : templates) {
            for (int i = 0; i < MAX_UNITS_PER_TYPE; i++) {
                if (remainingPoints < template.getCost()) {
                    break;
                }

                int position = units.size();
                int x = position / FIELD_HEIGHT;
                int y = position % FIELD_HEIGHT;

                units.add(createUnit(template, i + 1, x, y));
                remainingPoints -= template.getCost();
            }
        }

        Army army = new Army(units);
        army.setPoints(maxPoints - remainingPoints);

        return army;
    }

    private Unit createUnit(Unit template, int number, int x, int y) {
        return new Unit(
                template.getUnitType() + " " + number,
                template.getUnitType(),
                template.getHealth(),
                template.getBaseAttack(),
                template.getCost(),
                template.getAttackType(),
                new HashMap<>(template.getAttackBonuses()),
                new HashMap<>(template.getDefenceBonuses()),
                x,
                y
        );
    }
}
