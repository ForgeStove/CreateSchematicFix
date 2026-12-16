<!--suppress HtmlDeprecatedAttribute -->
<p align="center">
  <!--suppress CheckImageSize -->
  <img src=".idea/icon.png" alt="Logo" width="200">
</p>

[![CurseForge](https://img.shields.io/badge/CurseForge-Create%3A%20Schematic%20Fix-e04e14?style=flat&logo=curseforge&logoColor=1c1c1c)](https://www.curseforge.com/minecraft/mc-mods/create-schematic-fix)
[![License](https://img.shields.io/github/license/ForgeStove/CreateSchematicFix?style=flat&color=900c3f)](https://github.com/ForgeStove/CreateSchematicFix?tab=readme-ov-file#MIT-1-ov-file)
[![Afdian](https://afdian.moeci.com/17/badge.svg)](https://ifdian.net/a/ForgeStove)

[English](README.md) | [简体中文](README.zh-CN.md)

Create: Schematic Fix 是一个 Minecraft 模组，修复机械动力中蓝图的保存与打印问题。工厂仪表的连线、蛙港的目标、锁链传动轮的连接、机械手的交互点，以及传送带的染色与覆盖状态，都能在存成蓝图并被蓝图加农炮打印后完整保留。所有修复都在服务端运行，客户端即使不安装也能加入服务器。

## 安装

Create: Schematic Fix 依赖 NeoForge 和 Create，安装时将 jar 放入服务端的 `mods` 文件夹。单人游戏按常规安装在客户端即可，集成服务器会加载它。用原版机械动力保存的旧蓝图不包含额外的坐标数据，安装本模组后需要重新保存一次，坐标修复才会生效。

## 配置

### 服务端

| 分类     | 选项                   | 说明                                                                                                                                     |
|----------|------------------------|------------------------------------------------------------------------------------------------------------------------------------------|
| 机械动力 | 蓝图方块实体数据修复   | 蓝图保存与打印时保留工厂仪表、蛙港、锁链传动轮、机械手的完整配置数据，以及蓝图加农炮打印传送带时的染色与覆盖状态                     |
| 机械动力 | 蓝图坐标变换修复       | 蓝图保存时将工厂仪表连线坐标转为相对坐标，打印时对工厂仪表与蛙港的目标坐标做旋转、镜像与平移变换                                       |
