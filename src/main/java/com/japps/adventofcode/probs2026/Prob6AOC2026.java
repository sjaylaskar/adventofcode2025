/*
 * Copyright (©) 2024 Subhajoy Laskar
 * https://www.linkedin.com/in/subhajoylaskar
 */
package com.japps.adventofcode.probs2026;

import static com.japps.adventofcode.util.ProblemSolverUtil.*;
import static com.japps.adventofcode.util.SolutionException.*;

import java.io.*;
import java.util.*;

import com.japps.adventofcode.util.*;

public final class Prob6AOC2026 extends AbstractSolvable implements Loggable {

    private static final Prob6AOC2026 INSTANCE = instance();

    private Prob6AOC2026() {

    }

    private static Prob6AOC2026 instance() {

        return new Prob6AOC2026();
    }

    public static void main(final String[] args) {

        try {
            INSTANCE.compute();
        } catch (final IOException exception) {
            INSTANCE.error(exception.getLocalizedMessage());
        }
    }

    private static final String[] ANCHOR_LIGHTS = {"1", "2", "3"};
    private static final int[][] ANCHOR_COORDINATES = {{47, 30}, {29, 59}, {56, 35}};
    private static final String TARGET_LIGHT = "2026";
    private static final int ORIENTATION_COUNT = 8;

    private void compute() throws IOException {
        List<String> lines = lines();
        Map<String, Set<String>> wiring = readWiring(lines);
        Map<String, int[]> positions = buildPositions(wiring);
        int gridSize = (int) Math.round(Math.sqrt(wiring.size()));
        println(findMiddleLight(positions, gridSize));
        println(findOrientedCoordinates(positions, TARGET_LIGHT));
    }

    private static Map<String, Set<String>> readWiring(List<String> lines ) {
        Map<String, Set<String>> wiring = new HashMap<>();
        for (String line : lines) {
            String[] parts = line.trim().split(HYPHEN);
            String light = parts[0];
            for (String connectedLight : parts[1].split(COMMA)) {
                connect(wiring, light, connectedLight);
            }
        }
        return wiring;
    }

    private static void connect(Map<String, Set<String>> wiring, String first, String second) {
        wiring.computeIfAbsent(first, _ -> new HashSet<>()).add(second);
        wiring.computeIfAbsent(second, _ -> new HashSet<>()).add(first);
    }

    private static Map<String, Integer> distancesFrom(Map<String, Set<String>> wiring, String start) {
        Map<String, Integer> distances = new HashMap<>();
        distances.put(start, 0);
        Deque<String> queue = new ArrayDeque<>();
        queue.add(start);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            for (String neighbor : wiring.get(current)) {
                if (!distances.containsKey(neighbor)) {
                    distances.put(neighbor, distances.get(current) + 1);
                    queue.add(neighbor);
                }
            }
        }
        return distances;
    }

    private static List<String> findCorners(Map<String, Set<String>> wiring) {
        return wiring.keySet().stream()
                .filter(light -> wiring.get(light).size() == 2)
                .toList();
    }

    private static Map<String, int[]> buildPositions(Map<String, Set<String>> wiring) {
        int lastIndex = (int) Math.round(Math.sqrt(wiring.size())) - 1;
        List<String> corners = findCorners(wiring);
        String firstCorner = corners.getFirst();
        Map<String, Integer> distancesFromFirst = distancesFrom(wiring, firstCorner);
        String adjacentCorner = corners.stream()
                .filter(corner -> distancesFromFirst.get(corner) == lastIndex)
                .findFirst()
                .orElseThrow();
        Map<String, Integer> distancesFromAdjacent = distancesFrom(wiring, adjacentCorner);
        Map<String, int[]> positions = new HashMap<>();
        for (String light : wiring.keySet()) {
            int distanceFromFirst = distancesFromFirst.get(light);
            int distanceFromAdjacent = distancesFromAdjacent.get(light);
            int x = (distanceFromFirst - distanceFromAdjacent + lastIndex) / 2;
            int y = (distanceFromFirst + distanceFromAdjacent - lastIndex) / 2;
            positions.put(light, new int[]{x, y});
        }
        return positions;
    }

    private static String findMiddleLight(Map<String, int[]> positions, int gridSize) {
        int middle = (gridSize - 1) / 2;
        for (Map.Entry<String, int[]> entry : positions.entrySet()) {
            int[] position = entry.getValue();
            if (position[0] == middle && position[1] == middle) {
                return entry.getKey();
            }
        }
        throw wipe("No middle light found");
    }

    private static int[] orient(int[] position, int orientation) {
        boolean swapAxes = (orientation & 1) != 0;
        boolean negateX = (orientation & 2) != 0;
        boolean negateY = (orientation & 4) != 0;
        int x = swapAxes ? position[1] : position[0];
        int y = swapAxes ? position[0] : position[1];
        return new int[]{negateX ? -x : x, negateY ? -y : y};
    }

    private static int[] shiftNeededFor(Map<String, int[]> positions, int orientation) {
        int[] oriented = orient(positions.get(ANCHOR_LIGHTS[0]), orientation);
        return new int[]{
                ANCHOR_COORDINATES[0][0] - oriented[0],
                ANCHOR_COORDINATES[0][1] - oriented[1]
        };
    }

    private static boolean anchorsFit(Map<String, int[]> positions, int orientation, int[] shift) {
        for (int i = 0; i < ANCHOR_LIGHTS.length; i++) {
            int[] oriented = orient(positions.get(ANCHOR_LIGHTS[i]), orientation);
            boolean fitsX = oriented[0] + shift[0] == ANCHOR_COORDINATES[i][0];
            boolean fitsY = oriented[1] + shift[1] == ANCHOR_COORDINATES[i][1];
            if (!fitsX || !fitsY) {
                return false;
            }
        }
        return true;
    }

    private static String findOrientedCoordinates(Map<String, int[]> positions, String light) {
        for (int orientation = 0; orientation < ORIENTATION_COUNT; orientation++) {
            int[] shift = shiftNeededFor(positions, orientation);
            if (anchorsFit(positions, orientation, shift)) {
                int[] oriented = orient(positions.get(light), orientation);
                return (oriented[0] + shift[0]) + "," + (oriented[1] + shift[1]);
            }
        }
        throw wipe("Invalid orientation");
    }
}
