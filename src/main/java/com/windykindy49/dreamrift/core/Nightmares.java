package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.block.NightmareBlocks;
import com.windykindy49.dreamrift.block.SleepBlocks;
import com.windykindy49.dreamrift.entity.DreamMoteEntity;
import com.windykindy49.dreamrift.entity.NightmareEntity;
import com.windykindy49.dreamrift.entity.NightmarePropEntity;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;

/**
 * Nightmares and their rules. A nightmare is an ordinary dream with a stage added to it and one rule (a strong one has two) that
 * decides how it behaves. The rule is told nowhere: the dream shows it. Doing what the rule asks beats the nightmare for good;
 * striking it down only drives it off till the next night.
 */
public final class Nightmares {
    /** Radius of the stage a nightmare adds to the dream, and how far from the middle it stands. */
    public static final int STAGE_R = 10, STAGE_AT = 31;
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    public static final String FIGURE = "dreamrift.familiar";
    /** Whether a nightmare may come with two rules at once. On unless a test wants one rule at a time. */
    public static boolean allowStrong = true;

    public static final class Session {
        public final List<Fear> rules;
        public final Set<Fear> done = EnumSet.noneOf(Fear.class);
        public BlockPos origin, stage;
        public NightmareEntity nightmare;
        public boolean driven, solved;
        /** Thresholds are shorter for a rule the dreamer has beaten before. */
        public double ease = 1.0;
        public int ticks;
        Vec3d prev;
        boolean jumped;
        // chase
        public int look;
        // darkness
        public final List<BlockPos> flames = new ArrayList<>();
        final Map<BlockPos, Integer> unseen = new HashMap<>();
        public NightmarePropEntity wisp;
        int wispUnseen, relight;
        // doors
        public final List<BlockPos> doors = new ArrayList<>();
        public BlockPos entry;
        public Vec3d room;
        public int wrong;
        // falling
        public int holding;
        final Map<BlockPos, Integer> crumbling = new HashMap<>();
        // silence
        public double alert;
        public BlockPos bell;
        int lungeBack;
        // lateness
        public int strike, strikeIn = 60;
        boolean moved;
        public NightmarePropEntity goal;
        // double
        public int unarmed;
        // mire
        double struggle;
        public int still, sinceMoved;
        // familiar
        public final List<Entity> faces = new ArrayList<>();
        public Entity trueFace;

        Session(List<Fear> rules) {
            this.rules = rules;
        }

        public boolean open(Fear fear) {
            return !this.solved && !this.driven && this.rules.contains(fear) && !this.done.contains(fear);
        }
    }

    private Nightmares() {
    }

    public static Session of(UUID player) {
        return SESSIONS.get(player);
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Nightmares::tick);
        // striking the nightmare down drives it off
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof NightmareEntity n) {
                for (Map.Entry<UUID, Session> e : SESSIONS.entrySet()) {
                    if (e.getValue().nightmare == n && !e.getValue().solved) {
                        ServerPlayerEntity player = n.getServer().getPlayerManager().getPlayer(e.getKey());
                        if (player != null) {
                            drivenOff(player, e.getValue());
                        }
                    }
                }
            }
        });
        // the bell of the nightmare of silence
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!world.isClient() && player instanceof ServerPlayerEntity sp && DreamWorld.isDreamWorld(world)) {
                Session s = SESSIONS.get(sp.getUuid());
                if (s != null && s.open(Fear.SILENCE) && hit.getBlockPos().equals(s.bell)) {
                    world.playSound(null, s.bell, SoundEvents.BLOCK_BELL_USE, SoundCategory.BLOCKS, 3.0F, 1.0F);
                    solve(sp, s, Fear.SILENCE);
                    return ActionResult.SUCCESS;
                }
            }
            return ActionResult.PASS;
        });
        // the double answers every blow; the familiar face is found by touching it
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() || !(player instanceof ServerPlayerEntity sp) || !DreamWorld.isDreamWorld(world)) {
                return ActionResult.PASS;
            }
            Session s = SESSIONS.get(sp.getUuid());
            if (s == null) {
                return ActionResult.PASS;
            }
            if (s.open(Fear.FAMILIAR) && entity.getCommandTags().contains(FIGURE)) {
                touch(sp, s, entity);
                return ActionResult.FAIL;
            }
            if (s.open(Fear.DOUBLE) && s.nightmare != null && s.nightmare.isAlive()) {
                s.nightmare.swingHand(Hand.MAIN_HAND);
                s.unarmed = 0;
                sp.damage(sp.getDamageSources().mobAttack(s.nightmare), 4.0F);
                world.playSound(null, sp.getBlockPos(), ModSounds.NIGHTMARE_STRIKE, SoundCategory.HOSTILE, 1.0F, 1.2F);
                if (entity == s.nightmare) {
                    return ActionResult.FAIL;
                }
            }
            return ActionResult.PASS;
        });
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient() && player instanceof ServerPlayerEntity sp && DreamWorld.isDreamWorld(world) && entity.getCommandTags().contains(FIGURE)) {
                Session s = SESSIONS.get(sp.getUuid());
                if (s != null && s.open(Fear.FAMILIAR) && hand == Hand.MAIN_HAND) {
                    touch(sp, s, entity);
                }
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }

    // ------------------------------------------------------------------------------------------------ whether and which

    /** A seed of nightmare left in one's own dream: the next dream will be a nightmare, by a rule of the seed's own choosing. */
    public static boolean plant(ServerPlayerEntity player, Dreamer d) {
        return plant(player, d, Fear.values()[player.getRandom().nextInt(Fear.values().length)].id);
    }

    /** The same, by a rule that is given: a Weaver's seed carries the rule the Weaver told it to. */
    public static boolean plant(ServerPlayerEntity player, Dreamer d, String rule) {
        ServerWorld where = player.getServer().getWorld(net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
        if (where != null && SleepBlocks.NightLight.near(where, BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ))) {
            player.sendMessage(Text.translatable("message.dreamrift.seed.night_light"), true);
            return false;
        }
        if (d.badDream) {
            player.sendMessage(Text.translatable("message.dreamrift.seed.already"), true);
            return false;
        }
        d.badDream = true;
        d.badRule = rule;
        player.sendMessage(Text.translatable("message.dreamrift.seed.planted").formatted(Formatting.RED), true);
        Sonnik.learn(player, "seed");
        return true;
    }

    /** For the tests: no nightmare comes of itself, only one that has been sown. */
    public static boolean quiet;

    /** Decides whether the dream someone is falling into is a nightmare, and by which rules. "" for a calm dream. */
    public static String decide(ServerPlayerEntity player, Dreamer d, ServerWorld bedWorld, BlockPos bed) {
        net.minecraft.util.math.random.Random r = player.getRandom();
        boolean light = SleepBlocks.NightLight.near(bedWorld, bed);
        boolean bad = d.badDream;
        Fear fromDay = null;
        double chance = 0.0;
        if (d.fullSleeps >= 2) {
            chance = 0.06;
            for (NbtCompound e : d.diary) {
                String type = e.getString("type");
                if (type.equals(DayDiary.KILLED_BY)) {
                    chance += 0.22;
                } else if (type.equals(DayDiary.NEAR_DEATH)) {
                    chance += 0.1;
                } else if (type.equals(DayDiary.FALL)) {
                    chance += 0.1;
                    fromDay = Fear.FALLING;
                } else if (type.equals(DayDiary.KILLED_BY_PLAYER)) {
                    chance += 0.25;
                    fromDay = Fear.DOUBLE;
                } else if (type.equals(DayDiary.LOST_IN_DARK)) {
                    chance += 0.12;
                    fromDay = Fear.DARKNESS;
                }
            }
            if (player.getStatHandler().getStat(net.minecraft.stat.Stats.CUSTOM.getOrCreateStat(net.minecraft.stat.Stats.TIME_SINCE_REST)) > 72000) {
                chance += 0.15;
            }
            if (light) {
                chance *= 0.5;
            }
            if (com.windykindy49.dreamrift.bed.night.Bogeyman.guards(d)) {
                // somebody lies under the bed and sees to it
                chance *= 0.5;
            }
        }
        if (!bad && (quiet || r.nextDouble() >= chance)) {
            return "";
        }
        Fear first = bad ? Fear.byId(d.badRule) : null;
        if (first == null) {
            first = fromDay;
        }
        if (first == null) {
            List<Fear> fresh = new ArrayList<>();
            for (Fear f : Fear.values()) {
                if (!Fear.solved(d, f)) {
                    fresh.add(f);
                }
            }
            first = fresh.isEmpty() || r.nextInt(4) == 0 ? Fear.values()[r.nextInt(Fear.values().length)] : fresh.get(r.nextInt(fresh.size()));
        }
        String rules = first.id;
        int known = Fear.solvedCount(d);
        double strong = known >= 6 ? 0.65 : known >= 3 ? 0.35 : 0.0;
        if (allowStrong && first != Fear.FALLING && first != Fear.DOORS && r.nextDouble() < strong) {
            List<Fear> second = new ArrayList<>(List.of(Fear.DARKNESS, Fear.LATENESS, Fear.FAMILIAR));
            second.remove(first);
            rules += "+" + second.get(r.nextInt(second.size())).id;
        }
        return rules;
    }

    // ------------------------------------------------------------------------------------------------ the stage

    private static BlockState dark(java.util.Random r) {
        int k = r.nextInt(14);
        return (k == 0 ? Blocks.CRYING_OBSIDIAN : k < 4 ? Blocks.POLISHED_BLACKSTONE : k < 7 ? Blocks.BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS).getDefaultState();
    }

    /**
     * Adds the stage of the nightmare to a dream that is being built, sets out what its rules need and opens the session.
     * Returns where the dreamer should find themselves if the rule wants them somewhere else than by the bed, else null.
     */
    static Vec3d build(DreamWorld.Plan plan, ServerPlayerEntity player, Dreamer d, BlockPos o, double angle, List<Fear> rules, List<BlockPos> centre) {
        ServerWorld world = plan.world;
        Session s = new Session(rules);
        s.origin = o;
        BlockPos stage = o.add((int)Math.round(Math.cos(angle) * STAGE_AT), 0, (int)Math.round(Math.sin(angle) * STAGE_AT));
        s.stage = stage;
        for (int dz = -STAGE_R; dz <= STAGE_R; dz++) {
            for (int dx = -STAGE_R; dx <= STAGE_R; dx++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > STAGE_R + 0.3) {
                    continue;
                }
                plan.set(stage.add(dx, -1, dz), rules.contains(Fear.MIRE) && dist < STAGE_R - 1 && plan.random.nextInt(3) != 0 ? Blocks.MUD.getDefaultState() : dark(plan.random));
                int depth = 2 + (int)Math.round((STAGE_R - dist) * 0.6);
                for (int k = 2; k <= depth; k++) {
                    plan.set(stage.add(dx, -k, dz), k == depth && dist > STAGE_R - 1.6 ? Blocks.BLACK_WOOL.getDefaultState() : Blocks.BLACKSTONE.getDefaultState());
                }
                long h = com.windykindy49.dreamrift.plane.PlaneField.hash(stage.asLong() + 13, dx, dz);
                // under the stage it bristles: spikes of black stone, the longest under its middle
                if ((h >>> 3 & 7) == 0 && dist < STAGE_R - 1.6) {
                    int spike = 2 + (int)(h >>> 6 & 3) + depth / 3;
                    for (int k = 1; k <= spike; k++) {
                        plan.set(stage.add(dx, -depth - k, dz), k == spike ? Blocks.POLISHED_BLACKSTONE_WALL.getDefaultState() : (h >>> 9 & 7) == 0 && k == 1 ? Blocks.CRYING_OBSIDIAN.getDefaultState() : Blocks.BLACKSTONE.getDefaultState());
                    }
                }
                // and on the far side of it, away from where one comes, claws stand up out of the rim and bend in over the floor
                double toward = (dx * Math.cos(angle) + dz * Math.sin(angle)) / Math.max(1.0, dist);
                if (dist > STAGE_R - 0.9 && toward > 0.3 && (h >>> 12 & 3) == 0) {
                    int tall = 3 + (int)(h >>> 14 & 3);
                    Direction in = Direction.getFacing(-dx, 0.0, -dz);
                    com.windykindy49.dreamrift.world.Build.Sketch claw = new com.windykindy49.dreamrift.world.Build.Sketch();
                    claw.set(0, 0, 0, Blocks.BLACKSTONE.getDefaultState());
                    for (int k = 1; k <= tall; k++) {
                        claw.set(0, k, 0, Blocks.POLISHED_BLACKSTONE_WALL.getDefaultState());
                    }
                    claw.set(in.getOffsetX(), tall, in.getOffsetZ(), Blocks.POLISHED_BLACKSTONE_WALL.getDefaultState());
                    final int cx = dx, cz = dz;
                    claw.join().each((q, state) -> plan.set(stage.add(cx + q.getX(), q.getY(), cz + q.getZ()), state));
                }
            }
        }
        plan.box(stage.add(-STAGE_R - 1, -STAGE_R - 12, -STAGE_R - 1), stage.add(STAGE_R + 1, 8, STAGE_R + 1));
        List<BlockPos> stageSpots = new ArrayList<>();
        for (int dz = -STAGE_R + 2; dz <= STAGE_R - 2; dz++) {
            for (int dx = -STAGE_R + 2; dx <= STAGE_R - 2; dx++) {
                if (dx * dx + dz * dz <= (STAGE_R - 2) * (STAGE_R - 2)) {
                    stageSpots.add(stage.add(dx, 0, dz));
                }
            }
        }
        DreamWorld.bridgeTo(plan, centre, o, stage, STAGE_R);
        double ux = Math.cos(angle), uz = Math.sin(angle);
        Vec3d spawn = null;
        Fear lead = rules.get(0);
        for (Fear fear : rules) {
            switch (fear) {
                case CHASE: {
                    // the floor is scored with the footprints of those who ran
                    for (int i = 0; i < 26 && !plan.spots.isEmpty(); i++) {
                        BlockPos at = i % 2 == 0 ? plan.spots.get(plan.random.nextInt(plan.spots.size())) : stageSpots.get(plan.random.nextInt(stageSpots.size()));
                        if (world.getBlockState(at).isAir() && world.getBlockState(at.down()).isSolidBlock(world, at.down())) {
                            plan.set(at, ModBlocks.NIGHTMARE_TRACE.getDefaultState().with(NightmareBlocks.Trace.FACING, Direction.fromHorizontal(plan.random.nextInt(4))));
                        }
                    }
                    break;
                }
                case DARKNESS: {
                    List<BlockPos> pool = new ArrayList<>(plan.spots);
                    java.util.Collections.shuffle(pool, plan.random);
                    for (BlockPos at : pool) {
                        if (s.flames.size() >= 6) {
                            break;
                        }
                        boolean far = at.getSquaredDistance(o) > 5.0;
                        for (BlockPos f : s.flames) {
                            far &= f.getSquaredDistance(at) >= 16.0;
                        }
                        if (far && world.getBlockState(at).isAir() && world.getBlockState(at.down()).isSolidBlock(world, at.down())) {
                            plan.set(at, ModBlocks.DREAM_FLAME.getDefaultState());
                            s.flames.add(at.toImmutable());
                        }
                    }
                    for (int i = 0; s.flames.size() < 4 && i < 40; i++) {
                        BlockPos at = stageSpots.get(plan.random.nextInt(stageSpots.size()));
                        if (world.getBlockState(at).isAir() && at.getSquaredDistance(stage) > 16.0 && !s.flames.contains(at)) {
                            plan.set(at, ModBlocks.DREAM_FLAME.getDefaultState());
                            s.flames.add(at.toImmutable());
                        }
                    }
                    break;
                }
                case DOORS: {
                    spawn = room(plan, s, stage);
                    break;
                }
                case SILENCE: {
                    // the bell stands beyond the nightmare; a path of carpet leads to it past the thing itself
                    BlockPos bell = stage.add((int)Math.round(ux * 7), 0, (int)Math.round(uz * 7));
                    plan.set(bell, Blocks.POLISHED_BLACKSTONE_WALL.getDefaultState());
                    plan.set(bell.up(), Blocks.BELL.getDefaultState());
                    s.bell = bell.up();
                    for (int t = -STAGE_R + 1; t <= 6; t++) {
                        BlockPos at = stage.add((int)Math.round(ux * t), 0, (int)Math.round(uz * t));
                        if (world.getBlockState(at).isAir() && Math.abs(t) > 1) {
                            plan.set(at, Blocks.GRAY_CARPET.getDefaultState());
                        }
                    }
                    break;
                }
                case FAMILIAR: {
                    figures(plan, s, d, stage);
                    break;
                }
                default:
                    break;
            }
        }
        if (lead != Fear.DOORS && lead != Fear.FAMILIAR) {
            s.nightmare = summon(world, stage, lead == Fear.CHASE ? NightmareEntity.CHASE : lead == Fear.SILENCE ? NightmareEntity.SILENCE : lead == Fear.DOUBLE ? NightmareEntity.DOUBLE
                : lead == Fear.MIRE ? NightmareEntity.MIRE : NightmareEntity.HEART);
            if (lead == Fear.DOUBLE) {
                s.nightmare.setFace(player.getUuid());
                s.nightmare.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, new ItemStack(ModItems.NIGHTMARE_BLADE));
            }
        }
        if (rules.contains(Fear.LATENESS)) {
            s.goal = new NightmarePropEntity(ModEntities.NIGHTMARE_PROP, world);
            s.goal.setKind(NightmarePropEntity.GOAL);
            s.goal.setPosition(o.getX() + 0.5 + ux * 12.0, o.getY() + 0.3, o.getZ() + 0.5 + uz * 12.0);
            world.spawnEntity(s.goal);
        }
        // the double is not alone: shades come at the dreamer, and every blow struck at them is a blow the double returns.
        // In the other nightmares the thing itself is threat enough, and their rules ask for stillness or for eyes kept on one point.
        int shades = rules.contains(Fear.DOUBLE) ? 2 : 0;
        for (int i = 0; i < shades; i++) {
            DreamWorld.shade(plan, stageSpots.get(plan.random.nextInt(stageSpots.size())), i % 2 == 0 ? EntityType.ZOMBIE : EntityType.SKELETON, false);
        }
        for (Fear f : rules) {
            if (Fear.solved(d, f)) {
                s.ease = 0.6;
            }
        }
        SESSIONS.put(player.getUuid(), s);
        return spawn;
    }

    private static NightmareEntity summon(ServerWorld world, BlockPos at, int mode) {
        NightmareEntity n = new NightmareEntity(ModEntities.NIGHTMARE, world);
        n.setMode(mode);
        n.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
        world.spawnEntity(n);
        return n;
    }

    /** The room of the nightmare of doors: eight doors, every one alike, and the dreamer stands with their back to the one they came by. */
    private static Vec3d room(DreamWorld.Plan plan, Session s, BlockPos stage) {
        BlockState wall = Blocks.DARK_OAK_PLANKS.getDefaultState(), floor = Blocks.STRIPPED_DARK_OAK_WOOD.getDefaultState();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                plan.set(stage.add(dx, -1, dz), floor);
                plan.set(stage.add(dx, 4, dz), wall);
                boolean edge = Math.abs(dx) == 4 || Math.abs(dz) == 4;
                for (int y = 0; y <= 3; y++) {
                    plan.set(stage.add(dx, y, dz), edge ? wall : Blocks.AIR.getDefaultState());
                }
            }
        }
        plan.set(stage.add(0, 3, 0), Blocks.SOUL_LANTERN.getDefaultState().with(net.minecraft.block.LanternBlock.HANGING, true));
        int[][] at = {{-2, -4}, {2, -4}, {-2, 4}, {2, 4}, {-4, -2}, {-4, 2}, {4, -2}, {4, 2}};
        for (int[] a : at) {
            BlockPos p = stage.add(a[0], 0, a[1]);
            Direction out = Math.abs(a[1]) == 4 ? (a[1] < 0 ? Direction.NORTH : Direction.SOUTH) : (a[0] < 0 ? Direction.WEST : Direction.EAST);
            BlockState door = Blocks.DARK_OAK_DOOR.getDefaultState().with(DoorBlock.FACING, out);
            plan.set(p, door.with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
            plan.set(p.up(), door.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
            BlockPos sign = p.up(2).offset(out.getOpposite());
            plan.set(sign, Blocks.DARK_OAK_WALL_SIGN.getDefaultState().with(WallSignBlock.FACING, out.getOpposite()));
            if (plan.world.getBlockEntity(sign) instanceof SignBlockEntity be) {
                be.changeText(text -> text.withMessage(1, Text.translatable("sign.dreamrift.way_out")).withColor(net.minecraft.util.DyeColor.WHITE).withGlowing(true), true);
            }
            s.doors.add(p.toImmutable());
        }
        int e = plan.random.nextInt(at.length);
        s.entry = s.doors.get(e);
        s.room = Vec3d.ofBottomCenter(stage);
        Direction out = Math.abs(at[e][1]) == 4 ? (at[e][1] < 0 ? Direction.NORTH : Direction.SOUTH) : (at[e][0] < 0 ? Direction.WEST : Direction.EAST);
        // one step into the room from the door one came by; DreamWorld turns the dreamer to face the room
        return Vec3d.ofBottomCenter(s.entry.offset(out.getOpposite()));
    }

    /** Six figures of someone the dreamer knows. All but one cast a shadow. */
    private static void figures(DreamWorld.Plan plan, Session s, Dreamer d, BlockPos stage) {
        ServerWorld world = plan.world;
        EntityType<?> type = EntityType.VILLAGER;
        for (String k : d.known) {
            if (k.startsWith("pet.")) {
                EntityType<?> pet = EntityType.get(k.substring(4)).orElse(null);
                if (pet != null) {
                    type = pet;
                }
            }
        }
        int truth = plan.random.nextInt(6);
        double turn = plan.random.nextDouble() * Math.PI * 2.0;
        VillagerProfession profession = Registries.VILLAGER_PROFESSION.getRandom(world.random).map(e -> e.value()).orElse(VillagerProfession.FARMER);
        for (int i = 0; i < 6; i++) {
            double a = turn + Math.PI * 2.0 * i / 6.0;
            BlockPos at = stage.add((int)Math.round(Math.cos(a) * 5.0), 0, (int)Math.round(Math.sin(a) * 5.0));
            Entity e = type.create(world);
            if (!(e instanceof MobEntity mob)) {
                continue;
            }
            float yaw = (float)(MathHelper.atan2(stage.getZ() - at.getZ(), stage.getX() - at.getX()) * 180.0 / Math.PI) - 90.0F;
            mob.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0.0F);
            mob.headYaw = yaw;
            mob.bodyYaw = yaw;
            mob.setAiDisabled(true);
            mob.setInvulnerable(true);
            mob.setSilent(true);
            mob.setPersistent();
            mob.addCommandTag(FIGURE);
            if (mob instanceof net.minecraft.entity.passive.VillagerEntity v) {
                v.setVillagerData(v.getVillagerData().withProfession(profession).withLevel(2));
            }
            world.spawnEntity(mob);
            s.faces.add(mob);
            if (i == truth) {
                s.trueFace = mob;
            } else {
                Direction back = Direction.fromRotation(yaw + 180.0F);
                BlockPos shadow = at.offset(back);
                if (world.getBlockState(shadow).isAir()) {
                    plan.set(shadow, ModBlocks.NIGHTMARE_TRACE.getDefaultState().with(NightmareBlocks.Trace.KIND, NightmareBlocks.Trace.SHADOW).with(NightmareBlocks.Trace.FACING, back));
                }
            }
        }
    }

    /** What the dreamer is handed when the dream starts: in the nightmare of the double, a blade. */
    static void begin(ServerPlayerEntity player, Session s) {
        if (s.rules.contains(Fear.DOUBLE)) {
            net.minecraft.entity.player.PlayerInventory inv = player.getInventory();
            ItemStack held = inv.getStack(inv.selectedSlot);
            inv.setStack(inv.selectedSlot, new ItemStack(ModItems.NIGHTMARE_BLADE));
            if (!held.isEmpty() && !inv.insertStack(held)) {
                player.dropItem(held, false);
            }
        }
        s.prev = player.getPos();
        Net.nightmare(player, true);
        Sonnik.learn(player, "nightmare");
    }

    // ------------------------------------------------------------------------------------------------ the rules at work

    private static boolean facing(ServerPlayerEntity p, Vec3d target, double minDot) {
        Vec3d to = target.subtract(p.getEyePos());
        double len = to.length();
        return len < 0.05 || p.getRotationVec(1.0F).dotProduct(to.multiply(1.0 / len)) >= minDot;
    }

    private static void tick(MinecraftServer server) {
        for (Iterator<Map.Entry<UUID, Session>> it = SESSIONS.entrySet().iterator(); it.hasNext();) {
            Map.Entry<UUID, Session> e = it.next();
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(e.getKey());
            if (player == null || !SleepManager.isDreaming(player)) {
                it.remove();
                continue;
            }
            Session s = e.getValue();
            if (s.solved || s.driven || !player.isAlive()) {
                continue;
            }
            try {
                rules(player, s);
            } catch (RuntimeException ex) {
                com.windykindy49.dreamrift.Dreamrift.LOG.error("A nightmare broke its own rule", ex);
                s.driven = true;
            }
        }
        if (server.getTicks() % 100 == 0) {
            // the mark of a bad dream cannot be washed off with milk: it is the dream that waits, not a potion
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                Dreamer d = DreamerState.peek(server, player.getUuid());
                if (d == null || d.asleep) {
                    continue;
                }
                boolean has = player.hasStatusEffect(ModEffects.BAD_DREAM);
                if (d.badDream && !has) {
                    player.addStatusEffect(new StatusEffectInstance(ModEffects.BAD_DREAM, StatusEffectInstance.INFINITE, 0, true, false, true));
                } else if (!d.badDream && has) {
                    player.removeStatusEffect(ModEffects.BAD_DREAM);
                }
            }
        }
    }

    private static void rules(ServerPlayerEntity p, Session s) {
        ServerWorld world = p.getServerWorld();
        s.ticks++;
        Vec3d pos = p.getPos();
        double speed = s.prev == null ? 0.0 : Math.sqrt((pos.x - s.prev.x) * (pos.x - s.prev.x) + (pos.z - s.prev.z) * (pos.z - s.prev.z));
        boolean jumped = !p.isOnGround() && pos.y > (s.prev == null ? pos.y : s.prev.y) + 0.05 && !p.getAbilities().flying;
        s.prev = pos;
        NightmareEntity n = s.nightmare != null && s.nightmare.isAlive() ? s.nightmare : null;
        if (n != null && n.getY() < DreamWorld.FALL_BELOW + 6) {
            n.refreshPositionAndAngles(s.stage.getX() + 0.5, s.stage.getY(), s.stage.getZ() + 0.5, 0.0F, 0.0F);
        }
        Fear lead = s.rules.get(0);
        boolean leadOpen = s.open(lead);

        if (s.open(Fear.CHASE) && n != null) {
            double dist = n.distanceTo(p);
            boolean seen = dist < 40.0 && facing(p, n.getEyePos(), 0.93) && p.canSee(n);
            if (seen) {
                n.stand(true);
                if (speed < 0.02 && dist < 16.0) {
                    s.look++;
                    if (s.look % 20 == 10) {
                        world.playSound(null, n.getBlockPos(), ModSounds.NIGHTMARE_FADE, SoundCategory.HOSTILE, 0.8F, 0.6F + s.look / 100.0F);
                        world.spawnParticles(ModParticles.DREAM_DUST, n.getX(), n.getBodyY(0.5), n.getZ(), 8, 0.3, 0.8, 0.3, 0.02);
                    }
                } else {
                    s.look = Math.max(0, s.look - 2);
                }
            } else {
                s.look = 0;
                n.pursue(p, p.isSprinting() || speed > 0.2 ? 1.75 : 0.85);
                n.strike(p, 6.0F);
            }
            if (s.look >= 100 * s.ease) {
                solve(p, s, Fear.CHASE);
            }
        }

        if (s.open(Fear.MIRE)) {
            boolean moving = speed > 0.01 || jumped;
            s.struggle = MathHelper.clamp(s.struggle + (moving ? 1.0 + (p.isSprinting() ? 1.0 : 0.0) + (jumped ? 2.0 : 0.0) : -3.0), 0.0, 140.0);
            int amp = (int)(s.struggle / 20.0);
            if (amp > 0) {
                if (!com.windykindy49.dreamrift.bed.Badges.bold(p)) p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 12, Math.min(amp - 1, 5), true, false, false));
                if (s.ticks % 6 == 0) {
                    world.spawnParticles(ModParticles.NIGHTMARE_DUST, p.getX(), p.getY() + 0.1, p.getZ(), 3, 0.25, 0.05, 0.25, 0.0);
                }
                if (amp >= 3 && s.ticks % 25 == 0) {
                    world.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_MUD_STEP, SoundCategory.AMBIENT, 1.0F, 0.6F);
                }
            }
            s.still = moving ? 0 : s.still + 1;
            s.sinceMoved = moving ? 0 : s.sinceMoved + 1;
            if (n != null) {
                n.pursue(p, 0.55);
                // it takes only those who pull; one who is still it passes by
                if (s.sinceMoved < 25 && n.strike(p, 6.0F)) {
                    Vec3d away = n.getPos().subtract(p.getPos()).normalize().multiply(5.0);
                    n.refreshPositionAndAngles(n.getX() + away.x, n.getY(), n.getZ() + away.z, n.getYaw(), 0.0F);
                }
            }
            if (s.still > 0 && s.still % 40 == 0) {
                world.playSound(null, p.getBlockPos(), ModSounds.NIGHTMARE_FADE, SoundCategory.HOSTILE, 0.6F, 0.6F + s.still / 200.0F);
            }
            if (s.still >= 160 * s.ease) {
                solve(p, s, Fear.MIRE);
            }
        }

        if (s.open(Fear.SILENCE) && n != null) {
            double noise = 0.0;
            if (!p.isSneaking() && speed > 0.05) {
                noise += 1.0;
            }
            if (p.isSprinting()) {
                noise += 2.0;
            }
            if (jumped) {
                noise += 3.0;
            }
            if (p.handSwinging) {
                noise += 2.0;
            }
            if (n.distanceTo(p) < 2.2) {
                noise += 2.0;
            }
            s.alert = Math.max(0.0, s.alert + noise - 0.12);
            if (s.lungeBack > 0 && --s.lungeBack == 0) {
                n.refreshPositionAndAngles(s.stage.getX() + 0.5, s.stage.getY(), s.stage.getZ() + 0.5, 0.0F, 0.0F);
            }
            if (noise > 0.0 && s.ticks % 10 == 0) {
                world.spawnParticles(ParticleTypes.SCULK_CHARGE_POP, n.getX(), n.getEyeY() + 0.4, n.getZ(), 2, 0.2, 0.1, 0.2, 0.0);
            }
            if (s.alert >= 30.0 && s.lungeBack == 0) {
                s.alert = 0.0;
                Vec3d to = p.getPos().subtract(n.getPos());
                double len = Math.max(to.length(), 0.01);
                double step = Math.min(8.0, len - 1.4);
                Vec3d at = n.getPos().add(to.multiply(step / len));
                n.refreshPositionAndAngles(at.x, p.getY(), at.z, n.getYaw(), 0.0F);
                world.playSound(null, n.getBlockPos(), ModSounds.NIGHTMARE_LUNGE, SoundCategory.HOSTILE, 1.2F, 1.0F);
                world.spawnParticles(ModParticles.NIGHTMARE_DUST, n.getX(), n.getBodyY(0.5), n.getZ(), 20, 0.4, 0.8, 0.4, 0.02);
                if (n.strike(p, 7.0F)) {
                    s.lungeBack = 40;
                }
            } else {
                n.stand(false);
            }
        }

        if (s.open(Fear.DOUBLE) && n != null) {
            Vec3d front = p.getPos().add(Vec3d.fromPolar(0.0F, p.getYaw()).multiply(3.0));
            if (n.squaredDistanceTo(front) > 1.2) {
                n.goTo(front.x, p.getY(), front.z, 1.15);
            } else {
                n.stand(false);
            }
            n.getLookControl().lookAt(p, 60.0F, 60.0F);
            n.setYaw(p.getYaw() + 180.0F);
            boolean empty = p.getMainHandStack().isEmpty();
            s.unarmed = empty && n.distanceTo(p) < 9.0 ? s.unarmed + 1 : 0;
            n.setLowered(s.unarmed > 10);
            if (s.unarmed == 20) {
                world.playSound(null, n.getBlockPos(), ModSounds.NIGHTMARE_FADE, SoundCategory.HOSTILE, 0.8F, 0.9F);
            }
            if (s.unarmed >= 70 * s.ease) {
                solve(p, s, Fear.DOUBLE);
            }
        }

        if (s.open(Fear.DARKNESS)) {
            darkness(p, s, world);
        }

        if (s.open(Fear.DOORS)) {
            BlockPos bp = p.getBlockPos();
            if (bp.equals(s.entry) || bp.down().equals(s.entry)) {
                solve(p, s, Fear.DOORS);
            } else if (s.doors.contains(bp) || s.doors.contains(bp.down())) {
                s.wrong++;
                for (BlockPos door : s.doors) {
                    BlockState st = world.getBlockState(door);
                    if (st.getBlock() instanceof DoorBlock && st.get(DoorBlock.OPEN)) {
                        world.setBlockState(door, st.with(DoorBlock.OPEN, false), 10);
                    }
                }
                p.teleport(world, s.room.x, s.room.y, s.room.z, world.random.nextFloat() * 360.0F, 0.0F);
                p.damage(p.getDamageSources().magic(), 2.0F);
                world.playSound(null, p.getBlockPos(), ModSounds.NIGHTMARE_LUNGE, SoundCategory.HOSTILE, 0.8F, 0.7F);
                world.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_WOODEN_DOOR_CLOSE, SoundCategory.BLOCKS, 1.0F, 0.6F);
                if (s.wrong == 3 && s.nightmare == null) {
                    s.nightmare = summon(world, BlockPos.ofFloored(s.room.x + 2.0, s.room.y, s.room.z + 2.0), NightmareEntity.CHASE);
                }
            }
            if (n != null) {
                n.pursue(p, 0.7);
                n.strike(p, 5.0F);
            }
        }

        if (s.open(Fear.FALLING)) {
            if (p.isOnGround()) {
                s.holding++;
                BlockPos under = BlockPos.ofFloored(p.getX(), p.getY() - 0.2, p.getZ());
                if (s.ticks % 5 == 0) {
                    s.crumbling.putIfAbsent(under.toImmutable(), 16);
                    BlockPos side = under.add(world.random.nextInt(3) - 1, 0, world.random.nextInt(3) - 1);
                    s.crumbling.putIfAbsent(side.toImmutable(), 22 + world.random.nextInt(12));
                }
                if (s.holding % 50 == 0) {
                    p.damage(p.getDamageSources().magic(), 1.5F);
                    world.playSound(null, p.getBlockPos(), ModSounds.HEART, SoundCategory.AMBIENT, 2.0F, 1.0F);
                }
            }
            for (Iterator<Map.Entry<BlockPos, Integer>> it = s.crumbling.entrySet().iterator(); it.hasNext();) {
                Map.Entry<BlockPos, Integer> c = it.next();
                BlockState st = world.getBlockState(c.getKey());
                if (st.isAir() || st.getBlock() instanceof BedBlock) {
                    it.remove();
                    continue;
                }
                int left = c.getValue() - 1;
                if (left == 8) {
                    // it gives a little first
                    world.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(net.minecraft.particle.ParticleTypes.BLOCK, st), c.getKey().getX() + 0.5, c.getKey().getY() + 1.02, c.getKey().getZ() + 0.5, 12, 0.3, 0.02, 0.3, 0.02);
                    world.playSound(null, c.getKey(), st.getSoundGroup().getHitSound(), SoundCategory.BLOCKS, 0.5F, 0.6F);
                }
                if (left <= 0) {
                    // it goes to dust: nothing is left to stand on, layer after layer
                    it.remove();
                    world.syncWorldEvent(2001, c.getKey(), net.minecraft.block.Block.getRawIdFromState(st));
                    world.setBlockState(c.getKey(), Blocks.AIR.getDefaultState(), 3);
                } else {
                    c.setValue(left);
                }
            }
        }

        if (s.open(Fear.LATENESS)) {
            if (speed > 0.02 || jumped) {
                s.moved = true;
            }
            if (s.goal != null && !s.goal.isRemoved() && speed > 0.005) {
                Vec3d away = new Vec3d(s.goal.getX() - p.getX(), 0.0, s.goal.getZ() - p.getZ());
                double len = Math.max(away.length(), 0.01);
                if (len < 26.0) {
                    Vec3d next = s.goal.getPos().add(away.multiply(speed * 1.7 / len));
                    double ox = next.x - (s.origin.getX() + 0.5), oz = next.z - (s.origin.getZ() + 0.5);
                    double far = Math.sqrt(ox * ox + oz * oz);
                    if (far > DreamWorld.EDGE - 8) {
                        // at the rim it slides along it instead of stopping
                        double a = Math.atan2(oz, ox) + speed * 0.06;
                        next = new Vec3d(s.origin.getX() + 0.5 + Math.cos(a) * (DreamWorld.EDGE - 8), next.y, s.origin.getZ() + 0.5 + Math.sin(a) * (DreamWorld.EDGE - 8));
                    }
                    s.goal.setPosition(next.x, p.getY() + 0.3, next.z);
                }
            }
            if (--s.strikeIn <= 0) {
                s.strikeIn = 80;
                s.strike = s.moved ? 1 : s.strike + 1;
                s.moved = false;
                world.playSound(null, p.getBlockPos(), ModSounds.CLOCK_STRIKE, SoundCategory.AMBIENT, 2.5F, 0.7F + s.strike * 0.05F);
                if (s.strike >= Math.round(8 * s.ease)) {
                    solve(p, s, Fear.LATENESS);
                }
            }
        }

        // a heart that only waits still bites what comes too near
        if (n != null && n.getMode() == NightmareEntity.HEART && (lead == Fear.DARKNESS || lead == Fear.LATENESS || lead == Fear.FALLING || !leadOpen)) {
            n.stand(false);
            n.strike(p, 5.0F);
        }
    }

    private static void darkness(ServerPlayerEntity p, Session s, ServerWorld world) {
        int lit = 0;
        BlockPos last = null;
        for (BlockPos f : s.flames) {
            BlockState st = world.getBlockState(f);
            if (!st.isOf(ModBlocks.DREAM_FLAME) || !st.get(NightmareBlocks.Flame.LIT)) {
                continue;
            }
            Vec3d c = Vec3d.ofCenter(f);
            boolean seen = c.squaredDistanceTo(p.getEyePos()) < 48.0 * 48.0 && facing(p, c, 0.6);
            int u = seen ? 0 : s.unseen.getOrDefault(f, 0) + 1;
            s.unseen.put(f, u);
            if (u > 30 && s.wisp == null) {
                world.setBlockState(f, st.with(NightmareBlocks.Flame.LIT, false), 3);
                world.playSound(null, f, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 0.5F, 1.4F);
                world.spawnParticles(ParticleTypes.SMOKE, c.x, c.y + 0.3, c.z, 6, 0.1, 0.2, 0.1, 0.01);
            } else {
                lit++;
                last = f;
            }
        }
        Vec3d heart = Vec3d.ofBottomCenter(s.stage).add(0.0, 1.2, 0.0);
        if (s.wisp != null && !s.wisp.isRemoved()) {
            Vec3d w = s.wisp.getPos();
            if (facing(p, w, 0.75)) {
                s.wispUnseen = 0;
                if (w.squaredDistanceTo(p.getPos()) < 49.0) {
                    Vec3d to = heart.subtract(w);
                    double len = to.length();
                    if (len < 1.4) {
                        s.wisp.discard();
                        s.wisp = null;
                        solve(p, s, Fear.DARKNESS);
                        return;
                    }
                    s.wisp.setPosition(w.add(to.multiply(Math.min(0.12, len) / len)));
                }
            } else if (++s.wispUnseen > 25) {
                world.playSound(null, s.wisp.getBlockPos(), SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 1.0F, 0.8F);
                s.wisp.discard();
                s.wisp = null;
                s.relight = 1;
            }
            return;
        }
        if (s.relight > 0) {
            if (s.relight == 1) {
                p.damage(p.getDamageSources().magic(), 4.0F);
                world.playSound(null, p.getBlockPos(), ModSounds.NIGHTMARE_LUNGE, SoundCategory.HOSTILE, 1.0F, 0.8F);
            }
            if (++s.relight > 60) {
                s.relight = 0;
                s.unseen.clear();
                for (BlockPos f : s.flames) {
                    BlockState st = world.getBlockState(f);
                    if (st.isAir() || st.isOf(ModBlocks.DREAM_FLAME)) {
                        world.setBlockState(f, ModBlocks.DREAM_FLAME.getDefaultState(), 3);
                    }
                }
            }
            return;
        }
        if (lit == 0) {
            s.relight = 1;
        } else if (lit == 1 && last != null && last.getSquaredDistance(p.getBlockPos()) < 16.0) {
            // the last flame leaves its place and has to be walked to the heart of the nightmare
            world.setBlockState(last, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
            s.wisp = new NightmarePropEntity(ModEntities.NIGHTMARE_PROP, world);
            s.wisp.setKind(NightmarePropEntity.WISP);
            s.wisp.setPosition(last.getX() + 0.5, last.getY() + 1.0, last.getZ() + 0.5);
            world.spawnEntity(s.wisp);
            s.wispUnseen = 0;
            world.playSound(null, last, SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.BLOCKS, 0.6F, 1.5F);
        }
    }

    private static void touch(ServerPlayerEntity p, Session s, Entity figure) {
        ServerWorld world = p.getServerWorld();
        if (figure == s.trueFace) {
            world.spawnParticles(ModParticles.NIGHTMARE_DUST, figure.getX(), figure.getBodyY(0.5), figure.getZ(), 40, 0.3, 0.7, 0.3, 0.05);
            figure.discard();
            solve(p, s, Fear.FAMILIAR);
            return;
        }
        s.wrong++;
        s.faces.remove(figure);
        ShadeEntity shade = new ShadeEntity(ModEntities.SHADE, world);
        shade.setSource(figure.getType());
        shade.refreshPositionAndAngles(figure.getX(), figure.getY(), figure.getZ(), figure.getYaw(), 0.0F);
        shade.setPersistent();
        figure.discard();
        world.spawnEntity(shade);
        shade.setTarget(p);
        world.playSound(null, p.getBlockPos(), ModSounds.NIGHTMARE_LUNGE, SoundCategory.HOSTILE, 1.0F, 1.1F);
    }

    /** Falling out of the dream. In the nightmare of falling the bottom is the way out: returns true when the fall was the answer. */
    public static boolean onFall(ServerPlayerEntity p) {
        Session s = SESSIONS.get(p.getUuid());
        if (s == null || !s.open(Fear.FALLING)) {
            return false;
        }
        ServerWorld world = p.getServerWorld();
        BlockPos o = s.origin;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos at = o.add(dx, -1, dz);
                if (world.getBlockState(at).isAir()) {
                    world.setBlockState(at, ModBlocks.DREAMSTONE.getDefaultState(), 3);
                }
            }
        }
        s.crumbling.clear();
        p.teleport(world, o.getX() + 0.5, o.getY() + 1.0, o.getZ() + 1.5, p.getYaw(), 0.0F);
        p.fallDistance = 0.0F;
        p.setVelocity(Vec3d.ZERO);
        p.velocityModified = true;
        solve(p, s, Fear.FALLING);
        return true;
    }

    // ------------------------------------------------------------------------------------------------ how it ends

    private static void solve(ServerPlayerEntity p, Session s, Fear fear) {
        if (!s.done.add(fear)) {
            return;
        }
        ServerWorld world = p.getServerWorld();
        world.playSound(null, p.getBlockPos(), ModSounds.NIGHTMARE_SOLVED, SoundCategory.PLAYERS, 1.0F, 1.0F);
        if (s.done.containsAll(s.rules)) {
            solved(p, s);
        } else {
            p.sendMessage(Text.translatable("message.dreamrift.nightmare.one_down"), true);
            if (s.nightmare != null && s.nightmare.isAlive()) {
                s.nightmare.setMode(NightmareEntity.HEART);
                s.nightmare.refreshPositionAndAngles(s.stage.getX() + 0.5, s.stage.getY(), s.stage.getZ() + 0.5, 0.0F, 0.0F);
            }
        }
    }

    private static void calm(ServerPlayerEntity p, Session s) {
        ServerWorld world = p.getServerWorld();
        if (s.nightmare != null && !s.nightmare.isRemoved()) {
            world.spawnParticles(ModParticles.NIGHTMARE_DUST, s.nightmare.getX(), s.nightmare.getBodyY(0.5), s.nightmare.getZ(), 60, 0.4, 0.9, 0.4, 0.06);
            s.nightmare.discard();
        }
        for (NightmarePropEntity prop : new NightmarePropEntity[]{s.wisp, s.goal}) {
            if (prop != null) {
                prop.discard();
            }
        }
        for (Entity f : s.faces) {
            f.discard();
        }
        for (ShadeEntity shade : world.getEntitiesByClass(ShadeEntity.class, new net.minecraft.util.math.Box(s.origin).expand(DreamWorld.EDGE + 20, 100.0, DreamWorld.EDGE + 20), e -> true)) {
            world.spawnParticles(ModParticles.NIGHTMARE_DUST, shade.getX(), shade.getBodyY(0.5), shade.getZ(), 12, 0.3, 0.6, 0.3, 0.03);
            shade.discard();
        }
        p.removeStatusEffect(StatusEffects.SLOWNESS);
        net.minecraft.entity.player.PlayerInventory inv = p.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            if (inv.getStack(i).isOf(ModItems.NIGHTMARE_BLADE)) {
                inv.setStack(i, ItemStack.EMPTY);
            }
        }
        Net.nightmare(p, false);
    }

    private static void solved(ServerPlayerEntity p, Session s) {
        ServerWorld world = p.getServerWorld();
        Dreamer d = DreamerState.of(p);
        s.solved = true;
        calm(p, s);
        if (Trials.running(d)) {
            // in a dream that was bottled to be run the answer opens the chest and nothing more: no dreams are left, no onirite is hardened,
            // and the rule is not written into the book of whoever answered it
            d.nightmare = "";
            Text told = null;
            for (Fear f : s.rules) {
                Text name = Text.translatable("fear.dreamrift." + f.id);
                told = told == null ? name : Text.translatable("message.dreamrift.and", told, name);
            }
            p.sendMessage(Text.translatable("message.dreamrift.trial.rule_answered", told), false);
            world.spawnParticles(ModParticles.DREAM_DUST, p.getX(), p.getY() + 1.0, p.getZ(), 40, 2.0, 1.0, 2.0, 0.02);
            return;
        }
        if (SleepManager.swap(p, com.windykindy49.dreamrift.registry.ModItems.MATURE_ONIRITE, com.windykindy49.dreamrift.registry.ModItems.REINFORCED_ONIRITE)) {
            // ripe onirite that was carried through a beaten nightmare comes out of it hardened
            p.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.onirite.reinforced"), false);
        }
        d.nightmare = "";
        boolean own = d.hostType.isEmpty();
        if (own) {
            d.badDream = false;
            d.badRule = "";
            p.removeStatusEffect(ModEffects.BAD_DREAM);
        } else if (d.hostUuid != null) {
            ServerWorld where = p.getServer().getWorld(net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
            Entity host = where == null ? null : where.getEntity(d.hostUuid);
            if (host instanceof MobEntity mob) {
                Healing.healed(p, d, mob);
                if (mob instanceof net.minecraft.entity.passive.VillagerEntity villager) {
                    VillageStory.onHealed(p, d, villager);
                }
            }
        }
        d.earned.add("fearless");
        d.bump("nightmares_solved", 1);
        Companions.onNightmareSolved(d);
        long tonight = com.windykindy49.dreamrift.plane.Nights.night(p.getServer()) + 1;
        if (d.memory.getLong("star_nightmare") != tonight) {
            d.memory.putLong("star_nightmare", tonight);
            Stars.earn(p, "nightmare");
        }
        Text names = null;
        for (Fear f : s.rules) {
            d.known.add("fear." + f.id);
            Sonnik.learn(p, "fear_" + f.id);
            Text name = Text.translatable("fear.dreamrift." + f.id);
            names = names == null ? name : Text.translatable("message.dreamrift.and", names, name);
        }
        p.sendMessage(Text.translatable("message.dreamrift.nightmare.solved", names), false);
        Sonnik.learn(p, "fears");
        // what a beaten nightmare leaves: dreams, and a scrap of itself
        int motes = 16 + world.random.nextInt(9);
        for (int i = 0; i < motes; i++) {
            DreamMoteEntity mote = new DreamMoteEntity(ModEntities.DREAM_MOTE, world);
            double a = world.random.nextDouble() * Math.PI * 2.0, r = 1.5 + world.random.nextDouble() * 3.0;
            mote.setPosition(p.getX() + Math.cos(a) * r, p.getY() + 0.8 + world.random.nextDouble() * 1.4, p.getZ() + Math.sin(a) * r);
            world.spawnEntity(mote);
        }
        ItemEntity scrap = new ItemEntity(world, p.getX(), p.getY() + 0.5, p.getZ(), new ItemStack(ModItems.NIGHTMARE_SCRAP));
        scrap.setPickupDelay(10);
        scrap.setNeverDespawn();
        world.spawnEntity(scrap);
        world.spawnParticles(ModParticles.DREAM_DUST, p.getX(), p.getY() + 1.0, p.getZ(), 80, 3.0, 1.5, 3.0, 0.02);
        if (own && d.rank < Dreamer.RANK_LUCID) {
            d.rank = Dreamer.RANK_LUCID;
            p.sendMessage(Text.translatable("message.dreamrift.rank.lucid"), false);
            world.playSound(null, p.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.7F, 1.2F);
            Sonnik.learn(p, "lucid");
            // and with that comes building in one's own dream
            Sonnik.learn(p, "building");
        }
        if (own) {
            Seepage.onNightmare(p, d, true);
        }
    }

    private static void drivenOff(ServerPlayerEntity p, Session s) {
        s.driven = true;
        ServerWorld world = p.getServerWorld();
        s.nightmare = null;
        calm(p, s);
        p.sendMessage(Text.translatable("message.dreamrift.nightmare.driven").formatted(Formatting.RED), false);
        for (int i = 0; i < 2 + world.random.nextInt(3) && !Trials.running(DreamerState.of(p)); i++) {
            DreamMoteEntity mote = new DreamMoteEntity(ModEntities.DREAM_MOTE, world);
            mote.setPosition(p.getX() + world.random.nextDouble() * 3.0 - 1.5, p.getY() + 1.0, p.getZ() + world.random.nextDouble() * 3.0 - 1.5);
            world.spawnEntity(mote);
        }
    }

    /** The dream is over. A nightmare that was not beaten by its rule waits for the next night. */
    public static void end(ServerPlayerEntity p, Dreamer d) {
        Session s = SESSIONS.remove(p.getUuid());
        d.nightmare = "";
        if (s == null || s.solved) {
            return;
        }
        if (d.hostType.isEmpty()) {
            for (Fear f : s.rules) {
                if (!s.done.contains(f)) {
                    d.badDream = true;
                    d.badRule = f.id;
                    break;
                }
            }
            if (s.driven) {
                Seepage.onNightmare(p, d, false);
            }
        }
        net.minecraft.entity.player.PlayerInventory inv = p.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            if (inv.getStack(i).isOf(ModItems.NIGHTMARE_BLADE)) {
                inv.setStack(i, ItemStack.EMPTY);
            }
        }
    }

    /** A door was drawn and shut behind one: the nightmare stays on the other side of it. It is not solved, but nothing of it comes along into the day. */
    public static void shutOut(ServerPlayerEntity p, Dreamer d) {
        Session s = SESSIONS.get(p.getUuid());
        if (s != null) {
            s.rules.forEach(f -> s.done.add(f));
            s.driven = false;
        }
        end(p, d);
    }
}
