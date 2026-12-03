# Local AI companion — 4B plan

## Decision
Target a local 4B-class instruct model, quantized for Android. No hosted API, account key, paid inference endpoint, or cloud generation is part of the design.

This repository does not yet contain model weights or an Android inference runtime. The 4B size class is selected as the target; a specific GGUF model must be benchmarked on the exact phone before choosing the final file. Do not claim that the model is already installed or running.

## Planned architecture
1. Bedrock Behavior Pack detects meaningful events and emits compact structured context.
2. A local Android companion/runtime receives events through a supported bridge.
3. The runtime loads a quantized 4B model locally (GGUF with a compatible llama.cpp-based runtime is one candidate).
4. The runtime adds the Miku personality dossier and only relevant recent memories to the prompt.
5. The model returns a small JSON action object: speak/silence, text, mood, expression, gesture, attention, optional memory write.
6. A validator checks schema, length, repetition, relevance, and unsupported claims.
7. Minecraft displays the line and triggers the matching expression/animation.

## Offline and fallback behavior
- Generation must work with airplane mode enabled after the model is installed.
- The add-on must remain playable if the AI companion app is closed or the model is unavailable.
- Use authored dialogue seeds as fallback; do not block game ticks while waiting for inference.
- Never send player data to a remote service.
- Store only compact, user-visible game memories locally and allow them to be cleared.

## Performance requirements
- Load the model lazily and unload it when memory pressure requires.
- Keep prompts compact: personality rules + current event + a few relevant memories, not the entire transcript.
- Run generation asynchronously outside the Bedrock tick loop.
- Use short output limits and a cooldown to avoid repeated chatter.
- Benchmark memory use, generation speed, heat, and battery drain on the actual device. A 16 GB RAM phone does not make all RAM available to the model; Android and Minecraft also need memory.

## Current content
- `personality/MIKU_PERSONA_RU.md`: personality, continuity, memory, dialogue, and JSON contract.
- `dialogues/seed_dialogues_ru.json`: original Russian seed lines with event triggers and context tags.

## Current status
- [x] Choose 4B-class local model as target size.
- [x] Write the first detailed personality dossier.
- [x] Add original contextual seed dialogue.
- [ ] Select and benchmark a specific quantized model on the target phone.
- [x] Expand original contextual dialogue library to 59 categories / 288 lines.
- [ ] Implement Android local inference host.
- [ ] Implement a secure local bridge between the Android host and Bedrock.
- [ ] Implement persistent local memory and dialogue validation.
- [ ] Test offline behavior, latency, memory use, heat, and battery.

## Canon and originality
The reference JAR inventory shows dedicated dialogue, perception, mind/LLM, diary, and task subsystems, and 465 dialogue/response Markdown resources. The Java bytecode has not been decompiled and the full reference dialogue set has not been semantically audited. The dossier therefore distinguishes confirmed structural observations from this project's independently written personality design. Dialogue seeds are original and do not reproduce the reference text.

## Critical Android Bedrock client limitation

The target is the normal Minecraft Bedrock Android client, not Bedrock Dedicated Server. Microsoft documents `@minecraft/server-net` as Dedicated-Server-only; it does not work inside the game client or Realms. Therefore a normal mobile Behavior Pack cannot simply POST to `127.0.0.1` and call a separate Android LLM app. A separate local app can run inference, but that alone does not create a supported communication channel from the retail Bedrock client to that app.

Do not add `@minecraft/server-net` to this mobile pack: it would make the pack fail to load in the target client. A real direct integration requires one of these architectural changes:
- Run the world on a Bedrock Dedicated Server with server networking enabled, then connect that server to a local inference host (but the model would run on the server host, not automatically on the phone).
- Use a supported client-side integration mechanism if Mojang exposes one for the target release; none has been confirmed for this target.

For the requested phone-only, offline setup, we should not pretend that a background Android app can control the in-game companion. The next implementation step is to verify the phone's exact hardware and decide whether to build a standalone local Miku chat/runtime prototype first, or change the Minecraft hosting architecture.

## Hardware caution

The device metadata seen in this session identifies the handset as OPPO CPH2799. OPPO's global CPH2799 specification page lists Helio G100 and 8 GB physical RAM configurations. OPPO's China-market A6 Pro PLN110 lists Dimensity 7300 and up to 16 GB physical RAM, but it is a different model code. The displayed "16 GB" on an Android phone may also include RAM expansion/virtual memory. Do not select or promise a 4B runtime profile until the exact model code and physical RAM are confirmed.
