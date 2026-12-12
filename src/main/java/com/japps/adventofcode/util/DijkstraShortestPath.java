/*
 *
 *  * Copyright (©) 2024 Subhajoy Laskar
 *  * https://www.linkedin.com/in/subhajoylaskar
 *
 */

package com.japps.adventofcode.util;

import static com.japps.adventofcode.util.SolutionException.*;

import java.util.*;
import java.util.function.*;

public final class DijkstraShortestPath {
    private DijkstraShortestPath() {}

    public static <N> Map<N, Long> distances(final Map<N, Long> sources,
            final Function<N, ? extends Iterable<Edge<N>>> edges) {
        Map<N, Long> distances = new HashMap<>();
        search(sources, _ -> false, edges, distances);
        return distances;
    }

    private static <N> void search(final Map<N, Long> sources, final Predicate<N> isTarget,
            final Function<N, ? extends Iterable<Edge<N>>> edges, final Map<N, Long> distances) {
        PriorityQueue<Visit<N>> queue = new PriorityQueue<>(Comparator.comparingLong(visit -> visit.distance));
        Set<N> settled = new HashSet<>();
        sources.forEach((node, distance) -> enqueueIfShorter(node, distance, distances, queue));
        while (!queue.isEmpty()) {
            Visit<N> visit = queue.poll();
            if (!settled.add(visit.node)) {
                continue;
            }
            if (isTarget.test(visit.node)) {
                return;
            }
            for (Edge<N> edge : edges.apply(visit.node)) {
                enqueueIfShorter(edge.target(), visit.distance + checkedWeight(edge), distances, queue);
            }
        }
    }

    private static <N> void enqueueIfShorter(final N node, final long distance, final Map<N, Long> distances,
            final PriorityQueue<Visit<N>> queue) {
        if (distance < 0) {
            whip("Negative distance is not supported: " + distance);
        }
        Long known = distances.get(node);
        if (known == null || distance < known) {
            distances.put(node, distance);
            queue.add(new Visit<>(node, distance));
        }
    }

    private static long checkedWeight(final Edge<?> edge) {
        if (edge.weight() < 0) {
            whip("Negative edge weight is not supported: " + edge.weight());
        }
        return edge.weight();
    }

    private record Visit<N>(N node, long distance) {
    }

    public static final class Edge<N> {
        private final N target;
        private final long weight;

        private Edge(final N target, final long weight) {
            this.target = target;
            this.weight = weight;
        }

        public static <N> Edge<N> of(final N target, final long weight) {
            return new Edge<>(target, weight);
        }

        public N target() {
            return target;
        }

        public long weight() {
            return weight;
        }
    }
}