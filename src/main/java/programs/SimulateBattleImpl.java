package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class SimulateBattleImpl implements SimulateBattle {

    private static final Comparator<Unit> ATTACK_ORDER =
            Comparator.comparingInt(Unit::getBaseAttack)
                    .reversed();

    private PrintBattleLog printBattleLog;

    public SimulateBattleImpl() {
        // Required by the game class loader.
    }

    SimulateBattleImpl(PrintBattleLog printBattleLog) {
        this.printBattleLog = Objects.requireNonNull(printBattleLog);
    }

    @Override
    public void simulate(
            Army playerArmy,
            Army computerArmy) throws InterruptedException {

        ArmyState player = new ArmyState(playerArmy);
        ArmyState computer = new ArmyState(computerArmy);

        while (isBattleActive(player, computer)) {
            playRound(player, computer);
        }
    }

    private void playRound(
            ArmyState player,
            ArmyState computer) throws InterruptedException {

        TurnQueue playerTurns = player.createTurnQueue();
        TurnQueue computerTurns = computer.createTurnQueue();

        while (playerTurns.hasNext() || computerTurns.hasNext()) {

            if (!isBattleActive(player, computer)) {
                return;
            }

            executeTurn(playerTurns, computer);

            if (!isBattleActive(player, computer)) {
                return;
            }

            executeTurn(computerTurns, player);
        }
    }

    private void executeTurn(
            TurnQueue turns,
            ArmyState opponent) throws InterruptedException {

        Unit attacker = turns.pollNext();

        if (attacker == null) {
            return;
        }

        Unit target = attacker.getProgram().attack();

        opponent.registerCasualty(target);

        printBattleLog.printBattleLog(attacker, target);
    }

    private boolean isBattleActive(
            ArmyState player,
            ArmyState computer) {

        return player.hasLivingUnits()
               && computer.hasLivingUnits();
    }

    private static final class ArmyState {

        private final Set<Unit> livingUnits =
                new LinkedHashSet<>();

        private ArmyState(Army army) {
            for (Unit unit : army.getUnits()) {
                if (unit.isAlive()) {
                    livingUnits.add(unit);
                }
            }
        }

        private boolean hasLivingUnits() {
            return !livingUnits.isEmpty();
        }

        private void registerCasualty(Unit target) {
            if (target != null && !target.isAlive()) {
                livingUnits.remove(target);
            }
        }

        private TurnQueue createTurnQueue() {
            return new TurnQueue(livingUnits);
        }
    }

    private static final class TurnQueue {

        private final Deque<Unit> pending;

        private TurnQueue(Set<Unit> livingUnits) {
            pending = new ArrayDeque<>(
                    livingUnits.stream()
                            .sorted(ATTACK_ORDER)
                            .toList()
            );
        }

        private boolean hasNext() {
            discardDeadUnits();
            return !pending.isEmpty();
        }

        private Unit pollNext() {
            discardDeadUnits();
            return pending.pollFirst();
        }

        private void discardDeadUnits() {
            while (!pending.isEmpty()
                   && !pending.peekFirst().isAlive()) {
                pending.removeFirst();
            }
        }
    }
}
