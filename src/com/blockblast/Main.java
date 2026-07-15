package com.blockblast;

import com.blockblast.controller.DragAndDropHandler;
import com.blockblast.model.Board;
import com.blockblast.view.GamePanel;
import com.blockblast.view.GameWindow;
import javax.swing.*;

/**
 * Entry point for the Block Blast game.
 * Creates Board, GamePanel, GameWindow, DragAndDropHandler and wires them together.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Board board = new Board();

            GamePanel gamePanel = new GamePanel();
            GameWindow gameWindow = new GameWindow(gamePanel);

            DragAndDropHandler dragHandler = new DragAndDropHandler(board, gamePanel);

            gamePanel.setBoard(board);
            gamePanel.setDragHandler(dragHandler);

            gamePanel.repaint();
        });
    }
}
