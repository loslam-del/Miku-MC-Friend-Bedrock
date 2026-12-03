# Miku MC Friend — Bedrock

An independent Minecraft Bedrock companion add-on project for Android.

## Target
- Minecraft Bedrock: 1.21.114.01
- Add-on format: Behavior Pack + Resource Pack
- Miku's movement, following, gaze, mob awareness, and reactions are handled by the game.
- Dialogue is handled by an offline JavaScript conversation system inside the Behavior Pack. No separate Android app, WebSocket bridge, internet connection, cloud service, or model download is required.

## Project structure
- `behavior_pack/` — entity behavior, gameplay logic, and the in-game dialogue script
- `behavior_pack/scripts/miku_dialogue.js` — chat listener, Russian intent recognition, response composition, mood, cooldowns, and per-player memory
- `ai/personality/` — personality specification
- `ai/dialogues/` — original dialogue seed material
- `resource_pack/` — model, texture, animation, and client entity files

## Offline conversation system

Address Miku in chat by writing `Мику, сообщение` or `@Мику сообщение`.

The current conversation engine includes:
1. Russian intent recognition for greetings, identity, feelings, thanks, apologies, jokes, boredom, sadness, anger, fear, plans, exploration, building, mining, weather, night, mobs, food, preferences, and friendship.
2. Varied original response banks with repetition avoidance.
3. Per-player conversational state: recent topics, recent replies, mood, conversation count, and a small relationship score.
4. Persistent memory through player dynamic properties where supported by the game runtime.
5. Contextual comments for player damage, nearby hostile mob spawns, and notable ore discoveries.
6. Cooldowns so Miku does not flood the chat.

This is not a neural language model: it recognizes intent and composes/selects contextual responses from original text banks. It cannot understand arbitrary messages as broadly as ChatGPT. The system is designed to work entirely in the game without an external AI.

### Required world setting
The chat interception hook for the target 1.21.114 line uses the pre-release `@minecraft/server` 2.3.0-beta API. Enable the **Beta APIs** experiment in the test world for the chat dialogue listener. Without that experiment, the script may fail to load or may not receive chat messages.

## Current prototype
1. Import and activate both the Behavior Pack and Resource Pack in a test world.
2. Enable the **Beta APIs** experiment in that world's Experiments settings.
3. Enter the world and wait for Miku to spawn beside the player.
4. Open chat and write `Мику, привет!`.
5. Try questions such as `Мику, как дела?`, `Мику, что будем делать?`, or `Мику, что тебе нравится?`.

The automatic spawn, entity AI, script loading, and chat behavior still require in-game validation on Minecraft Bedrock 1.21.114.01. Packaging or JSON validation does not prove that the add-on works in-game.

## Development status
- [x] Behavior Pack manifest
- [x] Resource Pack manifest
- [x] Summonable companion entity
- [x] Automatic first spawn beside each player
- [x] Cookie taming and follow-owner behavior
- [x] Facial rig, gaze, blink, and expression animation prototype
- [x] Hostile mob awareness and avoidance prototype
- [x] Offline dialogue engine added
- [x] In-game chat listener added for addressed messages
- [x] Contextual event reactions added
- [ ] Verify script load with Beta APIs enabled on Bedrock 1.21.114.01
- [ ] Verify chat conversation and persistent memory in-game
- [ ] Verify all animations and entity behaviors in-game
- [ ] Expand dialogue intents, event coverage, and memory recall based on testing

## Development notes
- Keep the Bedrock implementation independent; use the reference analysis for feature planning, not copied Java code or assets.
- Do not mark a feature as working until it has been tested in the target Minecraft version.
- See [REFERENCE_ANALYSIS.md](REFERENCE_ANALYSIS.md) for the inspected feature inventory and implementation plan.
