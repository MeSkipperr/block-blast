package com.blockblast.controller;

import com.blockblast.model.BlockShape;
import com.blockblast.model.Board;
import com.blockblast.view.GamePanel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Controller class handling all mouse input for drag-and-drop gameplay.
 * Extends MouseAdapter to receive mousePressed, mouseReleased, and mouseDragged events.
 *
 * State Machine:
 *   IDLE → (mousePressed on tray block) → DRAGGING
 *   DRAGGING → (mouseReleased) → evaluate drop → IDLE
 *
 * This class bridges the View (GamePanel) and Model (Board):
 * - Reads mouse positions from the View
 * - Validates placement against the Model
 * - Modifies the Model (places blocks on the board)
 * - Triggers View repaints to show updated state
 */
public class DragAndDropHandler extends MouseAdapter {

    /* ============================================================
     * STATE FIELDS
     * These track the current state of the drag interaction.
     * ============================================================ */

    /** The block currently being dragged by the player. Null if not dragging. */
    private BlockShape currentBlock;

    /** Index of the block in the tray that was picked up (-1 if none). */
    private int selectedTrayIndex = -1;

    /** Whether a drag operation is currently in progress. */
    private boolean dragging = false;

    /** Current mouse X position in panel pixel coordinates during drag. */
    private int dragMouseX;

    /** Current mouse Y position in panel pixel coordinates during drag. */
    private int dragMouseY;

    /** Horizontal offset from the mouse cursor to the block's anchor (top-left).
     *  This prevents the block from "jumping" to a new position when picked up. */
    private int dragOffsetX;

    /** Vertical offset from the mouse cursor to the block's anchor (top-left). */
    private int dragOffsetY;

    /* ============================================================
     * DEPENDENCY REFERENCES
     * These connect the controller to the model and view layers.
     * ============================================================ */

    /** Reference to the game board model for placement validation. */
    private final Board board;

    /** Reference to the game panel for triggering repaints. */
    private final GamePanel gamePanel;

    /** Array of block shapes available in the tray (max 3). */
    private final BlockShape[] trayBlocks;

    /** Pixel X positions of each tray block slot. */
    private final int[] trayBlockX;

    /** Pixel Y positions of each tray block slot. */
    private final int[] trayBlockY;

    /** Number of tray block slots. */
    private static final int TRAY_SIZE = 3;

    /* ============================================================
     * CONSTRUCTOR
     * ============================================================ */

    /**
     * Constructs the DragAndDropHandler with references to the model and view.
     * Initializes the tray block arrays and assigns pixel positions.
     *
     * @param board     the Board model to validate and place blocks on
     * @param gamePanel the GamePanel to attach listeners to and trigger repaints on
     */
    public DragAndDropHandler(Board board, GamePanel gamePanel) {
        /* Store references to model and view layers. */
        this.board = board;
        this.gamePanel = gamePanel;

        /* Initialize the tray block arrays (3 slots). */
        this.trayBlocks = new BlockShape[TRAY_SIZE];
        this.trayBlockX = new int[TRAY_SIZE];
        this.trayBlockY = new int[TRAY_SIZE];

        /* Calculate tray block positions based on panel layout constants.
         * Each slot is evenly spaced horizontally in the tray area. */
        for (int i = 0; i < TRAY_SIZE; i++) {
            /* X position: evenly spaced from left, centered in the window. */
            trayBlockX[i] = GamePanel.TRAY_START_X + i * GamePanel.TRAY_SLOT_SPACING;
            /* Y position: all tray blocks sit at the same Y in the tray area. */
            trayBlockY[i] = GamePanel.TRAY_Y + 10;
        }

        /* Attach this handler as the mouse listener to the game panel.
         * This routes all mouse events from the panel to this controller. */
        gamePanel.addMouseListener(this);
        gamePanel.addMouseMotionListener(this);

        /* Generate the initial set of tray blocks. */
        generateNewBlocks();
    }

    /* ============================================================
     * MOUSE EVENT HANDLERS
     * These are called by Swing when mouse events occur on the panel.
     * ============================================================ */

    /**
     * Called when a mouse button is pressed on the game panel.
     * Checks if the click landed on a tray block and picks it up for dragging.
     *
     * @param e the MouseEvent containing the click position
     */
    @Override
    public void mousePressed(MouseEvent e) {
        /* Don't pick up a new block if we're already dragging one. */
        if (dragging) return;

        /* Get the mouse click position in panel pixel coordinates. */
        int mouseX = e.getX();
        int mouseY = e.getY();

        /* Check each tray block to see if the click landed on it. */
        for (int i = 0; i < TRAY_SIZE; i++) {
            /* Skip empty tray slots. */
            if (trayBlocks[i] == null) continue;

            /* Calculate the bounding box of this tray block in pixel coordinates.
             * The block extends from its slot position to cover all its cells. */
            int blockLeft = trayBlockX[i];
            int blockTop = trayBlockY[i];
            int blockRight = blockLeft + trayBlocks[i].getWidth() * GamePanel.CELL_SIZE;
            int blockBottom = blockTop + trayBlocks[i].getHeight() * GamePanel.CELL_SIZE;

            /* Check if the mouse click is within this block's bounding box. */
            if (mouseX >= blockLeft && mouseX <= blockRight
                    && mouseY >= blockTop && mouseY <= blockBottom) {

                /* === PICK UP THIS BLOCK === */

                /* Store which tray block was selected. */
                selectedTrayIndex = i;

                /* Store a reference to the block shape being dragged. */
                currentBlock = trayBlocks[i];

                /* Calculate the offset from the mouse cursor to the block's
                 * anchor point (top-left corner). This offset is subtracted
                 * from the mouse position during drag to keep the block
                 * positioned relative to where the user clicked, preventing
                 * the block from snapping its top-left to the cursor. */
                dragOffsetX = mouseX - blockLeft;
                dragOffsetY = mouseY - blockTop;

                /* Initialize the drag mouse position to the current click. */
                dragMouseX = mouseX;
                dragMouseY = mouseY;

                /* Mark that we are now in the dragging state. */
                dragging = true;

                /* Trigger a repaint so the view updates to show the block
                 * at the cursor instead of in the tray. */
                gamePanel.repaint();

                /* Only pick up one block per click — break out of the loop. */
                break;
            }
        }
    }

    /**
     * Called continuously while the mouse is moved with a button held down.
     * Updates the drag position and triggers a repaint to follow the cursor.
     *
     * @param e the MouseEvent containing the current mouse position
     */
    @Override
    public void mouseDragged(MouseEvent e) {
        /* Only process if we are actively dragging a block. */
        if (!dragging) return;

        /* Update the stored mouse position to the current cursor location. */
        dragMouseX = e.getX();
        dragMouseY = e.getY();

        /* Trigger a repaint to redraw the block at the new cursor position.
         * This is called on every mouse movement during drag, which is why
         * we use double buffering in GamePanel to prevent flicker. */
        gamePanel.repaint();
    }

    /**
     * Called when a mouse button is released on the game panel.
     * Evaluates whether the dragged block can be placed at the release position,
     * and either places it on the board or returns it to the tray.
     *
     * @param e the MouseEvent containing the release position
     */
    @Override
    public void mouseReleased(MouseEvent e) {
        /* Only process if we were dragging a block. */
        if (!dragging) return;

        /* Get the release position in panel pixel coordinates. */
        int releaseX = e.getX();
        int releaseY = e.getY();

        /* === SNAP-TO-GRID CALCULATION ===
         * Convert the block's anchor pixel position to grid coordinates.
         * The anchor position is the block's top-left corner, which is
         * calculated from the mouse release position minus the offset
         * that was stored when the block was picked up. */
        int anchorPixelX = releaseX - dragOffsetX;
        int anchorPixelY = releaseY - dragOffsetY;

        /* Convert pixel coordinates to grid row/col.
         * Subtract the grid's pixel offset to get position relative to the grid,
         * then divide by cell size. Integer division truncates (floors) for positive values. */
        int snapCol = (anchorPixelX - GamePanel.GRID_OFFSET_X) / GamePanel.CELL_SIZE;
        int snapRow = (anchorPixelY - GamePanel.GRID_OFFSET_Y) / GamePanel.CELL_SIZE;

        /* === PLACEMENT VALIDATION ===
         * Check if the snapped grid position is:
         * 1. Within the grid bounds (row 0-7, col 0-7)
         * 2. A valid placement (no overlapping occupied cells) */
        boolean inBounds = snapRow >= 0 && snapRow < Board.ROWS
                        && snapCol >= 0 && snapCol < Board.COLS;

        boolean canPlace = false;
        if (inBounds) {
            /* Ask the Board model if the block can be placed here. */
            canPlace = board.canPlace(currentBlock, snapRow, snapCol);
        }

        /* === EXECUTE PLACEMENT OR RETURN === */
        if (canPlace) {
            /* Valid placement: commit the block to the board. */
            board.place(currentBlock, snapRow, snapCol);

            /* Clear any full rows and columns. */
            board.clearFullRows();
            board.clearFullCols();

            /* Remove the block from the tray (set to null). */
            trayBlocks[selectedTrayIndex] = null;

            /* Check if all tray blocks have been used. */
            if (isTrayEmpty()) {
                /* Generate a fresh set of 3 random blocks. */
                generateNewBlocks();
            }
        }
        /* If placement was invalid, the block stays in the tray
         * (it was never removed — we just don't clear trayBlocks[i]).
         * The tray position is preserved from before the drag. */

        /* === CLEAN UP DRAG STATE === */
        /* Reset all drag-related fields to prepare for the next interaction. */
        currentBlock = null;
        selectedTrayIndex = -1;
        dragging = false;
        dragMouseX = 0;
        dragMouseY = 0;
        dragOffsetX = 0;
        dragOffsetY = 0;

        /* Trigger a final repaint to show the updated board and tray state. */
        gamePanel.repaint();
    }

    /* ============================================================
     * TRAY MANAGEMENT
     * Methods for managing the available block tray.
     * ============================================================ */

    /**
     * Checks if all tray block slots are empty (null).
     *
     * @return true if every slot in the tray is empty
     */
    private boolean isTrayEmpty() {
        /* Check each slot — if any is non-null, the tray is not empty. */
        for (BlockShape block : trayBlocks) {
            if (block != null) {
                return false;
            }
        }
        return true;
    }

    /**
     * Generates a new set of random block shapes for the tray.
     * Fills all empty tray slots with randomly selected shapes.
     *
     * Called at game start and whenever all 3 tray blocks have been placed.
     */
    public void generateNewBlocks() {
        /* Iterate through each tray slot. */
        for (int i = 0; i < TRAY_SIZE; i++) {
            /* Generate a new random shape for this slot.
             * BlockShape.random() selects from the predefined shape pool. */
            trayBlocks[i] = BlockShape.random();
        }
    }

    /* ============================================================
     * GETTERS
     * Used by the View layer (GamePanel) to read controller state
     * for rendering the drag preview and tray.
     * ============================================================ */

    /**
     * Returns whether a drag operation is currently in progress.
     *
     * @return true if the player is currently dragging a block
     */
    public boolean isDragging() {
        return dragging;
    }

    /**
     * Returns the block currently being dragged.
     *
     * @return the BlockShape being dragged, or null if not dragging
     */
    public BlockShape getCurrentBlock() {
        return currentBlock;
    }

    /**
     * Returns the index of the tray block that was picked up.
     *
     * @return the tray block index (0-2), or -1 if not dragging
     */
    public int getSelectedTrayIndex() {
        return selectedTrayIndex;
    }

    /**
     * Returns the current mouse X position during a drag operation.
     *
     * @return mouse X in panel pixel coordinates
     */
    public int getDragMouseX() {
        return dragMouseX;
    }

    /**
     * Returns the current mouse Y position during a drag operation.
     *
     * @return mouse Y in panel pixel coordinates
     */
    public int getDragMouseY() {
        return dragMouseY;
    }

    /**
     * Returns the horizontal offset from the mouse cursor to the block's anchor.
     *
     * @return drag offset X in pixels
     */
    public int getDragOffsetX() {
        return dragOffsetX;
    }

    /**
     * Returns the vertical offset from the mouse cursor to the block's anchor.
     *
     * @return drag offset Y in pixels
     */
    public int getDragOffsetY() {
        return dragOffsetY;
    }

    /**
     * Returns the array of block shapes currently in the tray.
     * Used by GamePanel to render the tray blocks.
     *
     * @return array of BlockShape references (may contain nulls for empty slots)
     */
    public BlockShape[] getTrayBlocks() {
        return trayBlocks;
    }

    /**
     * Returns the pixel X-coordinate of a tray block slot.
     *
     * @param index the tray slot index (0-2)
     * @return the pixel X-coordinate of that slot's left edge
     */
    public int getTrayBlockX(int index) {
        return trayBlockX[index];
    }

    /**
     * Returns the pixel Y-coordinate of a tray block slot.
     *
     * @param index the tray slot index (0-2)
     * @return the pixel Y-coordinate of that slot's top edge
     */
    public int getTrayBlockY(int index) {
        return trayBlockY[index];
    }
}
