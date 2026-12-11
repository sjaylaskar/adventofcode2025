/*
 * Copyright (©) 2024 Subhajoy Laskar
 * https://www.linkedin.com/in/subhajoylaskar
 */
package com.japps.adventofcode.probs2026;

import java.io.*;
import java.util.*;

import com.japps.adventofcode.util.*;

public final class Prob11AOC2026 extends AbstractSolvable implements Loggable {

	private static final Prob11AOC2026 INSTANCE = instance();

	private static final long ITEM_NUMBER = 2026;
	private static final char NO_CONDITION = '\0';

	private Prob11AOC2026() {

	}

	private static Prob11AOC2026 instance() {

		return new Prob11AOC2026();
	}

	public static void main(final String[] args) {

		try {
			INSTANCE.compute();
		} catch (final IOException exception) {
			INSTANCE.error(exception.getLocalizedMessage());
		}
	}

	private void compute() throws IOException {
		final List<Instruction> program = parse(lines());
		println(execute(program, ITEM_NUMBER));
		println(countStartingValues(program, ITEM_NUMBER));
	}

	private static List<Instruction> parse(final List<String> lines) {
		final List<Instruction> program = new ArrayList<>();
		for (final String line : lines) {
			final String[] tokens = line.trim().split(" ");
			final boolean add = tokens[2].equals("acc");
			final long operand = Long.parseLong(add ? tokens[4] : tokens[2]);
			final boolean conditional = tokens.length > 5;
			final char condition = conditional ? tokens[7].charAt(0) : NO_CONDITION;
			final long threshold = conditional ? Long.parseLong(tokens[8]) : 0;
			program.add(new Instruction(add, operand, condition, threshold));
		}
		return program;
	}

	private static long execute(final List<Instruction> program, final long start) {
		long acc = start;
		for (final Instruction instruction : program) {
			if (instruction.isSatisfiedBy(acc)) {
				acc = instruction.add() ? acc + instruction.operand() : instruction.operand() - acc;
			}
		}
		return acc;
	}

	private static long countStartingValues(final List<Instruction> program, final long target) {
		IntervalSet values = IntervalSet.of(target, target);
		for (int index = program.size() - 1; index >= 0; index--) {
			values = preimage(values, program.get(index));
		}
		return values.size();
	}

	private static IntervalSet preimage(final IntervalSet values, final Instruction instruction) {
		final IntervalSet transformed = instruction.add() ? values.shift(-instruction.operand()) : values.reflect(instruction.operand());
		if (instruction.condition() == NO_CONDITION) {
			return transformed;
		}
		final long threshold = instruction.threshold();
		if (instruction.condition() == '<') {
			return transformed.clip(Long.MIN_VALUE, threshold - 1).union(values.clip(threshold, Long.MAX_VALUE));
		}
		return transformed.clip(threshold + 1, Long.MAX_VALUE).union(values.clip(Long.MIN_VALUE, threshold));
	}

	private record Instruction(boolean add, long operand, char condition, long threshold) {
		private boolean isSatisfiedBy(final long acc) {
			return condition == NO_CONDITION || (condition == '<' ? acc < threshold : acc > threshold);
		}
	}
}
