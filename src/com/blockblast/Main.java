package com.blockblast;

import com.blockblast.model.Board;
import com.blockblast.view.GamePanel;
import com.blockblast.view.GameWindow;
import com.blockblast.controller.DragAndDropHandler;

import javax.swing.*;

/**
 * Entry point for the Block Blast game application.
 *
 * Responsibilities:
 * - Creates and wires together the MVC components
 * - Ensures the GUI is created on the Event Dispatch Thread (EDT) for thread safety
 *
 * MVC Wiring:
 *   Main creates: Board (Model), GamePanel (View), DragAndDropHandler (Controller)
 *   Then connects them:
 *     - GamePanel reads from Board for rendering
 *     - DragAndDropHandler reads/writes Board for placement logic
 *     - DragAndDropHandler triggers GamePanel.repaint() for visual updates
 */
public class Main {

    /**
     * The main method — application entry point.
     * Uses SwingUtilities.invokeLater to ensure the GUI is created
     * on the Event Dispatch Thread, which is required for thread safety
     * in Swing applications.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        /* Schedule the GUI creation on the Event Dispatch Thread.
         * Swing is not thread-safe, so all GUI operations must happen
         * on this dedicated thread. invokeLater ensures this. */
        SwingUtilities.invokeLater(() -> {
            /* --- STEP 1: Create the Model layer.
             * The Board encapsulates the 8x8 grid state. */
            Board board = new Board();

            /* --- STEP 2: Create the View layer.
             * The GamePanel handles all rendering, and the GameWindow
             * wraps it in a JFrame for display. */
            GamePanel gamePanel = new GamePanel();
            GameWindow gameWindow = new GameWindow(gamePanel);

            /* --- STEP 3: Create the Controller layer.
             * The DragAndDropHandler manages mouse input and game logic.
             * It receives references to both the Model and View so it can
             * validate placement and trigger repaints. */
            DragAndDropHandler dragHandler = new DragAndDropHandler(board, gamePanel);

            /* --- STEP 4: Wire the View to the Model.
             * GamePanel needs to read the Board's grid state for rendering.
             * DragAndDropHandler is also passed so the panel can read drag state. */
            gamePanel.setBoard(board);
            gamePanel.setDragHandler(dragHandler);

            /* --- STEP 5: Trigger initial repaint.
             * This ensures the initial state (empty grid + tray blocks)
             * is rendered immediately when the window appears. */
            gamePanel.repaint();
        });
    }
}
