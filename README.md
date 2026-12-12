# Unlimited Chest（无限箱子）

Minecraft **1.21.1** / **NeoForge** 模组：用**箱子**给箱子扩容。

## 玩法

| 操作 | 效果 |
| --- | --- |
| **潜行 + 手持箱子右键**点击一个箱子 | 消耗箱子，把这个箱子升一级 |
| **潜行 + 空手/其它物品右键**点击一个箱子 | 在动作栏显示当前等级、格数、下次升级花费 |
| **直接右键**已扩容的箱子 | 打开扩容箱子界面（每页 54 格，滚轮或点右上角 `<` `>` 翻页） |

### 等级与容量

- 0 级 = 原版箱子，27 格（原版界面，模组不干预）。
- 每升一级 **+1 页 = +54 格**，最高 **9 级 = 486 格**。
- 注意：1 级刚好是 54 格 = **1 页**，所以**从 2 级起**才有多页可翻。
- 升级花费（箱子数量）：4、8、12 …… 36（第 n 次升级花 `4n` 个箱子）。
- 创造模式不消耗箱子。

### 说明

- 只对**单个箱子**生效；双箱子请先拆开（双箱子本身有 54 格）。
- 陷阱箱同样支持。
- 扩容数据存在箱子的 NeoForge 持久化数据里，跟随存档；**破坏/炸掉箱子时，额外格子里的物品会掉落**。
- 原版 27 格照常工作（漏斗、比较器只看这 27 格）。

## 构建

需要 JDK 21，并且能访问 `maven.neoforged.net`（NeoForge 开发依赖只发布在这个域名，没有国内镜像）。

### 方式一：本机有代理

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
.\gradlew build
```

产物：`build/libs/unlimited_chest-1.0.0.jar`

### 方式二：GitHub Actions（不用代理）

1. 把本目录推到 GitHub 仓库（`.github/workflows/build.yml` 已就绪）；
2. 打开仓库的 **Actions** → **Build**，等它跑完；
3. 在运行页面的 **Artifacts** 里下载 `unlimited_chest.zip`，解压得到 jar。

### 开发环境运行

```powershell
.\gradlew runClient
```

## 安装

把 `unlimited_chest-1.0.0.jar` 放进 `.minecraft/mods`（NeoForge 1.21.1 客户端）。

## 代码结构

| 文件 | 作用 |
| --- | --- |
| `UnlimitedChest` | 模组入口，注册菜单类型 |
| `ModMenus` | `MenuType` 注册 |
| `ChestData` | 等级/容量/花费、读写额外格子（`getPersistentData`）、掉出物品 |
| `ChestEvents` | 右键升级/打开界面、破坏与爆炸时掉落 |
| `ExpandedChestContainer` | 完整存储：原版 27 格 + 额外格子 |
| `PagedContainer` | 54 格窗口，按页偏移到完整存储 |
| `ExpandedChestMenu` | 固定 6×9 布局的分页菜单（页码用 `ContainerData` 同步） |
| `client/ExpandedChestScreen` | 箱子界面，滚轮翻页 |
| `client/ClientSetup` | 注册界面 |

## 技术说明

- 不新增方块、不替换原版箱子：扩容数据挂在原版箱子实体的 NeoForge 持久化数据上，因此漏斗、比较器、双箱子、开盖动画、破坏掉落全部保持原版行为。
- 菜单固定 54 格（6×9），翻页由 `PagedContainer` 做“页偏移”，所以客户端不需要任何自定义开屏数据包，服务端翻页后调 `broadcastFullState()` 刷新内容。
