package com.blockblast.model;

import java.awt.Color;
import java.util.Arrays;
import java.util.List;

/**
 * Represents the game board as an 8x8 grid of boolean cells.
 * This is the core data structure of the game model.
 *
 * Encapsulation: the internal grid is private and only accessible
 * through controlled methods (isOccupied, canPlace, place).
 * This prevents external code from corrupting the board state.
 */
public class Board {

    /** Number of rows in the grid (fixed at 8 for Block Blast). */
    public static final int ROWS = 8;

    /** Number of columns in the grid (fixed at 8 for Block Blast). */
    public static final int COLS = 8;

    /**
     * The 2D grid storing occupied state of each cell.
     * true = cell is occupied by a placed block
     * false = cell is empty and available
     *
     * Access modifier is private to enforce encapsulation.
     * All external access goes through isOccupied() or getCell().
     */
    private final boolean[][] grid;

    /** Stores the color of each occupied cell. null = empty cell. */
    private final Color[][] cellColors;

    /** Current player score. */
    private int score;

    /**
     * Constructs a new Board with all cells empty (false).
     * The grid dimensions are fixed at ROWS x COLS (8x8).
     */
    public Board() {
        /* Initialize the 2D array with ROWS rows and COLS columns.
         * Java boolean arrays default to false, so all cells start empty. */
        this.grid = new boolean[ROWS][COLS];
        this.cellColors = new Color[ROWS][COLS];
        this.score = 0;
    }

    /**
     * Checks if a specific cell on the grid is occupied.
     * Includes bounds checking to prevent array index errors.
     *
     * @param row the row index (0-based, 0 to ROWS-1)
     * @param col the column index (0-based, 0 to COLS-1)
     * @return true if the cell is occupied or out of bounds (treating
     *         out-of-bounds as "occupied" to prevent invalid placement),
     *         false if the cell is empty and in bounds
     */
    public boolean isOccupied(int row, int col) {
        /* Bounds check: if the coordinates are outside the grid,
         * treat them as occupied to prevent placing blocks outside the board. */
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return true; // Out of bounds = effectively occupied
        }
        /* Return the actual occupancy state of the cell. */
        return grid[row][col];
    }

    /**
     * Checks if a block shape can be placed at the specified anchor position.
     * The anchor is the top-left corner of the shape's pattern.
     *
     * This method validates two conditions for every filled cell in the shape:
     * 1. The cell must be within the grid bounds (not out of the 8x8 area)
     * 2. The cell must not already be occupied by another block
     *
     * @param shape    the BlockShape to check placement for
     * @param anchorRow the grid row of the shape's top-left corner
     * @param anchorCol the grid column of the shape's top-left corner
     * @return true if the shape can be placed at this position without overlap
     */
    public boolean canPlace(BlockShape shape, int anchorRow, int anchorCol) {
        /* Get the list of relative cell offsets from the shape's pattern.
         * Each offset is {rowOffset, colOffset} relative to the anchor. */
        List<int[]> cells = shape.getCellOffsets();

        /* Check every filled cell in the shape. */
        for (int[] cell : cells) {
            /* cell[0] = row offset within the shape pattern
             * cell[1] = col offset within the shape pattern */
            int row = anchorRow + cell[0]; // Absolute grid row
            int col = anchorCol + cell[1]; // Absolute grid column

            /* If any cell is out of bounds or already occupied,
             * the entire placement is invalid. */
            if (isOccupied(row, col)) {
                return false;
            }
        }
        /* All cells are in bounds and empty — placement is valid. */
        return true;
    }

    /**
     * Places a block shape onto the grid at the specified anchor position.
     * This method marks all cells occupied by the shape as true in the grid.
     *
     * IMPORTANT: This method assumes canPlace() was already called and returned true.
     * Calling this without validation may result in overlapping blocks.
     *
     * @param shape     the BlockShape to place on the grid
     * @param anchorRow the grid row of the shape's top-left corner
     * @param anchorCol the grid column of the shape's top-left corner
     */
    public void place(BlockShape shape, int anchorRow, int anchorCol) {
        /* Get the list of relative cell offsets from the shape's pattern. */
        List<int[]> cells = shape.getCellOffsets();

        /* Mark each cell occupied by this shape as true in the grid. */
        for (int[] cell : cells) {
            int row = anchorRow + cell[0]; // Absolute grid row
            int col = anchorCol + cell[1]; // Absolute grid column

            /* Safety check: only mark cells that are within bounds.
             * This is a defensive measure in case canPlace wasn't called. */
            if (row >= 0 && row < ROWS && col >= 0 && col < COLS) {
                grid[row][col] = true;
                cellColors[row][col] = shape.getColor();
            }
        }
    }

    /**
     * Returns a direct reference to the internal grid array.
     * Used by the View layer for rendering.
     *
     * NOTE: This breaks encapsulation slightly for rendering efficiency.
     * In a production system, we'd use an iterator or copy instead.
     * For this minimalist clone, direct access is acceptable.
     *
     * @return the 8x8 boolean grid array
     */
    public boolean[][] getGrid() {
        return grid;
    }

    /**
     * Returns the color of an occupied cell.
     *
     * @param row grid row index
     * @param col grid column index
     * @return the Color of the cell, or null if empty
     */
    public Color getCellColor(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) return null;
        return cellColors[row][col];
    }

    /**
     * Checks if the board is completely full (no empty cells remain).
     * Used to detect game-over condition.
     *
     * @return true if every cell on the board is occupied
     */
    public boolean isFull() {
        /* Iterate through every cell in the grid. */
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                /* If any cell is empty, the board is not full. */
                if (!grid[r][c]) {
                    return false;
                }
            }
        }
        /* All cells are occupied — board is full. */
        return true;
    }

    /**
     * Resets the board to its initial empty state.
     * All cells are set to false (unoccupied).
     */
    public void reset() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                grid[r][c] = false;
                cellColors[r][c] = null;
            }
        }
        score = 0;
    }

    /**
     * Returns the current player score.
     *
     * @return the score
     */
    public int getScore() {
        return score;
    }

    /**
     * Adds points to the player score.
     *
     * @param points the number of points to add
     */
    public void addScore(int points) {
        score += points;
    }

    /**
     * Returns a count of all occupied cells on the board.
     * Useful for scoring or statistics display.
     *
     * @return the number of cells that are currently occupied
     */
    public int getOccupiedCount() {
        int count = 0;
        /* Sum all true values in the grid. */
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c]) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Checks and clears all full rows (all 8 cells occupied).
     * Only clears the full row cells — does NOT shift other rows.
     *
     * @return the number of rows that were cleared
     */
    public int clearFullRows() {
        int cleared = 0;
        for (int r = 0; r < ROWS; r++) {
            boolean full = true;
            for (int c = 0; c < COLS; c++) {
                if (!grid[r][c]) {
                    full = false;
                    break;
                }
            }
            if (full) {
                cleared++;
                Arrays.fill(grid[r], false);
                Arrays.fill(cellColors[r], null);
            }
        }
        return cleared;
    }

    /**
     * Checks and clears all full columns (all 8 cells occupied).
     * Only clears the full column cells — does NOT shift other columns.
     *
     * @return the number of columns that were cleared
     */
    public int clearFullCols() {
        int cleared = 0;
        for (int c = 0; c < COLS; c++) {
            boolean full = true;
            for (int r = 0; r < ROWS; r++) {
                if (!grid[r][c]) {
                    full = false;
                    break;
                }
            }
            if (full) {
                cleared++;
                for (int r = 0; r < ROWS; r++) {
                    grid[r][c] = false;
                    cellColors[r][c] = null;
                }
            }
        }
        return cleared;
    }
}
