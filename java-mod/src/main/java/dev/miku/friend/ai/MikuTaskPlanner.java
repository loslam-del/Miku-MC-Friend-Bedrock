package dev.miku.friend.ai;

import dev.miku.friend.entity.MikuEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

/**
 * Selects one high-level behavior at a time. Navigation itself remains owned
 * by vanilla goals so that pathfinding can be interrupted by other goals.
 */
public final class MikuTaskPlanner {
    public enum Task {
        FLEE_THREAT,
        FOLLOW_OWNER,
        OBSERVE,
        IDLE
    }

    private Task current = Task.IDLE;
    private int reevaluateTicks;
    private int fleeTicks;

    public void tick(MikuEntity miku) {
        if (!(miku.getWorld() instanceof ServerWorld world)) return;
        if (reevaluateTicks-- > 0) return;
        reevaluateTicks = 5;

        LivingEntity threat = miku.getPerception().nearestThreat();
        if (threat instanceof HostileEntity && threat.isAlive()
                && miku.squaredDistanceTo(threat) < 100.0) {
            current = Task.FLEE_THREAT;
            fleeTicks = 30;
            miku.setMood("worried", 100);
            miku.getLookControl().lookAt(threat, 35.0f, 35.0f);

            Vec3d away = miku.getPos().subtract(threat.getPos());
            if (away.lengthSquared() > 0.0001) {
                away = away.normalize();
                double x = miku.getX() + away.x * 7.0;
                double z = miku.getZ() + away.z * 7.0;
                miku.getNavigation().startMovingTo(x, miku.getY(), z, 1.15);
            }
            return;
        }

        if (fleeTicks > 0) {
            fleeTicks -= 5;
            if (fleeTicks > 0) return;
        }

        if (miku.getCompanionOwner() != null) {
            PlayerEntity owner = world.getPlayerByUuid(miku.getCompanionOwner());
            if (owner != null && owner.isAlive()) {
                current = Task.FOLLOW_OWNER;
                if (owner.getHealth() <= owner.getMaxHealth() * 0.4f) {
                    miku.setMood("worried", 80);
                }
                return;
            }
        }

        LivingEntity focus = miku.getPerception().focus();
        if (focus != null && focus.isAlive()) {
            current = Task.OBSERVE;
            miku.getLookControl().lookAt(focus, 25.0f, 25.0f);
        } else {
            current = Task.IDLE;
        }
    }

    public Task current() {
        return current;
    }
}
