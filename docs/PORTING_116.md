# Minecraft 1.16.5 port

The port starts from the released 1.15.2 build and targets Forge 36.2.34 on
Java 8. The ForgeGradle 7 build uses the official 1.16.5 mappings.

- Material IDs, recipe IDs, alloy yields and OreSpawn rules carry over. Both
  configuration entry points use the 1.16 client API. The Minecraft recipe
  manager still shares crushing recipes with Base Metals when it is present.
- The ore overlays use the 1.16 vanilla stone sprite. Their geometry keeps the
  0.05 pixel offset and explicit UVs. Bars retain the vanilla iron-bar layout.
- Walls use the short and tall vanilla parts. The legacy chunk and item readers
  convert saved wall connections from `true` and `false` to `low` and `none`.
  The saved numeric registry and door migration hooks target the 1.16 engine.
- The build uses the published OreSpawn 4.1.7.116051 and Base Metals 3.1.2.116051.

Use a copy of any existing world for an upgrade test. The Eclipse profiles
keep their saves and configurations in separate run directories.
