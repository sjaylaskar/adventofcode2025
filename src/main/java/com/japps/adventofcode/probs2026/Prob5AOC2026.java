/*
 * Copyright (©) 2024 Subhajoy Laskar
 * https://www.linkedin.com/in/subhajoylaskar
 */
package com.japps.adventofcode.probs2026;

import java.io.*;
import java.util.*;
import java.util.regex.*;

import com.japps.adventofcode.util.*;

public final class Prob5AOC2026 extends AbstractSolvable implements Loggable {

    private static final Prob5AOC2026 INSTANCE = instance();
    private static final String OCTAL = "oct";
    private static final String BACKSPACE = "bksp";
    private static final String MULTIPLY = "*";
    private static final String DIVIDE = "/";
    private static final String RANGE = "->";
    private static final String PATTERN_REGEX = "\\[(.*?)]";
    private static final long ZERO = 0L;

    private Prob5AOC2026() {

    }

    private static Prob5AOC2026 instance() {

        return new Prob5AOC2026();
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
        String line = lines.getFirst();
        List<String> buttons = new ArrayList<>();
        Matcher matcher = Pattern.compile(PATTERN_REGEX).matcher(line);
        while (matcher.find()) {
            buttons.add(matcher.group(1));
        }
        computeForThreeButtonsPressed(buttons);
        computeForAnyButtonPresses(buttons);
    }

    private void computeForThreeButtonsPressed(List<String> buttons) {
        Set<Long> visited = new HashSet<>(Set.of(ZERO));
        Set<Long> combinations = Set.of(ZERO);
        for (int i = 0; i < 3; i++) {
            Set<Long> next = new HashSet<>();
            for (long pressed : combinations) {
                for (String button : buttons) {
                    next.add(apply(button, pressed));
                }
            }
            visited.addAll(next);
            combinations = next;
        }
        println(visitedSum(visited));
    }

    private void computeForAnyButtonPresses(List<String> buttons) {
        Set<Long> visited = new HashSet<>(Set.of(ZERO));
        Deque<Long> combinations = new ArrayDeque<>(List.of(ZERO));
        while (!combinations.isEmpty()) {
            long pressed = combinations.pop();
            for (String button : buttons) {
                long next = apply(button, pressed);
                if (next <= 9999 && visited.add(next)) {
                    combinations.push(next);
                }
            }
        }
        println(visitedSum(visited));
    }

    private static long visitedSum(Set<Long> visited) {
        return visited.stream().mapToLong(Long::longValue).sum();
    }

    private static long apply(String button, long pressed) {
        String pressedStr = Long.toString(pressed);
        if (button.equals(OCTAL)) {
            return Long.parseLong(Long.toOctalString(pressed));
        }
        if (button.equals(BACKSPACE)) {
            return pressedStr.length() > 1 ? Long.parseLong(pressedStr.substring(0, pressedStr.length() - 1)) : 0;
        }
        if (button.startsWith(MULTIPLY)) {
            return pressed * Long.parseLong(button.substring(1));
        }
        if (button.startsWith(DIVIDE)) {
            return pressed / Long.parseLong(button.substring(1));
        }
        if (button.contains(RANGE)) {
            String[] p = button.split(RANGE);
            return Long.parseLong(pressedStr.replace(p[0], p[1]));
        }
        return pressed == 0 ? Long.parseLong(button) : Long.parseLong(pressedStr + button);
    }
}
