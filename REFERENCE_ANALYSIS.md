# Reference analysis: MC Friend (Fabric JAR)

This note records a structural inspection of the user-provided `resource_pack/entity/mcfriend-1.0.0.jar`. It is a design reference for a separate Bedrock implementation, not a port of its Java code.

## Inspection scope and limits

- Read the JAR ZIP directory and inventoried its 1,641 entries.
- Found 747 Java class files and inspected their package/class names.
- Inventoried bundled assets, including 465 dialogue/response markdown files, face-related resources, sounds, and skill UI assets.
- This is a structural inventory. The Java bytecode was not decompiled, so class names and resource names indicate systems, but do not prove every exact condition, timing, animation curve, or AI decision. Do not describe this as a complete behavioral reverse-engineering.

## Face, gaze, and animation systems indicated by the JAR

Face-related classes include `Aim`, `Blink`, `Eyes`, `Face`, `Faced`, `FacePanel`, `Peeper`, `Peepers`, `Trick`, `Clip`, and `EyeWand`. Client rendering includes `BoryaModel`, `BoryaRenderer`, `FaceLayer`, `PeeperRenderer`, and `EyesDebugRenderer`. Bundled entity textures include `peeper_eyes.png`, `borya.png`, and `borya2.png`.

Design implications for Miku:
- Build the face as independently controllable parts/layers rather than one flat face texture.
- Add timed blinking, gaze/eye tracking, and expression changes as separate systems.
- Treat pupil scaling as a distinct expression effect; verify the source model/texture supports it before implementing.
- Keep head look and eye look separate so her eyes can move without rotating her whole head.

The class inventory supports the presence of dedicated eye/face systems, but does not establish exact blink intervals or pupil-scaling rules.

## Entity and companion behavior systems indicated by the JAR

Relevant entity classes include `BoryaEntity`, `FriendEntity`, `WalkerEntity`, `MineGoal`, `PickUpGoal`, `SearchGoal`, `Steering`, and `Hop`.

Movement/navigation classes include `Breaking`, `Campfires`, `Danger`, `Escape`, `Flood`, `Hazard`, `Heat`, `Move`, `Moves`, `Route`, `Router`, `Surface`, `Terrain`, `Thinker`, and `Tools`.

Other feature packages include:
- `home`: 31 classes, including bed/home/zone/presence/structure systems.
- `task`: 249 classes, indicating a large task/action system.
- `talk`: 23 classes, indicating a dedicated conversation/dialogue system.
- `perception`: 12 classes, indicating world/player/environment sensing.
- `mind`: 8 classes, including `Mind`, `Prompt`, `Llm`, and `Transcript`.
- `diary`: 9 classes, suggesting remembered events/context.
- `meter`: 4 classes, including tiredness and meters.
- `wood`: 9 classes.

Design implications for Miku:
- Separate follow/stay/home modes from moment-to-moment navigation.
- Use small, explicit task states (follow, wait, return, pick up, interact) rather than one giant behavior.
- Add obstacle and hazard awareness before attempting advanced mining or building behavior.
- Keep persistent memory (home, last player location, preferences) separate from temporary action state.
- Make dialogue react to events and context rather than showing random lines.

These are architectural inferences from the inventory, not claims that each behavior is already implemented in our Bedrock add-on.

## Dialogue and reaction coverage

There are 465 bundled dialogue/response markdown files. Prefix counts include:
- `mine`: 70
- `hunger`: 54
- `wood`: 50
- `foe`: 33
- `gift`: 31
- `flower`: 20
- `fight`: 18
- `bed`: 16
- `furnace`: 16
- `follow`: 7
- `blocks`: 7
- `rain`: 7
- `tools`: 6
- `ask`: 5
- `woke`: 5
- `iron`: 5
- `water`: 4
- `inv`: 4

The inventory points to reactions for first meeting, following, gifts, flowers, hunger/food, sleep/bed/home, mining discoveries, tools, inventory, environmental events, and hostile encounters. The Bedrock version should implement its own original short dialogue, not copy the mod's lines.

## Audio and skills

Bundled sounds include six calm clips, five angry clips, and two purr clips, plus a sound registry. There is also a skill clip definition and extensive skill-tree/fight/mine UI art. This suggests mood-linked audio and progression systems. For Bedrock, begin with original optional sound cues and a small set of simple companion upgrades; do not assume the Java UI can be reproduced directly.

## Suggested implementation order for the Bedrock add-on

1. **Face rig:** separate eyes/eyelids/pupils, eye direction, head direction, expression states.
2. **Core locomotion:** idle, walk, run, turn, jump, land, sit/rest.
3. **Companion modes:** follow, stay, return to player, safe teleport recovery.
4. **Context reactions:** greet, notice player, accept gift, react to rain/night/danger, tired/rest.
5. **Simple interactions:** pick up permitted items, carry a small inventory, use a home/bed point.
6. **World tasks:** only after pathing is reliable; start with safe, bounded gathering tasks.
7. **Memory and progression:** remember home and a few player interactions; add simple upgrades later.

## Important implementation note

The current Bedrock model is still a rough humanoid placeholder. Its face is not yet rigged for independent eyelids or pupils. The already-added idle/walk/look animations are only a first pass and have not yet been validated in Minecraft. Face work should wait until the geometry and texture are split into controllable eye parts.
