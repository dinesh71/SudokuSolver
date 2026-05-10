package com.u3.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SudokuSolverTest {

    private SudokuSolver solver;

    private static final int[][] PUZZLE = {
        {5, 3, 0, 0, 7, 0, 0, 0, 0},
        {6, 0, 0, 1, 9, 5, 0, 0, 0},
        {0, 9, 8, 0, 0, 0, 0, 6, 0},
        {8, 0, 0, 0, 6, 0, 0, 0, 3},
        {4, 0, 0, 8, 0, 3, 0, 0, 1},
        {7, 0, 0, 0, 2, 0, 0, 0, 6},
        {0, 6, 0, 0, 0, 0, 2, 8, 0},
        {0, 0, 0, 4, 1, 9, 0, 0, 5},
        {0, 0, 0, 0, 8, 0, 0, 7, 9}
    };

    private static final int[][] EXPECTED_SOLUTION = {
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
        solver = new SudokuSolver();
    }

    @Test
    void solve_knownPuzzle_producesCorrectSolution() {
        int[][] board = deepCopy(PUZZLE);
        boolean solved = solver.solve(board);

        assertTrue(solved);
        assertArrayEquals(EXPECTED_SOLUTION, board);
    }

    @Test
    void solve_alreadySolvedBoard_returnsTrue() {
        int[][] board = deepCopy(EXPECTED_SOLUTION);
        assertTrue(solver.solve(board));
        assertArrayEquals(EXPECTED_SOLUTION, board);
    }

    @Test
    void solve_emptyBoard_fillsCompletely() {
        int[][] board = new int[9][9];
        boolean solved = solver.solve(board);

        assertTrue(solved);
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                assertTrue(board[r][c] >= 1 && board[r][c] <= 9);
            }
        }
    }

    @Test
    void isPlacementValid_validPlacement_returnsTrue() {
        int[][] board = new int[9][9];
        assertTrue(solver.isValid(board, 0, 0, 5));
    }

    @Test
    void isPlacementValid_duplicateInRow_returnsFalse() {
        int[][] board = new int[9][9];
        board[0][0] = 5;
        assertFalse(solver.isValid(board, 0, 5, 5));
    }

    @Test
    void isPlacementValid_duplicateInColumn_returnsFalse() {
        int[][] board = new int[9][9];
        board[0][0] = 5;
        assertFalse(solver.isValid(board, 5, 0, 5));
    }

    @Test
    void isPlacementValid_duplicateInSubgrid_returnsFalse() {
        int[][] board = new int[9][9];
        board[0][0] = 5;
        assertFalse(solver.isValid(board, 1, 1, 5));
    }


    private int[][] deepCopy(int[][] original) {
        int[][] copy = new int[9][9];
        for (int i = 0; i < 9; i++) System.arraycopy(original[i], 0, copy[i], 0, 9);
        return copy;
    }
}
