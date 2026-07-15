package com.blockblast.controller;

import com.blockblast.model.BlockShape;
import com.blockblast.model.Board;
import com.blockblast.view.GamePanel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

/**
 * Handles mouse input for drag-and-drop gameplay.
 * Picks up tray blocks on click, follows cursor during drag, snaps to grid on release.
 * Validates placement, places blocks, clears lines, manages tray refill.
 * Detects game over and shows game over dialog with score and play again button.
 */
public class DragAndDropHandler extends MouseAdapter {

    private BlockShape currentBlock;
    private int selectedTrayIndex = -1;
    private boolean dragging = false;
    private int dragMouseX;
    private int dragMouseY;
    private int dragOffsetX;
    private int dragOffsetY;

    private final Board board;
    private final GamePanel gamePanel;
    private final BlockShape[] trayBlocks;
    private final int[] trayBlockX;
    private final int[] trayBlockY;
    private static final int TRAY_SIZE = 3;

    public DragAndDropHandler(Board board, GamePanel gamePanel) {
        this.board = board;
        this.gamePanel = gamePanel;

        this.trayBlocks = new BlockShape[TRAY_SIZE];
        this.trayBlockX = new int[TRAY_SIZE];
        this.trayBlockY = new int[TRAY_SIZE];

        for (int i = 0; i < TRAY_SIZE; i++) {
            trayBlockX[i] = GamePanel.TRAY_START_X + i * GamePanel.TRAY_SLOT_SPACING;
            trayBlockY[i] = GamePanel.TRAY_Y + 10;
        }

        gamePanel.addMouseListener(this);
        gamePanel.addMouseMotionListener(this);

        generateNewBlocks();
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (dragging) return;

        int mouseX = e.getX();
        int mouseY = e.getY();

        if (mouseX >= GamePanel.RESET_BTN_X && mouseX <= GamePanel.RESET_BTN_X + GamePanel.RESET_BTN_WIDTH
                && mouseY >= GamePanel.RESET_BTN_Y && mouseY <= GamePanel.RESET_BTN_Y + GamePanel.RESET_BTN_HEIGHT) {
            board.reset();
            generateNewBlocks();
            gamePanel.repaint();
            return;
        }

        for (int i = 0; i < TRAY_SIZE; i++) {
            if (trayBlocks[i] == null) continue;

            int trayCellSize = GamePanel.CELL_SIZE / 2;
            int blockLeft = trayBlockX[i];
            int blockTop = trayBlockY[i];
            int blockRight = blockLeft + trayBlocks[i].getWidth() * trayCellSize;
            int blockBottom = blockTop + trayBlocks[i].getHeight() * trayCellSize;

            if (mouseX >= blockLeft && mouseX <= blockRight
                    && mouseY >= blockTop && mouseY <= blockBottom) {
                selectedTrayIndex = i;
                currentBlock = trayBlocks[i];
                dragOffsetX = mouseX - blockLeft;
                dragOffsetY = mouseY - blockTop;
                dragMouseX = mouseX;
                dragMouseY = mouseY;
                dragging = true;
                gamePanel.repaint();
                break;
            }
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (!dragging) return;
        dragMouseX = e.getX();
        dragMouseY = e.getY();
        gamePanel.repaint();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (!dragging) return;

        int releaseX = e.getX();
        int releaseY = e.getY();

        int anchorPixelX = releaseX - dragOffsetX;
        int anchorPixelY = releaseY - dragOffsetY;

        int snapCol = (anchorPixelX - GamePanel.GRID_OFFSET_X) / GamePanel.CELL_SIZE;
        int snapRow = (anchorPixelY - GamePanel.GRID_OFFSET_Y) / GamePanel.CELL_SIZE;

        boolean inBounds = snapRow >= 0 && snapRow < Board.ROWS
                        && snapCol >= 0 && snapCol < Board.COLS;

        boolean canPlace = false;
        if (inBounds) {
            canPlace = board.canPlace(currentBlock, snapRow, snapCol);
        }

        if (canPlace) {
            board.place(currentBlock, snapRow, snapCol);
            board.addScore(currentBlock.getCellCount() * 10);

            int rowsCleared = board.clearFullRows();
            int colsCleared = board.clearFullCols();
            board.addScore((rowsCleared + colsCleared) * 80);

            trayBlocks[selectedTrayIndex] = null;

            if (isTrayEmpty()) {
                generateNewBlocks();
            }

            if (isGameOver()) {
                gamePanel.repaint();
                Timer t = new Timer(800, ev -> showGameOverDialog());
                t.setRepeats(false);
                t.start();
            }
        }

        currentBlock = null;
        selectedTrayIndex = -1;
        dragging = false;
        dragMouseX = 0;
        dragMouseY = 0;
        dragOffsetX = 0;
        dragOffsetY = 0;

        gamePanel.repaint();
    }

    private boolean isTrayEmpty() {
        for (BlockShape block : trayBlocks) {
            if (block != null) return false;
        }
        return true;
    }

    /** Returns true if no tray block can be placed anywhere on the grid. */
    private boolean isGameOver() {
        for (BlockShape block : trayBlocks) {
            if (block == null) continue;
            for (int r = 0; r < Board.ROWS; r++) {
                for (int c = 0; c < Board.COLS; c++) {
                    if (board.canPlace(block, r, c)) return false;
                }
            }
        }
        return true;
    }

    /** Shows styled dialog with "YOU LOSE!" title, final score, and play again button. */
    private void showGameOverDialog() {
        Color bgColor = new Color(245, 230, 208);
        Color titleColor = new Color(80, 55, 30);
        Color scoreColor = new Color(140, 110, 75);
        Color btnColor = new Color(200, 50, 50);
        Color btnBorder = new Color(150, 30, 30);

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(gamePanel), "Game Over", true);
        dialog.setUndecorated(true);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(bgColor);
        content.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(120, 90, 55), 3),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)));

        JLabel title = new JLabel("YOU LOSE!");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(titleColor);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(title);

        content.add(Box.createVerticalStrut(15));

        JLabel score = new JLabel("Your score: " + board.getScore());
        score.setFont(new Font("SansSerif", Font.BOLD, 18));
        score.setForeground(scoreColor);
        score.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(score);

        content.add(Box.createVerticalStrut(25));

        JButton playAgainBtn = new JButton("PLAY AGAIN") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? btnBorder : btnColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), textX, textY);
            }
        };
        playAgainBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        playAgainBtn.setForeground(Color.WHITE);
        playAgainBtn.setBackground(btnColor);
        playAgainBtn.setOpaque(false);
        playAgainBtn.setBorderPainted(false);
        playAgainBtn.setContentAreaFilled(false);
        playAgainBtn.setFocusPainted(false);
        playAgainBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        playAgainBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        playAgainBtn.setPreferredSize(new Dimension(140, 38));
        playAgainBtn.setMaximumSize(new Dimension(140, 38));
        playAgainBtn.addActionListener(e -> {
            dialog.dispose();
            board.reset();
            generateNewBlocks();
            gamePanel.repaint();
        });
        content.add(playAgainBtn);

        dialog.setContentPane(content);
        dialog.pack();
        dialog.setLocationRelativeTo(gamePanel);
        dialog.setVisible(true);
    }

    /** Fills all tray slots with random shapes. */
    public void generateNewBlocks() {
        for (int i = 0; i < TRAY_SIZE; i++) {
            trayBlocks[i] = BlockShape.random();
        }
    }

    public boolean isDragging() { return dragging; }
    public BlockShape getCurrentBlock() { return currentBlock; }
    public int getSelectedTrayIndex() { return selectedTrayIndex; }
    public int getDragMouseX() { return dragMouseX; }
    public int getDragMouseY() { return dragMouseY; }
    public int getDragOffsetX() { return dragOffsetX; }
    public int getDragOffsetY() { return dragOffsetY; }
    public BlockShape[] getTrayBlocks() { return trayBlocks; }
}
