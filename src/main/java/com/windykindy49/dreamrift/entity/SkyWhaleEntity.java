package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A sky whale: huge and at peace. It swims slowly through the void with an island on its back, to and fro between two banks where no
 * stream joins them, and waits a while at each. Its back lies level with the streams: one steps onto it from the bank and is carried
 * across. Where it is at any moment follows from the time alone, so it is in the same place for everyone.
 */
public class SkyWhaleEntity extends Entity {
    public static final float WIDTH = 7.0F, HEIGHT = 3.0F;
    /** Blocks in a tick, and how long it waits at a bank. */
    public static double SPEED = 0.11;
    public static int DOCK = 200;
    private static final TrackedData<BlockPos> FROM = DataTracker.registerData(SkyWhaleEntity.class, TrackedDataHandlerRegistry.BLOCK_POS);
    private static final TrackedData<BlockPos> TO = DataTracker.registerData(SkyWhaleEntity.class, TrackedDataHandlerRegistry.BLOCK_POS);
    private static final TrackedData<Long> START = DataTracker.registerData(SkyWhaleEntity.class, TrackedDataHandlerRegistry.LONG);
    /** In a migration a whale carries a garden on its back: how many pickings of it are left. */
    private static final TrackedData<Integer> GARDEN = DataTracker.registerData(SkyWhaleEntity.class, TrackedDataHandlerRegistry.INTEGER);
    public static int GARDEN_FULL = 6;
    /** The night its garden was last sown for, and whether it is here only for the migration. */
    public long sown = -1L;
    public boolean migrant;
    /** Called by a dreamer to carry them over once: it crosses, waits at the far bank and is gone. */
    public boolean ferry;
    private int lonely;
    /** For the one who draws it: how far its body is bent into a turn, and the yaw of the tick before. */
    public float prevSwimYaw;

    public SkyWhaleEntity(EntityType<? extends SkyWhaleEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(FROM, BlockPos.ORIGIN);
        this.dataTracker.startTracking(TO, BlockPos.ORIGIN);
        this.dataTracker.startTracking(START, 0L);
        this.dataTracker.startTracking(GARDEN, 0);
    }

    /** Its two berths: where its middle is when it lies at one bank and at the other. It is at the first at the given time. */
    public int garden() {
        return this.dataTracker.get(GARDEN);
    }

    public void setGarden(int pickings) {
        this.dataTracker.set(GARDEN, Math.max(0, pickings));
    }

    /** What grows in the garden on its back is picked with a bare hand. Returns what was picked. */
    public net.minecraft.item.ItemStack pick(ServerPlayerEntity player) {
        if (this.garden() <= 0) {
            return net.minecraft.item.ItemStack.EMPTY;
        }
        int roll = this.random.nextInt(20);
        net.minecraft.item.ItemStack got = roll < 11 ? new net.minecraft.item.ItemStack(com.windykindy49.dreamrift.registry.ModItems.SLEEP_GRASS, 2 + this.random.nextInt(2))
            : roll < 18 ? new net.minecraft.item.ItemStack(com.windykindy49.dreamrift.registry.ModItems.SLEEP_FISH) : new net.minecraft.item.ItemStack(com.windykindy49.dreamrift.registry.ModItems.SLEEP_SAPLING);
        this.setGarden(this.garden() - 1);
        net.minecraft.item.ItemStack given = got.copy();
        if (!player.getInventory().insertStack(given)) {
            player.dropItem(given, false);
        }
        this.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.GARDEN_PICK, SoundCategory.NEUTRAL, 0.9F, 0.9F + this.random.nextFloat() * 0.2F);
        com.windykindy49.dreamrift.core.DreamerState.of(player).bump("gardens_picked", 1);
        Sonnik.learn(player, "migration");
        return got;
    }

    public void setRoute(BlockPos from, BlockPos to, long start) {
        this.dataTracker.set(FROM, from);
        this.dataTracker.set(TO, to);
        this.dataTracker.set(START, start);
        Vec3d at = this.at(this.getWorld().getTime());
        this.refreshPositionAndAngles(at.x, at.y, at.z, this.yawAt(this.getWorld().getTime()), 0.0F);
    }

    public BlockPos getFrom() {
        return this.dataTracker.get(FROM);
    }

    public BlockPos getTo() {
        return this.dataTracker.get(TO);
    }

    private int travel() {
        double dist = Math.sqrt(this.getFrom().getSquaredDistance(this.getTo()));
        return Math.max(20, (int)Math.ceil(dist / SPEED));
    }

    private long phase(long time) {
        return Math.floorMod(time - this.dataTracker.get(START), 2L * (DOCK + this.travel()));
    }

    /** Whether it lies at a bank at this time, and may be boarded and left. */
    public boolean docked(long time) {
        long p = this.phase(time);
        int travel = this.travel();
        return p < DOCK || p >= DOCK + travel && p < 2L * DOCK + travel;
    }

    /** Ticks until it next leaves a bank (0 if it is under way). */
    public int leavesIn(long time) {
        long p = this.phase(time);
        int travel = this.travel();
        return p < DOCK ? (int)(DOCK - p) : p >= DOCK + travel && p < 2L * DOCK + travel ? (int)(2L * DOCK + travel - p) : 0;
    }

    /** How far along the way from the first berth to the second it is, 0 to 1. */
    private double along(long time, float delta) {
        double p = this.phase(time) + delta;
        int travel = this.travel();
        double f;
        if (p < DOCK) {
            f = 0.0;
        } else if (p < DOCK + travel) {
            f = (p - DOCK) / travel;
        } else if (p < 2.0 * DOCK + travel) {
            f = 1.0;
        } else {
            f = 1.0 - (p - 2.0 * DOCK - travel) / travel;
        }
        // it gathers way slowly and loses it slowly
        double ease = Math.min(0.5, 30.0 / travel);
        if (f < ease) {
            return f * f / (2.0 * ease) / (1.0 - ease);
        }
        if (f > 1.0 - ease) {
            double g = 1.0 - f;
            return 1.0 - g * g / (2.0 * ease) / (1.0 - ease);
        }
        return (f - ease / 2.0) / (1.0 - ease);
    }

    public Vec3d at(long time) {
        return this.at(time, 0.0F);
    }

    public Vec3d at(long time, float delta) {
        BlockPos a = this.getFrom(), b = this.getTo();
        double f = this.along(time, delta);
        return new Vec3d(a.getX() + 0.5 + (b.getX() - a.getX()) * f, a.getY() + (b.getY() - a.getY()) * f + 1.0 - HEIGHT, a.getZ() + 0.5 + (b.getZ() - a.getZ()) * f);
    }

    /** It heads the way it is going, and turns about while it waits at a bank. */
    public float yawAt(long time) {
        BlockPos a = this.getFrom(), b = this.getTo();
        float there = (float)(MathHelper.atan2(b.getZ() - a.getZ(), b.getX() - a.getX()) * 180.0 / Math.PI) - 90.0F;
        long p = this.phase(time);
        int travel = this.travel();
        float turn;
        if (p < DOCK) {
            turn = 1.0F - MathHelper.clamp((p - 40.0F) / (DOCK - 80.0F), 0.0F, 1.0F);
        } else if (p < DOCK + travel) {
            turn = 0.0F;
        } else if (p < 2L * DOCK + travel) {
            turn = MathHelper.clamp((p - DOCK - travel - 40.0F) / (DOCK - 80.0F), 0.0F, 1.0F);
        } else {
            turn = 1.0F;
        }
        turn = turn * turn * (3.0F - 2.0F * turn);
        return there + 180.0F * turn;
    }

    /** The top of its back, where one stands. */
    public double deck() {
        return this.getY() + HEIGHT;
    }

    /** Whether this one stands on its back: over it, at the height of it, and with nothing else under their feet. Where its side lies across the edge of a stream, whoever stands on the stream is not on the whale. */
    private boolean onBack(Entity e) {
        Box box = this.getBoundingBox();
        if (!(e.getX() > box.minX && e.getX() < box.maxX && e.getZ() > box.minZ && e.getZ() < box.maxZ && e.getY() > box.maxY - 0.6 && e.getY() < box.maxY + 1.2)) {
            return false;
        }
        BlockPos under = BlockPos.ofFloored(e.getX(), box.maxY - 0.5, e.getZ());
        return this.getWorld().getBlockState(under).getCollisionShape(this.getWorld(), under).isEmpty();
    }

    /** Ticks until it is heard again. */
    private int songIn = 200;

    @Override
    public void tick() {
        super.tick();
        World world = this.getWorld();
        long time = world.getTime();
        this.prevSwimYaw = this.getYaw();
        Vec3d at = this.at(time);
        this.setPosition(at.x, at.y, at.z);
        this.setYaw(this.yawAt(time));
        if (!(world instanceof ServerWorld server)) {
            return;
        }
        int leaves = this.leavesIn(time);
        boolean docked = this.docked(time);
        if (leaves == 60) {
            server.playSound(null, this.getX(), this.deck(), this.getZ(), ModSounds.WHALE_SONG, SoundCategory.NEUTRAL, 3.0F, 1.0F);
        } else if (--this.songIn <= 0 && (leaves > 300 || leaves < 0)) {
            // on its way it calls to the others now and then; at a bank it only breathes; and where nightmares ride on it, it sings otherwise
            this.songIn = docked ? 260 + this.random.nextInt(300) : 700 + this.random.nextInt(900);
            boolean haunted = !server.getEntitiesByClass(WanderingNightmareEntity.class, this.getBoundingBox().expand(40.0), e -> e.isAlive()).isEmpty();
            server.playSound(null, this.getX(), this.deck(), this.getZ(), haunted ? ModSounds.WITHERED_SONG : docked ? ModSounds.WHALE_BREATH : ModSounds.WHALE_SONG, SoundCategory.NEUTRAL, docked ? 1.6F : 3.0F, 0.95F + this.random.nextFloat() * 0.1F);
        }
        if (this.age % 5 == 0) {
            List<PlayerEntity> players = server.getEntitiesByClass(PlayerEntity.class, this.getBoundingBox().expand(0.0, 2.0, 0.0), p -> p.isAlive() && !p.isSpectator());
            for (PlayerEntity p : players) {
                if (!this.onBack(p)) {
                    continue;
                }
                Sonnik.learn((ServerPlayerEntity)p, "whale");
                // whoever stands on its back as it leaves the bank is sat down, so as not to be left behind in the air
                if (!docked && !p.hasVehicle() && !p.isSneaking()) {
                    p.startRiding(this, true);
                    p.sendMessage(Text.translatable("message.dreamrift.whale.carried").formatted(Formatting.AQUA), true);
                } else if (docked && leaves == 100 && !p.hasVehicle()) {
                    p.sendMessage(Text.translatable("message.dreamrift.whale.leaving").formatted(Formatting.AQUA), true);
                }
            }
        }
        // a whale that was called is gone when it is about to leave the far bank with no one on its back
        if (this.ferry && this.age > 100 + this.travel() && docked && leaves > 0 && leaves < 20
            && server.getEntitiesByClass(PlayerEntity.class, this.getBoundingBox().expand(0.0, 2.0, 0.0), p -> p.isAlive() && this.onBack(p)).isEmpty()) {
            server.spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, this.getX(), this.deck(), this.getZ(), 80, 3.0, 1.0, 3.0, 0.05);
            this.discard();
            return;
        }
        if (server.getClosestPlayer(this.getX(), this.getY(), this.getZ(), 220.0, false) == null) {
            if (++this.lonely > 200) {
                this.discard();
            }
        } else {
            this.lonely = 0;
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player.shouldCancelInteraction() || player.hasVehicle()) {
            return ActionResult.PASS;
        }
        if (!this.getWorld().isClient()) {
            if (this.onBack(player) && this.garden() > 0 && player.getStackInHand(hand).isEmpty() && hand == Hand.MAIN_HAND) {
                this.pick((ServerPlayerEntity)player);
            } else if (this.onBack(player)) {
                player.startRiding(this);
            } else {
                player.sendMessage(Text.translatable("message.dreamrift.whale.far").formatted(Formatting.GRAY), true);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengerList().size() < 8;
    }

    @Override
    protected void updatePassengerPosition(Entity passenger, Entity.PositionUpdater positionUpdater) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        int i = this.getPassengerList().indexOf(passenger), n = Math.max(1, this.getPassengerList().size());
        double a = Math.toRadians(-this.getYaw()) + Math.PI * 2.0 * i / n, r = n == 1 ? 0.0 : 1.6;
        positionUpdater.accept(passenger, this.getX() + Math.sin(a) * r, this.deck() + passenger.getHeightOffset() + 0.25, this.getZ() + Math.cos(a) * r);
    }

    @Override
    public Vec3d updatePassengerForDismount(LivingEntity passenger) {
        return new Vec3d(passenger.getX(), this.deck() + 0.05, passenger.getZ());
    }

    @Override
    public boolean isCollidable() {
        return true;
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isAttackable() {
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

    /** It is not kept with the world: wherever one ought to be, it is put there again from the time. */
    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.dataTracker.set(FROM, BlockPos.fromLong(nbt.getLong("From")));
        this.dataTracker.set(TO, BlockPos.fromLong(nbt.getLong("To")));
        this.dataTracker.set(START, nbt.getLong("Start"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putLong("From", this.getFrom().asLong());
        nbt.putLong("To", this.getTo().asLong());
        nbt.putLong("Start", this.dataTracker.get(START));
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }
}
