# HexTech

一个 Minecraft 1.20.1 Forge 的「海克斯强化」Mod（Phase 1）。

## 功能

- 按时间触发「海克斯可用」提醒（不弹窗），玩家按 **H** 打开三选一
- 一次打开可连续选完所有待选名额（最多累积 3 次）
- 选择期间无敌、不可移动；关闭后若选过则获得 **2 秒无敌**（每会话只给一次）
- 未选择就取消：不给无敌，且 5 秒内不能再次打开
- 怪物会携带独立池的海克斯（`MONSTER_ONLY`，玩家无法获得）
- 击杀带海克斯的怪物获得精华，满 100 触发额外三选一
- 海克斯卷轴物品：右键获得一次三选一机会
- 死亡后可用 `/hextech revive` 原地复活（消耗 10% 最大精华）

## 编译

需要 **JDK 17** 和 Gradle 8.x。

```bash
gradlew build
```

产物在 `build/libs/hextech-0.1.0.jar`。

> 注意：本仓库的代码尚未经过编译验证（开发环境无法访问 MCP 仓库）。
> 首次编译时如果出现 import/API 报错，属于正常现象，按报错逐个修正即可。

## 运行

把 jar 放进 `mods/` 文件夹，启动 Forge 1.20.1。

## 命令

```
/hextech trigger   # 手动触发一次「可用」提醒
/hextech open      # 直接打开选择界面
/hextech list      # 查看已选海克斯和精华
```

## 配置

`config/hextech-common.toml`：

| 键 | 默认 | 说明 |
|---|---|---|
| `selection.pendingLimit` | 3 | 待选次数上限 |
| `selection.firstTriggerTicks` | 12000 | 首次触发（10 分钟） |
| `selection.intervalTicks` | 18000 | 后续间隔（15 分钟） |
| `selection.selectionTimeoutSeconds` | 60 | 单轮超时 |
| `selection.cancelCooldownSeconds` | 5 | 取消后冷却 |
| `selection.invulnerableSeconds` | 2 | 关闭后无敌秒数 |
| `progress.essenceMax` | 100 | 精华上限 |
| `progress.powerBudgetMax` | 200 | 总强度上限 |
| `balance.alpha` / `beta` / `g` | 0.85 / 1.15 / 0.6 | 强度匹配参数 |

## Phase 1 已知限制

- 海克斯通过代码注册（`HexBootstrap`），datapack JSON 加载留到 Phase 2
- 部分海克斯效果是占位（二段跳、贪婪掉落尚未实现）
- `glass_cannon` 的「攻击力 +8」尚未真正接入，目前只有最大生命 -4
- 连续选择时每轮都是新的三选一，但客户端界面会重新打开
- 未做条件型效果的完整状态机（每 10 tick 重新计算一次）
- 未接入 mob 的视觉标记（只有名字加 ✦）
- 未实现死亡时聊天栏可点击的复活选项，目前用 `/hextech revive` 命令

## 目录

```
src/main/java/com/hextech/
├── HexTech.java              主类
├── config/                   配置
├── core/                     注册表与枚举
├── hex/                      海克斯定义、效果、抽取
├── condition/                条件系统
├── player/                   玩家数据、选择管理、复活
├── mob/                      怪物数据与分配
├── progress/                 精华
├── network/                  网络包
├── client/                   界面、按键、HUD
├── command/                  命令
├── compat/                   标签
├── item/                     卷轴物品
└── event/                    事件入口
```
