package com.u3.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GridTest {

    private static final int[][] EMPTY_BOARD = new int[9][9];

    private Grid emptyGrid;

    @BeforeEach
    void setUp() {
        emptyGrid = new Grid(EMPTY_BOARD);
    }

    @Test
    void newGrid_withZeros_allCellsEmpty() {
        for (int r = 0; r < Grid.SIZE; r++) {
            for (int c = 0; c < Grid.SIZE; c++) {
                assertTrue(emptyGrid.getCell(r, c).isEmpty());
            }
        }
    }

    @Test
    void newGrid_withNonZeroValues_cellsArePreFilled() {
        int[][] board = new int[9][9];
        board[0][0] = 5;
        board[4][4] = 9;

        Grid grid = new Grid(board);

        assertTrue(grid.getCell(0, 0).isPreFilled());
        assertEquals(5, grid.getCell(0, 0).getValue());
        assertTrue(grid.getCell(4, 4).isPreFilled());
        assertEquals(9, grid.getCell(4, 4).getValue());
        assertFalse(grid.getCell(0, 1).isPreFilled());
    }

    @Test
    void getRow_returnsNineCells() {
        assertEquals(9, emptyGrid.getRow(0).length);
    }

    @Test
    void getColumn_returnsNineCells() {
        assertEquals(9, emptyGrid.getColumn(3).length);
    }

    @Test
    void getSubgrid_returnsNineCells() {
        assertEquals(9, emptyGrid.getSubgrid(0, 0).length);
    }

    @Test
    void getSubgrid_topLeftBox_containsCorrectCells() {
        int[][] board = new int[9][9];
        board[0][0] = 1;
        board[1][1] = 5;
        board[2][2] = 9;
        Grid grid = new Grid(board);

        Cell[] subgrid = grid.getSubgrid(0, 0);
        assertEquals(1, subgrid[0].getValue());  // [0][0]
        assertEquals(5, subgrid[4].getValue());  // [1][1]
        assertEquals(9, subgrid[8].getValue());  // [2][2]
    }

    @Test
    void isFullyFilled_returnsFalse_whenAnyCellEmpty() {
        assertFalse(emptyGrid.isFullyFilled());
    }

    @Test
    void isFullyFilled_returnsTrue_whenAllCellsFilled() {
        int[][] board = new int[9][9];
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                board[r][c] = 1; // all ones (not necessarily valid Sudoku, just fully filled)
            }
        }
        Grid grid = new Grid(board);
        assertTrue(grid.isFullyFilled());
    }

    @Test
    void getCell_byPosition_returnsCorrectCell() {
        int[][] board = new int[9][9];
        board[2][5] = 7;
        Grid grid = new Grid(board);

        Position pos = new Position(2, 5);
        assertEquals(7, grid.getCell(pos).getValue());
    }
}
