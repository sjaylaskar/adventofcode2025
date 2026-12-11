/*
 * Copyright (©) 2024 Subhajoy Laskar
 * https://www.linkedin.com/in/subhajoylaskar
 */
package com.japps.adventofcode.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;

public final class AStarSearch {

    private AStarSearch() {
    }

    public static <S, A> Optional<List<A>> search(SearchProblem<S, A> problem) {
        PriorityQueue<Node<S, A>> frontier = new PriorityQueue<>();
        Map<S, Integer> bestCostByState = new HashMap<>();

        S initialState = problem.initialState();
        frontier.add(new Node<>(initialState, null, null, 0, problem.heuristic(initialState)));
        bestCostByState.put(initialState, 0);

        while (!frontier.isEmpty()) {
            Node<S, A> current = frontier.poll();
            if (current.cost > bestCostByState.getOrDefault(current.state, Integer.MAX_VALUE)) {
                continue;
            }
            if (problem.isGoal(current.state)) {
                return Optional.of(rebuildActions(current));
            }
            for (SearchProblem.Transition<S, A> transition : problem.transitions(current.state)) {
                int newCost = current.cost + transition.cost();
                if (newCost < bestCostByState.getOrDefault(transition.nextState(), Integer.MAX_VALUE)) {
                    bestCostByState.put(transition.nextState(), newCost);
                    frontier.add(new Node<>(transition.nextState(), current, transition.action(), newCost,
                            problem.heuristic(transition.nextState())));
                }
            }
        }
        return Optional.empty();
    }

    private static <S, A> List<A> rebuildActions(Node<S, A> goalNode) {
        List<A> actions = new ArrayList<>();
        for (Node<S, A> node = goalNode; node.parent != null; node = node.parent) {
            actions.add(node.action);
        }
        Collections.reverse(actions);
        return actions;
    }

    private static final class Node<S, A> implements Comparable<Node<S, A>> {

        private final S state;
        private final Node<S, A> parent;
        private final A action;
        private final int cost;
        private final int estimatedTotal;

        private Node(S state, Node<S, A> parent, A action, int cost, int heuristic) {
            this.state = state;
            this.parent = parent;
            this.action = action;
            this.cost = cost;
            this.estimatedTotal = cost + heuristic;
        }

        @Override
        public int compareTo(Node<S, A> other) {
            return (estimatedTotal != other.estimatedTotal)
                    ? Integer.compare(estimatedTotal, other.estimatedTotal)
                    : Integer.compare(other.cost, cost);
        }
    }
}
