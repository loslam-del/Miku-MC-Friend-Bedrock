package dev.miku.friend.ai;

import dev.miku.friend.entity.MikuEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;

/** High-level state selection; movement is delegated to interruptible AI goals. */
public final class MikuTaskPlanner {
    public enum Task { FLEE_THREAT, FOLLOW_OWNER, OBSERVE, IDLE }

    private Task current = Task.IDLE;
    private int reevaluateTicks;

    public void tick(MikuEntity miku) {
        if (!(miku.getWorld() instanceof ServerWorld world)) return;
        if (reevaluateTicks-- > 0) return;
        reevaluateTicks = 5;

        LivingEntity threat = miku.getPerception().nearestThreat();
        if (threat != null && threat.isAlive()
                && miku.squaredDistanceTo(threat) < 100.0) {
            current = Task.FLEE_THREAT;
            miku.setMood("worried", 100);
            return;
        }

        if (miku.isStaying()) { current = Task.IDLE; return; }

        if (miku.getCompanionOwner() != null) {
            PlayerEntity owner = world.getPlayerByUuid(miku.getCompanionOwner());
            if (owner != null && owner.isAlive()) {
                current = Task.FOLLOW_OWNER;
                if (owner.getHealth() <= owner.getMaxHealth() * 0.4f)
                    miku.setMood("worried", 80);
                return;
            }
        }

        LivingEntity focus = miku.getPerception().focus();
        if (focus != null && focus.isAlive()) {
            current = Task.OBSERVE;
            miku.getLookControl().lookAt(focus, 25.0f, 25.0f);
        } else current = Task.IDLE;
    }

    public Task current() { return current; }
}
