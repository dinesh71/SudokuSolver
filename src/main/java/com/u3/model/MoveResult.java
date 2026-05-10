package com.u3.model;


public class MoveResult {

    public enum Status {
        SUCCESS,
        INVALID_MOVE,
        HINT,
        CHECK_PASSED,
        CHECK_FAILED,
        GAME_COMPLETE,
        QUIT,
        UNKNOWN_COMMAND
    }

    private final Status status;
    private final String message;

    private MoveResult(Status status, String message) {
        this.status = status;
        this.message = message;
    }

    public static MoveResult success(String message) {
        return new MoveResult(Status.SUCCESS, message);
    }

    public static MoveResult invalidMove(String message) {
        return new MoveResult(Status.INVALID_MOVE, message);
    }

    public static MoveResult hint(String message) {
        return new MoveResult(Status.HINT, message);
    }

    public static MoveResult checkPassed() {
        return new MoveResult(Status.CHECK_PASSED, "No rule violations detected.");
    }

    public static MoveResult checkFailed(String message) {
        return new MoveResult(Status.CHECK_FAILED, message);
    }

    public static MoveResult gameComplete() {
        return new MoveResult(Status.GAME_COMPLETE, "You have successfully completed the Sudoku puzzle!");
    }

    public static MoveResult quit() {
        return new MoveResult(Status.QUIT, "Thanks for playing. Goodbye!");
    }

    public static MoveResult unknownCommand() {
        return new MoveResult(Status.UNKNOWN_COMMAND, "Unknown command. Try: A3 4, C5 clear, hint, check, or quit.");
    }

    public Status getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public boolean isGameOver() {
        return status == Status.GAME_COMPLETE || status == Status.QUIT;
    }
}
