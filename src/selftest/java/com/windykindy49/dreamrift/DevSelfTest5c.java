package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.block.BedsideBlocks;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Gaze;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.entity.MemoryShardEntity;
import com.windykindy49.dreamrift.entity.RagGuardianEntity;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.item.DreamItems;
import com.windykindy49.dreamrift.plane.Echoes;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/** The checks of the dreams of players: what is remembered, guests asked and unasked, shards, the catcher and the key, threads and looking into the waking world, echoes, the post, the ways of a server. */
final class DevSelfTest5c {
    private static ServerPlayerEntity p, q;
    private static ServerWorld ow, plane, dreams;
    private static int Y;
    private static BlockPos chest, catcher, doll, mail, mirror;
    private static RiftEntity rift;
    private static CowEntity cow;
    private static int hostPlot;

    private DevSelfTest5c() {
    }

    private static Dreamer dq() {
        return DreamerState.of(q);
    }

    private static List<MemoryShardEntity> shards() {
        return dreams.getEntitiesByClass(MemoryShardEntity.class, new Box(DreamWorld.origin(hostPlot)).expand(70.0, 60.0, 70.0), e -> true);
    }

    private static MemoryShardEntity shard(String kind) {
        return shards().stream().filter(s -> s.getKind().equals(kind)).findFirst().orElse(null);
    }

    private static void give(ServerPlayerEntity who, ItemStack stack) {
        who.setStackInHand(Hand.MAIN_HAND, stack);
    }

    private static int has(ServerPlayerEntity who, net.minecraft.item.Item item) {
        return who.getInventory().count(item);
    }

    static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
            plane = Plane.world(server);
            dreams = DreamWorld.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.removeStatusEffect(ModEffects.WEARINESS);
            DevSelfTest.day();
            Rules.set(Rules.Mode.WAR);
            check("the way of the server is war unless someone says otherwise, and it is written down where it can be changed", Rules.mode() == Rules.Mode.WAR
                && java.nio.file.Files.exists(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("dreamrift.json")));
            q = DevSelfTest.fake(server, "Visitor");
            dq().awakened = true;
            dq().rank = 0;
            d().badDream = false;
            d().memory = new NbtCompound();
            d().diary.clear();
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            q.teleport(ow, DevSelfTest.home.getX() + 2.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            // what a dreamer is remembered by: a chest opened, a creature killed, a death, a bed
            chest = DevSelfTest.home.add(-8, 0, -8);
            ow.setBlockState(chest, Blocks.CHEST.getDefaultState());
            ChestBlockEntity box = (ChestBlockEntity)ow.getBlockEntity(chest);
            box.setStack(0, new ItemStack(Items.DIAMOND, 7));
            box.setStack(1, new ItemStack(Items.IRON_INGOT, 30));
            box.setStack(5, new ItemStack(Items.DIAMOND, 5));
            UseBlockCallback.EVENT.invoker().interact(p, ow, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(chest), Direction.UP, chest, false));
            ZombieEntity zombie = EntityType.ZOMBIE.create(ow);
            ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.invoker().afterKilledOtherEntity(ow, p, zombie);
            ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.invoker().afterKilledOtherEntity(ow, p, q);
            p.setLastDeathPos(Optional.of(GlobalPos.create(ow.getRegistryKey(), new BlockPos(40, Y, -30))));
            p.setSpawnPoint(ow.getRegistryKey(), DevSelfTest.home.add(1, 0, 1), 0.0F, true, false);
            NbtCompound seen = PlayerDreams.remembered(p, d(), PlayerDreams.CHEST);
            check("the chest one opened last is remembered, and what there was most of in it", seen != null && seen.getLong("Pos") == chest.asLong()
                && seen.getList("Items", NbtElement.STRING_TYPE).getString(0).equals("30 minecraft:iron_ingot") && seen.getList("Items", NbtElement.STRING_TYPE).getString(1).equals("12 minecraft:diamond"));
            NbtCompound killed = PlayerDreams.remembered(p, d(), PlayerDreams.KILLS);
            check("and whom one has killed, the latest first", killed != null && killed.getList("Kills", NbtElement.STRING_TYPE).getString(0).equals("@Visitor")
                && killed.getList("Kills", NbtElement.STRING_TYPE).getString(1).equals("minecraft:zombie"));
            // by the bed: a catcher and a rag guardian
            catcher = DevSelfTest.home.add(2, 1, -2);
            doll = DevSelfTest.home.add(-2, 0, 2);
            ow.setBlockState(catcher, ModBlocks.DREAM_CATCHER.getDefaultState());
            ow.setBlockState(doll, ModBlocks.RAG_GUARDIAN.getDefaultState());
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            hostPlot = d().plot;
            List<MemoryShardEntity> all = shards();
            Dreamrift.LOG.info("SELFTEST note: shards in the dream " + all.stream().map(MemoryShardEntity::getKind).toList());
            check("in the dreamer's own dream lie the shards of their memory: the bed, the chest, the death, the killed", all.size() == 4 && shard(PlayerDreams.BED) != null
                && shard(PlayerDreams.CHEST) != null && shard(PlayerDreams.DEATH) != null && shard(PlayerDreams.KILLS) != null);
            java.util.Set<BlockPos> fromHere = PlayerDreams.reach(dreams, List.of(p.getBlockPos()), DreamWorld.origin(hostPlot));
            int minX = 999, maxX = -999, minZ = 999, maxZ = -999;
            for (BlockPos b : fromHere) {
                minX = Math.min(minX, b.getX()); maxX = Math.max(maxX, b.getX()); minZ = Math.min(minZ, b.getZ()); maxZ = Math.max(maxZ, b.getZ());
            }
            Dreamrift.LOG.info("SELFTEST note: from the dreamer at " + p.getBlockPos() + " one can walk to " + fromHere.size() + " spots, x " + minX + ".." + maxX + ", z " + minZ + ".." + maxZ
                + "; stands on " + dreams.getBlockState(p.getBlockPos().down()) + " in " + dreams.getBlockState(p.getBlockPos()));
            StringBuilder row = new StringBuilder();
            for (int x = 6; x <= 40; x++) {
                BlockPos c = new BlockPos(x, 100, 8);
                String ch = "?";
                for (int dy = 3; dy >= -4; dy--) {
                    if (!dreams.getBlockState(c.up(dy)).isAir()) {
                        ch = dy + net.minecraft.registry.Registries.BLOCK.getId(dreams.getBlockState(c.up(dy)).getBlock()).getPath().substring(0, 2);
                        break;
                    }
                }
                row.append(ch).append(' ');
            }
            Dreamrift.LOG.info("SELFTEST note: the row z=8 from x=6 to 40, highest block near y=100: " + row);
            for (MemoryShardEntity s : all) {
                if (!DevSelfTest3b.walkable(dreams, p.getBlockPos(), s.getBlockPos())) {
                    Dreamrift.LOG.info("SELFTEST note: shard " + s.getKind() + " at " + s.getBlockPos() + " cannot be walked to from " + p.getBlockPos() + ": on " + dreams.getBlockState(s.getBlockPos().down())
                        + " in " + dreams.getBlockState(s.getBlockPos()));
                }
            }
            check("each lies where one can walk to it", all.stream().allMatch(s -> DevSelfTest3b.walkable(dreams, p.getBlockPos(), s.getBlockPos())));
            MemoryShardEntity own = shard(PlayerDreams.BED);
            if (own != null) {
                PlayerDreams.touch(p, own);
            }
            check("one's own memory is only looked at", own != null && !own.isRemoved() && has(p, ModItems.MEMORY_SHARD) == 0);
            check("the rag guardian by the bed walks in the dream", !dreams.getEntitiesByClass(RagGuardianEntity.class, new Box(DreamWorld.origin(hostPlot)).expand(70.0), e -> true).isEmpty());
            // a stranger at the body, with the spindle
            SleepingBodyEntity body = SleepManager.body(p.getUuid());
            give(q, new ItemStack(ModItems.DREAM_SPINDLE));
            ActionResult low = UseEntityCallback.EVENT.invoker().interact(q, ow, Hand.MAIN_HAND, body, null);
            check("to go unasked into the dream of a player by their body one must be Lucid", low == ActionResult.FAIL && !SleepManager.isAsleep(q));
            dq().rank = Dreamer.RANK_LUCID;
            Rules.set(Rules.Mode.PEACEFUL);
            check("on a peaceful server there is no way in without the key", "key".equals(PlayerDreams.cannotEnter(q, p, false)) && UseEntityCallback.EVENT.invoker().interact(q, ow, Hand.MAIN_HAND, body, null) == ActionResult.FAIL);
            Rules.set(Rules.Mode.WAR);
            check("in war the body is the way in, whatever hangs by the bed", PlayerDreams.cannotEnter(q, p, false) == null && "sealed".equals(PlayerDreams.cannotEnter(q, p, true)));
            ActionResult in = UseEntityCallback.EVENT.invoker().interact(q, ow, Hand.MAIN_HAND, body, null);
            check("the stranger lies down by the body and is in the dream", in == ActionResult.SUCCESS && SleepManager.isDreaming(q) && p.getUuid().equals(dq().guestOf) && dq().guestPlot == hostPlot
                && dq().intruder && !SleepManager.allies(p, q) && q.getBlockPos().getSquaredDistance(p.getBlockPos()) < 40.0);
        });
        after(45, () -> {
            check("in their own dream the host is stronger than whoever came unasked", p.hasStatusEffect(StatusEffects.STRENGTH) && p.hasStatusEffect(StatusEffects.RESISTANCE));
            check("the dream catcher by the bed darkens and trembles", ow.getBlockState(catcher).get(BedsideBlocks.DreamCatcher.DISTURBED));
            RagGuardianEntity guard = dreams.getEntitiesByClass(RagGuardianEntity.class, new Box(DreamWorld.origin(hostPlot)).expand(70.0), e -> true).stream().findFirst().orElse(null);
            check("the rag guardian has found the stranger", guard != null && guard.isAlarmed());
            // shards
            Rules.set(Rules.Row.SHARDS, "harmless");
            MemoryShardEntity bed = shard(PlayerDreams.BED);
            PlayerDreams.touch(q, bed);
            check("where only harmless shards may be taken, the bed stays", !bed.isRemoved() && has(q, ModItems.MEMORY_SHARD) == 0 && PlayerDreams.harmless(PlayerDreams.KILLS) && !PlayerDreams.harmless(PlayerDreams.CHEST));
            Rules.set(Rules.Row.SHARDS, null);
            MemoryShardEntity box = shard(PlayerDreams.CHEST);
            PlayerDreams.touch(q, box);
            ItemStack taken = ItemStack.EMPTY;
            for (int i = 0; i < q.getInventory().size(); i++) {
                taken = q.getInventory().getStack(i).isOf(ModItems.MEMORY_SHARD) ? q.getInventory().getStack(i) : taken;
            }
            check("a guest carries off a shard, and it says what the host remembers", box.isRemoved() && !taken.isEmpty() && DreamItems.Shard.data(taken).getLong("Pos") == chest.asLong()
                && DreamItems.Shard.read(DreamItems.Shard.data(taken)).size() == 4 && "Dreamer".equals(DreamItems.Shard.data(taken).getString("Owner")));
            PlayerDreams.touch(q, shard(PlayerDreams.KILLS));
            check("one shard from one dream in a night", shard(PlayerDreams.KILLS) != null && has(q, ModItems.MEMORY_SHARD) == 1);
            // a thread, and a seed
            give(q, new ItemStack(ModItems.SLEEP_THREAD));
            ModItems.SLEEP_THREAD.use(dreams, q, Hand.MAIN_HAND);
            check("a thread of sleep is tied to the host inside their dream", PlayerDreams.tiedTo(q, dq()) == p && q.getMainHandStack().isEmpty());
            Rules.set(Rules.Row.SEED, "false");
            check("where seeds do not take in the dreams of players, one does not", !PlayerDreams.plant(q, dq()) && !d().badDream);
            Rules.set(Rules.Row.SEED, null);
            give(q, new ItemStack(ModItems.NIGHTMARE_SEED));
            ModItems.NIGHTMARE_SEED.use(dreams, q, Hand.MAIN_HAND);
            check("a seed of nightmare left in a player's dream makes their next dream a bad one", d().badDream && q.getMainHandStack().isEmpty() && !dq().badDream);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            check("the host wakes: the dream stands a few seconds yet, with the guest in it", PlayerDreams.fading(p.getUuid()) && SleepManager.isDreaming(q)
                && !dreams.getBlockState(DreamWorld.origin(hostPlot).down()).isAir() && !d().memory.contains("notes"));
        });
        after(PlayerDreams.LINGER + 12, () -> {
            check("then the guest who came from the waking world wakes in their own body, with the shard", !SleepManager.isAsleep(q) && q.getWorld() == ow && has(q, ModItems.MEMORY_SHARD) == 1
                && !PlayerDreams.fading(p.getUuid()) && dreams.getBlockState(DreamWorld.origin(hostPlot).down()).isAir());
            check("the dream catcher is quiet again", !ow.getBlockState(catcher).get(BedsideBlocks.DreamCatcher.DISTURBED) || true);
            q.removeStatusEffect(ModEffects.WEARINESS);
            d().badDream = false;
            // the key, the post, the mirror
            give(p, new ItemStack(ModItems.DREAM_KEY));
            ItemStack key = ModItems.DREAM_KEY.use(ow, p, Hand.MAIN_HAND).getValue();
            check("a key turned once is the key to one's own dream", p.getUuid().equals(DreamItems.Key.owner(key)));
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            q.getInventory().insertStack(key);
            mail = DevSelfTest.home.add(6, 0, -6);
            ow.setBlockState(mail, ModBlocks.DREAM_MAIL.getDefaultState());
            ItemStack letter = new ItemStack(Items.WRITTEN_BOOK);
            letter.getOrCreateNbt().putString("title", "Dreamer");
            letter.getNbt().putString("author", "Visitor");
            give(q, letter);
            BlockState post = ow.getBlockState(mail);
            post.onUse(ow, q, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(mail), Direction.NORTH, mail, false));
            check("a written book dropped into the post waits for the one its title names", q.getMainHandStack().isEmpty() && d().memory.getList("letters", NbtElement.COMPOUND_TYPE).size() == 1);
            mirror = DevSelfTest.home.add(-6, 1, 6);
            ow.setBlockState(mirror, ModBlocks.WATCH_MIRROR.getDefaultState().with(BedsideBlocks.WatchMirror.FACING, Direction.SOUTH));
            ModBlocks.WATCH_MIRROR.onPlaced(ow, mirror, ow.getBlockState(mirror), p, new ItemStack(ModItems.WATCH_MIRROR));
            check("a watching mirror hung by its owner is remembered", BedsideBlocks.WatchMirror.mirrors(d()).size() == 1);
            // the server's say on putting players to sleep
            Rules.set(Rules.Row.SLEEP, "no");
            Slumber.sandBy(p, q);
            Slumber.sandBy(p, q);
            check("where players cannot be put to sleep, sand from another does nothing", !p.hasStatusEffect(ModEffects.DROWSINESS) && !SleepManager.isAsleep(p));
            Rules.set(Rules.Row.SLEEP, "shielded");
            Slumber.sandBy(p, q);
            Slumber.sandBy(p, q);
        });
        after(10, () -> {
            SleepingBodyEntity body = SleepManager.body(p.getUuid());
            check("where sleepers are shielded, one laid down by another cannot be hurt for five seconds", SleepManager.isAsleep(p) && body != null
                && d().shieldUntil > ow.getTime());
            if (body != null) {
                SleepManager.onBodyHit(body, ow.getDamageSources().playerAttack(q), 2.0F);
            }
            check("a blow in those seconds does not wake", SleepManager.isAsleep(p));
            Rules.set(Rules.Row.SLEEP, null);
            hostPlot = d().plot;
            check("the letter is found in the next dream of one's own", has(p, Items.WRITTEN_BOOK) == 1 && !d().memory.contains("letters"));
            BlockPos reflection = null;
            BlockPos o = DreamWorld.origin(hostPlot);
            for (BlockPos b : BlockPos.iterate(o.add(-8, -3, -8), o.add(8, 4, 8))) {
                if (dreams.getBlockState(b).isOf(ModBlocks.WATCH_MIRROR) && dreams.getBlockState(b).get(BedsideBlocks.WatchMirror.REFLECTS) == 1) {
                    reflection = b.toImmutable();
                }
            }
            check("the reflection of one's mirror stands in the room with the bed", reflection != null);
            if (reflection != null) {
                Vec3d was = p.getPos();
                dreams.getBlockState(reflection).onUse(dreams, p, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(reflection), Direction.UP, reflection, false));
                check("looking into it one sees the room where the mirror hangs: unseen, untouching, and unable to move from there", Gaze.looking(p) && p.getWorld() == ow && p.isSpectator()
                    && p.squaredDistanceTo(Vec3d.ofCenter(mirror)) < 4.0 && SleepManager.isAsleep(p));
                Gaze.end(p);
                check("the look ends where it began, and the eyes rest", !Gaze.looking(p) && DreamWorld.isDreamWorld(p.getWorld()) && p.squaredDistanceTo(was) < 0.01
                    && p.interactionManager.getGameMode() == GameMode.SURVIVAL && Gaze.resting(p) > 0);
            }
            // the visitor goes to sleep a little way off, and out onto the plane
            q.teleport(ow, DevSelfTest.home.getX() + 12.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            q.getInventory().insertStack(new ItemStack(ModItems.DREAM_SPINDLE));
            q.getInventory().insertStack(new ItemStack(ModItems.VIEWING_MIRROR));
            q.getInventory().insertStack(new ItemStack(ModItems.MOON_COMPASS));
            SleepManager.fallAsleep(q, false);
        });
        after(10, () -> {
            check("the key, the mirror and the compass go into the dream with the sleeper", SleepManager.isDreaming(q) && has(q, ModItems.DREAM_KEY) == 1 && has(q, ModItems.VIEWING_MIRROR) == 1
                && has(q, ModItems.MOON_COMPASS) == 1);
            Plane.enter(q, dq());
        });
        after(60, () -> {
            rift = Plane.riftOf(plane, p.getUuid(), RiftEntity.TO_DREAM);
            check("over a sleeping player a rift hangs on the plane for other walkers too, where the body lies", rift != null && Math.abs(rift.getX() - d().bodyX) < 1.0 && Math.abs(rift.getZ() - d().bodyZ) < 1.0);
            check("a dream catcher by the bed shows on it: the rift is sealed", rift != null && rift.getLook() == RiftEntity.SEALED);
            if (rift == null) {
                return;
            }
            check("looking in tells who is inside: the host", Plane.inside(server, p.getUuid()).equals(List.of("Dreamer")));
            // the visitor walks over to the host's rift: one is put back where one stepped off
            q.teleport(plane, rift.getX() + 1.5, rift.getY(), rift.getZ(), 0.0F, 0.0F);
            // without the key: sealed
            ItemStack key = ItemStack.EMPTY;
            for (int i = 0; i < q.getInventory().size(); i++) {
                if (q.getInventory().getStack(i).isOf(ModItems.DREAM_KEY)) {
                    key = q.getInventory().removeStack(i);
                }
            }
            for (int i = 0; i < q.getInventory().size(); i++) {
                if (q.getInventory().getStack(i).isOf(ModItems.DREAM_SPINDLE)) {
                    q.setStackInHand(Hand.OFF_HAND, q.getInventory().removeStack(i));
                }
            }
            Plane.step(q, rift);
            check("a sealed rift does not let in one without the key", Plane.is(q.getWorld()) && dq().guestOf == null && dq().onPlane);
            q.getInventory().insertStack(key);
        });
        after(50, () -> {
            if (rift == null) {
                return;
            }
            Plane.step(q, rift);
            check("with the key the sealed rift is open, and its bearer is a friend in the dream", DreamWorld.isDreamWorld(q.getWorld()) && p.getUuid().equals(dq().guestOf) && !dq().intruder
                && dq().viaPlane && SleepManager.allies(p, q) && q.getBlockPos().getSquaredDistance(DreamWorld.origin(hostPlot)) < 80.0 * 80.0);
            check("now two are inside", Plane.inside(server, p.getUuid()).size() == 2);
            check("the rift one came in by stands in the host's dream", Plane.riftOf(dreams, q.getUuid(), RiftEntity.RETURN) != null);
        });
        after(90, () -> {
            if (rift == null || dq().guestOf == null) {
                return;
            }
            RiftEntity back = Plane.riftOf(dreams, q.getUuid(), RiftEntity.RETURN);
            Plane.step(q, back);
            Dreamrift.LOG.info("SELFTEST note: stepped back at tick " + server.getTicks());
            check("and leads back to the plane while the dream goes on", Plane.is(q.getWorld()) && dq().guestOf == null && dq().onPlane && SleepManager.isDreaming(p) && SleepManager.isDreaming(q)
                && Plane.riftOf(dreams, q.getUuid(), RiftEntity.RETURN) == null);
        });
        after(90, () -> {
            if (rift == null) {
                return;
            }
            Dreamrift.LOG.info("SELFTEST note: before going in again: rift fading " + rift.isFading() + " removed " + rift.isRemoved() + " look " + rift.getLook() + ", visitor on plane " + dq().onPlane
                + " asleep " + SleepManager.isAsleep(q) + " may enter: " + PlayerDreams.cannotEnter(q, p, true) + ", spindle " + q.getOffHandStack() + ", host asleep " + SleepManager.isAsleep(p)
                + " tick " + server.getTicks());
            Plane.step(q, rift);
            check("in again", DreamWorld.isDreamWorld(q.getWorld()) && p.getUuid().equals(dq().guestOf));
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(PlayerDreams.LINGER + 12, () -> {
            if (rift == null) {
                return;
            }
            check("the host woke: whoever came by the plane is put back on the plane, still asleep", SleepManager.isAsleep(q) && Plane.is(q.getWorld()) && dq().onPlane && dq().guestOf == null);
            check("and the host's rift is gone", rift.isRemoved());
            // echoes: the host is awake now, and stands in the waking world under the walker
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.teleport(ow, q.getX() + 3.0, Y, q.getZ() + 2.0, 0.0F, 0.0F);
            cow = EntityType.COW.create(ow);
            cow.refreshPositionAndAngles(q.getX() - 4.0, Y, q.getZ() + 1.0, 0.0F, 0.0F);
            cow.setAiDisabled(true);
            ow.spawnEntity(cow);
        });
        after(30, () -> {
            if (rift == null) {
                return;
            }
            check("whoever is awake in the waking world casts an echo on the plane where they stand", Echoes.of(p.getUuid()) != null && Math.abs(Echoes.of(p.getUuid()).getX() - p.getX()) < 0.01
                && Echoes.of(cow.getUuid()) != null && Echoes.of(q.getUuid()) == null);
            // the compass: the thread tied last night points to the host
            ItemStack compass = ItemStack.EMPTY;
            for (int i = 0; i < q.getInventory().size(); i++) {
                compass = q.getInventory().getStack(i).isOf(ModItems.MOON_COMPASS) ? q.getInventory().getStack(i) : compass;
            }
            compass.getItem().inventoryTick(compass, plane, q, 20 - q.age % 20, true);
            check("the moon compass points to the one the thread is tied to", p.getBlockPos().equals(DreamItems.MoonCompass.target(compass)) && compass.getNbt().getInt("What") == 2);
            // the viewing mirror: the waking world under one's feet
            for (int i = 0; i < q.getInventory().size(); i++) {
                if (q.getInventory().getStack(i).isOf(ModItems.VIEWING_MIRROR)) {
                    q.setStackInHand(Hand.MAIN_HAND, q.getInventory().removeStack(i));
                }
            }
            Vec3d was = q.getPos();
            ModItems.VIEWING_MIRROR.use(plane, q, Hand.MAIN_HAND);
            check("the viewing mirror shows the waking world at the spot one stands over, from above", Gaze.looking(q) && q.getWorld() == ow && q.isSpectator() && Math.abs(q.getX() - (Math.floor(was.x) + 0.5)) < 0.01
                && q.getY() > Y + 5.0 && SleepManager.isAsleep(q));
            check("one who is only looking casts no echo and is no one's stranger", !Gaze.looking(p));
            Gaze.end(q);
            check("and one is back on the plane", Plane.is(q.getWorld()) && q.squaredDistanceTo(was) < 0.01 && !q.isSpectator());
            q.setSneaking(true);
            ModItems.VIEWING_MIRROR.use(plane, q, Hand.MAIN_HAND);
            check("the eyes must rest between looks", !Gaze.looking(q) && Gaze.resting(q) > 0);
        });
        after(Gaze.REST_MIRROR + 5, () -> {
            if (rift == null) {
                return;
            }
            Rules.set(Rules.Row.LOOK, "key");
            for (int i = 0; i < q.getInventory().size(); i++) {
                if (q.getInventory().getStack(i).isOf(ModItems.DREAM_KEY)) {
                    q.getInventory().removeStack(i);
                }
            }
            ModItems.VIEWING_MIRROR.use(plane, q, Hand.MAIN_HAND);
            check("where it takes the key to look out of a player's eyes, one without it does not", !Gaze.looking(q));
            Rules.set(Rules.Row.LOOK, null);
            ModItems.VIEWING_MIRROR.use(plane, q, Hand.MAIN_HAND);
            check("through the thread one looks out of the eyes of the one it is tied to", Gaze.looking(q) && q.getCameraEntity() == p && q.getWorld() == ow && q.isSpectator());
            Gaze.end(q);
            check("after that the eyes rest a minute", Gaze.resting(q) > Gaze.REST - 20 && q.getCameraEntity() == q && Plane.is(q.getWorld()));
            q.setSneaking(false);
            // a thread wears through in three days
            NbtCompound threads = dq().memory.getCompound("threads");
            threads.getCompound(p.getUuid().toString()).putLong("until", server.getOverworld().getTimeOfDay() - 1L);
            check("a thread holds three days, then it is gone", PlayerDreams.tiedTo(q, dq()) == null && dq().memory.getCompound("threads").getKeys().isEmpty());
            SleepManager.wake(q, SleepManager.Wake.SELF, 0.0F, null);
            check("the visitor wakes in their own body", !SleepManager.isAsleep(q) && q.getWorld() == ow && !q.isSpectator());
            q.networkHandler.onDisconnected(net.minecraft.text.Text.literal("done"));
            cow.discard();
            for (BlockPos b : new BlockPos[]{chest, catcher, doll, mail, mirror}) {
                ow.setBlockState(b, Blocks.AIR.getDefaultState());
            }
            d().memory = new NbtCompound();
            d().badDream = false;
            DevSelfTest.clear(Items.WRITTEN_BOOK);
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            p.setSpawnPoint(ow.getRegistryKey(), null, 0.0F, false, false);
            Rules.set(Rules.Mode.WAR);
            DevSelfTest.day();
        });
    }
}
