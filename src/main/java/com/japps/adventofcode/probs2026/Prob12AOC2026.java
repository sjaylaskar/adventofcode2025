/*
 * Copyright (©) 2024 Subhajoy Laskar
 * https://www.linkedin.com/in/subhajoylaskar
 */
package com.japps.adventofcode.probs2026;

import static java.lang.Math.*;
import static java.util.Arrays.*;
import static com.japps.adventofcode.util.DijkstraShortestPath.*;
import static com.japps.adventofcode.util.SolutionException.*;

import java.io.*;
import java.util.*;

import com.japps.adventofcode.util.*;

public final class Prob12AOC2026 extends AbstractSolvable implements Loggable {

    private static final Prob12AOC2026 INSTANCE = instance();

    private static final char ROOT_ROOM = 'T';
    private static final int EXPANSIONS = 8;
    private static final char WALL = '#';
    private static final char OPEN = '.';
    private static final long UNREACHABLE = Long.MAX_VALUE / 4;
    private static final int PORTAL_COUNT = 4;
    private static final int NORTH = 0;
    private static final int SOUTH = 1;
    private static final int WEST = 2;
    private static final int EAST = 3;

    private Prob12AOC2026() {

    }

    private static Prob12AOC2026 instance() {

        return new Prob12AOC2026();
    }

    public static void main(final String[] args) {

        try {
            INSTANCE.compute();
        } catch (final IOException exception) {
            INSTANCE.error(exception.getLocalizedMessage());
        }
    }

    private void compute() throws IOException {
        List<String> lines = lines();
        Map<Character, Room> rooms = parseRooms(lines);
        int size = rooms.get(ROOT_ROOM).cells.length;
        Map<Character, Summary> summaries = baseSummaries(rooms);
        for (int expansion = 0; expansion <= EXPANSIONS; expansion++) {
            summaries = lift(rooms, summaries, size);
        }
        println(summaries.get(ROOT_ROOM).leftToRight);
    }

    private record Room(char[][] names, Character[][] cells) {}

    private static final class Summary {
        private final long[][] portal = new long[PORTAL_COUNT][PORTAL_COUNT];
        private final long[] fromLeft = new long[PORTAL_COUNT];
        private final long[] fromRight = new long[PORTAL_COUNT];
        private long leftToRight = UNREACHABLE;
    }

    private static Map<Character, Room> parseRooms(final List<String> lines) {
        Map<Character, Room> rooms = new HashMap<>();
        int index = 0;
        while (index < lines.size()) {
            String line = lines.get(index);
            if (!line.startsWith("Room \"")) {
                index++;
                continue;
            }
            char name = line.charAt(6);
            List<String> body = new ArrayList<>();
            index++;
            while (index < lines.size() && !lines.get(index).startsWith("Room \"")) {
                String candidate = lines.get(index).trim();
                if (!candidate.isEmpty()) {
                    body.add(candidate);
                }
                index++;
            }
            rooms.put(name, buildRoom(name, body));
        }
        return rooms;
    }

    private static Room buildRoom(final char name, final List<String> body) {
        int size = body.size() / 2;
        char[][] names = new char[size][];
        Character[][] cells = new Character[size][size];
        for (int row = 0; row < size; row++) {
            names[row] = body.get(row).toCharArray();
            String cellLine = body.get(size + row);
            for (int col = 0; col < size; col++) {
                cells[row][col] = cellLine.charAt(col);
            }
        }
        requireSingleOpeningPerSide(name, cells);
        return new Room(names, cells);
    }

    private static void requireSingleOpeningPerSide(final char name, final Character[][] cells) {
        int last = cells.length - 1;
        int left = 0;
        int right = 0;
        int top = 0;
        int bottom = 0;
        for (int index = 0; index <= last; index++) {
            left += cells[index][0] == OPEN ? 1 : 0;
            right += cells[index][last] == OPEN ? 1 : 0;
            top += cells[0][index] == OPEN ? 1 : 0;
            bottom += cells[last][index] == OPEN ? 1 : 0;
        }
        if (left != 1 || right != 1 || top != 1 || bottom != 1) {
            whip("Room " + name + " must have exactly one opening per side");
        }
    }

    private static IntPair[] portalCoordinates(final int size) {
        int middle = size / 2;
        return new IntPair[] {
            IntPair.of(0, middle),
            IntPair.of(size - 1, middle),
            IntPair.of(middle, 0),
            IntPair.of(middle, size - 1)
        };
    }

    private static Map<Character, Summary> baseSummaries(final Map<Character, Room> rooms) {
        Map<Character, Summary> summaries = new HashMap<>();
        for (Map.Entry<Character, Room> entry : rooms.entrySet()) {
            summaries.put(entry.getKey(), baseSummary(entry.getValue().cells));
        }
        return summaries;
    }

    private static Summary baseSummary(final Character[][] cells) {
        IntPair[] portals = portalCoordinates(cells.length);
        Summary summary = new Summary();
        for (int first = 0; first < PORTAL_COUNT; first++) {
            for (int second = first + 1; second < PORTAL_COUNT; second++) {
                long distance = shortestPath(cells, portals[first], portals[second]);
                summary.portal[first][second] = distance;
                summary.portal[second][first] = distance;
            }
        }
        for (int portal = 0; portal < PORTAL_COUNT; portal++) {
            summary.fromLeft[portal] = summary.portal[WEST][portal];
            summary.fromRight[portal] = summary.portal[EAST][portal];
        }
        summary.leftToRight = summary.portal[WEST][EAST];
        return summary;
    }

    private static long shortestPath(final Character[][] cells, final IntPair start, final IntPair end) {
        int distance = BFSShortestPathSquareMatrix.compute(cells,
                BFSShortestPathSquareMatrix.Point.of(start, 0),
                BFSShortestPathSquareMatrix.Point.of(end, 0),
                WALL);
        return distance < 0 ? UNREACHABLE : distance;
    }

    private static Map<Character, Summary> lift(final Map<Character, Room> rooms,
            final Map<Character, Summary> lower, final int size) {
        Map<Character, Summary> lifted = new HashMap<>();
        for (Map.Entry<Character, Room> entry : rooms.entrySet()) {
            lifted.put(entry.getKey(), liftRoom(entry.getValue().names, lower, size));
        }
        return lifted;
    }

    private static Summary liftRoom(final char[][] names, final Map<Character, Summary> lower, final int size) {
        int[] parentNodes = parentPortalNodes(size);
        Summary summary = new Summary();
        for (int first = 0; first < PORTAL_COUNT; first++) {
            long[] distance = emptyDistances(size);
            distance[parentNodes[first]] = 0;
            long[] settled = computeDistances(names, lower, size, distance);
            for (int second = 0; second < PORTAL_COUNT; second++) {
                summary.portal[first][second] = settled[parentNodes[second]];
            }
        }
        long[] fromLeft = computeDistances(names, lower, size, edgeSources(names, lower, size, true));
        long[] fromRight = computeDistances(names, lower, size, edgeSources(names, lower, size, false));
        for (int portal = 0; portal < PORTAL_COUNT; portal++) {
            summary.fromLeft[portal] = fromLeft[parentNodes[portal]];
            summary.fromRight[portal] = fromRight[parentNodes[portal]];
        }
        summary.leftToRight = exitThroughRightEdge(names, lower, size, fromLeft);
        return summary;
    }

    private static int[] parentPortalNodes(final int size) {
        int middle = size / 2;
        return new int[] {
            node(0, middle, NORTH, size),
            node(size - 1, middle, SOUTH, size),
            node(middle, 0, WEST, size),
            node(middle, size - 1, EAST, size)
        };
    }

    private static long[] edgeSources(final char[][] names, final Map<Character, Summary> lower, final int size,
            final boolean leftEdge) {
        long[] sources = emptyDistances(size);
        int column = leftEdge ? 0 : size - 1;
        for (int row = 0; row < size; row++) {
            Summary summary = lower.get(names[row][column]);
            long[] edgeDistances = leftEdge ? summary.fromLeft : summary.fromRight;
            for (int portal = 0; portal < PORTAL_COUNT; portal++) {
                int node = node(row, column, portal, size);
                sources[node] = min(sources[node], edgeDistances[portal]);
            }
        }
        return sources;
    }

    private static long exitThroughRightEdge(final char[][] names, final Map<Character, Summary> lower,
            final int size, final long[] fromLeft) {
        long best = UNREACHABLE;
        for (int row = 0; row < size; row++) {
            Summary summary = lower.get(names[row][size - 1]);
            for (int portal = 0; portal < PORTAL_COUNT; portal++) {
                best = min(best, fromLeft[node(row, size - 1, portal, size)] + summary.fromRight[portal]);
            }
        }
        return best;
    }

    private static long[] emptyDistances(final int size) {
        long[] distances = new long[size * size * PORTAL_COUNT];
        fill(distances, UNREACHABLE);
        return distances;
    }

    private static int node(final int row, final int col, final int portal, final int size) {
        return (row * size + col) * PORTAL_COUNT + portal;
    }

    private static long[] computeDistances(final char[][] names, final Map<Character, Summary> lower, final int size,
            final long[] initial) {
        Map<Integer, Long> sources = new HashMap<>();
        for (int index = 0; index < initial.length; index++) {
            if (initial[index] < UNREACHABLE) {
                sources.put(index, initial[index]);
            }
        }
        Map<Integer, Long> settled = distances(sources,
                index -> edgesFrom(names, lower, size, index));
        long[] distances = emptyDistances(size);
        settled.forEach((index, distance) -> distances[index] = distance);
        return distances;
    }

    private static List<Edge<Integer>> edgesFrom(final char[][] names,
            final Map<Character, Summary> lower, final int size, final int index) {
        int portal = index % PORTAL_COUNT;
        int cell = index / PORTAL_COUNT;
        int row = cell / size;
        int col = cell % size;
        Summary summary = lower.get(names[row][col]);
        List<Edge<Integer>> edges = new ArrayList<>();
        for (int other = 0; other < PORTAL_COUNT; other++) {
            if (other != portal && summary.portal[portal][other] < UNREACHABLE) {
                edges.add(Edge.of(node(row, col, other, size), summary.portal[portal][other]));
            }
        }
        if (portal == NORTH && row > 0) {
            edges.add(Edge.of(node(row - 1, col, SOUTH, size), 1L));
        } else if (portal == SOUTH && row < size - 1) {
            edges.add(Edge.of(node(row + 1, col, NORTH, size), 1L));
        } else if (portal == WEST && col > 0) {
            edges.add(Edge.of(node(row, col - 1, EAST, size), 1L));
        } else if (portal == EAST && col < size - 1) {
            edges.add(Edge.of(node(row, col + 1, WEST, size), 1L));
        }
        return edges;
    }
}