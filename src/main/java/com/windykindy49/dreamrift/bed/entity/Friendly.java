package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.entity.NightmareEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PiglinEntity;

/** Whoever in the chapter is on somebody's side: that one's toys do not strike them. */
public interface Friendly {
    boolean friendOf(Entity who);

    /**
     * Whom a toy goes for of its own accord. Not those who leave people alone till they are touched, unless they have been; and not a
     * nightmare in the flesh: that has a rule by which it is answered, and struck down it only comes again.
     */
    static boolean foe(LivingEntity e) {
        if (!e.isAlive() || e instanceof NightmareEntity) {
            return false;
        }
        if (e instanceof Foe f) {
            return !f.thing();
        }
        return e instanceof HostileEntity h && !(h instanceof Angerable || h instanceof PiglinEntity) || e instanceof HostileEntity && ((MobEntity)e).getTarget() != null;
    }
}
