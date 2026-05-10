package com.u3.service;

import com.u3.model.Cell;
import com.u3.model.Grid;
import com.u3.model.MoveResult;
import com.u3.model.Position;
import com.u3.service.CommandParser.Command;
import com.u3.service.PuzzleGenerator.PuzzleData;

import java.util.Optional;


public class GameEngine {

    private Grid grid;
    private int[][] solution;

    private final GridValidator validator;
    private final HintProvider hintProvider;

    public GameEngine(GridValidator validator, HintProvider hintProvider) {
        this.validator = validator;
        this.hintProvider = hintProvider;
    }


    public void loadPuzzle(PuzzleData puzzleData) {
        this.grid = puzzleData.getPuzzle();
        this.solution = puzzleData.getSolution();
    }

    public Grid getGrid() {
        return grid;
    }


    public MoveResult process(Command command) {
        switch (command.getType()) {
            case PLACE:
                return handlePlace(command.getPosition().orElseThrow(), command.getValue());
            case CLEAR:
                return handleClear(command.getPosition().orElseThrow());
            case HINT:
                return handleHint();
            case CHECK:
                return handleCheck();
            case QUIT:
                return MoveResult.quit();
            default:
                return MoveResult.unknownCommand();
        }
    }


    private MoveResult handlePlace(Position position, int value) {
        Cell cell = grid.getCell(position);

        if (cell.isPreFilled()) {
            return MoveResult.invalidMove("Invalid move. " + position + " is pre-filled.");
        }

        cell.setValue(value);

        if (grid.isFullyFilled()) {
            Optional<String> violation = validator.validate(grid);
            if (violation.isPresent()) {
                return MoveResult.success("Move accepted.");
            }
            return MoveResult.gameComplete();
        }

        return MoveResult.success("Move accepted.");
    }

    private MoveResult handleClear(Position position) {
        Cell cell = grid.getCell(position);

        if (cell.isPreFilled()) {
            return MoveResult.invalidMove("Invalid move. " + position + " is pre-filled.");
        }

        cell.setValue(Cell.EMPTY);
        return MoveResult.success("Cell " + position + " cleared.");
    }

    private MoveResult handleHint() {
        Optional<Position> revealed = hintProvider.provideHint(grid, solution);
        if (revealed.isEmpty()) {
            return MoveResult.invalidMove("No empty cells left — try 'check' to validate your solution.");
        }
        Position pos = revealed.get();
        int value = grid.getCell(pos).getValue();
        String message = "Hint: Cell " + pos + " = " + value;

        if (grid.isFullyFilled()) {
            Optional<String> violation = validator.validate(grid);
            if (violation.isEmpty()) {
                return MoveResult.gameComplete();
            }
        }

        return MoveResult.hint(message);
    }

    private MoveResult handleCheck() {
        Optional<String> violation = validator.validate(grid);
        return violation.map(MoveResult::checkFailed).orElseGet(MoveResult::checkPassed);
    }
}
