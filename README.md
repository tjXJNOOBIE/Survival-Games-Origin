# Survival-Games-ORIGIN

Reverse-engineering showcase for a production-era Minecraft Survival Games implementation. The public repository description notes that most of the original code was not written by TJ, the origin author is redacted for privacy, and later updated versions are represented by the UHC Games and Survival Games projects.

## What It Does

- Preserves a historical Survival Games codebase for reverse-engineering and comparison.
- Shows the original shape of arena, map, player, point, spectator, sponsor, bounty, and voting systems.
- Includes database and MySQL helper code alongside game commands and match managers.
- Provides context for later rewritten or updated Survival Games-style implementations.

## Repository Layout

- `src/dev/redacted/sg/commands/` - game command handling.
- `src/dev/redacted/sg/managers/` - arena, bounty, map, point, spectator, sponsor, and voting managers.
- `src/dev/redacted/sg/other/` - cuboid/region support.
- `src/` root classes - database, MySQL, and plugin entry-point support.

## Tech Stack

- Java
- Bukkit/Spigot-style plugin APIs
- MySQL/database helper code

## Status

Archived reverse-engineering/reference project. It is not presented as a fully original modern codebase and should be read as historical material.
