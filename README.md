# Thaumcraft Reborn

An independent Fabric implementation inspired by the classic Thaumcraft 4 experience for Minecraft 1.20.1.

## Development

- Minecraft: 1.20.1
- Fabric Loader: 0.15.11
- Fabric API: 0.92.2+1.20.1
- Java: 17
- Gradle: 8.6

Build with `gradle --no-daemon clean build`. The JAR is written to `build/libs/`.

## Project status

**0.2.0 — First scanning prototype**

Implemented:
- 48 aspect definitions and a combination graph
- Aspect amount containers and ItemStack NBT storage
- Thaumometer item, available in the Tools creative tab
- Initial right-click block scanning interaction
- Per-player discovered-aspect knowledge saved in the world
- English and Russian translations
- GitHub Actions build workflow

Current scanning limitations:
- The scan catalogue is a small prototype, not a complete or verified Thaumcraft 4.1 item-aspect database.
- Scanning currently requires using the Thaumometer directly on a supported block.
- Entity scanning, visual targeting, scanning animations, research progression and the original Thaumonomicon interface are not implemented yet.
- Aspect knowledge is saved in overworld persistent state and shared across dimensions in the same save.

Exact parity with a specific Thaumcraft 4.1 release is verified separately; later 4.2 references are not treated as definitive 4.1 data.

## License and attribution

This is an independent fan project and is not affiliated with or endorsed by the original Thaumcraft authors or rights holders. Newly created code and assets must respect applicable third-party rights.
