package dev.miku.friend;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.miku.friend.dialogue.MikuDialogue;
import dev.miku.friend.entity.MikuEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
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
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    var world = player.getServerWorld();
                    MikuEntity existing = findOwnedMiku(player);
                    if (existing != null) {
                        context.getSource().sendFeedback(() -> Text.literal("Мику уже находится в этом мире рядом с тобой."), false);
                        return 0;
                    }
                    MikuEntity miku = new MikuEntity(MikuFriendMod.MIKU, world);
                    miku.refreshPositionAndAngles(player.getX() + 1.0, player.getY(), player.getZ() + 1.0, player.getYaw(), 0);
                    miku.setCompanionOwner(player.getUuid());
                    world.spawnEntity(miku);
                    context.getSource().sendFeedback(() -> Text.literal("Мику появилась рядом!"), false);
                    return 1;
                }))
                .then(literal("say").then(argument("message", StringArgumentType.greedyString()).executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    MikuEntity miku = findOwnedMiku(player);
                    if (miku == null) {
                        context.getSource().sendFeedback(() -> Text.literal("Твоей Мику поблизости нет. Используй /miku summon."), false);
                        return 0;
                    }
                    String input = StringArgumentType.getString(context, "message");
                    String answer = MikuDialogue.reply(input, miku.getMemory());
                    miku.getMemory().recordInteraction("chat", player.getServerWorld().getTime());
                    miku.getDiary().add(player.getServerWorld().getTime(), "Поговорила с " + player.getName().getString());
                    context.getSource().sendFeedback(() -> Text.literal("§dМику: §f" + answer), false);
                    return 1;
                })))
                .then(literal("sethome").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    MikuEntity miku = findOwnedMiku(player);
                    if (miku == null) return missing(context.getSource());
                    miku.setHomePosition(player.getBlockPos(), player.getWorld().getRegistryKey().getValue().toString());
                    miku.getMemory().remember("home_dimension", player.getWorld().getRegistryKey().getValue().toString());
                    context.getSource().sendFeedback(() -> Text.literal("Дом Мику запомнен в этой точке."), false);
                    return 1;
                }))
                .then(literal("home").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    MikuEntity miku = findOwnedMiku(player);
                    if (miku == null) return missing(context.getSource());
                    if (miku.getHomePosition() == null) {
                        context.getSource().sendFeedback(() -> Text.literal("Сначала задай дом командой /miku sethome."), false);
                        return 0;
                    }
                    var home = miku.getHomePosition();
                    if (!miku.isHomeInCurrentDimension()) {
                        context.getSource().sendFeedback(() -> Text.literal("Дом находится в другом измерении. Перемести Мику туда и снова задай точку через /miku sethome."), false);
                        return 0;
                    }
                    miku.getNavigation().startMovingTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 1.0);
                    context.getSource().sendFeedback(() -> Text.literal("Мику направляется домой."), false);
                    return 1;
                }))
                .then(literal("stay").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    MikuEntity miku = findOwnedMiku(player);
                    if (miku == null) return missing(context.getSource());
                    miku.setStaying(true);
                    context.getSource().sendFeedback(() -> Text.literal("Мику останется на месте."), false);
                    return 1;
                }))
                .then(literal("follow").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    MikuEntity miku = findOwnedMiku(player);
                    if (miku == null) return missing(context.getSource());
                    miku.setStaying(false);
                    context.getSource().sendFeedback(() -> Text.literal("Мику снова следует за тобой."), false);
                    return 1;
                }))
                .then(literal("diary").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    MikuEntity miku = findOwnedMiku(player);
                    if (miku == null) return missing(context.getSource());
                    context.getSource().sendFeedback(() -> Text.literal("§dДневник Мику:"), false);
                    for (String entry : miku.getDiary().entries())
                        context.getSource().sendFeedback(() -> Text.literal("§7• " + entry), false);
                    return 1;
                }))
                .then(literal("memory").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    MikuEntity miku = findOwnedMiku(player);
                    if (miku == null) return missing(context.getSource());
                    var memory = miku.getMemory();
                    context.getSource().sendFeedback(() -> Text.literal("§dПамять Мику:"), false);
                    context.getSource().sendFeedback(() -> Text.literal("§fСвязь: " + memory.bondStage()
                            + " (" + memory.bond() + "/100), разговоров и действий: " + memory.interactionCount()), false);
                    String owner = memory.recall("owner_name");
                    if (!owner.isBlank())
                        context.getSource().sendFeedback(() -> Text.literal("§fХозяин: " + owner), false);
                    String event = memory.recall("last_event");
                    if (!event.isBlank())
                        context.getSource().sendFeedback(() -> Text.literal("§fПоследнее событие: " + event), false);
                    String gift = memory.recall("last_gift");
                    if (!gift.isBlank())
                        context.getSource().sendFeedback(() -> Text.literal("§fПоследний подарок: " + gift), false);
                    return 1;
                }))
                .then(literal("status").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    MikuEntity miku = findOwnedMiku(player);
                    if (miku == null) return missing(context.getSource());
                    String status = "Настроение: " + miku.getMood()
                            + " | Связь: " + miku.getMemory().bondStage() + " " + miku.getMemory().bond() + "/100"
                            + " | Поведение: " + miku.getTaskPlanner().current()
                            + " | Ситуация: " + miku.getPerception().situation()
                            + " | " + (miku.isStaying() ? "Ждёт" : "Следует")
                            + " | Дом: " + (miku.getHomePosition() == null ? "не задан" : miku.getHomePosition().toShortString() + " (" + miku.getHomeDimension() + ")");
                    context.getSource().sendFeedback(() -> Text.literal("§dМику: §f" + status), false);
                    return 1;
                }))
            )
        );
    }

    private static MikuEntity findOwnedMiku(ServerPlayerEntity player) {
        return player.getServerWorld().getEntitiesByClass(
                MikuEntity.class, player.getBoundingBox().expand(64.0),
                entity -> player.getUuid().equals(entity.getCompanionOwner()))
                .stream()
                .min((a, b) -> Double.compare(player.squaredDistanceTo(a), player.squaredDistanceTo(b)))
                .orElse(null);
    }

    private static int missing(net.minecraft.server.command.ServerCommandSource source) {
        source.sendFeedback(() -> Text.literal("Твоей Мику поблизости нет. Используй /miku summon."), false);
        return 0;
    }
}
