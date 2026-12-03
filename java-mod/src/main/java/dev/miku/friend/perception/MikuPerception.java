package dev.miku.friend.perception;

import dev.miku.friend.entity.MikuEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

import java.util.Comparator;
import java.util.List;

/**
 * Lightweight, server-safe perception layer.
 * Threats take priority over social targets; the owner takes priority over
 * unrelated entities when no immediate threat is present.
 */
public final class MikuPerception {
    private static final double SCAN_RADIUS = 14.0;
    private static final double THREAT_RADIUS = 10.0;

    private LivingEntity focus;
    private LivingEntity nearestThreat;
    private int scanCooldown;
    private String situation = "calm";
    private int ticksSinceSeen;

    public void tick(MikuEntity miku, World world) {
        if (scanCooldown-- > 0) {
            if (focus == null || !focus.isAlive() || focus.isRemoved()) focus = null;
            return;
        }
        scanCooldown = 6;

        List<LivingEntity> nearby = world.getEntitiesByClass(
                LivingEntity.class,
                miku.getBoundingBox().expand(SCAN_RADIUS),
                entity -> entity != miku && entity.isAlive() && !entity.isRemoved()
        );

        nearestThreat = nearby.stream()
                .filter(entity -> entity instanceof HostileEntity)
                .filter(entity -> miku.squaredDistanceTo(entity) <= THREAT_RADIUS * THREAT_RADIUS)
                .min(Comparator.comparingDouble(miku::squaredDistanceTo))
                .orElse(null);

        PlayerEntity owner = null;
        if (miku.getCompanionOwner() != null) {
            owner = nearby.stream()
                    .filter(entity -> entity instanceof PlayerEntity)
                    .map(entity -> (PlayerEntity) entity)
                    .filter(player -> player.getUuid().equals(miku.getCompanionOwner()))
                    .findFirst().orElse(null);
        }

        LivingEntity nextFocus;
        if (nearestThreat != null) {
            nextFocus = nearestThreat;
            situation = "alert";
        } else if (owner != null) {
            nextFocus = owner;
            situation = "social";
        } else {
            nextFocus = nearby.stream()
                    .filter(entity -> entity instanceof PlayerEntity || entity instanceof HostileEntity)
                    .filter(entity -> miku.canSee(entity))
                    .min(Comparator.comparingDouble(miku::squaredDistanceTo))
                    .orElse(null);
            situation = nextFocus == null ? "calm" : "curious";
        }

        if (nextFocus != null) {
            focus = nextFocus;
            ticksSinceSeen = 0;
            miku.getLookControl().lookAt(nextFocus, 30.0f, 30.0f);
        } else {
            ticksSinceSeen += 6;
            if (ticksSinceSeen > 50) focus = null;
        }
    }

    public LivingEntity focus() {
        return focus;
    }

    public LivingEntity nearestThreat() {
        return nearestThreat;
    }

    public String situation() {
        return situation;
    }
}
