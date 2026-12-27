package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.room.Anchors;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * Mr Five-To, the Porter. Tall, in midnight-blue livery and white gloves; where a head should be there is the brass bell of a reception desk. He is
 * always at the desk, at every desk, and attacks nobody. He likes to be rung for once.
 */
public class PorterEntity extends HotelStaff {
    /** How he holds himself: at ease; bowing; a finger raised; affronted, with his back turned; handing something over. */
    public static final int CALM = 0, BOWS = 1, WARNS = 2, AFFRONTED = 3, HANDS = 4;
    private static final TrackedData<Integer> MOOD = DataTracker.registerData(PorterEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** One who only looks like him, and casts no shadow. */
    private static final TrackedData<Boolean> BARE = DataTracker.registerData(PorterEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private int moodFor;
    /** For the eyes: how long he has been holding himself so. */
    public int moodAge;
    private int moodSeen;

    public PorterEntity(EntityType<? extends PorterEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(MOOD, CALM);
        this.dataTracker.startTracking(BARE, false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F, 1.0F));
    }

    public boolean bare() {
        return this.dataTracker.get(BARE);
    }

    public void bare(boolean on) {
        this.dataTracker.set(BARE, on);
    }

    public int mood() {
        return this.dataTracker.get(MOOD);
    }

    /** Holds himself so for that many ticks. */
    public void mood(int mood, int ticks) {
        this.dataTracker.set(MOOD, mood);
        this.moodFor = ticks;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            if (this.mood() != this.moodSeen) {
                this.moodSeen = this.mood();
                this.moodAge = 0;
            } else {
                this.moodAge++;
            }
            return;
        }
        if (this.moodFor > 0 && --this.moodFor == 0) {
            this.dataTracker.set(MOOD, CALM);
        }
        if (this.onDuty()) {
            Lodger l = this.guest(12.0);
            if (l != null && this.mood() != AFFRONTED) {
                this.face(l.player().getPos(), 6.0F);
            }
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity p) {
            Room r = this.room();
            if (com.windykindy49.dreamrift.hotel.room.Fears.touched(p, this)) {
                return ActionResult.SUCCESS;
            }
            if (r != null && r.kind instanceof Anchors.Desk desk) {
                desk.speak(p, this);
            } else {
                this.mood(BOWS, 40);
                this.playSound(HotelSounds.PORTER_SPEAKS, 0.8F, 1.0F);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean handleAttack(net.minecraft.entity.Entity attacker) {
        return attacker instanceof ServerPlayerEntity p && com.windykindy49.dreamrift.hotel.room.Fears.touched(p, this) || super.handleAttack(attacker);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return HotelSounds.PORTER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return HotelSounds.PORTER_ANGRY;
    }
}
