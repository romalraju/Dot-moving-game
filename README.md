# Fence Race

A browser strategy board game with four modes:

- **Single player** — you against 1, 2 or 3 computer opponents
- **Multiplayer** — 2, 3 or 4 players passing one device
- **Room** — play a friend online with a 4-letter room code (works when the game is opened on Claude, which provides the live room)
- **Puzzle** — three daily puzzles (easy, medium, hard): use a few fences to stretch Blue's route to a target length

- On your turn, either **move** your marble one square, or **place a fence** (two squares long).
- Fences block movement, can't cross other fences, and can never seal a player off from the star completely.
- Bump into a marble and you hop over it (or slip around its side if the hop is blocked).
- **2-player games** (including you vs 1 opponent) use a 9×9 board: first to reach the far side wins.
- **3–4 player games** use an 11×11 board: first marble onto the gold star in the centre wins.

Open `index.html` in any browser — no build step. Works with mouse, touch and keyboard
(`F` fence mode, arrows to move, `U` undo, `Esc` cancel).
