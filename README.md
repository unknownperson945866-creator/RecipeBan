# RecipeBan

**Project/server:** Friday SMP. This plugin is independent of BLOODY SMP.

A lightweight Paper plugin that blocks recipes by their **result item**. Existing items remain usable and are not removed.

## Target
- Paper 1.21.11
- Java 21
- Gradle

## Covered recipe paths
- Crafting tables and player 2x2 crafting
- Smithing table upgrades and trims
- Furnace, blast furnace and smoker outputs
- Crafter block automation

Furnace-like outputs are cancelled at the smelt event. This includes furnace, blast furnace and smoker because Paper exposes them through the same event.

## Commands
- `/recipeban ban <MATERIAL>`
- `/recipeban unban <MATERIAL>`
- `/recipeban list`
- `/recipeban reload`

Alias: `/rb`

Permission: `recipeban.admin` (default: op)

## Configuration
Edit `plugins/RecipeBan/config.yml` and list Bukkit material names under `blocked-recipes`. The default list blocks Netherite ingots, scrap, blocks, tools, armor and the upgrade template.

A recipe is blocked based on its output material. This means any recipe that produces a listed item is blocked, including custom recipes registered by other plugins when they use the normal Bukkit recipe events.

## Build
Run:

```bash
gradle build
```

The plugin jar is created in `build/libs/RecipeBan-1.0.0.jar`.

## Install
1. Build the jar.
2. Put it in the server's `plugins` folder.
3. Restart Paper.
4. Edit the config if needed.

## Notes
This plugin blocks recipe creation only. It does not remove, disable, or prevent use of items players already own.
