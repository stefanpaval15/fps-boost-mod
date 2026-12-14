# FPS Boost (Fabric, Minecraft 1.21.4)

Client-side mod. Press **J** in game (rebind under Options > Controls > FPS Boost)
to switch to low-cost settings: render distance 8, simulation distance 5,
minimal particles, fast graphics, no entity shadows, no smooth lighting,
no biome blending, no clouds, reduced entity distance, unlimited FPS, VSync off.
Press J again to restore your previous settings.

## Build
1. Install JDK 21.
2. In this folder, create the Gradle wrapper once (needs Gradle installed):
       gradle wrapper --gradle-version 8.12
   (Or open the folder in IntelliJ IDEA, which sets up Gradle for you.)
3. Run:
       ./gradlew build        (Windows: gradlew.bat build)
4. The mod is at build/libs/fps-boost-1.0.0.jar. Put it in your .minecraft/mods
   folder together with Fabric API.

## Test in dev
   ./gradlew runClient

## Build without installing anything (GitHub)
Upload this project to a GitHub repository. The workflow in .github/workflows/build.yml
builds it automatically. Open the Actions tab, click the latest run, and download the
"fps-boost-jar" artifact. Unzip it to get fps-boost-1.0.0.jar.
