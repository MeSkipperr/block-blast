package com.blockblast.model;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Block piece defined by a 2D boolean pattern with a color.
 * Stores 9 shape templates (single, 2-block, 3-block, L, reverse L, square, T).
 * Generates random shapes for the tray.
 */
public class BlockShape {

    private final boolean[][] pattern;
    private final int height;
    private final int width;
    private final Color color;
    private static final Random RANDOM = new Random();

    // Shape templates
    private static final boolean[][] SHAPE_SINGLE = { {true} };
    private static final boolean[][] SHAPE_H2 = { {true, true} };
    private static final boolean[][] SHAPE_V2 = { {true}, {true} };
    private static final boolean[][] SHAPE_H3 = { {true, true, true} };
    private static final boolean[][] SHAPE_V3 = { {true}, {true}, {true} };
    private static final boolean[][] SHAPE_L = { {true, false}, {true, true} };
    private static final boolean[][] SHAPE_L_REV = { {false, true}, {true, true} };
    private static final boolean[][] SHAPE_SQUARE = { {true, true}, {true, true} };
    private static final boolean[][] SHAPE_T = { {false, true, false}, {true, true, true} };

    private static final boolean[][][] SHAPE_POOL = {
        SHAPE_SINGLE, SHAPE_H2, SHAPE_V2, SHAPE_H3, SHAPE_V3,
        SHAPE_L, SHAPE_L_REV, SHAPE_SQUARE, SHAPE_T
    };

    private static final Color[] SHAPE_COLORS = {
        new Color(160, 32, 240),
        new Color(0, 100, 255),
        new Color(0, 180, 80),
        new Color(255, 140, 0),
        new Color(180, 0, 180),
        new Color(200, 0, 0),
        new Color(200, 0, 0),
        new Color(100, 100, 100),
        new Color(0, 150, 150)
    };

    public BlockShape(boolean[][] pattern, Color color) {
        this.color = color;
        this.height = pattern.length;
        this.width = pattern[0].length;
        this.pattern = new boolean[height][width];
        for (int r = 0; r < height; r++) {
            System.arraycopy(pattern[r], 0, this.pattern[r], 0, width);
        }
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public Color getColor() { return color; }

    /** Returns {rowOffset, colOffset} pairs for all filled cells. */
    public List<int[]> getCellOffsets() {
        List<int[]> offsets = new ArrayList<>();
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                if (pattern[r][c]) {
                    offsets.add(new int[]{r, c});
                }
            }
        }
        return offsets;
    }

    /** Returns the number of filled cells in this shape. */
    public int getCellCount() {
        int count = 0;
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                if (pattern[r][c]) count++;
            }
        }
        return count;
    }

    /** Creates a random shape from the shape pool. */
    public static BlockShape random() {
        int index = RANDOM.nextInt(SHAPE_POOL.length);
        return new BlockShape(SHAPE_POOL[index], SHAPE_COLORS[index]);
    }

}
