/*
 * Copyright (©) 2024 Subhajoy Laskar
 * https://www.linkedin.com/in/subhajoylaskar
 */
package com.japps.adventofcode.probs2026;

import java.io.*;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

import com.japps.adventofcode.util.*;

public final class Prob3AOC2026 extends AbstractSolvable implements Loggable {

    private static final Prob3AOC2026 INSTANCE = instance();

    private Prob3AOC2026() {

    }

    private static Prob3AOC2026 instance() {

        return new Prob3AOC2026();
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
		println(count(lines, false));
		println(count(lines, true));
	}

	private static long count(List<String> grid, boolean rotated) {
		int height = grid.size();
		int width = grid.stream().mapToInt(String::length).max().orElse(0);
		BiPredicate<Integer, Integer> gridBoundsPredicate = (r, c) ->
				r >= 0 && r < height && c >= 0 && c < grid.get(r).length() && grid.get(r).charAt(c) == '#';
		return IntStream.range(0, height * width)
				.filter(pos -> gridBoundsPredicate.test(pos / width, pos % width))
				.mapToLong(pos -> count(rotated, pos, width, height, gridBoundsPredicate)).sum();
	}

	private static long count(boolean rotated, int pos, int width, int height, BiPredicate<Integer, Integer> gridBoundsPredicate) {
		int row = pos / width;
		int col = pos % width;
		return IntStream.range(1, height - row).boxed().flatMap(x -> IntStream.range(0, rotated ? width - col : 1)
				.mapToObj(y -> new int[]{ x, y}))
				.filter(v -> gridBoundsPredicate.test(row + v[0], col + v[1])
								  && gridBoundsPredicate.test(row + v[0] - v[1], col + v[1] + v[0])
						          && gridBoundsPredicate.test(row - v[1], col + v[0]))
				.count();
	}
}
