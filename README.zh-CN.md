# Minecraft++

[English](README.md) · 简体中文

**0.1.0-dev.3 修复了手持铜装备氧化时反复播放换手动画的问题。** 服务端和客户端都需要安装模组及 Fabric API。建议先备份存档。已有模组物品数据或状态效果的世界应保留模组，避免卸载后丢失数据。

在生存和冒险模式下，主副手和已穿戴的铜装备会在淋雨或涉水时氧化。包括铜矛在内共 10 件。淋雨 5 分钟或涉水 2 分钟升一阶，干燥时停止。物品提示列出氧化进度、蜡量与属性。

**保养**　装备放副手，潜行并对空气按使用键。主手拿蜜脾可封蜡或补满，用斧头可先去蜡、再逐级刮锈。每次按键只执行一次。工具和武器可使用 96 次，护甲每件可承受 48 次有效磨损。

**战斗**　铜剑、铜斧蓄力达 90% 后命中，或者用铜矛刺击、冲锋时，有机会使目标获得破伤风。封蜡保留效果。每两秒最多扣 1 点生命，最低保留 1 点。牛奶可解除，默认对玩家无效。

启动时会生成 `config/mcplusplus-copper.properties`。可调整遇水速率、蜡量、各阶段磨损和触发率、速度百分比、玩家间效果，保存后重启。联机以服务端设置为准。详见 [铜装备的氧化与保养](docs/design/copper-equipment.md)。

| 项目 | 当前目标 |
| --- | --- |
| Minecraft Java 版 | 26.4 |
| Fabric Loader / Fabric API | 0.20.1 / 0.169.3+26.4 |
| 构建 | JDK 25、Gradle Wrapper 9.8.0、Fabric Loom 1.19.7 |
| 模组 ID | `mcplusplus`，显示名变更时仍应保留 |
| 环境 | 客户端与专用服务器，两端均需安装 |

## 本机快速开始

在项目根目录打开 PowerShell。首次构建需联网获取官方依赖。Windows 脚本优先使用 JAVA_HOME，未设置时尝试 Microsoft Store 版游戏启动器附带的 JDK 25，再回退到 PATH。无需单独安装 Gradle。

```powershell
.\dev.bat                 # 测试、验证、打包
.\dev.bat check           # 单元测试和成品检查
.\dev.bat runClient       # 启动单独的开发客户端
.\dev.bat runServer       # 启动开发服务端
.\dev.bat genSources      # 需要阅读游戏源码时运行
```

开发运行目录为 `run/`。服务端首次运行会要求阅读 Minecraft EULA，请自行决定是否接受。正式存档不要作为开发测试世界。IDE 可直接打开项目根目录，Gradle JVM 选择 JDK 25。其他系统用 `./gradlew releaseJar`。

若下载超时且本机正在使用 HTTP 代理，可按实际端口在本次 PowerShell 会话设置 `$env:GRADLE_OPTS = "-Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=端口 -Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=端口"`，不必改仓库。依赖缓存完整后可运行 `.\dev.bat --offline releaseJar`。

## 添加独立玩法

1. 先在 `docs/design/` 新建提案，明确适用对象、配置、存档影响和验收场景。
2. 在 `src/main/java/dev/mcplusplus/feature/<功能名>/` 内写领域规则与服务端事件。保持规则可单独测试。公共入口 `McPlusPlus.onInitialize` 中，在 initialize 前添加如 `features.add("example", ExampleFeature::register);`。每个 ID 在同一入口内只注册一次，按声明顺序启动。
3. 需要渲染、按键、界面时，在 `src/client/java/dev/mcplusplus/client/feature/<功能名>/` 实现，在 `McPlusPlusClient` 以同样方式注册。公共端不要引用客户端类。多人状态以服务端为准。
4. 数据包内容放 `src/main/resources/data/mcplusplus/`，客户端资源放 `src/client/resources/assets/mcplusplus/`。使用稳定的命名空间和按功能分组的资源路径。优先使用 Fabric 事件，仅在缺少事件时为对应端添加最小 Mixin。
5. 在 `src/test/java/` 加规则测试，更新 [变更记录](CHANGELOG.md)。检查新世界、旧存档副本、独立服务端与多人连接。启用新功能前考虑关闭功能时数据如何处理。

## 构建和发布

本项目仅在本地按需测试和构建，由维护者手动将安装包上传到 GitHub Release。请勿添加自动构建或发布流程。

- 编辑 `gradle.properties` 中的 `mod_version`。产物会自动追加 `+mc26.4`。升级游戏需一起复核 Loader、Loom、API、Java 版本和变更记录，重新验证后再声明支持。
- 运行 `.\dev.bat clean releaseJar`，从 `build/release/` 取唯一安装用 JAR。`build/libs/` 里的 sources 包只供开发者阅读。测试结果在 `build/reports/tests/test/index.html`。
- 仅分发自己的模组。玩家需另装对应版本的 Fabric Loader 与 Fabric API。发布前在独立游戏实例和服务端实测，填写支持版本、依赖、作者、许可、更新说明与备份建议。项目采用 [MIT 许可证](LICENSE)，未配置远程上传或发布凭据。
- Minecraft++ 是内部暂名。依据 [Minecraft 使用指南](https://www.minecraft.net/zh-hans/usage-guidelines)，公开前应另选以原创名称为主的标题，同步修改模组描述文件和发布页，保留非官方声明。
- 参考 [Fabric 26.4 版本说明](https://www.fabricmc.net/2026/12/08/264.html) 和 [Fabric 开发文档](https://docs.fabricmc.net/zh_cn/develop/)。

本项目是非官方模组，未经 Mojang 或 Microsoft 批准，与其无关联。
