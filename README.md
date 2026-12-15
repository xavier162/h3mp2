# h3mp2

H3VRMP Multiplayer: downloads and online updates for a VR multiplayer mod. Unofficial fan project, not made by or linked to the
game's developer.

**[Download the newest version](https://github.com/xavier162/h3mp2/releases/latest/download/H3VRMP-Multiplayer.zip)** - don't unpack it; in the game: wrist menu > Mods > Import ZIP.
You need the mod loader first: [Footlong Patcher](https://github.com/xavier162/footlong-patcher).

Headsets with the mod (0.19.0 or later) check `multiplayer/update.json` once per game start. When it lists a newer
version, the mod's Online page offers it; nothing installs until the player taps Update twice.

- `multiplayer/update.json` - the newest version: its number, the ZIP name, size and SHA-256. The first line is a
  signature; the mod ignores the file unless it was signed with the developer's key.
- `multiplayer/h3mp2-<version>.zip` - the mod (stored, uncompressed ZIP). To install it by hand, use the game's Mods
  page (Import ZIP). Coming from a version before 0.19.0: remove the old Multiplayer first; it cannot update itself to this one.

## License

The Multiplayer mod is free software under the [GNU General Public License v3.0](LICENSE). The source of its one
compiled part, `pfp_tool.dex`, is in [source/pfp_tool](source/pfp_tool). The mod loader (Footlong Patcher) is a separate
project and is not covered by this license.

<!-- versions -->
All versions (newest first; what changed: [multiplayer/CHANGELOG.md](multiplayer/CHANGELOG.md)):

- [0.20.2](multiplayer/h3mp2-0.20.2.zip)
- [0.20.1](multiplayer/h3mp2-0.20.1.zip)
- [0.20.0](multiplayer/h3mp2-0.20.0.zip)
- [0.19.0](multiplayer/h3mp2-0.19.0.zip)
<!-- /versions -->
