package com.u3.model;

/**
 * Represents the 9×9 Sudoku grid.
 * Provides cell access by {@link Position} and exposes row/column iteration.
 */
public class Grid {

    public static final int SIZE = 9;
    public static final int SUBGRID_SIZE = 3;

    private final Cell[][] cells;


    public Grid(int[][] values) {
        cells = new Cell[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                int v = values[row][col];
                cells[row][col] = new Cell(v, v != Cell.EMPTY);
            }
        }
    }

    public Cell getCell(Position position) {
        return cells[position.getRow()][position.getCol()];
    }

    public Cell getCell(int row, int col) {
        return cells[row][col];
    }

    public Cell[] getRow(int row) {
        return cells[row];
    }

    public Cell[] getColumn(int col) {
        Cell[] column = new Cell[SIZE];
        for (int row = 0; row < SIZE; row++) {
            column[row] = cells[row][col];
        }
        return column;
    }


    public Cell[] getSubgrid(int boxRow, int boxCol) {
        Cell[] subgrid = new Cell[SIZE];
        int index = 0;
        int startRow = boxRow * SUBGRID_SIZE;
        int startCol = boxCol * SUBGRID_SIZE;
        for (int r = startRow; r < startRow + SUBGRID_SIZE; r++) {
            for (int c = startCol; c < startCol + SUBGRID_SIZE; c++) {
                subgrid[index++] = cells[r][c];
            }
        }
        return subgrid;
    }

    /** Returns true when every cell has a non-zero value. */
    public boolean isFullyFilled() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (cells[row][col].isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }
}
