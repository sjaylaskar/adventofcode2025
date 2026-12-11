/*
 * Copyright (©) 2024 Subhajoy Laskar
 * https://www.linkedin.com/in/subhajoylaskar
 */
package com.japps.adventofcode.util;

import java.util.*;

public final class IntervalSet {

    private static final IntervalSet EMPTY = new IntervalSet(List.of());

    private final List<Interval> intervals;

    private IntervalSet(final List<Interval> intervals) {
        this.intervals = normalize(intervals);
    }

    public static IntervalSet empty() {
        return EMPTY;
    }

    public static IntervalSet of(final long low, final long high) {
        if (low > high) {
            return EMPTY;
        }
        return new IntervalSet(List.of(new Interval(low, high)));
    }

    public IntervalSet shift(final long delta) {
        final List<Interval> shifted = new ArrayList<>();
        for (final Interval interval : intervals) {
            shifted.add(new Interval(interval.low() + delta, interval.high() + delta));
        }
        return new IntervalSet(shifted);
    }

    public IntervalSet reflect(final long constant) {
        final List<Interval> reflected = new ArrayList<>();
        for (final Interval interval : intervals) {
            reflected.add(new Interval(constant - interval.high(), constant - interval.low()));
        }
        return new IntervalSet(reflected);
    }

    public IntervalSet clip(final long low, final long high) {
        final List<Interval> clipped = new ArrayList<>();
        for (final Interval interval : intervals) {
            final long clippedLow = Math.max(interval.low(), low);
            final long clippedHigh = Math.min(interval.high(), high);
            if (clippedLow <= clippedHigh) {
                clipped.add(new Interval(clippedLow, clippedHigh));
            }
        }
        return new IntervalSet(clipped);
    }

    public IntervalSet union(final IntervalSet other) {
        final List<Interval> combined = new ArrayList<>(intervals);
        combined.addAll(other.intervals);
        return new IntervalSet(combined);
    }

    public boolean contains(final long value) {
        for (final Interval interval : intervals) {
            if (value >= interval.low() && value <= interval.high()) {
                return true;
            }
        }
        return false;
    }

    public boolean isEmpty() {
        return intervals.isEmpty();
    }

    public int intervalCount() {
        return intervals.size();
    }

    public long size() {
        long total = 0;
        for (final Interval interval : intervals) {
            total += interval.high() - interval.low() + 1;
        }
        return total;
    }

    private static List<Interval> normalize(final List<Interval> source) {
        final List<Interval> sorted = new ArrayList<>(source);
        sorted.sort(Comparator.comparingLong(Interval::low));
        final List<Interval> merged = new ArrayList<>();
        for (final Interval interval : sorted) {
            final int lastIndex = merged.size() - 1;
            if (lastIndex >= 0 && interval.low() <= merged.get(lastIndex).high() + 1) {
                final Interval last = merged.get(lastIndex);
                merged.set(lastIndex, new Interval(last.low(), Math.max(last.high(), interval.high())));
            } else {
                merged.add(interval);
            }
        }
        return Collections.unmodifiableList(merged);
    }

    private record Interval(long low, long high) {}
}
