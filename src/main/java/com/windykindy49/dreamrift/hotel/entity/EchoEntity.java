package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Stay;
import com.windykindy49.dreamrift.hotel.Trace;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Somebody who is there twice: with their face, in their clothes, with what they had in their hand. It does nothing of its own accord. Whoever sends it (an echo that walks behind one, the night
 * before, the hall of the master, a shade out of the Book of fears) says every tick where it is; and when nobody says anything any more, it is gone.
 */
public class EchoEntity extends Entity {
    /** Oneself ten seconds ago; a shade with one's outline; oneself last night; oneself, as large as life. */
    public static final int ECHO = 0, SHADE = 1, PAST = 2, SELF = 3;
    private static final TrackedData<Optional<UUID>> OWNER = DataTracker.registerData(EchoEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<Integer> STYLE = DataTracker.registerData(EchoEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> HOW = DataTracker.registerData(EchoEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** How many blows it has struck in all: it raises its arm anew each time. */
    private static final TrackedData<Integer> BLOWS = DataTracker.registerData(EchoEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<ItemStack> HAND = DataTracker.registerData(EchoEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);
    /** Whether it casts a shadow, and whether it is on its way out. */
    private static final TrackedData<Boolean> BARE = DataTracker.registerData(EchoEntity.class, TrackedDataHandlerRegistry.BOOLEAN), GOING = DataTracker.registerData(EchoEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private int idle, going;
    /** For the eyes: how far its arm is in a blow, and how much of it there is to be seen. */
    public int swing = 100;
    public float shown, shownBefore;
    private int blowsSeen = -1;

    public EchoEntity(EntityType<? extends EchoEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(OWNER, Optional.empty());
        this.dataTracker.startTracking(STYLE, ECHO);
        this.dataTracker.startTracking(HOW, 0);
        this.dataTracker.startTracking(BLOWS, 0);
        this.dataTracker.startTracking(HAND, ItemStack.EMPTY);
        this.dataTracker.startTracking(BARE, false);
        this.dataTracker.startTracking(GOING, false);
    }

    /** Whose likeness it is, and in what manner. */
    public EchoEntity as(UUID owner, int style) {
        this.dataTracker.set(OWNER, Optional.ofNullable(owner));
        this.dataTracker.set(STYLE, style);
        return this;
    }

    public UUID owner() {
        return this.dataTracker.get(OWNER).orElse(null);
    }

    public int style() {
        return this.dataTracker.get(STYLE);
    }

    public boolean is(int how) {
        return (this.dataTracker.get(HOW) & how) != 0;
    }

    public ItemStack held() {
        return this.dataTracker.get(HAND);
    }

    public void hold(ItemStack stack) {
        if (!ItemStack.areEqual(stack, this.held())) {
            this.dataTracker.set(HAND, stack.copy());
        }
    }

    /** One that casts no shadow. */
    public void bare(boolean on) {
        this.dataTracker.set(BARE, on);
    }

    public boolean bare() {
        return this.dataTracker.get(BARE);
    }

    public boolean going() {
        return this.dataTracker.get(GOING);
    }

    // ------------------------------------------------------------------------------------------------ for whoever sends it

    /** It is where they were then, and as they were. */
    public void go(Trace.Step s) {
        this.go(s.pos(), s.yaw, s.pitch, s.how);
        this.hold(s.hand);
        if (s.is(Trace.STRIKES)) {
            this.strike();
        }
    }

    public void go(Vec3d at, float yaw, float pitch, int how) {
        this.idle = 0;
        this.setPosition(at);
        this.setYaw(yaw);
        this.setPitch(pitch);
        int now = how & ~Trace.STRIKES & ~Trace.LEAPT;
        if (this.dataTracker.get(HOW) != now) {
            this.dataTracker.set(HOW, now);
        }
    }

    /** It stays, and is not gone for that. */
    public void stay() {
        this.idle = 0;
    }

    public void strike() {
        this.dataTracker.set(BLOWS, this.dataTracker.get(BLOWS) + 1);
    }

    /** Thins out, and is no more. */
    public void fade() {
        if (!this.going()) {
            this.dataTracker.set(GOING, true);
        }
    }

    // ------------------------------------------------------------------------------------------------ the tick

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.shownBefore = this.shown;
            this.shown = MathHelper.clamp(this.shown + (this.going() ? -0.09F : 0.07F), 0.0F, 1.0F);
            int blows = this.dataTracker.get(BLOWS);
            if (blows != this.blowsSeen) {
                this.swing = this.blowsSeen < 0 ? 100 : 0;
                this.blowsSeen = blows;
            } else {
                this.swing++;
            }
            return;
        }
        if (this.going() ? ++this.going > 14 : ++this.idle > 40) {
            this.discard();
        }
    }

    // ------------------------------------------------------------------------------------------------ hands laid on it

    @Override
    public boolean canHit() {
        // (an echo is no obstacle to a blow at what is behind it)
        return this.style() == SELF && !this.going();
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand == Hand.MAIN_HAND && this.style() == SELF && !this.getWorld().isClient()) {
            this.touched(player);
        }
        return this.style() == SELF ? ActionResult.success(this.getWorld().isClient()) : ActionResult.PASS;
    }

    @Override
    public boolean handleAttack(Entity attacker) {
        if (!this.getWorld().isClient() && this.style() == SELF && attacker instanceof PlayerEntity p) {
            this.touched(p);
        }
        return true;
    }

    private void touched(PlayerEntity player) {
        Lodger l = Stay.lodger(player);
        if (l != null && l.room != null) {
            l.room.kind.touched(l, this);
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound n) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound n) {
    }
}
