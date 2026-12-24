# PuzzleGame Requirements

PuzzleGame is a 4×4 desktop puzzle game built with Java Swing. The player's goal is to rearrange the shuffled tiles to restore the illustration of a kitten flying a plane.

**Current status.** The application shuffles and displays all 16 tiles inside a decorative frame. Players cannot yet move tiles or complete a game. The implementation summary below reflects the source code. The manual acceptance tests have not yet been run.

## 1. Current implementation

| Component | Implemented | Still needed |
| --- | --- | --- |
| [Application entry point](../src/App.java) | Launches the login, registration, and game windows in sequence at startup | Switch between windows in response to user actions |
| [Game window](../src/ui/GameJFrame.java) | Displays a centered, always-on-top 603 × 680 window titled `PuzzleGame v1.0` | Display the game status and move count |
| Board | `initData()` shuffles tile IDs 1–16. `initImage()` places the tiles row by row and adds a lowered bevel border to each tile. | Add a blank space, support movement, guarantee solvable starting positions, and detect wins |
| Menu bar | `Game` contains `Replay`, `Log Out`, and `Exit`. `About us` contains `account`. | Handle menu selections |
| [Login](../src/ui/LoginJFrame.java) and [registration](../src/ui/RegisterJFrame.java) | Creates a 488 × 430 login window and a 488 × 500 registration window | Add forms, validate input, and verify credentials |

## 2. Board layout and image assets

Set the working directory to the project root, `PuzzleGame/`, so the relative image paths resolve correctly. All dimensions and coordinates below are in pixels. The origin is the top-left corner of the game window's content pane.

| Element | Asset | Dimensions | Top-left corner |
| --- | --- | --- | --- |
| Background | [background.png](../image/background.png), 32-bit RGBA | 508 × 560 | (39, 38) |
| Tiles | `1.jpg` through `16.jpg` in [puzzle1](../image/puzzle1/), 24-bit color | 105 × 105 per tile, 420 × 420 overall | (83, 134) |

Rows and columns start at zero. For a tile at `(row, col)`, use the array index `row * 4 + col` and the screen position `(83 + 105 * col, 134 + 105 * row)`. Keep the background behind the tiles. Refreshing the board must neither obscure tiles nor leave duplicate images on screen.

## 3. Proposed next milestone — a playable sliding puzzle

**Gameplay decision pending.** The rules below assume a classic sliding puzzle with 15 numbered tiles and one blank space. The current implementation displays all 16 tiles. A version that lets players swap any two tiles would need separate selection and swapping rules.

### 3.1 Starting and restarting a game

- Represent the blank space with `0`. Never load `0.jpg`. Use each tile ID from 1 through 15 exactly once and reserve `16.jpg` for the completed picture.
- Start from the solved layout below and make a sequence of random legal moves. If the board ends up solved, continue shuffling. Every starting position is solvable because the player can reverse the shuffle moves.
- Start the move counter at zero. Exclude shuffle moves from the count. Selecting `Game → Replay` generates a new solvable, unsolved board, resets the counter, and clears the win message.

The solved layout reads from left to right, top to bottom.

```text
 1   2   3   4
 5   6   7   8
 9  10  11  12
13  14  15   0
```

### 3.2 Movement and move counting

- Each arrow key indicates **the direction the tile moves**. For example, pressing ← slides the tile immediately to the right of the blank one space to the left.
- Only a tile directly above, below, or beside the blank can move into it. Diagonal moves, wrapping between rows, and moves beyond the board are invalid.
- After a valid move, update the array and display together, then increment the counter by one. Invalid input leaves both the board and the counter unchanged.

### 3.3 Winning and exiting

- After every valid move, compare all 16 positions with the solved layout. When they match, display `16.jpg` in the bottom-right corner and show a win message with the final move count.
- Once the player wins, ignore arrow keys and keep `Replay` and `Exit` available.
- Selecting `Game → Exit` closes the game and ends the application.

## 4. Proposed later milestone — accounts and window navigation

Implement this flow after a full game is playable. Account storage and the content of `About us → account` remain undecided.

- Show only the login window at startup. Let users open registration from the login window and return to login from registration.
- During registration, require a nonempty username and password, matching password entries, and an unused username. Explain any validation failure. Return to login after successful registration.
- Open the game after successful login. If authentication fails, display an error and keep the login window open.
- Selecting `Game → Log Out` closes the current game and returns to login without creating duplicate windows.

## 5. Manual acceptance checklist

| Test | Action | Expected result |
| --- | --- | --- |
| Current interface | Run `App.main()` from the project root and inspect the game window. | Each of the 16 tiles appears once in a 4×4 grid aligned with the background frame. |
| New game | Start a game and select `Replay` several times. | Each board has one blank and 15 distinct tiles. The puzzle starts unsolved with zero moves. |
| Valid move | Place the blank in the top-left corner and press ←. | The tile to its right slides left. The blank moves to the second column of the first row. The counter increases by one. |
| Row boundary | Place the blank at the right end of the first row and press ←. | The first tile of the second row stays in place. The board and move count remain unchanged. |
| Win | Solve the first three rows, set the last row to `13 14 0 15`, and press ←. | Tile 15 slides left. The final move counts, the full picture appears, and the win message shows the final count. |
| Replay after a win | Press an arrow key after winning, then select `Replay`. | The arrow key has no effect until the new game starts. Replay restores movement, resets the counter to zero, and clears the win message. |
| Account flow | Register, try an incorrect password, log in with the correct password, then select `Log Out`. | The incorrect password blocks access. The correct password opens the game. Only the login window remains after logout. |
