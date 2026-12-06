/*
 * Copyright (©) 2024 Subhajoy Laskar
 * https://www.linkedin.com/in/subhajoylaskar
 */
package com.japps.adventofcode.probs2026;

import java.io.*;
import java.util.*;

import com.japps.adventofcode.util.*;

public final class Prob8AOC2026 extends AbstractSolvable implements Loggable {

    private static final Prob8AOC2026 INSTANCE = instance();
    private static final long NEW_PASSWORD_START_INDEX = 100000000000000L;

    private Prob8AOC2026() {

    }

    private static Prob8AOC2026 instance() {

        return new Prob8AOC2026();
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
        String seed = value(lines.getFirst());
        long start = Long.parseLong(value(lines.get(1)));
        long length = Long.parseLong(value(lines.get(2)));
        println(buildPassword(seed, start, length));
        println(buildPassword(seed, start + NEW_PASSWORD_START_INDEX, length));
    }

    private static String value(String line) {
        return line.substring(line.indexOf(": ") + 2);
    }

    private static char at(String seed, long p) {
        int seedLength = seed.length();
        while (p >= seedLength) {
            long q = p - seedLength;
            long n = (long) ((Math.sqrt(8.0 * q + 1) - 1) / 2) + 1;
            while (n * (n - 1) / 2 > q) {
                n--;
            }
            while (n * (n + 1) / 2 <= q) {
                n++;
            }
            long k = q - n * (n - 1) / 2;
            p = 2 * n - 2 - k;
        }
        return seed.charAt((int) p);
    }

    private static String buildPassword(String seed, long start, long len) {
        StringBuilder sb = new StringBuilder();
        for (long i = 0; i < len; i++) {
            sb.append(at(seed, start - 1 + i));
        }
        return sb.toString();
    }
}
