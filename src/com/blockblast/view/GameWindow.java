package com.blockblast.view;

import javax.swing.*;

/**
 * JFrame window that holds the GamePanel.
 * Sets title, size, close behavior, and centers on screen.
 */
public class GameWindow extends JFrame {

    private final GamePanel gamePanel;

    public GameWindow(GamePanel gamePanel) {
        this.gamePanel = gamePanel;

        setTitle("Block Blast");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(gamePanel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

}
