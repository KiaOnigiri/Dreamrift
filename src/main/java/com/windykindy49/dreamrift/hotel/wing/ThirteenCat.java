package com.windykindy49.dreamrift.hotel.wing;

import java.util.EnumSet;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.entity.HotelCatEntity;

/**
 * The cat has a number now, and goes home with whoever has hung it on his collar. Where he sleeps nothing comes that has not been there before; what stands behind
 * somebody's back he hisses at. He does not fight, and nothing gets the better of him: he has thirteen lives, and has used none.
 */
public class ThirteenCat extends HotelCatEntity {
    /** So far round a sleeping cat nothing hostile comes up out of the dark, in blocks. */
    public static int GUARDS = 24;
    private static final java.util.Set<ThirteenCat> ALL = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private UUID owner;
    /** Which of his comings this is: if he has come home another way in the meantime, he is not here any more. */
    private int life;
    private boolean stays;
    private int sat, warned;

    public ThirteenCat(EntityType<? extends ThirteenCat> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new Follow());
        this.goalSelector.add(6, new WanderAroundFarGoal(this, 0.8) {
            @Override
            public boolean canStart() {
                return ThirteenCat.this.idle() && super.canStart();
            }

            @Override
            public boolean shouldContinue() {
                return ThirteenCat.this.idle() && super.shouldContinue();
            }
        });
        this.goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
    }

    private boolean idle() {
        return !this.stays && this.state() == SITS;
    }

    public UUID owner() {
        return this.owner;
    }

    public ServerPlayerEntity whose() {
        return this.owner == null || this.getServer() == null ? null : this.getServer().getPlayerManager().getPlayer(this.owner);
    }

    /** Whether he goes where this player goes. */
    public boolean follows(PlayerEntity p) {
        return p.getUuid().equals(this.owner) && !this.stays && this.state() != SLEEPS;
    }

    // ------------------------------------------------------------------------------------------------ how one comes by him

    /** The tag is held out to the cat of the hotel. He lets it be hung on his collar; and in the morning he is there. */
    public static ActionResult tagged(HotelCatEntity cat, PlayerEntity player, Hand hand) {
        if (cat instanceof ThirteenCat || !(player instanceof ServerPlayerEntity p)) {
            return ActionResult.success(player.getWorld().isClient());
        }
        HotelGuest g = HotelGuest.of(p);
        player.getStackInHand(hand).decrement(1);
        g.raw().putBoolean("wingCat", true);
        DreamerState.of(p.getServer()).markDirty();
        cat.playSound(WingThings.TAG_CLINKS, 1.0F, 1.0F);
        cat.playSound(HotelSounds.CAT_PURRS, 1.0F, 1.0F);
        ((ServerWorld)cat.getWorld()).spawnParticles(ParticleTypes.HEART, cat.getX(), cat.getBodyY(1.2), cat.getZ(), 7, 0.3, 0.2, 0.3, 0.0);
        Hotel.learn(p, "wing_cat");
        Hotel.grant(p, "wing_cat");
        return ActionResult.SUCCESS;
    }

    /** Sees to it that whoever has him has him: when they are up in the morning and he is nowhere near, he has come by himself. */
    static void home(MinecraftServer server) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            Dreamer d = DreamerState.peek(server, p.getUuid());
            if (d == null || !HotelGuest.written(d) || !p.isAlive() || p.isSpectator() || SleepManager.isAsleep(p) || p.isSleeping()) {
                continue;
            }
            NbtCompound raw = HotelGuest.of(d).raw();
            if (!raw.getBoolean("wingCat")) {
                continue;
            }
            long day = Math.floorDiv(server.getOverworld().getTimeOfDay() + 1000L, 24000L);
            if (raw.contains("wingCatDay") && raw.getLong("wingCatDay") == day) {
                continue;
            }
            raw.putLong("wingCatDay", day);
            boolean near = false;
            for (ThirteenCat c : loaded()) {
                near |= p.getUuid().equals(c.owner) && c.life == raw.getInt("wingCatLife") && (c.stays || c.getWorld() == p.getWorld() && c.squaredDistanceTo(p) < 96.0 * 96.0);
            }
            if (!near && !waits(server, raw, p.getUuid())) {
                come(p, raw);
            }
            DreamerState.of(server).markDirty();
        }
    }

    /** Whether he is where he has been told to stay: he is, as long as nobody comes there and finds that he is not. */
    static boolean waits(MinecraftServer server, NbtCompound raw, UUID owner) {
        NbtCompound at = raw.getCompound("wingCatAt");
        Identifier id = at.isEmpty() ? null : Identifier.tryParse(at.getString("World"));
        ServerWorld w = id == null ? null : server.getWorld(RegistryKey.of(RegistryKeys.WORLD, id));
        BlockPos pos = BlockPos.fromLong(at.getLong("Pos"));
        return w != null && (!w.isChunkLoaded(ChunkPos.toLong(pos)) || !w.getEntitiesByClass(ThirteenCat.class, new Box(pos).expand(16.0), c -> c.stays && owner.equals(c.owner) && c.life == raw.getInt("wingCatLife")).isEmpty());
    }

    /** What is written down of him among the papers of whoever he belongs to: where he has been told to stay, and what he is called. */
    private void written(NbtCompound raw, boolean here) {
        NbtCompound at = new NbtCompound();
        if (here && this.stays) {
            at.putString("World", this.getWorld().getRegistryKey().getValue().toString());
            at.putLong("Pos", this.getBlockPos().asLong());
        }
        String name = this.hasCustomName() ? Text.Serializer.toJson(this.getCustomName()) : "";
        if (!at.equals(raw.getCompound("wingCatAt")) || !name.equals(raw.getString("wingCatName"))) {
            raw.put("wingCatAt", at);
            raw.putString("wingCatName", name);
            DreamerState.of(this.getServer()).markDirty();
        }
    }

    /** The papers of whoever he belongs to, as long as he is the one they speak of; else null. */
    private NbtCompound papers() {
        Dreamer d = this.owner == null || this.getServer() == null ? null : DreamerState.peek(this.getServer(), this.owner);
        NbtCompound raw = d == null || !HotelGuest.written(d) ? null : HotelGuest.of(d).raw();
        return raw == null || raw.getInt("wingCatLife") != this.life ? null : raw;
    }

    @Override
    public void remove(RemovalReason reason) {
        NbtCompound raw = reason.shouldDestroy() && !this.isRemoved() ? this.papers() : null;
        if (raw != null) {
            // (he is not there any more, wherever that was)
            this.written(raw, false);
        }
        super.remove(reason);
    }

    public static ThirteenCat come(ServerPlayerEntity p, NbtCompound raw) {
        ThirteenCat c = WingThings.CAT.create(p.getWorld());
        if (c == null) {
            return null;
        }
        int life = raw.getInt("wingCatLife") + 1;
        raw.putInt("wingCatLife", life);
        c.owner = p.getUuid();
        c.life = life;
        raw.remove("wingCatAt");
        if (!raw.getString("wingCatName").isEmpty()) {
            c.setCustomName(Text.Serializer.fromJson(raw.getString("wingCatName")));
        }
        Vec3d at = p.getPos();
        for (BlockPos b : BlockPos.iterateOutwards(p.getBlockPos(), 2, 1, 2)) {
            if (!b.equals(p.getBlockPos()) && Ground.open(p.getWorld(), b) && p.getWorld().getBlockState(b.down()).isSideSolidFullSquare(p.getWorld(), b.down(), Direction.UP)) {
                at = Vec3d.ofBottomCenter(b).add(0.0, Ground.over(p.getWorld(), b), 0.0);
                break;
            }
        }
        c.refreshPositionAndAngles(at.x, at.y, at.z, p.getYaw() + 180.0F, 0.0F);
        p.getWorld().spawnEntity(c);
        c.playSound(HotelSounds.CAT_MEWS, 0.9F, 1.0F);
        return c;
    }

    /** Those of them that are anywhere in the worlds of this server as far as they are there. */
    public static java.util.List<ThirteenCat> loaded() {
        ALL.removeIf(Entity::isRemoved);
        return new java.util.ArrayList<>(ALL);
    }

    /** Whether one of them sleeps near enough to this place that nothing comes up there. */
    public static boolean guards(World world, BlockPos pos) {
        if (ALL.isEmpty()) {
            return false;
        }
        for (ThirteenCat c : ALL) {
            if (c.getWorld() == world && !c.isRemoved() && c.state() == SLEEPS && c.squaredDistanceTo(pos.toCenterPos()) < (double)GUARDS * GUARDS) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------ what he does

    /** After whoever he belongs to, at some distance; and if they are too far off, he is simply there. */
    private final class Follow extends Goal {
        private int since;

        Follow() {
            this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            ServerPlayerEntity p = ThirteenCat.this.whose();
            return p != null && ThirteenCat.this.follows(p) && p.getWorld() == ThirteenCat.this.getWorld() && !p.isSpectator() && ThirteenCat.this.squaredDistanceTo(p) > 64.0;
        }

        @Override
        public boolean shouldContinue() {
            ServerPlayerEntity p = ThirteenCat.this.whose();
            return p != null && ThirteenCat.this.follows(p) && p.getWorld() == ThirteenCat.this.getWorld() && ThirteenCat.this.squaredDistanceTo(p) > 9.0;
        }

        @Override
        public void stop() {
            ThirteenCat.this.getNavigation().stop();
        }

        @Override
        public void tick() {
            ServerPlayerEntity p = ThirteenCat.this.whose();
            ThirteenCat.this.getLookControl().lookAt(p, 10.0F, ThirteenCat.this.getMaxLookPitchChange());
            if (--this.since <= 0) {
                this.since = 10;
                if (ThirteenCat.this.squaredDistanceTo(p) > 256.0) {
                    for (BlockPos b : BlockPos.iterateOutwards(p.getBlockPos(), 3, 1, 3)) {
                        if (b.getSquaredDistance(p.getBlockPos()) > 3.0 && Ground.open(p.getWorld(), b) && p.getWorld().getBlockState(b.down()).isSideSolidFullSquare(p.getWorld(), b.down(), Direction.UP)) {
                            ThirteenCat.this.refreshPositionAndAngles(b.getX() + 0.5, b.getY() + Ground.over(p.getWorld(), b), b.getZ() + 0.5, ThirteenCat.this.getYaw(), 0.0F);
                            ThirteenCat.this.getNavigation().stop();
                            return;
                        }
                    }
                }
                ThirteenCat.this.getNavigation().startMovingTo(p, 1.15);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            return;
        }
        if (this.age % 20 == 1) {
            ALL.add(this);
            Dreamer d = this.owner == null ? null : DreamerState.peek(this.getServer(), this.owner);
            if (d != null && HotelGuest.written(d) && HotelGuest.of(d).raw().getInt("wingCatLife") > this.life) {
                // he has long been somewhere else; what he was tied up with has not
                this.detachLeash(true, true);
                this.discard();
                return;
            }
            NbtCompound raw = this.papers();
            if (raw != null) {
                this.written(raw, true);
            }
        }
        if (this.state() == HISSES) {
            return;
        }
        if (this.warned > 0) {
            this.warned--;
        }
        if (this.age % 10 == 0) {
            this.listen();
            if (this.state() == HISSES) {
                // (even on somebody's feet: he will lie down again when he has said it)
                return;
            }
        }
        ServerPlayerEntity p = this.whose();
        if (p != null && !this.stays && this.tuck(p)) {
            return;
        }
        if (this.hasNoGravity()) {
            this.setNoGravity(false);
        }
        if (this.stays && this.state() == SITS) {
            if (++this.sat > 200) {
                this.state(SLEEPS);
            }
        } else if (!this.stays && this.state() == SLEEPS) {
            this.state(SITS);
        }
    }

    /** Whoever he belongs to sleeps in this world, themselves or their body while they dream: he is asleep on their feet for as long as that lasts. */
    private boolean tuck(ServerPlayerEntity p) {
        Vec3d lies;
        float head;
        SleepingBodyEntity body = SleepManager.body(p.getUuid());
        if (body != null && body.getWorld() == this.getWorld() && !body.isWalking()) {
            lies = body.getPos();
            head = body.getYaw();
        } else if (p.isSleeping() && p.getWorld() == this.getWorld() && p.getSleepingPosition().isPresent()) {
            BlockPos bed = p.getSleepingPosition().get();
            Direction to = p.getSleepingDirection();
            lies = new Vec3d(bed.getX() + 0.5, bed.getY() + 0.5625, bed.getZ() + 0.5);
            head = to == null ? 0.0F : to.asRotation();
        } else {
            return false;
        }
        Vec3d feet = lies.subtract(Vec3d.fromPolar(0.0F, head)).add(0.0, 0.25, 0.0);
        double off = this.squaredDistanceTo(feet);
        if (off > 48.0 * 48.0) {
            return false;
        }
        if (off > 0.01) {
            this.getNavigation().stop();
            this.refreshPositionAndAngles(feet.x, feet.y, feet.z, head, 0.0F);
        }
        this.setNoGravity(true);
        this.setVelocity(Vec3d.ZERO);
        this.state(SLEEPS);
        return true;
    }

    /** What nobody has looked round for yet: behind the back of whoever he belongs to, or by their bed while they dream. */
    private void listen() {
        ServerPlayerEntity p = this.whose();
        if (p == null || this.warned > 0) {
            return;
        }
        SleepingBodyEntity body = SleepManager.body(p.getUuid());
        Entity at = body != null ? body : p;
        if (at.getWorld() != this.getWorld() || this.squaredDistanceTo(at) > 24.0 * 24.0) {
            return;
        }
        for (HostileEntity m : this.getWorld().getEntitiesByClass(HostileEntity.class, at.getBoundingBox().expand(12.0, 5.0, 12.0), m -> m.isAlive() && (body != null || m.getTarget() == p || m instanceof CreeperEntity))) {
            if (body == null && m.getEyePos().subtract(p.getEyePos()).normalize().dotProduct(p.getRotationVec(1.0F)) > 0.35 && p.canSee(m)) {
                continue;
            }
            this.warned = 160;
            this.face(m.getPos(), 180.0F);
            this.state(HISSES);
            this.getNavigation().stop();
            this.playSound(HotelSounds.CAT_HISSES, 1.2F, 1.0F);
            if (body != null && p.getWorld() != this.getWorld()) {
                // (and it is heard wherever they are just now, as one hears such a thing in one's sleep)
                p.playSound(HotelSounds.CAT_HISSES, SoundCategory.NEUTRAL, 0.7F, 0.9F);
            }
            if (m instanceof CreeperEntity c && this.squaredDistanceTo(c) < 36.0) {
                // (a creeper thinks better of it, as before any cat)
                c.setTarget(null);
                c.setFuseSpeed(-1);
            }
            return;
        }
    }

    /** He has said what he had to say, and does not go for it. */
    @Override
    protected void gone() {
        this.state(this.stays ? SLEEPS : SITS);
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        ItemStack held = player.getStackInHand(hand);
        if (held.isOf(net.minecraft.item.Items.NAME_TAG)) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity p) {
            this.getWorld().playSound(null, this.getBlockPos(), HotelSounds.CAT_PURRS, SoundCategory.NEUTRAL, 0.9F, 1.0F);
            ((ServerWorld)this.getWorld()).spawnParticles(ParticleTypes.HEART, this.getX(), this.getBodyY(1.2), this.getZ(), 2, 0.2, 0.1, 0.2, 0.0);
            if (p.getUuid().equals(this.owner)) {
                this.stays = !this.stays;
                this.sat = 0;
                this.getNavigation().stop();
                this.state(SITS);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    // ------------------------------------------------------------------------------------------------ thirteen lives

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    protected void tickInVoid() {
        // he is not there any more when he would have come to the bottom; and is at home in the morning
        this.discard();
    }

    @Override
    public boolean canBeLeashedBy(PlayerEntity player) {
        return player.getUuid().equals(this.owner) && !this.isLeashed();
    }

    @Override
    public boolean canTarget(net.minecraft.entity.LivingEntity target) {
        return false;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound n) {
        super.writeCustomDataToNbt(n);
        if (this.owner != null) {
            n.putUuid("Owner", this.owner);
        }
        n.putInt("Life", this.life);
        n.putBoolean("Stays", this.stays);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound n) {
        super.readCustomDataFromNbt(n);
        this.owner = n.containsUuid("Owner") ? n.getUuid("Owner") : null;
        this.life = n.getInt("Life");
        this.stays = n.getBoolean("Stays");
        if (this.stays && !(this.getWorld() != null && this.getWorld().isClient())) {
            this.state(SLEEPS);
        }
    }
}
