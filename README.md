# Block Blast

Block puzzle game built with Java Swing. Place block shapes on an 8x8 grid to fill rows and columns.

## How to Compile and Run

### Prerequisites
- Java JDK 8 or later

### Build
```bash
./build.sh
```
Compiles all `.java` files in `src/` and outputs `.class` files to `bin/`.

### Run
```bash
./run.sh
```
Runs the game. Automatically builds if `bin/` doesn't exist.

### Manual
```bash
javac -d bin -sourcepath src src/com/blockblast/Main.java
java -cp bin com.blockblast.Main
```

---

## Project Structure

```
src/com/blockblast/
├── Main.java                          Entry point, MVC wiring
├── model/
│   ├── Board.java                     8x8 grid state, placement, line clearing
│   └── BlockShape.java                Block piece definitions and random generation
├── view/
│   ├── GamePanel.java                 All rendering (grid, blocks, tray, ghost)
│   └── GameWindow.java                JFrame wrapper
└── controller/
    └── DragAndDropHandler.java        Mouse input, drag state, game logic
```

---

## File Functions

### `Main.java`
Entry point. Creates Board (Model), GamePanel + GameWindow (View), and DragAndDropHandler (Controller) on the Swing Event Dispatch Thread, then wires them together.

### `model/Board.java`
Manages the 8x8 grid. Tracks cell occupancy and color. Provides methods to validate placement (`canPlace`), commit placement (`place`), check/reset the grid, manage score, and clear full rows/columns.

### `model/BlockShape.java`
Defines block pieces as 2D boolean patterns with a color. Contains 9 shape templates (single, 2-block, 3-block, L, reverse L, square, T). Provides `random()` to generate shapes from the pool.

### `view/GamePanel.java`
Custom JPanel that renders the entire game: title, score, grid background, empty cells, occupied cells, tray blocks, drag preview with ghost indicator, and reset button. Reads state from Board and DragAndDropHandler but never modifies them.

### `view/GameWindow.java`
Thin JFrame wrapper. Sets window title, size, close behavior, and centers on screen.

### `controller/DragAndDropHandler.java`
Handles all mouse input. Manages drag state (IDLE/DRAGGING), validates block placement against the Board, commits valid placements, clears lines, manages the tray of 3 blocks, detects game over, and shows a styled game-over dialog with play-again option.

---

## Game Flow

```
Main creates all components and wires them
         │
         ▼
┌─ DragAndDropHandler ─────────────────────┐
│  Generates 3 random tray blocks          │
│  Attaches mouse listeners to GamePanel   │
└───────────────┬──────────────────────────┘
                │
    ┌───────────▼───────────┐
    │     IDLE (waiting)    │
    └───────────┬───────────┘
                │ mousePressed on tray block
                ▼
    ┌───────────▼───────────┐
    │      DRAGGING         │
    │  Block follows cursor │◄─── mouseDragged (updates position)
    │  Ghost shows preview  │     GamePanel repaints each frame
    └───────────┬───────────┘
                │ mouseReleased
                ▼
    ┌───────────────────────────┐
    │ Snap-to-grid calculation  │
    │ Board.canPlace() check    │
    └─────┬─────────────┬──────┘
          │             │
     VALID            INVALID
          │             │
          ▼             ▼
    Board.place()    Block returns
    Score += 10*cells  to tray
    Clear full rows/cols
    Score += 80*cleared
    Remove from tray
    Refill if empty
    Check game over
          │             │
          └──────┬──────┘
                 ▼
          Back to IDLE
```

---

## Key Concepts

**Snap-to-grid**: When a block is released, its top-left corner (anchor) is converted from pixel coordinates to grid coordinates via `(pixel - GRID_OFFSET) / CELL_SIZE`.

**Line clearing**: After each placement, full rows and full columns are independently detected and cleared. Each cleared line awards 80 points.

**Game over**: When no remaining tray block can be placed anywhere on the grid, the game ends with a dialog showing the final score and a play-again button.
