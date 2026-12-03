package dev.miku.friend.ai;

import dev.miku.friend.entity.MikuEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.EnumSet;

public final class MikuGoals {
    private MikuGoals() {}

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
            if (miku.getCompanionOwner() == null || miku.isStaying()) return false;
            owner = miku.getWorld() instanceof ServerWorld world
                    ? world.getPlayerByUuid(miku.getCompanionOwner()) : null;
            return owner != null && owner.isAlive()
                    && miku.squaredDistanceTo(owner) > minDistance * minDistance;
        }

        @Override
        public boolean shouldContinue() {
            return owner != null && owner.isAlive() && !miku.isStaying()
                    && miku.getCompanionOwner() != null
                    && miku.squaredDistanceTo(owner) > minDistance * minDistance;
        }

        @Override
        public void start() {
            repathDelay = 0;
        }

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

        @Override
        public boolean canStart() {
            return miku.getCompanionOwner() == null
                    && !miku.isStaying()
                    && miku.getNavigation().isIdle()
                    && miku.getRandom().nextInt(80) == 0;
        }

        @Override
        public boolean shouldContinue() {
            return duration-- > 0 && !miku.getNavigation().isIdle()
                    && miku.getCompanionOwner() == null && !miku.isStaying();
        }

        @Override
        public void start() {
            duration = 60;
            double angle = miku.getRandom().nextDouble() * Math.PI * 2.0;
            double radius = 2.0 + miku.getRandom().nextDouble() * 4.0;
            double x = miku.getX() + Math.cos(angle) * radius;
            double z = miku.getZ() + Math.sin(angle) * radius;
            miku.getNavigation().startMovingTo(x, miku.getY(), z, speed);
        }

        @Override
        public void stop() {
            miku.getNavigation().stop();
        }
    }
}
