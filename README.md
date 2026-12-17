# Minecraft++

English · [简体中文](README.zh-CN.md)

Minecraft++ is a Fabric mod for Minecraft Java Edition. It brings small, independent additions to vanilla survival into one mod.

**0.1.0-dev.3** fixes a recurring first-person animation when held copper equipment oxidizes. Install the mod and Fabric API on both the client and server. Back up existing worlds before using a development build. Keep the mod installed while a save contains its custom item data and effects.

## Copper equipment

In Survival and Adventure, rain and water gradually oxidize copper tools, swords, spears and player armor. Only equipped items and the two hands are exposed. Dry storage pauses the process. Rain takes five minutes per stage and immersion takes two at 20 TPS.

| Stage | Chance of extra wear per point | Mining speed | Tetanus chance | Duration |
| --- | ---: | ---: | ---: | ---: |
| Fresh | 0% | 100% | 0% | — |
| Exposed | 15% | 90% | 8% | 2 s |
| Weathered | 35% | 75% | 16% | 4 s |
| Oxidized | 60% | 60% | 25% | 6 s |

Put the equipment in your offhand, sneak and use your main hand while looking into the air. Honeycomb applies or refills wax. An axe removes the wax first, then scrapes one stage per click. Wax lasts for 96 tool actions or 48 armor hits per piece. It preserves the current stage, including the combat effect.

A charged copper sword or axe hit, a spear jab or a spear charge can inflict Tetanus. This fictional status effect deals up to one damage point every two seconds and leaves at least one health point. Milk clears it. Only the first eligible target per spear action gets a roll. Player targets are disabled by default.

Edit `config/mcplusplus-copper.properties` in the server or single-player instance and restart to change exposure rates, wax capacity, wear, speed, chances or PvP. The server sends display and mining values to clients on join.

[Detailed rules (简体中文)](docs/design/copper-equipment.md)

## Compatibility

| Component | Development target |
| --- | --- |
| Minecraft Java Edition | 26.4 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.169.3+26.4 |
| Java | JDK 25 |
| Build tools | Gradle Wrapper 9.8.0 and Fabric Loom 1.19.7 |
| Mod ID | `mcplusplus` |

## Build from source

Use JDK 25 and run the commands from the repository root. The Gradle Wrapper downloads the required build tools and dependencies on the first run.

| Task | Windows PowerShell | macOS / Linux |
| --- | --- | --- |
| Test and package | `.\dev.bat clean releaseJar` | `sh gradlew clean releaseJar` |
| Run checks | `.\dev.bat check` | `sh gradlew check` |
| Launch the development client | `.\dev.bat runClient` | `sh gradlew runClient` |
| Launch the development server | `.\dev.bat runServer` | `sh gradlew runServer` |
| Generate game sources for the IDE | `.\dev.bat genSources` | `sh gradlew genSources` |

On Windows, `dev.bat` uses `JAVA_HOME` when set. Otherwise it looks for the JDK bundled with the Microsoft Store launcher and then checks `PATH`. In an IDE, open the repository as a Gradle project and select JDK 25 for the Gradle JVM.

The installable JAR is in `build/release/`. To try it, install the matching Fabric Loader, then place Fabric API and the mod JAR in the test instance's `mods/` folder. Development runs use `run/`. Use a separate test world and review the Minecraft EULA before starting a dedicated server.

## Add a feature

1. Describe the proposed behavior and save compatibility in `docs/design/`.
2. Put shared rules and server events under `src/main/java/dev/mcplusplus/feature/<id>/`. Register each feature once before `features.initialize()` in [McPlusPlus](src/main/java/dev/mcplusplus/McPlusPlus.java). Registration order determines startup order.
3. Keep rendering, input and UI code under `src/client/java/dev/mcplusplus/client/feature/<id>/`. Register client features in [McPlusPlusClient](src/client/java/dev/mcplusplus/client/McPlusPlusClient.java). Keep client classes out of common code.
4. Place data under `src/main/resources/data/mcplusplus/` and client assets under `src/client/resources/assets/mcplusplus/`.
5. Add tests under `src/test/java/` and update the [changelog](CHANGELOG.md). Run the checks and test both client and dedicated server behavior before release.

Set the mod version in [gradle.properties](gradle.properties). The build appends the target Minecraft version. Run checks and builds locally. The maintainer manually attaches the JAR from `build/release/` to a GitHub Release. Please keep this repository free of automated builds and deployments.

## License

Copyright (c) 2026 HighsunYvY. The project's original code and documentation are available under the [MIT License](LICENSE). Minecraft and third-party dependencies retain their own licenses.

This is an unofficial project. It is not approved by or associated with Mojang or Microsoft.
