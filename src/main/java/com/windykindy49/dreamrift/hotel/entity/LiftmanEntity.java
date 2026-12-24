package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.room.Anchors;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** The Liftman: a cap and two white gloves, and nobody between them. He takes one to the floor one names, for a tip; without a tip, to the floor he likes. */
public class LiftmanEntity extends HotelStaff {
    /** One glove is held out for a tip. */
    private static final TrackedData<Boolean> ASKS = DataTracker.registerData(LiftmanEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    /** For the eyes: how far the glove has come out, 0 to 1, now and a tick ago. */
    public float asked, askedBefore;

    public LiftmanEntity(EntityType<? extends LiftmanEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(ASKS, false);
    }

    public boolean asks() {
        return this.dataTracker.get(ASKS);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.askedBefore = this.asked;
            this.asked += ((this.asks() ? 1.0F : 0.0F) - this.asked) * 0.16F;
        }
        if (!this.getWorld().isClient() && this.onDuty()) {
            Lodger l = this.guest(7.0);
            if (l != null) {
                this.face(l.player().getPos(), 8.0F);
            }
            this.dataTracker.set(ASKS, l != null && l.player().squaredDistanceTo(this) < 9.0);
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity p) {
            Room r = this.room();
            this.playSound(HotelSounds.LIFTMAN_SPEAKS, 0.8F, 1.0F);
            if (r != null && r.kind instanceof Anchors.Desk desk) {
                desk.lift(p);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }
}
