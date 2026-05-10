package com.u3;

import com.u3.service.*;
import com.u3.uts.GameSession;
import com.u3.uts.GridRenderer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Random;

/**
 * Application entry point.
 *
 * <p>Wires all components together and manages the play-again loop.
 * Keeps main() small by delegating all game logic to {@link GameSession}.
 */
public class AppMain {

    public static void main(String[] args) throws IOException {
        Random random = new Random();
        SudokuSolver solver = new SudokuSolver();
        PuzzleGenerator generator = new PuzzleGenerator(solver, random);
        GridValidator validator = new GridValidator();
        HintProvider hintProvider = new HintProvider(random);
        GameEngine engine = new GameEngine(validator, hintProvider);
        CommandParser parser = new CommandParser();
        GridRenderer renderer = new GridRenderer();

        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        System.out.println("Start Game");

        boolean startGame = true;
        while (startGame) {
            GameSession session = new GameSession(engine, generator, parser, renderer, reader, System.out);
            startGame = session.play();
        }

        System.out.println("End Game");
    }
}
