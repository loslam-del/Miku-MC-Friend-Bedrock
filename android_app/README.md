# Miku Local — Android app and Bedrock bridge

This Android app combines the pinned upstream [llama.cpp Android example](https://github.com/ggml-org/llama.cpp/tree/75d911fff3e880fda4d5eadb3bba22bcebbb7293/examples/llama.android) with Miku's local chat and a same-device Minecraft Bedrock WebSocket bridge.

## Implemented

- Import a local GGUF model and run inference on-device through llama.cpp JNI.
- Keep up to 12 conversation turns locally; latest 8 are supplied as continuity memory.
- Tap the status area to start/stop a WebSocket listener on `127.0.0.1:6464`.
- The listener binds to loopback only; it is not exposed to the Wi-Fi/LAN.
- Accept the Bedrock `/connect` WebSocket handshake and subscribe to the `PlayerMessage` event.
- Display Minecraft chat messages inside the Miku app.
- If a GGUF model is loaded, generate a short Russian reply locally and send it back into Minecraft with a `say` command.
- Long-press the status area to clear local chat memory.
- No cloud inference or remote model API is used. Android's INTERNET permission is added only because the local TCP/WebSocket listener uses sockets.

## Phone test

1. Build/install the APK from the **Build Miku Android APK** GitHub Actions artifact.
2. Open Miku Local and tap the status text once. It should show that the bridge is listening on `127.0.0.1:6464`.
3. Keep Miku Local running, switch to Minecraft Bedrock 1.21.114.01, and open a world with cheats enabled.
4. In Minecraft settings, enable **WebSockets**. If the client has a separate **Require Encrypted WebSockets** option, turn it off for this local `ws://` test.
5. In chat, enter `/connect 127.0.0.1:6464`.
6. Return to Miku Local. The status should say Minecraft connected.
7. Send a normal message in Minecraft chat. It should appear in Miku Local. If a GGUF model is loaded, Miku should answer in the Minecraft chat.

To disconnect, enter `/connect` with no address in Minecraft, or tap the status area in Miku Local to stop the bridge.

## Limits / honest test status

- This is an initial compatibility build, not a confirmed 100% working integration. The Bedrock legacy WebSocket protocol is poorly maintained and can differ between game versions. The actual test on Bedrock 1.21.114.01 and the user's OPPO is still required.
- The bridge currently subscribes only to `PlayerMessage`; it does not yet stream mob, movement, or world-state events.
- The Bedrock companion's Behavior Pack remains responsible for Miku's movement and scripted reactions. This bridge is for chat/event handoff only.
- The bridge runs in the app process. Keep Miku Local open in the background while Minecraft is running; Android may stop background processes under memory pressure. Test the bridge before loading the 4B model.
- A 4B Q4 model is only a target. Performance and memory use have not been benchmarked on the phone.
- Model weights are not included; import a compatible `.gguf` file yourself.
- The CI workflow downloads the pinned llama.cpp source and builds the APK. No successful APK build or on-device test is claimed until Actions succeeds and the phone test is completed.
