package dev.miku.friend.animation;

import net.minecraft.util.math.MathHelper;

/**
 * Client-side face animation state. Blink timing is irregular and deterministic per entity,
 * while gaze and pupil response are smoothed independently from head rotation.
 */
public final class MikuFaceController {
    private float gazeX;
    private float gazeY;
    private float pupilScale = 1.0f;
    private float blinkAmount;
    private long nextBlinkAt = -1L;
    private long blinkStartedAt = -1L;
    private int blinkSequence;

    public void tick(float targetX, float targetY, boolean startled, boolean relaxed,
                     float animationProgress, int entityId) {
        gazeX = MathHelper.lerp(0.20f, gazeX, MathHelper.clamp(targetX, -0.85f, 0.85f));
        gazeY = MathHelper.lerp(0.20f, gazeY, MathHelper.clamp(targetY, -0.65f, 0.65f));

        float targetScale = startled ? 1.38f : relaxed ? 1.08f : 0.94f;
        pupilScale = MathHelper.lerp(0.10f, pupilScale, targetScale);

        updateBlink(animationProgress, entityId);
    }

    private void updateBlink(float animationProgress, int entityId) {
        long age = (long) Math.floor(animationProgress);
        if (nextBlinkAt < 0L) {
            nextBlinkAt = age + interval(entityId, blinkSequence++);
        }

        if (blinkStartedAt < 0L && age >= nextBlinkAt) {
            blinkStartedAt = age;
            int sequence = blinkSequence++;
            // Occasional quick second blink, otherwise a naturally varied resting interval.
            nextBlinkAt = age + (hash(entityId, sequence) % 100 < 17
                    ? 12 + hash(entityId, sequence + 31) % 5
                    : interval(entityId, sequence));
        }

        if (blinkStartedAt < 0L) {
            blinkAmount = 0.0f;
            return;
        }

        float progress = MathHelper.clamp((animationProgress - blinkStartedAt) / 5.0f, 0.0f, 1.0f);
        if (progress >= 1.0f) {
            blinkStartedAt = -1L;
            blinkAmount = 0.0f;
            return;
        }

        // Smooth close, brief full closure, smooth reopen.
        float eased = progress < 0.5f
                ? smoothstep(progress * 2.0f)
                : 1.0f - smoothstep((progress - 0.5f) * 2.0f);
        blinkAmount = MathHelper.clamp(eased, 0.0f, 1.0f);
    }

    private static float smoothstep(float value) {
        return value * value * (3.0f - 2.0f * value);
    }

    private static int interval(int entityId, int sequence) {
        return 72 + hash(entityId, sequence) % 91;
    }

    private static int hash(int entityId, int sequence) {
        int value = entityId * 0x45d9f3b + sequence * 0x119de1f3;
        value ^= value >>> 16;
        value *= 0x45d9f3b;
        value ^= value >>> 16;
        return Math.floorMod(value, 1000);
    }

    public float gazeX() { return gazeX; }
    public float gazeY() { return gazeY; }
    public float pupilScale() { return pupilScale; }
    public float blinkAmount() { return blinkAmount; }
    public boolean blinking() { return blinkAmount > 0.50f; }
}
