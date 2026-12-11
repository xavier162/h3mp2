# Patch notes

Newest first. Every version stays downloadable as `h3mp2-<version>.zip` in this folder.

## 0.16.1 (2026-12-12)

- ModNet is safe for many mods at once: all mods together get at most 1200 characters per position update. When they ask for more, they take turns, so no message can grow big enough to drop a player.
- The update check always gets the newest update file. Before, GitHub's 5-minute cache could hide a release that had just come out.
- MODNET.txt: how to keep a mod compatible when players have different versions of it, and the current limits (NET.mp.limits).
- Plays with 0.12.0 to 0.16.0.

## 0.16.0 (2026-12-12)

- ModNet: other mods can now sync over Multiplayer without being part of it. A mod opens a channel; Multiplayer carries its small state with the position updates (and one-off messages), and the mod draws the other players' copies itself. MODNET.txt in the ZIP explains how to use it.
- Players without a mod, or with an older Multiplayer, simply do not see that mod's things; nothing else changes.
- Cost: nothing while no mod sends anything; a few dozen bytes per position update while one does.
- Plays with 0.12.0 to 0.15.3.

## 0.15.3 (2026-12-11)

- Online updates: the mod checks for a newer version once per game start. A popup and an Update row on the Online page offer it; nothing installs until you tap Update twice, and never while you are in a room.
- If a new version does not start, the mod puts the old one back by itself.
- When a room runs a newer version, the Online page says to update to join it.
- Plays with 0.12.0 to 0.15.2.
