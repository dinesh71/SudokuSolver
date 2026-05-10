package com.u3.model;

public class Cell {

    public static final int EMPTY = 0;

    private int value;
    private final boolean preFilled;


    public Cell(int value, boolean preFilled) {
        this.value = value;
        this.preFilled = preFilled;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public boolean isPreFilled() {
        return preFilled;
    }

    public boolean isEmpty() {
        return value == EMPTY;
    }

    @Override
    public String toString() {
        return isEmpty() ? "_" : String.valueOf(value);
    }
}
