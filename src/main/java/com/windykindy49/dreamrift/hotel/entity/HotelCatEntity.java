package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.room.Staff;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The cat without a number: black, with a blank brass tag on the collar. Where it sleeps it is safe. Stroked, it goes and sits down by the door that is
 * the true one. When something is coming, it hisses and is gone.
 */
public class HotelCatEntity extends HotelStaff {
    public static final int SITS = 0, SLEEPS = 1, WALKS = 2, HISSES = 3;
    private static final TrackedData<Integer> STATE = DataTracker.registerData(HotelCatEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private Vec3d goal;
    private Vec3d look;
    private int since, stroked;
    /** For the eyes: ticks in the present state. */
    public int stateAge;
    private int stateSeen;

    public HotelCatEntity(EntityType<? extends HotelCatEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, SITS);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(5, new net.minecraft.entity.ai.goal.WanderAroundGoal(this, 0.8) {
            @Override
            public boolean canStart() {
                return !HotelCatEntity.this.onDuty() && super.canStart();
            }
        });
        this.goalSelector.add(6, new net.minecraft.entity.ai.goal.LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
    }

    public int state() {
        return this.dataTracker.get(STATE);
    }

    public void state(int s) {
        if (this.state() != s) {
            this.dataTracker.set(STATE, s);
            this.since = 0;
        }
    }

    /** Something is coming that the cat does not care to meet. */
    public void alarm() {
        if (this.state() != HISSES) {
            this.state(HISSES);
            this.getNavigation().stop();
            this.playSound(HotelSounds.CAT_HISSES, 1.0F, 1.0F);
        }
    }

    /** Goes and sits down there, looking at that. */
    public void sitBy(Vec3d at, Vec3d look) {
        this.goal = at;
        this.look = look;
        this.state(WALKS);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            if (this.state() != this.stateSeen) {
                this.stateSeen = this.state();
                this.stateAge = 0;
            } else {
                this.stateAge++;
            }
            return;
        }
        this.since++;
        if (this.stroked > 0) {
            this.stroked--;
        }
        switch (this.state()) {
            case WALKS -> {
                if (this.goal == null) {
                    this.state(SITS);
                } else if (this.squaredDistanceTo(this.goal) < 0.5 || this.since > 200) {
                    this.getNavigation().stop();
                    if (this.look != null) {
                        this.face(this.look, 180.0F);
                    }
                    this.state(SITS);
                } else if (this.getNavigation().isIdle() || this.since % 20 == 1) {
                    if (!this.getNavigation().startMovingTo(this.goal.x, this.goal.y, this.goal.z, 1.0) && this.since > 60) {
                        this.refreshPositionAndAngles(this.goal.x, this.goal.y, this.goal.z, this.getYaw(), 0.0F);
                    }
                }
            }
            case HISSES -> {
                if (this.since > 24) {
                    this.gone();
                }
            }
            case SLEEPS -> {
                if (this.age % 130 == 0) {
                    this.playSound(HotelSounds.CAT_PURRS, 0.5F, 1.0F);
                }
            }
            default -> {
            }
        }
    }

    /** It has hissed, and is not there any more. */
    protected void gone() {
        ((ServerWorld)this.getWorld()).spawnParticles(ParticleTypes.SMOKE, this.getX(), this.getBodyY(0.4), this.getZ(), 8, 0.2, 0.2, 0.2, 0.01);
        this.discard();
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (player.getStackInHand(hand).isOf(com.windykindy49.dreamrift.hotel.wing.WingThings.TAG)) {
            return com.windykindy49.dreamrift.hotel.wing.ThirteenCat.tagged(this, player, hand);
        }
        if (player instanceof ServerPlayerEntity p && this.state() != HISSES) {
            this.playSound(HotelSounds.CAT_PURRS, 0.9F, 1.0F);
            ((ServerWorld)this.getWorld()).spawnParticles(ParticleTypes.HEART, this.getX(), this.getBodyY(1.2), this.getZ(), 2, 0.2, 0.1, 0.2, 0.0);
            if (this.stroked == 0) {
                Tremble.soothe(p, 15.0F);
                this.stroked = 200;
            }
            Staff.met(p, "cat");
            this.show();
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    /** In a room with more doors than one it knows which is the true one, and does not lie. */
    private void show() {
        Room r = this.room();
        if (r == null || r.lane == null || r.exit == null) {
            return;
        }
        int lies = 0;
        for (RoomDoor d : r.doors) {
            lies += d.hangs() && d != r.exit && d.role != RoomDoor.Role.SIDE ? 1 : 0;
        }
        if (lies == 0 || !r.exit.hangs()) {
            return;
        }
        BlockPos before = r.exit.pos.offset(r.exit.facing.getOpposite());
        BlockPos beside = before.offset(r.exit.facing.rotateYClockwise());
        BlockPos at = this.getWorld().getBlockState(beside).getCollisionShape(this.getWorld(), beside).isEmpty() ? beside : before;
        this.sitBy(Vec3d.ofBottomCenter(at), r.exit.middle());
        Lodger l = this.guest(16.0);
        if (l != null) {
            Hotel.grant(l.player(), "cat_showed");
        }
    }

    /** Puts the cat where the plan of a room has a place for it, asleep or awake. */
    public static HotelCatEntity put(Room r, int state) {
        Room.Place c = r.spot("cat");
        if (c == null) {
            return null;
        }
        double up = c.arg().isEmpty() ? 0.0 : Double.parseDouble(c.arg());
        HotelCatEntity cat = r.spawn(com.windykindy49.dreamrift.hotel.HotelEntities.CAT, c.floor().add(0.0, up, 0.0), c.facing().asRotation());
        cat.state(state);
        return cat;
    }

    /** Whether there is a cat in this room. */
    public static HotelCatEntity in(Room r) {
        for (HotelCatEntity c : r.world().getEntitiesByClass(HotelCatEntity.class, r.space(), c -> c.isAlive())) {
            return c;
        }
        return null;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.state() == SLEEPS || this.random.nextInt(3) != 0 ? null : HotelSounds.CAT_MEWS;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return HotelSounds.CAT_HISSES;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return HotelSounds.CAT_HISSES;
    }
}
