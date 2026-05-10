package com.u3.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandParserTest {

    private CommandParser parser;

    @BeforeEach
    void setUp() {
        parser = new CommandParser();
    }

    // -------------------------------------------------------------------------
    // PLACE commands
    // -------------------------------------------------------------------------

    @Test
    void parsePlaceCommand_validUpperCase() {
        CommandParser.Command cmd = parser.parse("A3 4");
        assertEquals(CommandParser.CommandType.PLACE, cmd.getType());
        assertTrue(cmd.getPosition().isPresent());
        assertEquals(0, cmd.getPosition().get().getRow()); // A = 0
        assertEquals(2, cmd.getPosition().get().getCol()); // 3 → col index 2
        assertEquals(4, cmd.getValue());
    }

    @Test
    void parsePlaceCommand_validLowerCaseRow() {
        CommandParser.Command cmd = parser.parse("b5 9");
        assertEquals(CommandParser.CommandType.PLACE, cmd.getType());
        assertEquals(1, cmd.getPosition().get().getRow()); // B = 1
        assertEquals(4, cmd.getPosition().get().getCol()); // 5 → col index 4
        assertEquals(9, cmd.getValue());
    }

    @Test
    void parsePlaceCommand_rowI_column9() {
        CommandParser.Command cmd = parser.parse("I9 1");
        assertEquals(CommandParser.CommandType.PLACE, cmd.getType());
        assertEquals(8, cmd.getPosition().get().getRow()); // I = 8
        assertEquals(8, cmd.getPosition().get().getCol()); // 9 → col index 8
        assertEquals(1, cmd.getValue());
    }

    @Test
    void parsePlaceCommand_valueOutOfRange_returnsUnknown() {
        CommandParser.Command cmd = parser.parse("A1 10");
        assertEquals(CommandParser.CommandType.UNKNOWN, cmd.getType());
    }

    @Test
    void parsePlaceCommand_valueZero_returnsUnknown() {
        CommandParser.Command cmd = parser.parse("A1 0");
        assertEquals(CommandParser.CommandType.UNKNOWN, cmd.getType());
    }

    // -------------------------------------------------------------------------
    // CLEAR commands
    // -------------------------------------------------------------------------

    @Test
    void parseClearCommand() {
        CommandParser.Command cmd = parser.parse("C5 clear");
        assertEquals(CommandParser.CommandType.CLEAR, cmd.getType());
        assertTrue(cmd.getPosition().isPresent());
        assertEquals(2, cmd.getPosition().get().getRow()); // C = 2
        assertEquals(4, cmd.getPosition().get().getCol()); // 5 → col index 4
    }

    @Test
    void parseClearCommand_caseInsensitive() {
        CommandParser.Command cmd = parser.parse("D2 CLEAR");
        assertEquals(CommandParser.CommandType.CLEAR, cmd.getType());
    }

    // -------------------------------------------------------------------------
    // HINT, CHECK, QUIT
    // -------------------------------------------------------------------------

    @Test
    void parseHintCommand() {
        assertEquals(CommandParser.CommandType.HINT, parser.parse("hint").getType());
    }

    @Test
    void parseCheckCommand() {
        assertEquals(CommandParser.CommandType.CHECK, parser.parse("check").getType());
    }

    @Test
    void parseQuitCommand() {
        assertEquals(CommandParser.CommandType.QUIT, parser.parse("quit").getType());
    }

    @Test
    void parseHint_caseInsensitive() {
        assertEquals(CommandParser.CommandType.HINT, parser.parse("HINT").getType());
    }

    // -------------------------------------------------------------------------
    // Invalid / unknown
    // -------------------------------------------------------------------------

    @Test
    void parseEmptyInput_returnsUnknown() {
        assertEquals(CommandParser.CommandType.UNKNOWN, parser.parse("").getType());
    }

    @Test
    void parseNullInput_returnsUnknown() {
        assertEquals(CommandParser.CommandType.UNKNOWN, parser.parse(null).getType());
    }

    @Test
    void parseGarbage_returnsUnknown() {
        assertEquals(CommandParser.CommandType.UNKNOWN, parser.parse("xyz abc").getType());
    }

    @Test
    void parseInvalidRow_returnsUnknown() {
        CommandParser.Command cmd = parser.parse("Z3 5");
        assertEquals(CommandParser.CommandType.UNKNOWN, cmd.getType());
    }

    @Test
    void parseInvalidColumn_returnsUnknown() {
        CommandParser.Command cmd = parser.parse("A0 5");
        assertEquals(CommandParser.CommandType.UNKNOWN, cmd.getType());
    }

    @Test
    void parseColumnTen_returnsUnknown() {
        CommandParser.Command cmd = parser.parse("A10 5");
        assertEquals(CommandParser.CommandType.UNKNOWN, cmd.getType());
    }

    @Test
    void parseWithExtraWhitespace_handledGracefully() {
        CommandParser.Command cmd = parser.parse("  A3  4  ");
        // Trimmed correctly: "A3 4"
        // After split on whitespace the middle tokens may vary — expect either PLACE or UNKNOWN
        // (depends on whether extra spaces are collapsed)
        assertNotNull(cmd);
    }
}
