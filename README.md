# Thaumcraft Reborn

An independent Fabric implementation inspired by the classic Thaumcraft 4 experience for Minecraft 1.20.1.

## Development

- Minecraft: 1.20.1
- Fabric Loader: 0.15.11
- Fabric API: 0.92.2+1.20.1
- Java: 17
- Gradle: 8.6

Build:

```bash
gradle --no-daemon clean build
```

The compiled JAR is written to `build/libs/`.

## Project status

**0.1.1 — Aspect foundation**

Implemented:
- Fabric mod entrypoint
- Six primal aspects and 42 compound aspect definitions
- Canonical aspect-combination graph
- Aspect lookup and relationship queries
- English and Russian names for all 48 aspects
- GitHub Actions build workflow

Not yet implemented:
- Item-to-aspect assignments and scanning gameplay
- Research points and research table
- Aspect icons and in-game GUI
- Vis, essentia, alchemy and infusion

The initial combination catalogue is based on public Thaumcraft 4 references. Exact 4.1 release parity is being checked separately from later 4.2 documentation.

## License and attribution

This is an independent fan project and is not affiliated with or endorsed by the original Thaumcraft authors or rights holders. New code and assets must respect applicable third-party rights.
