package com.sudokuai.solver.strategies;

import com.sudokuai.model.Grid;
import com.sudokuai.solver.Step;

import java.util.Optional;

public interface Strategy {
    Optional<Step> findAndApply(Grid grid);

    String name();
}
