package dev.miku.friend.data;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import java.util.*;

public final class MikuMemory {
    private final Map<String,String> facts = new LinkedHashMap<>();
    private final ArrayDeque<String> recentTopics = new ArrayDeque<>();
    private int bond;
    public void remember(String key,String value){if(key==null||value==null)return;facts.put(key,value.length()>180?value.substring(0,180):value);}
    public String recall(String key){return facts.getOrDefault(key,"");}
    public Map<String,String> facts(){return Collections.unmodifiableMap(facts);}
    public int bond(){return bond;}
    public void strengthenBond(){bond=Math.min(100,bond+1);}
    public void noteTopic(String topic){if(topic==null||topic.isBlank())return;recentTopics.remove(topic);recentTopics.addFirst(topic);while(recentTopics.size()>8)recentTopics.removeLast();}
    public List<String> recentTopics(){return List.copyOf(recentTopics);}
    public void writeNbt(NbtCompound nbt){NbtCompound f=new NbtCompound();facts.forEach(f::putString);nbt.put("MikuFacts",f);NbtList list=new NbtList();recentTopics.forEach(t->list.add(NbtString.of(t)));nbt.put("MikuTopics",list);nbt.putInt("MikuBond",bond);}
    public void readNbt(NbtCompound nbt){facts.clear();if(nbt.contains("MikuFacts",10)){NbtCompound f=nbt.getCompound("MikuFacts");for(String k:f.getKeys())facts.put(k,f.getString(k));}recentTopics.clear();if(nbt.contains("MikuTopics",9)){NbtList l=nbt.getList("MikuTopics",8);for(int i=0;i<l.size();i++)recentTopics.addLast(l.getString(i));}bond=Math.max(0,Math.min(100,nbt.getInt("MikuBond")));}
}
