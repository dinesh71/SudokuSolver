package com.u3.uts;

import com.u3.model.MoveResult;
import com.u3.service.CommandParser;
import com.u3.service.GameEngine;
import com.u3.service.PuzzleGenerator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;


public class GameSession {

    private static final String PROMPT =
            "\nEnter command (e.g., A3 4, C5 clear, hint, check, quit):";

    private final GameEngine engine;
    private final PuzzleGenerator generator;
    private final CommandParser parser;
    private final GridRenderer renderer;
    private final BufferedReader reader;
    private final PrintStream out;

    public GameSession(
            GameEngine engine,
            PuzzleGenerator generator,
            CommandParser parser,
            GridRenderer renderer,
            BufferedReader reader,
            PrintStream out) {
        this.engine = engine;
        this.generator = generator;
        this.parser = parser;
        this.renderer = renderer;
        this.reader = reader;
        this.out = out;
    }


    public boolean play() throws IOException {
        PuzzleGenerator.PuzzleData puzzleData = generator.generate();
        engine.loadPuzzle(puzzleData);

        out.print(renderer.render(engine.getGrid()));

        while (true) {
            out.println(PROMPT);
            String input = reader.readLine();
            if (input == null) {
                return false;
            }

            CommandParser.Command command = parser.parse(input);
            MoveResult result = engine.process(command);

            out.println(result.getMessage());

            if (result.getStatus() == MoveResult.Status.QUIT) {
                return false;
            }

            if (result.getStatus() == MoveResult.Status.GAME_COMPLETE) {
                out.print(renderer.render(engine.getGrid()));
                out.println("\nPress Enter to play again, or type 'quit' to exit.");
                String again = reader.readLine();
                return again == null || !again.trim().equalsIgnoreCase("quit");
            }

            boolean showGrid = result.getStatus() == MoveResult.Status.SUCCESS
                    || result.getStatus() == MoveResult.Status.HINT
                    || result.getStatus() == MoveResult.Status.INVALID_MOVE;

            if (showGrid) {
                out.println("\nCurrent grid:");
                out.print(renderer.render(engine.getGrid()));
            }
        }
    }
}
