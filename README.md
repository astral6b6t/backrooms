# Backrooms End

Server-side Fabric mod for Minecraft 1.21.1 that replaces the End with a full-height, multi-floor backrooms.

## Build

    ./run.sh

The jar ends up in `build/libs/backrooms-1.0.0-1.21.1.jar`.

## Install

1. Put the jar in the server's `mods` folder (Fabric API is required, clients need nothing).
2. Stop the server and delete the existing End so it regenerates: `world/DIM1` (or `world_the_end/DIM1`).
3. Start the server.

## Layout

- 63 floors, every 6 blocks from Y -60 to Y 312. The End arrival platform (Y 48) sits flush in floor 0.
- Zones per 48x48 region and floor: office maze, long corridors, pillar halls, dark zones.
- Stairwells connect neighbouring floors, about one per five regions per floor pair.
- Rifts: rare 32-wide chasms from the void to the sky, lined with identical rooms, with one bridge at Y 126.
