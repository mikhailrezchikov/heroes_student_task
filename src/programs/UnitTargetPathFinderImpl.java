package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Queue;
import java.util.Set;
import java.util.HashSet;
import java.util.List;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        List<Edge> empty = new ArrayList<>();
        if (attackUnit == null || targetUnit == null) {
            return empty;
        }

        final int width = 27;
        final int height = 21;
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();
        if (!inside(startX, startY, width, height) || !inside(targetX, targetY, width, height)) {
            return empty;
        }

        Set<String> occupied = new HashSet<>();
        if (existingUnitList != null) {
            for (Unit unit : existingUnitList) {
                if (unit != null && unit != attackUnit && unit != targetUnit && unit.isAlive()) {
                    occupied.add(key(unit.getxCoordinate(), unit.getyCoordinate()));
                }
            }
        }

        boolean[][] visited = new boolean[width][height];
        Edge[][] previous = new Edge[width][height];
        Queue<Edge> queue = new ArrayDeque<>();
        queue.add(new Edge(startX, startY));
        visited[startX][startY] = true;
        int[][] directions = {
                {-1, 0}, {1, 0}, {0, -1}, {0, 1},
                {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
        };

        while (!queue.isEmpty()) {
            Edge current = queue.remove();
            if (current.getX() == targetX && current.getY() == targetY) {
                break;
            }
            for (int[] direction : directions) {
                int nextX = current.getX() + direction[0];
                int nextY = current.getY() + direction[1];
                if (!inside(nextX, nextY, width, height)
                        || visited[nextX][nextY]
                        || occupied.contains(key(nextX, nextY))) {
                    continue;
                }
                visited[nextX][nextY] = true;
                previous[nextX][nextY] = current;
                queue.add(new Edge(nextX, nextY));
            }
        }

        if (!visited[targetX][targetY]) {
            return empty;
        }
        List<Edge> path = new ArrayList<>();
        Edge current = new Edge(targetX, targetY);
        while (current != null) {
            path.add(current);
            if (current.getX() == startX && current.getY() == startY) {
                break;
            }
            current = previous[current.getX()][current.getY()];
        }
        if (current == null) {
            return empty;
        }
        Collections.reverse(path);
        return path;
    }

    private static boolean inside(int x, int y, int width, int height) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    private static String key(int x, int y) {
        return x + ":" + y;
    }
}
