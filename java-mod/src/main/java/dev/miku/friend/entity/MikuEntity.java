package dev.miku.friend.entity;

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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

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
    private long lastThreatDiaryTick = -1000L;
    private boolean wasRaining;
    private BlockPos homePosition;
    private String homeDimension = "";
    private long lastRestHealTick = -200L;

    public MikuEntity(EntityType<? extends MobEntity> type, World world) {
        super(type, world);
        setCustomName(Text.literal("Мику"));
        setCustomNameVisible(false);
    }

    @Override protected void initGoals() {
        goalSelector.add(0, new MikuGoals.AvoidThreatGoal(this));
        goalSelector.add(1, new MikuGoals.ReturnHomeAtNightGoal(this));
        goalSelector.add(2, new MikuGoals.StayNearOwnerGoal(this, 1.15, 3.0f, 18.0f));
        goalSelector.add(3, new MikuGoals.WanderAndObserveGoal(this, 0.85));
        goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 12.0f, 1.0f));
        goalSelector.add(5, new LookAroundGoal(this));
    }

    @Override public boolean isCustomNameVisible() { return false; }

    @Override public void tick() {
        super.tick();
        if (getWorld().isClient) return;

        perception.tick(this, getWorld());
        taskPlanner.tick(this);

        if (moodTicks > 0) moodTicks--;
        else if (!"curious".equals(mood)) mood = "curious";

        if (homePosition != null && isHomeInCurrentDimension()
                && squaredDistanceTo(homePosition.getX() + 0.5, homePosition.getY(), homePosition.getZ() + 0.5) <= 9.0
                && perception.nearestThreat() == null
                && getWorld().getTime() - lastRestHealTick >= 200L
                && getHealth() < getMaxHealth()) {
            heal(1.0f);
            lastRestHealTick = getWorld().getTime();
            if (getHealth() >= getMaxHealth() * 0.9f) setMood("calm", 100);
        }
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

            if (perception.nearestThreat() != null
                    && getWorld().getTime() - lastThreatDiaryTick > 200) {
                recordEvent("Заметила опасного моба: " + perception.nearestThreat().getName().getString());
                lastThreatDiaryTick = getWorld().getTime();
            }
        }
    }

    private void recordEvent(String event) {
        diary.add(getWorld().getTime(), event);
        memory.recordWorldEvent(event, getWorld().getTime());
    }

    private void rememberInteraction(PlayerEntity player, String kind, String diaryText) {
        memory.recordInteraction(kind, getWorld().getTime());
        diary.add(getWorld().getTime(), diaryText);
        memory.remember("owner_name", player.getName().getString());
    }

    @Override public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        boolean isOwner = companionOwner != null && companionOwner.equals(player.getUuid());

        if (isOwner && player.isSneaking() && held.isEmpty()) {
            staying = !staying;
            getNavigation().stop();
            setMood(staying ? "calm" : "happy", 100);
            String answer = staying ? "Хорошо, я подожду здесь." : "Ладно, снова иду с тобой!";
            player.sendMessage(Text.literal("§dМику: §f" + answer), false);
            rememberInteraction(player, staying ? "stay" : "follow", staying
                    ? "Попросили подождать" : "Снова отправилась вслед за хозяином");
            return ActionResult.SUCCESS;
        }

        if (held.isOf(Items.COOKIE) && companionOwner == null) {
            if (!player.getAbilities().creativeMode) held.decrement(1);
            companionOwner = player.getUuid();
            memory.remember("owner_name", player.getName().getString());
            memory.remember("bond_started", Long.toString(getWorld().getTime()));
            rememberInteraction(player, "befriend", "Познакомилась с " + player.getName().getString());
            setMood("happy", 240);
            player.sendMessage(Text.literal("§dМику: §fТеперь я пойду с тобой!"), false);
            return ActionResult.SUCCESS;
        }

        if (isOwner && isFoodGift(held) && getHealth() < getMaxHealth()) {
            String foodName = held.getName().getString();
            if (!player.getAbilities().creativeMode) held.decrement(1);
            heal(held.isOf(Items.GOLDEN_CARROT) || held.isOf(Items.GOLDEN_APPLE) ? 8.0f : 4.0f);
            memory.remember("last_food", foodName);
            memory.increment("food_received");
            rememberInteraction(player, "feeding", "Хозяин угостил её: " + foodName);
            setMood("happy", 220);
            player.sendMessage(Text.literal("§dМику: §fСпасибо, мне стало лучше!"), false);
            return ActionResult.SUCCESS;
        }

        if (isOwner && isGift(held)) {
            String giftName = held.getName().getString();
            if (!player.getAbilities().creativeMode) held.decrement(1);
            memory.remember("last_gift", giftName);
            memory.increment("gifts_received");
            rememberInteraction(player, "gift", "Получила подарок: " + giftName);
            setMood("happy", 260);
            player.sendMessage(Text.literal("§dМику: §fСпасибо! Я запомню этот подарок."), false);
            return ActionResult.SUCCESS;
        }

        if (isOwner && held.isOf(Items.COMPASS)) {
            String answer = perception.focus() == null ? "Пока ничего необычного вокруг не вижу."
                    : "Я заметила рядом: " + perception.focus().getName().getString() + ".";
            player.sendMessage(Text.literal("§dМику: §f" + answer), false);
            rememberInteraction(player, "observation", "Вместе осмотрели окрестности");
            return ActionResult.SUCCESS;
        }

        if (isOwner && held.isOf(Items.CLOCK)) {
            String answer = getWorld().isDay() ? "Сейчас светло." : "Уже темнеет или наступила ночь.";
            player.sendMessage(Text.literal("§dМику: §f" + answer), false);
            rememberInteraction(player, "time_check", "Посмотрели на время суток");
            return ActionResult.SUCCESS;
        }

        if (isOwner && held.isOf(Items.PAPER)) {
            player.sendMessage(Text.literal("§dМику: §f" + MikuDialogue.reply("расскажи, что ты помнишь", memory)), false);
            rememberInteraction(player, "conversation", "Поговорила с хозяином");
            return ActionResult.SUCCESS;
        }

        if (isOwner) {
            player.sendMessage(Text.literal("§dМику: §f" + MikuDialogue.reply("привет", memory)), false);
            rememberInteraction(player, "talk", "Поговорила с хозяином");
            return ActionResult.SUCCESS;
        }
        return super.interactMob(player, hand);
    }

    private static boolean isFoodGift(ItemStack stack) {
        return stack.isOf(Items.APPLE) || stack.isOf(Items.GOLDEN_APPLE)
                || stack.isOf(Items.GOLDEN_CARROT) || stack.isOf(Items.CARROT)
                || stack.isOf(Items.BREAD) || stack.isOf(Items.BAKED_POTATO)
                || stack.isOf(Items.POTATO) || stack.isOf(Items.MELON_SLICE)
                || stack.isOf(Items.COOKIE) || stack.isOf(Items.PUMPKIN_PIE)
                || stack.isOf(Items.COOKED_BEEF) || stack.isOf(Items.COOKED_CHICKEN)
                || stack.isOf(Items.COOKED_PORKCHOP) || stack.isOf(Items.COOKED_MUTTON)
                || stack.isOf(Items.COOKED_RABBIT) || stack.isOf(Items.COOKED_COD)
                || stack.isOf(Items.COOKED_SALMON);
    }

    private static boolean isGift(ItemStack stack) {
        return stack.isOf(Items.DANDELION) || stack.isOf(Items.POPPY)
                || stack.isOf(Items.BLUE_ORCHID) || stack.isOf(Items.ALLIUM)
                || stack.isOf(Items.AZURE_BLUET) || stack.isOf(Items.SUNFLOWER)
                || (stack.isOf(Items.WHITE_TULIP) || stack.isOf(Items.ORANGE_TULIP) || stack.isOf(Items.PINK_TULIP) || stack.isOf(Items.RED_TULIP)) || stack.isOf(Items.OXEYE_DAISY)
                || stack.isOf(Items.CORNFLOWER) || stack.isOf(Items.LILY_OF_THE_VALLEY)
                || stack.isOf(Items.WITHER_ROSE) || stack.isOf(Items.PINK_PETALS)
                || stack.isOf(Items.CHERRY_SAPLING);
    }

    public UUID getCompanionOwner() { return companionOwner; }
    public void setCompanionOwner(UUID owner) { companionOwner = owner; }
    public MikuMemory getMemory() { return memory; }
    public MikuDiary getDiary() { return diary; }
    public MikuPerception getPerception() { return perception; }
    public MikuTaskPlanner getTaskPlanner() { return taskPlanner; }
    public String getMood() { return mood; }
    public boolean isStaying() { return staying; }
    public BlockPos getHomePosition() { return homePosition; }
    public String getHomeDimension() { return homeDimension; }
    public boolean isHomeInCurrentDimension() {
        return !homeDimension.isBlank()
                && homeDimension.equals(getWorld().getRegistryKey().getValue().toString());
    }
    public void setHomePosition(BlockPos position, String dimension) {
        homePosition = position == null ? null : position.toImmutable();
        homeDimension = position == null || dimension == null ? "" : dimension;
    }
    public void setStaying(boolean value) {
        staying = value;
        if (value) getNavigation().stop();
        setMood(value ? "calm" : "happy", 100);
    }
    public void setMood(String mood, int ticks) { this.mood = mood; this.moodTicks = ticks; }

    @Override public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (companionOwner != null) nbt.putUuid("MikuOwner", companionOwner);
        nbt.putString("MikuMood", mood);
        nbt.putBoolean("MikuStaying", staying);
        nbt.putBoolean("MikuWasRaining", wasRaining);
        if (homePosition != null) nbt.putLong("MikuHomePos", homePosition.asLong());
        nbt.putString("MikuHomeDimension", homeDimension);
        nbt.putLong("MikuLastRestHealTick", lastRestHealTick);
        nbt.putLong("MikuLastThreatDiaryTick", lastThreatDiaryTick);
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
        homePosition = nbt.contains("MikuHomePos") ? BlockPos.fromLong(nbt.getLong("MikuHomePos")) : null;
        homeDimension = nbt.getString("MikuHomeDimension");
        lastRestHealTick = nbt.contains("MikuLastRestHealTick") ? nbt.getLong("MikuLastRestHealTick") : -200L;
        lastThreatDiaryTick = nbt.contains("MikuLastThreatDiaryTick")
                ? nbt.getLong("MikuLastThreatDiaryTick") : -1000L;
        memory.readNbt(nbt);
        diary.readNbt(nbt);
    }
}
