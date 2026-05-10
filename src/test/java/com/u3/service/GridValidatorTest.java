package com.u3.service;

import com.u3.model.Grid;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GridValidatorTest {

    private GridValidator validator;

    // A solved, valid Sudoku board used as a baseline
    private static final int[][] VALID_SOLUTION = {
        {5, 3, 4, 6, 7, 8, 9, 1, 2},
        {6, 7, 2, 1, 9, 5, 3, 4, 8},
        {1, 9, 8, 3, 4, 2, 5, 6, 7},
        {8, 5, 9, 7, 6, 1, 4, 2, 3},
        {4, 2, 6, 8, 5, 3, 7, 9, 1},
        {7, 1, 3, 9, 2, 4, 8, 5, 6},
        {9, 6, 1, 5, 3, 7, 2, 8, 4},
        {2, 8, 7, 4, 1, 9, 6, 3, 5},
        {3, 4, 5, 2, 8, 6, 1, 7, 9}
    };

    @BeforeEach
    void setUp() {
        validator = new GridValidator();
    }

    @Test
    void validSolution_returnsEmpty() {
        Grid grid = new Grid(VALID_SOLUTION);
        Optional<String> result = validator.validate(grid);
        assertTrue(result.isEmpty(), "Expected no violations for a valid board");
    }

    @Test
    void emptyGrid_returnsEmpty() {
        Grid grid = new Grid(new int[9][9]);
        Optional<String> result = validator.validate(grid);
        assertTrue(result.isEmpty(), "Empty grid should have no violations");
    }

    @Test
    void duplicateInRow_reportedCorrectly() {
        int[][] board = copyBoard(VALID_SOLUTION);
        board[0][2] = 5; // Row A already has a 5 at [0][0]

        Grid grid = new Grid(board);
        Optional<String> result = validator.validate(grid);

        assertTrue(result.isPresent());
        assertTrue(result.get().contains("Row A"), "Should mention Row A: " + result.get());
        assertTrue(result.get().contains("5"), "Should mention the duplicate value: " + result.get());
    }



    @Test
    void duplicateInSubgrid_reportedCorrectly() {
        int[][] board = new int[9][9];
        board[0][0] = 8;
        board[2][2] = 8;

        Grid grid = new Grid(board);
        Optional<String> result = validator.validate(grid);

        assertTrue(result.isPresent());
        assertTrue(result.get().contains("3×3"), "Should mention subgrid: " + result.get());
    }

    @Test
    void partiallyFilledValidBoard_returnsEmpty() {
        int[][] board = new int[9][9];
        board[0][0] = 5;
        board[0][1] = 3;
        board[1][0] = 6;

        Grid grid = new Grid(board);
        Optional<String> result = validator.validate(grid);

        assertTrue(result.isEmpty());
    }

    @Test
    void rowViolation_identifiesCorrectRow() {
        int[][] board = new int[9][9];
        board[8][0] = 9;
        board[8][8] = 9;

        Grid grid = new Grid(board);
        Optional<String> result = validator.validate(grid);

        assertTrue(result.isPresent());
        assertTrue(result.get().contains("Row I"), "Should mention Row I: " + result.get());
    }


    private int[][] copyBoard(int[][] original) {
        int[][] copy = new int[9][9];
        for (int i = 0; i < 9; i++) {
            System.arraycopy(original[i], 0, copy[i], 0, 9);
        }
        return copy;
    }
}
