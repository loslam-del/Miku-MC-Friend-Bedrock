package dev.miku.friend.entity;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public final class MikuRenderer extends MobEntityRenderer<MikuEntity,MikuModel> {
    private static final Identifier TEXTURE=Identifier.ofVanilla("textures/entity/allay/allay.png");
    public MikuRenderer(EntityRendererFactory.Context context) {
        super(context,new MikuModel(context.getPart(MikuModel.LAYER)),0.35f);
    }
    @Override public Identifier getTexture(MikuEntity entity) { return TEXTURE; }
}
