# Miku Friend — Java Edition

Clean-room companion mod for Minecraft Java 1.21.1 / Fabric / Java 21.

## Implemented systems

- Custom Miku entity with an original model and user-supplied texture.
- Owner binding, following, waiting, idle wandering and threat avoidance.
- Nearby-entity perception and independent gaze focus.
- Animated face: blinks, pupil tracking and expansion, brows, mouth and emotional head poses.
- Body animation: walk cycle, idle breathing, body sway, jump pose and moving hair.
- Persistent bounded memory: remembered facts, topic history, interaction counters, bond score and bond stage.
- Event diary for weather changes and nearby threats.
- Contextual Russian dialogue that can refer to the owner's name and remembered events.
- Cookie befriending, flower gifts, compass observation, clock and paper interactions.
- Commands: `/miku summon`, `/miku say <text>`, `/miku status`, `/miku diary`.

## Controls

- Use a cookie on an unowned Miku to befriend her.
- Give her a flower to increase bond and record the gift.
- Use a compass or clock while interacting to ask what she notices.
- Sneak + empty-hand interact to toggle wait/follow.
- Use `/miku summon` to spawn her beside you.

## Build and verification

Requires JDK 21. Run `gradle build` from this directory. GitHub Actions builds the JAR and uploads it as an artifact when successful.

A green CI run confirms compilation; it does not replace in-game testing on Minecraft Java 1.21.1. The mod is still under active development.

## Reference archive

The reference archive's license reserves its code and bundled assets. This implementation uses independently written code and does not copy its protected source, dialogue, models, textures or sounds.
