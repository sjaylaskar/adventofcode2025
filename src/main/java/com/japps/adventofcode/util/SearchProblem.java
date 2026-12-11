/*
 * Copyright (©) 2024 Subhajoy Laskar
 * https://www.linkedin.com/in/subhajoylaskar
 */
package com.japps.adventofcode.util;

import java.util.List;

public interface SearchProblem<S, A> {

    S initialState();

    boolean isGoal(S state);

    List<Transition<S, A>> transitions(S state);

    int heuristic(S state);

    record Transition<S, A>(A action, S nextState, int cost) {
    }
}
