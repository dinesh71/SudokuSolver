package com.u3.service;

import com.u3.model.Cell;
import com.u3.model.Grid;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Validates the current state of a {@link Grid} against Sudoku rules.
 *
 * <p>Checks:
 * <ul>
 *   <li>No duplicate numbers in any row.</li>
 *   <li>No duplicate numbers in any column.</li>
 *   <li>No duplicate numbers in any 3×3 subgrid.</li>
 * </ul>
 *
 * <p>Empty cells (value 0) are ignored during validation.
 */
public class GridValidator {

    /**
     * Validates the entire grid.
     *
     * @return an empty {@link Optional} if valid; otherwise a message describing the first violation.
     */
    public Optional<String> validate(Grid grid) {
        Optional<String> rowViolation = checkRows(grid);
        if (rowViolation.isPresent()) return rowViolation;

        Optional<String> colViolation = checkColumns(grid);
        if (colViolation.isPresent()) return colViolation;

        return checkSubgrids(grid);
    }

    // -------------------------------------------------------------------------
    // Row / column / subgrid checks
    // -------------------------------------------------------------------------

    private Optional<String> checkRows(Grid grid) {
        for (int row = 0; row < Grid.SIZE; row++) {
            Optional<Integer> duplicate = findDuplicate(grid.getRow(row));
            if (duplicate.isPresent()) {
                return Optional.of("Number " + duplicate.get() + " already exists in Row " + (char) ('A' + row) + ".");
            }
        }
        return Optional.empty();
    }

    private Optional<String> checkColumns(Grid grid) {
        for (int col = 0; col < Grid.SIZE; col++) {
            Optional<Integer> duplicate = findDuplicate(grid.getColumn(col));
            if (duplicate.isPresent()) {
                return Optional.of("Number " + duplicate.get() + " already exists in Column " + (col + 1) + ".");
            }
        }
        return Optional.empty();
    }

    private Optional<String> checkSubgrids(Grid grid) {
        for (int boxRow = 0; boxRow < Grid.SUBGRID_SIZE; boxRow++) {
            for (int boxCol = 0; boxCol < Grid.SUBGRID_SIZE; boxCol++) {
                Optional<Integer> duplicate = findDuplicate(grid.getSubgrid(boxRow, boxCol));
                if (duplicate.isPresent()) {
                    return Optional.of("Number " + duplicate.get() + " already exists in the same 3×3 subgrid.");
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Returns the first duplicate non-zero value found in the cell array, or empty if none.
     */
    private Optional<Integer> findDuplicate(Cell[] cells) {
        Set<Integer> seen = new HashSet<>();
        for (Cell cell : cells) {
            if (!cell.isEmpty()) {
                if (!seen.add(cell.getValue())) {
                    return Optional.of(cell.getValue());
                }
            }
        }
        return Optional.empty();
    }
}
