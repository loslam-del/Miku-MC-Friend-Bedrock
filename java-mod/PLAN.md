# Java mod development plan

Target: Minecraft Java 1.21.1, Fabric, PC.

The reference `mcfriend-1.0.0.jar` in the user's Library is used only to study broad technical approaches. No protected source, textures, models, sounds or dialogue are copied.

## Stage 1 — Face rig

- [x] Split the face into independently animated eye, pupil, brow and mouth parts.
- [x] Add smooth pupil tracking that is calculated relative to head rotation.
- [x] Keep the owner's gaze as the preferred target; fall back to nearby living entities.
- [x] Add irregular blink timing with occasional double blinks.
- [x] Animate eye closure and show closed-eye lines.
- [x] Add calm/alert pupil presentation states.
- [ ] Verify the model visually in Minecraft Java 1.21.1.
- [ ] Tune eye geometry, eyelid timing and gaze limits after an in-game screenshot/video review.

**Status:** implementation pass committed; build and in-game validation are still pending.

## Stage 2 — Body animation

- [ ] Idle breathing and subtle weight shifts.
- [ ] Walk/run cycle with planted feet.
- [ ] Turning, jumping, landing, sitting and resting.

## Stage 3 — Companion behavior

- [ ] Follow, stay, return and safe recovery.
- [ ] Independent attention and head-look behavior.

## Stage 4 — Context reactions

- [ ] Greeting, gifts, danger, mobs, weather, night and discoveries.
- [ ] Match expressions and gestures to events.

## Stage 5 — Interactions and world tasks

- [ ] Item pickup and small inventory.
- [ ] Home/bed point and simple bounded tasks.
- [ ] Reliable pathing before resource gathering.

## Stage 6 — Memory and progression

- [ ] Remember home, important events and player preferences.
- [ ] Add simple progression only after core behavior is stable.

No Android companion application is part of this plan. The deliverable is the ordinary PC Java Fabric mod.
