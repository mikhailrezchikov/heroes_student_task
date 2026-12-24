package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.List;
import java.util.ArrayList;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> result = new ArrayList<>();
        if (unitsByRow == null || unitsByRow.isEmpty()) {
            return result;
        }

        int step = isLeftArmyTarget ? -1 : 1;
        for (int column = 0; column < unitsByRow.size(); column++) {
            List<Unit> columnUnits = unitsByRow.get(column);
            if (columnUnits == null) {
                continue;
            }
            for (Unit unit : columnUnits) {
                if (unit == null || !unit.isAlive() || isBlockedByNeighbour(unit, unitsByRow, column, step)) {
                    continue;
                }
                result.add(unit);
            }
        }
        return result;
    }

    private boolean isBlockedByNeighbour(Unit unit, List<List<Unit>> unitsByRow,
                                         int column, int step) {
        int neighbourColumn = column - step;
        if (neighbourColumn < 0 || neighbourColumn >= unitsByRow.size()) {
            return false;
        }
        List<Unit> neighbour = unitsByRow.get(neighbourColumn);
        if (neighbour == null) {
            return false;
        }
        for (Unit other : neighbour) {
            if (other != null && other.isAlive() && other.getyCoordinate() == unit.getyCoordinate()) {
                return true;
            }
        }
        return false;
    }
}
