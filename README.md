# Pirate Race

A browser strategy board game with four modes:

- **Play online (quick match)** — a search screen finds 1, 2 or 3 opponents. These are computer players shown with generated, non-repeating names and countries, and they take a human-like few seconds per move
- **Multiplayer** — 2, 3 or 4 players passing one device
- **Room** — play a friend anywhere in the world with a 4-letter room code. One player taps Create and shares the code; the other taps Join and types it.
- **Puzzle** — three daily puzzles (easy, medium, hard): drop a few rows of barrels to stretch Blue's route to a target length

- On your turn, either **sail** your ship one square, or **drop a row of barrels** (two squares long).
- Barrels block ships, can't cross other barrels, and can never seal a player off from their goal completely.
- Bump into a ship and you hop over it (or slip around its side if the hop is blocked).
- **2-player games** (including you vs 1 opponent) use a 9×9 board: first to reach the far side wins.
- **3–4 player games** use an 11×11 board: first ship onto the treasure island in the centre wins.

Open `index.html` in any browser — no build step. Works with mouse, touch and keyboard
(`F` barrel mode, arrows to move, `U` undo, `Esc` cancel).

## How online rooms connect

There is no server of our own.

- **Opened on Claude:** moves travel through Claude's live room.
- **Opened anywhere else** (for example GitHub Pages): the game uses [PeerJS](https://peerjs.com). Its free public matchmaker introduces the two browsers, and then moves go directly between them. `peerjs.min.js` (MIT licence) is included next to `index.html`.

Both players need to open the same copy: two people on Claude, or two people on the website.

## Turn timer

Every match gives each move 2 minutes (`TURN` in `index.html`). When time runs out, the game makes a step toward the goal for that player. In quick match you can resign; Undo is off there.

## Art

The painted pieces in `assets/` (logo, log frame, ships, barrels, pills, timer, tray, buttons and scenery) are cut from the supplied pirate asset sheet. Text such as names, counts and the clock is laid over blank versions of those panels, so it stays sharp and can change.
