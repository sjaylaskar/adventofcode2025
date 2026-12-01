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

public final class Prob1AOC2026 extends AbstractSolvable implements Loggable {

    private static final Prob1AOC2026 INSTANCE = instance();

    private Prob1AOC2026() {

    }

    private static Prob1AOC2026 instance() {

        return new Prob1AOC2026();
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
		List<Long> numbers = lines.stream().map(Long::parseLong).toList();
		println(numbers.stream()
				.collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
				.entrySet().stream()
				.sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
				.limit(3)
				.map(Map.Entry::getKey)
				.reduce(1L, (a, b) -> a * b));
		println(numbers.stream()
				.collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
				.entrySet().stream()
				.sorted(Map.Entry.<Long, Long>comparingByValue())
				.limit(3)
				.map(Map.Entry::getKey)
				.reduce(1L, (a, b) -> a * b));
    }
}
