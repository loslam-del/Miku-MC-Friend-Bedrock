package dev.miku.friend.animation;

import net.minecraft.util.math.MathHelper;

/** Stateful face controller with smooth gaze, expression-driven pupils and tick-based blinking. */
public final class MikuFaceController {
    private float gazeX;
    private float gazeY;
    private float pupilScale = 1.0f;
    private boolean blinking;

    public void tick(float targetX, float targetY, boolean startled, boolean relaxed,
                     float animationProgress, int entityId) {
        gazeX = MathHelper.lerp(0.22f, gazeX, MathHelper.clamp(targetX, -1.0f, 1.0f));
        gazeY = MathHelper.lerp(0.22f, gazeY, MathHelper.clamp(targetY, -1.0f, 1.0f));

        float targetScale = startled ? 1.38f : relaxed ? 1.08f : 0.90f;
        pupilScale = MathHelper.lerp(0.12f, pupilScale, targetScale);

        // Use entity age rather than render-frame counters so blink duration is FPS independent.
        int phase = Math.floorMod((int) Math.floor(animationProgress) + entityId * 19, 113);
        blinking = phase < 3 || ((entityId & 3) == 0 && phase >= 7 && phase < 9);
    }

    public float gazeX() { return gazeX; }
    public float gazeY() { return gazeY; }
    public float pupilScale() { return pupilScale; }
    public boolean blinking() { return blinking; }
}
