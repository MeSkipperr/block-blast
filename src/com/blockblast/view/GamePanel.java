package com.blockblast.view;

import com.blockblast.model.BlockShape;
import com.blockblast.model.Board;
import java.awt.*;
import java.util.List;
import javax.swing.*;

/**
 * Main rendering panel for the Block Blast game.
 * Extends JPanel and overrides paintComponent to draw:
 * - The 8x8 game grid (lines and cells)
 * - Placed blocks on the board
 * - Available blocks in the tray area
 * - The currently dragged block following the cursor
 * - A ghost preview showing valid placement position
 *
 * This class is purely a VIEW: it reads state from the Board model
 * and drag state from the DragAndDropHandler, but does not modify them.
 */
public class GamePanel extends JPanel {

    /* ============================================================
     * LAYOUT CONSTANTS
     * These define the pixel dimensions and positions of all UI elements.
     * Everything is calculated from these base values.
     * ============================================================ */

    /** Width and height of a single grid cell in pixels. */
    public static final int CELL_SIZE = 50;

    /** Horizontal margin from the left edge of the panel to the grid. */
    public static final int GRID_OFFSET_X = 40;

    /** Vertical margin from the top edge of the panel to the grid. */
    public static final int GRID_OFFSET_Y = 40;

    /** Total pixel width of the grid area (8 cells * 50px = 400px). */
    public static final int GRID_WIDTH = Board.COLS * CELL_SIZE;

    /** Total pixel height of the grid area (8 cells * 50px = 400px). */
    public static final int GRID_HEIGHT = Board.ROWS * CELL_SIZE;

    /** Y-coordinate where the tray area begins (below the grid with padding). */
    public static final int TRAY_Y = GRID_OFFSET_Y + GRID_HEIGHT + 30;

    /** Height of the tray area reserved for displaying available blocks. */
    public static final int TRAY_HEIGHT = 120;

    /** Total window width including margins. */
    public static final int WINDOW_WIDTH = GRID_OFFSET_X * 2 + GRID_WIDTH;

    /** Total window height including grid, tray, and margins. */
    public static final int WINDOW_HEIGHT = TRAY_Y + TRAY_HEIGHT + 40;

    /** Spacing between tray block slots in pixels. */
    public static final int TRAY_SLOT_SPACING = 130;

    /** X-offset for the first tray block slot. */
    public static final int TRAY_START_X = 70;

    /* ============================================================
     * GRAYSCALE COLOR PALETTE
     * Strict black-and-white/grayscale theme as per requirements.
     * ============================================================ */

    /** Background color: pure white. */
    private static final Color COLOR_BACKGROUND = Color.WHITE;

    /** Grid line color: light gray for subtle grid visibility. */
    private static final Color COLOR_GRID_LINES = new Color(200, 200, 200);

    /** Empty cell background: white (matches panel background). */
    private static final Color COLOR_EMPTY_CELL = Color.WHITE;

    /** Occupied cell color: pure black for maximum contrast. */
    private static final Color COLOR_OCCUPIED_CELL = Color.BLACK;

    /** Block pieces in the tray: dark gray. */
    private static final Color COLOR_TRAY_BLOCK = new Color(50, 50, 50);

    /** Block being dragged: medium-dark gray to distinguish from placed blocks. */
    private static final Color COLOR_DRAG_BLOCK = new Color(80, 80, 80);

    /** Ghost preview color: semi-transparent light gray for valid placement preview. */
    private static final Color COLOR_GHOST_VALID = new Color(150, 150, 150, 128);

    /** Ghost preview color: for invalid placement (not shown in this version). */
    private static final Color COLOR_GHOST_INVALID = new Color(200, 80, 80, 128);

    /** Tray area background: very light gray to visually separate from grid. */
    private static final Color COLOR_TRAY_BACKGROUND = new Color(245, 245, 245);

    /** Grid cell border color: slightly darker than grid lines. */
    private static final Color COLOR_CELL_BORDER = new Color(220, 220, 220);

    /* ============================================================
     * STATE REFERENCES
     * The panel reads from these to know what to render.
     * It does NOT own or modify this state — that's the model's job.
     * ============================================================ */

    /** Reference to the game board model for reading grid state. */
    private Board board;

    /** Reference to the drag handler for reading drag state. */
    private com.blockblast.controller.DragAndDropHandler dragHandler;

    /**
     * Constructs the GamePanel and sets up rendering properties.
     * The panel uses a null layout and is opaque for custom painting.
     */
    public GamePanel() {
        /* Enable double buffering to prevent flickering during repaints. */
        setDoubleBuffered(true);
        /* Set the panel to be opaque so paintComponent clears the background. */
        setOpaque(true);
        /* Set preferred size based on our layout constants. */
        setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
    }

    /**
     * Sets the board model reference for this panel to render.
     * Called once during initialization by Main.
     *
     * @param board the Board instance to read grid state from
     */
    public void setBoard(Board board) {
        this.board = board;
    }

    /**
     * Sets the drag handler reference for this panel to read drag state.
     * Called once during initialization by Main.
     *
     * @param dragHandler the DragAndDropHandler to read mouse/drag state from
     */
    public void setDragHandler(com.blockblast.controller.DragAndDropHandler dragHandler) {
        this.dragHandler = dragHandler;
    }

    /**
     * Custom painting method called by Swing whenever the panel needs repainting.
     * This is the heart of the View layer — it translates model state into pixels.
     *
     * Rendering order (back to front):
     * 1. White background fill
     * 2. Tray area background
     * 3. Grid cell borders (individual cell rectangles)
     * 4. Occupied cells (filled black)
     * 5. Grid lines (thin gray lines over the cells)
     * 6. Tray blocks (dark gray shapes at bottom)
     * 7. Drag preview / ghost (if currently dragging a block)
     *
     * @param g the Graphics context to draw on
     */
    @Override
    protected void paintComponent(Graphics g) {
        /* Call super first to handle basic panel clearing (fills with background color). */
        super.paintComponent(g);

        /* Cast to Graphics2D for access to advanced rendering features
         * like anti-aliasing and alpha compositing. */
        Graphics2D g2d = (Graphics2D) g;

        /* Enable anti-aliasing for smoother edges on shapes. */
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

        /* --- STEP 1: Fill the entire panel background with white. */
        g2d.setColor(COLOR_BACKGROUND);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        /* --- STEP 2: Draw the tray area background (light gray strip). */
        g2d.setColor(COLOR_TRAY_BACKGROUND);
        g2d.fillRect(GRID_OFFSET_X, TRAY_Y, GRID_WIDTH, TRAY_HEIGHT);

        /* --- STEP 3: Draw individual cell borders (subtle cell outlines). */
        drawCellBorders(g2d);

        /* --- STEP 4: Draw occupied cells as filled black squares. */
        drawOccupiedCells(g2d);

        /* --- STEP 5: Draw grid lines over the cells. */
        drawGridLines(g2d);

        /* --- STEP 6: Draw the blocks sitting in the tray. */
        drawTrayBlocks(g2d);

        /* --- STEP 7: If dragging, draw the ghost preview and/or dragged block. */
        if (dragHandler != null && dragHandler.isDragging()) {
            drawDragPreview(g2d);
        }
    }

    /**
     * Draws subtle borders around each grid cell to make the grid structure visible.
     * Each cell is drawn as a thin rectangle outline.
     *
     * @param g2d the Graphics2D context to draw on
     */
    private void drawCellBorders(Graphics2D g2d) {
        g2d.setColor(COLOR_CELL_BORDER);
        /* Iterate through every cell in the 8x8 grid. */
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                /* Calculate the pixel coordinates of this cell's top-left corner. */
                int x = GRID_OFFSET_X + c * CELL_SIZE;
                int y = GRID_OFFSET_Y + r * CELL_SIZE;
                /* Draw a 1-pixel border rectangle for this cell. */
                g2d.drawRect(x, y, CELL_SIZE, CELL_SIZE);
            }
        }
    }

    /**
     * Draws occupied cells as filled black rectangles.
     * Each occupied cell from the Board model is rendered as a solid black square
     * with a small inset (margin) to create visual separation between adjacent blocks.
     *
     * @param g2d the Graphics2D context to draw on
     */
    private void drawOccupiedCells(Graphics2D g2d) {
        /* Set the fill color to black for occupied cells. */
        g2d.setColor(COLOR_OCCUPIED_CELL);

        /* Read the grid state from the board model. */
        boolean[][] grid = board.getGrid();

        /* Iterate through every cell in the 8x8 grid. */
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                /* Only draw if this cell is occupied. */
                if (grid[r][c]) {
                    /* Calculate pixel position of this cell's top-left corner. */
                    int x = GRID_OFFSET_X + c * CELL_SIZE;
                    int y = GRID_OFFSET_Y + r * CELL_SIZE;

                    /* Draw filled rectangle with a 2px inset (margin) on each side.
                     * This creates a 1-pixel gap between adjacent blocks for clarity.
                     * The inset ensures blocks don't visually merge into one blob. */
                    int inset = 2;
                    g2d.fillRect(x + inset, y + inset,
                                  CELL_SIZE - inset * 2, CELL_SIZE - inset * 2);
                }
            }
        }
    }

    /**
     * Draws the grid lines as thin gray lines over the grid area.
     * Creates the visual structure of the 8x8 grid.
     *
     * @param g2d the Graphics2D context to draw on
     */
    private void drawGridLines(Graphics2D g2d) {
        /* Set the line color to light gray. */
        g2d.setColor(COLOR_GRID_LINES);

        /* Draw horizontal lines (ROWS + 1 lines total). */
        for (int r = 0; r <= Board.ROWS; r++) {
            int y = GRID_OFFSET_Y + r * CELL_SIZE;
            g2d.drawLine(GRID_OFFSET_X, y,
                        GRID_OFFSET_X + GRID_WIDTH, y);
        }

        /* Draw vertical lines (COLS + 1 lines total). */
        for (int c = 0; c <= Board.COLS; c++) {
            int x = GRID_OFFSET_X + c * CELL_SIZE;
            g2d.drawLine(x, GRID_OFFSET_Y,
                        x, GRID_OFFSET_Y + GRID_HEIGHT);
        }
    }

    /**
     * Draws the available block shapes in the tray area below the grid.
     * Each block is rendered at its assigned tray slot position.
     *
     * @param g2d the Graphics2D context to draw on
     */
    private void drawTrayBlocks(Graphics2D g2d) {
        /* Don't draw if drag handler isn't set up yet. */
        if (dragHandler == null) return;

        /* Get the array of tray block shapes. */
        BlockShape[] trayBlocks = dragHandler.getTrayBlocks();

        /* Iterate through all tray block slots. */
        for (int i = 0; i < trayBlocks.length; i++) {
            /* Skip empty slots (null shapes). */
            if (trayBlocks[i] == null) continue;

            /* If this block is currently being dragged, don't draw it
             * in the tray — it will be drawn at the cursor position instead. */
            if (dragHandler.isDragging() && dragHandler.getSelectedTrayIndex() == i) {
                continue;
            }

            /* Calculate the tray slot pixel position. */
            int slotX = TRAY_START_X + i * TRAY_SLOT_SPACING;
            int slotY = TRAY_Y + 10;

            /* Draw the block shape at this tray slot position. */
            drawShapeAt(g2d, trayBlocks[i], slotX, slotY, COLOR_TRAY_BLOCK);
        }
    }

    /**
     * Draws the drag preview: the ghost/preview of where the block will land,
     * and the block itself following the cursor.
     *
     * The ghost shows a translucent preview at the snapped grid position,
     * helping the player see exactly where the block will be placed.
     *
     * @param g2d the Graphics2D context to draw on
     */
    private void drawDragPreview(Graphics2D g2d) {
        /* Get the block currently being dragged. */
        BlockShape block = dragHandler.getCurrentBlock();
        if (block == null) return;

        /* Get the current mouse position in panel coordinates. */
        int mouseX = dragHandler.getDragMouseX();
        int mouseY = dragHandler.getDragMouseY();

        /* Get the offset from the mouse to the block's anchor (top-left).
         * This ensures the block doesn't "jump" when picked up. */
        int offsetX = dragHandler.getDragOffsetX();
        int offsetY = dragHandler.getDragOffsetY();

        /* Calculate the block's current pixel position (follows cursor). */
        int blockPixelX = mouseX - offsetX;
        int blockPixelY = mouseY - offsetY;

        /* Calculate the snapped grid position (anchor coordinates).
         * Convert pixel position to grid row/col by subtracting the grid offset
         * and dividing by cell size. Integer division effectively floors the result. */
        int snapCol = (blockPixelX - GRID_OFFSET_X) / CELL_SIZE;
        int snapRow = (blockPixelY - GRID_OFFSET_Y) / CELL_SIZE;

        /* Check if the snapped position is within the valid grid bounds. */
        boolean inBounds = snapRow >= 0 && snapRow < Board.ROWS
                        && snapCol >= 0 && snapCol < Board.COLS;

        /* Check if the placement is valid at the snapped position. */
        boolean canPlace = inBounds && board.canPlace(block, snapRow, snapCol);

        /* --- Draw the ghost preview at the snapped grid position. */
        if (inBounds) {
            /* Calculate the pixel position of the snapped grid cell. */
            int ghostX = GRID_OFFSET_X + snapCol * CELL_SIZE;
            int ghostY = GRID_OFFSET_Y + snapRow * CELL_SIZE;

            /* Choose ghost color based on whether placement is valid. */
            if (canPlace) {
                g2d.setColor(COLOR_GHOST_VALID);
            } else {
                g2d.setColor(COLOR_GHOST_INVALID);
            }

            /* Draw the ghost: a translucent preview of the block's cells
             * at the snapped grid position. */
            List<int[]> cells = block.getCellOffsets();
            for (int[] cell : cells) {
                int cellX = ghostX + cell[1] * CELL_SIZE;
                int cellY = ghostY + cell[0] * CELL_SIZE;
                int inset = 2;
                g2d.fillRect(cellX + inset, cellY + inset,
                              CELL_SIZE - inset * 2, CELL_SIZE - inset * 2);
            }
        }

        /* --- Draw the block itself at the cursor position (solid color). */
        drawShapeAt(g2d, block, blockPixelX, blockPixelY, COLOR_DRAG_BLOCK);
    }

    /**
     * Draws a block shape at a specific pixel position on the panel.
     * Used for both tray blocks and the dragged block.
     *
     * The shape is drawn cell by cell, with each filled cell rendered as
     * a filled rectangle with a small inset for visual clarity.
     *
     * @param g2d    the Graphics2D context to draw on
     * @param shape  the BlockShape to draw
     * @param pixelX the pixel X-coordinate of the shape's top-left corner
     * @param pixelY the pixel Y-coordinate of the shape's top-left corner
     * @param color  the color to draw the shape in
     */
    private void drawShapeAt(Graphics2D g2d, BlockShape shape,
                              int pixelX, int pixelY, Color color) {
        /* Set the drawing color. */
        g2d.setColor(color);

        /* Get the list of filled cell offsets from the shape. */
        List<int[]> cells = shape.getCellOffsets();

        /* Draw each filled cell as a filled rectangle. */
        for (int[] cell : cells) {
            /* Calculate the pixel position of this cell within the shape.
             * cell[0] = row offset, cell[1] = col offset within the pattern. */
            int cellX = pixelX + cell[1] * CELL_SIZE;
            int cellY = pixelY + cell[0] * CELL_SIZE;

            /* Draw with a 2px inset to create visual separation between cells. */
            int inset = 2;
            g2d.fillRect(cellX + inset, cellY + inset,
                          CELL_SIZE - inset * 2, CELL_SIZE - inset * 2);
        }
    }

    /**
     * Converts a pixel X-coordinate to a grid column index.
     * Used by the controller to map mouse positions to grid positions.
     *
     * @param pixelX the pixel X-coordinate in panel space
     * @return the grid column index (0-based), or -1 if out of grid bounds
     */
    public static int pixelToGridCol(int pixelX) {
        /* Subtract the grid's left offset to get position relative to the grid,
         * then divide by cell size to get the column index. */
        int col = (pixelX - GRID_OFFSET_X) / CELL_SIZE;
        /* Validate that the result is within the grid bounds. */
        if (col < 0 || col >= Board.COLS) return -1;
        return col;
    }

    /**
     * Converts a pixel Y-coordinate to a grid row index.
     * Used by the controller to map mouse positions to grid positions.
     *
     * @param pixelY the pixel Y-coordinate in panel space
     * @return the grid row index (0-based), or -1 if out of grid bounds
     */
    public static int pixelToGridRow(int pixelY) {
        /* Subtract the grid's top offset to get position relative to the grid,
         * then divide by cell size to get the row index. */
        int row = (pixelY - GRID_OFFSET_Y) / CELL_SIZE;
        /* Validate that the result is within the grid bounds. */
        if (row < 0 || row >= Board.ROWS) return -1;
        return row;
    }

    /**
     * Converts a grid column index to the pixel X-coordinate of that column's left edge.
     *
     * @param col the grid column index (0-based)
     * @return the pixel X-coordinate of the column's left edge
     */
    public static int gridColToPixel(int col) {
        return GRID_OFFSET_X + col * CELL_SIZE;
    }

    /**
     * Converts a grid row index to the pixel Y-coordinate of that row's top edge.
     *
     * @param row the grid row index (0-based)
     * @return the pixel Y-coordinate of the row's top edge
     */
    public static int gridRowToPixel(int row) {
        return GRID_OFFSET_Y + row * CELL_SIZE;
    }
}
