# Miku Local — Android prototype

This is the Miku-specific Android layer for a local GGUF chat app. The build workflow combines it with the Android application and JNI inference library from the pinned upstream [llama.cpp Android example](https://github.com/ggml-org/llama.cpp/tree/75d911fff3e880fda4d5eadb3bba22bcebbb7293/examples/llama.android).

## Implemented in this first prototype

- GGUF file picker and copy into app-private storage.
- On-device llama.cpp inference through the upstream Android JNI engine.
- Miku's Russian system persona is applied immediately after model loading.
- Up to 12 conversation turns are saved locally; the latest 8 are supplied as continuity memory after reopening the app.
- Long-press the model/status area to clear saved conversation memory.
- Generation is limited to 384 tokens per turn as a conservative starting point.
- This app layer adds no internet permission and sends no prompts to a remote service.

## Important limits

- Model weights are not included. The user must import a compatible `.gguf` file.
- A 4B Q4 model is the target, not a measured guarantee on the phone. The 8 GB physical-RAM device may still run slowly or close the app depending on the exact model, context size, Android memory pressure and temperature.
- This first version is a standalone chat. It does **not** read the Minecraft world, see entities, or control the Bedrock companion.
- The workflow downloads the pinned llama.cpp source during CI because its native runtime is large; it is not vendored into this repository.
- No successful APK build or on-device inference test is claimed until GitHub Actions completes and the APK is tried on the phone.

## Build

Push to `main` or run **Build Miku Android APK** from GitHub Actions. The workflow assembles the upstream Android runtime, overlays `MikuMainActivity.kt`, and uploads `app-debug.apk` as a workflow artifact.
