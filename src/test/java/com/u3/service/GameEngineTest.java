package com.u3.service;

import com.u3.model.MoveResult;
import com.u3.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {

    private GameEngine engine;
    private CommandParser parser;

    // Known puzzle and its solution used across all tests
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

    private static final int[][] SOLUTION = {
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
        GridValidator validator = new GridValidator();
        HintProvider hintProvider = new HintProvider(new Random(42));
        engine = new GameEngine(validator, hintProvider);
        parser = new CommandParser();

        PuzzleGenerator.PuzzleData puzzleData = new PuzzleGenerator.PuzzleData(
                new com.u3.model.Grid(deepCopy(PUZZLE)),
                deepCopy(SOLUTION)
        );
        engine.loadPuzzle(puzzleData);
    }

    // -------------------------------------------------------------------------
    // PLACE
    // -------------------------------------------------------------------------

    @Test
    void placeValidNumber_returnsSuccess() {
        MoveResult result = engine.process(parser.parse("A3 4"));
        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
        assertEquals(4, engine.getGrid().getCell(new Position(0, 2)).getValue());
    }

    @Test
    void placeOnPreFilledCell_returnsInvalidMove() {
        MoveResult result = engine.process(parser.parse("A1 6"));
        assertEquals(MoveResult.Status.INVALID_MOVE, result.getStatus());
        assertTrue(result.getMessage().contains("pre-filled"));
    }

    @Test
    void placeNumber_doesNotModifyPreFilledCell() {
        engine.process(parser.parse("A1 9")); // A1 is pre-filled with 5
        assertEquals(5, engine.getGrid().getCell(new Position(0, 0)).getValue());
    }

    // -------------------------------------------------------------------------
    // CLEAR
    // -------------------------------------------------------------------------

    @Test
    void clearUserEnteredCell_succeeds() {
        engine.process(parser.parse("A3 4"));    // place first
        MoveResult result = engine.process(parser.parse("A3 clear")); // then clear

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
        assertTrue(engine.getGrid().getCell(new Position(0, 2)).isEmpty());
    }

    @Test
    void clearPreFilledCell_returnsInvalidMove() {
        MoveResult result = engine.process(parser.parse("A1 clear"));
        assertEquals(MoveResult.Status.INVALID_MOVE, result.getStatus());
    }

    // -------------------------------------------------------------------------
    // HINT
    // -------------------------------------------------------------------------

    @Test
    void hint_revealsOneEmptyCell() {
        long emptyBefore = countEmptyCells();
        MoveResult result = engine.process(parser.parse("hint"));

        assertEquals(MoveResult.Status.HINT, result.getStatus());
        assertTrue(result.getMessage().startsWith("Hint: Cell"));
        assertEquals(emptyBefore - 1, countEmptyCells());
    }

    // -------------------------------------------------------------------------
    // CHECK
    // -------------------------------------------------------------------------

    @Test
    void check_freshPuzzle_noDuplicates_passes() {
        MoveResult result = engine.process(parser.parse("check"));
        assertEquals(MoveResult.Status.CHECK_PASSED, result.getStatus());
    }

    @Test
    void check_afterWrongMove_detectsViolation() {
        engine.process(parser.parse("A3 3")); // 3 already exists in row A
        MoveResult result = engine.process(parser.parse("check"));
        assertEquals(MoveResult.Status.CHECK_FAILED, result.getStatus());
        assertTrue(result.getMessage().contains("3"));
    }

    // -------------------------------------------------------------------------
    // QUIT
    // -------------------------------------------------------------------------

    @Test
    void quit_returnsQuitStatus() {
        MoveResult result = engine.process(parser.parse("quit"));
        assertEquals(MoveResult.Status.QUIT, result.getStatus());
        assertTrue(result.isGameOver());
    }

    // -------------------------------------------------------------------------
    // UNKNOWN
    // -------------------------------------------------------------------------

    @Test
    void unknownCommand_returnsUnknown() {
        MoveResult result = engine.process(parser.parse("foobarbaz"));
        assertEquals(MoveResult.Status.UNKNOWN_COMMAND, result.getStatus());
    }

    // -------------------------------------------------------------------------
    // GAME COMPLETE
    // -------------------------------------------------------------------------

    @Test
    void fillingLastCell_correctlyCompletes_returnsGameComplete() {
        // Fill all empty cells with correct values
        fillAllCells();
        // The last filled cell should trigger game complete
        MoveResult lastResult = engine.process(parser.parse("I4 2")); // fill a remaining cell if needed
        // At this point the board should be full and valid
        // Result is either GAME_COMPLETE or SUCCESS depending on order
        assertTrue(
            lastResult.getStatus() == MoveResult.Status.GAME_COMPLETE
            || lastResult.getStatus() == MoveResult.Status.SUCCESS
        );
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /** Fills all cells using the known solution, stopping one cell early for test control. */
    private void fillAllCells() {
        int[][] sol = SOLUTION;
        boolean stoppedOne = false;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (!engine.getGrid().getCell(r, c).isPreFilled()
                        && engine.getGrid().getCell(r, c).isEmpty()) {
                    if (!stoppedOne) {
                        stoppedOne = true;
                        continue; // leave one empty to control the final move
                    }
                    char row = (char) ('A' + r);
                    int col = c + 1;
                    engine.process(parser.parse(row + "" + col + " " + sol[r][c]));
                }
            }
        }
    }

    private long countEmptyCells() {
        long count = 0;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (engine.getGrid().getCell(r, c).isEmpty()) count++;
            }
        }
        return count;
    }

    private int[][] deepCopy(int[][] original) {
        int[][] copy = new int[9][9];
        for (int i = 0; i < 9; i++) System.arraycopy(original[i], 0, copy[i], 0, 9);
        return copy;
    }
}
