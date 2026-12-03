package dev.miku.friend.entity;

import net.minecraft.client.model.*;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import dev.miku.friend.animation.MikuFaceController;

public final class MikuModel extends EntityModel<MikuEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Identifier.of("miku_friend", "miku"), "main");
    private final ModelPart rootPart;
    private final ModelPart head, body, leftArm, rightArm, leftLeg, rightLeg;
    private final ModelPart leftEye, rightEye, leftPupil, rightPupil, leftPupilWide, rightPupilWide;
    private final MikuFaceController face = new MikuFaceController();
    private final ModelPart leftBrow, rightBrow, mouth, closedLeft, closedRight, hairTop, hairLeft, hairRight;

    public MikuModel(ModelPart root) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.rootPart = root;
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
        hairTop = head.getChild("hair_top");
        hairLeft = head.getChild("hair_left");
        hairRight = head.getChild("hair_right");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(16, 16).cuboid(-4, -6, -2, 8, 12, 4), ModelTransform.pivot(0, 12, 0));
        root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4, -8, -4, 8, 8, 8), ModelTransform.pivot(0, 5, 0));
        root.addChild("left_arm", ModelPartBuilder.create().uv(40, 16).cuboid(-1, -1, -1, 2, 10, 2), ModelTransform.pivot(5, 7, 0));
        root.addChild("right_arm", ModelPartBuilder.create().uv(40, 16).cuboid(-1, -1, -1, 2, 10, 2), ModelTransform.pivot(-5, 7, 0));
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
        h.addChild("hair_top", ModelPartBuilder.create().uv(32, 0).cuboid(-4.5f, -9, -4.5f, 9, 3, 9), ModelTransform.NONE);
        h.addChild("hair_left", ModelPartBuilder.create().uv(32, 12).cuboid(-5, -6, -3, 2, 6, 5), ModelTransform.NONE);
        h.addChild("hair_right", ModelPartBuilder.create().uv(32, 12).cuboid(3, -6, -3, 2, 6, 5), ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(MikuEntity entity, float limbAngle, float limbDistance, float animationProgress,
                          float headYaw, float headPitch) {
        String mood = entity.getMood();
        boolean happy = mood.equals("happy");
        boolean worried = mood.equals("worried") || mood.equals("scared");
        boolean curious = mood.equals("curious") || mood.equals("thoughtful");
        boolean startled = entity.getPerception().situation().equals("alert") || worried;
        boolean relaxed = happy || mood.equals("calm");

        float walk = Math.min(1.0f, limbDistance);
        float walkCycle = limbAngle * 0.6662f;
        float idle = MathHelper.sin(animationProgress * 0.08f);

        head.yaw = headYaw * 0.017453292f;
        head.pitch = headPitch * 0.017453292f + (happy ? -0.035f : worried ? 0.075f : 0.0f);
        head.roll = (curious ? 0.10f : worried ? -0.07f : 0.0f) + idle * 0.012f;

        body.pivotY = 12.0f + Math.abs(MathHelper.sin(walkCycle)) * walk * 0.35f + idle * 0.025f;
        body.yaw = MathHelper.sin(animationProgress * 0.06f) * 0.018f;
        leftLeg.pitch = MathHelper.cos(walkCycle) * 1.2f * walk;
        rightLeg.pitch = MathHelper.cos(walkCycle + (float) Math.PI) * 1.2f * walk;
        leftArm.pitch = MathHelper.cos(walkCycle + (float) Math.PI) * 0.45f * walk + idle * 0.025f;
        rightArm.pitch = MathHelper.cos(walkCycle) * 0.45f * walk - idle * 0.025f;
        leftArm.roll = -0.035f + (happy ? -0.08f : 0.0f);
        rightArm.roll = 0.035f + (happy ? 0.08f : 0.0f);

        leftBrow.pitch = rightBrow.pitch = worried ? -0.20f : curious ? 0.10f : happy ? 0.035f : 0.0f;
        leftBrow.roll = worried ? 0.08f : happy ? -0.035f : 0.0f;
        rightBrow.roll = worried ? -0.08f : happy ? 0.035f : 0.0f;
        mouth.pivotY = happy ? -1.95f : worried ? -1.35f : -1.7f;
        mouth.pitch = happy ? 0.12f : worried ? -0.08f : curious ? 0.06f : 0.0f;
        mouth.yaw = happy ? 0.10f : 0.0f;

        hairTop.roll = head.roll * 0.35f;
        hairLeft.roll = 0.035f + head.roll * 0.25f;
        hairRight.roll = -0.035f + head.roll * 0.25f;

        // Eye aim is calculated in head-local space: the head can turn toward a target
        // while the pupils continue to make their own smaller corrective movement.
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

        face.tick(targetX, targetY, startled, relaxed, animationProgress, entity.getId());
        float blinkAmount = face.blinkAmount();
        leftEye.visible = rightEye.visible = blinkAmount < 0.98f;
        leftEye.yScale = rightEye.yScale = Math.max(0.04f, 1.0f - blinkAmount);
        closedLeft.visible = closedRight.visible = blinkAmount > 0.78f;

        // Both normal and expanded pupil meshes share the same eye-local gaze offset.
        leftPupil.pivotX = leftPupilWide.pivotX = face.gazeX();
        rightPupil.pivotX = rightPupilWide.pivotX = face.gazeX();
        leftPupil.pivotY = leftPupilWide.pivotY = face.gazeY();
        rightPupil.pivotY = rightPupilWide.pivotY = face.gazeY();

        boolean pupilsExpanded = face.pupilScale() > 1.16f;
        leftPupil.visible = rightPupil.visible = blinkAmount < 0.18f && !pupilsExpanded;
        leftPupilWide.visible = rightPupilWide.visible = blinkAmount < 0.18f && pupilsExpanded;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        rootPart.render(matrices, vertices, light, overlay, color);
    }
}
