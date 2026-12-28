package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.Onirite;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.DreamEaterEntity;
import com.windykindy49.dreamrift.forge.ForgeEffects;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.plane.NestRun;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModTags;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * What somebody with one's own face does about one while nothing has been settled between them. None of it is said aloud, and none of it is a scene: of
 * the dreams brought from the plane a tenth is not there in the morning; in the upper reaches somebody goes the way one went, half a minute after, and
 * what one has let fall there is picked up; and when the Dream Eater is at half its life he steps out on the round floor and fights, dressed as one is
 * dressed. When it has been settled ({@link Waking#passed}) nothing is missing, what one let fall lies by the bed in the morning, and he fights at
 * one's side.
 */
public final class Hindrance {
    /** How many of a hundred dreams gathered on the plane are not there in the morning. */
    public static int TITHE = 10;
    /** How many of them step out in one fight with the Dream Eater, at the most; and what part of its life the Eater has left when they do. */
    public static int FIGHT_MOST = 2;
    public static float STEPS_OUT = 0.5F;
    /** So many ticks after one he goes where one went; and so long a thing must have lain there before he takes it for lost. */
    public static int BEHIND = 600, LOST = 300;
    /** How long he is not to be seen after one has looked at him closely, or come near him, in ticks. */
    public static int SHY = 1600;
    /** How near one can come to him, how near anything lies that he picks up, and how many things he keeps. */
    static final double NEAR = 16.0, REACH = 2.6;
    static final int KEEPS = 54;

    /** Where one was at a moment, and how. */
    private record Spot(int tick, Vec3d at, float yaw, float pitch, int how) {
    }

    private static final class Trail {
        final ArrayDeque<Spot> spots = new ArrayDeque<>();
        WakingDoubleEntity he;
        int shy, watched, stoops;
        double stride;
    }

    private static final Map<UUID, Trail> TRAILS = new HashMap<>();
    /** Who has stepped out in which fight. */
    private static final Map<NestRun, List<WakingDoubleEntity>> OUT = new HashMap<>();

    private Hindrance() {
    }

    static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            TRAILS.clear();
            OUT.clear();
        });
    }

    private static boolean between(Dreamer d) {
        return Waking.open(d);
    }

    // ------------------------------------------------------------------------------------------------ the tenth part

    /** A dream has been gathered. Only what is gathered on the plane is counted here. */
    public static void gathered(ServerPlayerEntity player, Dreamer d) {
        if (between(d) && Plane.is(player.getWorld())) {
            NbtCompound n = WakingData.of(d);
            n.putInt("gathered", n.getInt("gathered") + 1);
        }
    }

    /** The sleep is over. Of what was gathered on the plane in it and put away in vials a tenth is gone: to the last dream a tenth, what is left over is counted on. */
    public static void tithe(ServerPlayerEntity player, Dreamer d, boolean lost) {
        NbtCompound had = WakingData.peek(d);
        int gathered = had.getInt("gathered");
        had.remove("gathered");
        if (gathered <= 0 || lost || !between(d) || Waking.passed(d)) {
            return;
        }
        PlayerInventory inv = player.getInventory();
        int fresh = 0;
        for (int i = 0; i < inv.size(); i++) {
            fresh += inv.getStack(i).getItem() instanceof DreamVialItem ? DreamVialItem.fresh(inv.getStack(i)) : 0;
        }
        NbtCompound n = WakingData.of(d);
        int due = n.getInt("titheRest") + Math.min(gathered, fresh) * TITHE, take = due / 100;
        n.putInt("titheRest", due % 100);
        for (int i = 0; i < inv.size() && take > 0; i++) {
            ItemStack vial = inv.getStack(i);
            int of = vial.getItem() instanceof DreamVialItem ? Math.min(take, DreamVialItem.fresh(vial)) : 0;
            if (of > 0) {
                DreamVialItem.setDreams(vial, DreamVialItem.dreams(vial) - of);
                vial.getNbt().putInt("Fresh", DreamVialItem.fresh(vial) - of);
                n.putInt("tithe", n.getInt("tithe") + of);
                take -= of;
                WakingBook.mark(d, WakingBook.HINDERED);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ whoever goes one's way after one

    static void tick(MinecraftServer server) {
        OUT.entrySet().removeIf(e -> {
            boolean over = e.getKey().phase() != NestRun.FIGHT || e.getKey().eater() == null || e.getKey().eater().isRemoved();
            if (over) {
                e.getValue().stream().filter(he -> !he.isRemoved()).forEach(WakingDoubleEntity::apart);
            }
            return over;
        });
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            Dreamer d = DreamerState.peek(server, p.getUuid());
            Trail t = TRAILS.get(p.getUuid());
            if (d == null || !d.asleep || !between(d) || p.isSpectator() || !Plane.is(p.getWorld()) || PlaneField.zone(p.getX(), p.getZ()) < 2 || NestRun.inside(p)) {
                if (t != null) {
                    gone(t);
                    TRAILS.remove(p.getUuid());
                }
                continue;
            }
            if (t == null) {
                t = new Trail();
                TRAILS.put(p.getUuid(), t);
            }
            follow(server, p, d, t);
        }
    }

    private static void gone(Trail t) {
        if (t.he != null && !t.he.isRemoved()) {
            t.he.apart();
        }
        t.he = null;
    }

    private static void follow(MinecraftServer server, ServerPlayerEntity p, Dreamer d, Trail t) {
        int now = server.getTicks();
        Spot last = t.spots.peekLast();
        if (last != null && last.at.squaredDistanceTo(p.getPos()) > 36.0) {
            // carried off by something: the way is broken off here, and nobody comes after one over that
            t.spots.clear();
            gone(t);
        }
        t.spots.add(new Spot(now, p.getPos(), p.getYaw(), p.getPitch(), (p.isSneaking() ? Track.SNEAKS : 0) | (p.isSprinting() ? Track.RUNS : 0) | (p.isOnGround() ? 0 : Track.AIR) | (p.hasVehicle() || p.getAbilities().flying || p.isFallFlying() || p.isTouchingWater() ? Track.USES : 0)));
        while (t.spots.size() > 1 && t.spots.peekFirst().tick < now - BEHIND) {
            t.spots.poll();
        }
        Spot then = t.spots.peekFirst();
        if (t.shy > 0) {
            t.shy--;
            return;
        }
        // he goes on foot: where one flew or was carried he is not
        if (then.tick > now - BEHIND || (then.how & Track.USES) != 0) {
            gone(t);
            return;
        }
        ServerWorld world = p.getServerWorld();
        double far = then.at.distanceTo(p.getPos());
        if (t.he == null || t.he.isRemoved()) {
            if (far < NEAR * 1.6 || far > 90.0 || (then.how & Track.AIR) != 0 || !world.shouldTickEntity(BlockPos.ofFloored(then.at)) || Noticing.inSight(p, DayOff.about(then.at.add(0.0, 0.9, 0.0)))) {
                return;
            }
            t.he = WakingDoubleEntity.of(p, world, (self, w) -> { });
            t.he.at(then.at, then.yaw, then.pitch);
            t.watched = 0;
            world.spawnEntity(t.he);
            return;
        }
        // one has turned round and looks, or comes back: there is somebody there a moment longer, and then there is not
        boolean seen = Noticing.inSight(p, t.he.getBoundingBox()) && p.getRotationVec(1.0F).dotProduct(t.he.getEyePos().subtract(p.getEyePos()).normalize()) > 0.985;
        t.watched = seen ? t.watched + 1 : Math.max(0, t.watched - 1);
        if (far < NEAR || t.he.getPos().distanceTo(p.getPos()) < NEAR || t.watched > 46) {
            gone(t);
            t.shy = SHY;
            return;
        }
        if (seen && t.watched > 10) {
            WakingBook.mark(d, WakingBook.HINDERED);
            // he stands and looks back
            t.he.face(p.getEyePos(), 9.0F);
            return;
        }
        if (t.stoops > 0) {
            if (--t.stoops == 0) {
                t.he.crouch(false);
            }
            return;
        }
        Vec3d before = t.he.getPos();
        t.he.at(then.at, then.yaw, then.pitch);
        t.he.crouch((then.how & Track.SNEAKS) != 0);
        t.he.setSprinting((then.how & Track.RUNS) != 0);
        t.stride += then.at.subtract(before).horizontalLength();
        if (t.stride > 1.8) {
            t.stride = 0.0;
            t.he.step(then.at, 0.5F);
        }
        if (now % 10 == 0) {
            // he stoops once for all that lies there: what lay beside the first thing would be behind him by the time he has straightened up
            Vec3d at = null;
            for (ItemEntity item : world.getEntitiesByClass(ItemEntity.class, t.he.getBoundingBox().expand(REACH, 1.6, REACH), i -> lost(world, i, p))) {
                if (keep(d, item.getStack())) {
                    WakingBook.mark(d, WakingBook.HINDERED);
                    at = item.getPos();
                    item.discard();
                }
            }
            if (at != null) {
                t.he.crouch(true);
                t.he.swing();
                t.stoops = 16;
                world.playSound(null, at.x, at.y, at.z, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.25F, 1.3F);
            }
        }
    }

    /** What this one has let fall, has lain there for a while, and nobody is near who might want it. */
    private static boolean lost(ServerWorld world, ItemEntity item, ServerPlayerEntity p) {
        return item.isAlive() && item.getItemAge() >= LOST && item.getOwner() == p && world.getPlayers().stream().noneMatch(o -> !o.isSpectator() && o.squaredDistanceTo(item) < 10.0 * 10.0);
    }

    static boolean keep(Dreamer d, ItemStack stack) {
        NbtCompound n = WakingData.of(d);
        NbtList kept = n.getList("kept", NbtElement.COMPOUND_TYPE);
        ItemStack left = stack.copy();
        for (int i = 0; i < kept.size() && !left.isEmpty(); i++) {
            ItemStack had = ItemStack.fromNbt(kept.getCompound(i));
            int room = ItemStack.canCombine(had, left) ? had.getMaxCount() - had.getCount() : 0;
            if (room > 0) {
                had.increment(Math.min(room, left.getCount()));
                left.decrement(Math.min(room, left.getCount()));
                kept.set(i, had.writeNbt(new NbtCompound()));
            }
        }
        if (!left.isEmpty()) {
            if (kept.size() >= KEEPS) {
                return false;
            }
            kept.add(left.writeNbt(new NbtCompound()));
        }
        n.put("kept", kept);
        return true;
    }

    /** He gives back what he has picked up, once there is nothing between them any more; or if this chapter is not to be there at all. */
    private static boolean gives(Dreamer d) {
        return Waking.passed(d) || Waking.ON == 0;
    }

    /** What can lie about in the waking world lies by the bed in the morning; the rest is put by for the next dream. */
    static void onWake(ServerPlayerEntity player, Dreamer d) {
        SecondFace.onWake(player, d);
        NbtList kept = WakingData.peek(d).getList("kept", NbtElement.COMPOUND_TYPE);
        if (kept.isEmpty() || !gives(d)) {
            return;
        }
        NbtCompound n = WakingData.of(d);
        NbtList dreamt = n.getList("backInDreams", NbtElement.COMPOUND_TYPE);
        List<ItemStack> here = new ArrayList<>();
        for (NbtElement e : kept) {
            ItemStack stack = ItemStack.fromNbt((NbtCompound)e);
            if (stack.isIn(ModTags.CROSSES_LAYERS) || stack.isIn(ModTags.PASSES_TO_WAKING) || ForgeEffects.found(stack) || Onirite.carries(player, stack) || !net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).getNamespace().equals("dreamrift")) {
                here.add(stack);
            } else {
                dreamt.add(e.copy());
            }
        }
        n.remove("kept");
        if (!dreamt.isEmpty()) {
            n.put("backInDreams", dreamt);
        }
        for (ItemStack stack : here) {
            lay(player, d, stack);
        }
    }

    /** Something lies on the foot of the bed one has woken in; or, if one did not lie in a bed, at one's feet. */
    static void lay(ServerPlayerEntity player, Dreamer d, ItemStack stack) {
        ServerWorld world = player.getServer().getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
        Vec3d at = player.getPos();
        if (world != null && d.viaBed && world == player.getWorld()) {
            BlockPos pillow = BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ);
            if (world.getBlockState(pillow).getBlock() instanceof net.minecraft.block.BedBlock) {
                BlockPos foot = pillow.offset(world.getBlockState(pillow).get(net.minecraft.block.BedBlock.FACING).getOpposite());
                at = Vec3d.ofBottomCenter(foot).add(0.0, 0.62, 0.0);
            }
        }
        ItemEntity item = new ItemEntity(player.getServerWorld(), at.x, at.y, at.z, stack, 0.0, 0.0, 0.0);
        item.setNeverDespawn();
        item.setPickupDelay(30);
        item.setOwner(player.getUuid());
        player.getServerWorld().spawnEntity(item);
    }

    /** One has fallen asleep: what could not be given back by day is in one's hands. */
    static void onSleep(ServerPlayerEntity player, Dreamer d) {
        NbtCompound n = WakingData.peek(d);
        if (n.contains("backInDreams")) {
            for (NbtElement e : n.getList("backInDreams", NbtElement.COMPOUND_TYPE)) {
                ItemStack stack = ItemStack.fromNbt((NbtCompound)e);
                if (!stack.isEmpty() && !player.getInventory().insertStack(stack)) {
                    player.dropItem(stack, false);
                }
            }
            n.remove("backInDreams");
        }
        n.remove("gathered");
    }

    // ------------------------------------------------------------------------------------------------ beside the Dream Eater

    /** Called every tick of the fight, with those who are on the floor. */
    public static void fight(NestRun run, List<ServerPlayerEntity> prey) {
        DreamEaterEntity eater = run.eater();
        if (Waking.ON == 0 || eater == null || !eater.isAlive() || eater.asleep() || OUT.containsKey(run) || eater.getHealth() > eater.getMaxHealth() * STEPS_OUT) {
            return;
        }
        List<WakingDoubleEntity> out = new ArrayList<>();
        OUT.put(run, out);
        for (ServerPlayerEntity p : prey) {
            Dreamer d = DreamerState.of(p);
            if (!between(d) || !SleepManager.isAsleep(p)) {
                continue;
            }
            boolean friend = Waking.passed(d);
            long same = out.stream().filter(he -> he.mind instanceof DoubleFighter f && f.friend() == friend).count();
            if (same >= FIGHT_MOST) {
                continue;
            }
            BlockPos at = where(run, p.getBlockPos(), friend);
            WakingDoubleEntity he = DoubleFighter.stepOut(run, p, Vec3d.ofBottomCenter(at.up()), friend);
            out.add(he);
            WakingBook.mark(d, "met");
        }
    }

    /** The block of the floor he steps out on: against one on the far side, beyond the Eater; for one, at one's shoulder. Not on the rim, and not by a tooth, as long as there is anywhere else. */
    static BlockPos where(NestRun run, BlockPos one, boolean friend) {
        BlockPos under = one.down();
        LivingEntity eater = run.eater();
        for (int room = 2; room >= 0; room--) {
            int r = room;
            BlockPos at = run.floor().stream().filter(b -> friend ? b.getSquaredDistance(under) < 9.0 : b.getSquaredDistance(under) > 36.0).filter(b -> room(run, b, r))
                .max(Comparator.comparingDouble(b -> friend ? -b.getSquaredDistance(under) + b.getSquaredDistance(eater.getBlockPos()) * 0.2
                    : b.getSquaredDistance(one) - Math.abs(b.getSquaredDistance(eater.getBlockPos()) - 36.0) * 0.3)).orElse(null);
            if (at != null) {
                return at;
            }
        }
        return under;
    }

    /** Whether there is floor for so many blocks every way about this one, and nothing stands on it where he would. */
    private static boolean room(NestRun run, BlockPos b, int r) {
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                if (!run.floor().contains(b.add(dx, 0, dz))) {
                    return false;
                }
            }
        }
        net.minecraft.world.World world = run.eater().getWorld();
        int near = Math.min(1, r);
        return BlockPos.stream(b.add(-near, 1, -near), b.add(near, 2, near)).allMatch(p -> Ground.open(world, p));
    }

    /** For checks: whoever is out in this fight. */
    static List<WakingDoubleEntity> out(NestRun run) {
        return OUT.getOrDefault(run, List.of());
    }

    static String trail(ServerPlayerEntity p) {
        Trail t = TRAILS.get(p.getUuid());
        Spot then = t == null ? null : t.spots.peekFirst();
        return t == null ? "none" : t.spots.size() + " spots, the first " + (p.getServer().getTicks() - then.tick) + " ticks ago at " + then.at + " how " + then.how + ", shy " + t.shy + ", he " + t.he;
    }

    static WakingDoubleEntity behind(ServerPlayerEntity p) {
        Trail t = TRAILS.get(p.getUuid());
        return t == null || t.he == null || t.he.isRemoved() ? null : t.he;
    }

    static void forget(ServerPlayerEntity p) {
        Trail t = TRAILS.remove(p.getUuid());
        if (t != null) {
            gone(t);
        }
    }

    static Box about(Vec3d at) {
        return new Box(at, at).expand(1.0);
    }
}
