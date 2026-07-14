package com.blockblast.model;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents a single block piece defined by a 2D boolean pattern.
 * Each 'true' cell in the pattern is a filled block cell.
 * Shapes are stored as static templates and can be randomly selected.
 */
public class BlockShape {

    /** The 2D boolean grid defining which cells in this shape are filled. */
    private final boolean[][] pattern;

    /** The number of rows in the pattern. */
    private final int height;

    /** The number of columns in the pattern. */
    private final int width;

    /** The color of this shape. */
    private final Color color;

    /** Random instance for selecting random shapes from the pool. */
    private static final Random RANDOM = new Random();

    /* ============================================================
     * STATIC SHAPE DEFINITIONS
     * Each shape is a compact boolean[][] template.
     * true = filled cell, false = empty cell.
     * ============================================================ */

    /** Single 1x1 block. */
    private static final boolean[][] SHAPE_SINGLE = {
        {true}
    };

    /** Horizontal 2-block: 1 row x 2 columns. */
    private static final boolean[][] SHAPE_H2 = {
        {true, true}
    };

    /** Vertical 2-block: 2 rows x 1 column. */
    private static final boolean[][] SHAPE_V2 = {
        {true},
        {true}
    };

    /** Horizontal 3-block: 1 row x 3 columns. */
    private static final boolean[][] SHAPE_H3 = {
        {true, true, true}
    };

    /** Vertical 3-block: 3 rows x 1 column. */
    private static final boolean[][] SHAPE_V3 = {
        {true},
        {true},
        {true}
    };

    /** L-shape: 2x2 with top-right missing. */
    private static final boolean[][] SHAPE_L = {
        {true, false},
        {true, true}
    };

    /** Reverse L-shape: 2x2 with top-left missing. */
    private static final boolean[][] SHAPE_L_REV = {
        {false, true},
        {true, true}
    };

    /** Square shape: 2x2 block. */
    private static final boolean[][] SHAPE_SQUARE = {
        {true, true},
        {true, true}
    };

    /** T-shape: 2 rows, 3 columns with center top missing. */
    private static final boolean[][] SHAPE_T = {
        {false, true, false},
        {true, true, true}
    };

    /**
     * Array of all available shape templates.
     * A random shape is selected from this pool when generating tray blocks.
     */
    private static final boolean[][][] SHAPE_POOL = {
        SHAPE_SINGLE,
        SHAPE_H2,
        SHAPE_V2,
        SHAPE_H3,
        SHAPE_V3,
        SHAPE_L,
        SHAPE_L_REV,
        SHAPE_SQUARE,
        SHAPE_T
    };

    /** Color assigned to each shape type (same order as SHAPE_POOL). */
    private static final Color[] SHAPE_COLORS = {
        new Color(160, 32, 240),   // SHAPE_SINGLE — purple
        new Color(0, 100, 255),    // SHAPE_H2 — blue
        new Color(0, 180, 80),     // SHAPE_V2 — green
        new Color(255, 140, 0),    // SHAPE_H3 — orange
        new Color(180, 0, 180),    // SHAPE_V3 — purple-pink
        new Color(200, 0, 0),      // SHAPE_L — red
        new Color(200, 0, 0),      // SHAPE_L_REV — red
        new Color(100, 100, 100),  // SHAPE_SQUARE — gray
        new Color(0, 150, 150)     // SHAPE_T — teal
    };

    /**
     * Constructs a BlockShape from a given pattern array.
     * The pattern is deep-copied to prevent external mutation.
     *
     * @param pattern the 2D boolean array defining filled cells
     */
    public BlockShape(boolean[][] pattern, Color color) {
        this.color = color;
        this.height = pattern.length;
        this.width = pattern[0].length;
        this.pattern = new boolean[height][width];
        for (int r = 0; r < height; r++) {
            System.arraycopy(pattern[r], 0, this.pattern[r], 0, width);
        }
    }

    /**
     * Returns the pattern of this shape.
     * Returns a defensive copy to protect internal state.
     *
     * @return a new 2D boolean array copy of the pattern
     */
    public boolean[][] getPattern() {
        /* Defensive copy: caller gets their own array,
         * cannot modify our internal pattern. */
        boolean[][] copy = new boolean[height][width];
        for (int r = 0; r < height; r++) {
            System.arraycopy(pattern[r], 0, copy[r], 0, width);
        }
        return copy;
    }

    /**
     * Returns the width (number of columns) of this shape.
     *
     * @return width in cells
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the height (number of rows) of this shape.
     *
     * @return height in cells
     */
    public int getHeight() {
        return height;
    }

    /**
     * Returns the color of this shape.
     *
     * @return the Color assigned to this shape
     */
    public Color getColor() {
        return color;
    }

    /**
     * Checks if a specific cell within the pattern is filled.
     *
     * @param row the row index within the pattern (0-based)
     * @param col the column index within the pattern (0-based)
     * @return true if the cell at (row, col) is filled, false otherwise or if out of bounds
     */
    public boolean isFilled(int row, int col) {
        /* Bounds check before accessing the array to prevent
         * ArrayIndexOutOfBoundsException. */
        if (row < 0 || row >= height || col < 0 || col >= width) {
            return false;
        }
        return pattern[row][col];
    }

    /**
     * Returns a list of (row, col) offset pairs for all filled cells in this shape.
     * These offsets are relative to the shape's anchor point (top-left corner).
     *
     * Used by Board.canPlace() and Board.place() to iterate over the cells
     * that this shape occupies when positioned at an anchor on the grid.
     *
     * @return List of int arrays, where each int[2] is {rowOffset, colOffset}
     */
    public List<int[]> getCellOffsets() {
        List<int[]> offsets = new ArrayList<>();
        /* Iterate through every cell in the pattern matrix. */
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                /* Only collect cells that are actually filled (true). */
                if (pattern[r][c]) {
                    offsets.add(new int[]{r, c});
                }
            }
        }
        return offsets;
    }

    /**
     * Returns the total number of filled cells (blocks) in this shape.
     * Equivalent to the "size" of the piece.
     *
     * @return count of true cells in the pattern
     */
    public int getCellCount() {
        int count = 0;
        /* Sum all true values across the pattern matrix. */
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                if (pattern[r][c]) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Creates and returns a randomly selected shape from the shape pool.
     * Uses the static RANDOM instance to pick a shape template,
     * then wraps it in a new BlockShape instance.
     *
     * @return a new BlockShape with a random template pattern
     */
    public static BlockShape random() {
        int index = RANDOM.nextInt(SHAPE_POOL.length);
        return new BlockShape(SHAPE_POOL[index], SHAPE_COLORS[index]);
    }

    /**
     * Returns the number of available shape types in the pool.
     * Useful for testing or UI display.
     *
     * @return total number of distinct shape templates
     */
    public static int getPoolSize() {
        return SHAPE_POOL.length;
    }
}
