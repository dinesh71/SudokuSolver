package com.u3.service;

import com.u3.model.Grid;


public class SudokuSolver {

    public boolean solve(int[][] board) {
        for (int rw = 0; rw < Grid.SIZE; rw++) {
            for (int c = 0; c < Grid.SIZE; c++) {
                if (board[rw][c] == 0) {
                    for (int num = 1; num <= Grid.SIZE; num++) {
                        if (isValid(board, rw, c, num)) {
                            board[rw][c] = num;
                            if (solve(board)) {// rec ca
                                return true;
                            }
                            board[rw][c] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }


    public boolean isValid(int[][] board, int row, int col, int num) {
        return !existsInRow(board, row, num)
                && !existsInColumn(board, col, num)
                && !existsInSubgrid(board, row, col, num);
    }

    private boolean existsInRow(int[][] board, int row, int num) {
        for (int col = 0; col < Grid.SIZE; col++) {
            if (board[row][col] == num) return true;
        }
        return false;
    }

    private boolean existsInColumn(int[][] board, int col, int num) {
        for (int row = 0; row < Grid.SIZE; row++) {
            if (board[row][col] == num) return true;
        }
        return false;
    }

    private boolean existsInSubgrid(int[][] board, int row, int col, int num) {
        int startRow = (row / Grid.SUBGRID_SIZE) * Grid.SUBGRID_SIZE;
        int startCol = (col / Grid.SUBGRID_SIZE) * Grid.SUBGRID_SIZE;
        for (int r = startRow; r < startRow + Grid.SUBGRID_SIZE; r++) {
            for (int c = startCol; c < startCol + Grid.SUBGRID_SIZE; c++) {
                if (board[r][c] == num) return true;
            }
        }
        return false;
    }

}
