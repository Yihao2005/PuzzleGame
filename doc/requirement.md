# PuzzleGame Requirements

PuzzleGame is a 4×4 desktop sliding puzzle built with Java Swing. Players slide tiles into a blank space to restore an illustration of a kitten flying a plane. Hold **A** to see the complete picture.

**Current progress.** The game counts successful moves, detects a solved board, and displays a victory badge. The shuffle can still produce unsolvable boards. Replay and menu actions are pending.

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
| Hold A during play | Stays in place | The full picture replaces the board and hides the counter | — |
| Release A during play | Stays in place | The board and counter return | — |

An arrow at a blocked edge leaves the board and counter unchanged. Pressing and releasing A alone during play preserves the tile order and move count.

### Move counter and victory

- The counter starts at `Steps: 0`. Each legal arrow-key release adds one step, including the winning move. Shuffling does not add steps.
- When the board matches the target, the game draws the **YOU WIN!** badge over the tiles. The top-left cell remains blank. The final count stays visible and further arrow keys cannot move tiles.
- **W shortcut.** Releasing W during play immediately sets the board to the winning position without adding a step. Use this to inspect the badge. Test the final move separately to verify counting. The shortcut is currently available to all players.

### Known issues

- **During play:** Hold A and release a valid arrow key. The tile moves, the count increases, and the preview closes before A is released.
- **After victory:** Press and release A. The preview replaces the badge and counter. The early return in `keyReleased()` prevents the victory screen from being restored.

## 2. Board layout and assets

Run the application from the project root, `PuzzleGame/`. Positions are measured in pixels from the top-left corner of the content pane.

| Element | Asset or label | Size in pixels | Top-left corner |
| --- | --- | --- | --- |
| Frame | [background.png](../image/background.png), 32-bit RGBA | 508 × 560 | (39, 38) |
| Board | [puzzle1](../image/puzzle1/), 24-bit JPEG tiles | 105 × 105 per tile, 420 × 420 overall | (83, 134) |
| Preview | [all.png](../image/puzzle1/all.png), 32-bit RGBA | 420 × 420 | (83, 134) |
| Victory badge | [win.png](../image/win.png), 32-bit RGBA | 197 × 73 | (203, 283) |
| Move counter | `Steps: <count>` | 100 × 20 | (50, 15) |

The array index is `row * 4 + col`. Both coordinates start at zero. The tile's top-left corner is `(83 + 105 * col, 134 + 105 * row)`. The frame stays behind the board and preview.

### Tile IDs and winning position

The current renderer skips `0` and loads `(id + 1).jpg` for every other value. ID 1 displays `2.jpg`, and ID 15 displays `16.jpg`. The omitted tile is `1.jpg`, the top-left piece of the illustration.

The `victory()` method uses `Arrays.equals(data, win)` to compare all 16 tile IDs in row order. The blank belongs in the top-left corner. The target array is shown below.

```text
 0   1   2   3
 4   5   6   7
 8   9  10  11
12  13  14  15
```

## 3. Gameplay milestones

- [ ] **Solvable start.** Shuffle from the winning position using legal moves. Continue if the result is already solved. Exclude shuffle moves from the player's count.
- [x] **Move counter.** Count each successful slide once, including the final slide. Ignore blocked moves.
- [ ] **Preview protection.** While A is held, ignore arrow input and keep the preview visible. Releasing A restores the exact board and move count from before the preview.
- [x] **Win detection.** Check the entire board, show the badge and final count, and lock movement.
- [ ] **Victory display.** Show the complete picture behind the badge and keep the final count visible. Ignore A after victory so the result stays on screen.
- [ ] **Release build.** Disable the W shortcut outside development builds so players must solve the puzzle to win.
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
| Current | On an unsolved board with the blank at the top left, release →, ↓, ←, then ↑. | The blank returns to its starting cell. Each move slides one tile and the counter increases by four in total. |
| Current | On an unsolved board, press an outward arrow at each edge. | The board and count stay unchanged. No tile wraps to another row. |
| Current | Make a move, hold A, then release A. | The entire picture fits inside the frame. The same shuffled layout and blank return. |
| Next | Hold A and tap a valid arrow before releasing A. | The preview stays visible until A is released. Neither the board nor the count changes. |
| Current | Start a game, make one valid move, then release W. | The counter goes from 0 to 1 and stays at 1. The badge appears and arrow keys stop moving tiles. |
| Current | Set the first row to `1 0 2 3`, all other rows to their target values, and the count to 7. Release ←, then →. | The first move solves the board. The badge appears with `Steps: 8`. The second key leaves the board and count unchanged. |
| Next | Win, then press and release A. | The completed image, badge, and final count remain visible throughout. |
| Next | Select `Replay` during play and again after winning. | Each new board is unsolved with zero moves. The win message disappears and movement works. |
| Next | Record the legal shuffle moves and play their inverses in reverse order. | The board returns to the winning position. |
| Next | Select `Game → Exit`. | All application windows close and the process ends. |
| Later | Register, try an incorrect password, sign in correctly, then log out. | Incorrect credentials keep the user on the login screen. Successful login opens the game. Only one login window remains after logout. |
