package dev.miku.friend.data;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Persistent, bounded memory owned by one Miku entity. */
public final class MikuMemory {
    private static final int MAX_FACTS = 64;
    private static final int MAX_TOPICS = 12;
    private static final int MAX_COUNTERS = 32;

    private final Map<String, String> facts = new LinkedHashMap<>();
    private final Map<String, Integer> counters = new LinkedHashMap<>();
    private final ArrayDeque<String> recentTopics = new ArrayDeque<>();
    private int bond;
    private int interactionCount;
    private long lastInteractionTime = -1L;

    public void remember(String key, String value) {
        if (key == null || key.isBlank() || value == null) return;
        String safeKey = key.length() > 48 ? key.substring(0, 48) : key;
        String safeValue = value.length() > 180 ? value.substring(0, 180) : value;
        facts.remove(safeKey);
        facts.put(safeKey, safeValue);
        while (facts.size() > MAX_FACTS) facts.remove(facts.keySet().iterator().next());
    }

    public String recall(String key) { return facts.getOrDefault(key, ""); }
    public Map<String, String> facts() { return Collections.unmodifiableMap(facts); }
    public int bond() { return bond; }
    public int interactionCount() { return interactionCount; }
    public long lastInteractionTime() { return lastInteractionTime; }

    public String bondStage() {
        if (bond >= 80) return "close";
        if (bond >= 45) return "trusted";
        if (bond >= 15) return "friendly";
        return "new";
    }

    public void strengthenBond() { bond = Math.min(100, bond + 1); }

    public void recordInteraction(String kind, long worldTime) {
        interactionCount = Math.min(1_000_000, interactionCount + 1);
        lastInteractionTime = worldTime;
        increment("interaction_" + kind);
        remember("last_interaction", kind);
        strengthenBond();
        noteTopic(kind);
    }

    public void recordWorldEvent(String event, long worldTime) {
        remember("last_event", event);
        remember("last_event_time", Long.toString(worldTime));
        increment("event_" + eventKey(event));
        noteTopic("world_event");
    }

    public void increment(String key) {
        if (key == null || key.isBlank()) return;
        if (!counters.containsKey(key) && counters.size() >= MAX_COUNTERS) {
            counters.remove(counters.keySet().iterator().next());
        }
        counters.put(key, Math.min(1_000_000, counters.getOrDefault(key, 0) + 1));
    }

    public int count(String key) { return counters.getOrDefault(key, 0); }

    public void noteTopic(String topic) {
        if (topic == null || topic.isBlank()) return;
        recentTopics.remove(topic);
        recentTopics.addFirst(topic.length() > 48 ? topic.substring(0, 48) : topic);
        while (recentTopics.size() > MAX_TOPICS) recentTopics.removeLast();
    }

    public List<String> recentTopics() { return List.copyOf(recentTopics); }

    public void writeNbt(NbtCompound nbt) {
        NbtCompound savedFacts = new NbtCompound();
        facts.forEach(savedFacts::putString);
        nbt.put("MikuFacts", savedFacts);

        NbtCompound savedCounters = new NbtCompound();
        counters.forEach(savedCounters::putInt);
        nbt.put("MikuCounters", savedCounters);

        NbtList topics = new NbtList();
        recentTopics.forEach(topic -> topics.add(NbtString.of(topic)));
        nbt.put("MikuTopics", topics);
        nbt.putInt("MikuBond", bond);
        nbt.putInt("MikuInteractionCount", interactionCount);
        nbt.putLong("MikuLastInteractionTime", lastInteractionTime);
    }

    public void readNbt(NbtCompound nbt) {
        facts.clear();
        if (nbt.contains("MikuFacts", 10)) {
            NbtCompound savedFacts = nbt.getCompound("MikuFacts");
            for (String key : savedFacts.getKeys()) remember(key, savedFacts.getString(key));
        }

        counters.clear();
        if (nbt.contains("MikuCounters", 10)) {
            NbtCompound savedCounters = nbt.getCompound("MikuCounters");
            for (String key : savedCounters.getKeys()) {
                if (counters.size() >= MAX_COUNTERS) break;
                counters.put(key, Math.max(0, savedCounters.getInt(key)));
            }
        }

        recentTopics.clear();
        if (nbt.contains("MikuTopics", 9)) {
            NbtList topics = nbt.getList("MikuTopics", 8);
            for (int i = 0; i < Math.min(topics.size(), MAX_TOPICS); i++)
                recentTopics.addLast(topics.getString(i));
        }
        bond = Math.max(0, Math.min(100, nbt.getInt("MikuBond")));
        interactionCount = Math.max(0, nbt.getInt("MikuInteractionCount"));
        lastInteractionTime = nbt.contains("MikuLastInteractionTime")
                ? nbt.getLong("MikuLastInteractionTime") : -1L;
    }

    private static String eventKey(String event) {
        String key = event.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-zа-я0-9]+", "_");
        return key.length() > 32 ? key.substring(0, 32) : key;
    }
}
