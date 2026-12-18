# Global Horns

A Fabric mod for Minecraft 1.21.11. When a player blows a goat horn, everyone on the server hears it, at any distance and in any dimension.

- Works with every goat horn variant
- Keeps the vanilla cooldown
- Shows a short action bar message naming who blew the horn
- Nearby players hear the normal, directional vanilla horn
- Only the server needs it. Players can join with a vanilla client

## Install

1. Run a Fabric server for Minecraft 1.21.11.
2. Put `global-horns-1.0.0.jar` in the server's `mods` folder.
3. Restart the server.

Fabric API is not required.

## Build

Needs Java 21 or newer.

```
./gradlew build
```

The jar is written to `build/libs`. The build also runs an automated in-game test.

## Licence

MIT
