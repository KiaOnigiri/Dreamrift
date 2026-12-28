package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.forge.Forge;
import com.windykindy49.dreamrift.forge.ForgeBlock;
import com.windykindy49.dreamrift.item.MidnightItems;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import com.windykindy49.dreamrift.quiet.entity.MoonMothEntity;
import com.windykindy49.dreamrift.quiet.entity.SeatEntity;
import com.windykindy49.dreamrift.quiet.entity.WatchmanEntity;
import com.windykindy49.dreamrift.quiet.guards.PlushEntity;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.SculkShriekerBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;

/** Nights of the quiet hour for the tours: somebody or something that is watched over, two chairs, and one or two real games. Never shipped. */
public final class DevQuietTour {
    public static final int CHILD = 0, SMITH = 1, COCK = 2, EGG = 3, GARDEN = 4, GOLEM = 5, BELOW = 6, FORGE = 7, SACK = 8, SILK = 9, SELF = 10, THINGS = 11;
    /** Nobody wakes of anything while there is still something to be seen. */
    public static boolean steady;
    private static boolean beaten;
    private static BlockPos b = BlockPos.ORIGIN;
    private static final BlockPos[] CHAIRS = new BlockPos[2];
    private static int five = -1;

    private DevQuietTour() {
    }

    private static void say(ServerPlayerEntity p, String what) {
        Dreamrift.LOG.info("AFAR TOUR quiet, " + p.getEntityName() + ": " + what);
    }

    private static int who(ServerPlayerEntity p) {
        return p.getEntityName().equals("One") ? 0 : 1;
    }

    /** A place by itself in the air, with whoever is to be watched over, and night. */
    public static void lays(ServerPlayerEntity one, int kind, BlockPos at) {
        ServerWorld w = one.getServer().getOverworld();
        b = at;
        steady = true;
        w.setTimeOfDay(w.getTimeOfDay() / 24000L * 24000L + (kind == GARDEN ? 24000L : 0L) + 15200L);
        DevHouses.land(w, b, 24);
        BlockState chair = QuietThings.CHAIR.getDefaultState();
        if (kind == GARDEN) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -2; z <= 2; z++) {
                    w.setBlockState(b.add(x, -1, z), z == 0 ? Blocks.WATER.getDefaultState() : Blocks.FARMLAND.getDefaultState().with(FarmlandBlock.MOISTURE, 7), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                    if (z != 0) {
                        BlockState s = (z == -2 ? Blocks.WHEAT : z == -1 ? Blocks.CARROTS : z == 1 ? Blocks.POTATOES : Blocks.BEETROOTS).getDefaultState();
                        w.setBlockState(b.add(x, 0, z), s.getBlock() instanceof CropBlock c ? c.withAge(c.getMaxAge() / 2) : s, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                    }
                }
            }
            CHAIRS[0] = b.add(-1, 0, -4);
            CHAIRS[1] = b.add(1, 0, -4);
            w.setBlockState(CHAIRS[0], chair.with(ChairBlock.FACING, Direction.SOUTH));
            w.setBlockState(CHAIRS[1], chair.with(ChairBlock.FACING, Direction.SOUTH));
        } else {
            DevHouses.room(w, b, true);
            w.setBlockState(b.add(3, 1, 3), Blocks.WALL_TORCH.getDefaultState().with(net.minecraft.block.WallTorchBlock.FACING, Direction.WEST));
            BlockPos head = b.add(0, 0, -2);
            CHAIRS[0] = head.east(2);
            CHAIRS[1] = head.west(2);
            if (kind == SELF || kind == THINGS) {
                DevHouses.bed(w, head);
                if (kind == SELF) {
                    one.setSpawnPoint(w.getRegistryKey(), head, 0.0F, true, false);
                }
            } else if (kind >= GOLEM || kind == EGG) {
                w.setBlockState(CHAIRS[0], chair.with(ChairBlock.FACING, Direction.WEST));
                watched(w, kind, head);
            } else {
                DevHouses.bed(w, head);
                DevHouses.sleeper(w, head, kind == CHILD, kind == CHILD ? VillagerProfession.NONE : VillagerProfession.TOOLSMITH);
            }
            w.setBlockState(CHAIRS[1], chair.with(ChairBlock.FACING, Direction.EAST));
        }
        for (BlockPos c : CHAIRS) {
            if (w.getBlockEntity(c) instanceof ChairBlock.Kept k) {
                k.owner = one.getUuid();
            }
        }
    }

    private static void watched(ServerWorld w, int kind, BlockPos at) {
        if (kind == GOLEM || kind == SACK) {
            LivingEntity e = kind == GOLEM ? EntityType.IRON_GOLEM.create(w) : ModEntities.SANDMAN.create(w);
            e.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
            e.setOnGround(true);
            w.spawnEntity(e);
        } else {
            w.setBlockState(at, kind == EGG ? QuietThings.EGG.getDefaultState() : kind == FORGE ? ModBlocks.ONIRIC_FORGE.getDefaultState() : kind == SILK ? QuietMore.COCOON.getDefaultState()
                : Blocks.SCULK_SHRIEKER.getDefaultState().with(SculkShriekerBlock.CAN_SUMMON, true));
            if (kind == FORGE && w.getBlockEntity(at) instanceof ForgeBlock.Entity f) {
                // (there is something in it that takes a night)
                ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
                Forge.open(sword, 1);
                Forge.Combo easy = Forge.combos().stream().filter(c -> !c.big() && c.essence().isEmpty() && c.vial() == 0 && c.catalysts().size() == 1 && Forge.fits(c.target(), sword)).findFirst().orElseThrow();
                f.setStack(ForgeBlock.THING, sword);
                f.setStack(ForgeBlock.CRYSTAL, new ItemStack(ModItems.MATURE_ONIRITE));
                f.setStack(ForgeBlock.FIRST, easy.catalysts().get(0).getMatchingStacks()[0].copyWithCount(1));
            }
        }
    }

    /** Somebody who has done what opens this chapter, before their chair. */
    public static void goes(ServerPlayerEntity p) {
        Dreamer d = DreamerState.of(p);
        d.awakened = true;
        d.rank = Math.max(d.rank, Dreamer.RANK_SLEEPER);
        Quiet.data(d).putInt(Quiet.CRADLES, 3);
        if (d.count(Quiet.WATCHES) < Quiet.OLD_HAND) {
            d.bump(Quiet.WATCHES, Quiet.OLD_HAND);
            d.bump(MidnightItems.WINS, 1);
            d.bump(Nest.WINS, 1);
        }
        p.setInvulnerable(true);
        p.stopRiding();
        Vec3d at = Vec3d.ofBottomCenter(b).add(who(p) == 0 ? 0.8 : -0.8, 0.0, b.getZ() > 0 && CHAIRS[0].getZ() == b.getZ() - 4 ? -6.0 : 1.5);
        p.teleport(p.getServer().getOverworld(), at.x, at.y, at.z, 180.0F, 10.0F);
    }

    public static void sits(ServerPlayerEntity p) {
        BlockPos c = CHAIRS[who(p)];
        ServerWorld w = p.getServer().getOverworld();
        // (the game on the other side clicks about, and may have sat down by itself, or be crouching)
        say(p, "before the chair: rides " + p.getVehicle() + ", crouches " + p.isSneaking() + ", free " + SeatEntity.free(w, c));
        p.stopRiding();
        p.setSneaking(false);
        say(p, "sits down: " + (w.getBlockState(c).contains(ChairBlock.FACING) && SeatEntity.sit(p, c, w.getBlockState(c).get(ChairBlock.FACING).asRotation())));
    }

    public static boolean there(ServerPlayerEntity p) {
        return QuietWorld.is(p.getWorld());
    }

    /** What one has with one is set down as a player does it, before the clock strikes ten. */
    public static void guards(ServerPlayerEntity p) {
        Duty duty = Duty.of(p.getUuid());
        if (duty == null) {
            say(p, "is at no watch");
            return;
        }
        int n = 0;
        for (Item what : new Item[]{QuietThings.THROWER_ITEM, QuietThings.SINGER_ITEM, net.minecraft.item.Items.RED_CARPET, net.minecraft.item.Items.LANTERN}) {
            BlockPos at = null;
            for (int x = -6; x <= 6 && at == null; x += 2) {
                BlockPos q = duty.island.here.add(x, 0, 9 + n);
                for (int y = 4; y > -5 && at == null; y--) {
                    if (duty.world.getBlockState(q.up(y)).isAir() && duty.world.getBlockState(q.up(y - 1)).isOpaqueFullCube(duty.world, q.up(y - 1))) {
                        at = q.up(y);
                    }
                }
            }
            if (at == null) {
                continue;
            }
            p.networkHandler.requestTeleport(at.getX() + 0.5, at.getY(), at.getZ() + 2.5, 180.0F, 40.0F);
            ItemStack had = p.getMainHandStack().copy();
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(what));
            p.interactionManager.interactBlock(p, duty.world, p.getMainHandStack(), Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofBottomCenter(at), Direction.UP, at.down(), false));
            say(p, what + " stands: " + !duty.world.getBlockState(at).isAir());
            p.setStackInHand(Hand.MAIN_HAND, had);
            n++;
        }
    }

    /** The clock is put forward, to so many minutes after ten. */
    public static void late(ServerPlayerEntity p, int minutes) {
        Duty duty = Duty.of(p.getUuid());
        if (duty == null) {
            say(p, "is at no watch");
            return;
        }
        duty.ticks = Math.max(duty.ticks, duty.ten + Math.round(minutes / 60.0F * (Duty.HOUR + Duty.LULL)));
        QuietNet.clock(p, duty);
        say(p, "it is " + minutes + " after ten, " + duty.foes.size() + " have come");
    }

    public static void tick(ServerPlayerEntity one) {
        Duty duty = steady && there(one) ? Duty.of(one.getUuid()) : null;
        if (duty != null && duty.ward instanceof Thing t) {
            t.has = Math.max(45.0F, t.has);
        }
        if (duty != null && duty.asksNow() && five != duty.more) {
            // (twice they are given five minutes more, and then it is morning)
            five = duty.more;
            say(one, "five minutes more are asked for, there have been " + duty.more);
        }
        if (duty != null && duty.ward instanceof Sleeper s) {
            s.depth = Math.max(45.0F, s.depth);
        }
        // (he can be hurt only while he is down, or lies)
        if (beaten && duty != null && duty.cock != null && duty.cock.damage(one.getDamageSources().playerAttack(one), 2000.0F)) {
            beaten = false;
            say(one, "he lies: " + !duty.cock.isAlive());
        }
    }

    public static void cock(ServerPlayerEntity one) {
        Duty duty = Duty.of(one.getUuid());
        if (duty != null && duty.cock == null) {
            Daybreak.comes(duty);
        }
    }

    public static void beats(ServerPlayerEntity one) {
        beaten = true;
    }

    /** Whoever sleeps opens their eyes. */
    public static void wakes(ServerPlayerEntity one) {
        Duty duty = Duty.of(one.getUuid());
        steady = false;
        if (duty != null && duty.ward instanceof Sleeper s) {
            s.depth = 0.0F;
        }
    }

    /** It is six, and nobody has come for it. */
    public static void ends(ServerPlayerEntity one) {
        Duty duty = Duty.of(one.getUuid());
        if (duty != null) {
            duty.end(true);
        }
    }

    public static void comes(ServerPlayerEntity one, boolean garden) {
        Duty duty = Duty.of(one.getUuid());
        if (duty == null) {
            say(one, "is at no watch");
            return;
        }
        Vec3d o = Vec3d.ofBottomCenter(duty.island.here);
        for (Hours.Who w : garden ? new Hours.Who[]{Hours.Who.MOTH, Hours.Who.MOTH, Hours.Who.SNAIL}
            : duty.ward.night() == Hours.Night.FORGE || duty.ward.night() == Hours.Night.SACK ? new Hours.Who[]{Hours.Who.THIEF, Hours.Who.THIEF, Hours.Who.DROP}
            : duty.ward.night() == Hours.Night.SILK ? new Hours.Who[]{Hours.Who.MAGPIE, Hours.Who.MAGPIE, Hours.Who.MOTH}
            : duty.ward.night() == Hours.Night.BELOW ? new Hours.Who[]{Hours.Who.CREAK, Hours.Who.SLEEPLESS, Hours.Who.THOUGHT} : new Hours.Who[]{Hours.Who.CHILL, Hours.Who.SHADOW}) {
            duty.send(w, new Duty.Gate(0, o.add(one.getRandom().nextInt(7) - 3, 0.0, 10.0)), 0);
        }
    }

    /** What is told of the morning after, and the man with the cart, if he has come. */
    public static void morning(ServerPlayerEntity one) {
        ServerWorld w = one.getServer().getOverworld();
        // (the hours of this night have been put forward, so that nobody has stood it: he is sent for)
        Payday.comes(w, CHAIRS[0]);
        WatchmanEntity man = w.getEntitiesByClass(WatchmanEntity.class, new net.minecraft.util.math.Box(b).expand(40.0), e -> true).stream().findFirst().orElse(null);
        say(one, "the man with the cart: " + (man == null ? "nowhere" : man.getBlockPos().toShortString()) + ", sits " + one.hasVehicle());
        if (man != null) {
            one.stopRiding();
            one.networkHandler.requestTeleport(man.getX(), man.getY(), man.getZ() + 1.8, 180.0F, 0.0F);
            say(one, "he sells: " + man.interact(one, Hand.MAIN_HAND));
        }
    }

    /** It has struck six, and whoever sleeps would like five minutes more: they are asked for, and given. */
    public static void asks(ServerPlayerEntity one) {
        Duty duty = Duty.of(one.getUuid());
        if (duty == null) {
            say(one, "is at no watch");
            return;
        }
        Duty.FIVE = 1;
        five = -1;
        duty.foes.values().forEach(Entity::discard);
        duty.ticks = Math.max(duty.ticks, duty.start(duty.hours) + 2);
        duty.dawns();
    }

    public static void yes(ServerPlayerEntity one) {
        Duty duty = Duty.of(one.getUuid());
        if (duty != null && there(one)) {
            one.stopRiding();
            BlockPos c = duty.island.dreamt(CHAIRS[who(one)]);
            BlockState s = duty.world.getBlockState(c);
            say(one, "sits down again: " + (s.contains(ChairBlock.FACING) && SeatEntity.sit(one, c, s.get(ChairBlock.FACING).asRotation())) + ", asked " + duty.asksNow());
        }
    }

    public static void more(ServerPlayerEntity one) {
        Duty duty = Duty.of(one.getUuid());
        say(one, duty == null ? "is at no watch" : "the so many-eth five minutes: " + duty.more + ", " + duty.foes.size() + " have come");
    }

    /** He who sleeps below is woken, and goes about. */
    public static void roused(ServerPlayerEntity one) {
        Duty duty = Duty.of(one.getUuid());
        if (duty == null) {
            say(one, "is at no watch");
            return;
        }
        Below.SEEKS = 160;
        duty.ward.beset(1000.0F);
    }

    /** What has come of it stands about the house: whoever is of plush and carries somebody, a heart, the flags, the book in both hands, and a moth to fly on. */
    public static void things(ServerPlayerEntity one) {
        ServerWorld w = one.getServer().getOverworld();
        // (by day, for whoever comes to him of an evening is put to bed)
        w.setTimeOfDay(w.getTimeOfDay() / 24000L * 24000L + 30000L);
        w.setBlockState(b.add(-2, 0, 8), QuietMore.HEART.getDefaultState());
        w.setBlockState(b.add(2, 0, 8), QuietMore.COCOON.getDefaultState());
        Set<UUID> me = Set.of(one.getUuid());
        BlockPos owl = b.add(0, 0, 9);
        w.setBlockState(owl, Registries.BLOCK.get(Dreamrift.id("stone_owl")).getDefaultState());
        for (int n = 0; n < Stripes.THIRD; n++) {
            Stripes.served(w, owl, me);
        }
        PlushEntity e = QuietThings.PLUSH.create(w);
        e.sets(one, Vec3d.ofBottomCenter(b.add(0, 0, 6)), 0.0F);
        w.spawnEntity(e);
        for (int n = 0; n < 9; n++) {
            Logbook.writes(one.getServer(), n % 6, Text.literal("Old Tom"), Set.of("One", "Two"), 8, n % 3, true, n % 3);
        }
    }

    public static void carried(ServerPlayerEntity p) {
        ServerWorld w = p.getServer().getOverworld();
        p.stopRiding();
        // (the game on the other side may be crouching)
        p.setSneaking(false);
        p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
        // (it needs a while till its wings are dry)
        MoonMothEntity m = QuietMore.MOON_MOTH.create(w);
        m.refreshPositionAndAngles(b.getX() + who(p) * 5 - 2.0, b.getY(), b.getZ() + 12.5, 0.0F, 0.0F);
        m.hatches(p.getUuid());
        w.spawnEntity(m);
        if (who(p) == 0) {
            PlushEntity e = w.getEntitiesByClass(PlushEntity.class, new net.minecraft.util.math.Box(b).expand(24.0), x -> true).stream().findFirst().orElse(null);
            if (e != null) {
                p.networkHandler.requestTeleport(e.getX(), e.getY(), e.getZ() + 2.0, 180.0F, 0.0F);
                e.interact(p, Hand.MAIN_HAND);
            }
            say(p, "on somebody's shoulders: " + p.hasVehicle());
        } else {
            p.networkHandler.requestTeleport(b.getX() + 3.5, b.getY(), b.getZ() + 11.5, 160.0F, 5.0F);
        }
    }

    public static void reads(ServerPlayerEntity p) {
        p.stopRiding();
        p.getServerWorld().setTimeOfDay(p.getServerWorld().getTimeOfDay() / 24000L * 24000L + 15200L);
        p.setStackInHand(Hand.MAIN_HAND, new ItemStack(QuietGear.LOGBOOK));
        p.interactionManager.interactItem(p, p.getServerWorld(), p.getMainHandStack(), Hand.MAIN_HAND);
    }

    public static void flies(ServerPlayerEntity p) {
        ServerWorld w = p.getServer().getOverworld();
        p.closeHandledScreen();
        p.setSneaking(false);
        p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
        MoonMothEntity m = w.getEntitiesByClass(MoonMothEntity.class, new net.minecraft.util.math.Box(b).expand(40.0), x -> x.isOwner(p)).stream().findFirst().orElse(null);
        if (m == null) {
            say(p, "has no moth");
            return;
        }
        m.refreshPositionAndAngles(b.getX() + who(p) * 5 - 2.0, b.getY() + 5.0, b.getZ() + 12.5, 0.0F, 0.0F);
        p.networkHandler.requestTeleport(m.getX(), m.getY(), m.getZ() + 0.6, 0.0F, -12.0F);
        m.interact(p, Hand.MAIN_HAND);
        say(p, "flies: " + p.hasVehicle() + (m.hatching() ? ", its wings are wet" : ""));
    }

    public static void lands(ServerPlayerEntity p) {
        say(p, "is still on it: " + (p.getVehicle() instanceof MoonMothEntity) + ", at " + p.getBlockPos().toShortString());
        if (p.getVehicle() instanceof MoonMothEntity m) {
            p.stopRiding();
            m.discard();
        }
    }
}
