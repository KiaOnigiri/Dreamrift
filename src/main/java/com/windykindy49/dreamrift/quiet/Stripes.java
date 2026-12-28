package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.strange.NowhereDoorEntity;
import com.windykindy49.dreamrift.guard.watch.HollowGuardEntity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.PersistentState;

/**
 * What those who stand guard have learnt. For every watch that has been kept to its end about the place where one of them stands it has a night more to its name, and at the third, the seventh and the fifteenth there is a stripe
 * for it on a small flag at its foot. With the first it does better what it does; with the second it can do what it could not before; and with the third whoever has set it says, with blue dye or with red, whether it is to go on
 * quietly or grimly. One that is taken up forgets it all, unless whoever takes it up has got the better of the Bogey: their guards remember.
 */
public final class Stripes extends PersistentState {
    /** After how many nights there is a stripe. */
    public static int FIRST = 3, SECOND = 7, THIRD = 15;
    /** How much better one with a stripe does what it does; how much harder one strikes that goes about it grimly; and how much deeper a sleep grows in a second for each that stands by the bed and goes about it quietly. */
    public static double BETTER = 1.2, GRIMMER = 1.5, SOOTHES = 0.06;
    /** What a door does that goes about it grimly to whoever goes through; and a story of that kind, with every page of it, to whoever sits and listens. In halves of a heart. */
    public static double PINCHES = 6.0, SCARES = 2.0;
    public static final int NEITHER = 0, QUIETLY = 1, GRIMLY = 2;
    /** How near the bed one has to stand for that, in blocks; and from how far off one sees the flags. */
    private static final double BY = 7.0, SEEN = 40.0;
    /** Those that are gone by every morning, and get up anew: a suit of armour whose candle is out, and somebody's own shadow. They remember by themselves. */
    private static final Set<String> COME_BACK = Set.of("entity.dreamrift.hollow_guard", "entity.dreamrift.pinned_shadow");
    public static final Identifier FLAGS = Dreamrift.id("quiet_flags");

    /** What one of them has to its name. */
    private static final class Served {
        final UUID owner;
        final String name;
        int nights, road;
        /** When it was taken up; and whether it remembers. */
        long laid;
        boolean keeps;

        Served(UUID owner, String name) {
            this.owner = owner;
            this.name = name;
        }

        static Served read(NbtCompound n) {
            Served s = new Served(n.getUuid("owner"), n.getString("name"));
            s.nights = n.getInt("nights");
            s.road = n.getInt("road");
            s.laid = n.getLong("laid");
            s.keeps = n.getBoolean("keeps");
            return s;
        }

        NbtCompound write() {
            NbtCompound n = new NbtCompound();
            n.putUuid("owner", this.owner);
            n.putString("name", this.name);
            n.putInt("nights", this.nights);
            n.putInt("road", this.road);
            n.putLong("laid", this.laid);
            n.putBoolean("keeps", this.keeps);
            return n;
        }
    }

    private final Map<String, Map<Long, Served>> stand = new HashMap<>();
    /** Those that are in somebody's pocket. */
    private final List<Served> pocket = new ArrayList<>();
    /** What each of those who play has been told of the flags about them. */
    private static final Map<UUID, Integer> TOLD = new HashMap<>();

    private static Stripes of(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(Stripes::read, Stripes::new, "dreamrift_quiet_stripes");
    }

    private static Stripes read(NbtCompound n) {
        Stripes s = new Stripes();
        for (NbtElement e : n.getList("stand", NbtElement.COMPOUND_TYPE)) {
            NbtCompound c = (NbtCompound)e;
            s.stand.computeIfAbsent(c.getString("world"), k -> new HashMap<>()).put(c.getLong("pos"), Served.read(c));
        }
        n.getList("pocket", NbtElement.COMPOUND_TYPE).forEach(e -> s.pocket.add(Served.read((NbtCompound)e)));
        return s;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound n) {
        NbtList stand = new NbtList(), pocket = new NbtList();
        this.stand.forEach((world, there) -> there.forEach((pos, s) -> {
            NbtCompound c = s.write();
            c.putString("world", world);
            c.putLong("pos", pos);
            stand.add(c);
        }));
        this.pocket.forEach(s -> pocket.add(s.write()));
        n.put("stand", stand);
        n.put("pocket", pocket);
        return n;
    }

    private static String key(ServerWorld world) {
        return world.getRegistryKey().getValue().toString();
    }

    // ------------------------------------------------------------------------------------------------ set down, and taken up

    /**
     * Somebody else stands here from now on. If it is one that its owner has had in their pocket, it is the one that has learnt most of those. And if nobody has taken up the one that stood here last, it is the same again: one
     * that goes by itself and has been far from everybody for a while is struck off the roll, and has forgotten nothing by that.
     */
    public static void enters(ServerWorld world, BlockPos pos, UUID owner, String name) {
        Stripes s = of(world.getServer());
        long now = world.getServer().getOverworld().getTime();
        s.pocket.removeIf(p -> !p.keeps && Math.abs(now - p.laid) > 2L);
        Served best = null;
        for (Served p : s.pocket) {
            if (p.owner.equals(owner) && p.name.equals(name) && (best == null || p.nights > best.nights)) {
                best = p;
            }
        }
        Map<Long, Served> there = s.stand.computeIfAbsent(key(world), k -> new HashMap<>());
        Served here = there.get(pos.asLong());
        if (here != null && here.owner.equals(owner) && here.name.equals(name) && (best == null || best.nights <= here.nights)) {
            return;
        }
        if (best != null) {
            s.pocket.remove(best);
            there.put(pos.asLong(), best);
            s.markDirty();
        } else if (there.remove(pos.asLong()) != null) {
            s.markDirty();
        }
    }

    /** It is gone from here. (One that walks about is on the roll at another place a moment later, and the same; so it is remembered for that long in any case.) */
    public static void leaves(ServerWorld world, BlockPos pos) {
        Stripes s = of(world.getServer());
        Map<Long, Served> there = s.stand.get(key(world));
        Served was = there == null ? null : there.remove(pos.asLong());
        if (was != null) {
            was.laid = world.getServer().getOverworld().getTime();
            was.keeps = COME_BACK.contains(was.name) || Muster.won(world.getServer(), was.owner, Muster.Won.BOGEY);
            s.pocket.add(was);
            s.markDirty();
        }
    }

    // ------------------------------------------------------------------------------------------------ what it has learnt

    /** What stands here has to its name. What is only dreamt of on an island has what it has in the waking world; what somebody has brought there along has what it remembers, if it is one that does. */
    private static Served at(ServerWorld world, BlockPos pos) {
        Stripes s = of(world.getServer());
        if (!QuietWorld.is(world)) {
            return s.kept(world, pos);
        }
        Muster.Stand set = Muster.stand(world, pos);
        if (set != null) {
            return s.pocket.stream().filter(p -> p.keeps && p.owner.equals(set.owner()) && p.name.equals(set.name())).max(Comparator.comparingInt(p -> p.nights)).orElse(null);
        }
        Duty d = Duty.at(world, pos.getX());
        ServerWorld from = d == null ? null : d.from();
        Served was = from == null ? null : s.kept(from, d.island.waking(pos));
        // (where one has been taken up that stands there at home, something else may be)
        return was == null || was.name.startsWith("entity.") || world.getBlockState(pos).getBlock().getTranslationKey().equals(was.name) ? was : null;
    }

    private Served kept(ServerWorld world, BlockPos pos) {
        Served s = this.stand.getOrDefault(key(world), Map.of()).get(pos.asLong());
        // (of two doors that belong together one stands on the roll for both)
        GlobalPos g = s != null || this.stand.isEmpty() ? null : NowhereDoorEntity.line(world, pos);
        return g == null ? s : this.stand.getOrDefault(g.getDimension().getValue().toString(), Map.of()).get(g.getPos().asLong());
    }

    private static int stripes(int nights) {
        return nights >= THIRD ? 3 : nights >= SECOND ? 2 : nights >= FIRST ? 1 : 0;
    }

    /** How many stripes whoever stands here has. */
    public static int count(ServerWorld world, BlockPos pos) {
        Served s = Quiet.ON == 0 || pos == null ? null : at(world, pos);
        return s == null ? 0 : stripes(s.nights);
    }

    /** How many times as well as others of its kind it does what it does. */
    public static double better(ServerWorld world, BlockPos pos) {
        return count(world, pos) > 0 ? BETTER : 1.0;
    }

    /** Whether it can do by now what others of its kind cannot. */
    public static boolean knows(ServerWorld world, BlockPos pos) {
        return count(world, pos) > 1;
    }

    private static int road(ServerWorld world, BlockPos pos) {
        Served s = Quiet.ON == 0 || pos == null ? null : at(world, pos);
        return s == null || stripes(s.nights) < 3 ? NEITHER : s.road;
    }

    /** Whether it goes about it quietly: nobody hears it, whoever sleeps near by sleeps the better. */
    public static boolean quietly(ServerWorld world, BlockPos pos) {
        return road(world, pos) == QUIETLY;
    }

    /** Whether it goes about it grimly; and how many times as hard it strikes then. */
    public static boolean grimly(ServerWorld world, BlockPos pos) {
        return road(world, pos) == GRIMLY;
    }

    public static double grim(ServerWorld world, BlockPos pos) {
        return grimly(world, pos) ? GRIMMER : 1.0;
    }

    // ------------------------------------------------------------------------------------------------ after a night, and in it

    /** A watch has been kept to its end: whoever stood guard about the place, and belongs to one of those who watched, has a night more. */
    static void served(ServerWorld from, BlockPos about, Set<UUID> watched) {
        Stripes s = of(from.getServer());
        List<Muster.Stand> all = new ArrayList<>(Muster.about(from, about, Island.REACH));
        Set<Served> had = new HashSet<>();
        all.addAll(NowhereDoorEntity.strays(from, about, Island.REACH));
        for (Muster.Stand g : all) {
            if (!watched.contains(g.owner())) {
                continue;
            }
            GlobalPos line = NowhereDoorEntity.line(from, g.pos());
            Served one = s.stand.computeIfAbsent(line == null ? key(from) : line.getDimension().getValue().toString(), k -> new HashMap<>()).computeIfAbsent((line == null ? g.pos() : line.getPos()).asLong(), k -> new Served(g.owner(), g.name()));
            if (!had.add(one)) {
                continue;
            }
            int was = stripes(one.nights), now = stripes(++one.nights);
            s.markDirty();
            if (now > was) {
                from.spawnParticles(QuietThings.MOON, g.pos().getX() + 0.5, g.pos().getY() + 0.9, g.pos().getZ() + 0.5, 14, 0.3, 0.4, 0.3, 0.02);
                from.playSound(null, g.pos(), QuietMore.STRIPE, SoundCategory.BLOCKS, 1.0F, 0.9F + 0.1F * now);
                ServerPlayerEntity p = from.getServer().getPlayerManager().getPlayer(g.owner());
                if (p != null) {
                    QuietLearn.learn(p, "stripes");
                    QuietLearn.grant(p, now == 3 ? "three_stripes" : "stripe");
                }
            }
        }
    }

    /** Those that stand by the bed and go about it quietly do whoever sleeps good by that alone. Once a second. */
    static float soothes(Duty duty) {
        ServerWorld from = duty.from();
        int n = 0;
        for (Muster.Stand g : from == null ? List.<Muster.Stand>of() : Muster.about(from, duty.ward.home, BY)) {
            n += road(from, g.pos()) == QUIETLY ? 1 : 0;
        }
        return (float)(SOOTHES * Math.min(4, n));
    }

    // ------------------------------------------------------------------------------------------------ which way it is to go on

    /** Somebody holds out dye to one of theirs that has three stripes. */
    private static boolean told(ServerPlayerEntity p, BlockPos pos, ItemStack held) {
        int road = held.isOf(Items.BLUE_DYE) ? QUIETLY : held.isOf(Items.RED_DYE) ? GRIMLY : NEITHER;
        ServerWorld world = p.getServerWorld();
        Served s = road == NEITHER || QuietWorld.is(world) ? null : at(world, pos);
        if (s == null || !s.owner.equals(p.getUuid()) || stripes(s.nights) < 3 || s.road == road) {
            return false;
        }
        s.road = road;
        of(p.getServer()).markDirty();
        if (!p.getAbilities().creativeMode) {
            held.decrement(1);
        }
        world.playSound(null, pos, QuietMore.STRIPE, SoundCategory.BLOCKS, 1.0F, road == QUIETLY ? 0.8F : 1.2F);
        world.spawnParticles(road == QUIETLY ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 8, 0.25, 0.3, 0.25, 0.01);
        QuietLearn.grant(p, "road");
        return true;
    }

    private static boolean sheltered;

    /** What has to be said for so much to come of it: every blow at somebody who plays is weighed by how hard the world is, and this one has been weighed once already. */
    private static float unweighed(net.minecraft.entity.LivingEntity who, net.minecraft.entity.damage.DamageSource by, float amount) {
        if (!(who instanceof ServerPlayerEntity) || !by.isScaledWithDifficulty()) {
            return amount;
        }
        return switch (who.getWorld().getDifficulty()) {
            case HARD -> amount * 2.0F / 3.0F;
            case EASY -> amount <= 2.0F ? amount : (amount - 1.0F) * 2.0F;
            default -> amount;
        };
    }

    static void init() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (hand != Hand.MAIN_HAND || !(player instanceof ServerPlayerEntity p) || Quiet.ON == 0) {
                return ActionResult.PASS;
            }
            BlockPos at = hit.getBlockPos();
            BlockState s = world.getBlockState(at);
            // (of what is two blocks high it is the lower one that is on the roll)
            return s.isIn(Muster.GUARDS) && (told(p, at, player.getStackInHand(hand)) || world.getBlockState(at.down()).isOf(s.getBlock()) && told(p, at.down(), player.getStackInHand(hand))) ? ActionResult.SUCCESS : ActionResult.PASS;
        });
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (hand != Hand.MAIN_HAND || !(player instanceof ServerPlayerEntity p) || Quiet.ON == 0 || !entity.getType().isIn(QuietThings.GUARD_FOLK)) {
                return ActionResult.PASS;
            }
            // (this one, and not another of its kind that stands a few steps off)
            BlockPos post = entity instanceof HollowGuardEntity g ? g.post() : entity instanceof com.windykindy49.dreamrift.quiet.guards.PlushEntity b ? b.post() : entity.getBlockPos();
            return post != null && entity.getType().getTranslationKey().equals(Muster.who(p.getServerWorld(), post)) && told(p, post, player.getStackInHand(hand)) ? ActionResult.SUCCESS : ActionResult.PASS;
        });
        // whoever stands beside an empty suit of armour that has learnt to hold its shield before others gets off lightly; but it does not hold it before one who has come for its master
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (sheltered || amount <= 0.0F || !(entity.getWorld() instanceof ServerWorld world) || !(entity instanceof ServerPlayerEntity) && !entity.getType().isIn(QuietThings.GUARD_FOLK) || entity instanceof HollowGuardEntity
                || source.getSource() == null || source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_SHIELD) || source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY)
                || Foes.hushed(world, entity.getPos())) {
                return true;
            }
            for (HollowGuardEntity g : world.getEntitiesByClass(HollowGuardEntity.class, entity.getBoundingBox().expand(2.6), g -> g.shelters() && (!(entity instanceof ServerPlayerEntity p) || Foes.friend(p, g.owner())))) {
                sheltered = true;
                try {
                    world.playSound(null, g.getBlockPos(), net.minecraft.sound.SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.NEUTRAL, 0.8F, 0.9F + world.random.nextFloat() * 0.2F);
                    entity.damage(source, unweighed(entity, source, amount * 0.55F));
                } finally {
                    sheltered = false;
                }
                return false;
            }
            return true;
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 == 13) {
                server.getPlayerManager().getPlayerList().forEach(Stripes::flags);
            }
        });
        // (the game of whoever comes back knows nothing of what it was told before)
        com.windykindy49.dreamrift.core.Leaving.tell((player, server) -> TOLD.remove(player.getUuid()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> TOLD.clear());
    }

    // ------------------------------------------------------------------------------------------------ the flags

    /** Where there are flags about somebody, and what is on them; said only when it is not what was said last. */
    private static void flags(ServerPlayerEntity p) {
        ServerWorld world = p.getServerWorld(), from = world;
        BlockPos at = p.getBlockPos();
        Duty duty = QuietWorld.is(world) ? Duty.at(world, p.getX()) : null;
        if (QuietWorld.is(world)) {
            from = duty == null ? null : duty.from();
            at = duty == null ? at : duty.island.waking(at);
        }
        List<long[]> all = new ArrayList<>();
        int sum = from == null ? 0 : key(world).hashCode();
        for (Muster.Stand g : from == null || Quiet.ON == 0 ? List.<Muster.Stand>of() : Muster.about(from, at, SEEN)) {
            BlockPos shown = duty == null ? g.pos() : duty.island.dreamt(g.pos());
            int n = count(world, shown);
            if (n > 0) {
                // (nobody need be at home while one dreams of it: the island knows what stood there)
                BlockState s = duty != null ? duty.island.state(shown) : Ground.lies(from, g.pos()) ? from.getBlockState(g.pos()) : null;
                if (s == null) {
                    continue;
                }
                Direction d = s.contains(Properties.HORIZONTAL_FACING) ? s.get(Properties.HORIZONTAL_FACING) : Direction.SOUTH;
                int how = n | road(world, shown) << 2 | d.getHorizontal() << 4;
                all.add(new long[]{shown.asLong(), how});
                sum += Long.hashCode(shown.asLong() * 31L + how);
            }
        }
        sum += all.size();
        if (Integer.valueOf(sum).equals(TOLD.get(p.getUuid())) || all.isEmpty() && !TOLD.containsKey(p.getUuid()) || !ServerPlayNetworking.canSend(p, FLAGS)) {
            return;
        }
        if (all.isEmpty()) {
            TOLD.remove(p.getUuid());
        } else {
            TOLD.put(p.getUuid(), sum);
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(all.size());
        for (long[] f : all) {
            buf.writeLong(f[0]);
            buf.writeByte((int)f[1]);
        }
        ServerPlayNetworking.send(p, FLAGS, buf);
    }
}
