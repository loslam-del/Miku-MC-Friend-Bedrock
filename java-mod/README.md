# Miku Friend — Java Edition

Clean-room Fabric companion mod for Minecraft Java 1.21.1 / Java 21. The Java PC implementation is isolated in this branch and does not alter the Bedrock add-on. It does not copy McFriend's protected source, dialogue files, models, textures, or sounds.

## Current implementation

- Custom Miku companion entity and original 64×64 texture.
- Follow-owner and idle wandering goals, threat avoidance, owner stay/wait toggle.
- Perception scan for nearby living entities and hostile mobs; gaze focus and situation state.
- Face model with eye tracking, blink states, mood-based brows/mouth, and pupil expansion states.
- Persistent owner link, bond score, remembered facts, recent topics, and a 24-entry event diary.
- Original Russian contextual dialogue for greetings, mining, danger, food, weather, home, following, and thanks.
- Interactions: cookie to befriend, flowers as gifts, compass to ask about nearby entities, clock for time-of-day, paper for conversation.
- Commands: `/miku summon`, `/miku say <text>`, `/miku status`, `/miku diary`.

## Controls

- Use a cookie on an unowned Miku to befriend her.
- Give her a flower to increase bond.
- Use a compass or clock while interacting to ask what she notices.
- Sneak + empty-hand interact to toggle wait/follow.
- Use `/miku summon` to spawn her beside you if she is not present.

## Build

Requires JDK 21 and Gradle 8.10.2. From this directory run:

```sh
gradle build
```

GitHub Actions builds the project and uploads the resulting JAR as an artifact when the build succeeds.

## Validation status

This is an active development build, not a finished release. CI has reached Java compilation and exposed model API mismatches; those are being corrected before a playable JAR can be called complete. A successful compile alone will not count as in-game testing.

## License note

The reference archive declares All-Rights-Reserved. This project is a clean-room implementation and intentionally does not reuse its source or bundled assets. Obtain permission before reusing those materials.
