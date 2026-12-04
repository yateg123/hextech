# HexTech 构建问题记录

## 结论

代码完整（45 个 Java 类 + 资源），但**在本机未能完成编译**。

卡点固定在同一处：ForgeGradle 的 AccessTransformer（AT）处理 `forge-1.20.1-47.2.20_mapped_official_1.20.1.jar` 时抛：

```
java.nio.file.ReadOnlyFileSystemException
    at jdk.zipfs/jdk.nio.zipfs.ZipFileSystem.checkWritable
    at net.minecraftforge.accesstransformer.TransformerProcessor.lambda$processJar$3(TransformerProcessor.java:153)
```

AT 日志显示 `Found existing output jar ..., overwriting`，然后以只读方式打开该 jar 写入失败。

## 已排除的因素

| 因素 | 尝试 | 结果 |
|---|---|---|
| Gradle 版本 | 8.1.1 / 8.5 / 8.8 | 均失败 |
| ForgeGradle 版本 | 6.0.30 / 6.0.54 | 均失败 |
| JDK | 17.0.2 / 17.0.21 / 21 | 均失败 |
| 网络 | 直连 / Clash 代理 / 热点 | 已解决，依赖能下 |
| 路径空格 | 项目移到 `D:\HexTech2` | AT 仍失败 |
| 缓存 | 清空 `forge_gradle` 全量重建 | 仍失败 |
| 安全软件 | 退出火绒主程序 | 仍失败（`HrASDaemon` 无法结束） |
| 预删除输出 jar | 构建前删除 | 构建中又被创建 |

## 最可能的原因

Gradle 在 `JarExec` 执行前预先创建了 AT 的输出文件（0 字节），AT 8.2.14 以默认 READ 模式打开 ZIP 文件系统，导致写入失败。这是 ForgeGradle / AccessTransformer 在特定 Windows + JDK 组合下的兼容问题。

## 建议的下一步

1. **用 IntelliJ IDEA 打开项目**（IDEA 通过 Tooling API 执行 Gradle，可能绕过该问题）
2. **换一台机器 / 虚拟机**编译，然后把 `build/libs/*.jar` 拷回来
3. 如果必须在本机：尝试安装 **Gradle 7.6.4 + ForgeGradle 5.x**（但 1.20.1 需要 FG6）

## 工具链位置

- JDK 17.0.2：`D:\DSH File New\.tools\jdk-17.0.2`
- JDK 17.0.21：`D:\DSH File New\.tools\jdk-17.0.21.1+2`
- Gradle 8.1.1 / 8.5 / 8.8：`D:\DSH File New\.tools\`
- ForgeGradle 缓存（含 MC 依赖）：`D:\DSH File New\.tools\gradle-home\caches\forge_gradle`
- 项目源码：`D:\DSH File New\hextech`
- 源码打包：`D:\DSH File New\HexTech-source.zip`
