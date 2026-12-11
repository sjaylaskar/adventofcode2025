/*
 * Copyright (©) 2024 Subhajoy Laskar
 * https://www.linkedin.com/in/subhajoylaskar
 */
package com.japps.adventofcode.probs2026;

import static com.japps.adventofcode.util.IntPair.*;
import static com.japps.adventofcode.util.ProblemSolverUtil.*;

import java.io.*;
import java.util.*;

import com.japps.adventofcode.util.*;

public final class Prob10AOC2026 extends AbstractSolvable implements Loggable {

    private static final Prob10AOC2026 INSTANCE = instance();
    private static final char START_INDICATOR = '@';
    private static final char END_INDICATOR = 'S';
    private static final char OBSTACLE_INDICATOR = '#';

    private Prob10AOC2026() {

    }

    private static Prob10AOC2026 instance() {

        return new Prob10AOC2026();
    }

    public static void main(final String[] args) {

        try {
            INSTANCE.compute();
        } catch (final IOException exception) {
            INSTANCE.error(exception.getLocalizedMessage());
        }
    }

    private void compute() throws IOException {
		String[] linesArr = linesAsString().strip().split("\r?\n\r?\n");
        computePathsProducts(linesArr);
    }

    private void computePathsProducts(String[] linesArr) {
        long individualPathsProduct = 1;
        long broadcastPathsProduct = 1;
        for (String block : linesArr) {
            char[][] linesAsCharArray = ProblemSolverUtil.linesAsCharArray(Arrays.asList(block.split("\r?\n")));
            individualPathsProduct *= computeIndividualShortestPathsSum(linesAsCharArray);
            broadcastPathsProduct *= computeBroadcastShortestPathsLength(linesAsCharArray);
        }
        println(individualPathsProduct);
        println(broadcastPathsProduct);
    }

    private static long computeIndividualShortestPathsSum(char[][] linesAsCharArray) {
        long pathLengthSum = 0;
        IntPair searchStartPoint = IntPair.of(0, 0);
        while (!NONE.equals(searchStartPoint) && isInBounds(searchStartPoint, rows(linesAsCharArray), cols(linesAsCharArray, 0))) {
            Object[][] charArrAsObjectArr = toObjects(linesAsCharArray);
            BFSShortestPathSquareMatrix.Point startPoint = BFSShortestPathSquareMatrix.Point.of(indicatedPointOrNone(charArrAsObjectArr, START_INDICATOR, searchStartPoint), 0);
            BFSShortestPathSquareMatrix.Point endPoint = BFSShortestPathSquareMatrix.Point.of(indicatedPointOrNone(charArrAsObjectArr, END_INDICATOR, searchStartPoint), -1);
            pathLengthSum += BFSShortestPathSquareMatrix.compute(charArrAsObjectArr, startPoint, endPoint, OBSTACLE_INDICATOR);
            searchStartPoint = IntPair.of(startPoint.coordinate().getX(), endPoint.coordinate().getY() + 1);
        }
        return pathLengthSum;
    }

    private static long computeBroadcastShortestPathsLength(char[][] linesAsCharArray) {
        Optional<List<SynchronizedGridSolver.Direction>> optionalSolved = SynchronizedGridSolver.solve(toObjects(linesAsCharArray), START_INDICATOR, END_INDICATOR, OBSTACLE_INDICATOR);
        return optionalSolved.map(List::size).orElse(-1);
    }
}
