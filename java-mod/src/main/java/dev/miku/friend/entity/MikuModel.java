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
        body=root.getChild("body"); head=root.getChild("head");
        leftArm=root.getChild("left_arm"); rightArm=root.getChild("right_arm");
        leftLeg=root.getChild("left_leg"); rightLeg=root.getChild("right_leg");
        leftEye=head.getChild("left_eye"); rightEye=head.getChild("right_eye");
        leftPupil=head.getChild("left_pupil"); rightPupil=head.getChild("right_pupil");
        leftPupilWide=head.getChild("left_pupil_wide"); rightPupilWide=head.getChild("right_pupil_wide");
        leftBrow=head.getChild("left_brow"); rightBrow=head.getChild("right_brow");
        mouth=head.getChild("mouth"); closedLeft=head.getChild("closed_left"); closedRight=head.getChild("closed_right");
        hairTop=head.getChild("hair_top"); hairLeft=head.getChild("hair_left"); hairRight=head.getChild("hair_right");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data=new ModelData(); ModelPartData root=data.getRoot();
        root.addChild("body",ModelPartBuilder.create().uv(0,20).cuboid(-4,-6,-2,8,12,4),ModelTransform.pivot(0,12,0));
        root.addChild("head",ModelPartBuilder.create().uv(0,0).cuboid(-4,-8,-4,8,8,8),ModelTransform.pivot(0,5,0));
        root.addChild("left_arm",ModelPartBuilder.create().uv(24,20).cuboid(-1,-1,-1,2,10,2),ModelTransform.pivot(5,7,0));
        root.addChild("right_arm",ModelPartBuilder.create().uv(24,20).cuboid(-1,-1,-1,2,10,2),ModelTransform.pivot(-5,7,0));
        root.addChild("left_leg",ModelPartBuilder.create().uv(32,20).cuboid(-1,0,-1,3,7,3),ModelTransform.pivot(1,18,0));
        root.addChild("right_leg",ModelPartBuilder.create().uv(32,20).cuboid(-2,0,-1,3,7,3),ModelTransform.pivot(-1,18,0));
        ModelPartData h=root.getChild("head");
        h.addChild("left_eye",ModelPartBuilder.create().uv(0,40).cuboid(-3,-4,-4.2f,2,2,1),ModelTransform.NONE);
        h.addChild("right_eye",ModelPartBuilder.create().uv(0,40).cuboid(1,-4,-4.2f,2,2,1),ModelTransform.NONE);
        h.addChild("left_pupil",ModelPartBuilder.create().uv(6,40).cuboid(-2.5f,-3.8f,-4.35f,1,1.5f,1),ModelTransform.NONE);
        h.addChild("right_pupil",ModelPartBuilder.create().uv(6,40).cuboid(1.5f,-3.8f,-4.35f,1,1.5f,1),ModelTransform.NONE);
        h.addChild("left_pupil_wide",ModelPartBuilder.create().uv(6,40).cuboid(-2.7f,-4,-4.4f,1.4f,1.8f,1),ModelTransform.NONE);
        h.addChild("right_pupil_wide",ModelPartBuilder.create().uv(6,40).cuboid(1.3f,-4,-4.4f,1.4f,1.8f,1),ModelTransform.NONE);
        h.addChild("left_brow",ModelPartBuilder.create().uv(0,44).cuboid(-3.2f,-5.3f,-4.25f,2.4f,.5f,1),ModelTransform.NONE);
        h.addChild("right_brow",ModelPartBuilder.create().uv(0,44).cuboid(.8f,-5.3f,-4.25f,2.4f,.5f,1),ModelTransform.NONE);
        h.addChild("mouth",ModelPartBuilder.create().uv(8,44).cuboid(-.7f,-1.7f,-4.2f,1.4f,.5f,1),ModelTransform.NONE);
        h.addChild("closed_left",ModelPartBuilder.create().uv(0,46).cuboid(-3,-3.3f,-4.3f,2,0.35f,1),ModelTransform.NONE);
        h.addChild("closed_right",ModelPartBuilder.create().uv(0,46).cuboid(1,-3.3f,-4.3f,2,0.35f,1),ModelTransform.NONE);
        h.addChild("hair_top",ModelPartBuilder.create().uv(32,0).cuboid(-4.5f,-9,-4.5f,9,3,9),ModelTransform.NONE);
        h.addChild("hair_left",ModelPartBuilder.create().uv(32,12).cuboid(-5,-6,-3,2,6,5),ModelTransform.NONE);
        h.addChild("hair_right",ModelPartBuilder.create().uv(32,12).cuboid(3,-6,-3,2,6,5),ModelTransform.NONE);
        return TexturedModelData.of(data,64,64);
    }

    @Override public void setAngles(MikuEntity entity,float limbAngle,float limbDistance,float animationProgress,float headYaw,float headPitch) {
        head.yaw=headYaw*0.017453292f; head.pitch=headPitch*0.017453292f;
        leftLeg.pitch=MathHelper.cos(limbAngle*.6662f)*1.2f*limbDistance;
        rightLeg.pitch=MathHelper.cos(limbAngle*.6662f+(float)Math.PI)*1.2f*limbDistance;
        leftArm.pitch=MathHelper.cos(limbAngle*.6662f+(float)Math.PI)*.45f*limbDistance;
        rightArm.pitch=MathHelper.cos(limbAngle*.6662f)*.45f*limbDistance;
        boolean blink=(entity.age%91)<4;
        boolean dilated=entity.getPerception().situation().equals("alert") || entity.getMood().equals("worried") || entity.getMood().equals("happy");
        leftEye.visible=rightEye.visible=!blink;
        closedLeft.visible=closedRight.visible=blink;
        leftBrow.pitch=rightBrow.pitch=entity.getMood().equals("worried")?-.18f:0;
        mouth.yaw=entity.getMood().equals("happy")?0.12f:0;
        leftPupil.pivotX=leftPupilWide.pivotX=-2.0f;
        rightPupil.pivotX=rightPupilWide.pivotX=2.0f;
        float targetX=0.0f, targetY=0.0f;
        if(entity.getPerception().focus()!=null) {
            var target=entity.getPerception().focus();
            double dx=target.getX()-entity.getX(), dz=target.getZ()-entity.getZ();
            float relativeYaw=MathHelper.wrapDegrees((float)(Math.toDegrees(Math.atan2(dz,dx))-90)-entity.getYaw());
            targetX=MathHelper.clamp(relativeYaw/55f,-.35f,.35f);
            targetY=MathHelper.clamp((float)(entity.getY()+1.35-target.getEyeY())*.12f,-.25f,.25f);
        }
        face.tick(targetX,targetY,dilated,entity.getMood().equals("happy"));
        leftPupil.pivotX=leftPupilWide.pivotX=-2.0f+face.gazeX();
        rightPupil.pivotX=rightPupilWide.pivotX=2.0f+face.gazeX();
        leftPupil.pivotY=leftPupilWide.pivotY=-3.2f+face.gazeY();
        rightPupil.pivotY=rightPupilWide.pivotY=-3.2f+face.gazeY();
        boolean pupilsExpanded = face.pupilScale() > 1.12f;
        leftPupil.visible=rightPupil.visible=!blink&&!pupilsExpanded;
        leftPupilWide.visible=rightPupilWide.visible=!blink&&pupilsExpanded;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        rootPart.render(matrices, vertices, light, overlay, color);
    }
}
