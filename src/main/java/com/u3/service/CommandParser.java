package com.u3.service;

import com.u3.model.Position;

import java.util.Optional;


public class CommandParser {

    public enum CommandType {
        PLACE, CLEAR, HINT, CHECK, QUIT, UNKNOWN
    }

    public static class Command {

        private final CommandType type;
        private final Position position;  // nullable for non-cell commands
        private final int value;          // 0 unless type == PLACE

        private Command(CommandType type, Position position, int value) {
            this.type = type;
            this.position = position;
            this.value = value;
        }

        public static Command place(Position position, int value) {
            return new Command(CommandType.PLACE, position, value);
        }

        public static Command clear(Position position) {
            return new Command(CommandType.CLEAR, position, 0);
        }

        public static Command hint() {
            return new Command(CommandType.HINT, null, 0);
        }

        public static Command check() {
            return new Command(CommandType.CHECK, null, 0);
        }

        public static Command quit() {
            return new Command(CommandType.QUIT, null, 0);
        }

        public static Command unknown() {
            return new Command(CommandType.UNKNOWN, null, 0);
        }

        public CommandType getType() { return type; }
        public Optional<Position> getPosition() { return Optional.ofNullable(position); }
        public int getValue() { return value; }
    }


    public Command parse(String input) {
        if (input == null) return Command.unknown();

        String trimmed = input.trim();
        String lower = trimmed.toLowerCase();

        switch (lower) {
            case "hint":  return Command.hint();
            case "check": return Command.check();
            case "quit":  return Command.quit();
        }

        String[] parts = trimmed.split("\\s+");
        if (parts.length == 2) {
            Optional<Position> position = parsePosition(parts[0]);
            if (position.isEmpty()) return Command.unknown();

            String action = parts[1].toLowerCase();
            if (action.equals("clear")) {
                return Command.clear(position.get());
            }

            Optional<Integer> value = parseDigit(parts[1]);
            if (value.isPresent()) {
                return Command.place(position.get(), value.get());
            }
        }

        return Command.unknown();
    }


    private Optional<Position> parsePosition(String token) {
        if (token == null || token.length() < 2) return Optional.empty();

        char rowChar = Character.toUpperCase(token.charAt(0));
        if (rowChar < 'A' || rowChar > 'I') return Optional.empty();

        int row = rowChar - 'A';

        try {
            int col = Integer.parseInt(token.substring(1)) - 1;
            if (col < 0 || col > 8) return Optional.empty();
            return Optional.of(new Position(row, col));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private Optional<Integer> parseDigit(String token) {
        try {
            int value = Integer.parseInt(token);
            return (value >= 1 && value <= 9) ? Optional.of(value) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
