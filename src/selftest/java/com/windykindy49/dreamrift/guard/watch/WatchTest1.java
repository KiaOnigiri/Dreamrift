package com.windykindy49.dreamrift.guard.watch;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.until;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Snapshot;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.entity.UninvitedEntity;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.night.Grounds;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.TargetPredicate;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The stone owl: where it sits, whom it notices and how it says so, who may turn it, what phantoms make of it, and what becomes of it in a dream. */
public final class WatchTest1 {
    static final BlockPos AT = new BlockPos(-200, Y, -200);
    public static MinecraftServer server;
    public static ServerPlayerEntity anna, bob;
    public static final List<Entity> made = new ArrayList<>();
    public static final List<String> said = new ArrayList<>(), heard = new ArrayList<>();
    private static double nearest;
    private static PhantomEntity phantom;
    private static BlockPos dreamt;

    private WatchTest1() {
    }

    // ------------------------------------------------------------------------------------------------ the words both sittings are written in

    public static void note(String s) {
        Dreamrift.LOG.info("SELFTEST note: the watch: " + s);
    }

    public static Item item(String id) {
        return Registries.ITEM.get(Dreamrift.id(id));
    }

    public static void hold(ServerPlayerEntity p, ItemStack stack) {
        p.getInventory().selectedSlot = 0;
        p.getInventory().setStack(0, stack);
    }

    /** All that a player's game has been told since it was last asked. */
    public static void listen(ServerPlayerEntity p) {
        said.clear();
        heard.clear();
        DevDeepDoor.sent(p, said, heard);
    }

    public static long times(String sound) {
        return heard.stream().filter(h -> h.equals("dreamrift:" + sound)).count();
    }

    public static void click(ServerPlayerEntity p, BlockPos on, Direction side) {
        p.interactionManager.interactBlock(p, p.getServerWorld(), p.getMainHandStack(), Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(on).add(Vec3d.of(side.getVector()).multiply(0.5)), side, on, false));
    }

    /** The flat world has villages, and now and then one of them lies by the yard: its golem beats whatever is set down here, and its people walk into the picture. They come awake some time after their ground does. */
    private static void villagers(ServerWorld world, double x, double y, double z) {
        world.getEntitiesByClass(MobEntity.class, new Box(x - 64.0, y - 32.0, z - 64.0, x + 64.0, y + 32.0, z + 64.0),
            e -> (e instanceof net.minecraft.entity.passive.GolemEntity || e instanceof net.minecraft.entity.passive.MerchantEntity || e instanceof net.minecraft.entity.passive.CatEntity) && !made.contains(e)).forEach(Entity::discard);
    }

    public static <T extends MobEntity> T put(EntityType<T> type, ServerWorld world, double x, double y, double z, boolean still) {
        villagers(world, x, y, z);
        T e = type.create(world);
        e.refreshPositionAndAngles(x, y, z, 0.0F, 0.0F);
        e.setAiDisabled(still);
        e.setPersistent();
        world.spawnEntity(e);
        made.add(e);
        return e;
    }

    public static void clear() {
        made.forEach(e -> {
            if (!e.isRemoved()) {
                e.discard();
            }
        });
        made.clear();
    }

    static StoneOwlBlockEntity owl(ServerWorld world, BlockPos pos) {
        return world.getBlockEntity(pos) instanceof StoneOwlBlockEntity o ? o : null;
    }

    static boolean makes(Item wanted, int many, String[] rows, java.util.function.Function<Character, Item> of) {
        CraftingInventory grid = new CraftingInventory(new PlayerScreenHandler(anna.getInventory(), true, anna), 3, 3);
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                grid.setStack(y * 3 + x, new ItemStack(of.apply(rows[y].charAt(x))));
            }
        }
        return server.getRecipeManager().getFirstMatch(RecipeType.CRAFTING, grid, ow).map(r -> r.craft(grid, server.getRegistryManager())).filter(s -> s.isOf(wanted) && s.getCount() == many).isPresent();
    }

    /** A piece of bare ground kept awake, with nobody on it. */
    public static void ground(BlockPos at, int r) {
        for (int x = at.getX() - r >> 4; x <= at.getX() + r >> 4; x++) {
            for (int z = at.getZ() - r >> 4; z <= at.getZ() + r >> 4; z++) {
                ow.setChunkForced(x, z, true);
            }
        }
        ow.getEntitiesByClass(Entity.class, new Box(at).expand(r + 24.0, 60.0, r + 24.0), e -> !(e instanceof ServerPlayerEntity)).forEach(Entity::discard);
        // (whoever comes is put down as far off as twenty blocks, and there may be a hill there)
        for (BlockPos q : BlockPos.iterate(at.add(-26, 0, -26), at.add(26, 9, 26))) {
            if (!ow.getBlockState(q).isAir()) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
            }
        }
        level(ow, at, Math.min(r, 44));
    }

    /** Where the world is not flat a field is laid there first: ground to stand on, and nothing over it. */
    public static void level(ServerWorld world, BlockPos at, int r) {
        if (world.getChunkManager().getChunkGenerator() instanceof net.minecraft.world.gen.chunk.FlatChunkGenerator) {
            return;
        }
        for (int x = at.getX() - r; x <= at.getX() + r; x++) {
            for (int z = at.getZ() - r; z <= at.getZ() + r; z++) {
                int top = world.getTopY(net.minecraft.world.Heightmap.Type.WORLD_SURFACE, x, z);
                for (int y = at.getY() - 4; y < Math.max(top, at.getY()); y++) {
                    BlockPos q = new BlockPos(x, y, z);
                    BlockState to = (y >= at.getY() ? Blocks.AIR : y == at.getY() - 1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).getDefaultState();
                    if (world.getBlockState(q) != to) {
                        world.setBlockState(q, to, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
                    }
                }
            }
        }
        world.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new Box(at).expand(r + 8.0, 40.0, r + 8.0), e -> true).forEach(Entity::discard);
    }

    public static void unground(BlockPos at, int r) {
        for (int x = at.getX() - r >> 4; x <= at.getX() + r >> 4; x++) {
            for (int z = at.getZ() - r >> 4; z <= at.getZ() + r >> 4; z++) {
                ow.setChunkForced(x, z, false);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the owl

    private static int seatOn(BlockState under) {
        BlockPos q = AT.add(6, 0, 6);
        ow.setBlockState(q.up(), Blocks.AIR.getDefaultState());
        ow.setBlockState(q, under);
        hold(anna, new ItemStack(Watch.STONE_OWL_ITEM));
        anna.setSneaking(true);
        click(anna, q, Direction.UP);
        anna.setSneaking(false);
        int seat = ow.getBlockState(q.up()).isOf(Watch.STONE_OWL) ? StoneOwlBlock.seat(ow, q.up()) : -1;
        ow.setBlockState(q.up(), Blocks.AIR.getDefaultState());
        ow.setBlockState(q, Blocks.AIR.getDefaultState());
        return seat;
    }

    /** Sets owls down in a row behind the first, from this place on: how many of them sit. */
    private static int row(int from, int many) {
        int n = 0;
        for (int i = from; i < from + many; i++) {
            hold(anna, new ItemStack(Watch.STONE_OWL_ITEM));
            click(anna, AT.add(-8 + i, -1, -8), Direction.UP);
            n += ow.getBlockState(AT.add(-8 + i, 0, -8)).isOf(Watch.STONE_OWL) ? 1 : 0;
        }
        hold(anna, ItemStack.EMPTY);
        return n;
    }

    /** One more in that row, and there is no room for it: it is in the hand still, and there has been a word about it. */
    private static boolean refused(int i) {
        hold(anna, new ItemStack(Watch.STONE_OWL_ITEM, 2));
        listen(anna);
        click(anna, AT.add(-8 + i, -1, -8), Direction.UP);
        listen(anna);
        boolean no = ow.getBlockState(AT.add(-8 + i, 0, -8)).isAir() && anna.getMainHandStack().getCount() == 2 && !said.isEmpty();
        hold(anna, ItemStack.EMPTY);
        return no;
    }

    /** What the owl would be in a pocket. */
    private static ItemStack taken() {
        return Block.getDroppedStacks(ow.getBlockState(AT), ow, AT, owl(ow, AT), anna, new ItemStack(Items.DIAMOND_PICKAXE)).get(0);
    }

    public static void script(MinecraftServer s) {
        server = s;
        after(2, () -> {
            DevSelfTest.night();
            ground(AT, 40);
            anna = DevSelfTest.fakePlayer(server, "Annushka");
            bob = DevSelfTest.fakePlayer(server, "Boris");
            anna.teleport(ow, AT.getX() + 2.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            bob.teleport(ow, AT.getX() + 90.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            Item stone = item("dreamstone"), glass = item("moon_glass"), thread = item("dream_thread"), pollen = item("dream_pollen");
            check("an owl is made of dreamstone, a feather and two eyes of moon glass", makes(Watch.STONE_OWL_ITEM, 1, new String[]{"G G", "DFD", "DDD"},
                c -> c == 'G' ? glass : c == 'D' ? stone : c == 'F' ? Items.FEATHER : Items.AIR));
            check("two candles are made of a thread, a honeycomb and pollen", makes(Watch.WATCH_CANDLE, 2, new String[]{"T", "H", "P"}, c -> c == 'T' ? thread : c == 'H' ? Items.HONEYCOMB : pollen));
            // ---- where it sits
            int grass = seatOn(Blocks.GRASS_BLOCK.getDefaultState()), fence = seatOn(Blocks.OAK_FENCE.getDefaultState()), wall = seatOn(Blocks.COBBLESTONE_WALL.getDefaultState()), slab = seatOn(Blocks.STONE_SLAB.getDefaultState()),
                stairs = seatOn(Blocks.OAK_STAIRS.getDefaultState()), chest = seatOn(Blocks.CHEST.getDefaultState()), rod = seatOn(Blocks.LIGHTNING_ROD.getDefaultState());
            note("seats: grass " + grass + ", fence " + fence + ", wall " + wall + ", slab " + slab + ", stairs " + stairs + ", chest " + chest + ", rod " + rod);
            check("it sits on the ground, on a fence, on a wall and on the ridge of a roof", grass == 0 && fence == 0 && wall == 0 && stairs == 0);
            check("on a slab and on a chest it sits as low as they are", slab == 8 && chest >= 1 && chest <= 3);
            check("and there is no sitting on a carpet, a torch or thin air", seatOn(Blocks.WHITE_CARPET.getDefaultState()) == -1 && seatOn(Blocks.TORCH.getDefaultState()) == -1 && seatOn(Blocks.AIR.getDefaultState()) == -1);
            // ---- whose it is
            hold(anna, new ItemStack(Watch.STONE_OWL_ITEM, 2));
            click(anna, AT.down(), Direction.UP);
            check("whoever has set it down is its master", owl(ow, AT) != null && anna.getUuid().equals(owl(ow, AT).owner()) && anna.getMainHandStack().getCount() == 1);
            NbtCompound kept = owl(ow, AT).createNbt();
            StoneOwlBlockEntity again = new StoneOwlBlockEntity(AT, ow.getBlockState(AT));
            again.readNbt(kept);
            check("and that is written down with it", anna.getUuid().equals(again.owner()));
            hold(anna, ItemStack.EMPTY);
            listen(anna);
            click(anna, AT, Direction.UP);
        });
        after(3, () -> {
            listen(anna);
            check("a hand laid on it, and it minds strangers too", ow.getBlockState(AT).get(StoneOwlBlock.STRANGERS) && said.stream().anyMatch(t -> t.contains("Warns") || t.contains("Предупреждает")) && times("block.stone_owl.ruffle") == 1);
            hold(bob, ItemStack.EMPTY);
            click(bob, AT, Direction.UP);
            listen(bob);
            check("whoever is not its master changes nothing, and is told whose it is", ow.getBlockState(AT).get(StoneOwlBlock.STRANGERS) && said.stream().anyMatch(t -> t.contains("Annushka")));
            click(anna, AT, Direction.UP);
            check("and once more: monsters alone", !ow.getBlockState(AT).get(StoneOwlBlock.STRANGERS));
            listen(anna);
            // ---- three of them come
            for (int i = 0; i < 3; i++) {
                put(EntityType.ZOMBIE, ow, AT.getX() + 14.5 + i, Y, AT.getZ() + 4.5 - i * 4, true);
            }
        });
        after(110, () -> {
            listen(anna);
            note("the chapter " + Sonnik.knows(DreamerState.of(anna), "guard_owl"));
            note("three zombies: noticed " + owl(ow, AT).noticed() + ", hoots heard " + times("block.stone_owl.hoot") + ", comparator " + ow.getBlockState(AT).getComparatorOutput(ow, AT)
                + "; about: " + ow.getEntitiesByClass(MobEntity.class, new Box(AT).expand(48.0), e -> true).stream().map(e -> (made.contains(e) ? "" : "STRANGER ") + Registries.ENTITY_TYPE.getId(e.getType()).getPath() + " " + e.getBlockPos().subtract(AT).toShortString()).toList());
            check("it notices all three", owl(ow, AT).noticed() == 3 && ow.getBlockState(AT).getComparatorOutput(ow, AT) == 3);
            check("and hoots three times", times("block.stone_owl.hoot") == 3);
            check("they are pointed out to every guard", made.stream().allMatch(Foes::marked));
            List<Integer> ids = new ArrayList<>(), colors = new ArrayList<>(), none = new ArrayList<>();
            Owls.outlines(anna, ids, colors);
            Owls.outlines(bob, none, new ArrayList<>());
            check("its master sees them through walls, and a stranger does not", ids.size() == 3 && colors.size() == 3 && none.isEmpty() && Owls.sees(anna) && !Owls.sees(bob));
            check("the chapter is open, and the deed is done", Sonnik.knows(DreamerState.of(anna), "guard_owl") && anna.getAdvancementTracker().getProgress(server.getAdvancementLoader().get(Dreamrift.id("deeds/stone_owl"))).isDone());
        });
        after(60, () -> {
            listen(anna);
            check("for the same ones it does not hoot again", times("block.stone_owl.hoot") == 0);
            clear();
            // ---- one who cannot be seen, one behind a wall near by, one behind a wall far off, one in a cellar, one too far, one asleep, and those who are nobody's enemies
            LivingEntity unseen = put(EntityType.SKELETON, ow, AT.getX() - 15.5, Y, AT.getZ() + 0.5, true);
            unseen.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 2000));
            for (BlockPos q : BlockPos.iterate(AT.add(-3, 0, 3), AT.add(3, 4, 3))) {
                ow.setBlockState(q, Blocks.STONE.getDefaultState(), 2);
            }
        });
        after(45, () -> {
            check("whoever has made himself invisible is noticed all the same", owl(ow, AT).noticed() == 1);
            clear();
            put(EntityType.ZOMBIE, ow, AT.getX() + 0.5, Y, AT.getZ() + 5.5, true);
        });
        after(45, () -> {
            check("one behind a wall is heard, if he is near", owl(ow, AT).noticed() == 1);
            clear();
            put(EntityType.ZOMBIE, ow, AT.getX() + 0.5, Y, AT.getZ() + 12.5, true);
        });
        after(45, () -> {
            check("and not if he is far", owl(ow, AT).noticed() == 0);
            clear();
            put(EntityType.ZOMBIE, ow, AT.getX() - 30.5, Y, AT.getZ() + 0.5, true);
            put(EntityType.COW, ow, AT.getX() - 6.5, Y, AT.getZ() + 0.5, true);
            put(EntityType.VILLAGER, ow, AT.getX() - 7.5, Y, AT.getZ() + 2.5, true);
            put(EntityType.IRON_GOLEM, ow, AT.getX() - 9.5, Y, AT.getZ() - 2.5, true);
            LivingEntity asleep = put(EntityType.ZOMBIE, ow, AT.getX() - 5.5, Y, AT.getZ() - 3.5, true);
            asleep.addStatusEffect(new StatusEffectInstance(ModEffects.SLEEP, 2000));
        });
        after(45, () -> {
            check("neither animals nor villagers, nor whoever is too far off, nor a monster that is asleep", owl(ow, AT).noticed() == 0);
            clear();
            for (BlockPos q : BlockPos.iterate(AT.add(-3, 0, 3), AT.add(3, 4, 3))) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
            }
            for (int i = 0; i < 8; i++) {
                put(EntityType.ZOMBIE, ow, AT.getX() - 10.5 - i, Y, AT.getZ() + 4.5 - i, true);
            }
            listen(anna);
        });
        after(140, () -> {
            listen(anna);
            check("eight of them, and five hoots: it does not go on for ever", owl(ow, AT).noticed() == 8 && times("block.stone_owl.hoot") == 5);
            clear();
            DevSelfTest.day();
            put(EntityType.HUSK, ow, AT.getX() + 16.5, Y, AT.getZ() + 0.5, true);
        });
        after(90, () -> {
            check("by day it dozes, and one sixteen blocks off goes by", owl(ow, AT).noticed() == 0);
            String which = "wake/minecraft:overworld/" + AT.asLong();
            Muster.ask(anna, which);
            check("nobody but whoever has beaten Insomnia can ask it not to", !Muster.sleepless(ow, AT));
            DreamerState.of(anna).bump("wins.deep_insomnia", 1);
            Muster.ask(anna, which);
            DreamerState.of(anna).counters.remove("wins.deep_insomnia");
        });
        after(60, () -> {
            check("the one that never dozes sees by day as it does by night", Muster.sleepless(ow, AT) && owl(ow, AT).noticed() == 1);
            Muster.leave(ow, AT);
            Muster.enter(ow, AT, anna.getUuid(), "block.dreamrift.stone_owl");
            made.get(0).refreshPositionAndAngles(AT.getX() + 9.5, Y, AT.getZ() + 0.5, 0.0F, 0.0F);
        });
        after(90, () -> {
            check("but not one nine blocks off", owl(ow, AT).noticed() == 1);
            clear();
            DevSelfTest.night();
            // ---- strangers
            bob.teleport(ow, AT.getX() + 10.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
        });
        after(60, () -> {
            check("a stranger is nothing to it, as long as nobody has asked it to mind them", owl(ow, AT).noticed() == 0);
            click(anna, AT, Direction.UP);
        });
        after(40, () -> {
            check("and now it minds him, and not its master", owl(ow, AT).noticed() == 1);
            net.minecraft.scoreboard.Team team = server.getScoreboard().addTeam("watch");
            server.getScoreboard().addPlayerToTeam("Annushka", team);
            server.getScoreboard().addPlayerToTeam("Boris", team);
        });
        after(30, () -> {
            check("nor a friend: one of the same team", owl(ow, AT).noticed() == 0 && Owls.sees(bob) == Owls.sees(anna));
            check("whose friend one is does not hang on whether they are in the game", Foes.friend(bob, anna.getUuid()) && !Foes.stranger(bob, anna.getUuid()));
            server.getScoreboard().removeTeam(server.getScoreboard().getTeam("watch"));
            click(anna, AT, Direction.UP);
            bob.teleport(ow, AT.getX() + 90.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            // ---- phantoms
            anna.setHealth(20.0F);
            phantom = put(EntityType.PHANTOM, ow, AT.getX() + 34.5, Y + 26, AT.getZ() + 0.5, false);
            phantom.setTarget(anna);
            nearest = 1000.0;
            check("no phantom looks for one who has an owl near them", !TargetPredicate.createAttackable().setBaseMaxDistance(64.0).test(phantom, anna));
        });
        for (int i = 0; i < 60; i++) {
            after(5, () -> nearest = Math.min(nearest, Math.sqrt(phantom.squaredDistanceTo(Vec3d.ofCenter(AT)))));
        }
        after(5, () -> {
            note("the phantom came no nearer than " + nearest + ", target " + phantom.getTarget() + ", hp of the player " + anna.getHealth());
            check("a phantom keeps away from it", nearest > 17.0 && phantom.getTarget() == null && anna.getHealth() == 20.0F);
            clear();
            // ---- a boss, with two he has brought along
            put(ModEntities.NIGHT_TERROR, ow, AT.getX() + 20.5, Y, AT.getZ() + 0.5, true);
            put(EntityType.ZOMBIE, ow, AT.getX() + 18.5, Y, AT.getZ() + 2.5, true);
            put(EntityType.ZOMBIE, ow, AT.getX() + 18.5, Y, AT.getZ() - 1.5, true);
            listen(anna);
        });
        after(70, () -> {
            listen(anna);
            check("near a boss it is no more than a stone: nobody is noticed, nobody pointed out, and it does not call", owl(ow, AT).sleeps() && owl(ow, AT).noticed() == 0 && times("block.stone_owl.hoot") == 0
                && made.stream().noneMatch(Foes::marked));
            PhantomEntity high = put(EntityType.PHANTOM, ow, AT.getX() + 4.5, Y + 40, AT.getZ() + 0.5, true);
            check("nor does it keep phantoms from anybody then", TargetPredicate.createAttackable().setBaseMaxDistance(64.0).test(high, anna));
            high.discard();
            hold(anna, new ItemStack(Watch.STONE_OWL_ITEM));
            listen(anna);
            click(anna, AT.add(3, -1, 3), Direction.UP);
            listen(anna);
            check("no owl is set down where a boss is, and one is told so", ow.getBlockState(AT.add(3, 0, 3)).isAir() && anna.getMainHandStack().getCount() == 1 && !said.isEmpty());
            made.get(0).discard();
        });
        after(70, () -> {
            listen(anna);
            check("he is gone, and it is awake: two are noticed, and it hoots twice", !owl(ow, AT).sleeps() && owl(ow, AT).noticed() == 2 && times("block.stone_owl.hoot") == 2);
            clear();
            boolean none = true;
            for (String w : new String[]{"plane", "hotel", "deep", "bed_room", "own_room"}) {
                ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, Dreamrift.id(w)));
                none &= world == null || !Grounds.open(world, new BlockPos(0, 80, 0), anna);
            }
            check("nor on the plane, in the hotel, in deep sleep or under the bed", none && Grounds.open(ow, AT.add(3, 0, 3), anna));
            // ---- heard through a sleep
            Dreamer d = DreamerState.of(anna);
            Visits.Place home = new Visits.Place();
            home.x = AT.getX();
            home.y = Y;
            home.z = AT.getZ();
            home.count = 400.0F;
            home.snapshot = Snapshot.capture(ow, AT, Visits.RADIUS, 4, 8);
            d.places.clear();
            d.places.put(home.key(), home);
            d.badDream = false;
            anna.removeStatusEffect(ModEffects.WEARINESS);
            check("its master lies down", SleepManager.fallAsleep(anna, false));
        });
        until("the master of the owl dreams", 600, () -> SleepManager.isDreaming(anna) && anna.getWorld() != ow);
        after(60, () -> {
            listen(anna);
            put(EntityType.ZOMBIE, ow, AT.getX() + 9.5, Y, AT.getZ() + 0.5, true);
            put(EntityType.ZOMBIE, ow, AT.getX() + 9.5, Y, AT.getZ() + 3.5, true);
        });
        after(70, () -> {
            listen(anna);
            check("two in the waking world, and two hoots right in the dream", times("block.stone_owl.hoot_dream") == 2);
            // ---- the owl that is dreamt along with the place it sits in
            ServerWorld dw = DreamWorld.world(server);
            BlockPos o = DreamWorld.origin(DreamerState.of(anna).plot);
            dreamt = null;
            for (BlockPos q : BlockPos.iterate(o.add(-48, -14, -48), o.add(48, 20, 48))) {
                if (dw.getBlockState(q).isOf(Watch.STONE_OWL)) {
                    dreamt = q.toImmutable();
                    break;
                }
            }
            note("the owl in the dream: " + dreamt + " of " + o + ", nightmare '" + DreamerState.of(anna).nightmare + "'");
            check("where one dreams of the place it sits in, there is an owl too", dreamt != null && owl(dw, dreamt) != null);
            anna.teleport(dw, dreamt.getX() + 2.5, dreamt.getY(), dreamt.getZ() + 0.5, 90.0F, 0.0F);
        });
        after(30, () -> {
            ServerWorld dw = DreamWorld.world(server);
            StoneOwlBlockEntity owl = owl(dw, dreamt);
            check("it serves whoever dreams it, and is awake", anna.getUuid().equals(owl.owner()) && !owl.sleeps());
            dw.getEntitiesByClass(Entity.class, new Box(dreamt).expand(60.0), e -> e instanceof LivingEntity && !(e instanceof ServerPlayerEntity)).forEach(Entity::discard);
        });
        after(100, () -> {
            ServerWorld dw = DreamWorld.world(server);
            listen(anna);
            ShadeEntity shade = put(ModEntities.SHADE, dw, dreamt.getX() + 3.5, dreamt.getY(), dreamt.getZ() + 2.5, true);
            UninvitedEntity guest = put(ModEntities.UNINVITED, dw, dreamt.getX() - 2.5, dreamt.getY(), dreamt.getZ() + 2.5, true);
            guest.setHost(anna.getUuid());
        });
        after(70, () -> {
            ServerWorld dw = DreamWorld.world(server);
            listen(anna);
            note("in the dream: noticed " + owl(dw, dreamt).noticed() + " (" + owl(dw, dreamt).seen().stream().map(e -> e.getType().getUntranslatedName()).toList() + "), hoots " + times("block.stone_owl.hoot") + " and through the sleep " + times("block.stone_owl.hoot_dream"));
            // (the place is there twice, about the bed and as an island beyond: two owls, and one calls)
            check("it hoots for a shade and for the Uninvited", owl(dw, dreamt).noticed() == 2 && times("block.stone_owl.hoot") == 2 && times("block.stone_owl.hoot_dream") == 0
                && made.stream().filter(e -> e.getWorld() == dw).allMatch(e -> owl(dw, dreamt).seen().contains(e)));
            made.removeIf(e -> {
                if (e.getWorld() == dw) {
                    e.discard();
                    return true;
                }
                return false;
            });
            int before = dw.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new Box(dreamt).expand(6.0), e -> e.getStack().isOf(Watch.STONE_OWL_ITEM)).size();
            check("a stranger may not set one down in it", !Grounds.open(dw, dreamt.add(1, 0, 1), bob) && Grounds.open(dw, dreamt.add(1, 0, 1), anna));
            BlockState st = dw.getBlockState(dreamt);
            check("broken, it leaves nothing: what is dreamt is not to be had", before == 0 && Block.getDroppedStacks(st, dw, dreamt, owl(dw, dreamt), anna, new ItemStack(Items.DIAMOND_PICKAXE)).isEmpty()
                && !Block.getDroppedStacks(ow.getBlockState(AT), ow, AT, owl(ow, AT), anna, new ItemStack(Items.DIAMOND_PICKAXE)).isEmpty());
            DreamerState.of(anna).nightmare = "darkness";
        });
        after(20, () -> {
            ServerWorld dw = DreamWorld.world(server);
            check("in a nightmare it sleeps", owl(dw, dreamt).sleeps() && !Grounds.open(dw, dreamt.add(1, 0, 1), anna));
            listen(anna);
            put(ModEntities.SHADE, dw, dreamt.getX() + 3.5, dreamt.getY(), dreamt.getZ() + 2.5, true);
        });
        after(60, () -> {
            ServerWorld dw = DreamWorld.world(server);
            listen(anna);
            check("and nobody is noticed there", owl(dw, dreamt).noticed() == 0 && times("block.stone_owl.hoot") == 0);
            DreamerState.of(anna).nightmare = "";
            clear();
            SleepManager.wake(anna, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(20, () -> {
            check("one wakes, and the owl sits where it sat", !SleepManager.isAsleep(anna) && owl(ow, AT) != null && !owl(ow, AT).sleeps());
            // ---- where there is nobody to guard
            check("it is on the roll, and what is dreamt is not", Muster.here(ow, AT.add(1, 0, 0)) == 1 && Muster.of(server, anna.getUuid()) == 1);
            anna.teleport(ow, AT.getX() + 100.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
            put(EntityType.ZOMBIE, ow, AT.getX() + 9.5, Y, AT.getZ() + 0.5, true);
        });
        after(60, () -> {
            check("a hundred blocks away from its master it dozes: nobody is noticed", owl(ow, AT).sleeps() && owl(ow, AT).noticed() == 0 && !Foes.marked(made.get(0)));
            anna.teleport(ow, AT.getX() + 2.5, Y, AT.getZ() + 0.5, 90.0F, 0.0F);
        });
        after(60, () -> {
            check("its master is back, and so is the owl", !owl(ow, AT).sleeps() && owl(ow, AT).noticed() == 1);
            clear();
            // ---- two of them side by side
            hold(anna, new ItemStack(Watch.STONE_OWL_ITEM));
            click(anna, AT.add(6, -1, 0), Direction.UP);
            hold(anna, ItemStack.EMPTY);
        });
        after(20, () -> {
            listen(anna);
            for (int i = 0; i < 3; i++) {
                put(EntityType.ZOMBIE, ow, AT.getX() + 11.5, Y, AT.getZ() + 3.5 - i * 3, true);
            }
        });
        after(100, () -> {
            listen(anna);
            check("where two sit side by side, one calls for each that has come", owl(ow, AT).noticed() == 3 && owl(ow, AT.add(6, 0, 0)).noticed() == 3 && times("block.stone_owl.hoot") == 3);
            clear();
            ow.setBlockState(AT.add(6, 0, 0), Blocks.AIR.getDefaultState());
            // ---- as many as one has places for: four for whoever has beaten nobody yet
            Dreamer d = DreamerState.of(anna);
            check("whoever has not yet got the better of anybody has four places", Muster.places(d) == 4);
            check("three more sit down, and the fifth stays in the hand, and one is told why", row(0, 3) == 3 && refused(3) && Muster.of(server, anna.getUuid()) == 4);
            // ---- and twelve in one place, however many places one has
            for (String won : new String[]{"wins.night_terror", "wins.dream_eater", "wins.deep_insomnia"}) {
                d.bump(won, 1);
            }
            d.memory.putString("bogey", "guards");
            d.bump("quiet_watches", 10);
            check("four victories and ten watches, and there are fourteen", Muster.places(d) == 14);
            int more = row(3, 8);
            note("set " + more + " more; on the roll here " + Muster.here(ow, AT.add(0, 4, 0)));
            check("twelve sit here, and the thirteenth stays in the hand", more == 8 && Muster.here(ow, AT.add(0, 4, 0)) == 12 && refused(11));
            d.bump("wins.first_cockerel", 1);
            check("but where the cockerel has been heard out there is room for sixteen", row(11, 1) == 1 && Muster.here(ow, AT.add(0, 4, 0)) == 13);
            d.counters.remove("wins.first_cockerel");
            ow.breakBlock(AT.add(3, 0, -8), false);
            ArmorStandEntity st = WatchTest2.stand(AT.getX() + 5.5, AT.getZ() + 5.5, 0.0F, Items.IRON_SWORD, Items.AIR);
            hold(anna, new ItemStack(Watch.WATCH_CANDLE, 2));
            listen(anna);
            WatchTest2.touch(anna, st);
            listen(anna);
            check("nor does any armour get up there, and the candle stays in the hand", !st.isRemoved() && anna.getMainHandStack().getCount() == 2 && !said.isEmpty());
            hold(anna, ItemStack.EMPTY);
            ow.breakBlock(AT.add(-8, 0, -8), false);
            check("broken, it is off the roll", Muster.here(ow, AT.add(0, 4, 0)) == 11);
            hold(anna, new ItemStack(Watch.WATCH_CANDLE, 2));
            WatchTest2.touch(anna, st);
            check("and there is room for one again: for a suit of armour as well", st.isRemoved() && anna.getMainHandStack().getCount() == 1 && Muster.here(ow, AT.add(0, 4, 0)) == 12);
            hold(anna, ItemStack.EMPTY);
            ow.getEntitiesByClass(HollowGuardEntity.class, new Box(AT).expand(30.0), e -> true).forEach(Entity::discard);
            check("when it is a stand again it is off the roll", Muster.here(ow, AT.add(0, 4, 0)) == 11);
            ow.getEntitiesByClass(ArmorStandEntity.class, new Box(AT).expand(30.0), e -> true).forEach(Entity::discard);
            for (int i = 0; i < 12; i++) {
                ow.setBlockState(AT.add(-8 + i, 0, -8), Blocks.AIR.getDefaultState());
            }
            check("and it is alone again", Muster.here(ow, AT.add(0, 4, 0)) == 1);
            ow.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new Box(AT).expand(20.0), e -> true).forEach(Entity::discard);
            // ---- what one's victories teach it. The Night Terror: it sees farther, and hears farther
            for (String won : new String[]{"wins.night_terror", "wins.dream_eater", "wins.deep_insomnia", "quiet_watches"}) {
                d.counters.remove(won);
            }
            d.memory.remove("bogey");
            for (BlockPos q : BlockPos.iterate(AT.add(-3, 0, 3), AT.add(3, 4, 3))) {
                ow.setBlockState(q, Blocks.STONE.getDefaultState(), 2);
            }
            put(EntityType.ZOMBIE, ow, AT.getX() + 27.5, Y, AT.getZ() + 0.5, true);
            put(EntityType.ZOMBIE, ow, AT.getX() + 0.5, Y, AT.getZ() + 8.4, true);
        });
        after(45, () -> {
            check("neither one twenty-seven blocks off nor one eight blocks off behind a wall is noticed", owl(ow, AT).noticed() == 0);
            DreamerState.of(anna).bump("wins.night_terror", 1);
        });
        after(45, () -> {
            check("but by the owl of whoever has beaten the Night Terror both are", owl(ow, AT).noticed() == 2);
            clear();
            DreamerState.of(anna).counters.remove("wins.night_terror");
            for (BlockPos q : BlockPos.iterate(AT.add(-3, 0, 3), AT.add(3, 4, 3))) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
            }
            // ---- the Bogey: taken up, it keeps in mind whom it minded
            ItemStack fresh = new ItemStack(Watch.STONE_OWL_ITEM);
            check("one that minds monsters alone is taken up as one that is just made", ItemStack.canCombine(taken(), fresh));
            hold(anna, ItemStack.EMPTY);
            click(anna, AT, Direction.UP);
            check("and so is one that minds strangers, as long as the Bogey has not been beaten", ow.getBlockState(AT).get(StoneOwlBlock.STRANGERS) && ItemStack.canCombine(taken(), fresh));
            DreamerState.of(anna).memory.putString("bogey", "guards");
            ItemStack keeps = taken();
            check("with that done it keeps in mind that it minds them", StoneOwlBlockEntity.kept(keeps) && !ItemStack.canCombine(keeps, fresh));
            BlockPos q = AT.add(4, 0, 4);
            hold(anna, keeps.copy());
            click(anna, q.down(), Direction.UP);
            check("set down again, it minds them again", ow.getBlockState(q).isOf(Watch.STONE_OWL) && ow.getBlockState(q).get(StoneOwlBlock.STRANGERS) && anna.getUuid().equals(owl(ow, q).owner()));
            ow.setBlockState(q, Blocks.AIR.getDefaultState());
            hold(anna, fresh.copy());
            click(anna, q.down(), Direction.UP);
            check("and one that has nothing to keep in mind does not", ow.getBlockState(q).isOf(Watch.STONE_OWL) && !ow.getBlockState(q).get(StoneOwlBlock.STRANGERS));
            ow.setBlockState(q, Blocks.AIR.getDefaultState());
            DreamerState.of(anna).memory.remove("bogey");
            hold(anna, keeps.copy());
            click(anna, q.down(), Direction.UP);
            check("in other hands it begins from nothing", ow.getBlockState(q).isOf(Watch.STONE_OWL) && !ow.getBlockState(q).get(StoneOwlBlock.STRANGERS));
            // (one that is blown up seldom leaves anything of itself)
            ItemStack lens = new ItemStack(com.windykindy49.dreamrift.quiet.QuietGear.LENS);
            check("it has a lens put before its eye", owl(ow, q).fits(lens, anna));
            for (int beaten = 0; beaten < 2; beaten++) {
                List<ItemStack> left = ow.getBlockState(q).getDroppedStacks(new net.minecraft.loot.context.LootContextParameterSet.Builder(ow).add(net.minecraft.loot.context.LootContextParameters.ORIGIN, Vec3d.ofCenter(q))
                    .add(net.minecraft.loot.context.LootContextParameters.TOOL, ItemStack.EMPTY).add(net.minecraft.loot.context.LootContextParameters.EXPLOSION_RADIUS, 1000000.0F)
                    .add(net.minecraft.loot.context.LootContextParameters.BLOCK_ENTITY, owl(ow, q)));
                check("blown to pieces it leaves its lens" + (beaten == 0 ? "" : ", whoever has been beaten"), left.stream().filter(i -> i.isOf(lens.getItem())).count() == 1);
                DreamerState.of(anna).memory.putString("bogey", "guards");
            }
            DreamerState.of(anna).memory.remove("bogey");
            ow.setBlockState(q, Blocks.AIR.getDefaultState());
            hold(anna, ItemStack.EMPTY);
            // ---- and when what it sits on is gone
            ow.setBlockState(AT.down(), Blocks.AIR.getDefaultState());
            check("with nothing under it, it falls down as a thing, and is off the roll", ow.getBlockState(AT).isAir() && Muster.of(server, anna.getUuid()) == 0);
            ow.setBlockState(AT.down(), Blocks.GRASS_BLOCK.getDefaultState());
            int all = ow.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new Box(AT).expand(4.0), e -> e.getStack().isOf(Watch.STONE_OWL_ITEM)).size();
            check("and can be picked up", all == 1);
            ow.getEntitiesByClass(net.minecraft.entity.ItemEntity.class, new Box(AT).expand(6.0), e -> true).forEach(Entity::discard);
            server.getPlayerManager().remove(anna);
            server.getPlayerManager().remove(bob);
            unground(AT, 40);
            DevSelfTest.day();
        });
    }
}
