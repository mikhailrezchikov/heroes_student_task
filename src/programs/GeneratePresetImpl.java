package com.heroes_task.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        List<Unit> units = new ArrayList<>();
        if (unitList == null || maxPoints <= 0) {
            army.setUnits(units);
            army.setPoints(0);
            return army;
        }

        List<Unit> sorted = new ArrayList<>(unitList);
        sorted.sort(Comparator
                .comparingDouble((Unit unit) -> ratio(unit.getBaseAttack(), unit.getCost()))
                .thenComparingDouble(unit -> ratio(unit.getHealth(), unit.getCost()))
                .reversed());

        Map<String, Integer> counts = new HashMap<>();
        Random random = new Random();
        List<int[]> availableCoordinates = new ArrayList<>();
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 21; y++) {
                availableCoordinates.add(new int[]{x, y});
            }
        }
        int points = 0;
        for (Unit template : sorted) {
            int count = counts.getOrDefault(template.getUnitType(), 0);
            while (count < 11 && points + template.getCost() <= maxPoints) {
                int[] coordinates = takeRandomCoordinates(availableCoordinates, random);
                if (coordinates == null) {
                    break;
                }
                int x = coordinates[0];
                int y = coordinates[1];
                Unit copy = new Unit(
                        template.getUnitType() + " " + (count + 1),
                        template.getUnitType(),
                        template.getHealth(),
                        template.getBaseAttack(),
                        template.getCost(),
                        template.getAttackType(),
                        template.getAttackBonuses(),
                        template.getDefenceBonuses(),
                        x,
                        y);
                copy.setAlive(true);
                units.add(copy);
                points += copy.getCost();
                count++;
            }
            counts.put(template.getUnitType(), count);
        }

        army.setUnits(units);
        army.setPoints(points);
        return army;
    }

    private static double ratio(int value, int cost) {
        return cost == 0 ? Double.POSITIVE_INFINITY : (double) value / cost;
    }

    private static int[] takeRandomCoordinates(List<int[]> availableCoordinates, Random random) {
        if (availableCoordinates.isEmpty()) {
            return null;
        }
        int index = random.nextInt(availableCoordinates.size());
        int lastIndex = availableCoordinates.size() - 1;
        int[] coordinates = availableCoordinates.get(index);
        availableCoordinates.set(index, availableCoordinates.get(lastIndex));
        availableCoordinates.remove(lastIndex);
        return coordinates;
    }
}
