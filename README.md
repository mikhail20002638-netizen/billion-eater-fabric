# Billion Eater

**Minecraft 26.2 · Fabric · Java 25**

Billion Eater is a world-native gameplay mode in which players eat blocks and compete to reach **$1,000,000,000**.

## Current development build — 0.1.0

- Server-wide `/eat start` and `/eat stop` commands (operator permission level 2).
- Left-click a block while the mode is running to instantly eat it.
- Eaten blocks disappear without drops, with a burp sound and particles.
- Each eaten block awards the configured dollar amount.
- An action-bar HUD displays balance and blocks eaten.
- `/eat balance`, `/eat top`, and `/eat status`.
- Player balance is cleared on death; lifetime blocks eaten remain recorded.
- Mode state and player progress are saved in the current world's `data/billion_eater.properties`.
- Configurable prices and performance limits.
- GitHub Actions compiles and uploads the remapped JAR on every push and pull request.

The first version focuses on a stable, testable gameplay loop. The custom Steve-like monster head with oversized jaw and teeth, animated mouth, shop NPC/GUI, unique server-wide purchases, mobs, factory, and the remaining planned abilities will be added in later development slices.

## Requirements

- Minecraft Java Edition 26.2
- Fabric Loader 0.20.1 or newer
- Fabric API for Minecraft 26.2
- Java 25

## Build

Install Gradle 9.9.4 and Java 25, then run:

```bash
gradle clean build
```

The remapped mod JAR is written to `build/libs/`.

## Install

1. Install Fabric Loader for Minecraft 26.2.
2. Install a matching Fabric API build.
3. Put `billion-eater-0.1.0.jar` from `build/libs/` into the instance's `mods` folder.
4. Start the world/server and run `/eat start` as an operator.

For single-player, enable commands/cheats for the world.

## Commands

| Command | Description |
|---|---|
| `/eat start` | Starts the mode (operators only). |
| `/eat stop` | Stops the mode (operators only). |
| `/eat status` | Shows whether the mode is running. |
| `/eat balance` | Shows your current balance and lifetime blocks eaten. |
| `/eat top` | Lists the top 10 players by current balance. |

## Configuration

On first launch, the mod creates `config/billion_eater.properties`. Change money per block, victory target, autosave interval, future entity limits, and planned shop prices there. Restart Minecraft after editing.

## Data storage

The mode state and player balances are stored per world in:

`<world>/data/billion_eater.properties`

The server writes dirty data periodically and again during shutdown.

## GitHub Actions

The workflow at `.github/workflows/build.yml` runs on pushes, pull requests, tags, and manual dispatch. The built JAR is available under the workflow run's **Artifacts** section.
