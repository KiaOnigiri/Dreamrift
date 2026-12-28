package com.windykindy49.dreamrift.guard.strange;

import com.windykindy49.dreamrift.core.Deeds;
import com.windykindy49.dreamrift.entity.UninvitedEntity;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.Through;
import com.windykindy49.dreamrift.guard.watch.Owls;
import com.windykindy49.dreamrift.quiet.Stripes;
import com.windykindy49.dreamrift.waking.Straw;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.entity.mob.ZombieVillagerEntity;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.WorldEvents;

/**
 * What a scarecrow does. While anybody awake has it before their eyes it is an old coat with straw in it, and so it is while they look at the one it has in mind. When nobody does, there is one of them less, and
 * it stands where that one stood; and it stands there until everybody has looked away again. Nobody has ever seen it take a step.
 */
public class ScarecrowEntity extends StrangeBlockEntity {
    /** How far from its poles it goes, and how long after one of them it goes for the next, in ticks; whoever has more life left than MIGHT is too much for it; and what it costs a player. */
    public static double REACH = 16.0, MIGHT = 40.0, HARM = 8.0;
    public static int EVERY = 600;
    /** How far about it nobody tramples a field, or eats what grows there, or comes down on anybody out of the sky. */
    public static int FIELD = 9;
    /** So high it is with its hat on. */
    static final double HIGH = 2.2;
    /** For so many ticks nobody must have looked at it before it goes back, or holds itself another way. */
    private static final int STAYS = 100;
    /** How near to it whoever shies away from it has stood, if it is one that frightens the others too. */
    private static final double SHIES = 6.0;
    /** The first four of its poses are for the poles, the rest are for the ground. */
    public static final int RESTS = 4, POSES = 8;
    /** From how far off one makes it out, and how much of the world one has before one's eyes: that of the widest view there is, and a little more. */
    private static final double SIGHT = 96.0, WIDE = 0.26;
    /** On the side of whoever plays: whether they have somebody who stands there before their eyes at this moment. */
    public static Predicate<Vec3d> before = foot -> false;
    /** Where one of them keeps the field. */
    private static final Map<World, Set<BlockPos>> FIELDS = new WeakHashMap<>();

    /** Where it is, and how: on its poles, or on its feet somewhere; which way it looks, and how far its head is turned from that, in degrees. */
    public record Look(boolean out, Vec3d at, float yaw, int pose, float head) {
        NbtCompound write() {
            NbtCompound n = new NbtCompound();
            n.putBoolean("Out", this.out);
            n.putDouble("X", this.at.x);
            n.putDouble("Y", this.at.y);
            n.putDouble("Z", this.at.z);
            n.putFloat("Yaw", this.yaw);
            n.putInt("Pose", this.pose);
            n.putFloat("Head", this.head);
            return n;
        }

        static Look read(NbtCompound n) {
            return new Look(n.getBoolean("Out"), new Vec3d(n.getDouble("X"), n.getDouble("Y"), n.getDouble("Z")), n.getFloat("Yaw"), MathHelper.clamp(n.getInt("Pose"), 0, POSES - 1), n.getFloat("Head"));
        }
    }

    private Look look;
    /** From when on it goes for somebody again; for how long nobody has looked at it; and where there is still some of its straw on the ground. */
    private long ready;
    private int unseen;
    private Vec3d straw;
    /** One that is nobody's yet; and somebody has laid a hand on it: it does not come back to its poles. */
    private boolean wild, gone;
    /** What whoever plays has seen of it last. */
    private Look shows;

    public ScarecrowEntity(BlockPos pos, BlockState state) {
        super(Strange.SCARECROW_ENTITY, pos, state);
        this.look = this.rests(0, 0.0F);
    }

    /** On its poles, a hand's breadth above the ground. */
    private Look rests(int pose, float head) {
        return new Look(false, this.foot(), this.getCachedState().get(ScarecrowBlock.FACING).asRotation(), pose, head);
    }

    private Vec3d foot() {
        return new Vec3d(this.pos.getX() + 0.5, this.pos.getY(), this.pos.getZ() + 0.5);
    }

    @Override
    Vec3d eyes() {
        return this.foot().add(0.0, 1.95, 0.0);
    }

    @Override
    void enroll(ServerWorld world) {
        if (this.owner() != null) {
            Muster.enter(world, this.pos, this.owner(), "block.dreamrift.scarecrow");
        }
    }

    @Override
    boolean wild() {
        return this.wild;
    }

    /** It has come along with somebody, and waits by their bed for a hand to be laid on it. */
    public void waits() {
        this.wild = true;
        this.tell();
    }

    /** Whether there is nobody on the poles. */
    public boolean out() {
        return this.look.out;
    }

    Look look() {
        return this.look;
    }

    /** Somebody has set it up. It takes it a while to get used to the place. */
    void put(ServerWorld world, UUID by) {
        this.wild = false;
        this.setOwner(by);
        this.ready = world.getTime() + EVERY;
        if (!Owls.dreamt(world)) {
            this.enroll(world);
        }
        this.tell();
    }

    // ------------------------------------------------------------------------------------------------ who has it before their eyes

    /** Whether a look from there, in that direction, takes in somebody who stands on that spot and is so tall. */
    public static boolean before(World world, Vec3d eye, Vec3d look, Vec3d foot, double high, Entity whose) {
        Vec3d to = foot.add(0.0, high * 0.6, 0.0).subtract(eye);
        double far = to.length();
        if (far > SIGHT || to.dotProduct(look) < far * (far < 2.5 ? -0.3 : WIDE)) {
            return false;
        }
        Vec3d aside = new Vec3d(-to.z, 0.0, to.x).normalize().multiply(0.45);
        for (Vec3d at : new Vec3d[]{foot.add(0.0, high * 0.88, 0.0), foot.add(aside.x, high * 0.6, aside.z), foot.add(-aside.x, high * 0.6, -aside.z), foot.add(0.0, 0.15, 0.0)}) {
            if (world.raycast(new RaycastContext(eye, at, RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, whose)).getType() == HitResult.Type.MISS) {
                return true;
            }
        }
        return false;
    }

    /** Whether anybody who is awake sees what stands on that spot; but for this one, who may stand there themselves. */
    static boolean watched(ServerWorld world, Vec3d foot, double high, Entity but) {
        for (ServerPlayerEntity p : world.getPlayers()) {
            if (p != but && p.isAlive() && !p.isSpectator() && !p.isSleeping() && before(world, p.getEyePos(), p.getRotationVector(), foot, high, p)) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------ standing there

    static void watches(World w, BlockPos pos, BlockState state, ScarecrowEntity s) {
        ServerWorld world = (ServerWorld)w;
        long now = world.getTime() + (pos.asLong() * 31L & 63L);
        boolean awake = s.stirs(world, now);
        if (now % 10 == 0) {
            s.keeps(world);
        }
        if (now % 4 != 0) {
            return;
        }
        s.unseen = watched(world, s.look.at, HIGH, null) ? 0 : s.unseen + 4;
        if (s.wild) {
            s.bides(world);
        } else if (s.unseen >= 8) {
            LivingEntity e = awake && world.getTime() >= s.ready ? Foes.first(world, s.eyes(), REACH * s.keen(), x -> s.wants(world, x)) : null;
            if (e != null) {
                s.takes(world, e);
            } else if (s.unseen >= STAYS && (s.look.out || world.random.nextInt(150) == 0)) {
                s.shifts(world);
            }
        }
    }

    @Override
    void lies(ServerWorld world) {
    }

    /** On its poles, and not as it was before. */
    private void shifts(ServerWorld world) {
        this.turns(world, this.rests(another(world, this.look.pose, 0, RESTS), this.head(world)));
    }

    /** One pose or another of these, but not the one it has now. */
    private static int another(ServerWorld world, int now, int from, int many) {
        int k = from + world.random.nextInt(many);
        return k == now ? from + (k - from + 1) % many : k;
    }

    /** On its poles it turns its head to where somebody was last. */
    private float head(ServerWorld world) {
        PlayerEntity p = world.getClosestPlayer(this.pos.getX() + 0.5, this.pos.getY() + 1.0, this.pos.getZ() + 0.5, 32.0, false);
        return p == null ? 0.0F : MathHelper.clamp(MathHelper.wrapDegrees(towards(this.foot(), p.getPos()) - this.getCachedState().get(ScarecrowBlock.FACING).asRotation()), -70.0F, 70.0F);
    }

    private static float towards(Vec3d from, Vec3d to) {
        return (float)(MathHelper.atan2(to.z - from.z, to.x - from.x) * 180.0F / (float)Math.PI) - 90.0F;
    }

    /** Whether it goes for this one now. Whoever has been given a name, or is held on a lead or in a boat, is somebody's; and whoever is about to be human again is let be. */
    private boolean wants(ServerWorld world, LivingEntity e) {
        boolean foe = e instanceof MobEntity m ? (Foes.monster(e) || Owls.dreamt(world) && Foes.uninvited(e)) && !e.hasCustomName() && !e.hasVehicle() && !m.isLeashed() && !m.isAiDisabled()
            && !(e instanceof ZombieVillagerEntity z && z.isConverting())
            : this.getCachedState().get(ScarecrowBlock.STRANGERS) && Foes.stranger(e, this.owner()) && fair(world.getServer());
        return foe && !Foes.boss(e) && !Sway.has(e) && e.getHealth() <= MIGHT * Stripes.grim(world, this.pos) && ground(world, e) != null && Through.sees(world, this.eyes(), e) && !watched(world, e.getPos(), e.getHeight(), e);
    }

    /** What this one stands on, or flies a little above; null if there is nothing of the kind. */
    private static Vec3d ground(ServerWorld world, Entity e) {
        BlockHitResult hit = world.raycast(new RaycastContext(e.getPos().add(0.0, 0.3, 0.0), e.getPos().add(0.0, -3.0, 0.0), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, e));
        return hit.getType() == HitResult.Type.BLOCK ? hit.getPos() : null;
    }

    private void takes(ServerWorld world, LivingEntity e) {
        Vec3d at = ground(world, e);
        PlayerEntity near = world.getClosestPlayer(e.getX(), e.getY(), e.getZ(), 48.0, false);
        boolean first = !this.look.out;
        this.ready = world.getTime() + EVERY;
        if (e instanceof PlayerEntity) {
            // it stands behind them when they turn round
            Vec3d back = Vec3d.fromPolar(0.0F, e.getHeadYaw()).multiply(-1.1);
            at = world.isSpaceEmpty(e, e.getBoundingBox().offset(back.x, 0.1, back.z)) ? at.add(back.x, 0.0, back.z) : at;
            e.damage(world.getDamageSources().create(Strange.STRAWED), (float)(HARM * Stripes.grim(world, this.pos)));
            near = null;
        } else {
            // (nobody has seen what became of them: there is nothing left, and nothing to be had for it)
            leaves((MobEntity)e);
            Mind.of((MobEntity)e).leave();
        }
        this.straw = at;
        if (Stripes.knows(world, this.pos)) {
            // (one that has learnt it: whoever stood beside them shies away from what stands there now)
            for (MobEntity m : world.getEntitiesByClass(MobEntity.class, new Box(at, at).expand(SHIES, 3.0, SHIES), x -> x != e && Foes.monster(x))) {
                Mind.of(m).turn(at, 50);
            }
        }
        this.say(world, at, Strange.STRAW_TAKES, 0.9F);
        if (first) {
            this.say(world, this.foot(), Strange.STRAW_RUSTLES, 0.6F);
        }
        this.turns(world, new Look(true, at, near != null ? towards(at, near.getPos()) : towards(at, e.getPos()), another(world, this.look.pose, RESTS, POSES - RESTS), 0.0F));
        ServerPlayerEntity host = this.owner() == null ? null : world.getServer().getPlayerManager().getPlayer(this.owner());
        if (host != null) {
            Deeds.grant(host, "scarecrow_takes");
        }
    }

    /** What they had picked up somewhere was never theirs, and stays where they stood: whoever has lost it may be looking for it. */
    private static void leaves(MobEntity e) {
        if (e instanceof UninvitedEntity u) {
            u.flee();
        }
        if (e instanceof EndermanEntity m && m.getCarriedBlock() != null) {
            e.dropStack(new ItemStack(m.getCarriedBlock().getBlock()));
        }
        NbtCompound n = e.writeNbt(new NbtCompound());
        for (String of : new String[]{"Hand", "Armor"}) {
            NbtList has = n.getList(of + "Items", NbtElement.COMPOUND_TYPE), odds = n.getList(of + "DropChances", NbtElement.FLOAT_TYPE);
            for (int i = 0; i < has.size(); i++) {
                if (odds.getFloat(i) > 1.0F) {
                    e.dropStack(ItemStack.fromNbt(has.getCompound(i)));
                }
            }
        }
        NbtList pack = n.getList("Inventory", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < pack.size(); i++) {
            e.dropStack(ItemStack.fromNbt(pack.getCompound(i)));
        }
    }

    /** Its poles are taken away, and what there was of it is straw. */
    void falls(ServerWorld world) {
        world.syncWorldEvent(WorldEvents.BLOCK_BROKEN, BlockPos.ofFloored(this.look.at.add(0.0, 1.2, 0.0)), Block.getRawIdFromState(Blocks.HAY_BLOCK.getDefaultState()));
    }

    /** All at once it is there and not here, and holds itself like that. */
    private void turns(ServerWorld world, Look to) {
        boolean moves = to.out != this.look.out;
        if (!to.out) {
            this.say(world, moves ? this.look.at : this.foot(), moves ? Strange.STRAW_RUSTLES : Strange.STRAW_CREAKS, moves ? 0.6F : 0.35F);
        }
        this.look = to;
        this.unseen = 0;
        this.tell();
        if (moves) {
            world.updateComparators(this.pos, this.getCachedState().getBlock());
            world.updateComparators(this.pos.up(), this.getCachedState().getBlock());
        }
    }

    private void say(ServerWorld world, Vec3d at, SoundEvent what, float loud) {
        world.playSound(null, at.x, at.y + 0.8, at.z, what, SoundCategory.BLOCKS, loud, 0.94F + world.random.nextFloat() * 0.12F);
    }

    // ------------------------------------------------------------------------------------------------ one that is nobody's

    /** It waits in the field for somebody who comes up to it without once looking away. Whoever does look away finds the poles bare, and it stands somewhere else, and watches. */
    private void bides(ServerWorld world) {
        PlayerEntity p = world.getClosestPlayer(this.pos.getX() + 0.5, this.pos.getY(), this.pos.getZ() + 0.5, 64.0, false);
        if (!Straw.dreamt(world) || p == null) {
            if (this.unseen >= STAYS && world.random.nextInt(60) == 0) {
                this.shifts(world);
            }
            return;
        }
        Straw.met((ServerPlayerEntity)p, this.pos);
        double far = p.getPos().distanceTo(this.foot());
        if (!this.look.out && (this.gone ? this.unseen >= 20 : far < 14.0 && this.unseen >= 8)) {
            Vec3d to = this.aside(world, p);
            if (to != null) {
                this.turns(world, new Look(true, to, towards(to, p.getPos()), another(world, this.look.pose, RESTS, POSES - RESTS), 0.0F));
                this.say(world, this.foot(), Strange.STRAW_RUSTLES, 0.6F);
            }
        } else if (this.look.out && !this.gone && this.unseen >= 160) {
            this.shifts(world);
        }
    }

    /** Somewhere on the ground a good way from this one, where they are not looking. */
    private Vec3d aside(ServerWorld world, PlayerEntity p) {
        for (int i = 0; i < 24; i++) {
            double a = world.random.nextDouble() * Math.PI * 2.0, r = 9.0 + world.random.nextDouble() * 8.0;
            Vec3d from = new Vec3d(p.getX() + Math.cos(a) * r, p.getY() + 5.0, p.getZ() + Math.sin(a) * r);
            BlockHitResult hit = world.raycast(new RaycastContext(from, from.add(0.0, -11.0, 0.0), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.ANY, p));
            Vec3d at = hit.getPos();
            if (hit.getType() == HitResult.Type.BLOCK && world.getFluidState(hit.getBlockPos()).isEmpty() && world.isSkyVisible(BlockPos.ofFloored(at.add(0.0, 0.5, 0.0)))
                && world.isSpaceEmpty(new Box(at.x - 0.4, at.y + 0.05, at.z - 0.4, at.x + 0.4, at.y + HIGH, at.z + 0.4)) && !watched(world, at, HIGH, null)) {
                return at;
            }
        }
        return null;
    }

    /** Somebody lays a hand on one that is nobody's. In a morning that is not one it remembers them for it; by their bed it is theirs. */
    void touched(ServerPlayerEntity by) {
        ServerWorld world = by.getServerWorld();
        if (Straw.dreamt(world)) {
            if (!this.look.out && !this.gone && Straw.touched(by)) {
                this.gone = true;
                this.markDirty();
                this.say(world, this.foot(), Strange.STRAW_RUSTLES, 0.8F);
            }
        } else if (Muster.room(by, this.pos)) {
            this.put(world, by.getUuid());
            this.say(world, this.foot(), Strange.STRAW_RUSTLES, 0.8F);
        }
    }

    // ------------------------------------------------------------------------------------------------ the field

    private void keeps(ServerWorld world) {
        FIELDS.computeIfAbsent(world, k -> new HashSet<>()).add(this.pos.toImmutable());
        if (this.wild) {
            return;
        }
        Box about = new Box(this.pos).expand(FIELD, 3.0, FIELD);
        for (RabbitEntity r : world.getEntitiesByClass(RabbitEntity.class, about, r -> r.isAlive() && !r.isLeashed() && !r.hasCustomName())) {
            Vec3d away = r.getPos().subtract(this.foot()).multiply(1.0, 0.0, 1.0);
            away = away.lengthSquared() < 0.01 ? new Vec3d(1.0, 0.0, 0.0) : away.normalize();
            Sway.call(r, this.foot().add(away.multiply(FIELD + 4.0)), 20);
        }
        for (PhantomEntity f : world.getEntitiesByClass(PhantomEntity.class, about.expand(24.0, 48.0, 24.0), f -> f.getTarget() != null && near(this.pos, f.getTarget().getBlockPos()))) {
            f.setTarget(null);
        }
    }

    private static boolean near(BlockPos pole, BlockPos at) {
        return Math.abs(pole.getX() - at.getX()) <= FIELD && Math.abs(pole.getZ() - at.getZ()) <= FIELD && Math.abs(pole.getY() - at.getY()) <= 4;
    }

    /** Whether one of them stands so near to this bed that nobody tramples it. */
    public static boolean keeps(World world, BlockPos at) {
        for (BlockPos p : FIELDS.getOrDefault(world, Set.of())) {
            if (near(p, at) && world.getBlockEntity(p) instanceof ScarecrowEntity s && !s.wild) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void markRemoved() {
        super.markRemoved();
        if (this.world instanceof ServerWorld && FIELDS.containsKey(this.world)) {
            FIELDS.get(this.world).remove(this.pos);
        }
    }

    // ------------------------------------------------------------------------------------------------ what is kept

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Look", this.look.write());
        nbt.putLong("Ready", this.ready);
        if (this.wild) {
            nbt.putBoolean("Wild", true);
        }
        if (this.gone) {
            nbt.putBoolean("Gone", true);
        }
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        // (one that is dreamt of, or has been laid out anew elsewhere, is on its poles and not where the other one was)
        Look was = nbt.contains("Look") ? Look.read(nbt.getCompound("Look")) : null;
        this.look = was != null && was.at.isInRange(this.foot(), REACH * 1.5 + 24.0) && (was.out || was.at.isInRange(this.foot(), 0.1)) ? was : this.rests(was == null || was.out ? 0 : was.pose, 0.0F);
        this.ready = nbt.getLong("Ready");
        this.wild = nbt.getBoolean("Wild");
        this.gone = nbt.getBoolean("Gone");
        this.straw = nbt.contains("StrawX") ? new Vec3d(nbt.getDouble("StrawX"), nbt.getDouble("StrawY"), nbt.getDouble("StrawZ")) : null;
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        NbtCompound n = super.toInitialChunkDataNbt();
        n.put("Look", this.look.write());
        n.putBoolean("Wild", this.wild);
        if (this.straw != null) {
            n.putDouble("StrawX", this.straw.x);
            n.putDouble("StrawY", this.straw.y);
            n.putDouble("StrawZ", this.straw.z);
        }
        return n;
    }

    // ------------------------------------------------------------------------------------------------ how it is seen

    /** Whoever plays never sees it change either: as long as they have it before their eyes, or the place where it is to be, it stays as it was. */
    static void shown(World world, BlockPos pos, BlockState state, ScarecrowEntity s) {
        if (s.shows == null || !s.shows.equals(s.look) && !before.test(s.shows.at) && !before.test(s.look.at)) {
            s.shows = s.look;
        }
    }

    public Look shows() {
        return this.shows == null ? this.look : this.shows;
    }

    /** Where some of its straw lies, or null. It is there from the moment on at which it is seen that somebody is not. */
    public Vec3d straw() {
        return this.shows != null && this.shows.equals(this.look) ? this.straw : null;
    }
}
