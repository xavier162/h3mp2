# pfp_tool.dex source

`pfp_tool.dex` in the Multiplayer ZIP is the only compiled part of the mod; everything else in the ZIP is plain
JavaScript. It is built from the Java files here:

- `PfpTool.java` - player pictures
- `VoiceTool.java` - the voice chat microphone
- `UpdateTool.java` - downloading and checking online updates
- `CreatorTool.java` - checking the creator badge signature

The mod loads the DEX at runtime from its own folder; nothing is added to the game's APK.

## Building

`build_pfp_dex.py` compiles the Java (Java 8 target, Android API 34 `android.jar`) and converts it with `d8`
(`--release --min-api 26`). It uses the JDK and Android SDK that come with Unity's Android support; set the `U` path
at the top of the script to your own install. Built with the same tools, the output matches the published
`pfp_tool.dex` byte for byte.

    python build_pfp_dex.py

Licensed under the GNU General Public License v3.0 (see `LICENSE` at the top of this repo).
