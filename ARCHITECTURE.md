# Block Blast — Architecture & System Documentation

## Table of Contents
1. [System Architecture](#system-architecture)
2. [MVC Data Flow During Drag-and-Drop](#mvc-data-flow-during-drag-and-drop)
3. [OOP Relationships](#oop-relationships)
4. [Coordinate Mapping System](#coordinate-mapping-system)
5. [File Reference](#file-reference)

---

## System Architecture

### Package Structure

```
com.blockblast/
├── Main.java                      # Entry point, MVC wiring
├── model/
│   ├── Board.java                 # 8x8 grid state, placement logic
│   └── BlockShape.java            # Block piece definitions
├── view/
│   ├── GamePanel.java             # Rendering (grid, blocks, tray, ghost)
│   └── GameWindow.java            # JFrame wrapper
└── controller/
    └── DragAndDropHandler.java    # Mouse input, snap-to-grid, placement
```

### Layer Responsibilities

| Layer | Package | Owns State? | Modifies State? | Reads State? |
|-------|---------|-------------|-----------------|--------------|
| **Model** | `model` | Yes (`Board.grid`, `BlockShape.pattern`) | Only via its own methods | No external reads needed |
| **View** | `view` | Minimal (layout constants) | Never | Reads Model + Controller state |
| **Controller** | `controller` | Drag state (mouse pos, offsets) | Modifies Model (places blocks) | Reads Model for validation |

### Dependency Direction

```
Controller ──reads──▶ Model (Board, BlockShape)
Controller ──writes──▶ Model (Board.place)
Controller ──calls──▶ View (GamePanel.repaint)

View ──reads──▶ Model (Board.getGrid)
View ──reads──▶ Controller (dragHandler.isDragging, getCurrentBlock, etc.)
View ──never──▶ writes to Model or Controller

Main ──creates and wires──▶ all three layers
```

**Key principle:** The View never modifies the Model. It only reads state for rendering. All mutations go through the Controller.

---

## MVC Data Flow During Drag-and-Drop

### Step-by-step flow when a player picks up, drags, and drops a block:

```
┌─────────────────────────────────────────────────────────────────────┐
│ PHASE 1: PICKUP (mousePressed)                                      │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│  1. User clicks on a tray block in GamePanel                       │
│  2. Swing calls DragAndDropHandler.mousePressed(MouseEvent)         │
│  3. Controller iterates trayBlocks[], checks hit-test:              │
│     ├── Is click within blockLeft..blockRight?                      │
│     ├── Is click within blockTop..blockBottom?                      │
│     └── If yes: pick up this block                                  │
│  4. Controller stores:                                              │
│     ├── currentBlock = trayBlocks[i]                                │
│     ├── selectedTrayIndex = i                                       │
│     ├── dragOffsetX = mouseX - blockLeft                            │
│     └── dragOffsetY = mouseY - blockTop                             │
│  5. Controller sets dragging = true                                 │
│  6. Controller calls gamePanel.repaint()                            │
│                                                                     │
│  RESULT: Block is "held" by cursor, removed from tray visually.     │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│ PHASE 2: DRAG (mouseDragged)                                        │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│  1. User moves mouse with button held                               │
│  2. Swing calls DragAndDropHandler.mouseDragged(MouseEvent)         │
│  3. Controller updates: dragMouseX = e.getX()                       │
│                         dragMouseY = e.getY()                       │
│  4. Controller calls gamePanel.repaint()                            │
│                                                                     │
│  5. GamePanel.paintComponent() executes:                            │
│     ├── Reads board.getGrid() → draws occupied cells                │
│     ├── Reads dragHandler.isDragging() → true                       │
│     ├── Reads dragHandler.getCurrentBlock() → the block             │
│     ├── Reads dragHandler.getDragMouseX/Y() → cursor position       │
│     ├── Calculates snap position:                                   │
│     │   snapCol = (mouseX - GRID_OFFSET_X) / CELL_SIZE             │
│     │   snapRow = (mouseY - GRID_OFFSET_Y) / CELL_SIZE             │
│     ├── Validates: board.canPlace(block, snapRow, snapCol)          │
│     ├── Draws ghost preview at snap position (green if valid)       │
│     └── Draws block at cursor position (gray)                       │
│                                                                     │
│  RESULT: Block follows cursor with ghost preview at snap position.   │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│ PHASE 3: DROP (mouseReleased)                                       │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│  1. User releases mouse button                                      │
│  2. Swing calls DragAndDropHandler.mouseReleased(MouseEvent)        │
│  3. Controller calculates snap position:                            │
│     anchorPixelX = releaseX - dragOffsetX                           │
│     anchorPixelY = releaseY - dragOffsetY                           │
│     snapCol = (anchorPixelX - GRID_OFFSET_X) / CELL_SIZE           │
│     snapRow = (anchorPixelY - GRID_OFFSET_Y) / CELL_SIZE           │
│                                                                     │
│  4. Controller validates:                                            │
│     ├── Is snapRow in [0, 7]?                                       │
│     ├── Is snapCol in [0, 7]?                                       │
│     └── board.canPlace(block, snapRow, snapCol)?                    │
│                                                                     │
│  5a. If VALID:                                                       │
│     ├── board.place(block, snapRow, snapCol)  → MODIFIES MODEL     │
│     ├── trayBlocks[selectedTrayIndex] = null                        │
│     ├── If tray empty: generateNewBlocks() → refills tray           │
│     └── Block is now permanently on the board                       │
│                                                                     │
│  5b. If INVALID:                                                     │
│     ├── Block stays in tray (trayBlocks[i] unchanged)               │
│     └── No model mutation                                           │
│                                                                     │
│  6. Controller resets all drag state:                                │
│     currentBlock = null, dragging = false, etc.                      │
│  7. Controller calls gamePanel.repaint()                             │
│                                                                     │
│  RESULT: Board updated (or not), tray updated, UI refreshed.        │
└─────────────────────────────────────────────────────────────────────┘
```

---

## OOP Relationships

### 1. Encapsulation

**Board.java** — The `grid` field is `private final`. External code cannot directly modify the 8x8 array.

```
External access is ONLY through:
├── isOccupied(row, col)     → read-only query
├── canPlace(shape, r, c)    → validation logic (internal)
├── place(shape, r, c)       → controlled mutation
├── getGrid()                → read-only reference (view rendering)
├── isFull()                 → state query
└── reset()                  → controlled bulk mutation
```

**BlockShape.java** — The `pattern` field is `private final`. External code receives defensive copies via `getPattern()`.

```
Internal: pattern is deep-copied in constructor
External: getPattern() returns a defensive copy
          getCellOffsets() returns computed offsets (not the raw array)
```

**Why this matters:** If external code could directly set `grid[r][c] = true`, we could accidentally create invalid board states (overlapping blocks, out-of-bounds access). By routing all mutations through `place()`, we maintain a single point of control.

### 2. Abstraction

The Controller doesn't need to know:
- How the grid is stored (2D array vs. bitfield vs. Set of coordinates)
- How the View renders (Graphics2D vs. Canvas vs. JavaFX)
- The pixel dimensions of cells or grid offset positions

The View doesn't need to know:
- How mouse events are processed
- How placement validation works
- The snap-to-grid algorithm

Each layer exposes a clean interface and hides implementation details.

### 3. Composition (Has-A Relationships)

```
GameWindow ──has-a──▶ GamePanel
GamePanel  ──has-a──▶ Board (reference)
GamePanel  ──has-a──▶ DragAndDropHandler (reference)
DragAndDropHandler ──has-a──▶ Board (reference)
DragAndDropHandler ──has-a──▶ GamePanel (reference)
DragAndDropHandler ──has-a──▶ BlockShape[] (tray)
Board      ──has-a──▶ boolean[][] (grid)
BlockShape ──has-a──▶ boolean[][] (pattern)
```

### 4. Single Responsibility Principle

| Class | Responsibility | What it does NOT do |
|-------|---------------|---------------------|
| `Board` | Grid state management | Rendering, input handling |
| `BlockShape` | Shape definition | Grid interaction, rendering |
| `GamePanel` | Visual rendering | Game logic, state mutation |
| `GameWindow` | Window setup | Rendering, logic |
| `DragAndDropHandler` | Input handling + game flow | Rendering, grid storage |

### 5. Separation of Concerns

The MVC split ensures that changing one layer doesn't break others:

- **Change the grid size?** Modify `Board.ROWS/COLS` and `GamePanel` layout constants. Controller and Model logic adapt automatically.
- **Add colors?** Modify `GamePanel` color constants only. No model or controller changes.
- **Add touch input?** Create a new `TouchHandler` controller. Model and View remain unchanged.
- **Switch to JavaFX?** Rewrite `GamePanel` and `GameWindow`. Model and Controller logic are portable.

---

## Coordinate Mapping System

### Two coordinate spaces exist:

1. **Pixel coordinates** — absolute position on the JPanel (x, y in pixels)
2. **Grid coordinates** — position on the 8x8 board (row, col as integers 0-7)

### Conversion formulas:

```java
// Pixel → Grid
gridCol = (pixelX - GRID_OFFSET_X) / CELL_SIZE;
gridRow = (pixelY - GRID_OFFSET_Y) / CELL_SIZE;

// Grid → Pixel
pixelX = GRID_OFFSET_X + col * CELL_SIZE;
pixelY = GRID_OFFSET_Y + row * CELL_SIZE;
```

### Visual mapping:

```
Panel Pixel Space                    Grid Space
┌────────────────────────────┐      ┌──────────────────┐
│ (0,0)                      │      │ (0,0)  (0,1) ... │
│    ┌─────────────────────┐ │      │ (1,0)  (1,1) ... │
│    │ (40,40) ←GRID_OFFSET│ │ ───▶ │ (2,0)  (2,1) ... │
│    │  ┌──┬──┬──┬──┬──┬──┬──┬──┐  │  ...              │
│    │  │  │  │  │  │  │  │  │  │  │ (7,0)  (7,1) ... │
│    │  ├──┼──┼──┼──┼──┼──┼──┼──┤  │                    │
│    │  │  │  │  │  │  │  │  │  │  └──────────────────┘
│    │  ├──┼──┼──┼──┼──┼──┼──┼──┤
│    │  ...                   │
│    │  └──┴──┴──┴──┴──┴──┴──┴──┘
│    │         GRID_WIDTH=400 │
│    └─────────────────────┘ │
│                             │
│    TRAY_Y = 470             │
│    ┌──┬──┬──┐               │
│    │T1│T2│T3│  ← tray blocks│
│    └──┴──┴──┘               │
└────────────────────────────┘
```

### Snap-to-grid algorithm (in DragAndDropHandler.mouseReleased):

```java
// 1. Calculate where the block's anchor (top-left) is in pixel space
int anchorPixelX = releaseX - dragOffsetX;
int anchorPixelY = releaseY - dragOffsetY;

// 2. Convert to grid coordinates (integer division floors for positive values)
int snapCol = (anchorPixelX - GRID_OFFSET_X) / CELL_SIZE;
int snapRow = (anchorPixelY - GRID_OFFSET_Y) / CELL_SIZE;

// 3. Validate bounds
boolean inBounds = snapRow >= 0 && snapRow < 8
                && snapCol >= 0 && snapCol < 8;

// 4. Validate placement (no overlaps)
boolean canPlace = board.canPlace(block, snapRow, snapCol);

// 5. Commit or reject
if (canPlace) {
    board.place(block, snapRow, snapCol);
}
```

---

## File Reference

| File | Lines | Key Methods |
|------|-------|-------------|
| `Main.java` | ~45 | `main()` — creates and wires MVC components |
| `Board.java` | ~130 | `isOccupied()`, `canPlace()`, `place()`, `isFull()`, `reset()` |
| `BlockShape.java` | ~150 | `getCellOffsets()`, `isFilled()`, `random()`, `getWidth()`, `getHeight()` |
| `GamePanel.java` | ~280 | `paintComponent()`, `drawGridLines()`, `drawOccupiedCells()`, `drawTrayBlocks()`, `drawDragPreview()` |
| `GameWindow.java` | ~45 | Constructor — sets up JFrame and adds GamePanel |
| `DragAndDropHandler.java` | ~280 | `mousePressed()`, `mouseDragged()`, `mouseReleased()`, `generateNewBlocks()` |

**Total:** ~930 lines of commented, documented Java source code.
