# Miku MC Friend — Bedrock

An independent Minecraft Bedrock companion add-on project for Android.

## Target
- Minecraft Bedrock: 1.21.114.01
- Add-on format: Behavior Pack + Resource Pack
- Current prototype: Miku automatically spawns beside each player once per world/player, with a custom entity model, basic idle/walk animation, cookie taming, and owner-follow behavior.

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
- [ ] Independent eyes, pupils, eyelids, blinking, and expressions
- [ ] Stay/return commands and reliable companion modes
- [ ] Contextual dialogue and reactions
- [ ] Persistent memory and bounded world tasks

## Development notes
- Keep the Bedrock implementation independent; use the reference analysis for feature planning, not copied Java code or assets.
- Do not mark a feature as working until it has been tested in the target Minecraft version.
- See [REFERENCE_ANALYSIS.md](REFERENCE_ANALYSIS.md) for the inspected feature inventory and implementation plan.
