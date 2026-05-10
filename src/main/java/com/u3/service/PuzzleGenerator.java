package com.u3.service;

import com.u3.model.Grid;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;


public class PuzzleGenerator {

    public static final int DEFAULT_PRE_FILLED = 30;

    private final SudokuSolver solver;
    private final Random random;

    public PuzzleGenerator(SudokuSolver solver, Random random) {
        this.solver = solver;
        this.random = random;
    }


    public PuzzleData generate(int preFilled) {
        int[][] solution = generateFullBoard();
        int[][] puzzle = createPuzzle(solution, preFilled);
        return new PuzzleData(new Grid(puzzle), solution);
    }

    public PuzzleData generate() {
        return generate(DEFAULT_PRE_FILLED);
    }


    private int[][] generateFullBoard() {
        int[][] board = new int[Grid.SIZE][Grid.SIZE];
        fillBoard(board);
        return board;
    }

    private boolean fillBoard(int[][] board) {
        for (int row = 0; row < Grid.SIZE; row++) {
            for (int col = 0; col < Grid.SIZE; col++) {
                if (board[row][col] == 0) {
                    List<Integer> candidates = shuffledNumbers();
                    for (int num : candidates) {
                        if (solver.isValid(board, row, col, num)) {
                            board[row][col] = num;
                            if (fillBoard(board)) return true;
                            board[row][col] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private int[][] createPuzzle(int[][] solution, int preFilled) {
        int[][] puzzle = deepCopy(solution);
        List<Integer> positions = new ArrayList<>();
        for (int i = 0; i < Grid.SIZE * Grid.SIZE; i++) {
            positions.add(i);
        }
        Collections.shuffle(positions, random);

        int toRemove = Grid.SIZE * Grid.SIZE - preFilled;
        for (int i = 0; i < toRemove; i++) {
            int pos = positions.get(i);
            puzzle[pos / Grid.SIZE][pos % Grid.SIZE] = 0;
        }
        return puzzle;
    }

    private List<Integer> shuffledNumbers() {
        List<Integer> numbers = new ArrayList<>();
        for (int i = 1; i <= Grid.SIZE; i++) numbers.add(i);
        Collections.shuffle(numbers, random);
        return numbers;
    }

    private int[][] deepCopy(int[][] original) {
        int[][] copy = new int[Grid.SIZE][Grid.SIZE];
        for (int i = 0; i < Grid.SIZE; i++) {
            System.arraycopy(original[i], 0, copy[i], 0, Grid.SIZE);
        }
        return copy;
    }


    public static class PuzzleData {

        private final Grid puzzle;
        private final int[][] solution;

        public PuzzleData(Grid puzzle, int[][] solution) {
            this.puzzle = puzzle;
            this.solution = solution;
        }

        public Grid getPuzzle() {
            return puzzle;
        }

        public int[][] getSolution() {
            return solution;
        }
    }
}
