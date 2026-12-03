# Miku personality and future dialogue planning

The active deliverable is the ordinary Minecraft Java Fabric mod in `java-mod/`. There is **no Android companion application** and no separate Android bridge in this project.

`personality/MIKU_PERSONA_RU.md` defines Miku's original personality, memory boundaries, speech style and reaction priorities. It is a design document, not a claim that a language model is already integrated.

## Current scope
- Keep the companion self-contained in the Java mod.
- Prioritize perception, face animation, movement and contextual reactions before advanced dialogue generation.
- Do not require an external phone app, cloud endpoint, API key or remote inference service.
- Any future dialogue system must run as part of the PC mod or a separately approved Java-side component; it must not block Minecraft ticks.
- Authored dialogue remains the fallback if advanced generation is unavailable.

## Deferred
A local language-model integration is not part of the current first stage. No model weights, runtime or AI bridge are included or claimed to be working.

## Canon and originality
The reference archive was structurally inspected to identify broad systems such as gaze, blinking, face rendering, perception, diary, dialogue and tasks. This repository implements its own code and original dialogue/personality material. It does not reuse the reference mod's protected assets or text.
