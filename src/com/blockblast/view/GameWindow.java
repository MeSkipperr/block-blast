package com.blockblast.view;

import javax.swing.*;

/**
 * Top-level JFrame window for the Block Blast game.
 * This is the outermost container that holds the GamePanel.
 *
 * Responsibilities:
 * - Configures the window (title, size, close behavior)
 * - Adds the GamePanel as the content pane
 * - Makes the window visible
 *
 * This class is a thin wrapper — all rendering logic lives in GamePanel.
 */
public class GameWindow extends JFrame {

    /** The main game panel that handles all rendering. */
    private final GamePanel gamePanel;

    /**
     * Constructs and displays the game window.
     * Configures the JFrame properties and adds the GamePanel.
     *
     * @param gamePanel the GamePanel instance to display in this window
     */
    public GameWindow(GamePanel gamePanel) {
        /* Store reference to the game panel for potential future use. */
        this.gamePanel = gamePanel;

        /* Set the window title displayed in the title bar. */
        setTitle("Block Blast");

        /* Configure the window to exit the application when closed. */
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        /* Prevent manual resizing to maintain consistent layout.
         * The pixel-perfect rendering assumes fixed dimensions. */
        setResizable(false);

        /* Add the game panel to the window's content pane.
         * The panel's preferred size determines the window size. */
        add(gamePanel);

        /* Pack the window to fit the panel's preferred size.
         * This automatically sets the window dimensions to match GamePanel. */
        pack();

        /* Center the window on the screen for a polished first impression. */
        setLocationRelativeTo(null);

        /* Make the window visible to the user. */
        setVisible(true);
    }

    /**
     * Returns the GamePanel managed by this window.
     * Useful for external code that needs to reference the panel.
     *
     * @return the GamePanel instance
     */
    public GamePanel getGamePanel() {
        return gamePanel;
    }
}
