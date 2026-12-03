package dev.miku.friend.animation;

import net.minecraft.util.math.MathHelper;

/** Pure face-state controller; rendering consumes its smoothed values. */
public final class MikuFaceController {
    private float gazeX, gazeY, pupilScale=1.0f;
    private int blinkTicks;
    public void tick(float targetX,float targetY,boolean startled,boolean relaxed) {
        gazeX=MathHelper.lerp(.22f,gazeX,MathHelper.clamp(targetX,-1,1));
        gazeY=MathHelper.lerp(.22f,gazeY,MathHelper.clamp(targetY,-1,1));
        float targetScale=startled?1.35f:relaxed?1.12f:.92f;
        pupilScale=MathHelper.lerp(.12f,pupilScale,targetScale);
        if(blinkTicks>0)blinkTicks--;
    }
    public void blink(){blinkTicks=5;}
    public float gazeX(){return gazeX;}
    public float gazeY(){return gazeY;}
    public float pupilScale(){return pupilScale;}
    public boolean blinking(){return blinkTicks>0;}
}
