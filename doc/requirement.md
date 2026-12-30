# PuzzleGame Requirements

PuzzleGame is a 4×4 desktop sliding puzzle built with Java Swing. Slide tiles into the blank to restore one of two illustrations: a kitten flying a plane or a red panda exploring the ocean. Hold **A** during play to preview the selected picture.

**Current progress.** Players can register, sign in, log out, and sign in again after restarting the application. All 14 manual account and navigation checks passed in Stage 6.6.5. See [the acceptance results](#51-account-and-navigation-results).

## 1. Current implementation

| Component | Current behavior |
| --- | --- |
| [Application entry point](../src/App.java) | Loads saved accounts through one shared UserService and opens the login window on the Swing event dispatch thread. |
| [Game window](../src/ui/GameJFrame.java) | Displays a centered, always-on-top 603 × 680 window titled `PuzzleGame v1.0`. |
| Board | Shuffles the values 0–15 and displays 15 tiles with lowered bevel borders and one blank. Each value occurs once. |
| Menu bar | Players can select a puzzle, replay, log out, exit, or view the About dialog. |
| [Login](../src/ui/LoginJFrame.java) | Checks required fields, the displayed verification code, and the username and password before opening the game. |
| [Registration](../src/ui/RegisterJFrame.java) | Checks matching passwords and submits the form to UserService. Successful registration saves the account and returns to login. |

### Login screen

The fixed 488 × 430 content area uses [login.png](../image/login.png) at (0, 0). The window title bar sits outside this area. All coordinates below are in pixels.

| Control | Top-left corner | Size |
| --- | --- | --- |
| Name field | (200, 100) | 230 × 35 |
| Password field | (200, 160) | 176 × 35 |
| Show password | (378, 160) | 52 × 35 |
| Verification input | (200, 220) | 120 × 35 |
| Generated code | (355, 220) | 100 × 35 |
| Login button | (104, 305) | 120 × 40 |
| Register button | (264, 305) | 120 × 40 |

Each login window generates a five-character code. **Login** first checks for missing input, then compares the code without regard to letter case. A wrong code clears the verification field and generates another code. The game opens only when the username and password match the same user exactly. **Register** opens the registration form without requiring login details.

### Registration screen

The window uses a fixed 680 × 500 content area. It calls `pack()` before centering the window. The [background](../image/register/background.png) includes the flight illustration and field outlines. The transparent input fields have 12 pixels of horizontal padding.

| Control | Top-left corner | Size | Error label position |
| --- | --- | --- | --- |
| Username | (340, 122) | 300 × 40 | (340, 163) |
| Password | (340, 210) | 246 × 40 | (340, 251) |
| Show password | (586, 210) | 52 × 40 | — |
| Confirm Password | (340, 298) | 246 × 40 | (340, 339) |
| Show confirmation | (586, 298) | 52 × 40 | — |
| Create account | (340, 373) | 300 × 46 | — |
| Back to login | (340, 432) | 300 × 36 | — |

Both password fields mask input. Each error label measures 300 × 19 pixels. The primary button uses separate [default](../image/register/button.png), [hover](../image/register/hover.png), and [pressed](../image/register/pressed.png) images.

- **Create account** flags all missing fields together. The form checks that both passwords match before the service validates the username and checks for duplicates.
- **Success** saves the username and password hash, then returns to a single login window. Invalid input or a duplicate username leaves the registration window open with a field error.
- **Back to login** returns without validating the form or creating a user.

### Menu actions

| Menu item | Current behavior |
| --- | --- |
| `Game → Change Puzzle → 1 / 2` | Selects the flight or underwater scene, resets the counter, shuffles the board, and updates the A-key preview. |
| `Game → Replay` | Resets the counter and shuffles the selected puzzle in the same window, including after a win. |
| `Game → Log Out` | Disposes of the game window and opens a fresh login form using the same UserService. Signing in again starts puzzle 1 with zero steps. |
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
- **UI responsiveness.** Registration and login still run password processing on the Swing event dispatch thread. File writes during registration can also delay UI updates.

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

### 4.1 Login and account navigation

- [x] Open only the login screen at startup and display errors beside the relevant fields.
- [x] Generate four English letters and one digit from 0–9. Allow the digit in any of the five positions.
- [x] Reject blank or incorrect codes, accept case variations, and regenerate the code after a mismatch.
- [x] Verify credentials through `UserService.loginUser()`. Show “Incorrect username or password!” for both an unknown username and an incorrect password.
- [x] Verify that a newly registered player can sign in, log out, and sign in again during the same run and after a restart.

### 4.2 Registration and username uniqueness

- [x] Validate required fields and matching passwords. Allow cancellation without creating an account.
- [x] Reject duplicate usernames with “Username already exists!” and preserve the original account. Comparison is case-sensitive and preserves surrounding spaces.

### 4.3 Hold to reveal a password

The login password, registration password, and confirmation field each have their own [Show button](../src/ui/PasswordRevealButton.java).

- [x] Mask all three fields by default. Holding Show reveals only its associated field.
- [x] Restore the original mask when the player releases the button or drags the pointer outside it. Moving back inside while still pressed reveals the text again.
- [x] Cancel the press when the window loses focus. Returning to the window leaves the field masked until the next press.
- [x] Preserve the entered text throughout. Showing a password never submits the form.

### 4.4 Account storage

- [x] **Stage 6.1** [User](../src/domain/User.java) holds a username and password hash in final fields. `toFileString()` produces `username|passwordHash`. Debug output includes only the username.
- [x] **Stages 6.2.1–6.2.3** [UserDao](../src/dao/UserDao.java) accepts a custom file or defaults to `data/users.txt`. Both constructors share initialization. Create missing directories and files, preserve existing records, and reject a directory as the target or a regular file as its parent.
- [x] **Stage 6.2.4** Append one record per line and read records using buffered UTF-8 I/O.
- [x] **Stage 6.2.5** Require exactly one `|`, a nonblank username, and a valid stored hash. Skip malformed records and continue reading later records.

`saveUser()` writes the supplied value unchanged. Callers must hash passwords before saving. The loader skips old plaintext records.

### 4.5 Password hashing and verification

[PasswordUtil](../src/util/PasswordUtil.java) accepts passwords as `char[]`. The stored value contains four fields separated by dollar signs.

```text
PBKDF2WithHmacSHA256$600000$<Base64 salt>$<Base64 hash>
```

- [x] Generate a fresh 16-byte salt with `SecureRandom` for each call to `hashPassword()`.
- [x] Derive a 256-bit key using PBKDF2 with HMAC-SHA256 and 600,000 iterations. Encode the salt and derived key separately in Base64.
- [x] Share `parseHash()` between `isValidHashFormat()` and `verifyPassword()`. Reject malformed records, unsupported algorithms or iteration counts, invalid Base64, and incorrect decoded lengths. A private `ParsedHash` record carries the iteration count, salt, and expected hash.
- [x] Reject null or empty password arrays during verification.
- [x] Recompute the hash using the stored salt and compare the bytes with `MessageDigest.isEqual()`.

### 4.6 Automated password tests

Run [PasswordUtilTest](../test/util/PasswordUtilTest.java) with JUnit Jupiter 5.13.4. The suite tests `PasswordUtil` independently of the Swing screens and file storage.

| Nested test class | Behavior checked | Passed |
| --- | --- | ---: |
| `HashPasswordTests` | Check the four fields, algorithm, iteration count, and encoded lengths. Hash the same password twice and verify that both distinct results match it. | 2 |
| `VerifyPasswordTests` | Check matching, incorrect, and case-sensitive inputs, null and empty password arrays, and null or blank stored values. | 13 |
| `InvalidStoredHashTests` | Reject malformed records, unsupported algorithms, invalid iteration counts, empty fields, invalid Base64, and incorrect decoded lengths. | 10 |

**Stage 5.7.5 completed.** All 25 invocations passed after removing overlapping cases from the original 36.

- [x] Consolidate password cases with `@MethodSource`. Use `@NullAndEmptySource` and `@ValueSource` for boundary cases.
- [x] Extract shared test constants and use `createModifiedHash()` to replace one field in a valid record.
- [x] Group tests by behavior with `@Nested` and run all three groups together.

### 4.7 Automated storage tests (Stage 6.2.6)

[UserDaoTest](../test/dao/UserDaoTest.java) uses JUnit Jupiter's `@TempDir` and the custom file constructor to isolate each test from local accounts.

**Stage 6.2.6.1 completed.** All five tests in `FileInitializationTests` passed.

- [x] Create an empty regular file when the target is missing.
- [x] Create missing parent directories before creating the file.
- [x] Preserve the exact contents of an existing file.
- [x] Throw `IOException` when the target path is a directory.
- [x] Throw `IOException` when the parent path is a regular file.

**Stage 6.2.6.2 completed.** All seven save cases passed. The tests read the file directly with `Files.readAllLines()` and UTF-8 so that the assertions are independent of `loadUsers()`.

- [x] Save one user and check that the file contains exactly one `username|passwordHash` record.
- [x] Save two users in sequence and verify that both records appear on separate lines in insertion order.
- [x] Preserve all five username samples in a parameterized test (`张三`, `山田太郎`, `José`, `😀`, and `Alice张三`).

**Stage 6.2.6.3 completed.** All eight cases in `LoadUserTests` passed.

- [x] Return an empty list for an empty file.
- [x] Load single and multiple records, preserving file order and each username’s associated hash.
- [x] Read all five Unicode username samples from UTF-8 files.

**Stage 6.2.6.4 completed.** All 16 cases in `RecordValidationTests` passed.

- [x] Skip malformed records, blank usernames, and invalid password hashes.
- [x] Keep valid accounts on both sides of a malformed record in their original order.

### 4.8 User service (Stage 6.3)

[UserService](../src/service/UserService.java) loads accounts once at startup. The login, registration, and game windows share the same service instance.

- [x] **6.3.1** Accept a `UserDao` through the constructor, load the user list once, and propagate any `IOException` to the caller.
- [x] **6.3.2–6.3.3** Use `findUserByUsername()` for exact, case-sensitive lookup. Expose `usernameExists()` without exposing the list. Preserve surrounding spaces.
- [x] **6.3.4** Reject null or blank usernames and names containing a pipe (`|`), carriage return (`\r`), or line feed (`\n`). Allow Unicode and spaces in otherwise valid names.
- [x] **6.3.5** Verify initialization, username lookup, and validation in [UserServiceTest](../test/service/UserServiceTest.java) using a separate temporary directory for each invocation.

| Test group | Behavior verified | Passed |
| --- | --- | ---: |
| `ServiceInitializationTests` | Initialize from empty and populated files and find previously saved users. | 2 |
| `UsernameExistenceTests` | Match usernames exactly, including case, surrounding spaces, and Unicode. Return false for missing, null, or blank names. | 19 |
| `UsernameValidationTests` | Accept ordinary and Unicode names. Reject null or blank names, field separators, and line breaks, including CRLF. | 31 |

At the Stage 6.3.5 checkpoint, all 113 JUnit invocations passed across `UserServiceTest` (52), `UserDaoTest` (36), and `PasswordUtilTest` (25).

### 4.9 Authentication and Swing integration

- [x] **6.4 Registration.** `registerUser()` rejects invalid usernames, empty passwords, and duplicates. It hashes the password, saves the record, and only then adds the user to memory. [RegistrationResult](../src/service/RegistrationResult.java) distinguishes success from each validation failure.
- [x] **6.5 Login.** `loginUser()` looks up the exact username and calls `PasswordUtil.verifyPassword()` with the stored hash. The application has no built-in test account.
- [x] **6.6.1–6.6.2 Startup.** Create one DAO and service in `App`. Pass the same service through all window constructors.
- [x] **6.6.3 Registration form.** Show “Please confirm your password!” for missing confirmation. Handle each registration result and open login only on success or explicit cancellation.
- [x] **6.6.4 Login form.** Validate the verification code before authentication. Pass the password as a character array and clear that array in `finally`.
- [x] **6.6.5 Navigation.** Dispose of the previous window on each transition. Log out without losing saved accounts or carrying game progress into the next session.

### 4.10 Remaining work

- [ ] **6.6.6** Clean up unused imports and temporary password arrays.
- [ ] **6.6.7** Use `SwingWorker` for slow authentication and persistence operations. Prevent repeat submissions while a request is running.
- [ ] **6.7** Improve error reporting for startup, file access, and password processing failures.
- [ ] **6.8** Run final acceptance checks after the remaining UI changes.
- [ ] **6.9** Add automated service tests for registration and login.
- [ ] Let players click the displayed verification code to generate another one.

## 5. Manual acceptance tests

### 5.1 Account and navigation results

**Stage 6.6.5 · 14/14 passed.** The developer completed these checks manually. The JUnit totals in section 4.8 cover a separate test run.

| ID | Action | Observed result | Status |
| --- | --- | --- | --- |
| T01 | Submit an empty registration form. | All three errors appeared. No record was added. | Pass |
| T02 | Enter mismatched passwords. | The confirmation error appeared and registration stopped. | Pass |
| T03 | Include a pipe in the username. | The form rejected the username and stayed open. | Pass |
| T04 | Register a new account. | One login window opened. One new record contained the username and a four-field hash with no plaintext password. | Pass |
| T05 | Register the same username with a different password. | The duplicate was rejected. The original credentials remained valid. | Pass |
| T06 | Submit a wrong verification code. | The field cleared, the code refreshed, and the game stayed closed. | Pass |
| T07 | Enter an incorrect password with a valid code. | Login showed the credential error and stayed open. | Pass |
| T08 | Enter an unknown username with a valid code. | Login showed the same credential error. | Pass |
| T09 | Sign in with valid credentials and code. | The game opened with 15 tiles, one blank, and zero steps. | Pass |
| T10 | Switch to puzzle 2, make moves, and log out. | The game closed and a fresh login form appeared with a new code. | Pass |
| T11 | Sign in again. | Puzzle 1 opened with a freshly initialized board and zero steps. | Pass |
| T12 | Open registration and return to login five times. | Only one main window remained visible. Each form reset and no unhandled exceptions appeared. | Pass |
| T13 | Exit the process, restart, and sign in with the saved account. | Login succeeded without creating a duplicate record. | Pass |
| T14 | Try registering the same username after restart. | The duplicate was rejected and the original password still worked. | Pass |

### 5.2 Additional manual checks

These scenarios have no recorded result in the T01–T14 run. “Current” describes implemented behavior and “Next” describes planned behavior. For a fixed layout, set the array in the debugger before `initImage()` runs so the blank coordinates match the board.

| Scope | Action | Expected result |
| --- | --- | --- |
| Current | Run `App.main()` from the project root. | Only the login screen opens. The full background fits the content area. All fields, the five-character code, and both buttons are visible. |
| Current | Type a password, then select Register. | The password is masked. The login window closes and the registration window opens. |
| Current | Submit an empty login form. | All three fields show errors. The game stays closed. |
| Current | Fill the registration form with a fresh username and choose Back to login. Try those credentials with a valid code. | Login fails because cancellation created no account. |
| Current | Enter text in the login password field. Hold Show, then release it. | The text appears only while held. The original mask returns, the value stays intact, and the form stays open. |
| Current | Enter different values in both registration password fields. Hold each Show button separately. | Only the corresponding value is visible. Both fields are masked after release. |
| Current | Hold Show, drag outside the button, then release outside. | The field masks immediately on leaving the button and stays masked after release. |
| Current | Hold Show, switch applications, release the button, and return. | The original mask is restored. A fresh press is required to reveal the text. |
| Current | Leave only Confirm Password empty. | The message asks for password confirmation. |
| Current | Make a move, switch to puzzle 2, hold and release A, then repeat with puzzle 1. | Each switch resets the count to zero. The tiles and preview match the selected scene. |
| Current | Enter valid credentials and change the case of the letters in the displayed code. | Login succeeds. |
| Current | With valid credentials, submit a blank code and then a wrong code. | Both attempts fail. The wrong code triggers regeneration and clears the input. |
| Next | Click the displayed code. | The application generates a new code without submitting the form. |
| Current | On an unsolved board with the blank at the top left, release →, ↓, ←, then ↑. | The blank returns to its starting cell. Each move slides one tile and the counter increases by four in total. |
| Current | On an unsolved board, press an outward arrow at each edge. | The board and count stay unchanged. No tile wraps to another row. |
| Current | Make a move, hold A, then release A. | The entire picture fits inside the frame. The same shuffled layout and blank return. |
| Next | Hold A and tap a valid arrow before releasing A. | The preview stays visible until A is released. Neither the board nor the count changes. |
| Current | Start a game, make one valid move, then release W. | The counter goes from 0 to 1 and stays at 1. The badge appears and arrow keys stop moving tiles. |
| Current | Set the first row to `1 0 2 3`, all other rows to their target values, and the count to 7. Release ←, then →. | The first move solves the board. The badge appears with `Steps: 8`. The second key leaves the board and count unchanged. |
| Current | Win, then press and release A and an arrow key. | The badge, final count, and board remain unchanged. |
| Current | Make a move and select `Game → Replay`. Then release W and select Replay again. | Both actions redraw the board in the same window with `Steps: 0`. An unsolved board has no badge and accepts moves. |
| Current | Open `About us → account` during play. Try to move a tile, then close the dialog. | The dialog shows the title, version, email, and GitHub username. The board and counter stay unchanged. |
| Next | Start a game and replay several times. | Every board starts unsolved and can be completed using legal moves. |
| Next | Record the legal shuffle moves and play their inverses in reverse order. | The board returns to the winning position. |
| Current | Select `Game → Exit`. | All application windows close and the process ends. |
| Current | After logout, try a wrong password and then the correct password for a newly registered user, using the displayed code. | The wrong password leaves login open. The correct password opens the game again. |
| Current | After restarting, try the wrong password and then try registering the same username again. | Both attempts fail. The original credentials still work. |
