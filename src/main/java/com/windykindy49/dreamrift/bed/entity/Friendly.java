package com.windykindy49.dreamrift.bed.entity;

import net.minecraft.entity.Entity;

/** Whoever in the chapter is on somebody's side: that one's toys do not strike them. */
public interface Friendly {
    boolean friendOf(Entity who);
}
