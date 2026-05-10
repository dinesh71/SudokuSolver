package com.u3.service;

import com.u3.model.Grid;
import com.u3.model.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;


public class HintProvider {

    private final Random random;

    public HintProvider(Random random) {
        this.random = random;
    }


    public Optional<Position> provideHint(Grid grid, int[][] solution) {
        List<Position> emptyCells = findEmptyCells(grid);
        if (emptyCells.isEmpty()) {
            return Optional.empty();
        }
        Collections.shuffle(emptyCells, random);
        Position chosen = emptyCells.get(0);
        int correctValue = solution[chosen.getRow()][chosen.getCol()];
        grid.getCell(chosen).setValue(correctValue);
        return Optional.of(chosen);
    }

    private List<Position> findEmptyCells(Grid grid) {
        List<Position> positions = new ArrayList<>();
        for (int row = 0; row < Grid.SIZE; row++) {
            for (int col = 0; col < Grid.SIZE; col++) {
                if (grid.getCell(row, col).isEmpty()) {
                    positions.add(new Position(row, col));
                }
            }
        }
        return positions;
    }
}
