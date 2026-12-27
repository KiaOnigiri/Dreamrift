package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.other.Elsewhere;
import com.windykindy49.dreamrift.bed.other.Visit;
import com.windykindy49.dreamrift.bed.room.Theme;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Something in the room of another child that one lays hands on: what is loud, what sings when it is wound, a box with a lid, a plug on its chain, a tap, a pillow, and what somebody there has lost. In each room they look otherwise. */
public class GadgetEntity extends Entity {
    public enum Kind {
        LOUD(4.6F, 7.0F, true), SOUNDER(3.0F, 3.6F, true), CASKET(7.0F, 4.6F, true), PLUG(3.4F, 1.0F, false), TAP(2.6F, 2.4F, false), PILLOW(2.8F, 0.9F, false), LOST(1.6F, 1.2F, false);

        final float wide, high;
        final boolean firm;

        Kind(float wide, float high, boolean firm) {
            this.wide = wide;
            this.high = high;
            this.firm = firm;
        }
    }

    private static final TrackedData<Byte> KIND = DataTracker.registerData(GadgetEntity.class, TrackedDataHandlerRegistry.BYTE), THEME = DataTracker.registerData(GadgetEntity.class, TrackedDataHandlerRegistry.BYTE),
        STATE = DataTracker.registerData(GadgetEntity.class, TrackedDataHandlerRegistry.BYTE), WHICH = DataTracker.registerData(GadgetEntity.class, TrackedDataHandlerRegistry.BYTE), STRUCK = DataTracker.registerData(GadgetEntity.class, TrackedDataHandlerRegistry.BYTE);
    /** For whoever looks: when it was last struck, and when what it does last changed. */
    public int struckAt = -1000, since = -1000;
    private int busy;

    public GadgetEntity(EntityType<? extends GadgetEntity> type, World world) {
        super(type, world);
    }

    public void of(Kind kind, Theme theme) {
        this.dataTracker.set(KIND, (byte)kind.ordinal());
        this.dataTracker.set(THEME, (byte)theme.ordinal());
        this.calculateDimensions();
    }

    public Kind kind() {
        return Kind.values()[Math.floorMod(this.dataTracker.get(KIND), Kind.values().length)];
    }

    public Theme theme() {
        return Theme.of(this.dataTracker.get(THEME));
    }

    public int state() {
        return this.dataTracker.get(STATE);
    }

    public void state(int state) {
        this.dataTracker.set(STATE, (byte)state);
    }

    /** Which of those of its kind it is. */
    public int which() {
        return this.dataTracker.get(WHICH);
    }

    public void which(int n) {
        this.dataTracker.set(WHICH, (byte)n);
    }

    public void struck() {
        this.dataTracker.set(STRUCK, (byte)(this.dataTracker.get(STRUCK) + 1));
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(KIND, (byte)0);
        this.dataTracker.startTracking(THEME, (byte)0);
        this.dataTracker.startTracking(STATE, (byte)0);
        this.dataTracker.startTracking(WHICH, (byte)0);
        this.dataTracker.startTracking(STRUCK, (byte)0);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (KIND.equals(data)) {
            this.calculateDimensions();
        } else if (STRUCK.equals(data)) {
            this.struckAt = this.age;
        } else if (STATE.equals(data)) {
            this.since = this.age;
        }
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        Kind k = this.dataTracker == null ? Kind.PILLOW : this.kind();
        return EntityDimensions.fixed(k.wide, k.high);
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean isCollidable() {
        return this.kind().firm;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.busy > 0) {
            this.busy--;
        }
        if (this.kind() != Kind.PILLOW && this.kind() != Kind.LOST || this.hasNoGravity()) {
            return;
        }
        // these two lie where they fall
        if (!this.isOnGround() || this.age % 10 == 0) {
            Vec3d v = this.getVelocity().multiply(0.96, 0.98, 0.96).add(0.0, -0.05, 0.0);
            this.setVelocity(this.isOnGround() ? new Vec3d(0.0, -0.05, 0.0) : v);
            this.move(MovementType.SELF, this.getVelocity());
        }
        if (this.getWorld().isClient() || Rooms.local(this.getPos()).y > -10.0) {
            return;
        }
        // it has gone down where there is no floor, and lies there
        this.setNoGravity(true);
        this.setVelocity(Vec3d.ZERO);
        Visit v = Elsewhere.visit(this);
        if (v == null) {
            this.discard();
        } else if (this.kind() == Kind.LOST) {
            // (that is thrown up again: somebody is waiting for it)
            this.setNoGravity(false);
            Vec3d to = v.host() == null ? this.getPos() : v.host().getPos().add(0.0, 4.0, 0.0);
            this.setPosition(to);
        } else {
            v.fallen(this);
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand == Hand.OFF_HAND) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity sp) {
            this.touched(sp);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    private void touched(ServerPlayerEntity player) {
        if (this.busy > 0) {
            return;
        }
        this.busy = this.kind() == Kind.PLUG ? 6 : 4;
        if (this.kind() == Kind.PILLOW) {
            if (!this.hasNoGravity()) {
                this.discard();
                BedThings.give(player, new ItemStack(BedItems.PILLOW));
                this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.CLOTH, SoundCategory.PLAYERS, 0.7F, 1.1F);
            }
            return;
        }
        Visit v = Elsewhere.visit(this);
        if (v != null) {
            v.used(this, player);
        }
    }

    /** What is loud is struck; and that is what one does with it. */
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient() && source.getAttacker() instanceof ServerPlayerEntity player && this.kind() != Kind.CASKET) {
            this.touched(player);
        }
        return false;
    }

    @Override
    public boolean handleAttack(Entity attacker) {
        if (attacker instanceof ServerPlayerEntity player && this.kind() != Kind.CASKET) {
            this.touched(player);
        }
        return true;
    }

    @Override
    public net.minecraft.util.math.Box getVisibilityBoundingBox() {
        return this.getBoundingBox().expand(5.0);
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
