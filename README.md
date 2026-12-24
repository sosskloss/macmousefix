# Mac Fullscreen Mouse Fix

Fixes the mouse cursor getting stuck in a small rectangle after changing the fullscreen resolution in Minecraft on macOS.

## The problem

In exclusive fullscreen, Minecraft confines the cursor to its window. If a mod briefly leaves fullscreen while the resolution changes, macOS can keep the cursor confined to the old, smaller window size. This happens with [Mac Resolution Fix](https://modrinth.com/mod/mac-resolution-fix), for example.

## The fix

After a resolution change, this mod releases the cursor and confines it again a moment later, so macOS picks up the correct size. It can take up to two seconds until the cursor moves freely again.

## Requirements

- Minecraft 26.3 or 26.4.1 recommended (tested). Other versions are not blocked, but untested.
- Fabric Loader 0.19.0 or newer
- macOS (does nothing on Windows and Linux)

Client-side only, no configuration, Fabric API not required.

## Installation

Download the jar from [Releases](../../releases) and put it into your `mods` folder.

## Building

Requires Java 25.

```
sh gradlew build
```

The jar is created in `build/libs`.

## Notes

- Tested on a MacBook Pro with an Apple M5.
- Made with AI assistance (Claude), although NOT vibe-coded. Full source code is available here.
- Not affiliated with Mojang or Mac Resolution Fix.

## License

MIT, see [LICENSE](LICENSE).
