package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.BellPanel;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.RideableInventory;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/**
 * The diving bell: brass and riveted copper, four seats round a pipe the chain runs through. Whoever sits at the levers takes it down and up the chain, slowly;
 * holding the jump brings it up in a minute from anywhere. Memory comes back in it. What it has in the way of a lantern, a screw, an arm and a shelf is what
 * those who sit in it have had made (see {@link com.windykindy49.dreamrift.deep.Ferry}).
 */
public class BellEntity extends Entity implements RideableInventory {
    /** Where its floor is when it hangs at the pier. */
    public static final double DOCK = Deep.SURFACE + 1.7;
    /** Blocks a tick, in hundredths: going down, coming up with the jump held, going aside with the screw. */
    public static int DOWN = 16, UP = 40, ASIDE = 13;
    /** How far from the chain the screw takes it, how far the lantern lights and how far the arm reaches. */
    public static int STRAYS = 96, LIGHTS = 24, REACHES = 10;
    public static final int SEATS = 4;
    private static final TrackedData<Integer> PARTS = DataTracker.registerData(BellEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> LIT = DataTracker.registerData(BellEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Integer> ARM = DataTracker.registerData(BellEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<BlockPos> ARM_AT = DataTracker.registerData(BellEntity.class, TrackedDataHandlerRegistry.BLOCK_POS);
    /** The photographs on the shelves of those in it, for whoever looks: their numbers, and how much of each has faded, in hundredths. */
    private static final TrackedData<NbtCompound> PHOTOS = DataTracker.registerData(BellEntity.class, TrackedDataHandlerRegistry.NBT_COMPOUND);
    /** Whether the sounder is on; the harpoon that is out just now, or -1. */
    private static final TrackedData<Boolean> LISTENS = DataTracker.registerData(BellEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Integer> OUT = DataTracker.registerData(BellEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** Between two calls of the sounder, in ticks; how far it hears, in blocks. */
    public static int CALLS = 80, HEARS = 48;
    private int reloads;
    /** How long the arm takes there and back. */
    public static final int ARM_TAKES = 28;
    private Vec3d going = Vec3d.ZERO;
    /** How fast it goes up this time, 0 while the jump is not held. */
    private double rises;
    private int groaned, idle;
    private boolean refused;
    private boolean moving;
    private final List<ItemStack> inClaw = new ArrayList<>();
    // on the game of whoever looks: where it is on its way to, how it leans, how far the lever is over
    private int steps;
    private double toX, toY, toZ;
    public float lever, prevLever, sway, prevSway, screw, prevScrew, arming, prevArming, run, prevRun;

    public BellEntity(EntityType<? extends BellEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(PARTS, 0);
        this.dataTracker.startTracking(LIT, true);
        this.dataTracker.startTracking(ARM, 0);
        this.dataTracker.startTracking(ARM_AT, BlockPos.ORIGIN);
        this.dataTracker.startTracking(PHOTOS, new NbtCompound());
        this.dataTracker.startTracking(LISTENS, true);
        this.dataTracker.startTracking(OUT, -1);
    }

    // ---- what it is made of
    public int parts() {
        return this.dataTracker.get(PARTS);
    }

    public boolean has(int part) {
        return (this.parts() & part) != 0;
    }

    public boolean lit() {
        return this.has(Diver.LANTERN) && this.dataTracker.get(LIT);
    }

    /** Ticks since the arm went out, 0 when it is folded. */
    public int arm() {
        return this.dataTracker.get(ARM);
    }

    public BlockPos armAt() {
        return this.dataTracker.get(ARM_AT);
    }

    /** How deep it can go with what it is made of. */
    public int limit() {
        return Diver.bears(this.parts());
    }

    /** And how deep that lets it go: no further than there is anything. */
    public int bottom() {
        return Math.min(this.limit(), Deep.END);
    }

    public boolean docked() {
        return Math.abs(this.getY() - DOCK) < 1.2;
    }

    private Ocean ocean() {
        return this.getWorld().isClient() ? null : Ocean.at(this.getX());
    }

    // ---- those in it
    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof PlayerEntity && this.getPassengerList().size() < SEATS;
    }

    /** Whoever sits there: 0 at the levers, 1 at the lantern, 2 at the arm, 3 at the harpoon, with the shelf behind them. */
    public Entity at(int seat) {
        List<Entity> all = this.getPassengerList();
        return seat < all.size() ? all.get(seat) : null;
    }

    /** Whose hand is on this: theirs who sits by it, or while that seat is empty, theirs who sits at the levers. */
    private boolean works(Entity who, int seat) {
        return this.at(seat) == who || this.at(seat) == null && this.at(0) == who;
    }

    @Override
    protected void updatePassengerPosition(Entity passenger, Entity.PositionUpdater updater) {
        int seat = this.getPassengerList().indexOf(passenger);
        if (seat < 0) {
            return;
        }
        double turn = Math.toRadians(this.getYaw()), a = turn + new double[]{0.0, Math.PI / 2.0, -Math.PI / 2.0, Math.PI}[seat], far = seat == 0 ? 0.92 : 0.98;
        updater.accept(passenger, this.getX() - Math.sin(a) * far, this.getY() + 0.62 + passenger.getHeightOffset() + this.settles(), this.getZ() + Math.cos(a) * far);
    }

    private double settles() {
        return 0.0;
    }

    @Override
    public Vec3d updatePassengerForDismount(LivingEntity passenger) {
        Ocean ocean = this.ocean();
        if (this.docked() && ocean != null) {
            return new Vec3d(ocean.x() + 4.7, Deep.SURFACE + 2.0, ocean.z() + 0.5);
        }
        this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.FILM, SoundCategory.NEUTRAL, 0.8F, 0.9F);
        // out by the side one looks to, unless something stands there
        double yaw = Math.toRadians(passenger.getYaw());
        for (int i = 0; i < 8; i++) {
            double a = yaw + (i % 2 == 0 ? 1 : -1) * ((i + 1) / 2) * Math.PI / 4.0;
            Vec3d at = new Vec3d(this.getX() - Math.sin(a) * 2.5, this.getY() + 0.9, this.getZ() + Math.cos(a) * 2.5);
            if (this.getWorld().isSpaceEmpty(passenger, passenger.getDimensions(passenger.getPose()).getBoxAt(at))) {
                return at;
            }
        }
        return this.getPos().add(0.0, this.getHeight() + 0.2, 0.0);
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player.shouldCancelInteraction() || player.hasVehicle()) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity sp) {
            if (!player.startRiding(this)) {
                return ActionResult.PASS;
            }
            this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.BELL_CLANG, SoundCategory.NEUTRAL, 0.8F, 1.0F);
            this.count();
            Diver.log(sp, "deep_bell");
            DeepDeeds.give(sp, "bell");
            return ActionResult.CONSUME;
        }
        return ActionResult.SUCCESS;
    }

    /** What it has: all that those in it have had made. */
    private void count() {
        int parts = 0, n = 0;
        for (Entity e : this.getPassengerList()) {
            if (e instanceof ServerPlayerEntity p) {
                parts |= p.isCreative() ? Diver.EVERY : Diver.of(p).parts;
                n++;
            }
        }
        if (n > 0 && parts != this.parts()) {
            this.dataTracker.set(PARTS, parts);
        }
        List<Integer> photos = new ArrayList<>(), faded = new ArrayList<>();
        for (Entity e : this.getPassengerList()) {
            if (e instanceof ServerPlayerEntity p) {
                Diver diver = Diver.of(p);
                for (int i = 0; i < diver.slots() && photos.size() < Diver.SLOTS; i++) {
                    if (!diver.shelf[i].isEmpty() && diver.shelf[i].hasNbt()) {
                        photos.add(diver.shelf[i].getNbt().getInt("Photo"));
                        faded.add(diver.faded[i] * 20 / Math.max(1, Diver.PHOTO_HOLDS) * 5);
                    }
                }
            }
        }
        this.show(photos, faded);
    }

    /** Sets these photographs on its shelves. */
    public void show(List<Integer> photos, List<Integer> faded) {
        NbtCompound n = new NbtCompound();
        n.putIntArray("Photos", photos);
        n.putIntArray("Faded", faded);
        if (!n.equals(this.dataTracker.get(PHOTOS))) {
            this.dataTracker.set(PHOTOS, n);
        }
    }

    public int[] photos() {
        return this.dataTracker.get(PHOTOS).getIntArray("Photos");
    }

    public int[] faded() {
        return this.dataTracker.get(PHOTOS).getIntArray("Faded");
    }

    @Override
    public void openInventory(PlayerEntity player) {
        if (player instanceof ServerPlayerEntity sp && this.hasPassenger(player)) {
            BellPanel.open(sp, this);
        }
    }

    // ---- going
    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.clientTick();
            return;
        }
        ServerWorld world = (ServerWorld)this.getWorld();
        Ocean ocean = this.ocean();
        if (ocean == null || !Deep.is(world)) {
            return;
        }
        if (this.age % 20 == 0) {
            this.count();
        }
        double homeX = ocean.x() + 0.5, homeZ = ocean.z() + 0.5;
        Vec3d want = this.at(0) instanceof ServerPlayerEntity pilot ? this.steered(pilot, homeX, homeZ) : this.getPassengerList().isEmpty() ? this.wound(world, ocean) : Vec3d.ZERO;
        // it is heavy: it gathers way slowly and loses it slowly
        this.going = this.going.add(want.subtract(this.going).multiply(want.lengthSquared() < 1.0E-6 ? 0.10 : 0.055));
        if (this.going.lengthSquared() < 2.0E-5) {
            this.going = Vec3d.ZERO;
        }
        this.move(homeX, homeZ);
        boolean now = this.going.length() > 0.03;
        if (now != this.moving) {
            this.moving = now;
            world.playSound(null, this.getBlockPos(), DeepSounds.BELL_LEVER, SoundCategory.NEUTRAL, 0.7F, now ? 1.0F : 0.8F);
        }
        this.groan(world);
        if (this.reloads > 0) {
            this.reloads--;
        }
        if (this.dataTracker.get(OUT) >= 0 && this.harpoon() == null) {
            this.dataTracker.set(OUT, -1);
        }
        if (this.listens() && this.hasPassengers() && !this.docked() && this.age % CALLS == 0) {
            world.playSound(null, this.getBlockPos(), DeepSounds.BELL_SONAR, SoundCategory.NEUTRAL, 0.9F, 1.0F);
            for (Entity e : this.getPassengerList()) {
                if (e instanceof ServerPlayerEntity p) {
                    com.windykindy49.dreamrift.deep.Sounding.call(p, this.getPos().add(0.0, 2.0, 0.0), HEARS, CALLS, true);
                }
            }
        }
        if (this.age % 10 == 0) {
            DeepBlocks.Glow.light(world, BlockPos.ofFloored(this.getX(), this.getY() + 2.0, this.getZ()), 11, 14);
            if (this.lit()) {
                this.shine(world);
            }
        }
        if (this.arm() > 0) {
            this.armTick(world);
        }
    }

    private Vec3d steered(ServerPlayerEntity pilot, double homeX, double homeZ) {
        double down = DOWN / 100.0, up = UP / 100.0, aside = ASIDE / 100.0;
        double hx = homeX - this.getX(), hz = homeZ - this.getZ(), off = Math.sqrt(hx * hx + hz * hz);
        if (((com.windykindy49.dreamrift.mixin.deep.JumpingAccessor)pilot).dreamrift$jumping()) {
            // home: to the chain first, and up along it
            double k = off < 0.01 ? 0.0 : Math.min(0.32, off * 0.2) / off;
            // from anywhere it is a minute: the deeper it was let down, the faster she winds
            this.rises = this.rises > 0.0 ? this.rises : Math.max(up, (DOCK - this.getY()) / 1140.0);
            return new Vec3d(hx * k, off < 2.0 ? this.rises : 0.0, hz * k);
        }
        this.rises = 0.0;
        float go = pilot.forwardSpeed;
        if (Math.abs(go) < 0.01F) {
            // left alone near the chain, it swings back to it
            return off > 0.01 && off < 2.5 ? new Vec3d(hx * 0.05, 0.0, hz * 0.05) : Vec3d.ZERO;
        }
        Vec3d look = pilot.getRotationVec(1.0F);
        double sign = go > 0.0F ? 1.0 : -1.0;
        if (!this.has(Diver.SCREW)) {
            return new Vec3d(0.0, (look.y > 0.3 ? down : -down) * sign, 0.0);
        }
        double flat = Math.sqrt(look.x * look.x + look.z * look.z);
        if (Math.abs(look.y) > 0.72 || flat < 0.01) {
            double back = off < 2.5 ? 0.05 : 0.0;
            return new Vec3d(hx * back, Math.signum(look.y) * down * sign, hz * back);
        }
        return new Vec3d(look.x / flat * aside * sign, Math.abs(look.y) > 0.25 ? Math.signum(look.y) * down * 0.6 * sign : 0.0, look.z / flat * aside * sign);
    }

    /** With nobody in it and nobody down there, she winds it up. */
    private Vec3d wound(ServerWorld world, Ocean ocean) {
        if (this.docked()) {
            this.idle = 0;
            return this.getY() < DOCK - 0.01 ? new Vec3d(0.0, 0.05, 0.0) : Vec3d.ZERO;
        }
        if (this.age % 20 == 0) {
            boolean below = false;
            for (ServerPlayerEntity p : Deep.company(world, ocean)) {
                below |= p.getY() < Deep.SURFACE - 4 && !p.isSpectator();
            }
            this.idle = below ? 0 : this.idle + 1;
        }
        if (this.idle < 2) {
            return Vec3d.ZERO;
        }
        double hx = ocean.x() + 0.5 - this.getX(), hz = ocean.z() + 0.5 - this.getZ();
        if (hx * hx + hz * hz > 0.3) {
            this.setPosition(ocean.x() + 0.5, this.getY(), ocean.z() + 0.5);
        }
        if (this.age % 14 == 0) {
            world.playSound(null, ocean.x(), Deep.SURFACE + 9, ocean.z(), DeepSounds.CHAIN_RUN, SoundCategory.BLOCKS, 1.2F, 1.1F);
        }
        return new Vec3d(0.0, 1.2, 0.0);
    }

    private void move(double homeX, double homeZ) {
        double x = this.getX() + this.going.x, y = this.getY() + this.going.y, z = this.getZ() + this.going.z;
        double floor = Deep.SURFACE - this.bottom();
        if (y < floor) {
            y = Math.max(floor, Math.min(this.getY(), y));
            this.going = new Vec3d(this.going.x, Math.max(0.0, this.going.y), this.going.z);
        }
        if (y >= DOCK) {
            if (this.getY() < DOCK - 0.02) {
                this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.BELL_CLANG, SoundCategory.NEUTRAL, 1.0F, 0.8F);
            }
            y = DOCK;
            this.going = new Vec3d(0.0, Math.min(0.0, this.going.y), 0.0);
        }
        double off = Math.hypot(x - homeX, z - homeZ);
        if (off < 0.35 && Math.hypot(this.going.x, this.going.z) < 0.05) {
            x = MathHelper.lerp(0.2, x, homeX);
            z = MathHelper.lerp(0.2, z, homeZ);
        } else {
            // off the chain it goes by what is in its way
            if (off > STRAYS || y > Deep.SURFACE - 5) {
                x = this.getX() + (homeX - this.getX()) * 0.01;
                z = this.getZ() + (homeZ - this.getZ()) * 0.01;
            }
            if (!this.free(x, this.getY(), this.getZ())) {
                x = this.getX();
            }
            if (!this.free(x, this.getY(), z)) {
                z = this.getZ();
            }
            if (!this.free(x, y, z)) {
                y = this.getY();
            }
            this.going = new Vec3d(x == this.getX() ? 0.0 : this.going.x, y == this.getY() ? 0.0 : this.going.y, z == this.getZ() ? 0.0 : this.going.z);
        }
        this.setPosition(x, y, z);
    }

    /** Whether nothing solid but its own chain stands where it would be. */
    private boolean free(double x, double y, double z) {
        Box box = this.getDimensions(this.getPose()).getBoxAt(x, y, z).contract(0.15);
        for (BlockPos p : BlockPos.iterate(BlockPos.ofFloored(box.minX, box.minY, box.minZ), BlockPos.ofFloored(box.maxX, box.maxY, box.maxZ))) {
            BlockState s = this.getWorld().getBlockState(p);
            if (!s.isAir() && !s.isOf(DeepThings.CHAIN) && !s.getCollisionShape(this.getWorld(), p).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** The hull speaks: the nearer to what it can bear, the oftener; and at the last of it whoever has the levers is told. */
    private void groan(ServerWorld world) {
        double left = this.getY() - (Deep.SURFACE - this.bottom());
        if (this.groaned > 0) {
            this.groaned--;
        }
        if (left < 40.0 && this.groaned == 0 && this.random.nextInt(left < 3.0 ? 40 : left < 15.0 ? 120 : 320) == 0) {
            world.playSound(null, this.getBlockPos(), DeepSounds.HULL_GROAN, SoundCategory.NEUTRAL, left < 15.0 ? 1.2F : 0.7F, 0.9F + this.random.nextFloat() * 0.2F);
            this.groaned = 60;
        } else if (this.moving && this.random.nextInt(260) == 0) {
            world.playSound(null, this.getBlockPos(), DeepSounds.BELL_CREAK, SoundCategory.NEUTRAL, 0.7F, 0.9F + this.random.nextFloat() * 0.2F);
        }
        ServerPlayerEntity pilot = this.at(0) instanceof ServerPlayerEntity p ? p : null;
        if (left >= 0.5 || pilot == null || pilot.forwardSpeed <= 0.0F) {
            this.refused = false;
        } else if (!this.refused) {
            // once for every time one tries, and not for as long as one leans on it; and where it is not the hull that holds it back, nothing is said
            this.refused = true;
            if (this.limit() <= this.bottom()) {
                pilot.sendMessage(Text.translatable("message.dreamrift.deep.hull", this.limit()), true);
            }
            Diver diver = Diver.of(pilot);
            if (this.limit() > this.bottom() && (diver.talk & 64) == 0) {
                diver.talk |= 64;
                diver.save();
                DeepDeeds.give(pilot, "chain_end");
            }
        }
    }

    // ---- lantern and arm
    /** Where the lantern points: where whoever has it looks. */
    public Vec3d beam(float delta) {
        Entity who = this.at(1) != null ? this.at(1) : this.at(0);
        return who == null ? new Vec3d(-MathHelper.sin(this.getYaw() * 0.017453292F), -0.25, MathHelper.cos(this.getYaw() * 0.017453292F)).normalize() : who.getRotationVec(delta);
    }

    /** Where the gun is turned: whither the one by it looks. */
    public Vec3d aims(float delta) {
        Entity who = this.at(3) != null ? this.at(3) : this.at(0);
        return who == null ? new Vec3d(MathHelper.sin(this.getYaw() * 0.017453292F), 0.0, -MathHelper.cos(this.getYaw() * 0.017453292F)) : who.getRotationVec(delta);
    }

    private void shine(ServerWorld world) {
        Vec3d from = this.getPos().add(0.0, 2.1, 0.0), way = this.beam(1.0F);
        double open = LIGHTS + 2.6, meets = reaches(world, from, way, 2.6, open), far = meets >= open ? open : Math.max(3.2, meets - 1.2);
        for (double f = far; f > 3.0; f -= 6.5) {
            // (where a chain hangs there is no water to light: a little before it, then)
            for (double g = f; g > Math.max(2.4, f - 2.2) && !DeepBlocks.Glow.light(world, BlockPos.ofFloored(from.add(way.multiply(g))), f == far ? 15 : 13, 14); g -= 0.7) {
            }
        }
    }

    /** How far a light goes that way from here, of so many blocks: up to the first thing that is broader than a post. A chain, a tether or a lantern on a hook does not stand in its way. */
    public static double reaches(World world, Vec3d from, Vec3d way, double near, double far) {
        Vec3d a = from.add(way.multiply(near)), b = from.add(way.multiply(far));
        return BlockView.raycast(a, b, world, (w, pos) -> {
            VoxelShape shape = w.getBlockState(pos).getCollisionShape(w, pos);
            if (shape.isEmpty()) {
                return null;
            }
            Box box = shape.getBoundingBox();
            if ((box.getXLength() < 0.6 ? 1 : 0) + (box.getYLength() < 0.6 ? 1 : 0) + (box.getZLength() < 0.6 ? 1 : 0) >= 2) {
                return null;
            }
            BlockHitResult hit = shape.raycast(a, b, pos);
            return hit == null ? null : Double.valueOf(hit.getPos().distanceTo(from));
        }, w -> Double.valueOf(far));
    }

    /** One presses what is under one's hand: the arm goes for what one looks at, or the lantern is put out or lit. */
    public void use(ServerPlayerEntity player) {
        if (this.has(Diver.ARM) && this.works(player, 2) && this.arm() == 0 && this.reach(player)) {
            return;
        }
        if (this.has(Diver.LANTERN) && this.works(player, 1)) {
            this.dataTracker.set(LIT, !this.dataTracker.get(LIT));
            this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.BELL_LAMP, SoundCategory.NEUTRAL, 0.8F, this.lit() ? 1.0F : 0.8F);
        }
    }

    /** Whether the sounder calls. */
    public boolean listens() {
        return this.has(Diver.SONAR) && this.dataTracker.get(LISTENS);
    }

    public void listen(boolean on) {
        this.dataTracker.set(LISTENS, on);
        this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.BELL_LAMP, SoundCategory.NEUTRAL, 0.7F, on ? 1.2F : 0.9F);
    }

    /** The harpoon, while it is out. */
    public HarpoonEntity harpoon() {
        return this.dataTracker.get(OUT) < 0 ? null : this.getWorld().getEntityById(this.dataTracker.get(OUT)) instanceof HarpoonEntity h ? h : null;
    }

    /** Where the gun stands on its rail about the bell: on the side of what it is turned to. */
    public Vec3d gun(Vec3d towards, float delta) {
        Vec3d mid = this.getLerpedPos(delta).add(0.0, 3.3, 0.0), way = towards.subtract(mid);
        double flat = Math.sqrt(way.x * way.x + way.z * way.z);
        return flat < 0.01 ? mid.add(0.0, 0.0, 2.2) : mid.add(way.x / flat * 2.2, 0.0, way.z / flat * 2.2);
    }

    /** One pulls the trigger: the harpoon goes where one looks; if it is out, it lets go. */
    public boolean fire(ServerPlayerEntity player) {
        if (!this.has(Diver.HARPOON) || !this.works(player, 3) || this.docked()) {
            return false;
        }
        HarpoonEntity out = this.harpoon();
        if (out != null) {
            out.letGo();
            return true;
        }
        if (this.reloads > 0) {
            return false;
        }
        Vec3d eye = player.getEyePos(), look = player.getRotationVec(1.0F), end = eye.add(look.multiply(HarpoonEntity.FROM_BELL + 2.0));
        BlockHitResult hit = this.getWorld().raycast(new RaycastContext(eye.add(look.multiply(2.4)), end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
        Vec3d at = hit.getType() == HitResult.Type.MISS ? end : hit.getPos(), best = at;
        double near = Double.MAX_VALUE;
        for (Entity e : this.getWorld().getOtherEntities(this, new Box(eye, at).expand(2.0), e -> !e.isSpectator() && e.getVehicle() != this && !(e instanceof Thrown))) {
            Vec3d on = e.getBoundingBox().expand(0.3).raycast(eye, at).orElse(null);
            if (on != null && on.squaredDistanceTo(eye) < near) {
                near = on.squaredDistanceTo(eye);
                best = on;
            }
        }
        Vec3d from = this.gun(best, 1.0F);
        HarpoonEntity h = DeepThings.HARPOON.create(this.getWorld());
        h.by(player);
        h.fling(this, from, best.subtract(from));
        this.getWorld().spawnEntity(h);
        this.dataTracker.set(OUT, h.getId());
        this.reloads = 30;
        this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.HARPOON_SHOT, SoundCategory.NEUTRAL, 1.4F, 1.0F);
        return true;
    }

    private boolean reach(ServerPlayerEntity player) {
        Vec3d eye = player.getEyePos(), look = player.getRotationVec(1.0F);
        double far = REACHES + 1.7;
        BlockHitResult hit = this.getWorld().raycast(new RaycastContext(eye.add(look.multiply(1.2)), eye.add(look.multiply(far)), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, player));
        Vec3d at = hit.getType() == HitResult.Type.MISS ? eye.add(look.multiply(far)) : hit.getPos();
        BlockPos on = null;
        if (hit.getType() == HitResult.Type.BLOCK && takes((ServerWorld)this.getWorld(), hit.getBlockPos())) {
            on = hit.getBlockPos();
        } else {
            // a thing lying or floating along the line one looks
            double best = 2.0;
            for (Entity e : this.getWorld().getOtherEntities(this, new Box(eye, at).expand(1.6), e -> e instanceof ItemEntity || e instanceof BundleEntity)) {
                Vec3d v = e.getPos().subtract(eye);
                double along = v.dotProduct(look), aside = v.subtract(look.multiply(along)).length();
                if (along > 1.5 && along < far && aside < best) {
                    best = aside;
                    on = e.getBlockPos();
                }
            }
        }
        if (on == null) {
            return false;
        }
        this.reachFor(on);
        return true;
    }

    /** The arm goes out for what is there. */
    public void reachFor(BlockPos on) {
        this.dataTracker.set(ARM_AT, on);
        this.dataTracker.set(ARM, 1);
        this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.BELL_ARM, SoundCategory.NEUTRAL, 1.0F, 1.0F);
    }

    /** What the arm takes: whatever may be gathered, things too big for hands, and chests that nobody has made. */
    public static boolean takes(ServerWorld world, BlockPos pos) {
        BlockState s = world.getBlockState(pos);
        return s.isIn(DeepThings.GATHER) || s.getBlock() instanceof DeepBlocks.Find || s.isOf(DeepThings.LOST) || s.isOf(DeepThings.CLAM) || world.getBlockEntity(pos) instanceof LootableContainerBlockEntity && com.windykindy49.dreamrift.deep.Domes.at(world, pos) == null;
    }

    /** Takes it up: the block is gone from there, and what there was is in the claw. */
    public static List<ItemStack> lift(ServerWorld world, BlockPos pos, ServerPlayerEntity player) {
        List<ItemStack> got = new ArrayList<>();
        BlockState s = world.getBlockState(pos);
        if (!takes(world, pos)) {
            return got;
        }
        if (s.isOf(DeepThings.CLAM)) {
            if (s.get(DeepBlocks.Clam.PEARL)) {
                got.add(new ItemStack(DeepThings.PEARL));
                world.setBlockState(pos, s.with(DeepBlocks.Clam.PEARL, false).with(DeepBlocks.Clam.OPEN, false));
            }
            return got;
        }
        if (world.getBlockEntity(pos) instanceof LootableContainerBlockEntity chest) {
            chest.checkLootInteraction(player);
            for (int i = 0; i < chest.size(); i++) {
                if (!chest.getStack(i).isEmpty()) {
                    got.add(chest.removeStack(i));
                }
            }
            if (s.isOf(Blocks.CHEST)) {
                got.add(new ItemStack(Blocks.CHEST));
            }
        } else if (s.isOf(DeepThings.LOST)) {
            ItemStack what = DeepBlocks.Lost.what(s);
            if (s.get(DeepBlocks.Lost.KIND) == 1) {
                com.windykindy49.dreamrift.deep.item.DeepItems.Letter.write(what, world.getRandom());
            }
            got.add(what);
        } else if (s.getBlock() instanceof DeepBlocks.Find) {
            got.addAll(DeepBlocks.Find.lifted(world, pos, s, player));
        } else {
            got.addAll(Block.getDroppedStacks(s, world, pos, null, player, ItemStack.EMPTY));
        }
        world.setBlockState(pos, Deep.wet(world, pos) ? Blocks.AIR.getDefaultState() : Blocks.CAVE_AIR.getDefaultState());
        return got;
    }

    private void armTick(ServerWorld world) {
        int t = this.arm() + 1;
        BlockPos at = this.armAt();
        Entity who = this.at(2) != null ? this.at(2) : this.at(0);
        if (t == ARM_TAKES / 2 && who instanceof ServerPlayerEntity player) {
            this.inClaw.addAll(lift(world, at, player));
            for (Entity e : world.getOtherEntities(this, new Box(at).expand(1.2), e -> e instanceof ItemEntity || e instanceof BundleEntity)) {
                if (e instanceof ItemEntity item) {
                    com.windykindy49.dreamrift.deep.wakeful.Waits.picked(item, player);
                    this.inClaw.add(item.getStack().copy());
                    item.discard();
                } else if (e instanceof BundleEntity bundle) {
                    this.inClaw.addAll(bundle.empty());
                }
            }
            world.playSound(null, at, DeepSounds.PICK, SoundCategory.NEUTRAL, 1.0F, 0.8F);
            world.spawnParticles(ParticleTypes.BUBBLE, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 10, 0.4, 0.4, 0.4, 0.05);
        }
        if (t >= ARM_TAKES) {
            t = 0;
            for (ItemStack s : this.inClaw) {
                if (who instanceof ServerPlayerEntity player) {
                    player.getInventory().offerOrDrop(s);
                } else {
                    this.dropStack(s);
                }
            }
            if (!this.inClaw.isEmpty() && who instanceof ServerPlayerEntity player) {
                DeepDeeds.give(player, "arm");
            }
            this.inClaw.clear();
        }
        this.dataTracker.set(ARM, t);
    }

    /** The descent is begun from a buoy: the haze closes and opens, and one hangs over it. */
    public boolean from(ServerPlayerEntity player, int layer) {
        Diver diver = Diver.of(player);
        if (this.at(0) != player || !this.docked() || layer < 0 || layer >= diver.buoys.length || diver.buoys[layer] <= 0 || Deep.depth(diver.buoys[layer]) > this.limit()) {
            return false;
        }
        for (Entity e : this.getPassengerList()) {
            if (e instanceof ServerPlayerEntity p) {
                p.closeHandledScreen();
                if (p != player) {
                    DeepNet.veil(p, true);
                }
            }
        }
        double down = Math.min(Deep.SURFACE - 6.0, diver.buoys[layer] + 1.0);
        Deep.behindVeil(player, () -> this.hangAt(down));
        return true;
    }

    /** Hangs by the chain at this height at once. */
    public void hangAt(double y) {
        this.going = Vec3d.ZERO;
        this.setPosition(this.getX(), y, this.getZ());
        this.getPassengerList().forEach(this::updatePassengerPosition);
        this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.BUOY, SoundCategory.NEUTRAL, 1.0F, 1.0F);
    }

    // ---- on the game of whoever looks
    private void clientTick() {
        double before = this.getY();
        if (this.steps > 0) {
            double k = 1.0 / this.steps--;
            this.setPosition(this.getX() + (this.toX - this.getX()) * k, this.getY() + (this.toY - this.getY()) * k, this.getZ() + (this.toZ - this.getZ()) * k);
        }
        double vy = this.getY() - before, side = Math.hypot(this.getX() - this.prevX, this.getZ() - this.prevZ);
        this.prevLever = this.lever;
        this.lever += ((float)MathHelper.clamp(vy * 4.0, -1.0, 1.0) - this.lever) * 0.15F;
        this.prevSway = this.sway;
        this.sway += ((float)MathHelper.clamp(side * 5.0 + Math.abs(vy) * 1.5, 0.0, 1.0) - this.sway) * 0.05F;
        this.prevArming = this.arm() == 0 ? 0.0F : this.arming;
        this.arming = this.arm();
        this.prevRun = this.run;
        this.run += (float)vy;
        this.prevScrew = this.screw;
        this.screw += (float)Math.min(0.9, side * 7.0);
        if (this.getY() < Deep.SURFACE - 1 && this.random.nextInt(vy > 0.1 || vy < -0.05 ? 2 : 9) == 0) {
            double a = this.random.nextDouble() * Math.PI * 2.0;
            this.getWorld().addParticle(ParticleTypes.BUBBLE, this.getX() + Math.cos(a) * 1.8, this.getY() + this.random.nextDouble() * 0.6, this.getZ() + Math.sin(a) * 1.8, 0.0, 0.12, 0.0);
        }
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int n, boolean interpolate) {
        this.toX = x;
        this.toY = y;
        this.toZ = z;
        // carried off to a buoy or up from one, it does not fly there
        if (Math.abs(y - this.getY()) > 12.0) {
            this.setPosition(x, y, z);
            this.resetPosition();
            this.steps = 0;
        } else {
            this.steps = 3;
        }
        this.setYaw(yaw);
    }

    // ---- the rest
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient() && source.getAttacker() instanceof PlayerEntity player && player.isCreative() && player.isSneaking()) {
            this.discard();
            return true;
        }
        if (!this.getWorld().isClient() && source.getAttacker() != null) {
            this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.BELL_CLANG, SoundCategory.NEUTRAL, 1.0F, 1.2F);
        }
        return false;
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean isCollidable() {
        return true;
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    @Override
    public boolean canUsePortals() {
        return false;
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 220.0 * 220.0;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.dataTracker.set(PARTS, nbt.getInt("Parts"));
        this.dataTracker.set(LIT, !nbt.contains("Lit") || nbt.getBoolean("Lit"));
        this.dataTracker.set(LISTENS, !nbt.contains("Listens") || nbt.getBoolean("Listens"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("Parts", this.parts());
        nbt.putBoolean("Lit", this.dataTracker.get(LIT));
        nbt.putBoolean("Listens", this.dataTracker.get(LISTENS));
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }

    /** For the checks and the pictures: with these parts, and its arm just out there. */
    public void show(int parts, boolean lit) {
        this.dataTracker.set(PARTS, parts);
        this.dataTracker.set(LIT, lit);
    }
}
