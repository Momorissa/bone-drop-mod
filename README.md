# BoneDropper

Client-side Fabric mod for Minecraft 1.21.x that adds a hotkey to quickly throw bone stacks from open containers.

## Build
- JDK 21 required.
- Run `./gradlew build` (or `gradlew.bat build` on Windows).
- If the wrapper jar is missing, run `gradle wrapper` once with a local Gradle install.

## Usage
- Press `B` while a container screen is open (if enabled).
- Config is available in Mod Menu; file stored at `.minecraft/config/bonedropper.json`.

## Config
- enableKeybind (default true)
- dropDelayMs (default 50)
- dropFullStacksOnly (default false)

## Notes
- Creative inventory is intentionally excluded.
- Uses client-side `clickSlot(..., SlotActionType.THROW)` only; no server install required.
