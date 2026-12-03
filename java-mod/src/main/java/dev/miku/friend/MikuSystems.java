package dev.miku.friend;

import dev.miku.friend.entity.MikuEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

public final class MikuSystems {
    private MikuSystems(){}
    public static void register(){
        UseEntityCallback.EVENT.register((player,world,hand,entity,hit)->{
            if(world.isClient||!(entity instanceof MikuEntity miku)||!(player instanceof ServerPlayerEntity serverPlayer))return ActionResult.PASS;
            return ActionResult.PASS;
        });
        ServerTickEvents.END_WORLD_TICK.register(world->{
            // World-level scheduler reserved for event memory, ambient reactions and future task planning.
        });
    }
}
