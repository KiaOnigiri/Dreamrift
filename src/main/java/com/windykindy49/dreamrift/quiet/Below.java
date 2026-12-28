package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.core.Compat;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SculkShriekerBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.WardenBrain;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

/**
 * He who sleeps under the sculk, up to his chest in it and with his head on his arms. He has no eyes that could be shut, and there is nothing he does not hear: a step, a drop, whoever stands guard, and all that the sculk
 * tells him. When he has been woken it is not over yet. He gets up and looks for whoever has done it, and as long as he does so there is nothing to be watched over there but oneself. If anybody is left when he has given it
 * up he lies down again, and the night goes on from where it stood.
 */
public final class Below extends Ward {
    /** How sharp his ears are beside those of a villager, and how much farther they reach. */
    public static double EAR = 1.6, KEEN = 1.5;
    /** How deep his sleep is when a watch begins, and when he has lain down again, out of a hundred. */
    public static double BEGINS = 74.0, AGAIN = 46.0;
    /** For how long he goes about looking for whoever has woken him, in ticks, and for how much longer each time he has been woken again. */
    public static int SEEKS = 600, AND_SEEKS = 200;
    /** How long the sculk takes to close over him, in ticks; how long it takes him to climb out of it; and how long to dig himself in. The last two are the game's own. */
    private static final int SINKS = 34, CLIMBS = 134, DIGS = 100;

    private final Direction facing;
    private float depth = (float)BEGINS;
    private int calm, listens, purrs;
    private boolean scratched;
    /** For how long he has been up, in ticks: 0 as long as he sleeps; which time it is; himself, as he goes about; and who has been there from the moment he awoke. */
    private int up, times;
    private WardenEntity he;
    private final Set<UUID> hiding = new HashSet<>();

    private Below(ServerWorld from, BlockPos home, Direction facing) {
        super(UUID.nameUUIDFromBytes((from.getRegistryKey().getValue() + " below " + home.asLong()).getBytes(StandardCharsets.UTF_8)), from, home);
        this.facing = facing;
        this.name = EntityType.WARDEN.getName();
    }

    /** The nearest shrieker about a chair that has grown there by itself and calls him: he sleeps under it. */
    static Below by(ServerWorld world, BlockPos chair, ServerPlayerEntity who) {
        BlockPos best = null;
        double least = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.iterate(chair.add(-BY, -2, -BY), chair.add(BY, 2, BY))) {
            double far = p.getSquaredDistance(chair);
            if (far < least && calls(world.getBlockState(p)) && !Compat.guarded(world, p, who)) {
                least = far;
                best = p.toImmutable();
            }
        }
        return best == null ? null : new Below(world, best, lies(world, best, chair));
    }

    private static boolean calls(BlockState s) {
        return s.isOf(Blocks.SCULK_SHRIEKER) && s.get(SculkShriekerBlock.CAN_SUMMON);
    }

    /** Which way he lies: to where there is most room for his arms, and if it is all one, towards the chair. */
    private static Direction lies(ServerWorld world, BlockPos at, BlockPos chair) {
        Direction best = Direction.SOUTH;
        double most = -1000.0;
        for (Direction d : Direction.Type.HORIZONTAL) {
            BlockPos before = at.offset(d);
            Direction side = d.rotateYClockwise();
            double room = 0.0;
            for (BlockPos p : List.of(before, before.offset(side), before.offset(side.getOpposite()), before.offset(d))) {
                room += p.equals(chair) ? -4.0 : world.getBlockState(p).getCollisionShape(world, p).isEmpty() ? 1.0 : 0.0;
            }
            room += ((chair.getX() - at.getX()) * d.getOffsetX() + (chair.getZ() - at.getZ()) * d.getOffsetZ()) * 0.1;
            if (room > most) {
                most = room;
                best = d;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------ in the waking world

    @Override
    int stage() {
        return 4;
    }

    @Override
    Hours.Night night() {
        return Hours.Night.BELOW;
    }

    /** No cock has ever been heard so far down. */
    @Override
    boolean crows() {
        return false;
    }

    @Override
    double keen() {
        return KEEN;
    }

    @Override
    boolean sculk() {
        return true;
    }

    private void says(ServerWorld from, ServerPlayerEntity to, String what) {
        from.playSound(null, this.home, QuietMore.WARDEN_TURNS, SoundCategory.NEUTRAL, 1.0F, 0.95F + from.random.nextFloat() * 0.1F);
        to.sendMessage(Text.translatable("chat.type.text", this.name, Text.translatable("quiet.dreamrift." + what + ".warden")), false);
    }

    @Override
    void declines(ServerWorld from, ServerPlayerEntity who) {
        this.says(from, who, "not_yet");
    }

    @Override
    void enough(ServerWorld from, ServerPlayerEntity who) {
        this.says(from, who, "enough");
    }

    @Override
    boolean still(ServerWorld from) {
        return !Ground.lies(from, this.home) || calls(from.getBlockState(this.home));
    }

    /** Whoever has slept so well does not get up for a shriek any more: this one calls nobody from now on. */
    @Override
    void leave(ServerWorld from, boolean well) {
        if (this.duty.won && Ground.lies(from, this.home) && calls(from.getBlockState(this.home))) {
            from.setBlockState(this.home, from.getBlockState(this.home).with(SculkShriekerBlock.CAN_SUMMON, false));
            from.playSound(null, this.home, QuietMore.WARDEN_BREATH, SoundCategory.NEUTRAL, 1.2F, 0.9F);
            from.spawnParticles(ParticleTypes.SCULK_SOUL, this.home.getX() + 0.5, this.home.getY() + 0.7, this.home.getZ() + 0.5, 5, 0.2, 0.1, 0.2, 0.02);
        } else if (!well) {
            from.playSound(null, this.home.down(4), SoundEvents.ENTITY_WARDEN_NEARBY_CLOSEST, SoundCategory.HOSTILE, 3.0F, 0.9F);
        }
    }

    /** What he leaves is his heart, or one that has grown beside it: the first time always, and now and then again. */
    @Override
    void gives(ServerPlayerEntity to, Dreamer d) {
        NbtCompound own = Quiet.data(d);
        if (!own.getBoolean("gift.warden") || to.getRandom().nextInt(4) == 0) {
            own.putBoolean("gift.warden", true);
            Quiet.owes(to, new ItemStack(QuietMore.HEART_ITEM));
        }
    }

    // ------------------------------------------------------------------------------------------------ on the island

    /** Where the shrieker stands he lies himself, and about him the ground is what he sleeps in. */
    @Override
    void prepare(Island land, ServerWorld from) {
        land.put(this.home, Blocks.AIR.getDefaultState());
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos p = this.home.add(dx, -1, dz);
                if (dx * dx + dz * dz <= 5 && (from.getBlockState(p).isIn(BlockTags.SCULK_REPLACEABLE) || dx == 0 && dz == 0)) {
                    land.put(p, Blocks.SCULK.getDefaultState());
                }
            }
        }
    }

    @Override
    int[] goals(Island land) {
        List<Integer> out = new ArrayList<>();
        Direction side = this.facing.rotateYClockwise();
        for (int on = -1; on <= 2; on++) {
            for (int by = -1; by <= 1; by++) {
                // (behind him, on both sides of him, and beyond his hands)
                int at = on == 1 || on == 0 && by == 0 ? -1 : land.index(land.here.offset(this.facing, on).offset(side, by));
                if (at >= 0) {
                    out.add(at);
                }
            }
        }
        return out.stream().mapToInt(Integer::intValue).toArray();
    }

    @Override
    void enter(ServerWorld into) {
        Vec3d at = Vec3d.ofBottomCenter(this.duty.island.here);
        this.shown = new WardEntity(QuietThings.WARD, into);
        this.shown.is(WardEntity.WARDEN, new NbtCompound(), -1, this.facing);
        this.shown.refreshPositionAndAngles(at.x, at.y, at.z, this.facing.asRotation(), 0.0F);
        this.shown.ward = this;
        into.spawnEntity(this.shown);
        this.shown.depth(this.left());
    }

    private float voice() {
        return 0.94F + this.duty.world.random.nextFloat() * 0.12F;
    }

    private void lose(double much) {
        this.depth = (float)MathHelper.clamp(this.depth - much, 0.0, 100.0);
    }

    @Override
    void hears(float loud, Vec3d at) {
        if (this.up > 0) {
            // (then he hears for himself)
            return;
        }
        float harm = (float)(loud * EAR * this.duty.sharper());
        this.lose(harm);
        if (harm < 0.25F) {
            return;
        }
        this.calm = 0;
        if (this.listens <= 0 || harm > 1.5F) {
            this.duty.world.playSound(null, this.shown.getBlockPos(), SoundEvents.ENTITY_WARDEN_TENDRIL_CLICKS, SoundCategory.NEUTRAL, Math.min(2.0F, 0.5F + harm * 0.3F), this.voice());
        }
        this.listens = 22;
        if (harm > 3.0F) {
            this.shown.stir();
            this.duty.world.playSound(null, this.shown.getBlockPos(), QuietMore.WARDEN_TURNS, SoundCategory.NEUTRAL, 1.0F, this.voice());
        }
    }

    @Override
    void soothed(float much) {
        this.lose(-much);
    }

    @Override
    public void beset(float harm) {
        if (this.up == 0) {
            this.calm = 0;
            this.lose(harm);
        }
    }

    @Override
    public void struck() {
        this.hears(18.0F, this.head());
    }

    /** Behind the feelers he likes to be scratched, as anybody does who cannot reach there himself. */
    @Override
    void tended(ServerPlayerEntity by, int ticks) {
        if (this.up > 0 || this.duty.pressed()) {
            return;
        }
        this.scratched = true;
        this.shown.tend(2);
        this.lose(-Sleeper.ROCKED / 20.0);
        if (--this.purrs <= 0) {
            this.purrs = 46;
            this.duty.world.playSound(null, this.shown.getBlockPos(), QuietMore.WARDEN_PURRS, SoundCategory.NEUTRAL, 0.8F, this.voice());
        }
    }

    @Override
    boolean dozes() {
        return true;
    }

    @Override
    void mumbles(int had) {
        this.duty.world.playSound(null, this.shown.getBlockPos(), QuietMore.WARDEN_TURNS, SoundCategory.NEUTRAL, 1.2F, this.voice());
        this.duty.inside().forEach(p -> p.sendMessage(Text.translatable("chat.type.text", this.name, Text.translatable("quiet.dreamrift.five.warden")), false));
    }

    @Override
    void dozesOff(int time) {
        this.depth = Math.min(this.depth, Math.max(46.0F, 76.0F - 4.0F * time));
        this.calm = 0;
        this.shown.stir();
    }

    @Override
    Vec3d chest() {
        return this.shown.getPos().add(this.facing.getOffsetX() * -0.2, 0.86, this.facing.getOffsetZ() * -0.2);
    }

    @Override
    void tick() {
        if (this.up > 0) {
            this.seeks();
            return;
        }
        this.calm++;
        this.listens--;
        if (this.calm > Sleeper.CALM && !this.duty.pressed()) {
            this.lose(-Sleeper.MENDS / 20.0 * (this.duty.more == 0 ? 1.0 : 0.6));
        }
        if (!this.scratched) {
            this.shown.tend(0);
            this.purrs = 0;
        }
        this.scratched = false;
        if (this.depth <= 0.0F) {
            this.wakes();
            return;
        }
        this.shown.mood(this.listens > 0 ? WardEntity.HALF : WardEntity.SLEEPS);
        this.shown.depth(this.left());
    }

    // ------------------------------------------------------------------------------------------------ and awake

    @Override
    boolean up() {
        return this.up > 0;
    }

    /** At which of those ticks he gives it up. */
    private int gives() {
        return SINKS + CLIMBS + SEEKS + AND_SEEKS * (this.times - 1);
    }

    /** The sculk closes over him, and for a moment it is as quiet as it has never been. Whoever came for him has gone from there as fast as they could. */
    private void wakes() {
        this.up = 1;
        this.times++;
        this.hiding.clear();
        this.duty.inside().forEach(p -> this.hiding.add(p.getUuid()));
        this.shown.mood(WardEntity.GONE);
        this.shown.depth(0.0F);
        this.duty.hushes();
        this.duty.world.playSound(null, this.shown.getBlockPos(), QuietMore.WARDEN_SINKS, SoundCategory.HOSTILE, 2.0F, 1.0F);
    }

    private void seeks() {
        ServerWorld world = this.duty.world;
        Vec3d at = this.shown.getPos();
        this.up++;
        this.hiding.retainAll(this.duty.inside().stream().map(Entity::getUuid).collect(Collectors.toSet()));
        if (this.up == SINKS) {
            this.he = EntityType.WARDEN.create(world);
            if (this.he != null) {
                this.he.refreshPositionAndAngles(at.x, at.y, at.z, this.facing.asRotation(), 0.0F);
                this.he.initialize(world, world.getLocalDifficulty(this.shown.getBlockPos()), SpawnReason.TRIGGERED, null, null);
                // (he cannot be got the better of here: only out of the way of)
                this.he.setInvulnerable(true);
                Firm.own(() -> world.spawnEntity(this.he));
            }
        }
        int gives = this.gives();
        if (this.up > SINKS && this.up < gives && (this.he == null || this.he.isRemoved())) {
            // (he has dug himself in of his own accord, or somebody has sent him away)
            this.up = gives + DIGS;
        }
        if (this.up == gives) {
            this.he.getBrain().forget(MemoryModuleType.ATTACK_TARGET);
            this.he.setAiDisabled(true);
            this.he.setVelocity(Vec3d.ZERO);
            this.he.setPose(EntityPose.DIGGING);
            this.he.playSound(SoundEvents.ENTITY_WARDEN_DIG, 5.0F, 1.0F);
        }
        if (this.up >= gives + DIGS) {
            this.settles();
        }
    }

    /** He has found nobody, and lies down again. */
    private void settles() {
        this.away();
        this.up = 0;
        this.calm = 0;
        this.listens = 0;
        this.depth = (float)AGAIN;
        this.shown.mood(WardEntity.SLEEPS);
        this.shown.depth(this.left());
        this.duty.world.playSound(null, this.shown.getBlockPos(), QuietMore.WARDEN_BREATH, SoundCategory.NEUTRAL, 1.4F, 0.9F);
        for (ServerPlayerEntity p : this.duty.inside()) {
            p.removeStatusEffect(StatusEffects.DARKNESS);
            if (this.hiding.contains(p.getUuid())) {
                QuietLearn.grant(p, "hush");
            }
        }
    }

    private void away() {
        if (this.he != null) {
            this.he.discard();
            this.he = null;
        }
    }

    /** Something rattles there: he turns to see what it is, as anybody would. */
    static boolean lured(WardenEntity he, BlockPos to) {
        if (!QuietWorld.is(he.getWorld()) || he.isAiDisabled() || he.getBrain().hasMemoryModule(MemoryModuleType.ATTACK_TARGET)) {
            return false;
        }
        WardenBrain.lookAtDisturbance(he, to);
        return true;
    }

    @Override
    float left() {
        return this.up > 0 ? 0.02F : this.depth / 100.0F;
    }
}
