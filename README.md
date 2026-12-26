# Create: Train Lighting Fix

A Forge 1.20.1 client mod for Create 6.0.8. Lamps inside a train light its inside, which you see through its windows. The outer walls stay as dark as the night around them.

- Lamps outside a train are bright but don't light the train around them.
- Works on loaded trains. With [Create: Distant Trains](https://github.com/EnergyIce/distant-trains) installed, also on the trains it draws far away. Neither mod needs the other.
- Only changes the light values of the train's blocks, no shaders of its own, so shader packs keep working.

## Settings

The Config button in the mod list opens them in Create's style: on or off. Changes apply right away.

## What counts as what

A spot is inside a carriage when the carriage has blocks above it, below it and on both sides of it. On the far detail levels of Create: Distant Trains, which have no inside to see, windows (glass, panes, see-through blocks that sound like glass, and the `trainlightingfix:windows` block tag) show the light behind them.

## Limits

- A door moved by its own block entity (Create's sliding doors) has one light value for both sides, so it is dark from inside too.

## Building

`./gradlew build` (Java 17). The jar is in `build/libs`.
