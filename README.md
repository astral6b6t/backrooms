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

- 3 backrooms floors (floor blocks at Y 48, 54 and 60). The End arrival platform (Y 48) sits flush in floor 0.
- Zones per 48x48 region and floor: long corridors (50%), office maze, pillar halls, dark zones.
- Stairwells connect floor 0 to 1 and 1 to 2.
- Rifts: rare 32-wide chasms from the void to the sky, lined with identical rooms on 63 floors, with stairs in the service corridors and one bridge at Y 126.
- Pits: 8-16 wide shafts through all 3 floors into the void.
- Pool halls: white tiled halls 160-240 blocks square, filling all 3 floors, laid out as a maze of hallways and rooms like the backrooms, with connected canals down the middle and walkways along the walls.
- Endless staircase: 88 steps from floor 0 down to Y -40, then a 2,000-4,000 block tunnel to a dead end.
- Dark regions: a large-scale noise map switches off every light in patches a few hundred to about 2,500 blocks across (about 12% of the world). The arrival area is always lit.
- The End's view distance is set to 10 chunks.
