# Miku Friend — Java Edition

A clean-room Fabric mod project targeting Minecraft Java 1.21.1 / Java 21. This is the PC Java Edition rewrite, separate from the Bedrock add-on. It does not package or copy McFriend's protected code, dialogue files, models, textures, or sounds.

## Build

Use JDK 21 and Gradle wrapper (to be added) or run `gradle build` from this directory after installing Gradle.

## Architecture

- `entity`: companion entity and rendering
- `ai`: follow, idle, and autonomous goals
- `perception`: nearby entity sensing and gaze focus
- `data`: persistent memory and bond data
- `dialogue`: Russian contextual dialogue
- `animation`: face state, blink, gaze, pupil and expression controllers (next implementation layer)

## Current status

This is the initial Java Edition foundation, not a finished playable release. Entity behavior, rendering, animations, dialogue and event systems will be expanded and validated through a Java 1.21.1 Fabric build.

## License note

The reference archive declares All-Rights-Reserved. This project is a clean-room implementation and intentionally does not copy its source or bundled assets. Obtain permission before reusing those materials.
