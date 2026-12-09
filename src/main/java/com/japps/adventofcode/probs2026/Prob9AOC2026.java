/*
 * Copyright (©) 2024 Subhajoy Laskar
 * https://www.linkedin.com/in/subhajoylaskar
 */
package com.japps.adventofcode.probs2026;

import static java.lang.Integer.*;
import static java.util.Arrays.*;
import static com.japps.adventofcode.util.SolutionException.*;

import java.io.*;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

import org.apache.commons.lang3.*;

import com.japps.adventofcode.util.*;

public final class Prob9AOC2026 extends AbstractSolvable implements Loggable {

	private static final Prob9AOC2026 INSTANCE = instance();

	private Prob9AOC2026() {

	}

	private static Prob9AOC2026 instance() {

		return new Prob9AOC2026();
	}

	public static void main(final String[] args) {

		try {
			INSTANCE.compute();
		} catch (final IOException exception) {
			INSTANCE.error(exception.getLocalizedMessage());
		}
	}

	private static final int UP = 0, DOWN = 1, LEFT = 2, RIGHT = 3;
	private static final int[] ROW_OFFSET = { -1, 1, 0, 0 };
	private static final int[] COL_OFFSET = { 0, 0, -1, 1 };
	private static final int[] FORWARD_DIRECTIONS = { DOWN, RIGHT };
	private static final char OBSTRUCTION = '#';
	private static final char TRACE = '.';

	private enum Trace {
		VERTICAL('|', 2, UP, DOWN),
		HORIZONTAL('-', 3, LEFT, RIGHT),
		CORNER_F('F', 5, DOWN, RIGHT),
		CORNER_7('7', 7, DOWN, LEFT),
		CORNER_L('L', 11, UP, RIGHT),
		CORNER_J('J', 13, UP, LEFT);

		private final char symbol;
		private final int basePrintTime;
		private final int connectionMask;

		Trace(char symbol, int basePrintTime, int... connections) {
			this.symbol = symbol;
			this.basePrintTime = basePrintTime;
			this.connectionMask = stream(connections).map(direction -> 1 << direction).sum();
		}

		private boolean connects(int direction) {
			return (connectionMask >> direction & 1) == 1;
		}

		private static Trace fromSymbol(char symbol) {
			return stream(values()).filter(trace -> trace.symbol == symbol).findFirst()
					.orElseThrow(() -> wipe("Unknown trace: " + symbol));
		}
	}

	@FunctionalInterface
	private interface LoopCheck {
		boolean closes(int row, int col, int direction);
	}

	private static final int ANY_TRACE = (1 << Trace.values().length) - 1;

	private void compute() throws IOException {
		List<String> lines = lines();
		String[] boardLines = lines.stream().filter(StringUtils::isNotBlank).toArray(String[]::new);
		println(solve(boardLines, false));
		println(solve(boardLines, true));
	}

	private static long solve(String[] boardLines, boolean singleLoop) {
		int[][] board = readBoard(boardLines);
		int cellCount = (int) tiles(board).filter(tile -> tile != 0).count();
		boolean changed = true;
		while (changed) {
			LoopCheck loopCheck = singleLoop ? buildLoopCheck(board, cellCount) : (_, _, _) -> false;
			changed = eliminateImpossibleTraces(board, loopCheck);
		}
		if (singleLoop && tiles(board).anyMatch(tile -> bitCount(tile) > 1)) {
			whip("Loop is not fully determined");
		}
		return totalPrintTime(board);
	}

	private static int[][] readBoard(String[] boardLines) {
		return stream(boardLines)
				.map(line -> line.chars().map(symbol -> parseTile((char) symbol)).toArray())
				.toArray(int[][]::new);
	}

	private static int parseTile(char symbol) {
		if (symbol == OBSTRUCTION) {
			return 0;
		}
		if (symbol == TRACE) {
			return ANY_TRACE;
		}
		return 1 << Trace.fromSymbol(symbol).ordinal();
	}

	private static IntStream tiles(int[][] board) {
		return stream(board).flatMapToInt(Arrays::stream);
	}

	private static boolean eliminateImpossibleTraces(int[][] board, LoopCheck loopCheck) {
		boolean changed = false;
		for (int row = 0; row < board.length; row++) {
			for (int col = 0; col < board[row].length; col++) {
				for (Trace trace : Trace.values()) {
					if (isPossible(board[row][col], trace) && !fitsNeighbors(board, row, col, trace, loopCheck)) {
						board[row][col] &= ~(1 << trace.ordinal());
						changed = true;
					}
				}
			}
		}
		return changed;
	}

	private static boolean fitsNeighbors(int[][] board, int row, int col, Trace trace, LoopCheck loopCheck) {
		return IntStream.range(0, 4).allMatch(direction -> {
			int neighborRow = row + ROW_OFFSET[direction];
			int neighborCol = col + COL_OFFSET[direction];
			if (trace.connects(direction)) {
				return neighborCanConnectBack(board, neighborRow, neighborCol, direction)
						&& !loopCheck.closes(row, col, direction);
			}
			return !neighborMustConnectBack(board, neighborRow, neighborCol, direction);
		});
	}

	private static boolean neighborCanConnectBack(int[][] board, int row, int col, int direction) {
		return hasTile(board, row, col)
				&& possibleTraces(board[row][col]).anyMatch(connectPredicate(direction ^ 1));
	}

	private static boolean neighborMustConnectBack(int[][] board, int row, int col, int direction) {
		return hasTile(board, row, col)
				&& possibleTraces(board[row][col]).allMatch(connectPredicate(direction ^ 1));
	}

	private static Predicate<Trace> connectPredicate(int direction) {
		return trace -> trace.connects(direction);
	}

	private static boolean mustConnect(int[][] board, int row, int col, int direction) {
		return board[row][col] != 0 && possibleTraces(board[row][col]).allMatch(connectPredicate(direction));
	}

	private static boolean isEdgeOn(int[][] board, int row, int col, int direction) {
		return mustConnect(board, row, col, direction)
				|| neighborMustConnectBack(board, row + ROW_OFFSET[direction], col + COL_OFFSET[direction], direction);
	}

	private static Stream<Trace> possibleTraces(int tile) {
		return stream(Trace.values()).filter(trace -> isPossible(tile, trace));
	}

	private static boolean hasTile(int[][] board, int row, int col) {
		return row >= 0 && row < board.length && col >= 0 && col < board[row].length && board[row][col] != 0;
	}

	private static boolean isPossible(int possibleTraces, Trace trace) {
		return (possibleTraces >> trace.ordinal() & 1) == 1;
	}

	private static LoopCheck buildLoopCheck(int[][] board, int cellCount) {
		int columnCount = board[0].length;
		int[] parent = IntStream.range(0, board.length * columnCount).toArray();
		int[] chainSize = new int[parent.length];
		fill(chainSize, 1);
		for (int row = 0; row < board.length; row++) {
			for (int col = 0; col < board[row].length; col++) {
				for (int direction : FORWARD_DIRECTIONS) {
					if (isEdgeOn(board, row, col, direction)) {
						union(parent, chainSize, nodeIndex(row, col, columnCount),
								nodeIndex(row + ROW_OFFSET[direction], col + COL_OFFSET[direction], columnCount));
					}
				}
			}
		}
		return (row, col, direction) -> {
			int root = findRoot(parent, nodeIndex(row, col, columnCount));
			int neighborRoot = findRoot(parent,
					nodeIndex(row + ROW_OFFSET[direction], col + COL_OFFSET[direction], columnCount));
			return root == neighborRoot && chainSize[root] < cellCount && !isEdgeOn(board, row, col, direction);
		};
	}

	private static int nodeIndex(int row, int col, int columnCount) {
		return row * columnCount + col;
	}

	private static void union(int[] parent, int[] chainSize, int first, int second) {
		int firstRoot = findRoot(parent, first);
		int secondRoot = findRoot(parent, second);
		if (firstRoot != secondRoot) {
			parent[firstRoot] = secondRoot;
			chainSize[secondRoot] += chainSize[firstRoot];
		}
	}

	private static int findRoot(int[] parent, int node) {
		int current = node;
		while (parent[current] != current) {
			parent[current] = parent[parent[current]];
			current = parent[current];
		}
		return current;
	}

	private static long totalPrintTime(int[][] board) {
		return IntStream.range(0, board.length)
				.mapToLong(row -> IntStream.range(0, board[row].length)
						.filter(col -> bitCount(board[row][col]) == 1)
						.mapToLong(col -> Trace.values()[numberOfTrailingZeros(board[row][col])].basePrintTime
								* positionFactor(row, col))
						.sum())
				.sum();
	}

	private static long positionFactor(int row, int col) {
		return 1L + row + 1000L * col;
	}
}
