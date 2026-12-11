# Building VOID Menu

This is a Fabric mod project for Minecraft 1.21.11 and Java 21.

## Build on GitHub (no local Gradle installation required)

1. Upload the contents of this folder to the **root** of a GitHub repository.
2. Open the repository's **Actions** tab.
3. Select **Build VOID Menu Fabric Mod** and run the workflow (or push a commit).
4. When the run succeeds, open the run and download the `voidmenu-fabric-mod` artifact.
5. The artifact contains the installable `.jar` from `build/libs/`.

## Build locally

Install Java 21 and Gradle 9.2.1, then run:

```bash
gradle clean build --no-daemon
```

The output JAR will be in `build/libs/`. Do not use files ending in `-dev.jar` or `-sources.jar` in the Minecraft mods folder.

## Minecraft 1.21.11 compatibility fixes

This revision updates `FoodProperties` to `net.minecraft.world.food.FoodProperties`, uses `GraphicsPreset` instead of the removed `GraphicsStatus`/`graphicsMode()` API, and imports `ParticleStatus` from `net.minecraft.server.level`.

## Build locally without installing Gradle

You need Java 21. On macOS/Linux, open Terminal in the project folder and run:

```sh
chmod +x gradlew
./gradlew clean build
```

On Windows, run:

```bat
gradlew.bat clean build
```

The included launcher downloads Gradle 9.2.1 the first time (internet required), then reuses it for later builds. The finished mod JAR will be in `build/libs/`.
