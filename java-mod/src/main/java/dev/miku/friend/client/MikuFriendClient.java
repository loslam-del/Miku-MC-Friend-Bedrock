package dev.miku.friend.client;

import dev.miku.friend.MikuFriendMod;
import dev.miku.friend.entity.MikuModel;
import dev.miku.friend.entity.MikuRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;

public final class MikuFriendClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(MikuModel.LAYER, MikuModel::getTexturedModelData);
        EntityRendererRegistry.register(MikuFriendMod.MIKU, MikuRenderer::new);
    }
}
