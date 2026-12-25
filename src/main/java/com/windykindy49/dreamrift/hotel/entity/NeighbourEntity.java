package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.Stash;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The Neighbour. Nobody has ever seen him: he knocks on the wall, from one time to five, and the paper swells under his fist. He likes to be answered with as many knocks. Then he makes a hole
 * and hands something through. Whoever counts wrong is asked once more, and whoever is wrong again has a hole in the wall and an arm in the room.
 */
public class NeighbourEntity extends Entity {
    /** About to knock; knocks; listens; is pleased, and reaches through; is not; breaks the wall; is gone. */
    public static final int COMES = 0, KNOCKS = 1, LISTENS = 2, GIVES = 3, FROWNS = 4, BREAKS = 5, GOES = 6, HANDS = 7;
    /** Ticks from one knock to the next, how long he listens for the first one, and how long after the last. */
    public static int EVERY = 13, WAITS = 170, PAUSE = 34;
    /** What it does to whoever stands before the wall when it breaks, in halves of a heart, and how far his arm reaches. */
    public static float HURTS = 6.0F, REACH = 3.2F;
    private static final TrackedData<Integer> STATE = DataTracker.registerData(NeighbourEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> FACE = DataTracker.registerData(NeighbourEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** How many times he has knocked in all: it swells anew each time. */
    private static final TrackedData<Integer> BLOWS = DataTracker.registerData(NeighbourEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<ItemStack> GIFT = DataTracker.registerData(NeighbourEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);
    private Room room;
    private boolean lesson;
    private int since, count, done, answers, wrong, last;
    /** Told when he has been answered rightly or has broken through: for a room where he is needed. */
    private java.util.function.Consumer<Boolean> then;
    /** For the eyes: ticks in the present state and since the last blow. */
    public int stateAge, blowAge = 100;
    private int stateSeen, blowsSeen;

    public NeighbourEntity(EntityType<? extends NeighbourEntity> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(STATE, COMES);
        this.dataTracker.startTracking(FACE, Direction.SOUTH.getHorizontal());
        this.dataTracker.startTracking(BLOWS, 0);
        this.dataTracker.startTracking(GIFT, ItemStack.EMPTY);
    }

    public int state() {
        return this.dataTracker.get(STATE);
    }

    private void state(int s) {
        this.dataTracker.set(STATE, s);
        this.since = 0;
    }

    /** The side of the wall one stands on. */
    public Direction face() {
        return Direction.fromHorizontal(this.dataTracker.get(FACE));
    }

    /** How often he has been answered. For checks. */
    public int answers() {
        return this.answers;
    }

    /** What he holds out. */
    public ItemStack gift() {
        return this.dataTracker.get(GIFT);
    }

    /** The block of paper his fist is behind. */
    public BlockPos wall() {
        return BlockPos.ofFloored(this.getX() - this.face().getOffsetX() * 0.5, this.getY() + 0.3, this.getZ() - this.face().getOffsetZ() * 0.5);
    }

    /** Whether he can knock on this block: paper two high and as wide as he needs, with room before it. */
    public static boolean fits(World w, BlockPos p, Direction face) {
        Direction side = face.rotateYClockwise();
        for (int i = -1; i <= 1; i++) {
            for (int y = 0; y < 2; y++) {
                BlockPos q = p.offset(side, i).up(y);
                BlockState st = w.getBlockState(q);
                if (!(st.getBlock() instanceof Fittings.Wallpaper) || st.get(Fittings.Wallpaper.TORN) || i == 0 && !w.getBlockState(q.offset(face)).getCollisionShape(w, q.offset(face)).isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Has him come to a wall. */
    public NeighbourEntity come(Room room, BlockPos wall, Direction face, int count, boolean lesson, java.util.function.Consumer<Boolean> then) {
        this.room = room;
        this.count = count;
        this.lesson = lesson;
        this.then = then;
        this.dataTracker.set(FACE, face.getHorizontal());
        this.refreshPositionAndAngles(wall.getX() + 0.5 + face.getOffsetX() * 0.5, wall.getY() + 0.7, wall.getZ() + 0.5 + face.getOffsetZ() * 0.5, face.asRotation(), 0.0F);
        return this;
    }

    /** Not he, but hands and nothing else: the paper reaches for whoever goes by, and lets it be. */
    public NeighbourEntity hands(Room room, BlockPos wall, Direction face) {
        this.come(room, wall, face, 0, true, null);
        this.state(HANDS);
        return this;
    }

    // ------------------------------------------------------------------------------------------------ what he does

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.blowAge++;
            if (this.dataTracker.get(BLOWS) != this.blowsSeen) {
                this.blowsSeen = this.dataTracker.get(BLOWS);
                this.blowAge = 0;
            }
            if (this.state() != this.stateSeen) {
                this.stateSeen = this.state();
                this.stateAge = 0;
            } else {
                this.stateAge++;
            }
            return;
        }
        if (this.room == null) {
            if (this.age > 60) {
                this.discard();
            }
            return;
        }
        if (this.room.closed()) {
            this.discard();
            return;
        }
        if (this.room.stay.lucid()) {
            return;
        }
        this.since++;
        switch (this.state()) {
            case COMES -> {
                if (this.since == 2) {
                    this.say(HotelSounds.NEIGHBOUR_PRESSES, 0.8F, 1.0F);
                }
                if (this.since > 30) {
                    this.done = 0;
                    this.state(KNOCKS);
                }
            }
            case KNOCKS -> {
                if (this.since % EVERY == 1) {
                    this.dataTracker.set(BLOWS, this.dataTracker.get(BLOWS) + 1);
                    this.say(HotelSounds.NEIGHBOUR_KNOCKS, this.wrong > 0 ? 1.6F : 1.25F, this.wrong > 0 ? 0.9F : 1.0F);
                    if (++this.done >= this.count) {
                        this.answers = 0;
                        this.last = 0;
                        this.state(LISTENS);
                    }
                }
            }
            case LISTENS -> {
                boolean over = this.answers > 0 ? this.since - this.last > PAUSE : this.since > com.windykindy49.dreamrift.hotel.Further.patience(WAITS, this);
                if (over) {
                    this.judge();
                }
            }
            case GIVES -> {
                if (this.since == 12) {
                    this.say(HotelSounds.NEIGHBOUR_PLEASED, 1.0F, 1.0F);
                    this.say(HotelSounds.NEIGHBOUR_REACHES, 0.9F, 1.0F);
                }
                if (this.gift().isEmpty() && this.since > 24 || this.since > 400) {
                    this.state(GOES);
                }
            }
            case FROWNS -> {
                if (this.since > 34) {
                    this.done = 0;
                    this.state(KNOCKS);
                }
            }
            case BREAKS -> {
                if (this.since == 10) {
                    this.breaks();
                }
                if (this.since > 46) {
                    this.state(GOES);
                }
            }
            case HANDS -> {
                if (this.since == 2) {
                    this.say(HotelSounds.NEIGHBOUR_PRESSES, 1.0F, 1.2F);
                }
                if (this.since > 84) {
                    this.discard();
                }
            }
            default -> {
                if (this.since > 26) {
                    this.discard();
                }
            }
        }
    }

    private void say(net.minecraft.sound.SoundEvent s, float volume, float pitch) {
        this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), s, SoundCategory.HOSTILE, volume, pitch * (0.97F + this.random.nextFloat() * 0.06F));
    }

    /** Somebody has struck a wall of the room. Returns whether it was meant for him. */
    public static boolean heard(Lodger l, BlockPos pos) {
        Room r = l.room;
        ServerPlayerEntity p = l.player();
        if (r == null || p == null) {
            return false;
        }
        for (NeighbourEntity n : p.getWorld().getEntitiesByClass(NeighbourEntity.class, new Box(pos).expand(6.0, 3.0, 6.0), e -> e.room == r)) {
            if (n.state() == LISTENS || n.state() == KNOCKS) {
                if (n.state() == LISTENS) {
                    n.answers++;
                    n.last = n.since;
                }
                p.getWorld().playSound(null, pos, HotelSounds.KNOCK, SoundCategory.PLAYERS, 0.9F, 1.1F);
                // (while he still knocks he does not hear anybody else; but it does the paper no harm)
                return true;
            }
        }
        return false;
    }

    private void judge() {
        if (this.answers == this.count) {
            BlockPos w = this.wall();
            Hotel.tear((ServerWorld)this.getWorld(), w);
            this.say(HotelSounds.RIGHT, 0.8F, 1.0F);
            List<ItemStack> all = Stash.roll(this.room, "neighbour");
            this.dataTracker.set(GIFT, all.isEmpty() ? ItemStack.EMPTY : all.get(0));
            this.room.here().forEach(l -> Hotel.grant(l.player(), "neighbour"));
            this.state(GIVES);
            this.told(true);
            return;
        }
        this.wrong++;
        if (this.wrong == 1 || this.lesson && this.wrong < 3) {
            this.say(HotelSounds.NEIGHBOUR_PRESSES, 1.3F, 0.8F);
            this.room.here().forEach(l -> Tremble.fright(l, 7.0F));
            // another number, or whoever cannot count would only have to try them all
            this.count = this.count % 5 + 1;
            this.state(FROWNS);
        } else {
            this.say(HotelSounds.NEIGHBOUR_PRESSES, 1.6F, 0.7F);
            this.state(BREAKS);
        }
    }

    /** The wall goes, and an arm comes. */
    private void breaks() {
        ServerWorld w = (ServerWorld)this.getWorld();
        BlockPos at = this.wall();
        Direction f = this.face(), side = f.rotateYClockwise();
        BlockState paper = w.getBlockState(at);
        for (int i = -1; i <= 1; i++) {
            for (int y = 0; y < 2; y++) {
                BlockPos p = at.offset(side, i).up(y);
                BlockState st = w.getBlockState(p);
                if (st.getBlock() instanceof Fittings.Wallpaper) {
                    w.setBlockState(p, st.with(Fittings.Wallpaper.TORN, true), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                }
            }
        }
        this.say(HotelSounds.NEIGHBOUR_BREAKS, 1.8F, 1.0F);
        w.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, paper), this.getX(), this.getY() + 0.3, this.getZ(), 60, 0.4, 0.5, 0.4, 0.15);
        w.spawnParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 14, 0.4, 0.4, 0.4, 0.03);
        for (Lodger l : this.room.here()) {
            ServerPlayerEntity p = l.player();
            Tremble.fright(l, 18.0F);
            Vec3d d = p.getPos().subtract(this.getPos());
            double off = d.x * f.getOffsetX() + d.z * f.getOffsetZ(), aside = Math.abs(d.x * side.getOffsetX() + d.z * side.getOffsetZ());
            if (p.isCreative() || p.isSpectator() || l.crossing() || off > REACH || aside > 1.7) {
                continue;
            }
            if (!this.lesson) {
                p.damage(p.getDamageSources().mobAttack(null), Hotel.gentle() ? HURTS / 3.0F : HURTS);
            }
            p.setVelocity(f.getOffsetX() * 0.75, 0.32, f.getOffsetZ() * 0.75);
            p.velocityModified = true;
        }
        this.told(false);
    }

    private void told(boolean right) {
        if (this.then != null) {
            this.then.accept(right);
        }
    }

    // ------------------------------------------------------------------------------------------------ the hand

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (this.state() != GIVES || this.gift().isEmpty() || hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity p && this.since > 14) {
            this.room.give(p, this.gift().copy());
            this.dataTracker.set(GIFT, ItemStack.EMPTY);
            this.room.sound(this.getPos(), HotelSounds.FOUND, SoundCategory.PLAYERS, 0.6F, 1.0F);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    /** He is behind a wall: only the hand that holds something out can be touched. */
    @Override
    public boolean canHit() {
        return this.state() == GIVES;
    }

    /** A blow on the paper before him is a blow on the wall. */
    @Override
    public boolean handleAttack(Entity attacker) {
        return true;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }

    /** How many knocks he wants, for checks. */
    public int count() {
        return this.count;
    }

    @Override
    public Box getVisibilityBoundingBox() {
        return super.getVisibilityBoundingBox().expand(2.0);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound n) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound n) {
    }
}
