# PvP Client (Fabric, Minecraft 1.21.4)

Legit client-side mod. No reach, aimbot, auto-clicker, velocity, or anything that touches other players.

## What it does
- **P key** opens the menu in-game, **P again closes it** (also closes the vanilla pause/options/video screens). Esc not needed.
- **Boost FPS** button: Fast graphics, clouds off, minimal particles, no entity shadows, vsync off, uncapped FPS, view distance <= 10.
- **HUD**: FPS, CPS (left | right), ping, armor durability.
- Key is rebindable: Options > Controls > "PvP Client".

## Build the .jar

### Option A - no installs (GitHub)
1. Make a free GitHub repo and upload everything in this folder (keep the `.github` folder).
2. Open the **Actions** tab > "build" > wait ~3 min > download artifact **pvpclient-jar**.

### Option B - locally
1. Install JDK 21 and Gradle 8.12+.
2. In this folder: `gradle build`
3. Jar: `build/libs/pvpclient-1.0.0.jar`

## Install
1. Install Fabric Loader for 1.21.4 (fabricmc.net/use).
2. Put `pvpclient-1.0.0.jar` AND Fabric API in `.minecraft/mods`.
3. For real FPS gains also add **Sodium**, **Lithium**, **Entity Culling** (all Fabric, all allowed on almost every server).
