package dev.miku.friend.ai;

import dev.miku.friend.entity.MikuEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos;

import java.util.EnumSet;

public final class MikuGoals {
    private MikuGoals() {}

    /** Runs above following and wandering whenever a hostile mob gets close. */
    public static final class AvoidThreatGoal extends Goal {
        private final MikuEntity miku;
        private LivingEntity threat;
        private int repathDelay;

        public AvoidThreatGoal(MikuEntity miku) {
            this.miku = miku;
            setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            threat = miku.getPerception().nearestThreat();
            return threat != null && threat.isAlive()
                    && miku.squaredDistanceTo(threat) < 100.0;
        }

        @Override
        public boolean shouldContinue() {
            return threat != null && threat.isAlive()
                    && miku.getPerception().nearestThreat() != null
                    && miku.squaredDistanceTo(threat) < 144.0;
        }

        @Override
        public void start() {
            repathDelay = 0;
            miku.setMood("worried", 100);
        }

        @Override
        public void stop() {
            threat = null;
            miku.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (threat == null) return;
            miku.getLookControl().lookAt(threat, 35.0f, 35.0f);
            if (repathDelay-- > 0 && !miku.getNavigation().isIdle()) return;
            repathDelay = 12;

            Vec3d away = miku.getPos().subtract(threat.getPos());
            if (away.lengthSquared() < 0.0001) {
                away = new Vec3d(miku.getRandom().nextDouble() - 0.5, 0,
                        miku.getRandom().nextDouble() - 0.5);
            }
            away = away.normalize();
            double x = miku.getX() + away.x * 8.0;
            double z = miku.getZ() + away.z * 8.0;
            miku.getNavigation().startMovingTo(x, miku.getY(), z, 1.18);
        }
    }

    /** Return to a remembered home point during nighttime. */
    public static final class ReturnHomeAtNightGoal extends Goal {
        private final MikuEntity miku;
        private int repathDelay;

        public ReturnHomeAtNightGoal(MikuEntity miku) {
            this.miku = miku;
            setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override public boolean canStart() {
            BlockPos home = miku.getHomePosition();
            return home != null && miku.isHomeInCurrentDimension() && !miku.isStaying() && miku.getWorld().isNight()
                    && miku.squaredDistanceTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5) > 9.0;
        }

        @Override public boolean shouldContinue() {
            BlockPos home = miku.getHomePosition();
            return home != null && !miku.isStaying() && miku.getWorld().isNight()
                    && miku.squaredDistanceTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5) > 4.0;
        }

        @Override public void start() { repathDelay = 0; }
        @Override public void stop() { miku.getNavigation().stop(); }

        @Override public void tick() {
            BlockPos home = miku.getHomePosition();
            if (home == null) return;
            miku.getLookControl().lookAt(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
            if (repathDelay-- <= 0 || miku.getNavigation().isIdle()) {
                repathDelay = 30;
                miku.getNavigation().startMovingTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0.95);
            }
        }
    }

    public static final class StayNearOwnerGoal extends Goal {
        private final MikuEntity miku;
        private final double speed;
        private final float minDistance;
        private PlayerEntity owner;
        private int repathDelay;

        public StayNearOwnerGoal(MikuEntity miku, double speed, float minDistance, float ignoredMaxDistance) {
            this.miku = miku;
            this.speed = speed;
            this.minDistance = minDistance;
            setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            if (miku.getCompanionOwner() == null || miku.isStaying()
                    || miku.getPerception().nearestThreat() != null) return false;
            owner = miku.getWorld() instanceof ServerWorld world
                    ? world.getPlayerByUuid(miku.getCompanionOwner()) : null;
            return owner != null && owner.isAlive()
                    && miku.squaredDistanceTo(owner) > minDistance * minDistance;
        }

        @Override
        public boolean shouldContinue() {
            return owner != null && owner.isAlive() && !miku.isStaying()
                    && miku.getPerception().nearestThreat() == null
                    && miku.getCompanionOwner() != null
                    && miku.squaredDistanceTo(owner) > minDistance * minDistance;
        }

        @Override
        public void start() { repathDelay = 0; }

        @Override
        public void stop() {
            owner = null;
            miku.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (owner == null) return;
            miku.getLookControl().lookAt(owner, 30.0f, 30.0f);
            if (repathDelay-- <= 0 || miku.getNavigation().isIdle()) {
                repathDelay = 10;
                miku.getNavigation().startMovingTo(owner, speed);
            }
        }
    }

    public static final class WanderAndObserveGoal extends Goal {
        private final MikuEntity miku;
        private final double speed;
        private int duration;

        public WanderAndObserveGoal(MikuEntity miku, double speed) {
            this.miku = miku;
            this.speed = speed;
            setControls(EnumSet.of(Control.MOVE));
        }

        private boolean ownerUnavailable() {
            if (miku.getCompanionOwner() == null) return true;
            if (!(miku.getWorld() instanceof ServerWorld world)) return false;
            PlayerEntity owner = world.getPlayerByUuid(miku.getCompanionOwner());
            return owner == null || !owner.isAlive();
        }

        @Override
        public boolean canStart() {
            return ownerUnavailable() && !miku.isStaying()
                    && miku.getPerception().nearestThreat() == null
                    && miku.getNavigation().isIdle() && miku.getRandom().nextInt(80) == 0;
        }

        @Override
        public boolean shouldContinue() {
            return duration-- > 0 && !miku.getNavigation().isIdle()
                    && ownerUnavailable() && !miku.isStaying()
                    && miku.getPerception().nearestThreat() == null;
        }

        @Override
        public void start() {
            duration = 60;
            double angle = miku.getRandom().nextDouble() * Math.PI * 2.0;
            double radius = 2.0 + miku.getRandom().nextDouble() * 4.0;
            double centerX = miku.getX();
            double centerZ = miku.getZ();
            BlockPos home = miku.getHomePosition();
            if (home != null && miku.isHomeInCurrentDimension()
                    && miku.squaredDistanceTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5) > 100.0) {
                centerX = home.getX() + 0.5;
                centerZ = home.getZ() + 0.5;
            }
            double targetX = centerX + Math.cos(angle) * radius;
            double targetZ = centerZ + Math.sin(angle) * radius;
            miku.getNavigation().startMovingTo(targetX, miku.getY(), targetZ, speed);
        }

        @Override
        public void stop() { miku.getNavigation().stop(); }
    }
}
