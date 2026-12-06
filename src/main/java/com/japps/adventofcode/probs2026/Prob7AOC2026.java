/*
 * Copyright (©) 2024 Subhajoy Laskar
 * https://www.linkedin.com/in/subhajoylaskar
 */
package com.japps.adventofcode.probs2026;

import java.io.*;
import java.util.*;
import java.util.regex.*;

import com.japps.adventofcode.util.*;

public final class Prob7AOC2026 extends AbstractSolvable implements Loggable {

    private static final Prob7AOC2026 INSTANCE = instance();

    private Prob7AOC2026() {

    }

    private static Prob7AOC2026 instance() {

        return new Prob7AOC2026();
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
        Map<String, Integer> columnOf = columnOfMap(lines);
        int unknowns = columnOf.size();
        List<double[]> rows = new ArrayList<>();
        fillRows(lines, unknowns, columnOf, rows);
        int rank = computeRank(unknowns, rows);
        Map<String, String> coordinateResults = coordinateResults(columnOf, rank, rows, unknowns);
        computeCoordinateQueries(coordinateResults);
    }

    private void computeCoordinateQueries(Map<String, String> coordinateResults) {
        List<String> queries = List.of("SHOVEL", "X");
        for (String name : queries) {
            println(name + ": " + coordinateResults.getOrDefault(name, "unknown"));
        }
    }

    private static Map<String, String> coordinateResults(Map<String, Integer> columnOf, int rank, List<double[]> rows, int unknowns) {
        Map<String, String> coordinateResults = new HashMap<>();
        List<String> namesByColumn = new ArrayList<>(columnOf.keySet());
        for (int r = 0; r < rank; r++) {
            double[] row = rows.get(r);
            List<Integer> nonZeroColumns = new ArrayList<>();
            for (int c = 0; c < unknowns; c++) if (Math.abs(row[c]) > 1e-9) {
                nonZeroColumns.add(c);
            }
            if (nonZeroColumns.size() == 1) {
                coordinateResults.put(namesByColumn.get(nonZeroColumns.getFirst()), Math.round(row[unknowns]) + "," + Math.round(row[unknowns + 1]));
            }
        }
        return coordinateResults;
    }

    private static int computeRank(int unknowns, List<double[]> rows) {
        int rank = 0;
        for (int column = 0; column < unknowns && rank < rows.size(); column++) {
            int strongest = rank;
            for (int r = rank + 1; r < rows.size(); r++) {
                if (Math.abs(rows.get(r)[column]) > Math.abs(rows.get(strongest)[column])) {
                    strongest = r;
                }
            }
            if (Math.abs(rows.get(strongest)[column]) < 1e-9) {
                continue;
            }
            Collections.swap(rows, rank, strongest);
            double[] pivotRow = rows.get(rank++);
            double scale = pivotRow[column];
            for (int j = 0; j < pivotRow.length; j++) {
                pivotRow[j] /= scale;
            }
            for (double[] row : rows) {
                double factor = row[column];
                if (row == pivotRow || Math.abs(factor) < 1e-12) {
                    continue;
                }
                for (int j = 0; j < row.length; j++) {
                    row[j] -= factor * pivotRow[j];
                }
            }
        }
        return rank;
    }

    private static void fillRows(List<String> lines, int unknowns, Map<String, Integer> columnOf, List<double[]> rows) {
        for (String line : lines) {
            List<String> names = find("[A-Z]+", line);
            List<String> numbers = find("[-+]?\\d+", line);
            double[] row = new double[unknowns + 2];
            if (line.contains(" between ")) {
                row[columnOf.get(names.get(0))] += 2;
                row[columnOf.get(names.get(1))] -= 1;
                row[columnOf.get(names.get(2))] -= 1;
            } else {
                row[columnOf.get(names.get(0))] += 1;
                if (line.contains(" from ")) row[columnOf.get(names.get(1))] -= 1;
                row[unknowns] = Double.parseDouble(numbers.get(0));
                row[unknowns + 1] = Double.parseDouble(numbers.get(1));
            }
            rows.add(row);
        }
    }

    private static Map<String, Integer> columnOfMap(List<String> lines) {
        Map<String, Integer> columnOf = new LinkedHashMap<>();
        for (String line : lines) {
            for (String name : find("[A-Z]+", line)) {
                 columnOf.putIfAbsent(name, columnOf.size());
            }
        }
        return columnOf;
    }

    private static List<String> find(String regex, String text) {
        List<String> matches = new ArrayList<>();
        for (Matcher matcher = Pattern.compile(regex).matcher(text); matcher.find();) {
            matches.add(matcher.group());
        }
        return matches;
    }

}
