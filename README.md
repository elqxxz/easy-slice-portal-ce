# Easy Slice Portal CE

**Easy Slice Portal CE (Community Edition)** is an unofficial port of the original **Easy Slice Portal** mod by **dypiduo** for newer versions of Minecraft (**Fabric**).

> Original mod: *Easy Slice Portal* by **dypiduo** (MIT License)

## Features
- Create persistent **1-block-tall Nether portals** (slice portals) without breaking on normal neighbor block updates.
- Supports obsidian lines from **1 to 21 blocks** wide with obsidian end caps.
- **Offhand Flint and Steel preservation:** Holding **Flint and Steel** in your **offhand** (`OFF_HAND`) near a registered portal keeps the portal intact even if the surrounding obsidian frame is broken or you place any blocks around the portal.
- **Cascade cleanup:** When no player nearby holds Flint and Steel in their offhand and frame support is lost, connected portal blocks are cleaned up together so orphaned portal blocks are not left behind.
- Regular vanilla Nether portals continue to work as usual.

## How to Use
1. Place a horizontal line of **obsidian** (1–21 blocks) with **obsidian end caps** on both sides.
2. Hold **Shift** and right-click the **side face** of an obsidian block next to the line with **Flint and Steel**.
3. *(Optional)* Hold **Flint and Steel** in your **offhand** near a registered portal if you want to remove or edit the obsidian frame or place any blocks around the portal without breaking it.

## Requirements
- **Minecraft:** 26.4.1+
- **Loader:** Fabric Loader (`>=0.20.1`)
- **Dependencies:** Fabric API
- **Java:** 25+

## Building from Source
1. Clone this repository.
2. Run `./gradlew build` (or run the `build` task in IntelliJ IDEA).
3. Find the compiled `.jar` in `build/libs/`.

## Credits & License
- Original author: **dypiduo**
- Community Edition port maintainer: **YourName**
- Licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
