package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.DreamMoteEntity;
import com.windykindy49.dreamrift.entity.NightmarePropEntity;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LanternBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ElderGuardianEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.WanderingTraderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.gen.structure.Structure;

/**
 * The life of a dream beyond its islands: what the day brings into it besides shades and chasms (a villager one traded with, a building one
 * did not finish, an animal one tamed, a victory), the omen that sometimes lies in it, the window into the room where the body sleeps,
 * the pets that fell asleep beside their owner and came along.
 */
public final class DreamLife {
    public static final String FOLLOWER = "dreamrift.follower", PET = "dreamrift.dream_pet";
    /** Blocks placed in one day that make it a day of building. */
    public static final int BUILDER = 64;
    private static final Map<UUID, Map<BlockPos, BlockState>> GAPS = new HashMap<>();
    private static final Map<UUID, int[]> PLACED = new HashMap<>();
    private static final Map<UUID, Integer> FEAST = new HashMap<>();
    private static final Map<UUID, Boolean> HEROES = new HashMap<>();
    private static final Map<UUID, Integer> WATCHING = new HashMap<>();
    private static final String[] OMENS = {"village", "temple", "mine", "ship", "abode", "place"};

    private DreamLife() {
    }

    // ------------------------------------------------------------------------------------------------ what the day writes down

    /** A block was placed by hand. Enough of them in a day make it a day of building, and the place is remembered as it stands. */
    public static void onPlaced(ServerPlayerEntity player, BlockPos pos) {
        if (DreamWorld.isDreamWorld(player.getWorld()) || com.windykindy49.dreamrift.deep.Deep.is(player.getWorld()) || !SleepManager.isAwakened(player)) {
            return;
        }
        int[] n = PLACED.computeIfAbsent(player.getUuid(), k -> new int[1]);
        if (++n[0] % BUILDER == 0) {
            DayDiary.note(player, DayDiary.BUILT, "", 45);
            Dreamer d = DreamerState.of(player);
            for (NbtCompound e : d.diary) {
                if (e.getString("type").equals(DayDiary.BUILT)) {
                    e.put("snap", Snapshot.capture(player.getServerWorld(), pos, 5, 2, 7));
                }
            }
        }
    }

    public static void onTraded(ServerPlayerEntity player, net.minecraft.entity.passive.MerchantEntity merchant) {
        // the one traded with remembers the trade too, and whom it was with
        Figures.rememberMob(merchant, player, Figures.TRADED);
        NbtCompound data = merchant.writeNbt(new NbtCompound());
        DayDiary.note(player, DayDiary.TRADED, net.minecraft.registry.Registries.ENTITY_TYPE.getId(merchant.getType()).toString(), 45);
        Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
        if (d != null) {
            for (NbtCompound e : d.diary) {
                if (e.getString("type").equals(DayDiary.TRADED)) {
                    e.put("who", data);
                }
            }
        }
    }

    public static void onTamed(ServerPlayerEntity player, Entity animal) {
        if (DreamWorld.isDreamWorld(player.getWorld())) {
            return;
        }
        String type = net.minecraft.registry.Registries.ENTITY_TYPE.getId(animal.getType()).toString();
        DayDiary.note(player, DayDiary.TAMED, type, 42);
        Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
        if (d != null && d.awakened && animal instanceof TameableEntity) {
            d.known.add("pet." + type);
        }
    }

    public static void init() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(entity instanceof WitherEntity || entity instanceof EnderDragonEntity || entity instanceof ElderGuardianEntity || entity instanceof WardenEntity)) {
                return;
            }
            String kind = net.minecraft.registry.Registries.ENTITY_TYPE.getId(entity.getType()).toString();
            for (ServerPlayerEntity p : ((ServerWorld)entity.getWorld()).getPlayers(pl -> pl.squaredDistanceTo(entity) < 96.0 * 96.0)) {
                DayDiary.note(p, DayDiary.VICTORY, kind, 90);
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(DreamLife::tick);
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            HEROES.clear();
            MOUNTS.clear();
        });
        // a gap in the copy of one's own building: touched, it fills with what should stand there
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient() || !DreamWorld.isDreamWorld(world) || !world.getBlockState(hit.getBlockPos()).isOf(ModBlocks.DREAM_GAP) || !(player instanceof ServerPlayerEntity sp)) {
                return ActionResult.PASS;
            }
            if (hand != Hand.MAIN_HAND) {
                return ActionResult.SUCCESS;
            }
            BlockPos pos = hit.getBlockPos();
            Map<BlockPos, BlockState> gaps = GAPS.get(sp.getUuid());
            BlockState want = gaps == null ? null : gaps.remove(pos);
            world.setBlockState(pos, want == null ? Blocks.AIR.getDefaultState() : want, 3);
            world.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_PLACE, SoundCategory.BLOCKS, 1.0F, 1.2F);
            ((ServerWorld)world).spawnParticles(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 10, 0.3, 0.3, 0.3, 0.01);
            if (gaps != null && gaps.isEmpty()) {
                GAPS.remove(sp.getUuid());
                DreamerState.of(sp).earned.add(Gifts.INSPIRATION);
                world.playSound(null, pos, com.windykindy49.dreamrift.registry.ModSounds.NIGHTMARE_SOLVED, SoundCategory.PLAYERS, 0.8F, 1.2F);
                Sonnik.learn(sp, "diary_more");
            }
            return ActionResult.SUCCESS;
        });
        // the omen is read by touching it
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() || !(entity instanceof NightmarePropEntity prop) || prop.getKind() != NightmarePropEntity.OMEN || !(player instanceof ServerPlayerEntity sp)) {
                return ActionResult.PASS;
            }
            if (hand == Hand.MAIN_HAND) {
                readOmen(sp, prop);
            }
            return ActionResult.SUCCESS;
        });
    }

    // ------------------------------------------------------------------------------------------------ building the dream

    private static BlockPos spotNear(DreamWorld.Plan plan, BlockPos o, double min, double max) {
        List<BlockPos> ok = new ArrayList<>();
        for (BlockPos s : plan.spots) {
            double q = s.getSquaredDistance(o);
            if (q >= min * min && q <= max * max && Ground.bare(plan.world, s) && plan.world.getBlockState(s.up()).isAir()) {
                ok.add(s);
            }
        }
        return ok.isEmpty() ? null : ok.get(plan.random.nextInt(ok.size()));
    }

    private static NightmarePropEntity prop(DreamWorld.Plan plan, int kind, double x, double y, double z) {
        NightmarePropEntity prop = new NightmarePropEntity(ModEntities.NIGHTMARE_PROP, plan.world);
        prop.setKind(kind);
        prop.setPosition(x, y, z);
        plan.world.spawnEntity(prop);
        return prop;
    }

    /** One event of the day that is not a shade or a chasm. Returns the angle step it used up around the middle, 0 if it built no island. */
    static double event(DreamWorld.Plan plan, ServerPlayerEntity player, Dreamer d, BlockPos o, NbtCompound event, double free, List<BlockPos> centre) {
        String type = event.getString("type");
        ServerWorld world = plan.world;
        if (type.equals(DayDiary.TRADED)) {
            // the villager one traded with stands in the dream behind a stall, and gives a token once
            BlockPos at = DreamWorld.berth(plan, o, free, 20, 0, 4, 3, 5, true);
            DreamWorld.pad(plan, at.down(), 4, Blocks.COBBLESTONE.getDefaultState());
            DreamWorld.pad(plan, at.down(2), 3, ModBlocks.DREAMSTONE.getDefaultState());
            DreamWorld.bridgeTo(plan, centre, o, at, 4);
            stall(plan, at, EntityType.get(event.getString("data")).orElse(EntityType.VILLAGER), event.contains("who") ? event.getCompound("who") : null);
            plan.box(at.add(-4, -2, -4), at.add(4, 5, 4));
            return 0.9;
        }
        if (type.equals(DayDiary.BUILT) && event.contains("snap")) {
            // a copy of what one built, unfinished and a little wrong
            BlockPos at = DreamWorld.berth(plan, o, free, 26, 1, 5, 8, 8, true);
            List<BlockPos> spots = new ArrayList<>();
            DreamWorld.island(plan, at, event.getCompound("snap"), 5, spots);
            DreamWorld.bridgeTo(plan, centre, spots);
            plan.spots.addAll(spots);
            List<BlockPos> solid = new ArrayList<>();
            for (BlockPos p : BlockPos.iterate(at.add(-5, 0, -5), at.add(5, 7, 5))) {
                BlockState st = world.getBlockState(p);
                if (!st.isAir() && st.isFullCube(world, p) && !st.isOf(ModBlocks.DREAMSTONE) && !st.isOf(ModBlocks.CLOUD_WOOL)
                    && (world.getBlockState(p.up()).isAir() || world.getBlockState(p.north()).isAir() || world.getBlockState(p.south()).isAir()
                        || world.getBlockState(p.east()).isAir() || world.getBlockState(p.west()).isAir())) {
                    solid.add(p.toImmutable());
                }
            }
            java.util.Collections.shuffle(solid, plan.random);
            int holes = Math.min(14, Math.max(3, solid.size() / 8));
            Map<BlockPos, BlockState> gaps = new HashMap<>();
            for (int i = 0; i < holes && i < solid.size(); i++) {
                gaps.put(solid.get(i), world.getBlockState(solid.get(i)));
                plan.set(solid.get(i), ModBlocks.DREAM_GAP.getDefaultState());
            }
            if (!gaps.isEmpty()) {
                GAPS.put(player.getUuid(), gaps);
            }
            return 0.9;
        }
        if (type.equals(DayDiary.TAMED)) {
            // the animal one tamed walks after the dreamer and leads to dreams
            BlockPos at = spotNear(plan, o, 2.0, 6.0);
            Entity e = EntityType.get(event.getString("data")).map(t -> t.create(world)).orElse(null);
            if (at != null && e instanceof MobEntity mob) {
                mob.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, plan.random.nextFloat() * 360.0F, 0.0F);
                mob.setPersistent();
                mob.setInvulnerable(true);
                mob.addCommandTag(FOLLOWER);
                unmind(mob);
                world.spawnEntity(mob);
            }
            return 0.0;
        }
        if (type.equals(DayDiary.VICTORY)) {
            if (!TerrorFight.KIND.equals(event.getString("data"))) {
                // the trophy of the Night Terror is a thing one has to win, not a thing one gets for winning
                d.known.add("trophy." + event.getString("data"));
            }
            FEAST.put(player.getUuid(), 0);
            // lights all round the middle of the dream
            for (int i = 0; i < 8; i++) {
                double a = Math.PI * 2.0 * i / 8.0 + 0.3;
                BlockPos at = o.add((int)Math.round(Math.cos(a) * 4.0), 0, (int)Math.round(Math.sin(a) * 4.0));
                if (Ground.bare(world, at) && world.getBlockState(at.up()).isAir() && Ground.firm(world, at.down())) {
                    plan.set(at, Blocks.SPRUCE_FENCE.getDefaultState());
                    plan.set(at.up(), Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, false));
                }
            }
            return 0.0;
        }
        return 0.0;
    }

    /** A creature that is to be led about by the dream and not by its own head. */
    private static void unmind(MobEntity mob) {
        mob.goalSelector.clear(g -> true);
        mob.targetSelector.clear(g -> true);
    }

    /** A market stall with its keeper behind it. */
    static void stall(DreamWorld.Plan plan, BlockPos o, EntityType<?> who, NbtCompound data) {
        for (int dx = -1; dx <= 1; dx++) {
            plan.set(o.add(dx, 0, 1), Blocks.SPRUCE_PLANKS.getDefaultState());
            plan.set(o.add(dx, 3, 1), dx == 0 ? Blocks.WHITE_WOOL.getDefaultState() : Blocks.RED_WOOL.getDefaultState());
            plan.set(o.add(dx, 3, 2), dx == 0 ? Blocks.RED_WOOL.getDefaultState() : Blocks.WHITE_WOOL.getDefaultState());
        }
        for (int y = 0; y <= 2; y++) {
            plan.set(o.add(-1, y, 2), Blocks.SPRUCE_FENCE.getDefaultState());
            plan.set(o.add(1, y, 2), Blocks.SPRUCE_FENCE.getDefaultState());
        }
        Entity keeper = who.create(plan.world);
        if (keeper instanceof MobEntity mob) {
            if (data != null) {
                for (String k : new String[]{"UUID", "Brain", "SleepingX", "SleepingY", "SleepingZ", "Pos", "ActiveEffects", "Tags"}) {
                    data.remove(k);
                }
                mob.readNbt(data);
            }
            mob.refreshPositionAndAngles(o.getX() + 0.5, o.getY(), o.getZ() + 2.5, 180.0F, 0.0F);
            mob.setAiDisabled(true);
            mob.setInvulnerable(true);
            mob.setPersistent();
            mob.addCommandTag(DreamWorld.DREAM_KEEPER);
            mob.clearSleepingPosition();
            plan.world.spawnEntity(mob);
        }
    }

    /** Where the pillar with this one of the trophies stands: in a ring about the bed; and where the ring has no room for it, the nearest place to its own at which it is in nobody's way. */
    private static BlockPos pillar(DreamWorld.Plan plan, BlockPos o, int n) {
        double a = Math.PI * 0.25 + n * 0.8;
        BlockPos want = o.add((int)Math.round(Math.cos(a) * 3.0), 0, (int)Math.round(Math.sin(a) * 3.0)), best = null;
        double least = Double.MAX_VALUE;
        java.util.Set<BlockPos> walked = new java.util.HashSet<>(plan.spots);
        for (int known = 0; known < 2 && best == null; known++) {
            // (where one can walk to, first; only then on the lawn before the window)
            for (BlockPos p : BlockPos.iterate(o.add(-5, -1, -5), o.add(5, 1, 5))) {
                double q = p.getSquaredDistance(want), far = p.getSquaredDistance(o);
                if (q < least && far >= 5.0 && far <= 30.0 && (known > 0 || p.equals(want) || walked.contains(p)) && aside(plan.world, p)) {
                    best = p.toImmutable();
                    least = q;
                }
            }
        }
        return best;
    }

    /** Whether something as high as a man can be set down here without a way being cut in two by it: what is open round about it has to hang together. */
    private static boolean aside(ServerWorld world, BlockPos p) {
        if (!Ground.bare(world, p) || !world.getBlockState(p.up()).isAir() || !Ground.firm(world, p.down())) {
            return false;
        }
        int[][] round = {{0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}};
        boolean[] open = new boolean[8];
        int all = 0;
        for (int k = 0; k < 8; k++) {
            BlockPos q = p.add(round[k][0], 0, round[k][1]);
            open[k] = Ground.open(world, q) && Ground.open(world, q.up());
            all += open[k] ? 1 : 0;
        }
        if (all == 8) {
            return true;
        }
        // stretches of the ring that are open, of those by which one can step in here at all
        int ways = 0;
        for (int k = 0; k < 8; k++) {
            if (open[k] && !open[(k + 7) % 8]) {
                boolean steps = false;
                for (int m = k; open[m % 8]; m++) {
                    steps |= m % 2 == 0;
                }
                ways += steps ? 1 : 0;
            }
        }
        return ways <= 1;
    }

    /** Not everything one keeps is there to stand. The folded Insomnia hangs, as moths do: on a pillar as high as one is, on the side one sees from the bed. */
    private static void hang(DreamWorld.Plan plan, BlockPos on, BlockPos o, BlockState kept) {
        plan.set(on, Blocks.QUARTZ_PILLAR.getDefaultState());
        Direction to = Direction.getFacing(o.getX() - on.getX(), 0.0, o.getZ() - on.getZ());
        for (Direction d : new Direction[]{to, to.rotateYClockwise(), to.rotateYCounterclockwise(), to.getOpposite()}) {
            if (plan.world.getBlockState(on.offset(d)).isAir()) {
                plan.set(on.offset(d), kept.with(net.minecraft.block.HorizontalFacingBlock.FACING, d).with(com.windykindy49.dreamrift.deep.block.BottomBlocks.Folded.DREAMT, true));
                return;
            }
        }
    }

    /** Whether this one of the trophies stands, or hangs, as it was set up. */
    private static boolean stands(ServerWorld world, BlockPos at, BlockState kept) {
        if (!world.getBlockState(at).isOf(Blocks.QUARTZ_PILLAR)) {
            return false;
        }
        if (!kept.isOf(com.windykindy49.dreamrift.deep.DeepThings.FOLDED)) {
            return world.getBlockState(at.up()).isOf(kept.getBlock());
        }
        return world.getBlockState(at.up()).isOf(Blocks.QUARTZ_PILLAR) && Direction.Type.HORIZONTAL.stream().anyMatch(d -> world.getBlockState(at.up().offset(d)).isOf(kept.getBlock()));
    }

    /**
     * Sets up the trophies won. Asked once more when all paths of the dream are laid, it does so with those only through which one of them has been led: a path opens whatever is in its way within the room,
     * and one of nine was gone from the dream every other night.
     */
    static void trophies(DreamWorld.Plan plan, Dreamer d, BlockPos o) {
        int i = 0;
        for (String k : new java.util.TreeSet<>(d.known)) {
            if (!k.startsWith("trophy.")) {
                continue;
            }
            int n = i++;
            BlockState kept = trophy(k.substring(7));
            BlockPos was = plan.kept.get(k);
            if (was != null) {
                if (stands(plan.world, was, kept)) {
                    continue;
                }
                for (BlockPos q : BlockPos.iterate(was.add(-1, 0, -1), was.add(1, 1, 1))) {
                    boolean own = q.getX() == was.getX() && q.getZ() == was.getZ();
                    if (own && plan.world.getBlockState(q).isOf(Blocks.QUARTZ_PILLAR) || (own || kept.isOf(com.windykindy49.dreamrift.deep.DeepThings.FOLDED)) && plan.world.getBlockState(q).isOf(kept.getBlock())) {
                        plan.set(q.toImmutable(), Blocks.AIR.getDefaultState());
                    }
                }
            }
            BlockPos at = pillar(plan, o, n);
            if (at != null) {
                plan.set(at, Blocks.QUARTZ_PILLAR.getDefaultState());
                plan.spots.remove(at);
                plan.kept.put(k, at);
                if (kept.isOf(com.windykindy49.dreamrift.deep.DeepThings.FOLDED)) {
                    hang(plan, at.up(), o, kept);
                } else {
                    plan.set(at.up(), kept);
                }
            }
        }
    }

    /** What every dream of one's own has besides its islands: the trophies won, the window to the body, sometimes an omen, the pets that came along. */
    static void furnish(DreamWorld.Plan plan, ServerPlayerEntity player, Dreamer d, BlockPos o, ServerWorld from, BlockPos bed) {
        ServerWorld world = plan.world;
        // trophies stay in the dream for good
        trophies(plan, d, o);
        // the window into the room where the body lies
        BlockPos win = spotNear(plan, o, 1.5, 3.5);
        if (win != null) {
            prop(plan, NightmarePropEntity.WINDOW, win.getX() + 0.5, win.getY() + 0.9, win.getZ() + 0.5);
        }
        // an omen: now and then, and always for one who lay down on a moon glade
        boolean glade = from != null && Places.inGlade(from, bed);
        // the Lucid, whom the crypt still calls, are shown omens more often
        if ((glade || plan.random.nextInt(Crypt.calls(player, d) ? 3 : 8) == 0) && d.nightmare.isEmpty()) {
            BlockPos at = spotNear(plan, o, 4.0, 9.0);
            if (at != null) {
                prop(plan, NightmarePropEntity.OMEN, at.getX() + 0.5, at.getY() + 1.1, at.getZ() + 0.5);
            }
        }
        // pets that slept beside their owner come into the dream with them
        if (from != null) {
            int n = 0;
            for (TameableEntity pet : from.getEntitiesByClass(TameableEntity.class, new Box(bed).expand(6.0, 3.0, 6.0), t -> t.isTamed() && player.getUuid().equals(t.getOwnerUuid())
                && (t.isInSittingPose() || Slumber.sleeps(t)))) {
                BlockPos at = spotNear(plan, o, 1.5, 5.0);
                if (at == null || n++ >= 4) {
                    break;
                }
                NbtCompound data = pet.writeNbt(new NbtCompound());
                for (String k : new String[]{"UUID", "Pos", "Sitting", "ActiveEffects", "Tags", "SleepingX", "SleepingY", "SleepingZ"}) {
                    data.remove(k);
                }
                Entity copy = pet.getType().create(world);
                if (copy instanceof TameableEntity twin) {
                    twin.readNbt(data);
                    twin.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
                    twin.setOwner(player);
                    twin.setSitting(false);
                    twin.setInSittingPose(false);
                    twin.setHealth(twin.getMaxHealth());
                    twin.addCommandTag(PET);
                    twin.setPersistent();
                    world.spawnEntity(twin);
                    Sonnik.learn(player, "pets");
                }
            }
            // and a horse of theirs that stood by the bed: in the dream it is ridden, and ridden out onto the plane it carries along the streams
            for (net.minecraft.entity.passive.AbstractHorseEntity horse : from.getEntitiesByClass(net.minecraft.entity.passive.AbstractHorseEntity.class, new Box(bed).expand(6.0, 3.0, 6.0),
                h -> h.isTame() && player.getUuid().equals(h.getOwnerUuid()) && !h.hasPassengers())) {
                BlockPos at = spotNear(plan, o, 2.0, 6.0);
                if (at == null) {
                    break;
                }
                NbtCompound data = horse.writeNbt(new NbtCompound());
                for (String k : new String[]{"UUID", "Pos", "ActiveEffects", "Tags", "Leash", "Passengers"}) {
                    data.remove(k);
                }
                if (horse.getType().create(world) instanceof net.minecraft.entity.passive.AbstractHorseEntity twin) {
                    twin.readNbt(data);
                    twin.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
                    twin.setOwnerUuid(player.getUuid());
                    twin.setTame(true);
                    twin.setHealth(twin.getMaxHealth());
                    twin.addCommandTag(PET);
                    twin.setPersistent();
                    world.spawnEntity(twin);
                    Sonnik.learn(player, "pets");
                }
                // (one horse: it is to carry its owner)
                break;
            }
        }
    }

    /** The horse out of the dreamer's waking life that they are riding in their sleep, if they are. */
    public static net.minecraft.entity.passive.AbstractHorseEntity steed(ServerPlayerEntity player) {
        return player.getVehicle() instanceof net.minecraft.entity.passive.AbstractHorseEntity horse && horse.getCommandTags().contains(PET) ? horse : null;
    }

    /** Whether this is such a horse: the streams of the plane do not carry it, it goes where it is ridden. */
    public static boolean steed(Entity entity) {
        return entity instanceof net.minecraft.entity.passive.AbstractHorseEntity && entity.getCommandTags().contains(PET);
    }

    /** The dreamer has gone from their dream onto the plane, or back, on horseback: the horse goes with them, and they are on it still. */
    public static void bring(ServerPlayerEntity player, net.minecraft.entity.passive.AbstractHorseEntity horse) {
        if (horse == null || horse.isRemoved()) {
            return;
        }
        ServerWorld to = player.getServerWorld();
        java.util.UUID id = horse.getUuid();
        horse.teleport(to, player.getX(), player.getY(), player.getZ(), java.util.Set.of(), player.getYaw(), 0.0F);
        if (!mount(player, id)) {
            // the ground one comes out on may not be awake yet, and the game does not know of what stands there until it is
            MOUNTS.put(player.getUuid(), new Mount(id, player.getServer().getTicks() + 100));
        }
    }

    private record Mount(UUID horse, int till) {
    }

    /** Who is still to get onto the horse that has come with them, by player. */
    private static final Map<UUID, Mount> MOUNTS = new HashMap<>();

    private static boolean mount(ServerPlayerEntity player, UUID horse) {
        return player.getServerWorld().getEntity(horse) instanceof net.minecraft.entity.passive.AbstractHorseEntity there && there.squaredDistanceTo(player) < 64.0 && player.startRiding(there, true);
    }

    private static void mounts(MinecraftServer server) {
        MOUNTS.entrySet().removeIf(e -> {
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(e.getKey());
            return player == null || !player.isAlive() || player.hasVehicle() || server.getTicks() > e.getValue().till() || mount(player, e.getValue().horse());
        });
    }

    /** On the plane a horse out of a dream stays for as long as its owner sleeps; it does not outlast a fall into the void. */
    private static void steeds(MinecraftServer server) {
        ServerWorld plane = com.windykindy49.dreamrift.plane.Plane.world(server);
        if (plane == null) {
            return;
        }
        for (Entity e : plane.iterateEntities()) {
            if (!steed(e)) {
                continue;
            }
            net.minecraft.entity.passive.AbstractHorseEntity horse = (net.minecraft.entity.passive.AbstractHorseEntity)e;
            ServerPlayerEntity owner = horse.getOwnerUuid() == null ? null : server.getPlayerManager().getPlayer(horse.getOwnerUuid());
            if (owner == null || !SleepManager.isAsleep(owner) || horse.getY() < com.windykindy49.dreamrift.plane.PlaneField.level(horse.getBlockX(), horse.getBlockZ()) - 24) {
                plane.spawnParticles(ModParticles.DREAM_DUST, horse.getX(), horse.getBodyY(0.5), horse.getZ(), 20, 0.4, 0.5, 0.4, 0.02);
                horse.discard();
            }
        }
    }

    private static BlockState trophy(String kind) {
        return (switch (kind) {
            case "minecraft:wither" -> Blocks.WITHER_SKELETON_SKULL;
            case "minecraft:ender_dragon" -> Blocks.DRAGON_HEAD;
            case "minecraft:elder_guardian" -> Blocks.SEA_LANTERN;
            case "minecraft:warden" -> Blocks.SCULK_CATALYST;
            case "raid" -> Blocks.BELL;
            case "dreamrift:night_terror" -> ModBlocks.TERROR_TROPHY;
            case "dreamrift:dream_eater" -> ModBlocks.EATER_TROPHY;
            case "dreamrift:hotel_manager" -> ModBlocks.MANAGER_TROPHY;
            case "dreamrift:bed_bogey" -> ModBlocks.BOGEY_TROPHY;
            case "dreamrift:waking_double" -> ModBlocks.DOUBLE_TROPHY;
            case "dreamrift:first_cockerel" -> com.windykindy49.dreamrift.quiet.QuietThings.VANE;
            case "dreamrift:deep_insomnia" -> com.windykindy49.dreamrift.deep.DeepThings.FOLDED;
            default -> Blocks.GOLD_BLOCK;
        }).getDefaultState();
    }

    // ------------------------------------------------------------------------------------------------ while the dream goes on

    private static void tick(MinecraftServer server) {
        if (!MOUNTS.isEmpty()) {
            mounts(server);
        }
        if (server.getTicks() % 20 == 7) {
            steeds(server);
        }
        int ticks = server.getTicks();
        if (ticks % 40 == 0) {
            // a raid beaten off is a victory too
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                boolean hero = player.hasStatusEffect(StatusEffects.HERO_OF_THE_VILLAGE) && !DreamWorld.isDreamWorld(player.getWorld());
                Boolean was = HEROES.put(player.getUuid(), hero);
                if (hero && was != null && !was) {
                    DayDiary.note(player, DayDiary.VICTORY, "raid", 85);
                }
            }
        }
        ServerWorld dreams = DreamWorld.world(server);
        if (dreams == null) {
            return;
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (!SleepManager.isDreaming(player)) {
                GAPS.remove(player.getUuid());
                FEAST.remove(player.getUuid());
                WATCHING.remove(player.getUuid());
                continue;
            }
            Dreamer d = DreamerState.of(player);
            BlockPos o = DreamWorld.origin(SleepManager.plotOf(d));
            // a feast: fireworks over the dream for its first minute
            Integer feast = FEAST.get(player.getUuid());
            if (feast != null) {
                if (feast % 50 == 10 && feast < 1200) {
                    ItemStack rocket = new ItemStack(Items.FIREWORK_ROCKET);
                    NbtCompound fw = rocket.getOrCreateSubNbt("Fireworks");
                    fw.putByte("Flight", (byte)1);
                    NbtList ex = new NbtList();
                    NbtCompound star = new NbtCompound();
                    star.putByte("Type", (byte)(feast % 3 == 0 ? 1 : 0));
                    star.putIntArray("Colors", new int[]{feast % 100 == 10 ? 0xFFD966 : 0xB9A2E8, 0xFFF6C8});
                    star.putBoolean("Twinkle", true);
                    ex.add(star);
                    fw.put("Explosions", ex);
                    dreams.spawnEntity(new FireworkRocketEntity(dreams, o.getX() + 0.5 + (dreams.random.nextDouble() - 0.5) * 14.0, o.getY() + 2.0, o.getZ() + 0.5 + (dreams.random.nextDouble() - 0.5) * 14.0, rocket));
                }
                FEAST.put(player.getUuid(), feast + 1);
            }
            if (ticks % 10 != 0) {
                continue;
            }
            Box plot = new Box(o).expand(DreamWorld.EDGE + 12, 90.0, DreamWorld.EDGE + 12);
            // the tamed animal of the day: after the dreamer, and on to the nearest dream
            for (MobEntity mob : dreams.getEntitiesByClass(MobEntity.class, plot, m -> m.getCommandTags().contains(FOLLOWER))) {
                DreamMoteEntity mote = null;
                double best = 30.0 * 30.0;
                for (DreamMoteEntity m : dreams.getEntitiesByClass(DreamMoteEntity.class, plot, e -> !e.isRemoved())) {
                    double q = m.squaredDistanceTo(player);
                    if (q < best) {
                        best = q;
                        mote = m;
                    }
                }
                if (mote != null && mob.squaredDistanceTo(player) < 10.0 * 10.0) {
                    mob.getNavigation().startMovingTo(mote.getX(), mote.getY() - 1.0, mote.getZ(), 1.25);
                    if (mob.squaredDistanceTo(mote) < 9.0 && ticks % 40 == 0) {
                        dreams.spawnParticles(ModParticles.DREAM_DUST, mob.getX(), mob.getBodyY(1.0) + 0.3, mob.getZ(), 6, 0.2, 0.2, 0.2, 0.02);
                        mob.playAmbientSound();
                    }
                } else if (mob.squaredDistanceTo(player) > 9.0) {
                    mob.getNavigation().startMovingTo(player, 1.3);
                }
                if (mob.getY() < DreamWorld.FALL_BELOW + 10 || mob.squaredDistanceTo(player) > 40.0 * 40.0) {
                    mob.refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), 0.0F, 0.0F);
                }
            }
            // pets: a cat shows what is hidden, a parrot says the hint of the nightmare over and over
            for (TameableEntity pet : dreams.getEntitiesByClass(TameableEntity.class, plot, t -> t.getCommandTags().contains(PET) && player.getUuid().equals(t.getOwnerUuid()))) {
                if (pet.getY() < DreamWorld.FALL_BELOW + 10) {
                    pet.refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), 0.0F, 0.0F);
                }
                if (pet instanceof CatEntity && ticks % 40 == 0) {
                    for (BlockPos p : BlockPos.iterate(player.getBlockPos().add(-12, -4, -12), player.getBlockPos().add(12, 4, 12))) {
                        if (dreams.getBlockState(p).isOf(ModBlocks.DREAM_LODE)) {
                            dreams.spawnParticles(player, ModParticles.DREAM_DUST, true, p.getX() + 0.5, p.getY() + 1.6, p.getZ() + 0.5, 4, 0.1, 0.5, 0.1, 0.0);
                        }
                    }
                    List<Integer> ids = new ArrayList<>(), colors = new ArrayList<>();
                    for (Entity e : dreams.getOtherEntities(player, plot, e -> e instanceof ServerPlayerEntity || e instanceof NightmarePropEntity pr && pr.getKind() == NightmarePropEntity.OMEN)) {
                        ids.add(e.getId());
                        colors.add(Outlines.GUEST);
                    }
                    if (!ids.isEmpty() && !SleepManager.lucid(player, d)) {
                        Net.outline(player, ids, colors);
                    }
                }
                if (pet instanceof ParrotEntity && ticks % 600 == 300) {
                    Nightmares.Session s = Nightmares.of(player.getUuid());
                    if (s != null && !s.solved && !s.driven) {
                        for (Fear f : s.rules) {
                            if (!s.done.contains(f)) {
                                player.sendMessage(Text.translatable("chat.type.text", pet.getDisplayName(), Text.translatable("fear.dreamrift." + f.id + ".hint")), false);
                                pet.playAmbientSound();
                                break;
                            }
                        }
                    }
                }
            }
            window(player, d, dreams, plot, ticks);
        }
    }

    /** The window: while the dreamer stands by it and looks into it, it shows the room where the body lies and who is in it. */
    private static void window(ServerPlayerEntity player, Dreamer d, ServerWorld dreams, Box plot, int ticks) {
        NightmarePropEntity win = null;
        for (NightmarePropEntity p : dreams.getEntitiesByClass(NightmarePropEntity.class, player.getBoundingBox().expand(5.0), e -> e.getKind() == NightmarePropEntity.WINDOW)) {
            Vec3d to = p.getPos().add(0.0, 0.5, 0.0).subtract(player.getEyePos());
            if (to.length() < 5.0 && player.getRotationVec(1.0F).dotProduct(to.normalize()) > 0.8) {
                win = p;
            }
        }
        if (win == null) {
            WATCHING.remove(player.getUuid());
            return;
        }
        UUID whose = SleepManager.hostPlayer(d) != null ? SleepManager.hostPlayer(d) : player.getUuid();
        SleepingBodyEntity body = SleepManager.body(whose);
        if (body == null || !(body.getWorld() instanceof ServerWorld room)) {
            return;
        }
        int seen = WATCHING.merge(player.getUuid(), 1, Integer::sum);
        int[] grid = null;
        BlockPos c = body.getBlockPos();
        if (seen % 10 == 1) {
            grid = new int[17 * 17];
            BlockPos.Mutable p = new BlockPos.Mutable();
            for (int dz = -8; dz <= 8; dz++) {
                for (int dx = -8; dx <= 8; dx++) {
                    int color = 0x0D0A14;
                    for (int dy = 2; dy >= -3; dy--) {
                        p.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz);
                        BlockState st = room.getBlockState(p);
                        if (!st.isAir()) {
                            int rgb = st.getMapColor(room, p).color;
                            float shade = 0.62F + (dy + 3) * 0.075F;
                            color = (int)((rgb >> 16 & 255) * shade) << 16 | (int)((rgb >> 8 & 255) * shade) << 8 | (int)((rgb & 255) * shade);
                            break;
                        }
                    }
                    grid[(dz + 8) * 17 + dx + 8] = color;
                }
            }
        }
        List<int[]> dots = new ArrayList<>();
        for (LivingEntity e : room.getEntitiesByClass(LivingEntity.class, new Box(c).expand(8.0, 3.0, 8.0), LivingEntity::isAlive)) {
            dots.add(new int[]{(int)Math.floor(e.getX()) - c.getX(), (int)Math.floor(e.getZ()) - c.getZ(), e instanceof PlayerEntity ? 1 : e instanceof Monster ? 0 : 2});
        }
        Net.window(player, grid, dots, !room.isDay());
        if (seen == 1) {
            Sonnik.learn(player, "window");
        }
    }

    // ------------------------------------------------------------------------------------------------ the omen

    private static TagKey<Structure> omenTag(String kind) {
        return TagKey.of(RegistryKeys.STRUCTURE, Dreamrift.id("omen/" + kind));
    }

    private static void readOmen(ServerPlayerEntity player, NightmarePropEntity prop) {
        Dreamer d = DreamerState.of(player);
        ServerWorld world = player.getServer().getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
        BlockPos body = BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ);
        Text told = null;
        if (world != null) {
            told = Crypt.omen(player, d, world, body);
            if (told == null && player.hasStatusEffect(StatusEffects.BAD_OMEN)) {
                told = Text.translatable("omen.dreamrift.raid");
            }
            if (told == null) {
                List<WanderingTraderEntity> traders = world.getEntitiesByClass(WanderingTraderEntity.class, new Box(body).expand(128.0), e -> true);
                if (!traders.isEmpty()) {
                    told = Text.translatable("omen.dreamrift.trader", Places.whereabouts(body, traders.get(0).getBlockPos()));
                }
            }
            for (int tries = 0; told == null && tries < 4; tries++) {
                String kind = OMENS[world.random.nextInt(OMENS.length)];
                BlockPos at = world.locateStructure(omenTag(kind), body, 64, false);
                if (at != null && at.getSquaredDistance(body.getX(), at.getY(), body.getZ()) > 40.0 * 40.0) {
                    told = Text.translatable("omen.dreamrift." + kind, Places.whereabouts(body, at));
                }
            }
        }
        if (told == null) {
            told = Text.translatable("omen.dreamrift.nothing");
        }
        player.sendMessage(told, true);
        ServerWorld dreams = player.getServerWorld();
        dreams.spawnParticles(ModParticles.DREAM_DUST, prop.getX(), prop.getY() + 0.3, prop.getZ(), 40, 0.4, 0.5, 0.4, 0.05);
        dreams.playSound(null, prop.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.2F, 0.8F);
        prop.discard();
        d.bump("omens", 1);
        Sonnik.learn(player, "omen");
    }
}
