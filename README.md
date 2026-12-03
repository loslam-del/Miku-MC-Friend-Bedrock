# Miku MC Friend — Bedrock

An independent Minecraft Bedrock companion add-on project for Android.

## Target
- Minecraft Bedrock: 1.21.114.01
- Add-on format: Behavior Pack + Resource Pack
- Current prototype: Miku automatically spawns beside each player once per world/player. The add-on now has a first facial rig pass (separate eyes, pupils, eyelids and brows), blink/gaze animations, player/mob gaze goals, expressive facial states (neutral/curious/happy/alert), and cautious behavior around hostile mobs, a dedicated creeper avoidance radius, and a greeting wave while moving with her owner, a small owner-bonded idle motion, a surprised reaction to abrupt gaze shifts, and flower-based attraction. In-game validation is still pending.

## Project structure
- `behavior_pack/` — entity behavior and gameplay logic
- `resource_pack/` — model, texture, animation, and client entity files

## Current prototype
1. Import and activate **both** the Behavior Pack and Resource Pack in a test world.
2. When a player enters the world, Miku should appear about 1.5 blocks beside them automatically.
3. Miku currently appears untamed. Offer her a cookie to tame her.
4. After taming, she should follow her owner. Holding a cookie also attracts an untamed Miku.

The automatic first-spawn check is implemented with a Behavior Pack tick function and a player tag, so it should not repeatedly create Miku every tick. The follow behavior uses Bedrock's built-in owner navigation. Both behaviors still need in-game testing on Minecraft Bedrock 1.21.114.01.

## Status
- [x] Behavior Pack manifest
- [x] Resource Pack manifest
- [x] Summonable companion entity
- [x] Automatic first spawn beside each player
- [x] Basic humanoid geometry and texture
- [x] Idle and walk animation bindings
- [x] Cookie taming
- [x] Follow-owner behavior with teleport recovery
- [x] Removed the overlapping idle/look animation trigger
- [ ] Verify pack import and automatic spawn in Minecraft Bedrock 1.21.114.01
- [ ] Replace placeholder appearance with the finished Miku model/texture
- [x] First independent eye/pupil/eyelid/brow rig and blink/gaze animation pass (needs in-game visual tuning)
- [x] Head and pupil gaze tracking with separate movement layers (needs in-game tuning)
- [x] Context face reaction for fire and low-health states (needs in-game tuning)
- [x] Contextual neutral, curious, happy and alert expression states (needs in-game visual tuning)
- [x] Greeting wave while moving with the owner (needs in-game animation tuning)
- [x] Surprised expression for abrupt target shifts and subtle bonded idle motion (needs in-game tuning)
- [x] Three rotating animation variants each for idle, curiosity, happiness, greeting, surprise and danger reactions (needs in-game visual tuning)
- [x] Flower attraction added alongside cookie taming (needs in-game AI testing)
- [ ] Full expression states and reliable independent eye tracking
- [x] Target-aware pupil dilation: pupils widen with larger gaze angles (needs in-game visual tuning)
- [x] Mob awareness: gaze targets the broad `mob` family; hostile monsters and creepers trigger avoidance (needs in-game AI testing)
- [x] Panic movement after taking damage (needs in-game AI testing)
- [ ] Stay/return commands and reliable companion modes
- [ ] Contextual dialogue and reactions (greeting, gifts, danger, weather, sleep, discoveries)
- [ ] Persistent memory and bounded world tasks

## Development notes
- Keep the Bedrock implementation independent; use the reference analysis for feature planning, not copied Java code or assets.
- Do not mark a feature as working until it has been tested in the target Minecraft version.
- See [REFERENCE_ANALYSIS.md](REFERENCE_ANALYSIS.md) for the inspected feature inventory and implementation plan.

## Local AI companion
- A 4B-class offline model is the selected target; Android inference and the game bridge are not yet implemented.
- See [AI integration plan](ai/README.md), [Miku personality dossier](ai/personality/MIKU_PERSONA_RU.md), and [original contextual dialogue seeds](ai/dialogues/seed_dialogues_ru.json).

**Integration note:** The mobile Bedrock client does not expose the Dedicated-Server-only `@minecraft/server-net` API. See [AI integration status](ai/README.md) before assuming an Android local app can directly control the in-game companion.
