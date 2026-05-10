package com.u3.service;

import com.u3.model.Grid;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PuzzleGeneratorTest {

    private PuzzleGenerator generator;
    private GridValidator validator;

    @BeforeEach
    void setUp() {
        SudokuSolver solver = new SudokuSolver();
        generator = new PuzzleGenerator(solver, new Random(0)); // fixed seed for reproducibility
        validator = new GridValidator();
    }

    @Test
    void generate_puzzleHasCorrectNumberOfPreFilledCells() {
        PuzzleGenerator.PuzzleData data = generator.generate(30);
        int count = countPreFilled(data.getPuzzle());
        assertEquals(30, count);
    }

    @Test
    void generate_defaultPuzzleHas30PreFilledCells() {
        PuzzleGenerator.PuzzleData data = generator.generate();
        assertEquals(30, countPreFilled(data.getPuzzle()));
    }

    @Test
    void generate_solutionIsCompletelyFilled() {
        PuzzleGenerator.PuzzleData data = generator.generate();
        int[][] solution = data.getSolution();
        for (int r = 0; r < Grid.SIZE; r++) {
            for (int c = 0; c < Grid.SIZE; c++) {
                assertTrue(solution[r][c] >= 1 && solution[r][c] <= 9,
                        "Cell [" + r + "][" + c + "] should be filled");
            }
        }
    }

    @Test
    void generate_solutionIsValid() {
        PuzzleGenerator.PuzzleData data = generator.generate();
        Grid solutionGrid = new Grid(data.getSolution());
        Optional<String> violation = validator.validate(solutionGrid);
        assertTrue(violation.isEmpty(), "Solution should be valid: " + violation.orElse(""));
    }

    @Test
    void generate_puzzlePreFilledMatchesSolution() {
        PuzzleGenerator.PuzzleData data = generator.generate();
        Grid puzzle = data.getPuzzle();
        int[][] solution = data.getSolution();

        for (int r = 0; r < Grid.SIZE; r++) {
            for (int c = 0; c < Grid.SIZE; c++) {
                if (puzzle.getCell(r, c).isPreFilled()) {
                    assertEquals(solution[r][c], puzzle.getCell(r, c).getValue(),
                            "Pre-filled value must match solution at [" + r + "][" + c + "]");
                }
            }
        }
    }

    @Test
    void generate_differentSeeds_produceDifferentPuzzles() {
        PuzzleGenerator gen1 = new PuzzleGenerator(new SudokuSolver(), new Random(1));
        PuzzleGenerator gen2 = new PuzzleGenerator(new SudokuSolver(), new Random(999));

        PuzzleGenerator.PuzzleData data1 = gen1.generate();
        PuzzleGenerator.PuzzleData data2 = gen2.generate();

        // It's astronomically unlikely for two random seeds to produce identical boards
        boolean identical = true;
        outer:
        for (int r = 0; r < Grid.SIZE; r++) {
            for (int c = 0; c < Grid.SIZE; c++) {
                if (data1.getSolution()[r][c] != data2.getSolution()[r][c]) {
                    identical = false;
                    break outer;
                }
            }
        }
        assertFalse(identical, "Different seeds should produce different puzzles");
    }

    @Test
    void generate_customPreFilled_20() {
        PuzzleGenerator.PuzzleData data = generator.generate(20);
        assertEquals(20, countPreFilled(data.getPuzzle()));
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    private int countPreFilled(Grid grid) {
        int count = 0;
        for (int r = 0; r < Grid.SIZE; r++) {
            for (int c = 0; c < Grid.SIZE; c++) {
                if (grid.getCell(r, c).isPreFilled()) count++;
            }
        }
        return count;
    }
}
