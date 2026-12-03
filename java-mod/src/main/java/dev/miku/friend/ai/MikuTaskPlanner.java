package dev.miku.friend.ai;

import dev.miku.friend.entity.MikuEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

/** Chooses high-level companion behavior without replacing vanilla navigation. */
public final class MikuTaskPlanner {
    public enum Task { FOLLOW_OWNER, AVOID_THREAT, OBSERVE, IDLE }
    private Task current=Task.IDLE;
    private int reevaluate;

    public void tick(MikuEntity miku) {
        if (!(miku.getWorld() instanceof ServerWorld world) || reevaluate-->0) return;
        reevaluate=10;
        LivingEntity focus=miku.getPerception().focus();
        if (focus instanceof HostileEntity && focus.isAlive() && focus.squaredDistanceTo(miku)<64) {
            current=Task.AVOID_THREAT;
            miku.setMood("worried",100);
            miku.getLookControl().lookAt(focus,35,35);
            Vec3d away=miku.getPos().subtract(focus.getPos()).normalize();
            if (away.lengthSquared()>.01) {
                double x=miku.getX()+away.x*5.0, z=miku.getZ()+away.z*5.0;
                miku.getNavigation().startMovingTo(x,miku.getY(),z,1.05);
            }
            return;
        }
        if (miku.getCompanionOwner()!=null) {
            PlayerEntity owner=world.getPlayerByUuid(miku.getCompanionOwner());
            if (owner!=null && owner.isAlive()) {
                current=Task.FOLLOW_OWNER;
                if (owner.getHealth()<owner.getMaxHealth()*.4f) miku.setMood("worried",80);
                return;
            }
        }
        current=focus!=null?Task.OBSERVE:Task.IDLE;
        if(focus!=null)miku.getLookControl().lookAt(focus,25,25);
    }

    public Task current(){return current;}
}
