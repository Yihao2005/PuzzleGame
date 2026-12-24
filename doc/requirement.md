# PuzzleGame Requirements

PuzzleGame is a 4×4 desktop sliding puzzle built with Java Swing. Players slide tiles into a blank space to restore an illustration of a kitten flying a plane. Hold **A** to see the complete picture.

**Current progress.** Players can move the blank in four directions and preview the picture. The shuffle can still produce unsolvable boards. The game does not yet count moves, recognize a win, or restart from the menu.

## 1. Current implementation

| Component | Current behavior |
| --- | --- |
| [Application entry point](../src/App.java) | Opens the login, registration, and game windows at startup. Focus the game window to use the keyboard. |
| [Game window](../src/ui/GameJFrame.java) | Displays a centered, always-on-top 603 × 680 window titled `PuzzleGame v1.0`. |
| Board | Shuffles the values 0–15 and displays 15 tiles with lowered bevel borders and one blank. Each value occurs once. |
| Menu bar | `Game` contains `Replay`, `Log Out`, and `Exit`. `About us` contains `account`. The items have no action handlers yet. |
| [Login](../src/ui/LoginJFrame.java) and [registration](../src/ui/RegisterJFrame.java) | The 488 × 430 login window and 488 × 500 registration window have no forms or validation yet. |

### Keyboard controls

The arrows indicate **where the blank moves**. Each arrow takes effect on release. Only the adjacent tile in that direction can slide into the blank.

| Input | Blank moves | Tile moves | Blocked when the blank is at |
| --- | --- | --- | --- |
| ← | Left | Right | Left edge |
| → | Right | Left | Right edge |
| ↑ | Up | Down | Top edge |
| ↓ | Down | Up | Bottom edge |
| Hold A | Stays in place | The full picture replaces the board | — |
| Release A | Stays in place | The board returns | — |

An arrow at a blocked edge leaves the board unchanged. Pressing and releasing A alone preserves the tile order. **Known issue:** releasing a valid arrow while holding A can still move a tile and dismiss the preview early.

## 2. Board layout and assets

Run the application from the project root, `PuzzleGame/`. Positions are measured in pixels from the top-left corner of the content pane.

| Element | Asset | Size in pixels | Top-left corner |
| --- | --- | --- | --- |
| Frame | [background.png](../image/background.png), 32-bit RGBA | 508 × 560 | (39, 38) |
| Board | [puzzle1](../image/puzzle1/), 24-bit JPEG tiles | 105 × 105 per tile, 420 × 420 overall | (83, 134) |
| Preview | [all.png](../image/puzzle1/all.png), 32-bit RGBA | 420 × 420 | (83, 134) |

The array index is `row * 4 + col`. Both coordinates start at zero. The tile's top-left corner is `(83 + 105 * col, 134 + 105 * row)`. The frame stays behind the board and preview.

### Tile IDs and proposed winning position

The current renderer skips `0` and loads `(id + 1).jpg` for every other value. ID 1 displays `2.jpg`, and ID 15 displays `16.jpg`. The omitted tile is `1.jpg`, the top-left piece of the illustration.

Use the following **array values** for the win check if this mapping is retained. The blank belongs in the top-left corner. The numbers below are tile IDs, not JPEG filenames.

```text
 0   1   2   3
 4   5   6   7
 8   9  10  11
12  13  14  15
```

## 3. Next milestone — a complete game

- [ ] **Solvable start.** Shuffle from the winning position using legal moves. Continue if the result is already solved. Exclude shuffle moves from the player's count.
- [ ] **Move counter.** Start at zero. Add one for each successful slide. Blocked moves, unrelated keys, and previews leave the count unchanged.
- [ ] **Preview protection.** While A is held, ignore arrow input and keep the preview visible. Releasing A restores the exact board and move count from before the preview.
- [ ] **Win detection.** After each successful slide, compare all 16 values with the target. Count the final move, show `all.png` with the final count and a win message, and disable further movement.
- [ ] **Replay.** Allow `Game → Replay` during play and after a win. Generate a solvable, unsolved board, reset the count, clear the preview and win message, and restore keyboard control.
- [ ] **Exit.** Selecting `Game → Exit` closes the application.

## 4. Later milestone — accounts and navigation

- Launch only the login window. Let users open registration and return to login.
- Require a unique, nonempty username, a nonempty password, and matching password entries. Explain validation failures. Return to login after successful registration.
- Open the game after successful login. Keep the login window open and display an error if authentication fails.
- Selecting `Game → Log Out` closes the game and returns to a single login window.
- Decide how accounts will be stored and what `About us → account` should display.

## 5. Manual acceptance tests

These are test cases, not recorded test results. For a fixed layout, set the array in the debugger before `initImage()` runs so the blank coordinates match the board.

| Scope | Action | Expected result |
| --- | --- | --- |
| Current | Run `App.main()` from the project root. | The frame surrounds 15 distinct tiles and one blank. No images overlap. |
| Current | With the blank at the top left, release →, ↓, ←, then ↑. | The blank visits the top-right, bottom-right, and bottom-left cells of the upper-left 2×2 area, then returns to its starting cell. Each move slides one tile. |
| Current | At each edge, press the arrow pointing out of the board. | No tile moves, wraps to another row, or causes an exception. |
| Current | Make a move, hold A, then release A. | The entire picture fits inside the frame. The same shuffled layout and blank return. |
| Next | Hold A and tap a valid arrow before releasing A. | The preview stays visible until A is released. Neither the board nor the count changes. |
| Next | Start a game, make one valid move, then try a blocked move at an edge. | Only valid slides increase the counter. Shuffle moves are excluded. |
| Next | Set the first row to `1 0 2 3` and all other rows to their target values. Release ←. | The blank moves left. The game counts the winning move, shows the full picture and final count, and ignores further arrows. |
| Next | Select `Replay` during play and again after winning. | Each new board is unsolved with zero moves. The win message disappears and movement works. |
| Next | Record the legal shuffle moves and play their inverses in reverse order. | The board returns to the winning position. |
| Next | Select `Game → Exit`. | All application windows close and the process ends. |
| Later | Register, try an incorrect password, sign in correctly, then log out. | Incorrect credentials keep the user on the login screen. Successful login opens the game. Only one login window remains after logout. |
