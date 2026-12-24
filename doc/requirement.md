# PuzzleGame Requirements

PuzzleGame is a 4×4 desktop sliding puzzle built with Java Swing. Slide tiles into the blank to restore one of two illustrations: a kitten flying a plane or a red panda exploring the ocean. Hold **A** during play to preview the selected picture.

**Current progress.** The application opens on the login screen. Login and Register navigate to separate windows. Login currently opens the game even when all fields are empty. Credential checks, verification code validation, and account creation are pending.

## 1. Current implementation

| Component | Current behavior |
| --- | --- |
| [Application entry point](../src/App.java) | Opens only the login window at startup. |
| [Game window](../src/ui/GameJFrame.java) | Displays a centered, always-on-top 603 × 680 window titled `PuzzleGame v1.0`. |
| Board | Shuffles the values 0–15 and displays 15 tiles with lowered bevel borders and one blank. Each value occurs once. |
| Menu bar | Players can select a puzzle, replay, log out, exit, or view the About dialog. |
| [Login](../src/ui/LoginJFrame.java) | Displays Name, Password, and Verification fields, a generated five-character code, and two navigation buttons. |
| [Registration](../src/ui/RegisterJFrame.java) | Opens a 488 × 500 window titled `Register Page`. The form and return action are pending. |

### Login screen

The fixed 488 × 430 content area uses [login.png](../image/login.png) at (0, 0). The window title bar sits outside this area. All coordinates below are in pixels.

| Control | Top-left corner | Size |
| --- | --- | --- |
| Name field | (200, 100) | 230 × 35 |
| Password field | (200, 160) | 230 × 35 |
| Verification input | (200, 220) | 120 × 35 |
| Generated code | (355, 220) | 100 × 35 |
| Login button | (104, 305) | 120 × 40 |
| Register button | (264, 305) | 120 × 40 |

Each new login window generates a code containing four letters and one digit. **Login** hides the form and opens the game. **Register** hides the form and opens the registration window. Neither action currently checks the input.

### Menu actions

| Menu item | Current behavior |
| --- | --- |
| `Game → Change Puzzle → 1 / 2` | Selects the flight or underwater scene, resets the counter, shuffles the board, and updates the A-key preview. |
| `Game → Replay` | Resets the counter and shuffles the selected puzzle in the same window, including after a win. |
| `Game → Log Out` | Hides the game and opens a new login window. No authenticated session exists yet. |
| `Game → Exit` | Ends the application, including all open windows. |
| `About us → account` | Opens a centered, modal 344 × 258 dialog showing the game title, version, developer email, and GitHub username. Close it to resume play. |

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
- **Replay:** The shuffle uses unrestricted swaps, so a new board can be unsolvable or already solved.
- **Verification code.** Both random bounds in `generateVerificationCode()` are 4. Only digits 0–3 can appear, and the fifth position is always a letter.
- **Window navigation.** Login and logout hide the previous window and create a new one. Repeated navigation can leave hidden windows in memory.

## 2. Board layout and assets

Run the application from the project root, `PuzzleGame/`. Positions are measured in pixels from the top-left corner of the content pane.

| Element | Asset or label | Size in pixels | Top-left corner |
| --- | --- | --- | --- |
| Frame | [background.png](../image/background.png), 32-bit RGBA | 508 × 560 | (39, 38) |
| Board | [puzzle1](../image/puzzle1/) or [puzzle2](../image/puzzle2/), 24-bit JPEG tiles | 105 × 105 per tile, 420 × 420 overall | (83, 134) |
| Preview | [Flight](../image/puzzle1/all.png) or [underwater](../image/puzzle2/all.png), 32-bit RGBA | 420 × 420 | (83, 134) |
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
- [x] **Victory input lock.** Ignore A and arrow keys after a win so the badge and final count remain visible.
- [ ] **Victory display.** Fill the blank with the missing piece or show the complete picture behind the badge.
- [ ] **Release build.** Disable the W shortcut outside development builds so players must solve the puzzle to win.
- [x] **Replay.** Reset the counter and redraw a shuffled board during play or after a win. The solvable-start requirement also applies to Replay.
- [x] **Exit.** Selecting `Game → Exit` closes the application.
- [x] **About dialog.** Show version and developer contact details without changing the board or move count.

## 4. Login and registration milestones

- [x] Start with the login screen only. Display the form, mask the password, and generate a code when the window opens.
- [x] Connect Login to the game and Register to the registration window.

### Verification code requirements

- [ ] Generate four English letters drawn from A–Z and a–z, with repetition allowed. Insert one digit from 0–9 at any of the five positions.
- [ ] Generate a new code when the player clicks the displayed code or submits an incorrect one.
- [ ] For blank input, show “Please enter the verification code.” For a mismatch, show “Incorrect verification code.” Keep the player on the login screen in both cases.
- [ ] Compare codes without regard to letter case. Only a match allows credential validation to proceed.

### Account flow

- [ ] Require a unique, nonempty username, a nonempty password, and matching password entries. Explain validation failures. Provide a way back to login and return there after successful registration.
- [ ] Open the game only after validating credentials. On failure, keep the login screen open and show an error.
- [ ] On logout, close the game and return to one login window. Reuse or dispose of inactive windows.
- [ ] Decide how to store accounts. Keep developer contact details separate from player credentials.

## 5. Manual acceptance tests

These are test cases, not recorded test results. For a fixed layout, set the array in the debugger before `initImage()` runs so the blank coordinates match the board.

| Scope | Action | Expected result |
| --- | --- | --- |
| Current | Run `App.main()` from the project root. | Only the login screen opens. The full background fits the content area. All fields, the five-character code, and both buttons are visible. |
| Current | Type a password, then select Register. | The password is masked. The login window hides and the registration window opens. |
| Current | Relaunch and select Login. | The game opens with 15 distinct tiles and a blank. This checks navigation only. |
| Current | Make a move, switch to puzzle 2, hold and release A, then repeat with puzzle 1. | Each switch resets the count to zero. The tiles and preview match the selected scene. |
| Next | Test digit 9 in the last position with `AbCd9`. Enter `aBcD9`. | The generator supports this layout and the comparison accepts the case variation. |
| Next | Submit a blank code, then a wrong code. Click the displayed code. | Both submissions block login with the appropriate message. A mismatch and a click each trigger fresh generation. |
| Current | On an unsolved board with the blank at the top left, release →, ↓, ←, then ↑. | The blank returns to its starting cell. Each move slides one tile and the counter increases by four in total. |
| Current | On an unsolved board, press an outward arrow at each edge. | The board and count stay unchanged. No tile wraps to another row. |
| Current | Make a move, hold A, then release A. | The entire picture fits inside the frame. The same shuffled layout and blank return. |
| Next | Hold A and tap a valid arrow before releasing A. | The preview stays visible until A is released. Neither the board nor the count changes. |
| Current | Start a game, make one valid move, then release W. | The counter goes from 0 to 1 and stays at 1. The badge appears and arrow keys stop moving tiles. |
| Current | Set the first row to `1 0 2 3`, all other rows to their target values, and the count to 7. Release ←, then →. | The first move solves the board. The badge appears with `Steps: 8`. The second key leaves the board and count unchanged. |
| Current | Win, then press and release A and an arrow key. | The badge, final count, and board remain unchanged. |
| Current | Make a move and select `Game → Replay`. Then release W and select Replay again. | Both actions redraw the board in the same window with `Steps: 0`. An unsolved board has no badge and accepts moves. |
| Current | Open `About us → account` during play. Try to move a tile, then close the dialog. | The dialog shows the title, version, email, and GitHub username. The board and counter stay unchanged. |
| Current | Select `Game → Log Out`. | The game hides and a new login window appears. Check for duplicate login windows separately. |
| Next | Start a game and replay several times. | Every board starts unsolved and can be completed using legal moves. |
| Next | Record the legal shuffle moves and play their inverses in reverse order. | The board returns to the winning position. |
| Current | Select `Game → Exit`. | All application windows close and the process ends. |
| Later | Register, try an incorrect password, sign in correctly, then log out. | Incorrect credentials keep the user on the login screen. Successful login opens the game. Only one login window remains after logout. |
