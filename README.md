# Miku Friend — Minecraft Java Edition

The active target is a **Minecraft Java 1.21.1 Fabric mod for PC**. The Bedrock and Android companion-app prototypes are not part of the active implementation.

## Main project
- Source: `java-mod/`
- Minecraft: Java 1.21.1
- Java: 21
- Loader: Fabric
- Build: `gradle build` from `java-mod/`
- CI: GitHub Actions builds the JAR and uploads it as an artifact when compilation succeeds.

## Current development focus
1. Face rig: independent eyes, pupils, blinking, gaze and expressions.
2. Body animation: idle, walk, run, turn, jump, landing and rest.
3. Companion behavior: follow, stay, return and recovery.
4. Context reactions and interactions.
5. Bounded world tasks.
6. Persistent memory and progression.

## Reference mod
The original `mcfriend-1.0.0.jar` is kept in the user's Library and is used only as a technical reference for feature analysis. Its protected source code, textures, models, sounds and dialogue are not copied into this project. The implementation is written independently.

See `REFERENCE_ANALYSIS.md` for the structural feature inventory and `ai/personality/MIKU_PERSONA_RU.md` for the original Miku character specification.

## Validation rule
A feature is not considered finished merely because code was committed. Compilation and in-game behavior on Minecraft Java 1.21.1 are tracked separately.
