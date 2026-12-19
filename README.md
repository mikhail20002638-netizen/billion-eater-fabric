# Billion Eater — Forge edition

**Minecraft 26.2 · Minecraft Forge 65.1.10 · Java 25**

This is the Forge build of Billion Eater. It is maintained on the `forge-26.2` branch; the original Fabric edition remains on `main`.

## Current development build — 0.1.0

- Commands: `/billioneater`, `/be`, and `/eat`.
- Commands are available to all players; the mod does not add an operator-only permission requirement.
- Left-click a block while the mode is running to instantly eat it.
- Eaten blocks disappear without drops, with a burp sound and particles.
- Each eaten block awards the configured dollar amount.
- An action-bar HUD displays balance and blocks eaten.
- Subcommands: `start`, `stop`, `status`, `balance`, and `top`.
- Player balance is cleared on death; lifetime blocks eaten remain recorded.
- Mode state and player progress are saved in the current world's `data/billion_eater.properties`.
- Configurable prices and performance limits.
- GitHub Actions builds the Forge JAR on pushes to this branch.

This first Forge build ports the current gameplay loop. The custom Steve-like monster head with oversized jaw and teeth, animated mouth, shop NPC/GUI, unique server-wide purchases, mobs, factory, and the remaining planned abilities are still planned.

## Requirements

- Minecraft Java Edition 26.2
- Minecraft Forge 65.1.10 or newer in the 65.x line
- Java 25

Fabric Loader and Fabric API are not required and should not be used in a Forge profile.

## Install

1. Install Minecraft Forge 65.1.10 for Minecraft 26.2.
2. Download the `billion-eater-forge-0.1.0.jar` file from the **Artifacts** section of a successful workflow run on the `forge-26.2` branch.
3. Put that JAR in the Forge profile's `mods` folder.
4. Launch the Forge 26.2 profile.
5. In single-player, enable commands/cheats for the world.

## Commands

| Command | Description |
|---|---|
| `/billioneater`, `/be`, `/eat` | Shows command help. |
| `/billioneater start` | Starts the mode. |
| `/billioneater stop` | Stops the mode. |
| `/billioneater status` | Shows whether the mode is running. |
| `/billioneater balance` | Shows your balance and lifetime blocks eaten. |
| `/billioneater top` | Lists the top 10 players by current balance. |

The same subcommands are available through the short aliases, for example `/be start` and `/eat status`.

## Configuration

On first launch, the mod creates `config/billion_eater.properties`. Change money per block, victory target, autosave interval, future entity limits, and planned shop prices there. Restart Minecraft after editing.

## Data storage

The mode state and player balances are stored per world in:

`<world>/data/billion_eater.properties`

The server writes dirty data periodically and again during shutdown.

## Development

The Forge build uses ForgeGradle 7.x, official Minecraft names included in Minecraft 26.2, and Java 25.

Run:

```bash
gradle clean build
```

The JAR is written to `build/libs/`.

## Branches

- `main` — Fabric edition.
- `forge-26.2` — Minecraft Forge edition.
