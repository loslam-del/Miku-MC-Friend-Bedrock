package dev.miku.friend.ai;

import dev.miku.friend.entity.MikuEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.EnumSet;

public final class MikuGoals {
    private MikuGoals() {}

    public static final class StayNearOwnerGoal extends Goal {
        private final MikuEntity miku; private final double speed; private final float minDistance, maxDistance;
        private PlayerEntity owner;
        public StayNearOwnerGoal(MikuEntity miku, double speed, float minDistance, float maxDistance) {
            this.miku=miku; this.speed=speed; this.minDistance=minDistance; this.maxDistance=maxDistance;
            setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }
        @Override public boolean canStart() {
            if (miku.getCompanionOwner()==null || miku.isStaying()) return false;
            owner=miku.getWorld() instanceof ServerWorld sw ? sw.getPlayerByUuid(miku.getCompanionOwner()) : null;
            return !miku.isStaying() && owner!=null && owner.isAlive() && miku.squaredDistanceTo(owner)>minDistance*minDistance;
        }
        @Override public boolean shouldContinue() { return owner!=null && owner.isAlive() && miku.squaredDistanceTo(owner)>minDistance*minDistance; }
        @Override public void tick() {
            if (owner==null) return;
            miku.getLookControl().lookAt(owner, 30.0f, 30.0f);
            if (miku.squaredDistanceTo(owner)>maxDistance*maxDistance) miku.refreshPositionAndAngles(owner.getX()+1, owner.getY(), owner.getZ()+1, owner.getYaw(), 0);
            else miku.getNavigation().startMovingTo(owner, speed);
        }
    }

    public static final class WanderAndObserveGoal extends Goal {
        private final MikuEntity miku; private final double speed; private int cooldown;
        public WanderAndObserveGoal(MikuEntity miku,double speed){this.miku=miku;this.speed=speed;setControls(EnumSet.of(Control.MOVE));}
        @Override public boolean canStart(){return miku.getCompanionOwner()==null && !miku.isStaying() && miku.getNavigation().isIdle() && miku.getRandom().nextInt(80)==0;}
        @Override public boolean shouldContinue(){return !miku.getNavigation().isIdle() && cooldown-- > 0;}
        @Override public void start(){cooldown=60; double a=miku.getRandom().nextDouble()*Math.PI*2; double r=2+miku.getRandom().nextDouble()*4; miku.getNavigation().startMovingTo(miku.getX()+Math.cos(a)*r,miku.getY(),miku.getZ()+Math.sin(a)*r,speed);}
    }
}
