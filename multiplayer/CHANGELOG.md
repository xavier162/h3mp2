# Patch notes

Newest first. Every version stays downloadable as `h3mp2-<version>.zip` in this folder.

## 0.16.0 (2026-12-12)

- ModNet: other mods can now sync over Multiplayer without Multiplayer knowing about them. A mod opens a channel; Multiplayer carries its small state with the position updates (and one-off messages), and the mod draws the other players' copies itself. MODNET.txt in the ZIP explains how to use it.
- First mod to use it: Spider Powers - Hand Webs 0.2.0. Other players see your webs (they fly out, sag and splat where they stick) and your leans and flips (your body tilts with them).
- Players without a mod, or with an older Multiplayer, simply do not see that mod's things; nothing else changes.
- Cost: nothing while no mod sends anything; a few dozen bytes per position update while one does.
- Plays with 0.12.0 to 0.15.3.

## 0.15.3 (2026-12-11)

- Online updates: the mod checks for a newer version once per game start. A popup and an Update row on the Online page offer it; nothing installs until you tap Update twice, and never while you are in a room.
- If a new version does not start, the mod puts the old one back by itself.
- When a room runs a newer version, the Online page says to update to join it.
- Plays with 0.12.0 to 0.15.2.
