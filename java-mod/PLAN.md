# Java mod development plan

Target: Minecraft Java 1.21.1, Fabric, Java 21. The reference archive is used only to study broad technical approaches; protected code and assets are not reused.

## Implemented

- [x] Custom Miku companion entity, model and user-supplied original texture.
- [x] Owner binding, follow/stay behavior and idle wandering.
- [x] Threat-priority behavior and evasive movement.
- [x] Perception scans, target focus and independent eye tracking.
- [x] Irregular blinking, pupil expansion, emotional face poses.
- [x] Walk cycle, idle breathing, body sway, jump pose and hair movement.
- [x] Persistent bounded facts, topic history, interaction counters and bond stages.
- [x] Event diary for weather and nearby threats.
- [x] Contextual Russian dialogue with limited recall of recent events.
- [x] Cookie befriending, flower gifts, compass observation, clock and paper interactions.

## Remaining major systems

- [ ] In-game verification and animation tuning from screenshots/video.
- [ ] Reliable return-to-owner behavior after teleport/path failure.
- [ ] Item pickup, carrying and safe item handoff.
- [ ] Home/bed discovery, home memory and rest behavior.
- [ ] More expressive gestures: wave, point, sit, look-back and conversational idle.
- [ ] Expanded world perception: block interests, sounds, weather transitions and nearby activity.
- [ ] Dialogue UI / interaction wheel and optional external language model integration.
- [ ] Full survival behavior and robust multiplayer ownership handling.

Each implementation stage must pass the Java 21 Fabric CI build before being treated as verified. In-game behavior still requires a Minecraft 1.21.1 test world.
