/*
 * Copyright (©) 2024 Subhajoy Laskar
 * https://www.linkedin.com/in/subhajoylaskar
 */
package com.japps.adventofcode.util;

import static java.util.Arrays.*;
import static com.japps.adventofcode.util.AStarSearch.*;
import static com.japps.adventofcode.util.SolutionException.*;

import java.util.*;

public final class SynchronizedGridSolver {

    private static final int UNREACHABLE = Integer.MAX_VALUE;
    private static final int UNLABELED = -1;

    public enum Direction {
        UP(-1, 0),
        DOWN(1, 0),
        LEFT(0, -1),
        RIGHT(0, 1);

        private final int rowDelta;
        private final int columnDelta;

        Direction(int rowDelta, int columnDelta) {
            this.rowDelta = rowDelta;
            this.columnDelta = columnDelta;
        }
    }

    private SynchronizedGridSolver() {
    }

    public static Optional<List<Direction>> solve(Object[][] grid, Object startIndicator, Object endIndicator,
                                                  Object obstacleIndicator) {
        validateIndicators(startIndicator, endIndicator, obstacleIndicator);
        validateGrid(grid);

        int rowCount = grid.length;
        int columnCount = grid[0].length;
        boolean[][] blocked = new boolean[rowCount][columnCount];
        List<int[]> starts = new ArrayList<>();
        List<int[]> ends = new ArrayList<>();

        for (int row = 0; row < rowCount; row++) {
            for (int column = 0; column < columnCount; column++) {
                Object cell = grid[row][column];
                if (Objects.equals(cell, obstacleIndicator)) {
                    blocked[row][column] = true;
                } else if (Objects.equals(cell, startIndicator)) {
                    starts.add(new int[]{row, column});
                } else if (Objects.equals(cell, endIndicator)) {
                    ends.add(new int[]{row, column});
                }
            }
        }

        int[][] componentOf = labelComponents(blocked);
        return pairAndSolve(blocked, componentOf, starts, ends);
    }

    private static void validateIndicators(Object startIndicator, Object endIndicator, Object obstacleIndicator) {
        if (Objects.equals(startIndicator, endIndicator)
                || Objects.equals(startIndicator, obstacleIndicator)
                || Objects.equals(endIndicator, obstacleIndicator)) {
            whip("Start, end and obstacle indicators must be pairwise distinct");
        }
    }

    private static void validateGrid(Object[][] grid) {
        if (grid == null || grid.length == 0 || grid[0] == null || grid[0].length == 0) {
            whip("Grid must be non-empty");
        }
        int columnCount = grid[0].length;
        for (int row = 0; row < grid.length; row++) {
            if (grid[row] == null || grid[row].length != columnCount) {
                whip("Grid must be rectangular; row " + row + " differs");
            }
        }
    }

    private static int[][] labelComponents(boolean[][] blocked) {
        int rowCount = blocked.length;
        int columnCount = blocked[0].length;
        int[][] componentOf = new int[rowCount][columnCount];
        for (int[] row : componentOf) {
            fill(row, UNLABELED);
        }
        int nextComponent = 0;
        for (int row = 0; row < rowCount; row++) {
            for (int column = 0; column < columnCount; column++) {
                if (!blocked[row][column] && componentOf[row][column] == UNLABELED) {
                    floodFill(blocked, componentOf, row, column, nextComponent);
                    nextComponent++;
                }
            }
        }
        return componentOf;
    }

    private static void floodFill(boolean[][] blocked, int[][] componentOf, int startRow, int startColumn,
                                  int component) {
        Deque<int[]> queue = new ArrayDeque<>();
        componentOf[startRow][startColumn] = component;
        queue.add(new int[]{startRow, startColumn});
        while (!queue.isEmpty()) {
            int[] cell = queue.poll();
            for (Direction direction : Direction.values()) {
                int nextRow = cell[0] + direction.rowDelta;
                int nextColumn = cell[1] + direction.columnDelta;
                boolean inside = nextRow >= 0 && nextRow < blocked.length
                        && nextColumn >= 0 && nextColumn < blocked[0].length;
                if (inside && !blocked[nextRow][nextColumn] && componentOf[nextRow][nextColumn] == UNLABELED) {
                    componentOf[nextRow][nextColumn] = component;
                    queue.add(new int[]{nextRow, nextColumn});
                }
            }
        }
    }

    private static Optional<List<Direction>> pairAndSolve(boolean[][] blocked, int[][] componentOf,
                                                          List<int[]> starts, List<int[]> ends) {
        Map<Integer, int[]> startByComponent = new HashMap<>();
        for (int[] start : starts) {
            int component = componentOf[start[0]][start[1]];
            int[] previous = startByComponent.put(component, start);
            if (previous != null) {
                whip("Two start points share one reachable region: "
                        + describe(previous) + " and " + describe(start));
            }
        }

        Map<Integer, List<int[]>> endsByComponent = new HashMap<>();
        for (int[] end : ends) {
            int component = componentOf[end[0]][end[1]];
            endsByComponent.computeIfAbsent(component, _ -> new ArrayList<>()).add(end);
        }

        int[][] pairedStarts = new int[starts.size()][];
        int[][] pairedTargets = new int[starts.size()][];
        boolean hasStartWithoutEnd = false;
        for (int index = 0; index < starts.size(); index++) {
            int[] start = starts.get(index);
            int component = componentOf[start[0]][start[1]];
            List<int[]> reachableEnds = endsByComponent.getOrDefault(component, List.of());
            if (reachableEnds.size() > 1) {
                whip("Start point " + describe(start)
                        + " can reach more than one end point, so its pairing is ambiguous");
            }
            if (reachableEnds.isEmpty()) {
                hasStartWithoutEnd = true;
            } else {
                pairedStarts[index] = start;
                pairedTargets[index] = reachableEnds.getFirst();
            }
        }
        if (hasStartWithoutEnd) {
            return Optional.empty();
        }
        return search(new GridProblem(blocked, pairedStarts, pairedTargets));
    }

    private static String describe(int[] cell) {
        return "(" + cell[0] + "," + cell[1] + ")";
    }

    private static final class PositionState {

        private final int[] cells;
        private final int hash;

        private PositionState(int[] cells) {
            this.cells = cells;
            this.hash = Arrays.hashCode(cells);
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof PositionState that && Arrays.equals(cells, that.cells);
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }

    private static final class GridProblem implements SearchProblem<PositionState, Direction> {

        private final boolean[][] blocked;
        private final int rowCount;
        private final int columnCount;
        private final int[] startCells;
        private final int[] targetCells;
        private final int[][] distanceToTarget;

        private GridProblem(boolean[][] blocked, int[][] starts, int[][] targets) {
            this.blocked = blocked;
            this.rowCount = blocked.length;
            this.columnCount = blocked[0].length;
            this.startCells = toCells(starts);
            this.targetCells = toCells(targets);
            this.distanceToTarget = new int[targetCells.length][];
            for (int index = 0; index < targetCells.length; index++) {
                distanceToTarget[index] = computeDistances(targetCells[index]);
            }
        }

        private int[] toCells(int[][] coordinates) {
            int[] cells = new int[coordinates.length];
            for (int index = 0; index < coordinates.length; index++) {
                cells[index] = coordinates[index][0] * columnCount + coordinates[index][1];
            }
            return cells;
        }

        private boolean isOpen(int row, int column) {
            return row >= 0 && row < rowCount && column >= 0 && column < columnCount && !blocked[row][column];
        }

        private int[] computeDistances(int sourceCell) {
            int[] distances = new int[rowCount * columnCount];
            fill(distances, UNREACHABLE);
            ArrayDeque<Integer> queue = new ArrayDeque<>();
            distances[sourceCell] = 0;
            queue.add(sourceCell);
            while (!queue.isEmpty()) {
                int cell = queue.poll();
                int row = cell / columnCount;
                int column = cell % columnCount;
                for (Direction direction : Direction.values()) {
                    int nextRow = row + direction.rowDelta;
                    int nextColumn = column + direction.columnDelta;
                    if (isOpen(nextRow, nextColumn)) {
                        int nextCell = nextRow * columnCount + nextColumn;
                        if (distances[nextCell] == UNREACHABLE) {
                            distances[nextCell] = distances[cell] + 1;
                            queue.add(nextCell);
                        }
                    }
                }
            }
            return distances;
        }

        @Override
        public PositionState initialState() {
            return new PositionState(startCells.clone());
        }

        @Override
        public boolean isGoal(PositionState state) {
            return Arrays.equals(state.cells, targetCells);
        }

        @Override
        public List<Transition<PositionState, Direction>> transitions(PositionState state) {
            List<Transition<PositionState, Direction>> result = new ArrayList<>(4);
            Set<PositionState> seenStates = new HashSet<>();
            for (Direction direction : Direction.values()) {
                PositionState nextState = new PositionState(move(state.cells, direction));
                if (!nextState.equals(state) && seenStates.add(nextState)) {
                    result.add(new Transition<>(direction, nextState, 1));
                }
            }
            return result;
        }

        private int[] move(int[] cells, Direction direction) {
            int[] movedCells = new int[cells.length];
            for (int index = 0; index < cells.length; index++) {
                int row = cells[index] / columnCount;
                int column = cells[index] % columnCount;
                int nextRow = row + direction.rowDelta;
                int nextColumn = column + direction.columnDelta;
                movedCells[index] = isOpen(nextRow, nextColumn) ? nextRow * columnCount + nextColumn : cells[index];
            }
            return movedCells;
        }

        @Override
        public int heuristic(PositionState state) {
            int largestDistance = 0;
            for (int index = 0; index < state.cells.length; index++) {
                largestDistance = Math.max(largestDistance, distanceToTarget[index][state.cells[index]]);
            }
            return largestDistance;
        }
    }
}
