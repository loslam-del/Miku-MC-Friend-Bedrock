package dev.miku.friend.entity;

import dev.miku.friend.animation.MikuFaceController;
import net.minecraft.client.model.*;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Animated Miku model: locomotion, breathing, emotional pose, gaze and facial expression. */
public final class MikuModel extends EntityModel<MikuEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Identifier.of("miku_friend", "miku"), "main");
    private final ModelPart rootPart;
    private final ModelPart head, body, leftArm, rightArm, leftLeg, rightLeg;
    private final ModelPart leftEye, rightEye, leftPupil, rightPupil, leftPupilWide, rightPupilWide;
    private final MikuFaceController face = new MikuFaceController();
    private final ModelPart leftBrow, rightBrow, mouth, closedLeft, closedRight;
    private float previousWalk;
    private float idlePhase;

    public MikuModel(ModelPart root) {
        super(RenderLayer::getEntityCutoutNoCull);
        rootPart = root;
        body = root.getChild("body");
        head = root.getChild("head");
        leftArm = root.getChild("left_arm");
        rightArm = root.getChild("right_arm");
        leftLeg = root.getChild("left_leg");
        rightLeg = root.getChild("right_leg");
        leftEye = head.getChild("left_eye");
        rightEye = head.getChild("right_eye");
        leftPupil = head.getChild("left_pupil");
        rightPupil = head.getChild("right_pupil");
        leftPupilWide = head.getChild("left_pupil_wide");
        rightPupilWide = head.getChild("right_pupil_wide");
        leftBrow = head.getChild("left_brow");
        rightBrow = head.getChild("right_brow");
        mouth = head.getChild("mouth");
        closedLeft = head.getChild("closed_left");
        closedRight = head.getChild("closed_right");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(16, 16).cuboid(-4, -6, -2, 8, 12, 4), ModelTransform.pivot(0, 12, 0));
        root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4, -8, -4, 8, 8, 8), ModelTransform.pivot(0, 5, 0));
        root.addChild("left_arm", ModelPartBuilder.create().uv(32, 48).cuboid(-1.5f, -2, -1.5f, 3, 12, 3), ModelTransform.pivot(5, 2, 0));
        root.addChild("right_arm", ModelPartBuilder.create().uv(40, 16).cuboid(-1.5f, -2, -1.5f, 3, 12, 3), ModelTransform.pivot(-5, 2, 0));
        root.addChild("left_leg", ModelPartBuilder.create().uv(0, 16).cuboid(-1, 0, -1, 3, 7, 3), ModelTransform.pivot(1, 18, 0));
        root.addChild("right_leg", ModelPartBuilder.create().uv(16, 48).cuboid(-2, 0, -1, 3, 7, 3), ModelTransform.pivot(-1, 18, 0));

        ModelPartData h = root.getChild("head");
        h.addChild("left_eye", ModelPartBuilder.create().uv(0, 40).cuboid(-3, -4, -4.2f, 2, 2, 1), ModelTransform.NONE);
        h.addChild("right_eye", ModelPartBuilder.create().uv(0, 40).cuboid(1, -4, -4.2f, 2, 2, 1), ModelTransform.NONE);
        h.addChild("left_pupil", ModelPartBuilder.create().uv(6, 40).cuboid(-2.5f, -3.8f, -4.35f, 1, 1.5f, 1), ModelTransform.NONE);
        h.addChild("right_pupil", ModelPartBuilder.create().uv(6, 40).cuboid(1.5f, -3.8f, -4.35f, 1, 1.5f, 1), ModelTransform.NONE);
        h.addChild("left_pupil_wide", ModelPartBuilder.create().uv(6, 40).cuboid(-2.7f, -4, -4.4f, 1.4f, 1.8f, 1), ModelTransform.NONE);
        h.addChild("right_pupil_wide", ModelPartBuilder.create().uv(6, 40).cuboid(1.3f, -4, -4.4f, 1.4f, 1.8f, 1), ModelTransform.NONE);
        h.addChild("left_brow", ModelPartBuilder.create().uv(0, 44).cuboid(-3.2f, -5.3f, -4.25f, 2.4f, .5f, 1), ModelTransform.NONE);
        h.addChild("right_brow", ModelPartBuilder.create().uv(0, 44).cuboid(.8f, -5.3f, -4.25f, 2.4f, .5f, 1), ModelTransform.NONE);
        h.addChild("mouth", ModelPartBuilder.create().uv(8, 44).cuboid(-.7f, -1.7f, -4.2f, 1.4f, .5f, 1), ModelTransform.NONE);
        h.addChild("closed_left", ModelPartBuilder.create().uv(0, 46).cuboid(-3, -3.3f, -4.3f, 2, .35f, 1), ModelTransform.NONE);
        h.addChild("closed_right", ModelPartBuilder.create().uv(0, 46).cuboid(1, -3.3f, -4.3f, 2, .35f, 1), ModelTransform.NONE);
        // Render the actual second skin layer on every body part using the standard 64x64 atlas.
        // Each overlay is parented to its matching limb so it follows animation without sliding.
        h.addChild("head_overlay", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-4, -8, -4, 8, 8, 8, new Dilation(0.25f)), ModelTransform.NONE);
        root.getChild("body").addChild("body_overlay", ModelPartBuilder.create().uv(16, 32)
                .cuboid(-4, -6, -2, 8, 12, 4, new Dilation(0.25f)), ModelTransform.NONE);
        root.getChild("right_arm").addChild("right_arm_overlay", ModelPartBuilder.create().uv(40, 32)
                .cuboid(-1.5f, -2, -1.5f, 3, 12, 3, new Dilation(0.25f)), ModelTransform.NONE);
        root.getChild("left_arm").addChild("left_arm_overlay", ModelPartBuilder.create().uv(48, 48)
                .cuboid(-1.5f, -2, -1.5f, 3, 12, 3, new Dilation(0.25f)), ModelTransform.NONE);
        root.getChild("right_leg").addChild("right_leg_overlay", ModelPartBuilder.create().uv(0, 32)
                .cuboid(-2, 0, -1, 3, 7, 3, new Dilation(0.25f)), ModelTransform.NONE);
        root.getChild("left_leg").addChild("left_leg_overlay", ModelPartBuilder.create().uv(0, 48)
                .cuboid(-1, 0, -1, 3, 7, 3, new Dilation(0.25f)), ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(MikuEntity entity, float limbAngle, float limbDistance, float animationProgress,
                          float headYaw, float headPitch) {
        String mood = entity.getMood();
        boolean happy = mood.equals("happy");
        boolean worried = mood.equals("worried") || mood.equals("scared");
        boolean curious = mood.equals("curious") || mood.equals("thoughtful");
        boolean alert = entity.getPerception().situation().equals("alert") || worried;
        boolean relaxed = happy || mood.equals("calm");
        float walk = MathHelper.clamp(limbDistance, 0.0f, 1.0f);
        float walkCycle = limbAngle * 0.6662f;
        float phase = animationProgress * 0.08f;
        float breath = MathHelper.sin(phase);
        float sway = MathHelper.sin(animationProgress * 0.045f);
        float speed = MathHelper.clamp((float) entity.getVelocity().horizontalLength() * 5.0f, 0.0f, 1.0f);
        float walkBlend = Math.max(walk, speed);
        float emotionBounce = happy ? Math.abs(MathHelper.sin(animationProgress * 0.22f)) * 0.11f : 0.0f;
        float recoil = alert ? MathHelper.sin(animationProgress * 0.18f) * 0.025f : 0.0f;

        head.yaw = headYaw * 0.017453292f;
        head.pitch = headPitch * 0.017453292f + (happy ? -0.07f : worried ? 0.10f : curious ? -0.035f : 0.0f);
        head.roll = (curious ? 0.13f : worried ? -0.09f : 0.0f) + sway * 0.018f;
        head.pivotY = 5.0f - emotionBounce * 2.0f + breath * 0.035f;

        body.pivotY = 12.0f + Math.abs(MathHelper.sin(walkCycle)) * walkBlend * 0.45f
                - emotionBounce + breath * 0.045f;
        body.yaw = MathHelper.sin(walkCycle) * walkBlend * 0.045f + sway * 0.012f;
        body.pitch = alert ? -0.08f : happy ? -0.035f : 0.0f;

        leftLeg.pitch = MathHelper.cos(walkCycle) * 1.18f * walkBlend;
        rightLeg.pitch = MathHelper.cos(walkCycle + (float) Math.PI) * 1.18f * walkBlend;
        leftLeg.roll = MathHelper.sin(walkCycle) * 0.06f * walkBlend;
        rightLeg.roll = -leftLeg.roll;

        leftArm.pitch = MathHelper.cos(walkCycle + (float) Math.PI) * 0.48f * walkBlend + breath * 0.025f;
        rightArm.pitch = MathHelper.cos(walkCycle) * 0.48f * walkBlend - breath * 0.025f;
        leftArm.roll = -0.035f + (happy ? -0.20f : alert ? -0.10f : 0.0f);
        rightArm.roll = 0.035f + (happy ? 0.20f : alert ? 0.10f : 0.0f);
        if (!entity.isOnGround()) {
            leftArm.pitch = -0.55f;
            rightArm.pitch = -0.55f;
            leftLeg.pitch *= 0.35f;
            rightLeg.pitch *= 0.35f;
        }

        leftBrow.pitch = rightBrow.pitch = worried ? -0.24f : curious ? 0.13f : happy ? 0.06f : 0.0f;
        leftBrow.roll = worried ? 0.10f : happy ? -0.045f : 0.0f;
        rightBrow.roll = worried ? -0.10f : happy ? 0.045f : 0.0f;
        mouth.pivotY = happy ? -1.95f : worried ? -1.30f : -1.7f;
        mouth.pitch = happy ? 0.18f : worried ? -0.10f : curious ? 0.08f : 0.0f;
        mouth.yaw = happy ? 0.12f : 0.0f;


        float targetX = MathHelper.sin(animationProgress * 0.027f) * 0.10f;
        float targetY = MathHelper.cos(animationProgress * 0.019f) * 0.06f;
        if (entity.getPerception().focus() != null && entity.getPerception().focus().isAlive()) {
            var target = entity.getPerception().focus();
            double dx = target.getX() - entity.getX();
            double dz = target.getZ() - entity.getZ();
            double dy = target.getEyeY() - (entity.getY() + 1.35);
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            float worldYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
            float localYaw = MathHelper.wrapDegrees(worldYaw - entity.getYaw() - headYaw);
            float worldPitch = (float) -Math.toDegrees(Math.atan2(dy, Math.max(0.001, horizontal)));
            float localPitch = MathHelper.wrapDegrees(worldPitch - headPitch);
            targetX = MathHelper.clamp(localYaw / 38.0f, -0.85f, 0.85f);
            targetY = MathHelper.clamp(localPitch / 28.0f, -0.60f, 0.60f);
        }

        face.tick(targetX, targetY, alert, relaxed, animationProgress, entity.getId());
        float blink = face.blinkAmount();
        leftEye.visible = rightEye.visible = blink < 0.98f;
        leftEye.yScale = rightEye.yScale = Math.max(0.04f, 1.0f - blink);
        closedLeft.visible = closedRight.visible = blink > 0.78f;

        leftPupil.pivotX = leftPupilWide.pivotX = face.gazeX();
        rightPupil.pivotX = rightPupilWide.pivotX = face.gazeX();
        leftPupil.pivotY = leftPupilWide.pivotY = face.gazeY();
        rightPupil.pivotY = rightPupilWide.pivotY = face.gazeY();
        boolean wide = face.pupilScale() > 1.16f;
        leftPupil.visible = rightPupil.visible = blink < 0.18f && !wide;
        leftPupilWide.visible = rightPupilWide.visible = blink < 0.18f && wide;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        rootPart.render(matrices, vertices, light, overlay, color);
    }
}
