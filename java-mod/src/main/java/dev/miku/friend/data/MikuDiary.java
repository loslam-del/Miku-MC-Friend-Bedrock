package dev.miku.friend.data;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import java.util.ArrayDeque;
import java.util.List;

/** Small persistent event diary for Miku's personal continuity. */
public final class MikuDiary {
    private final ArrayDeque<String> entries = new ArrayDeque<>();
    private static final int LIMIT = 24;

    public void add(long worldTime, String event) {
        if (event == null || event.isBlank()) return;
        String safe = event.length() > 120 ? event.substring(0, 120) : event;
        entries.addFirst(worldTime + "|" + safe);
        while (entries.size() > LIMIT) entries.removeLast();
    }

    public List<String> entries() {
        return List.copyOf(entries);
    }

    public void writeNbt(NbtCompound nbt) {
        NbtList list = new NbtList();
        for (String entry : entries) list.add(NbtString.of(entry));
        nbt.put("MikuDiary", list);
    }

    public void readNbt(NbtCompound nbt) {
        entries.clear();
        if (!nbt.contains("MikuDiary", 9)) return;
        NbtList list = nbt.getList("MikuDiary", 8);
        for (int i = 0; i < Math.min(list.size(), LIMIT); i++) entries.addLast(list.getString(i));
    }
}
