/*
 * Copyright (©) 2024 Subhajoy Laskar
 * https://www.linkedin.com/in/subhajoylaskar
 */
package com.japps.adventofcode.probs2026;

import java.io.*;
import java.util.*;
import java.util.stream.*;

import com.japps.adventofcode.util.*;

public final class Prob4AOC2026 extends AbstractSolvable implements Loggable {

    private static final Prob4AOC2026 INSTANCE = instance();

    private Prob4AOC2026() {

    }

    private static Prob4AOC2026 instance() {

        return new Prob4AOC2026();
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

        println(lines.stream().map(String::trim)
                .filter(line -> !line.isEmpty())
                .mapToInt(Prob4AOC2026::minInstructions)
                .sum());

        println(minInstructions(lines.stream().collect(Collectors.joining(""))));
	}

    private static int minInstructions(String line) {
        return IntStream.rangeClosed(1, line.length())
                .filter(position -> matches(line, position))
                .findFirst()
                .getAsInt();
    }

    private static boolean matches(String line, int position) {
        return IntStream.range(0, position).allMatch(pos ->
                IntStream.iterate(pos, index -> index < line.length(), index -> index + position)
                        .mapToObj(line::charAt)
                        .filter(character -> character != '?')
                        .distinct()
                        .count() <= 1);
    }
}
