package com.blockblast.view;

import com.blockblast.model.BlockShape;
import com.blockblast.model.Board;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import javax.swing.*;

/**
 * Main rendering panel for the Block Blast game.
 * Puzzle-themed design with warm colors and rounded cells.
 */
public class GamePanel extends JPanel {

    /* ============================================================
     * LAYOUT CONSTANTS
     * ============================================================ */

    /** Width and height of a single grid cell in pixels. */
    public static final int CELL_SIZE = 50;

    /** Horizontal margin from the left edge of the panel to the grid. */
    public static final int GRID_OFFSET_X = 40;

    /** Vertical margin from the top edge of the panel to the grid. */
    public static final int GRID_OFFSET_Y = 70;

    /** Total pixel width of the grid area. */
    public static final int GRID_WIDTH = Board.COLS * CELL_SIZE;

    /** Total pixel height of the grid area. */
    public static final int GRID_HEIGHT = Board.ROWS * CELL_SIZE;

    /** Y-coordinate where the tray area begins. */
    public static final int TRAY_Y = GRID_OFFSET_Y + GRID_HEIGHT + 30;

    /** Height of the tray area. */
    public static final int TRAY_HEIGHT = 120;

    /** Total window width. */
    public static final int WINDOW_WIDTH = GRID_OFFSET_X * 2 + GRID_WIDTH;

    /** Total window height. */
    public static final int WINDOW_HEIGHT = TRAY_Y + TRAY_HEIGHT + 40;

    /** Spacing between tray block slots. */
    public static final int TRAY_SLOT_SPACING = 130;

    /** X-offset for the first tray block slot. */
    public static final int TRAY_START_X = 70;

    /** Corner radius for rounded cells. */
    private static final int CORNER_RADIUS = 8;

    /* ============================================================
     * PUZZLE THEME COLOR PALETTE
     * Warm, inviting colors like a physical puzzle board.
     * ============================================================ */

    /** Panel background: warm cream like a puzzle board. */
    private static final Color COLOR_BACKGROUND = new Color(245, 230, 208);

    /** Grid area background: slightly darker warm tone. */
    private static final Color COLOR_GRID_BG = new Color(225, 205, 175);

    /** Empty cell color: light warm puzzle piece slot. */
    private static final Color COLOR_EMPTY_CELL = new Color(210, 190, 160);

    /** Cell border color: medium brown like puzzle piece edges. */
    private static final Color COLOR_CELL_BORDER = new Color(170, 140, 100);

    /** Grid outer border: darker brown frame. */
    private static final Color COLOR_GRID_BORDER = new Color(120, 90, 55);

    /** Ghost preview color: warm green for valid placement. */
    private static final Color COLOR_GHOST_VALID = new Color(100, 180, 100, 140);

    /** Ghost preview color: warm red for invalid placement. */
    private static final Color COLOR_GHOST_INVALID = new Color(200, 80, 80, 140);

    /** Tray area background: warm light tone. */
    private static final Color COLOR_TRAY_BACKGROUND = new Color(235, 218, 195);

    /** Tray border: subtle brown line. */
    private static final Color COLOR_TRAY_BORDER = new Color(180, 155, 120);

    /** Title text color: dark brown. */
    private static final Color COLOR_TITLE = new Color(80, 55, 30);

    /** Subtitle text color: medium brown. */
    private static final Color COLOR_SUBTITLE = new Color(140, 110, 75);

    /* ============================================================
     * STATE REFERENCES
     * ============================================================ */

    /** Reference to the game board model. */
    private Board board;

    /** Reference to the drag handler. */
    private com.blockblast.controller.DragAndDropHandler dragHandler;

    /**
     * Constructs the GamePanel with puzzle theme styling.
     */
    public GamePanel() {
        setDoubleBuffered(true);
        setOpaque(true);
        setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
    }

    /** Sets the board model reference. */
    public void setBoard(Board board) {
        this.board = board;
    }

    /** Sets the drag handler reference. */
    public void setDragHandler(com.blockblast.controller.DragAndDropHandler dragHandler) {
        this.dragHandler = dragHandler;
    }

    /**
     * Main rendering method — draws the puzzle-themed game board.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        /* 1. Background */
        g2d.setColor(COLOR_BACKGROUND);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        /* 2. Title */
        drawTitle(g2d);

        /* 3. Grid background panel */
        drawGridBackground(g2d);

        /* 4. Empty cells */
        drawEmptyCells(g2d);

        /* 5. Occupied cells */
        drawOccupiedCells(g2d);

        /* 6. Grid outer border */
        drawGridBorder(g2d);

        /* 7. Tray area */
        drawTrayArea(g2d);

        /* 8. Tray blocks */
        drawTrayBlocks(g2d);

        /* 9. Drag preview */
        if (dragHandler != null && dragHandler.isDragging()) {
            drawDragPreview(g2d);
        }
    }

    /**
     * Draws the game title and subtitle at the top.
     */
    private void drawTitle(Graphics2D g2d) {
        int leftMargin = GRID_OFFSET_X;
        int rightMargin = getWidth() - GRID_OFFSET_X;

        /* Title — left aligned */
        g2d.setColor(COLOR_TITLE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 28));
        g2d.drawString("BLOCK BLAST", leftMargin, 32);

        /* Score — right aligned */
        g2d.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2d.drawString("Score: 0", rightMargin - g2d.getFontMetrics().stringWidth("Score: 0"), 32);

        /* Subtitle — center aligned */
        g2d.setColor(COLOR_SUBTITLE);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        String subtitle = "drag blocks to fill rows & columns";
        FontMetrics fm = g2d.getFontMetrics();
        int subX = (getWidth() - fm.stringWidth(subtitle)) / 2;
        g2d.drawString(subtitle, leftMargin , 50);
    }

    /**
     * Draws the grid background panel with rounded corners and shadow effect.
     */
    private void drawGridBackground(Graphics2D g2d) {
        int padding = 8;
        int x = GRID_OFFSET_X - padding;
        int y = GRID_OFFSET_Y - padding;
        int w = GRID_WIDTH + padding * 2;
        int h = GRID_HEIGHT + padding * 2;
        int r = 12;

        /* Shadow */
        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.fill(new RoundRectangle2D.Float(x + 3, y + 3, w, h, r, r));

        /* Main background */
        g2d.setColor(COLOR_GRID_BG);
        g2d.fill(new RoundRectangle2D.Float(x, y, w, h, r, r));

        /* Border */
        g2d.setColor(COLOR_GRID_BORDER);
        g2d.setStroke(new BasicStroke(2.5f));
        g2d.draw(new RoundRectangle2D.Float(x, y, w, h, r, r));
        g2d.setStroke(new BasicStroke(1f));
    }

    /**
     * Draws empty cell slots with rounded corners.
     */
    private void drawEmptyCells(Graphics2D g2d) {
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                int x = GRID_OFFSET_X + c * CELL_SIZE;
                int y = GRID_OFFSET_Y + r * CELL_SIZE;
                int inset = 3;

                /* Cell background */
                g2d.setColor(COLOR_EMPTY_CELL);
                g2d.fill(new RoundRectangle2D.Float(
                    x + inset, y + inset,
                    CELL_SIZE - inset * 2, CELL_SIZE - inset * 2,
                    CORNER_RADIUS, CORNER_RADIUS));

                /* Cell border */
                g2d.setColor(COLOR_CELL_BORDER);
                g2d.setStroke(new BasicStroke(1.2f));
                g2d.draw(new RoundRectangle2D.Float(
                    x + inset, y + inset,
                    CELL_SIZE - inset * 2, CELL_SIZE - inset * 2,
                    CORNER_RADIUS, CORNER_RADIUS));
                g2d.setStroke(new BasicStroke(1f));
            }
        }
    }

    /**
     * Draws occupied cells with their stored color and rounded corners.
     */
    private void drawOccupiedCells(Graphics2D g2d) {
        boolean[][] grid = board.getGrid();

        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                if (grid[r][c]) {
                    java.awt.Color cellColor = board.getCellColor(r, c);
                    Color color = cellColor != null ? cellColor : COLOR_GRID_BORDER;

                    int x = GRID_OFFSET_X + c * CELL_SIZE;
                    int y = GRID_OFFSET_Y + r * CELL_SIZE;
                    int inset = 3;

                    /* Darker shade for depth */
                    g2d.setColor(color.darker());
                    g2d.fill(new RoundRectangle2D.Float(
                        x + inset + 1, y + inset + 1,
                        CELL_SIZE - inset * 2, CELL_SIZE - inset * 2,
                        CORNER_RADIUS, CORNER_RADIUS));

                    /* Main cell */
                    g2d.setColor(color);
                    g2d.fill(new RoundRectangle2D.Float(
                        x + inset, y + inset,
                        CELL_SIZE - inset * 2, CELL_SIZE - inset * 2 - 2,
                        CORNER_RADIUS, CORNER_RADIUS));
                }
            }
        }
    }

    /**
     * Draws the grid outer border.
     */
    private void drawGridBorder(Graphics2D g2d) {
        /* Not needed — grid background handles it */
    }

    /**
     * Draws the tray area background with rounded corners.
     */
    private void drawTrayArea(Graphics2D g2d) {
        int padding = 8;
        int x = GRID_OFFSET_X - padding;
        int y = TRAY_Y - padding;
        int w = GRID_WIDTH + padding * 2;
        int h = TRAY_HEIGHT + padding * 2;
        int r = 12;

        /* Shadow */
        g2d.setColor(new Color(0, 0, 0, 20));
        g2d.fill(new RoundRectangle2D.Float(x + 2, y + 2, w, h, r, r));

        /* Background */
        g2d.setColor(COLOR_TRAY_BACKGROUND);
        g2d.fill(new RoundRectangle2D.Float(x, y, w, h, r, r));

        /* Border */
        g2d.setColor(COLOR_TRAY_BORDER);
        g2d.setStroke(new BasicStroke(2f));
        g2d.draw(new RoundRectangle2D.Float(x, y, w, h, r, r));
        g2d.setStroke(new BasicStroke(1f));
    }

    /**
     * Draws tray blocks at 0.5x size.
     */
    private void drawTrayBlocks(Graphics2D g2d) {
        if (dragHandler == null) return;

        BlockShape[] trayBlocks = dragHandler.getTrayBlocks();

        for (int i = 0; i < trayBlocks.length; i++) {
            if (trayBlocks[i] == null) continue;
            if (dragHandler.isDragging() && dragHandler.getSelectedTrayIndex() == i) {
                continue;
            }

            int slotX = TRAY_START_X + i * TRAY_SLOT_SPACING;
            int slotY = TRAY_Y + 10;

            drawShapeAt(g2d, trayBlocks[i], slotX, slotY, CELL_SIZE / 2);
        }
    }

    /**
     * Draws the ghost preview and dragged block.
     */
    private void drawDragPreview(Graphics2D g2d) {
        BlockShape block = dragHandler.getCurrentBlock();
        if (block == null) return;

        int mouseX = dragHandler.getDragMouseX();
        int mouseY = dragHandler.getDragMouseY();
        int offsetX = dragHandler.getDragOffsetX();
        int offsetY = dragHandler.getDragOffsetY();

        int blockPixelX = mouseX - offsetX;
        int blockPixelY = mouseY - offsetY;

        int snapCol = (blockPixelX - GRID_OFFSET_X) / CELL_SIZE;
        int snapRow = (blockPixelY - GRID_OFFSET_Y) / CELL_SIZE;

        boolean inBounds = snapRow >= 0 && snapRow < Board.ROWS
                        && snapCol >= 0 && snapCol < Board.COLS;

        boolean canPlace = inBounds && board.canPlace(block, snapRow, snapCol);

        /* Ghost preview */
        if (inBounds) {
            int ghostX = GRID_OFFSET_X + snapCol * CELL_SIZE;
            int ghostY = GRID_OFFSET_Y + snapRow * CELL_SIZE;

            if (canPlace) {
                g2d.setColor(COLOR_GHOST_VALID);
            } else {
                g2d.setColor(COLOR_GHOST_INVALID);
            }

            List<int[]> cells = block.getCellOffsets();
            for (int[] cell : cells) {
                int cellX = ghostX + cell[1] * CELL_SIZE;
                int cellY = ghostY + cell[0] * CELL_SIZE;
                int inset = 3;
                g2d.fill(new RoundRectangle2D.Float(
                    cellX + inset, cellY + inset,
                    CELL_SIZE - inset * 2, CELL_SIZE - inset * 2,
                    CORNER_RADIUS, CORNER_RADIUS));
            }
        }

        /* Dragged block at full size */
        drawShapeAt(g2d, block, blockPixelX, blockPixelY, CELL_SIZE);
    }

    /**
     * Draws a block shape with rounded cells.
     */
    private void drawShapeAt(Graphics2D g2d, BlockShape shape,
                              int pixelX, int pixelY, int cellSize) {
        g2d.setColor(shape.getColor());

        List<int[]> cells = shape.getCellOffsets();

        for (int[] cell : cells) {
            int cellX = pixelX + cell[1] * cellSize;
            int cellY = pixelY + cell[0] * cellSize;
            int inset = 2;
            int r = Math.min(CORNER_RADIUS, cellSize / 4);

            /* Shadow */
            g2d.setColor(shape.getColor().darker());
            g2d.fill(new RoundRectangle2D.Float(
                cellX + inset + 1, cellY + inset + 1,
                cellSize - inset * 2, cellSize - inset * 2,
                r, r));

            /* Main cell */
            g2d.setColor(shape.getColor());
            g2d.fill(new RoundRectangle2D.Float(
                cellX + inset, cellY + inset,
                cellSize - inset * 2, cellSize - inset * 2 - 1,
                r, r));

            /* Highlight on top edge */
            g2d.setColor(shape.getColor().brighter());
            g2d.fill(new RoundRectangle2D.Float(
                cellX + inset + 2, cellY + inset,
                cellSize - inset * 2 - 4, 3,
                r, r));
        }
    }

    /* ============================================================
     * COORDINATE CONVERSION UTILITIES
     * ============================================================ */

    public static int pixelToGridCol(int pixelX) {
        int col = (pixelX - GRID_OFFSET_X) / CELL_SIZE;
        if (col < 0 || col >= Board.COLS) return -1;
        return col;
    }

    public static int pixelToGridRow(int pixelY) {
        int row = (pixelY - GRID_OFFSET_Y) / CELL_SIZE;
        if (row < 0 || row >= Board.ROWS) return -1;
        return row;
    }

    public static int gridColToPixel(int col) {
        return GRID_OFFSET_X + col * CELL_SIZE;
    }

    public static int gridRowToPixel(int row) {
        return GRID_OFFSET_Y + row * CELL_SIZE;
    }
}
