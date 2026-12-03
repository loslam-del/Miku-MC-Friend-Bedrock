package dev.miku.friend;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.miku.friend.dialogue.MikuDialogue;
import dev.miku.friend.entity.MikuEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class MikuSystems {
    private MikuSystems() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(literal("miku")
                .then(literal("summon").executes(context -> {
                    ServerPlayerEntity player=context.getSource().getPlayerOrThrow();
                    var world=player.getServerWorld();
                    MikuEntity miku=new MikuEntity(MikuFriendMod.MIKU,world);
                    miku.refreshPositionAndAngles(player.getX()+1.0,player.getY(),player.getZ()+1.0,player.getYaw(),0);
                    miku.setCompanionOwner(player.getUuid());
                    world.spawnEntity(miku);
                    context.getSource().sendFeedback(() -> Text.literal("Мику появилась рядом!"),false);
                    return 1;
                }))
                .then(literal("say").then(argument("message",StringArgumentType.greedyString()).executes(context -> {
                    ServerPlayerEntity player=context.getSource().getPlayerOrThrow();
                    var world=player.getServerWorld();
                    MikuEntity miku=world.getEntitiesByClass(MikuEntity.class,player.getBoundingBox().expand(24.0),e->true)
                            .stream().findFirst().orElse(null);
                    if(miku==null){
                        context.getSource().sendFeedback(() -> Text.literal("Рядом нет Мику. Используй /miku summon."),false);
                        return 0;
                    }
                    String answer=MikuDialogue.reply(StringArgumentType.getString(context,"message"),miku.getMemory());
                    context.getSource().sendFeedback(() -> Text.literal("§dМику: §f"+answer),false);
                    return 1;
                })))
                .then(literal("diary").executes(context -> {
                    ServerPlayerEntity player=context.getSource().getPlayerOrThrow();
                    MikuEntity miku=player.getServerWorld().getEntitiesByClass(MikuEntity.class,player.getBoundingBox().expand(32.0),e->true)
                            .stream().findFirst().orElse(null);
                    if(miku==null){
                        context.getSource().sendFeedback(() -> Text.literal("Рядом нет Мику."),false);
                        return 0;
                    }
                    context.getSource().sendFeedback(() -> Text.literal("§dДневник Мику:"),false);
                    for(String entry:miku.getDiary().entries()){
                        context.getSource().sendFeedback(() -> Text.literal("§7• "+entry),false);
                    }
                    return 1;
                }))
                .then(literal("status").executes(context -> {
                    ServerPlayerEntity player=context.getSource().getPlayerOrThrow();
                    MikuEntity miku=player.getServerWorld().getEntitiesByClass(MikuEntity.class,player.getBoundingBox().expand(32.0),e->true)
                            .stream().findFirst().orElse(null);
                    if(miku==null){
                        context.getSource().sendFeedback(() -> Text.literal("Рядом нет Мику."),false);
                        return 0;
                    }
                    String status="Настроение: "+miku.getMood()+" | Связь: "+miku.getMemory().bond()+"/100 | Ситуация: "+miku.getPerception().situation();
                    context.getSource().sendFeedback(() -> Text.literal("§dМику: §f"+status),false);
                    return 1;
                }))
            )
        );
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            // World-level scheduler for future ambient events and shared task coordination.
        });
    }
}
