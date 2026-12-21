# Directional Movement

A Fabric mod for Minecraft 26.3 that makes mobs walk along 8 fixed directions (north, northeast, east, and so on, in 45° steps) instead of in any direction. While a mob walks, its torso stays locked to that direction and its head stays free to look around.

## Download

Get the latest jar from the [Releases page](https://github.com/bloodednuman-wq/directional-movement/releases/latest) and put it in your `mods` folder. See [Requirements](#requirements) below.

## What it does

- **8-axis walking.** When a mob walks toward a point, its heading is rounded to the nearest 45°, so it moves in straight lines and diagonals. Jumping, falling and stepping up blocks work as in vanilla.
- **Torso follows the walking direction.** While moving, the mob's body turns smoothly onto its axis (30° per tick) instead of twisting toward wherever it's looking.
- **Head still tracks.** The head can turn up to the mob's normal limit (75° for most mobs) from the body, so mobs still look at players and targets.
- **Idle stays vanilla.** When a mob stops, its body turns to face where its head is looking, just like vanilla.

### Which mobs are affected

- **8-axis walking:** most land mobs, including zombies, skeletons, creepers, spiders, villagers, cows, pigs, sheep and wolves. Also axolotls, camels, foxes, pandas, rabbits, the creaking, drowned and sulfur cubes.
- **Torso lock:** the same land mobs, apart from those in the last list (axolotls through sulfur cubes). Those mobs still face their walking axis, but their body turns the way it does in vanilla.
- **Not affected:** flying and swimming mobs (bees, parrots, bats, fish, squid, guardians, ghasts, phantoms, vexes), slimes, and turtles keep vanilla movement. So do mobs with AI disabled and mobs being steered by a rider.

### Things you might notice

- On a sharp turn, a mob's momentum carries it slightly around the corner for a tick or two.
- Strafing (for example, skeletons circling you while shooting) isn't snapped to the 8 directions. Only walking toward a point is.
- Aim and targeting are unchanged. Arrows are still fired straight at the target, so a skeleton shooting while it walks toward you may release the arrow at an angle to its torso.

## Requirements

- Minecraft **26.3**
- Fabric Loader **0.20.1** or newer
- [Fabric API](https://modrinth.com/mod/fabric-api)
- Java **25**

Install it on the server and on clients. The 8-axis walking happens on the server. The smooth torso turn is worked out on each client, so a client without the mod sees mobs walk on the 8 axes, but their bodies snap onto the axis instead of turning smoothly. The mod adds no blocks, items or other content.

## For mod developers

The mod changes vanilla in two places, keeping each change as small as possible:

| Mixin | Target | Change |
|---|---|---|
| `MoveControlMixin` | `MoveControl#tick` | `@ModifyArg` on the `Mob#setYRot` call in the walk-to-position branch, replacing the turned yaw with the 45°-snapped heading toward the wanted position. |
| `BodyRotationControlMixin` | `BodyRotationControl#clientTick`, `#isMoving` | While moving, turns `yBodyRot` toward the snapped `yRot` and clamps the head. When idle, leaves vanilla's logic in place. |

The math and the tuning constants (45° step, 30°/tick body turn, 1.0E-5 moving threshold) are in `directionalmovement.modid.movement.AxisSnap`.

## Building

```sh
./gradlew build        # Windows: gradlew.bat build
```

The mod jar is written to `build/libs/`. Use `./gradlew runClient` or `./gradlew runServer` to try it in a development environment.

## AI disclosure

This mod was developed with the help of an AI assistant: **Claude**, made by Anthropic, used through Claude Code. The author designed the behaviour and set the requirements. Claude researched the Minecraft internals involved, wrote the code in this repository, and checked it by building it and running it on a development server. The author directed the work and tried the result in game.

## License

This project is available under the [CC0 1.0](LICENSE) license (public domain dedication).
