package dev.miku.friend.perception;

import dev.miku.friend.entity.MikuEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.player.PlayerEntity;
import java.util.Comparator;
import java.util.List;

public final class MikuPerception {
    private LivingEntity focus;
    private int scanCooldown;
    private String situation="calm";
    public void tick(MikuEntity miku, ServerWorld world) {
        if(scanCooldown-->0)return; scanCooldown=8;
        List<LivingEntity> nearby=world.getEntitiesByClass(LivingEntity.class,miku.getBoundingBox().expand(12),e->e.isAlive()&&e!=miku);
        focus=nearby.stream().min(Comparator.comparingDouble(miku::squaredDistanceTo)).orElse(null);
        boolean threat=nearby.stream().anyMatch(e->e instanceof HostileEntity && e.squaredDistanceTo(miku)<100);
        if(threat){situation="alert";miku.setMood("worried",100);}
        else if(focus instanceof PlayerEntity){situation="social";}
        else {situation="calm";}
        if(focus!=null)miku.getLookControl().lookAt(focus,25,25);
    }
    public LivingEntity focus(){return focus;}
    public String situation(){return situation;}
}
