# Fence Race

A browser strategy board game with four modes:

- **Play online (quick match)** — a search screen finds 1, 2 or 3 opponents. These are computer players shown with generated, non-repeating names and countries, and they take a human-like few seconds per move
- **Multiplayer** — 2, 3 or 4 players passing one device
- **Room** — play a friend anywhere in the world with a 4-letter room code. One player taps Create and shares the code; the other taps Join and types it.
- **Puzzle** — three daily puzzles (easy, medium, hard): use a few fences to stretch Blue's route to a target length

- On your turn, either **move** your marble one square, or **place a fence** (two squares long).
- Fences block movement, can't cross other fences, and can never seal a player off from the star completely.
- Bump into a marble and you hop over it (or slip around its side if the hop is blocked).
- **2-player games** (including you vs 1 opponent) use a 9×9 board: first to reach the far side wins.
- **3–4 player games** use an 11×11 board: first marble onto the gold star in the centre wins.

Open `index.html` in any browser — no build step. Works with mouse, touch and keyboard
(`F` fence mode, arrows to move, `U` undo, `Esc` cancel).

## How online rooms connect

There is no server of our own.

- **Opened on Claude:** moves travel through Claude's live room.
- **Opened anywhere else** (for example GitHub Pages): the game uses [PeerJS](https://peerjs.com). Its free public matchmaker introduces the two browsers, and then moves go directly between them. `peerjs.min.js` (MIT licence) is included next to `index.html`.

Both players need to open the same copy: two people on Claude, or two people on the website.

## Turn timer

Each player has 5 minutes for the whole game (`BANK` in `index.html`), like a chess clock: it runs only on your own turns and never resets. Run out and you lose; with 3 or 4 players, whoever is closest to their goal wins. In quick match you can resign; Undo is off there.

## Pirate theme (set aside)

A fully themed pirate version of the same game is kept in `pirate.html`, with its painted art in `assets/`. It is not the current design; open `pirate.html` to see it.

## Android app

`dist/FenceRace.apk` is the game as an Android app: the same page in a full-screen WebView, with its fonts bundled so it works offline (quick match, pass & play and puzzles; rooms need internet).

**Ads (AdMob).** The app shows a banner under the home pages (never during a game) and a full-screen ad between games: after every 2nd finished game, at most once every 3 minutes, only when you leave the end screen. Users in the EEA and UK see Google's consent form first. The ad IDs are in `android/gradle.properties`; the app and full-screen (interstitial) units are the real ones; the banner stays off until a banner unit ID is added there. The web version has no ads.

Rebuild with `ANDROID_HOME=/path/to/sdk android/build-apk.sh` (needs JDK 17+, Gradle 8.9+ and the SDK's platforms;android-34). The signing key is created on the first build in `android/keystore/` and is not in git: keep it to ship updates that install over the old app.
