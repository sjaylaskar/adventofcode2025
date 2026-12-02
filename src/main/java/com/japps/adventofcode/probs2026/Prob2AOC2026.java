/*
 * Copyright (©) 2024 Subhajoy Laskar
 * https://www.linkedin.com/in/subhajoylaskar
 */
package com.japps.adventofcode.probs2026;

import java.io.*;
import java.util.*;
import java.util.stream.*;

import com.japps.adventofcode.util.*;

public final class Prob2AOC2026 extends AbstractSolvable implements Loggable {

    private static final Prob2AOC2026 INSTANCE = instance();

    private Prob2AOC2026() {

    }

    private static Prob2AOC2026 instance() {

        return new Prob2AOC2026();
    }

    public static void main(final String[] args) {

        try {
            INSTANCE.compute();
        } catch (final IOException exception) {
            INSTANCE.error(exception.getLocalizedMessage());
        }
    }

	private static final String INSTRUCTION = "roygbv";

    private void compute() throws IOException {
		List<String> lines = lines();
		String inputProgram = lines.getFirst();
		countDistance(inputProgram);
		countDistanceForRearrangement(inputProgram);
	}

	private void countDistanceForRearrangement(String inputProgram) {
		int []count = new int[6];
		int []position = {0};
		inputProgram.chars().forEach(c -> count[INSTRUCTION.indexOf(c)]++);
		println(IntStream.range(0, inputProgram.length()).map(_ -> computeDistance(count, position)).sum());
	}

	private static int computeDistance(int[] count, int[] position) {
		int distance = IntStream.rangeClosed(1, 6).map(i -> 7 - i)
				.filter(x -> count[(position[0] + x) % 6] > 0)
				.findFirst().getAsInt();
		position[0] = (position[0] + distance) % 6;
		count[position[0]]--;
		return distance;
	}

	private void countDistance(String inputProgram) {
		String program = "r" + inputProgram;
		println(IntStream.range(1, program.length())
				.map(i -> Math.floorMod(INSTRUCTION.indexOf(program.charAt(i)) - INSTRUCTION.indexOf(program.charAt(i - 1)) - 1, 6) + 1)
				.sum());
	}
}
