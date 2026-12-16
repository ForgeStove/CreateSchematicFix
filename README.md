<!--suppress HtmlDeprecatedAttribute -->
<p align="center">
  <!--suppress CheckImageSize -->
  <img src=".idea/icon.png" alt="Logo" width="200">
</p>

[![CurseForge](https://img.shields.io/badge/CurseForge-Create%3A%20Schematic%20Fix-e04e14?style=flat&logo=curseforge&logoColor=1c1c1c)](https://www.curseforge.com/minecraft/mc-mods/create-schematic-fix)
[![License](https://img.shields.io/github/license/ForgeStove/CreateSchematicFix?style=flat&color=900c3f)](https://github.com/ForgeStove/CreateSchematicFix?tab=readme-ov-file#MIT-1-ov-file)
[![Afdian](https://afdian.moeci.com/17/badge.svg)](https://ifdian.net/a/ForgeStove)

[English](README.md) | [简体中文](README.zh-CN.md)

Create: Schematic Fix is a Minecraft mod that fixes blueprint saving and printing in Create. Factory gauge connections, frogport targets,
chain conveyor links, mechanical arm interaction points, and belt colors and covers all survive being saved to a schematic and printed by a
schematicannon. All fixes run on the server, and clients can join without installing the mod.

## Installation

Create: Schematic Fix requires NeoForge and Create. Place the jar in the `mods` folder of your server. In single-player, install it on the
client as usual; the integrated server loads it there. Existing schematics that were saved by vanilla Create do not contain the extra
coordinate data, so save them again after installing the mod to get the coordinate fixes.

## Configuration

The config is stored in the server-side config file.

### Server

| Category | Option                          | Description                                                                                                                                                       |
|----------|---------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Create   | Blueprint block entity data fix | Keeps full configuration data for factory gauges, frogports, chain conveyors, and mechanical arms when saving and printing blueprints, as well as belt colors and covers when the schematicannon prints belts |
| Create   | Blueprint coordinate transform  | Stores factory gauge connections relative to the gauge when saving a schematic, and rotates, mirrors, and translates factory gauge and frogport target coordinates when printing |
