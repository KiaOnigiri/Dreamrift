package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.core.Compat;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.village.VillagerProfession;

/** Somebody who sleeps. What can be lost is the depth of their sleep: every noise takes of it, and quiet gives it back. */
public final class Sleeper extends Ward {
    /** Who it is. How sharp their ears are, and how often of themselves they do what is theirs to do. */
    enum Kind {
        BABY(0.6F, WardEntity.BABY), VILLAGER(1.0F, WardEntity.VILLAGER), SMITH(1.0F, WardEntity.SMITH), CAT(1.25F, WardEntity.CAT), SELF(1.0F, WardEntity.SELF), FRIEND(1.0F, WardEntity.FRIEND), GOLEM(0.22F, WardEntity.GOLEM);

        final float ear;
        final int shown;

        Kind(float ear, int shown) {
            this.ear = ear;
            this.shown = shown;
        }
    }

    /** How deep a sleep is when a watch begins, out of a hundred; how much of it comes back in a second of quiet, and how long it has to have been quiet, in ticks. */
    public static double BEGINS = 74.0, MENDS = 0.5;
    public static int CALM = 90;
    /** What a blanket that is drawn up again gives, and for how long one is busy with it; what a second of rocking gives. */
    public static double TUCKED = 7.0, ROCKED = 1.5;
    public static int TUCKS = 26;
    /** After how many hours a friend may wake by themselves, and it is a night they have slept through. */
    public static int FRIENDLY = 4;
    /** Somebody of iron turns over every so many ticks at the least, and up to so many more; and what water costs him that bursts at his feet. */
    public static int TURNS = 420, AND_TURNS = 260;
    public static double RUSTS = 7.0;
    /** How far what stands on the floor is thrown up when he turns over; and how long whatever stands guard lies there then, if nothing soft is under it. */
    public static int FAR = 14, TOPPLED = 90;
    /** What a bare shoulder costs, and a child that whimpers, in a second. */
    public static double COLD = 0.35, WHIMPERS = 1.2;

    final Kind kind;
    private final NbtCompound looks;
    private final Direction facing;
    private final int colour;
    private final double lie;
    float depth = (float)BEGINS;
    private int calm, cover, cry = -1, nap, snore, tuck, rust;
    /** How long it is till he turns over next, if he is of iron, in ticks. */
    int turns = 300;
    private boolean rocking;
    /** Whoever has sat there to the end first of all. */
    private java.util.UUID by;

    private Sleeper(ServerWorld from, LivingEntity who, Kind kind, BlockPos at, Direction facing, int colour, double lie) {
        super(who.getUuid(), from, at);
        this.name = who.getName().copy();
        this.kind = kind;
        this.facing = facing;
        this.colour = colour;
        this.lie = lie;
        NbtCompound all = who.writeNbt(new NbtCompound()), n = new NbtCompound();
        n.putString("id", net.minecraft.registry.Registries.ENTITY_TYPE.getId(who.getType()).toString());
        for (String key : new String[]{"VillagerData", "Age", "variant", "CollarColor", "CustomName"}) {
            if (all.contains(key)) {
                n.put(key, all.get(key));
            }
        }
        // (a cat has its collar only if it is somebody's)
        n.putBoolean("tame", who instanceof CatEntity cat && cat.isTamed());
        this.looks = n;
    }

    /** One who plays here: whoever sits there themselves, or a friend whose body lies there while they dream. */
    private Sleeper(ServerWorld from, java.util.UUID id, String name, Kind kind, BlockPos head, BlockState bed) {
        super(id, from, head);
        this.kind = kind;
        this.name = net.minecraft.text.Text.literal(name);
        this.facing = bed.get(BedBlock.FACING);
        this.colour = ((BedBlock)bed.getBlock()).getColor().getId();
        this.lie = 0.5625;
        this.looks = new NbtCompound();
        this.looks.putString("id", "minecraft:player");
        this.looks.putUuid("player", id);
        this.looks.putString("name", name);
    }

    private static boolean asleep(Entity e) {
        return e instanceof net.minecraft.entity.passive.IronGolemEntity g ? g.hasStatusEffect(ModEffects.SLEEP) : e instanceof VillagerEntity v ? v.isSleeping() : e instanceof CatEntity c && (c.isInSleepingPose() || c.hasStatusEffect(ModEffects.SLEEP));
    }

    static Sleeper by(ServerWorld world, BlockPos chair, ServerPlayerEntity who) {
        LivingEntity best = null;
        double least = Double.MAX_VALUE;
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new Box(chair).expand(BY + 1.0, 2.0, BY + 1.0), e -> e.isAlive() && asleep(e) && !(e instanceof net.minecraft.entity.passive.IronGolemEntity))) {
            double far = e.squaredDistanceTo(Vec3d.ofBottomCenter(chair));
            if (far < least && !Compat.guarded(world, e.getBlockPos(), who)) {
                least = far;
                best = e;
            }
        }
        // (a friend who has gone away into their dreams, and has left their body here; of two in one bed whoever lies nearer)
        com.windykindy49.dreamrift.entity.SleepingBodyEntity away = null;
        for (com.windykindy49.dreamrift.entity.SleepingBodyEntity b : world.getEntitiesByClass(com.windykindy49.dreamrift.entity.SleepingBodyEntity.class, new Box(chair).expand(BY + 1.0, 2.0, BY + 1.0), b -> b.isInBed() && !b.sits() && b.getOwner() != null)) {
            double far = b.squaredDistanceTo(Vec3d.ofBottomCenter(chair));
            if (far < least && far < (BY + 1.2) * (BY + 1.2) && head(world, b.getBlockPos()) != null && !b.getOwner().equals(who.getUuid()) && friend(world, b.getOwner()) != null && !Compat.guarded(world, b.getBlockPos(), who)) {
                least = far;
                away = b;
            }
        }
        if (away != null) {
            BlockPos head = head(world, away.getBlockPos());
            return new Sleeper(world, away.getOwner(), away.getOwnerName(), Kind.FRIEND, head, world.getBlockState(head));
        }
        if (best == null || least > (BY + 1.2) * (BY + 1.2)) {
            return iron(world, chair, who);
        }
        if (best instanceof VillagerEntity v) {
            BlockPos head = v.getSleepingPosition().orElse(null);
            BlockState bed = head == null ? null : world.getBlockState(head);
            if (bed == null || !(bed.getBlock() instanceof BedBlock b)) {
                return null;
            }
            VillagerProfession is = v.getVillagerData().getProfession();
            Kind kind = v.isBaby() ? Kind.BABY : is == VillagerProfession.ARMORER || is == VillagerProfession.TOOLSMITH || is == VillagerProfession.WEAPONSMITH ? Kind.SMITH : Kind.VILLAGER;
            return new Sleeper(world, v, kind, head, bed.get(BedBlock.FACING), b.getColor().getId(), 0.5625);
        }
        BlockPos at = best.getBlockPos();
        return new Sleeper(world, best, Kind.CAT, at, Direction.fromRotation(best.bodyYaw), -1, best.getY() - at.getY());
    }

    /** Somebody of iron who stands there. Nobody has ever sat down by him before; and as soon as somebody does his head grows heavy. */
    private static Sleeper iron(ServerWorld world, BlockPos chair, ServerPlayerEntity who) {
        net.minecraft.entity.passive.IronGolemEntity best = null;
        double least = (BY + 1.6) * (BY + 1.6);
        for (net.minecraft.entity.passive.IronGolemEntity g : world.getEntitiesByClass(net.minecraft.entity.passive.IronGolemEntity.class, new Box(chair).expand(BY + 1.6, 2.0, BY + 1.6), g -> g.isAlive() && g.isOnGround() && !g.hasVehicle() && !g.isLeashed() && g.getAngryAt() == null)) {
            double far = g.squaredDistanceTo(Vec3d.ofBottomCenter(chair));
            if (far < least && !Compat.guarded(world, g.getBlockPos(), who)) {
                least = far;
                best = g;
            }
        }
        return best == null ? null : new Sleeper(world, best, Kind.GOLEM, best.getBlockPos(), Direction.fromRotation(best.bodyYaw), -1, best.getY() - best.getBlockY());
    }

    /** Where the pillow is of the bed that stands there; null if there is none. */
    private static BlockPos head(ServerWorld world, BlockPos at) {
        BlockState s = world.getBlockState(at);
        return !(s.getBlock() instanceof BedBlock) ? null : s.get(BedBlock.PART) == BedPart.HEAD ? at.toImmutable() : at.offset(s.get(BedBlock.FACING));
    }

    /** Somebody who dreams a dream of their own just now; null if they do not. */
    private static ServerPlayerEntity friend(ServerWorld world, java.util.UUID id) {
        ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(id);
        return p != null && com.windykindy49.dreamrift.core.SleepManager.isDreaming(p) && !QuietWorld.is(p.getWorld()) ? p : null;
    }

    /** One's own bed, and nobody in it: then one watches over oneself. */
    static Sleeper own(ServerWorld world, BlockPos chair, ServerPlayerEntity who) {
        BlockPos home = who.getSpawnPointDimension() == world.getRegistryKey() ? who.getSpawnPointPosition() : null;
        BlockPos head = home == null || home.getSquaredDistance(chair) > (BY + 1.2) * (BY + 1.2) + 1.0 ? null : head(world, home);
        BlockState bed = head == null ? null : world.getBlockState(head);
        return bed == null || !(bed.getBlock() instanceof BedBlock) || bed.get(BedBlock.OCCUPIED) || Compat.guarded(world, head, who) ? null : new Sleeper(world, who.getUuid(), who.getGameProfile().getName(), Kind.SELF, head, bed);
    }

    /** Whether it is somebody who plays here themselves. */
    private boolean plays() {
        return this.kind == Kind.SELF || this.kind == Kind.FRIEND;
    }

    // ------------------------------------------------------------------------------------------------ in the waking world

    @Override
    int stage() {
        return switch (this.kind) {
            case BABY -> 0;
            case FRIEND, GOLEM -> 2;
            case SELF -> 3;
            default -> 1;
        };
    }

    /** There is no end to it, but that they wake. */
    @Override
    boolean endless() {
        return this.kind == Kind.SELF;
    }

    @Override
    boolean slept() {
        return this.kind == Kind.FRIEND && this.duty.hour() >= FRIENDLY;
    }

    @Override
    Hours.Night night() {
        return this.kind == Kind.BABY ? Hours.Night.CRADLE : Hours.Night.SLEEPER;
    }

    @Override
    void declines(ServerWorld from, ServerPlayerEntity who) {
        if (this.plays()) {
            this.says(from, who, "not_yet." + (this.kind == Kind.SELF ? "self" : "friend"));
            return;
        }
        if (this.kind == Kind.GOLEM) {
            from.playSound(null, this.home, net.minecraft.sound.SoundEvents.ENTITY_IRON_GOLEM_REPAIR, SoundCategory.NEUTRAL, 0.5F, 0.6F);
            who.sendMessage(net.minecraft.text.Text.translatable("chat.type.text", this.name, net.minecraft.text.Text.translatable("quiet.dreamrift.not_yet.golem")), false);
            return;
        }
        Entity e = from.getEntity(this.id);
        if (e instanceof VillagerEntity v) {
            // (in his sleep)
            from.playSound(null, v.getBlockPos(), QuietThings.MUMBLES, SoundCategory.NEUTRAL, 0.8F, 0.95F + from.random.nextFloat() * 0.1F);
            who.sendMessage(net.minecraft.text.Text.translatable("chat.type.text", v.getDisplayName(), net.minecraft.text.Text.translatable("quiet.dreamrift.not_yet.villager")), false);
        } else if (e instanceof CatEntity c) {
            from.playSound(null, c.getBlockPos(), net.minecraft.sound.SoundEvents.ENTITY_CAT_PURREOW, SoundCategory.NEUTRAL, 0.7F, 0.8F);
        }
    }

    @Override
    void enough(ServerWorld from, ServerPlayerEntity who) {
        if (this.plays()) {
            this.says(from, who, "enough." + (this.kind == Kind.SELF ? "self" : "friend"));
            return;
        }
        Entity e = from.getEntity(this.id);
        if (e instanceof VillagerEntity v) {
            from.playSound(null, v.getBlockPos(), v.isBaby() ? QuietThings.WHIMPER : QuietThings.MUMBLES, SoundCategory.NEUTRAL, 0.8F, 0.95F + from.random.nextFloat() * 0.1F);
            if (!v.isBaby()) {
                who.sendMessage(net.minecraft.text.Text.translatable("chat.type.text", v.getDisplayName(), net.minecraft.text.Text.translatable("quiet.dreamrift.enough.villager")), false);
            }
        } else {
            this.declines(from, who);
        }
    }

    private void says(ServerWorld from, ServerPlayerEntity to, String what) {
        from.playSound(null, this.home, QuietThings.MUMBLES, SoundCategory.NEUTRAL, 0.8F, 0.95F + from.random.nextFloat() * 0.1F);
        to.sendMessage(net.minecraft.text.Text.translatable("chat.type.text", this.name, net.minecraft.text.Text.translatable("quiet.dreamrift." + what)), false);
    }

    @Override
    boolean still(ServerWorld from) {
        if (this.kind == Kind.SELF) {
            return !Ground.lies(from, this.home) || from.getBlockState(this.home).getBlock() instanceof BedBlock && !from.getBlockState(this.home).get(BedBlock.OCCUPIED);
        }
        if (this.kind == Kind.FRIEND) {
            return friend(from, this.id) != null;
        }
        Entity e = from.getEntity(this.id);
        // (whose piece of the world is not there just now is asleep there)
        return e == null ? !from.shouldTickEntity(this.home) : e.isAlive() && asleep(e);
    }

    /** He has never slept in his life, and does not know how that is done; it does itself. */
    @Override
    void begins(ServerWorld from) {
        if (this.kind == Kind.GOLEM && from.getEntity(this.id) instanceof MobEntity m) {
            Slumber.sleep(m, 200);
            from.playSound(null, this.home, QuietThings.IRON_NODS, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        }
    }

    @Override
    void keep(ServerWorld from) {
        if (from.getEntity(this.id) instanceof MobEntity m) {
            // (whoever has slid off their pillow is laid right again)
            m.getSleepingPosition().ifPresent(bed -> {
                double x = bed.getX() + 0.5, y = bed.getY() + 0.6875, z = bed.getZ() + 0.5;
                if (m.isSleeping() && m.squaredDistanceTo(x, y, z) > 0.01) {
                    m.getNavigation().stop();
                    m.setVelocity(Vec3d.ZERO);
                    m.refreshPositionAfterTeleport(x, y, z);
                }
            });
            m.addStatusEffect(new StatusEffectInstance(ModEffects.SLEEP, 160, 0, false, false, false));
            m.addStatusEffect(new StatusEffectInstance(ModEffects.DEEP_SLEEP, 160, 0, false, false, false));
        }
    }

    @Override
    void leave(ServerWorld from, boolean well) {
        if (this.kind == Kind.FRIEND) {
            ServerPlayerEntity p = friend(from, this.id);
            if (p != null && !well) {
                com.windykindy49.dreamrift.core.SleepManager.wake(p, com.windykindy49.dreamrift.core.SleepManager.Wake.WOKEN, 0.0F, null);
            } else if (well && this.duty.won) {
                Quiet.unwearied(from.getServer(), this.id);
            }
        }
        if (this.plays()) {
            return;
        }
        if (from.getEntity(this.id) instanceof MobEntity m) {
            m.removeStatusEffect(ModEffects.DEEP_SLEEP);
            m.removeStatusEffect(ModEffects.SLEEP);
            if (well && this.duty.won) {
                Restless.rests(m);
                if (m instanceof net.minecraft.entity.passive.IronGolemEntity g && this.by != null) {
                    Restless.goesWith(g, this.by);
                }
            } else if (!well) {
                Slumber.rouse(m);
                if (m instanceof CatEntity c) {
                    c.setInSleepingPose(false);
                }
            }
        }
    }

    /** A child leaves its rattle, a smith the felt he stands on, a cat the cushion of whoever is on duty: the first time always, and now and then again. */
    @Override
    void gives(ServerPlayerEntity to, com.windykindy49.dreamrift.core.Dreamer d) {
        if (this.by == null) {
            this.by = to.getUuid();
        }
        if (this.kind == Kind.FRIEND) {
            Quiet.unwearied(to.getServer(), to.getUuid());
            QuietLearn.grant(to, "friend");
            return;
        }
        if (this.duty.from() != null && this.duty.from().getEntity(this.id) instanceof VillagerEntity v && Restless.badly(v)) {
            QuietLearn.grant(to, "rested");
        }
        net.minecraft.item.Item what = switch (this.kind) {
            case BABY -> QuietGear.RATTLE;
            case SMITH -> QuietGear.FELT;
            case CAT -> QuietThings.CAT_POST_ITEM;
            case GOLEM -> QuietThings.PLUSH_ITEM;
            default -> null;
        };
        if (what != null) {
            String had = "gift." + this.kind.name().toLowerCase(java.util.Locale.ROOT);
            NbtCompound own = Quiet.data(d);
            if (!own.getBoolean(had) || to.getRandom().nextInt(4) == 0) {
                own.putBoolean(had, true);
                Quiet.owes(to, new net.minecraft.item.ItemStack(what));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ on the island

    @Override
    void prepare(Island land, ServerWorld from) {
        if (this.colour < 0) {
            return;
        }
        // the bed is one that can be rocked: what stands there is only its shape
        BlockState bed = QuietThings.BED.getDefaultState().with(BedBlock.FACING, this.facing);
        land.put(this.home, bed.with(BedBlock.PART, BedPart.HEAD));
        land.put(this.home.offset(this.facing.getOpposite()), bed.with(BedBlock.PART, BedPart.FOOT));
    }

    @Override
    int[] goals(Island land) {
        List<BlockPos> lies = new ArrayList<>(List.of(land.here));
        if (this.colour >= 0) {
            lies.add(land.here.offset(this.facing.getOpposite()));
        }
        List<Integer> out = new ArrayList<>();
        for (BlockPos p : lies) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos q = p.add(dx, 0, dz);
                    int at = land.index(q);
                    if (at >= 0 && !lies.contains(q) && !out.contains(at) && !(this.kind == Kind.GOLEM && q.equals(land.here.offset(this.facing)))) {
                        out.add(at);
                    }
                }
            }
        }
        if (this.kind == Kind.CAT) {
            out.add(land.index(land.here));
        }
        return out.stream().mapToInt(Integer::intValue).toArray();
    }

    @Override
    void enter(ServerWorld into) {
        BlockPos here = this.duty.island.here;
        Vec3d at = Vec3d.ofBottomCenter(here).add(0.0, this.lie, 0.0);
        if (this.colour >= 0) {
            at = at.add(this.facing.getOffsetX() * -0.5, 0.0, this.facing.getOffsetZ() * -0.5);
        }
        this.shown = new WardEntity(QuietThings.WARD, into);
        this.shown.is(this.kind.shown, this.looks, this.colour, this.facing);
        this.shown.refreshPositionAndAngles(at.x, at.y, at.z, this.facing.asRotation(), 0.0F);
        this.shown.ward = this;
        into.spawnEntity(this.shown);
        this.show();
    }

    private void show() {
        this.shown.depth(this.depth / 100.0F);
        this.shown.cover(this.kind == Kind.GOLEM ? this.rust : this.cover);
    }

    /** How sharp their ears are at this moment. */
    private float ear() {
        float ear = this.kind.ear;
        if (this.kind == Kind.SMITH) {
            ear *= this.snores() ? 0.12F : 1.3F;
        } else if (this.kind == Kind.CAT && this.nap < 0) {
            ear *= 1.5F;
        }
        return ear * this.duty.sharper();
    }

    /** A smith snores for ten seconds or so, and for seven or eight he does not. */
    boolean snores() {
        return this.snore > 0;
    }

    @Override
    void hears(float loud, Vec3d at) {
        float harm = loud * this.ear();
        this.lose(harm);
        if (harm > 0.35F) {
            this.calm = 0;
        }
        if (harm > 1.8F) {
            this.shown.stir();
            this.duty.world.playSound(null, this.shown.getBlockPos(), QuietThings.STIRS, SoundCategory.NEUTRAL, 0.6F, this.voice());
            if (this.colour >= 0 && this.cover < 3 && this.duty.world.random.nextInt(harm > 6.0F ? 2 : 4) == 0) {
                this.cover++;
            }
        }
    }

    /** How high the voice of this one is. */
    private float voice() {
        return switch (this.kind) {
            case BABY -> 1.45F;
            case CAT -> 1.9F;
            case SMITH -> 0.86F;
            case GOLEM -> 0.5F;
            default -> 1.0F;
        } * (0.95F + this.duty.world.random.nextFloat() * 0.1F);
    }

    private void lose(double much) {
        this.depth = (float)MathHelper.clamp(this.depth - much, 0.0, 100.0);
    }

    @Override
    void soothed(float much) {
        this.lose(-much);
    }

    @Override
    public void beset(float harm) {
        this.calm = 0;
        // (a child sleeps soundly, whoever bends over it)
        this.lose(this.kind == Kind.BABY ? harm * this.kind.ear : harm);
    }

    @Override
    public void struck() {
        this.hears(18.0F, this.head());
    }

    /** Nobody sleeps as deep after that as they did before. */
    @Override
    void crowed(int time, int of) {
        this.calm = 0;
        this.depth = time >= of ? 0.0F : Math.min(this.depth - 18.0F, 100.0F * (of - time) / of - 6.0F);
        this.depth = MathHelper.clamp(this.depth, time >= of ? 0.0F : 5.0F, 100.0F);
        this.shown.stir();
        this.bare(1);
        this.duty.world.playSound(null, this.shown.getBlockPos(), QuietThings.STIRS, SoundCategory.NEUTRAL, 0.8F, this.voice());
    }

    /** Takes the blanket down by so much, if there is one. */
    @Override
    void bare(int by) {
        this.cover = MathHelper.clamp(this.cover + by, 0, this.colour < 0 ? 0 : 3);
    }

    // ---- somebody of iron

    /** He turns over, and the house turns with him: whatever stands on the floor is thrown up, whoever stands guard falls over if there is nothing soft under them. Only who is in the air just then has been cleverer. */
    private void turnsOver() {
        ServerWorld world = this.duty.world;
        Vec3d at = this.shown.getPos();
        this.shown.stir();
        this.lose(-3.0);
        world.playSound(null, at.x, at.y, at.z, QuietThings.IRON_TURNS, SoundCategory.NEUTRAL, 3.0F, 0.95F + world.random.nextFloat() * 0.1F);
        if (!this.duty.inside().isEmpty()) {
            com.windykindy49.dreamrift.bed.BedNet.shakes(this.duty.inside().get(0), 1.0F, at);
        }
        for (ServerPlayerEntity p : this.duty.inside()) {
            if (p.isOnGround() && p.squaredDistanceTo(at) < FAR * FAR * 2.0) {
                p.addVelocity((world.random.nextDouble() - 0.5) * 0.16, 0.52, (world.random.nextDouble() - 0.5) * 0.16);
                p.velocityModified = true;
            } else if (!p.isOnGround()) {
                QuietLearn.grant(p, "leapt");
            }
        }
        for (MobEntity e : new ArrayList<>(this.duty.foes.values())) {
            if (e.isOnGround() && e.squaredDistanceTo(at) < FAR * FAR && e instanceof NightComer c && c.stride() != null && c.stride().how() != Stride.SEEPS) {
                c.stride().thrown(this.duty.island);
                e.addVelocity((world.random.nextDouble() - 0.5) * 0.3, 0.42, (world.random.nextDouble() - 0.5) * 0.3);
                e.velocityModified = true;
            }
        }
        BlockPos here = this.duty.island.here;
        for (BlockPos p : BlockPos.iterate(here.add(-FAR, -5, -FAR), here.add(FAR, 7, FAR))) {
            BlockState s = world.getBlockState(p);
            if (s.isIn(com.windykindy49.dreamrift.guard.Muster.GUARDS) && !soft(world.getBlockState(p.down())) && !com.windykindy49.dreamrift.guard.Foes.down(world, p)) {
                com.windykindy49.dreamrift.guard.Foes.knock(world, p, TOPPLED);
                world.playSound(null, p, QuietThings.CLATTER, SoundCategory.BLOCKS, 0.8F, 0.8F);
            } else if (world.random.nextInt(36) == 0 && !s.isAir() && world.getBlockState(p.up()).isAir() && s.isSideSolidFullSquare(world, p, Direction.UP)) {
                world.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(net.minecraft.particle.ParticleTypes.BLOCK, s), p.getX() + 0.5, p.getY() + 1.05, p.getZ() + 0.5, 4, 0.3, 0.05, 0.3, 0.1);
            }
        }
    }

    private static boolean soft(BlockState s) {
        return s.isIn(net.minecraft.registry.tag.BlockTags.DAMPENS_VIBRATIONS) || s.isIn(net.minecraft.registry.tag.BlockTags.WOOL) || s.isOf(net.minecraft.block.Blocks.HAY_BLOCK) || s.isOf(net.minecraft.block.Blocks.SLIME_BLOCK);
    }

    /** Water does him no good: where it bursts at his feet he rusts, and that itches. */
    @Override
    boolean splashed(Vec3d at) {
        if (this.kind != Kind.GOLEM || at.squaredDistanceTo(this.shown.getPos()) > 2.3 * 2.3) {
            return false;
        }
        this.calm = 0;
        this.rust = Math.min(3, this.rust + 1);
        this.lose(RUSTS);
        this.duty.world.playSound(null, this.shown.getBlockPos(), QuietThings.RUSTS, SoundCategory.NEUTRAL, 0.9F, 0.95F + this.duty.world.random.nextFloat() * 0.1F);
        return true;
    }

    // ---- five minutes more

    @Override
    boolean dozes() {
        return this.kind != Kind.BABY;
    }

    /** What they say into the pillow is heard by whoever watches there, and by nobody else. */
    @Override
    void mumbles(int had) {
        this.duty.world.playSound(null, this.shown.getBlockPos(), this.kind == Kind.CAT ? net.minecraft.sound.SoundEvents.ENTITY_CAT_PURREOW : QuietThings.MUMBLES, SoundCategory.NEUTRAL, 0.9F, this.voice());
        net.minecraft.text.Text words = net.minecraft.text.Text.translatable("quiet.dreamrift.five." + (this.kind == Kind.CAT ? "cat" : this.kind == Kind.GOLEM ? "golem" : had == 0 ? "first" : "again." + Math.floorMod(had - 1, 4)));
        this.duty.inside().forEach(p -> p.sendMessage(net.minecraft.text.Text.translatable("chat.type.text", this.name, words), false));
    }

    /** The blanket over their head, and off again; but it is not the sleep it was, and lighter every time. */
    @Override
    void dozesOff(int time) {
        this.bare(-9);
        this.depth = Math.min(this.depth, Math.max(46.0F, 76.0F - 4.0F * time));
        this.calm = 0;
        this.shown.stir();
        this.duty.world.playSound(null, this.shown.getBlockPos(), QuietThings.TUCK, SoundCategory.NEUTRAL, 0.8F, 0.9F);
    }

    @Override
    Vec3d chest() {
        Vec3d at = this.shown.getPos();
        if (this.kind == Kind.GOLEM) {
            return at.add(this.facing.getOffsetX() * 0.55, 1.05, this.facing.getOffsetZ() * 0.55);
        }
        return this.colour < 0 ? at.add(0.0, 0.32, 0.0) : at.add(this.facing.getOffsetX() * (this.kind == Kind.BABY ? 0.36 : 0.22), this.kind == Kind.BABY ? 0.36 : 0.52, this.facing.getOffsetZ() * (this.kind == Kind.BABY ? 0.36 : 0.22));
    }

    @Override
    void tended(ServerPlayerEntity by, int ticks) {
        if (this.duty.pressed()) {
            // (there is something on top of them)
            return;
        }
        if (this.rust > 0) {
            // with a sleeve, till he shines again
            this.shown.tend(1);
            if (this.tuck == 0) {
                this.duty.world.playSound(null, this.shown.getBlockPos(), QuietThings.POLISHES, SoundCategory.PLAYERS, 0.8F, 0.95F + this.duty.world.random.nextFloat() * 0.1F);
            }
            if (++this.tuck >= TUCKS) {
                this.tuck = 0;
                this.rust = 0;
                this.lose(-TUCKED);
                QuietLearn.grant(by, "polished");
            }
            return;
        }
        if (this.cover > 0 && this.colour >= 0) {
            this.shown.tend(1);
            if (this.tuck == 0) {
                this.duty.world.playSound(null, this.shown.getBlockPos(), QuietThings.TUCK, SoundCategory.PLAYERS, 0.7F, 0.95F + this.duty.world.random.nextFloat() * 0.1F);
            }
            if (++this.tuck >= TUCKS) {
                this.tuck = 0;
                this.cover = 0;
                this.lose(-TUCKED);
                QuietLearn.grant(by, "tucked");
            }
            return;
        }
        this.tuck = 0;
        this.rocking = true;
        this.shown.tend(2);
        this.lose(-ROCKED / 20.0);
        if (this.cry >= 0) {
            this.cry = Math.max(-1, this.cry - 3);
        }
        if (ticks % 34 == 4 && this.colour >= 0) {
            this.duty.world.playSound(null, this.shown.getBlockPos(), QuietThings.ROCK, SoundCategory.PLAYERS, 0.5F, 0.94F + this.duty.world.random.nextFloat() * 0.12F);
        }
    }

    @Override
    void tick() {
        Random random = this.duty.world.random;
        this.calm++;
        if (this.calm > CALM && !this.duty.pressed()) {
            this.lose(-MENDS / 20.0 * (this.cover == 0 ? 1.0 : 0.4) * (this.duty.more == 0 ? 1.0 : 0.6));
        }
        if (this.cover >= 2) {
            this.lose(COLD / 20.0 * (this.cover - 1));
        }
        if (this.rust > 0) {
            // (it itches)
            this.lose(COLD / 20.0 * this.rust);
        }
        if (!this.rocking) {
            this.shown.tend(0);
        }
        this.rocking = false;
        switch (this.kind) {
            case BABY -> {
                // once an hour, somewhere in the middle of it, it whimpers, till it is rocked
                if (this.duty.strikes(25)) {
                    this.cry = 200;
                }
                if (this.cry >= 0) {
                    this.lose(WHIMPERS / 20.0);
                    if (this.duty.ticks % 46 == 0) {
                        this.duty.world.playSound(null, this.shown.getBlockPos(), QuietThings.WHIMPER, SoundCategory.NEUTRAL, 0.8F, 1.0F);
                    }
                }
            }
            case SMITH -> {
                if (--this.snore < -150) {
                    this.snore = 200 + random.nextInt(60);
                }
            }
            case CAT -> {
                // sleeps by fits and starts: for a few seconds now and then all but awake
                if (this.nap < 0) {
                    this.nap = ++this.nap == 0 ? 500 + random.nextInt(500) : this.nap;
                } else if (--this.nap <= 0) {
                    this.nap = -60;
                }
            }
            case GOLEM -> {
                if (--this.turns == 34) {
                    // he draws himself up: whoever hears that takes hold of something, or leaps in time
                    this.duty.world.playSound(null, this.shown.getBlockPos(), QuietThings.IRON_GROANS, SoundCategory.NEUTRAL, 2.0F, 0.95F + random.nextFloat() * 0.1F);
                } else if (this.turns <= 0) {
                    this.turns = TURNS + random.nextInt(Math.max(1, AND_TURNS));
                    this.turnsOver();
                }
            }
            default -> {
            }
        }
        this.shown.mood(this.cry >= 0 ? WardEntity.WHIMPERS : this.snores() ? WardEntity.SNORES : this.nap < 0 || this.kind == Kind.GOLEM && this.turns < 34 ? WardEntity.HALF : WardEntity.SLEEPS);
        this.show();
    }

    @Override
    float left() {
        return this.depth / 100.0F;
    }
}
