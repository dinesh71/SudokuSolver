package com.u3.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CellTest {

    @Test
    void emptyCell_reportsEmpty() {
        Cell cell = new Cell(0, false);
        assertTrue(cell.isEmpty());
        assertEquals("_", cell.toString());
    }

    @Test
    void filledCell_reportsValue() {
        Cell cell = new Cell(7, false);
        assertFalse(cell.isEmpty());
        assertEquals(7, cell.getValue());
        assertEquals("7", cell.toString());
    }

    @Test
    void preFilledCell_isPreFilled() {
        Cell cell = new Cell(5, true);
        assertTrue(cell.isPreFilled());
    }

    @Test
    void setValue_updatesValue() {
        Cell cell = new Cell(0, false);
        cell.setValue(4);
        assertEquals(4, cell.getValue());
        assertFalse(cell.isEmpty());
    }
}
