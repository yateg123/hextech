# HexTech 构建与回归测试

工程使用 Java 17、Gradle Wrapper 8.8 和 ForgeGradle 6。使用 JDK 17 执行 `gradlew.bat build`，或在 Linux 上执行 `./gradlew build`。成品位于 `build/libs/hextech-0.4.1-preview.jar`，发布前核对 `reobfJar` 已完成。工程保留 GitHub Actions 构建配置。

## Forge 游戏测试

使用 `gradlew.bat runGameTestServer` 或 `./gradlew runGameTestServer` 启动独立测试世界。测试类、结构和固定掉落表放在 `src/test`，只向测试服务器添加这些资源。普通构建不会自动运行游戏测试，测试夹具也不会进入发布包。

检查测试名称及通过数，避免将零测试的正常退出当作通过。覆盖选卡、待选容量、100 次抽满卡池、玩家和怪物效果、战利品、存档迁移与计时、死亡复制、指令权限、网络序列化和卡片布局。

## 本机 Windows 构建说明

常规 ForgeGradle 依赖生成曾在 AccessTransformer 写出 ZIP 时报告 `ReadOnlyFileSystemException`。本次本机验证使用独立 Gradle 缓存。先通过 Forge 的 AccessTransformer 引擎对编译依赖执行同一份转换规则，改由流式 ZIP 写出，再用 Forge Renamer 做官方名称映射。Gradle 通过仓库外的临时初始化脚本读取这些依赖，继续执行编译、资源处理、JAR 打包和重映射。测试使用的是 Forge 47.2.20 的 GameTest 启动目标。正式工程和 JAR 不依赖本机绝对路径。

## 本次验证

开发类和成品 JAR 反向映射后的类各通过 14 项 Forge GameTest。新增测试覆盖单层卡面文案、增减益颜色与 1.5 秒结算、连续变化与隐藏期间的旧提示清理。

在独立的 Forge 47.2.20 userdev 单人客户端中，从成品 JAR 反向映射后加载模组。测试夹具预置候选牌和装备，模拟按键和点击并截取游戏帧缓冲。检查了 1280×720（界面尺寸 3）、1280×960（界面尺寸 4）和 1920×1080（界面尺寸 3）。确认 J 隐藏与恢复、重启保留隐藏、隐藏时 H 仍可选卡、Esc 保留候选、鼠标与键盘选卡、连续选卡后面板显示增减并合并。测试夹具在工程外运行，未打入成品。

尚未实测真人多人联机、与其他模组的按键冲突以及用户的旧存档。
