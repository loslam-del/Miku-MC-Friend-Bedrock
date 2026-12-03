package dev.miku.friend.entity;

import dev.miku.friend.MikuFriendMod;
import dev.miku.friend.ai.MikuGoals;
import dev.miku.friend.ai.MikuTaskPlanner;
import dev.miku.friend.data.MikuMemory;
import dev.miku.friend.data.MikuDiary;
import dev.miku.friend.dialogue.MikuDialogue;
import dev.miku.friend.perception.MikuPerception;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import net.minecraft.nbt.NbtCompound;

import java.util.UUID;

public class MikuEntity extends MobEntity {
    private final MikuMemory memory = new MikuMemory();
    private final MikuDiary diary = new MikuDiary();
    private final MikuPerception perception = new MikuPerception();
    private final MikuTaskPlanner taskPlanner = new MikuTaskPlanner();
    private UUID companionOwner;
    private int moodTicks;
    private String mood = "curious";
    private boolean staying;
    private int lastThreatDiaryTick = -1000;
    private boolean wasRaining;

    public MikuEntity(EntityType<? extends MobEntity> type, World world) {
        super(type, world);
        setCustomName(Text.literal("Мику"));
        setCustomNameVisible(true);
    }

    @Override protected void initGoals() {
        goalSelector.add(0, new MikuGoals.AvoidThreatGoal(this));
        goalSelector.add(1, new MikuGoals.StayNearOwnerGoal(this, 1.15, 3.0f, 18.0f));
        goalSelector.add(2, new MikuGoals.WanderAndObserveGoal(this, 0.85));
        goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 12.0f, 1.0f));
        goalSelector.add(4, new LookAroundGoal(this));
    }

    @Override public void tick() {
        super.tick();
        if (getWorld().isClient) return;

        perception.tick(this, getWorld());
        taskPlanner.tick(this);

        if (moodTicks > 0) moodTicks--;
        else if (!"curious".equals(mood)) mood = "curious";

        if (age % 40 == 0) {
            if (isOnFire()) {
                setMood("scared", 100);
                recordEvent("Испугалась огня");
            } else if (getHealth() < getMaxHealth() * 0.35f) {
                setMood("worried", 100);
            } else if (getWorld().isRaining() && getWorld().isSkyVisible(getBlockPos())) {
                setMood("thoughtful", 80);
                if (!wasRaining) recordEvent("Начался дождь");
            }
            if (wasRaining && !getWorld().isRaining()) recordEvent("Дождь закончился");
            wasRaining = getWorld().isRaining();

            if (perception.nearestThreat() != null && getWorld().getTime() - lastThreatDiaryTick > 200) {
                recordEvent("Заметила опасного моба: " + perception.nearestThreat().getName().getString());
                lastThreatDiaryTick = (int) getWorld().getTime();
            }
        }
    }

    private void recordEvent(String event) {
        diary.add(getWorld().getTime(), event);
        memory.noteTopic("world_event");
        memory.remember("last_event", event);
    }

    @Override public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        boolean isOwner = companionOwner != null && companionOwner.equals(player.getUuid());
        if (isOwner && player.isSneaking() && held.isEmpty()) {
            staying = !staying;
            getNavigation().stop();
            setMood(staying ? "calm" : "happy", 100);
            player.sendMessage(Text.literal(staying ? "§dМику: §fХорошо, я подожду здесь." : "§dМику: §fЛадно, снова иду с тобой!"), false);
            diary.add(getWorld().getTime(), staying ? "Попросили подождать" : "Снова отправилась вслед за хозяином");
            return ActionResult.SUCCESS;
        }
        if (held.isOf(Items.COOKIE) && companionOwner == null) {
            if (!player.getAbilities().creativeMode) held.decrement(1);
            companionOwner = player.getUuid();
            memory.remember("owner_name", player.getName().getString());
            memory.remember("bond_started", Long.toString(getWorld().getTime()));
            memory.strengthenBond();
            diary.add(getWorld().getTime(), "Познакомилась с " + player.getName().getString());
            setMood("happy", 240);
            player.sendMessage(Text.literal("§dМику: §fТеперь я пойду с тобой!"), false);
            return ActionResult.SUCCESS;
        }
        if (isOwner && (held.isOf(Items.DANDELION) || held.isOf(Items.POPPY)
                || held.isOf(Items.BLUE_ORCHID) || held.isOf(Items.ALLIUM)
                || held.isOf(Items.AZURE_BLUET) || held.isOf(Items.SUNFLOWER))) {
            if (!player.getAbilities().creativeMode) held.decrement(1);
            memory.strengthenBond();
            memory.remember("last_gift", held.getItem().toString());
            diary.add(getWorld().getTime(), "Получила подарок: " + held.getName().getString());
            setMood("happy", 260);
            player.sendMessage(Text.literal("§dМику: §fСпасибо за цветочек! Я сохраню его в памяти."), false);
            return ActionResult.SUCCESS;
        }
        if (isOwner && held.isOf(Items.COMPASS)) {
            String answer = perception.focus() == null ? "Пока ничего необычного вокруг не вижу."
                    : "Я заметила рядом: " + perception.focus().getName().getString() + ".";
            player.sendMessage(Text.literal("§dМику: §f" + answer), false);
            memory.noteTopic("observation");
            return ActionResult.SUCCESS;
        }
        if (isOwner && held.isOf(Items.CLOCK)) {
            player.sendMessage(Text.literal("§dМику: §f" + (getWorld().isDay()
                    ? "Сейчас светло." : "Уже темнеет или наступила ночь.")), false);
            memory.noteTopic("time");
            return ActionResult.SUCCESS;
        }
        if (isOwner && held.isOf(Items.PAPER)) {
            player.sendMessage(Text.literal("§dМику: §f" + MikuDialogue.reply("расскажи", memory)), false);
            return ActionResult.SUCCESS;
        }
        if (isOwner) {
            player.sendMessage(Text.literal("§dМику: §f" + MikuDialogue.reply("привет", memory)), false);
            return ActionResult.SUCCESS;
        }
        return super.interactMob(player, hand);
    }

    public UUID getCompanionOwner() { return companionOwner; }
    public void setCompanionOwner(UUID owner) { companionOwner = owner; }
    public MikuMemory getMemory() { return memory; }
    public MikuDiary getDiary() { return diary; }
    public MikuPerception getPerception() { return perception; }
    public MikuTaskPlanner getTaskPlanner() { return taskPlanner; }
    public String getMood() { return mood; }
    public boolean isStaying() { return staying; }
    public void setMood(String mood, int ticks) { this.mood = mood; this.moodTicks = ticks; }

    @Override public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (companionOwner != null) nbt.putUuid("MikuOwner", companionOwner);
        nbt.putString("MikuMood", mood);
        nbt.putBoolean("MikuStaying", staying);
        nbt.putBoolean("MikuWasRaining", wasRaining);
        memory.writeNbt(nbt);
        diary.writeNbt(nbt);
    }

    @Override public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        companionOwner = nbt.containsUuid("MikuOwner") ? nbt.getUuid("MikuOwner") : null;
        mood = nbt.getString("MikuMood");
        if (mood.isBlank()) mood = "curious";
        staying = nbt.getBoolean("MikuStaying");
        wasRaining = nbt.getBoolean("MikuWasRaining");
        memory.readNbt(nbt);
        diary.readNbt(nbt);
    }
}
