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

        boolean[][] aliveByColumnAndRow = new boolean[unitsByRow.size()][21];
        for (int column = 0; column < unitsByRow.size(); column++) {
            List<Unit> columnUnits = unitsByRow.get(column);
            if (columnUnits == null) {
                continue;
            }
            for (Unit unit : columnUnits) {
                if (unit != null && unit.isAlive()
                        && unit.getyCoordinate() >= 0 && unit.getyCoordinate() < 21) {
                    aliveByColumnAndRow[column][unit.getyCoordinate()] = true;
                }
            }
        }

        int step = isLeftArmyTarget ? -1 : 1;
        for (int column = 0; column < unitsByRow.size(); column++) {
            List<Unit> columnUnits = unitsByRow.get(column);
            if (columnUnits == null) {
                continue;
            }
            for (Unit unit : columnUnits) {
                if (unit == null || !unit.isAlive()
                        || isBlockedByNeighbour(unit, aliveByColumnAndRow, column, step)) {
                    continue;
                }
                result.add(unit);
            }
        }
        return result;
    }

    private boolean isBlockedByNeighbour(Unit unit, boolean[][] aliveByColumnAndRow,
                                         int column, int step) {
        int neighbourColumn = column - step;
        if (neighbourColumn < 0 || neighbourColumn >= aliveByColumnAndRow.length
                || unit.getyCoordinate() < 0 || unit.getyCoordinate() >= 21) {
            return false;
        }
        return aliveByColumnAndRow[neighbourColumn][unit.getyCoordinate()];
    }
}
