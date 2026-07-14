# Block Blast — Complete Class & Method Documentation

## Table of Contents
1. [Package Overview](#package-overview)
2. [Main.java](#mainjava)
3. [model/Board.java](#modelboardjava)
4. [model/BlockShape.java](#modelblockshapejava)
5. [view/GamePanel.java](#viewgamepaneljava)
6. [view/GameWindow.java](#viewgamewindowjava)
7. [controller/DragAndDropHandler.java](#controllerdraganddrophandlerjava)

---

## Package Overview

```
com.blockblast
├── Main.java                          Entry point, MVC wiring
├── model/
│   ├── Board.java                     8x8 grid state, placement logic
│   └── BlockShape.java                Shape definitions, pattern storage
├── view/
│   ├── GamePanel.java                 All rendering (grid, blocks, tray, ghost)
│   └── GameWindow.java                JFrame wrapper
└── controller/
    └── DragAndDropHandler.java        Mouse input, snap-to-grid, placement
```

---

## Main.java

**Package:** `com.blockblast`
**File:** `src/com/blockblast/Main.java` (67 lines)
**Extends:** Nothing
**Implements:** Nothing

### Purpose
Application entry point. Creates and wires together all MVC components on the Swing Event Dispatch Thread.

### Methods

| Method | Signature | Description |
|--------|-----------|-------------|
| `main` | `public static void main(String[] args)` | Entry point. Creates Board, GamePanel, GameWindow, DragAndDropHandler and wires them together on the EDT. |

### Parameters (main)

| Parameter | Type | Description |
|-----------|------|-------------|
| `args` | `String[]` | Command-line arguments (unused) |

### Wiring Order
1. Creates `Board` (Model)
2. Creates `GamePanel` (View)
3. Creates `GameWindow` (View wrapper)
4. Creates `DragAndDropHandler` (Controller) — receives `board` + `gamePanel`
5. Calls `gamePanel.setBoard(board)` — View reads Model
6. Calls `gamePanel.setDragHandler(dragHandler)` — View reads Controller
7. Calls `gamePanel.repaint()` — initial render

---

## model/Board.java

**Package:** `com.blockblast.model`
**File:** `src/com/blockblast/model/Board.java` (189 lines)
**Extends:** Nothing
**Implements:** Nothing

### Purpose
Encapsulates the 8x8 game grid. Manages cell occupancy state, validates block placement, and performs block commits. All external access goes through controlled methods.

### Constants

| Constant | Type | Value | Description |
|----------|------|-------|-------------|
| `ROWS` | `public static final int` | `8` | Number of grid rows |
| `COLS` | `public static final int` | `8` | Number of grid columns |

### Fields

| Field | Type | Visibility | Description |
|-------|------|------------|-------------|
| `grid` | `boolean[][]` | `private final` | 8x8 array. `true` = occupied, `false` = empty |

### Constructor

| Constructor | Parameters | Description |
|-------------|------------|-------------|
| `Board()` | none | Creates empty 8x8 grid (all cells `false`) |

### Methods

| Method | Signature | Returns | Description |
|--------|-----------|---------|-------------|
| `isOccupied` | `public boolean isOccupied(int row, int col)` | `boolean` | Checks if a cell is occupied. Returns `true` for out-of-bounds coordinates. |
| `canPlace` | `public boolean canPlace(BlockShape shape, int anchorRow, int anchorCol)` | `boolean` | Checks if a shape can be placed at anchor position without overlap or out-of-bounds. |
| `place` | `public void place(BlockShape shape, int anchorRow, int anchorCol)` | `void` | Marks all shape cells as occupied on the grid. Assumes `canPlace()` returned `true`. |
| `getGrid` | `public boolean[][] getGrid()` | `boolean[][]` | Returns direct reference to the internal grid array (used by View for rendering). |
| `isFull` | `public boolean isFull()` | `boolean` | Returns `true` if every cell on the board is occupied. |
| `reset` | `public void reset()` | `void` | Sets all cells to `false` (empty). |
| `getOccupiedCount` | `public int getOccupiedCount()` | `int` | Returns total number of occupied cells on the board. |

### Method Parameters

**`isOccupied(int row, int col)`**
| Param | Type | Range | Description |
|-------|------|-------|-------------|
| `row` | `int` | 0–7 | Grid row index (0-based) |
| `col` | `int` | 0–7 | Grid column index (0-based) |

**`canPlace(BlockShape shape, int anchorRow, int anchorCol)`**
| Param | Type | Range | Description |
|-------|------|-------|-------------|
| `shape` | `BlockShape` | — | The shape to validate |
| `anchorRow` | `int` | 0–7 | Grid row of shape's top-left corner |
| `anchorCol` | `int` | 0–7 | Grid column of shape's top-left corner |

**`place(BlockShape shape, int anchorRow, int anchorCol)`**
| Param | Type | Range | Description |
|-------|------|-------|-------------|
| `shape` | `BlockShape` | — | The shape to place |
| `anchorRow` | `int` | 0–7 | Grid row of shape's top-left corner |
| `anchorCol` | `int` | 0–7 | Grid column of shape's top-left corner |

---

## model/BlockShape.java

**Package:** `com.blockblast.model`
**File:** `src/com/blockblast/model/BlockShape.java` (232 lines)
**Extends:** Nothing
**Implements:** Nothing

### Purpose
Represents a single block piece defined by a 2D boolean pattern. Each `true` cell is a filled block cell. Provides static shape templates and random selection.

### Fields

| Field | Type | Visibility | Description |
|-------|------|------------|-------------|
| `pattern` | `boolean[][]` | `private final` | 2D grid defining filled cells. `true` = filled, `false` = empty. |
| `height` | `int` | `private final` | Number of rows in the pattern |
| `width` | `int` | `private final` | Number of columns in the pattern |
| `RANDOM` | `Random` | `private static final` | Shared random instance for shape selection |

### Static Shape Templates

| Constant | Shape | Pattern | Dimensions |
|----------|-------|---------|------------|
| `SHAPE_SINGLE` | Single block | `{{true}}` | 1×1 |
| `SHAPE_H2` | Horizontal 2-block | `{{true, true}}` | 1×2 |
| `SHAPE_V2` | Vertical 2-block | `{{true}, {true}}` | 2×1 |
| `SHAPE_H3` | Horizontal 3-block | `{{true, true, true}}` | 1×3 |
| `SHAPE_V3` | Vertical 3-block | `{{true}, {true}, {true}}` | 3×1 |
| `SHAPE_L` | L-shape | `{{true, false}, {true, true}}` | 2×2 |
| `SHAPE_L_REV` | Reverse L-shape | `{{false, true}, {true, true}}` | 2×2 |
| `SHAPE_SQUARE` | Square | `{{true, true}, {true, true}}` | 2×2 |
| `SHAPE_T` | T-shape | `{{false, true, false}, {true, true, true}}` | 2×3 |

### Static Fields

| Field | Type | Description |
|-------|------|-------------|
| `SHAPE_POOL` | `boolean[][][]` | Array of all 9 shape templates. Used by `random()`. |

### Constructor

| Constructor | Parameters | Description |
|-------------|------------|-------------|
| `BlockShape(boolean[][] pattern)` | `pattern` — 2D boolean array defining filled cells | Deep-copies the pattern to enforce encapsulation |

### Methods

| Method | Signature | Returns | Description |
|--------|-----------|---------|-------------|
| `getPattern` | `public boolean[][] getPattern()` | `boolean[][]` | Returns a defensive copy of the pattern |
| `getWidth` | `public int getWidth()` | `int` | Returns width (columns) of the pattern |
| `getHeight` | `public int getHeight()` | `int` | Returns height (rows) of the pattern |
| `isFilled` | `public boolean isFilled(int row, int col)` | `boolean` | Checks if a specific cell in the pattern is filled |
| `getCellOffsets` | `public List<int[]> getCellOffsets()` | `List<int[]>` | Returns list of `{rowOffset, colOffset}` pairs for all filled cells |
| `getCellCount` | `public int getCellCount()` | `int` | Returns total number of filled cells |
| `random` | `public static BlockShape random()` | `BlockShape` | Creates a new BlockShape with a random template from the pool |
| `getPoolSize` | `public static int getPoolSize()` | `int` | Returns number of available shape types (9) |

### Method Parameters

**`isFilled(int row, int col)`**
| Param | Type | Range | Description |
|-------|------|-------|-------------|
| `row` | `int` | 0 to height-1 | Row index within the pattern |
| `col` | `int` | 0 to width-1 | Column index within the pattern |

**`getCellOffsets()` — Return Format**
| Index | Type | Description |
|-------|------|-------------|
| `[0]` | `int[]` | `{rowOffset, colOffset}` of first filled cell |
| `[1]` | `int[]` | `{rowOffset, colOffset}` of second filled cell |
| ... | ... | ... |

---

## view/GamePanel.java

**Package:** `com.blockblast.view`
**File:** `src/com/blockblast/view/GamePanel.java` (463 lines)
**Extends:** `JPanel`
**Implements:** Nothing

### Purpose
Main rendering panel. Custom-paints the grid, placed blocks, tray blocks, drag preview, and ghost placement indicator. Purely a View — reads state from Model and Controller but never modifies them.

### Layout Constants

| Constant | Type | Value | Description |
|----------|------|-------|-------------|
| `CELL_SIZE` | `public static final int` | `50` | Width/height of one grid cell in pixels |
| `GRID_OFFSET_X` | `public static final int` | `40` | Left margin from panel edge to grid |
| `GRID_OFFSET_Y` | `public static final int` | `40` | Top margin from panel edge to grid |
| `GRID_WIDTH` | `public static final int` | `400` | Total grid pixel width (8 × 50) |
| `GRID_HEIGHT` | `public static final int` | `400` | Total grid pixel height (8 × 50) |
| `TRAY_Y` | `public static final int` | `470` | Y-coordinate where tray area begins |
| `TRAY_HEIGHT` | `public static final int` | `120` | Height of the tray area in pixels |
| `WINDOW_WIDTH` | `public static final int` | `480` | Total window width in pixels |
| `WINDOW_HEIGHT` | `public static final int` | `630` | Total window height in pixels |
| `TRAY_SLOT_SPACING` | `public static final int` | `130` | Horizontal spacing between tray block slots |
| `TRAY_START_X` | `public static final int` | `70` | X-coordinate of first tray block slot |

### Color Constants

| Constant | Color | RGBA | Description |
|----------|-------|------|-------------|
| `COLOR_BACKGROUND` | White | `(255, 255, 255)` | Panel background |
| `COLOR_GRID_LINES` | Light Gray | `(200, 200, 200)` | Grid line color |
| `COLOR_EMPTY_CELL` | White | `(255, 255, 255)` | Empty cell background |
| `COLOR_OCCUPIED_CELL` | Black | `(0, 0, 0)` | Placed block color |
| `COLOR_TRAY_BLOCK` | Dark Gray | `(50, 50, 50)` | Tray block pieces |
| `COLOR_DRAG_BLOCK` | Medium Gray | `(80, 80, 80)` | Block while dragging |
| `COLOR_GHOST_VALID` | Gray + Alpha | `(150, 150, 150, 128)` | Ghost preview (valid) |
| `COLOR_GHOST_INVALID` | Red + Alpha | `(200, 80, 80, 128)` | Ghost preview (invalid) |
| `COLOR_TRAY_BACKGROUND` | Very Light Gray | `(245, 245, 245)` | Tray area background |
| `COLOR_CELL_BORDER` | Light Gray | `(220, 220, 220)` | Cell border outlines |

### Fields

| Field | Type | Visibility | Description |
|-------|------|------------|-------------|
| `board` | `Board` | `private` | Reference to the Board model for reading grid state |
| `dragHandler` | `DragAndDropHandler` | `private` | Reference to the controller for reading drag state |

### Constructor

| Constructor | Parameters | Description |
|-------------|------------|-------------|
| `GamePanel()` | none | Sets up double buffering, opacity, and preferred size |

### Methods

| Method | Signature | Returns | Visibility | Description |
|--------|-----------|---------|------------|-------------|
| `setBoard` | `public void setBoard(Board board)` | `void` | public | Sets the Board model reference |
| `setDragHandler` | `public void setDragHandler(DragAndDropHandler dragHandler)` | `void` | public | Sets the DragAndDropHandler reference |
| `paintComponent` | `protected void paintComponent(Graphics g)` | `void` | protected | Main rendering method. Draws all visual elements in order. |
| `drawCellBorders` | `private void drawCellBorders(Graphics2D g2d)` | `void` | private | Draws subtle borders around each grid cell |
| `drawOccupiedCells` | `private void drawOccupiedCells(Graphics2D g2d)` | `void` | private | Draws occupied cells as filled black rectangles |
| `drawGridLines` | `private void drawGridLines(Graphics2D g2d)` | `void` | private | Draws the grid line structure |
| `drawTrayBlocks` | `private void drawTrayBlocks(Graphics2D g2d)` | `void` | private | Draws the 3 tray blocks at the bottom |
| `drawDragPreview` | `private void drawDragPreview(Graphics2D g2d)` | `void` | private | Draws ghost preview + block following cursor |
| `drawShapeAt` | `private void drawShapeAt(Graphics2D g2d, BlockShape shape, int pixelX, int pixelY, Color color)` | `void` | private | Draws a shape at a pixel position with a given color |
| `pixelToGridCol` | `public static int pixelToGridCol(int pixelX)` | `int` | public static | Converts pixel X to grid column index |
| `pixelToGridRow` | `public static int pixelToGridRow(int pixelY)` | `int` | public static | Converts pixel Y to grid row index |
| `gridColToPixel` | `public static int gridColToPixel(int col)` | `int` | public static | Converts grid column to pixel X |
| `gridRowToPixel` | `public static int gridRowToPixel(int row)` | `int` | public static | Converts grid row to pixel Y |

### Method Parameters

**`setBoard(Board board)`**
| Param | Type | Description |
|-------|------|-------------|
| `board` | `Board` | The Board instance to read grid state from |

**`setDragHandler(DragAndDropHandler dragHandler)`**
| Param | Type | Description |
|-------|------|-------------|
| `dragHandler` | `DragAndDropHandler` | The controller to read drag state from |

**`paintComponent(Graphics g)`**
| Param | Type | Description |
|-------|------|-------------|
| `g` | `Graphics` | The Graphics context to draw on (cast to Graphics2D internally) |

**`drawShapeAt(Graphics2D g2d, BlockShape shape, int pixelX, int pixelY, Color color)`**
| Param | Type | Description |
|-------|------|-------------|
| `g2d` | `Graphics2D` | The 2D graphics context |
| `shape` | `BlockShape` | The shape to draw |
| `pixelX` | `int` | X pixel coordinate of shape's top-left corner |
| `pixelY` | `int` | Y pixel coordinate of shape's top-left corner |
| `color` | `Color` | Fill color for the shape |

**`pixelToGridCol(int pixelX)` → `int`**
| Param | Type | Description |
|-------|------|-------------|
| `pixelX` | `int` | Pixel X-coordinate in panel space |
| Returns | `int` | Grid column (0–7), or `-1` if out of bounds |

**`pixelToGridRow(int pixelY)` → `int`**
| Param | Type | Description |
|-------|------|-------------|
| `pixelY` | `int` | Pixel Y-coordinate in panel space |
| Returns | `int` | Grid row (0–7), or `-1` if out of bounds |

**`gridColToPixel(int col)` → `int`**
| Param | Type | Description |
|-------|------|-------------|
| `col` | `int` | Grid column index (0–7) |
| Returns | `int` | Pixel X-coordinate of column's left edge |

**`gridRowToPixel(int row)` → `int`**
| Param | Type | Description |
|-------|------|-------------|
| `row` | `int` | Grid row index (0–7) |
| Returns | `int` | Pixel Y-coordinate of row's top edge |

### Rendering Pipeline (paintComponent order)
1. White background fill
2. Tray area background (light gray strip)
3. Grid cell borders (subtle outlines)
4. Occupied cells (filled black rectangles)
5. Grid lines (gray line structure)
6. Tray blocks (dark gray shapes)
7. Drag preview (ghost + block at cursor, if dragging)

---

## view/GameWindow.java

**Package:** `com.blockblast.view`
**File:** `src/com/blockblast/view/GameWindow.java` (65 lines)
**Extends:** `JFrame`
**Implements:** Nothing

### Purpose
Thin JFrame wrapper. Configures the window (title, size, close behavior, centering) and adds the GamePanel.

### Fields

| Field | Type | Visibility | Description |
|-------|------|------------|-------------|
| `gamePanel` | `GamePanel` | `private final` | The main rendering panel |

### Constructor

| Constructor | Parameters | Description |
|-------------|------------|-------------|
| `GameWindow(GamePanel gamePanel)` | `gamePanel` — the panel to display | Sets title, close operation, non-resizable, adds panel, packs, centers, shows |

### Methods

| Method | Signature | Returns | Description |
|--------|-----------|---------|-------------|
| `getGamePanel` | `public GamePanel getGamePanel()` | `GamePanel` | Returns the managed GamePanel instance |

### Constructor Parameters

**`GameWindow(GamePanel gamePanel)`**
| Param | Type | Description |
|-------|------|-------------|
| `gamePanel` | `GamePanel` | The rendering panel to display in this window |

### Window Configuration (set in constructor)
- Title: `"Block Blast"`
- Close: `EXIT_ON_CLOSE`
- Resizable: `false`
- Size: auto-packed from GamePanel preferred size
- Position: centered on screen

---

## controller/DragAndDropHandler.java

**Package:** `com.blockblast.controller`
**File:** `src/com/blockblast/controller/DragAndDropHandler.java` (413 lines)
**Extends:** `MouseAdapter`
**Implements:** Nothing

### Purpose
Handles all mouse input for drag-and-drop gameplay. Manages the state machine (IDLE → DRAGGING → IDLE), validates placement against the Board model, commits valid placements, and triggers View repaints.

### Constants

| Constant | Type | Value | Description |
|----------|------|-------|-------------|
| `TRAY_SIZE` | `private static final int` | `3` | Maximum number of tray block slots |

### State Fields

| Field | Type | Visibility | Description |
|-------|------|------------|-------------|
| `currentBlock` | `BlockShape` | `private` | Block currently being dragged. `null` if not dragging. |
| `selectedTrayIndex` | `int` | `private` | Index of tray block that was picked up (`-1` if none) |
| `dragging` | `boolean` | `private` | Whether a drag is in progress |
| `dragMouseX` | `int` | `private` | Current mouse X during drag (panel pixel coords) |
| `dragMouseY` | `int` | `private` | Current mouse Y during drag (panel pixel coords) |
| `dragOffsetX` | `int` | `private` | Horizontal offset from mouse to block's top-left corner |
| `dragOffsetY` | `int` | `private` | Vertical offset from mouse to block's top-left corner |

### Dependency Fields

| Field | Type | Visibility | Description |
|-------|------|------------|-------------|
| `board` | `Board` | `private final` | Reference to Board model |
| `gamePanel` | `GamePanel` | `private final` | Reference to GamePanel for repaints |
| `trayBlocks` | `BlockShape[]` | `private final` | Array of 3 tray block shapes (may contain nulls) |
| `trayBlockX` | `int[]` | `private final` | Pixel X positions of each tray slot |
| `trayBlockY` | `int[]` | `private final` | Pixel Y positions of each tray slot |

### Constructor

| Constructor | Parameters | Description |
|-------------|------------|-------------|
| `DragAndDropHandler(Board board, GamePanel gamePanel)` | Model + View references | Initializes tray arrays, calculates slot positions, attaches mouse listeners, generates initial blocks |

### Constructor Parameters

**`DragAndDropHandler(Board board, GamePanel gamePanel)`**
| Param | Type | Description |
|-------|------|-------------|
| `board` | `Board` | The Board model to validate and place blocks on |
| `gamePanel` | `GamePanel` | The panel to attach mouse listeners to and trigger repaints on |

### Methods — Mouse Event Handlers

| Method | Signature | Returns | Description |
|--------|-----------|---------|-------------|
| `mousePressed` | `public void mousePressed(MouseEvent e)` | `void` | Handles click on tray block to pick it up |
| `mouseDragged` | `public void mouseDragged(MouseEvent e)` | `void` | Updates drag position on mouse move |
| `mouseReleased` | `public void mouseReleased(MouseEvent e)` | `void` | Evaluates drop, places or returns block |

### Methods — Tray Management

| Method | Signature | Returns | Visibility | Description |
|--------|-----------|---------|------------|-------------|
| `isTrayEmpty` | `private boolean isTrayEmpty()` | `boolean` | private | Checks if all tray slots are null |
| `generateNewBlocks` | `public void generateNewBlocks()` | `void` | public | Fills all 3 tray slots with random shapes |

### Methods — Getters (for View layer)

| Method | Signature | Returns | Description |
|--------|-----------|---------|-------------|
| `isDragging` | `public boolean isDragging()` | `boolean` | Whether a drag is in progress |
| `getCurrentBlock` | `public BlockShape getCurrentBlock()` | `BlockShape` | Block being dragged (or null) |
| `getSelectedTrayIndex` | `public int getSelectedTrayIndex()` | `int` | Tray index being dragged (-1 if none) |
| `getDragMouseX` | `public int getDragMouseX()` | `int` | Mouse X during drag (pixels) |
| `getDragMouseY` | `public int getDragMouseY()` | `int` | Mouse Y during drag (pixels) |
| `getDragOffsetX` | `public int getDragOffsetX()` | `int` | Offset from mouse to block top-left (X) |
| `getDragOffsetY` | `public int getDragOffsetY()` | `int` | Offset from mouse to block top-left (Y) |
| `getTrayBlocks` | `public BlockShape[] getTrayBlocks()` | `BlockShape[]` | Array of 3 tray block shapes |
| `getTrayBlockX` | `public int getTrayBlockX(int index)` | `int` | Pixel X of tray slot |
| `getTrayBlockY` | `public int getTrayBlockY(int index)` | `int` | Pixel Y of tray slot |

### Method Parameters

**`mousePressed(MouseEvent e)`**
| Param | Type | Description |
|-------|------|-------------|
| `e` | `MouseEvent` | Contains click position (`e.getX()`, `e.getY()`) |

**`mouseDragged(MouseEvent e)`**
| Param | Type | Description |
|-------|------|-------------|
| `e` | `MouseEvent` | Contains current mouse position (`e.getX()`, `e.getY()`) |

**`mouseReleased(MouseEvent e)`**
| Param | Type | Description |
|-------|------|-------------|
| `e` | `MouseEvent` | Contains release position (`e.getX()`, `e.getY()`) |

**`getTrayBlockX(int index)` / `getTrayBlockY(int index)`**
| Param | Type | Range | Description |
|-------|------|-------|-------------|
| `index` | `int` | 0–2 | Tray slot index |

### State Machine

```
IDLE
  │
  │ mousePressed (click on tray block)
  │  → sets currentBlock, selectedTrayIndex
  │  → calculates dragOffsetX/Y
  │  → sets dragging = true
  ▼
DRAGGING
  │
  │ mouseDragged (continuous)
  │  → updates dragMouseX/Y
  │  → calls gamePanel.repaint()
  │
  │ mouseReleased
  │  → snap-to-grid: (mouseX - offset - GRID_OFFSET) / CELL_SIZE
  │  → board.canPlace() → validate
  │  → if valid: board.place(), remove from tray
  │  → if tray empty: generateNewBlocks()
  │  → if invalid: block stays in tray
  │  → resets all drag state
  │  → calls gamePanel.repaint()
  ▼
IDLE
```

### Snap-to-Grid Formula
```java
anchorPixelX = releaseX - dragOffsetX
anchorPixelY = releaseY - dragOffsetY
snapCol = (anchorPixelX - GRID_OFFSET_X) / CELL_SIZE
snapRow = (anchorPixelY - GRID_OFFSET_Y) / CELL_SIZE
```

---

## Inter-Class Relationships

### Data Flow
```
Mouse Click → DragAndDropHandler.mousePressed()
  → reads trayBlocks[], calculates offset
  → sets dragging = true
  → calls gamePanel.repaint()

Mouse Move → DragAndDropHandler.mouseDragged()
  → updates dragMouseX/Y
  → calls gamePanel.repaint()
  → GamePanel.paintComponent() reads:
      board.getGrid()              → draws occupied cells
      dragHandler.isDragging()     → draws ghost + block
      dragHandler.getCurrentBlock()
      dragHandler.getDragMouseX/Y()
      dragHandler.getDragOffsetX/Y()

Mouse Release → DragAndDropHandler.mouseReleased()
  → calculates snap position
  → board.canPlace()              → validates
  → board.place()                 → commits (MODIFIES MODEL)
  → trayBlocks[i] = null          → removes from tray
  → gamePanel.repaint()
```

### Dependency Graph
```
Main
 ├── creates Board
 ├── creates GamePanel
 ├── creates GameWindow(GamePanel)
 ├── creates DragAndDropHandler(Board, GamePanel)
 ├── calls gamePanel.setBoard(Board)
 └── calls gamePanel.setDragHandler(DragAndDropHandler)

DragAndDropHandler
 ├── reads Board (canPlace, place)
 ├── modifies Board (place)
 ├── reads GamePanel constants (CELL_SIZE, GRID_OFFSET_X/Y, TRAY_*)
 └── calls GamePanel.repaint()

GamePanel
 ├── reads Board.getGrid()
 ├── reads DragAndDropHandler state (isDragging, getCurrentBlock, etc.)
 ├── reads DragAndDropHandler.getTrayBlocks()
 └── calls Board.ROWS, Board.COLS (for iteration)
```

### Encapsulation Boundaries

| Layer | Owns State | Reads | Writes |
|-------|-----------|-------|--------|
| **Model** (Board, BlockShape) | `grid[][]`, `pattern[][]` | — | Only via own methods |
| **View** (GamePanel, GameWindow) | Layout constants, colors | Model + Controller state | Never |
| **Controller** (DragAndDropHandler) | Drag state (mouse pos, offsets) | Model for validation | Model via `place()` |
