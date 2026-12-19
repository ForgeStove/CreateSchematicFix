<!--suppress HtmlDeprecatedAttribute -->
<p align="center">
  <!--suppress CheckImageSize -->
  <img src=".idea/icon.png" alt="Logo" width="200">
</p>

[![CurseForge](https://img.shields.io/curseforge/dt/1881197?logo=curseforge&label=&suffix=%20&style=flat&color=242629&labelColor=e04e14&logoColor=1c1c1c)](https://www.curseforge.com/minecraft/mc-mods/create-schematic-fix)
[![License](https://img.shields.io/github/license/ForgeStove/CreateSchematicFix?style=flat&color=900c3f)](https://github.com/ForgeStove/CreateSchematicFix?tab=readme-ov-file#MIT-1-ov-file)
[![Afdian](https://afdian.moeci.com/17/badge.svg)](https://ifdian.net/a/ForgeStove)

[English](README.md) | [简体中文](README.zh-CN.md)

Create: Schematic Fix 是一个 Minecraft 模组，用于修复并增强机械动力中蓝图的保存与打印。所有功能都可以在配置中单独开关，需同时安装在客户端与服务端。

## 安装

Create: Schematic Fix 依赖 NeoForge 和 Create，安装时需要将 jar 同时放入服务端与客户端的 `mods` 文件夹。用原版机械动力保存的旧蓝图不包含额外的坐标数据，安装本模组后需要重新保存蓝图，坐标修复才会生效。

## 配置

### 服务端

| 分类     | 选项               | 说明                                                                         |
|----------|--------------------|------------------------------------------------------------------------------|
| 修复     | 蓝图坐标变换修复   | 蓝图经过旋转或镜像后，同步调整动力合成器朝向以及工厂仪表、蛙港的连接目标坐标 |
| 修复     | 工厂仪表数据修复   | 蓝图打印工厂仪表时保留完整配置数据                                           |
| 修复     | 包裹蛙港数据修复   | 蓝图打印包裹蛙港时保留完整配置数据                                           |
| 修复     | 机械臂打印顺序修复 | 蓝图打印时让机械臂在传送带漏斗等方块之后放置，避免交互点丢失                         |
| 修复     | 锁链传动轮修复     | 蓝图打印锁链传动轮时保留并补全双向连接，同时将所需锁链计入材料需求           |
| 修复     | 动力曲柄打印修复   | 修复蓝图打印动力曲柄时无法正常放置，并且不计算材料需求的问题                 |
| 修复     | 流体储罐打印修复   | 蓝图打印流体储罐时重置尺寸与初始化状态，放置期间跳过连通性更新               |
| 修复     | 物品保险库打印修复 | 蓝图打印物品保险库时保留控制器与尺寸信息，变换结构时修正控制器坐标           |
| 修复     | 传送带数据修复     | 蓝图打印传送带时保留染色与覆盖状态                                           |
| 修复     | 打包机激活状态修复 | 蓝图打印打包机、理包机及其所有扩展变体时保留红石激活状态                     |
| 修复     | 细雪打印修复       | 蓝图打印细雪时退回空桶                                                       |
| 额外功能 | 流体方块打印       | 允许蓝图打印含流体的方块，包括流体源、含水、含岩浆方块                       |
| 额外功能 | 流体容器内容打印   | 允许蓝图加农炮从相邻流体容器或流体物品中获取流体，以打印储罐、炼药锅等容器中的流体内容 |

### 客户端

| 分类     | 选项             | 说明                 |
|----------|------------------|----------------------|
| 额外功能 | 蓝图预览流体渲染 | 在蓝图预览中渲染流体 |
