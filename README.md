<!--suppress HtmlDeprecatedAttribute -->
<p align="center">
  <!--suppress CheckImageSize -->
  <img src=".idea/icon.png" alt="Logo" width="200">
</p>

[![CurseForge](https://img.shields.io/curseforge/dt/1881197?logo=curseforge&label=&suffix=%20&style=flat&color=242629&labelColor=e04e14&logoColor=1c1c1c)](https://www.curseforge.com/minecraft/mc-mods/create-schematic-fix)
[![License](https://img.shields.io/github/license/ForgeStove/CreateSchematicFix?style=flat&color=900c3f)](https://github.com/ForgeStove/CreateSchematicFix?tab=readme-ov-file#MIT-1-ov-file)
[![Afdian](https://afdian.moeci.com/17/badge.svg)](https://ifdian.net/a/ForgeStove)

[English](README.md) | [简体中文](README.zh-CN.md)

Create: Schematic Fix is a Minecraft mod that fixes and enhances blueprint saving and printing in Create. Every feature can be toggled
independently in the config. It must be installed on both the client and the server.

## Installation

Create: Schematic Fix requires NeoForge and Create. Place the jar in the `mods` folder of both the server and the client. Existing
schematics that were saved by vanilla Create do not contain the extra coordinate data, so save the blueprints again after installing the mod to
get the coordinate fixes.

## Configuration

### Server

| Category | Option                               | Description                                                                                                                       |
|----------|--------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------|
| Fix      | Blueprint coordinate transform fix   | Adjusts mechanical crafter orientation and factory gauge/frogport connection targets after blueprints are rotated or mirrored     |
| Fix      | Factory panel data fix               | Keeps full configuration data when printing factory panels                                                                        |
| Fix      | Package frogport data fix            | Keeps full configuration data when printing package frogports                                                                     |
| Fix      | Mechanical arm print order fix       | Places mechanical arms after blocks such as belt funnels when printing, preventing interaction points from being lost |
| Fix      | Chain conveyor fix                   | Keeps and restores reciprocal connections and adds chain requirements when printing chain conveyors                               |
| Fix      | Powered shaft printing fix           | Fixes powered shafts not being placed correctly and their materials not being counted when printing blueprints                    |
| Fix      | Fluid tank printing fix              | Resets size and initialization state when printing fluid tanks and skips connectivity updates while placing                       |
| Fix      | Item vault printing fix              | Keeps controller and size information when printing item vaults and corrects the controller position when transforming structures |
| Fix      | Belt data fix                        | Keeps belt dye and covering states when printing belts                                                                            |
| Fix      | Packager activation fix              | Keeps the redstone-powered state when printing packagers, repackagers and their addon variants                                    |
| Fix      | Powder snow printing fix             | Returns an empty bucket when printing powder snow                                                                                 |
| Extra    | Fluid block printing                 | Allows printing fluid-containing blocks from blueprints, including fluid sources, waterlogged and lava-logged blocks            |
| Extra    | Fluid container contents printing    | Allows the schematicannon to draw fluids from adjacent fluid containers or fluid items to print fluid contents in tanks, cauldrons and similar containers |

### Client

| Category | Option                            | Description                          |
|----------|-----------------------------------|--------------------------------------|
| Extra    | Blueprint preview fluid rendering | Renders fluids in blueprint previews |
