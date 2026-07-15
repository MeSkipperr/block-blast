package com.blockblast.model;

import java.awt.Color;
import java.util.Arrays;
import java.util.List;

/**
 * 8x8 game grid that stores cell occupancy and color.
 * Validates block placement, places blocks on grid, clears full rows and columns, manages score.
 */
public class Board {

    public static final int ROWS = 8;
    public static final int COLS = 8;

    private final boolean[][] grid;
    private final Color[][] cellColors;
    private int score;

    public Board() {
        this.grid = new boolean[ROWS][COLS];
        this.cellColors = new Color[ROWS][COLS];
        this.score = 0;
    }

    /** Checks if a cell is occupied. Out-of-bounds cells are treated as occupied. */
    public boolean isOccupied(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return true;
        }
        return grid[row][col];
    }

    /** Checks if a shape can be placed at the anchor position without overlap. */
    public boolean canPlace(BlockShape shape, int anchorRow, int anchorCol) {
        List<int[]> cells = shape.getCellOffsets();
        for (int[] cell : cells) {
            int row = anchorRow + cell[0];
            int col = anchorCol + cell[1];
            if (isOccupied(row, col)) {
                return false;
            }
        }
        return true;
    }

    /** Places a shape on the grid. Assumes canPlace() was already validated. */
    public void place(BlockShape shape, int anchorRow, int anchorCol) {
        List<int[]> cells = shape.getCellOffsets();
        for (int[] cell : cells) {
            int row = anchorRow + cell[0];
            int col = anchorCol + cell[1];
            if (row >= 0 && row < ROWS && col >= 0 && col < COLS) {
                grid[row][col] = true;
                cellColors[row][col] = shape.getColor();
            }
        }
    }

    /** Returns the internal grid array for rendering. */
    public boolean[][] getGrid() {
        return grid;
    }

    /** Returns the color of an occupied cell, or null if empty. */
    public Color getCellColor(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) return null;
        return cellColors[row][col];
    }

    /** Resets all cells to empty and score to 0. */
    public void reset() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                grid[r][c] = false;
                cellColors[r][c] = null;
            }
        }
        score = 0;
    }

    public int getScore() {
        return score;
    }

    public void addScore(int points) {
        score += points;
    }

    /** Clears all full rows and returns the count of cleared rows. */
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

    /** Clears all full columns and returns the count of cleared columns. */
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
