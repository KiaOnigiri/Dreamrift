package com.windykindy49.dreamrift.bed.entity;

import java.util.Optional;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

/** What somebody in the room says aloud: it stands over their head, letter after letter, for whoever is near, and goes after a while. None of it is written down in the chat. */
public final class Speech {
    /** Those who can speak. */
    public interface Speaks {
        Speech speech();
    }

    private final MobEntity who;
    private final TrackedData<Optional<Text>> words;
    private int left;
    /** On the game of whoever looks: when they began. */
    public int since;

    Speech(MobEntity who, TrackedData<Optional<Text>> words) {
        this.who = who;
        this.words = words;
    }

    /** Says it; whatever they were saying is broken off. The same words may be said again. */
    void say(Text what) {
        this.who.getDataTracker().set(this.words, Optional.empty());
        this.who.getDataTracker().set(this.words, Optional.of(what));
        this.left = MathHelper.clamp(60 + (int)(what.getString().length() * 1.8), 100, 220);
    }

    /** What they are saying just now, or null. */
    public Text now() {
        return this.who.getDataTracker().get(this.words).orElse(null);
    }

    /** Every tick, where the game is played. */
    void tick() {
        if (this.left > 0 && --this.left == 0) {
            this.who.getDataTracker().set(this.words, Optional.empty());
        }
    }

    void heard(TrackedData<?> data) {
        if (this.words.equals(data)) {
            this.since = this.who.age;
        }
    }
}
