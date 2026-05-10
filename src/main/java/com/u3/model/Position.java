package com.u3.model;


public class Position {

    private final int row;
    private final int col;

    public Position(int row, int col) {
        if (row < 0 || row > 8 || col < 0 || col > 8) {
            throw new IllegalArgumentException("Position out of bounds: row=" + row + " col=" + col);
        }
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public char getRowLabel() {
        return (char) ('A' + row);
    }

    public int getColLabel() {
        return col + 1;
    }

    @Override
    public String toString() {
        return "" + getRowLabel() + getColLabel();
    }
}
