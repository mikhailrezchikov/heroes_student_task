package com.heroes_task.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import com.battle.heroes.army.Unit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog; // Позволяет логировать. Использовать после каждой атаки юнита

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        if (playerArmy == null || computerArmy == null) {
            return;
        }
        while (hasLivingUnit(playerArmy) && hasLivingUnit(computerArmy)) {
            List<Unit> turnOrder = new ArrayList<>();
            addLiving(turnOrder, playerArmy);
            addLiving(turnOrder, computerArmy);
            turnOrder.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());

            boolean madeAttack = false;
            for (Unit unit : turnOrder) {
                if (!unit.isAlive() || !hasLivingEnemy(unit, playerArmy, computerArmy)) {
                    continue;
                }
                Unit target = unit.getProgram() == null ? null : unit.getProgram().attack();
                if (target != null) {
                    madeAttack = true;
                    if (printBattleLog != null) {
                        printBattleLog.printBattleLog(unit, target);
                    }
                }
            }
            if (!madeAttack) {
                return;
            }
        }
    }

    private static void addLiving(List<Unit> target, Army army) {
        if (army.getUnits() == null) {
            return;
        }
        for (Unit unit : army.getUnits()) {
            if (unit != null && unit.isAlive()) {
                target.add(unit);
            }
        }
    }

    private static boolean hasLivingUnit(Army army) {
        return army.getUnits() != null && army.getUnits().stream().anyMatch(unit -> unit != null && unit.isAlive());
    }

    private static boolean hasLivingEnemy(Unit unit, Army playerArmy, Army computerArmy) {
        Army ownArmy = playerArmy.getUnits() != null && playerArmy.getUnits().contains(unit)
                ? playerArmy : computerArmy;
        Army enemyArmy = ownArmy == playerArmy ? computerArmy : playerArmy;
        return hasLivingUnit(enemyArmy);
    }
}
