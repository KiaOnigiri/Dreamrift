package com.windykindy49.dreamrift.bed;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.entity.BundleEntity;
import com.windykindy49.dreamrift.bed.entity.FigureEntity;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.entity.SoldierEntity;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.core.Deeds;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Numbers;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.waking.DevCoinDoor;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** b8: company of up to four; pets on the shelf; what the book and the deeds of the mod itself make of the chapter; numbers; what a whole night costs the server. */
final class DevBed8 {
    private static final List<ServerPlayerEntity> GUESTS = new ArrayList<>();
    private static WolfEntity wolf;
    private static int alone, had;
    private static long world, worlds, from, runs, runTicks;
    private static boolean timed;
    private static com.windykindy49.dreamrift.bed.entity.DustEntity goer;
    private static Vec3d stood;
    private static int late;
    private static float feared;

    private DevBed8() {
    }

    /** A key to the dream of the script's player: whoever has it is a friend there, and does not come unasked. */
    private static ItemStack key() {
        ItemStack k = new ItemStack(com.windykindy49.dreamrift.registry.ModItems.DREAM_KEY);
        k.getOrCreateNbt().putUuid("Owner", p.getUuid());
        k.getNbt().putString("OwnerName", p.getGameProfile().getName());
        return k;
    }

    private static NightRun ours() {
        return Rooms.run(d().home());
    }

    /** What this thread has worked till now, in nanoseconds: what the machine does for others meanwhile does not count. */
    private static long worked() {
        java.lang.management.ThreadMXBean threads = java.lang.management.ManagementFactory.getThreadMXBean();
        return threads.isCurrentThreadCpuTimeSupported() ? threads.getCurrentThreadCpuTime() : System.nanoTime();
    }

    static void script() {
        ServerTickEvents.START_WORLD_TICK.register(w -> {
            if (timed && Rooms.is(w)) {
                from = worked();
            }
        });
        ServerTickEvents.END_WORLD_TICK.register(w -> {
            if (timed && Rooms.is(w)) {
                world += worked() - from;
                worlds++;
            }
        });
        // ---- the book
        after(3, () -> {
            ServerPlayerEntity reader = DevBedDoor.fake(server, "Reader");
            Dreamer r = DreamerState.of(reader);
            for (String e : Sonnik.ENTRIES) {
                if (!e.startsWith("bed_")) {
                    r.known.add(e.startsWith("page_") ? "story." + e.substring(5) : "entry." + e);
                }
            }
            boolean silent = true;
            for (int i = 0; i < 40; i++) {
                silent &= Sonnik.learnRandom(reader) == null;
            }
            silent &= Sonnik.ENTRIES.stream().noneMatch(e -> e.startsWith("bed_") && Sonnik.knows(r, e));
            check("bed: a loose page of the book never tells of the chapter", silent);
            Deeds.level(reader);
            net.minecraft.advancement.Advancement whole = server.getAdvancementLoader().get(Dreamrift.id("deeds/whole_book"));
            check("bed: and one knows the whole book without it", whole != null && reader.getAdvancementTracker().getProgress(whole).isDone());
            check("bed: nothing of the tab of the chapter is seen by one who has not been there", !deed(reader, "root"));
            server.getPlayerManager().remove(reader);
            List<String> sad = new ArrayList<>();
            for (Numbers.Entry e : Numbers.all()) {
                if (e.key.startsWith("bed.") && (e.made < e.least || e.made > e.most || e.about.isEmpty())) {
                    sad.add(e.key);
                }
            }
            long mine = Numbers.all().stream().filter(e -> e.key.startsWith("bed.")).count();
            check("bed: " + mine + " numbers of the chapter may be set by a server, each within its bounds", mine >= 85 && sad.isEmpty());
            boolean set = Numbers.set("bed.evening", 2400) && NightRun.EVENING == 2400 && Numbers.set("bed.evening", 4800) && NightRun.EVENING == 4800;
            check("bed: and what is set is what the night goes by", set);
            // the mods that show recipes: every table has a picture and a name, and what is mended is mended there as it is in the room
            String air = new net.minecraft.item.ItemStack(net.minecraft.item.Items.AIR).getName().getString();
            check("bed: every table of the recipe viewers has a picture and a name of its own", java.util.Arrays.stream(com.windykindy49.dreamrift.compat.Views.Kind.values())
                .allMatch(k -> !k.icon().isEmpty() && !k.title().getString().equals(air)));
            long shown = com.windykindy49.dreamrift.compat.Views.all(server.getRecipeManager()).stream().filter(v -> v.kind() == com.windykindy49.dreamrift.compat.Views.Kind.BED_PINCUSHION
                && v.in().stream().noneMatch(i -> i.isEmpty() || i.get(0).isEmpty()) && !v.out().get(0).isEmpty()).count();
            check("bed: and each of the toys that can be mended is shown there with its parts", shown == com.windykindy49.dreamrift.bed.item.Mending.ALL.size() && shown == 9);
            check("bed: and so is what the seamstress sews", com.windykindy49.dreamrift.compat.Views.all(server.getRecipeManager()).stream().filter(v -> v.kind() == com.windykindy49.dreamrift.compat.Views.Kind.BED_SEAMSTRESS && v.in().size() == 2).count() == 3);
            // a pet by the bed
            up();
            d().memory.remove("bed_pets");
            stand(p, DevBedDoor.overworld(), DevBedDoor.bedHead().getX() - 2.5, DevBedDoor.ground(), DevBedDoor.bedHead().getZ() + 0.5, 0.0F, 0.0F);
            wolf = EntityType.WOLF.create(DevBedDoor.overworld());
            wolf.refreshPositionAndAngles(p.getX() + 3.0, p.getY(), p.getZ() + 3.0, 0.0F, 0.0F);
            wolf.setTamed(true);
            wolf.setOwnerUuid(p.getUuid());
            wolf.setSitting(true);
            wolf.setPersistent();
            DevBedDoor.overworld().spawnEntity(wolf);
        });
        into(1);
        after(20, () -> {
            check("bed: in the room", inRoom(p));
            List<FigureEntity> shelf = about(FigureEntity.class);
            check("bed: the likeness of the dog that sleeps by one's bed stands on the shelf", shelf.size() == 1 && shelf.get(0).of().getString("id").equals("minecraft:wolf"));
            alone = about(Foe.class).size();
            // ---- three more come into the dream
            for (int i = 0; i < 4; i++) {
                ServerPlayerEntity g = DevBedDoor.fake(server, "Guest" + i);
                g.teleport(DevBedDoor.overworld(), DreamerState.of(p).bodyX + 1.0, DevBedDoor.ground(), DreamerState.of(p).bodyZ + 1.0, 0.0F, 0.0F);
                g.getInventory().setStack(3, new ItemStack(Items.BREAD, 2 + i));
                if (i < 3) {
                    g.getInventory().setStack(7, key());
                }
                GUESTS.add(g);
            }
            boolean all = true;
            for (ServerPlayerEntity g : GUESTS) {
                all &= SleepManager.fallAsleepBeside(g, p);
            }
            check("bed: guests come into the dream", all && GUESTS.stream().allMatch(g -> SleepManager.plotOf(DreamerState.of(g)) == d().home() && DreamWorld.isDreamWorld(g.getWorld())));
        });
        after(10, () -> {
            // the light is there for them too, though none of them has answered a nightmare
            boolean three = Rooms.crawl(GUESTS.get(0), d().home()) && Rooms.crawl(GUESTS.get(1), d().home()) && Rooms.crawl(GUESTS.get(2), d().home());
            check("bed: whoever shares the dream may creep in after its dreamer", three);
            check("bed: whoever came into the dream unasked may not", DreamerState.of(GUESTS.get(3)).intruder && !Rooms.crawl(GUESTS.get(3), d().home()));
            DreamerState.of(GUESTS.get(3)).intruder = false;
        });
        after(60, () -> {
            NightRun run = ours();
            check("bed: four are in one room", run != null && run.players().size() == 4 && run.watchers() == 4);
            check("bed: a fifth finds no room", !Rooms.crawl(GUESTS.get(3), d().home()) && DreamWorld.isDreamWorld(GUESTS.get(3).getWorld()));
            check("bed: each with pockets of their own", GUESTS.get(1).getInventory().isEmpty() && GUESTS.get(1).getInventory() != p.getInventory());
            int now = about(Foe.class).size();
            note("creatures of the night: " + alone + " for one, " + now + " for four");
            check("bed: the more watch, the more there is to watch for", now >= Math.round(alone * 2.0) && now <= Math.round(alone * 2.4));
            // ---- one goes to rest, and the others do not
            run.set(NightRun.Phase.EVENING, 500, 0.0F);
            run.rest(p, at(60, 0, 150));
            boolean waits = run.ticks() < 600;
            run.rest(GUESTS.get(0), at(60, 0, 150));
            run.rest(GUESTS.get(1), at(60, 0, 150));
            waits &= run.ticks() < 600;
            run.rest(GUESTS.get(2), at(60, 0, 150));
            check("bed: the evening goes by when all of them have lain down", waits && run.ticks() >= NightRun.EVENING - 300);
            // ---- a guest's thing in the shoe box, and the guest wakes
            ServerPlayerEntity g = GUESTS.get(2);
            BlockPos nest = Gifts.nest(run, 1);
            Vec3d by = Rooms.local(Vec3d.ofBottomCenter(nest));
            put(g, by.x, by.y + 1.0, by.z, 0.0F, 0.0F);
            g.getInventory().selectedSlot = 0;
            g.getInventory().setStack(0, new ItemStack(BedItems.COIN, 2));
            click(g, nest, Direction.UP);
            check("bed: the shoe box takes a guest's thing", rooms().getBlockEntity(nest) instanceof BedThings.HolderEntity h && g.getUuid().equals(h.by));
            SleepManager.wake(g, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(10, () -> {
            ServerPlayerEntity g = GUESTS.get(2);
            check("bed: a guest who wakes has it by where they lay, and their own things in their pockets; the others go on", !SleepManager.isAsleep(g) && g.getInventory().count(Items.BREAD) == 4
                && near(DevBedDoor.overworld(), BundleEntity.class, g.getPos(), 6.0).stream().anyMatch(b -> g.getUuid().equals(b.whose()) && b.in().stream().anyMatch(s -> s.isOf(BedItems.COIN))) && ours().players().size() == 3);
            near(DevBedDoor.overworld(), BundleEntity.class, g.getPos(), 8.0).forEach(Entity::discard);
            // ---- a night of all of them, till morning; first what it costs
            NightRun run = ours();
            run.setNight(3);
            run.set(NightRun.Phase.DARK, 4500, 30.0F);
            for (int i = 0; i < 6; i++) {
                SoldierEntity s = new SoldierEntity(com.windykindy49.dreamrift.bed.entity.BedEntities.SOLDIER, rooms());
                s.of(p);
                Vec3d at = vec(66.0 + i * 1.6, 0.0, 170.0);
                s.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
                rooms().spawnEntity(s);
            }
            for (ServerPlayerEntity who : List.of(p, GUESTS.get(0), GUESTS.get(1))) {
                who.setInvulnerable(true);
                put(who, 70.0, 0.0, 178.0, 0.0F, 0.0F);
            }
        });
        after(100, () -> {
            world = worlds = runs = runTicks = 0L;
            timed = true;
        });
        after(400, () -> {
            timed = false;
            NightRun run = ours();
            long t = worked();
            for (int i = 0; i < 100; i++) {
                run.tick();
            }
            runs = worked() - t;
            double w = world / 1.0e6 / Math.max(1L, worlds), r = runs / 1.0e6 / 100.0;
            note(String.format(java.util.Locale.ROOT, "a tick of the room in the dark with %d creatures up, six soldiers and three players: %.2f ms of work for its world, %.2f ms for the night itself; %d ticks measured",
                run.foes.up().size(), w, r, worlds));
            check("bed: a night of a company costs the server no more than a few milliseconds a tick", worlds >= 350 && w + r < 12.0);
            about(SoldierEntity.class).forEach(Entity::discard);
            for (Foe f : about(Foe.class)) {
                f.discard();
            }
            run.set(NightRun.Phase.DARK, NightRun.DARKNESS - 2, 5.0F);
        });
        after(NightRun.DAWN + 20, () -> {
            boolean all = !SleepManager.isAsleep(p) && Bed.nights(d()) == 1;
            for (int i = 0; i < 2; i++) {
                all &= !SleepManager.isAsleep(GUESTS.get(i)) && Bed.nights(DreamerState.of(GUESTS.get(i))) == 1 && GUESTS.get(i).getInventory().count(Items.BREAD) == 2 + i;
            }
            check("bed: in the morning all of them wake, and the night counts for each", all);
            check("bed: and each has a gift", near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 12.0).stream().filter(b -> b.in().stream().anyMatch(s -> s.isOf(BedItems.BADGES[0]))).count() == 3);
            near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 16.0).forEach(Entity::discard);
            p.setInvulnerable(false);
            GUESTS.forEach(g -> g.setInvulnerable(false));
        });
        // ---- what a room costs that nobody has been in yet
        after(20, () -> {
            try {
                java.lang.reflect.Field made = Room.class.getDeclaredField("made");
                made.setAccessible(true);
                made.set(null, new java.lang.ref.SoftReference<>(null));
            } catch (ReflectiveOperationException e) {
                com.windykindy49.dreamrift.Dreamrift.LOG.error("no drawing", e);
            }
            long t = System.nanoTime();
            Room.sheet();
            double drawn = (System.nanoTime() - t) / 1.0e6;
            BlockPos a = Rooms.pos(60, -2, 0, -2), b = Rooms.pos(60, Room.W + 2, 0, Room.L + 2);
            int n = 0;
            t = System.nanoTime();
            for (int z = a.getZ() >> 4; z <= b.getZ() >> 4; z++) {
                for (int x = a.getX() >> 4; x <= b.getX() >> 4; x++) {
                    rooms().getChunk(x, z);
                    n++;
                }
            }
            double laid = (System.nanoTime() - t) / 1.0e6;
            note(String.format(java.util.Locale.ROOT, "a room nobody has been in: %.0f ms for its drawing (once for the whole server, off the main thread), %.0f ms for its %d chunks, %.1f ms each (light and all, off the main thread too)",
                drawn, laid, n, laid / n));
            check("bed: a room nobody has been in is what was drawn, to its last corner", rooms().getBlockState(Rooms.pos(60, Room.PINCUSHION[0], Room.PINCUSHION[1], Room.PINCUSHION[2])).isOf(BedThings.PINCUSHION)
                && rooms().getBlockState(Rooms.pos(60, Room.W - 1, -1, Room.L - 1)) == RoomChunkGenerator.drawn(Room.W - 1, -1, Room.L - 1) && !rooms().getBlockState(Rooms.pos(60, Room.W - 1, -1, Room.L - 1)).isAir());
        });
        // ---- the dreamer wakes with guests in the room
        after(40, () -> {
            for (ServerPlayerEntity g : GUESTS) {
                if (SleepManager.isAsleep(g)) {
                    SleepManager.wake(g, SleepManager.Wake.WOKEN, 0.0F, null);
                }
            }
            sleep(p);
            Rooms.keep(server, d().home(), 1200);
            GUESTS.get(0).removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            SleepManager.fallAsleepBeside(GUESTS.get(0), p);
        });
        after(60, () -> {
            had = GUESTS.get(0).getInventory().count(Items.BREAD);
            Rooms.crawl(p, d().home());
            Rooms.crawl(GUESTS.get(0), d().home());
        });
        after(230, () -> {
            check("bed: host and guest are in the room", ours() != null && ours().players().size() == 2);
            GUESTS.get(0).getInventory().setStack(4, new ItemStack(BedItems.SPRING, 3));
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(3, () -> {
            ServerPlayerEntity g = GUESTS.get(0);
            note("the guest whose host has woken: in " + g.getWorld().getRegistryKey().getValue() + ", asleep " + SleepManager.isAsleep(g) + ", bread " + g.getInventory().count(Items.BREAD) + " and had " + had + ", springs "
                + g.getInventory().count(BedItems.SPRING));
            check("bed: when the dreamer wakes, whoever is with them is put back into the dream, with what they had in it", !Rooms.is(g.getWorld()) && !Pockets.aside(DreamerState.of(g))
                && g.getInventory().count(Items.BREAD) == (SleepManager.isAsleep(g) ? had : 2) && g.getInventory().count(BedItems.SPRING) == 0);
        });
        after(60, () -> {
            check("bed: the room is put away when nobody is in it", Rooms.runs().isEmpty());
            for (ServerPlayerEntity g : GUESTS) {
                if (SleepManager.isAsleep(g)) {
                    SleepManager.wake(g, SleepManager.Wake.WOKEN, 0.0F, null);
                }
                server.getPlayerManager().remove(g);
            }
            GUESTS.clear();
            if (wolf != null) {
                wolf.discard();
            }
            check("bed: and with nobody asleep nothing of the chapter is about", rooms().getPlayers().isEmpty() && near(dreams(), com.windykindy49.dreamrift.bed.entity.UnderlightEntity.class, Vec3d.ofCenter(DreamWorld.origin(d().home())), 8.0).isEmpty());
        });
        coin();
    }

    /** What is in the pockets of the room while one is not there. */
    private static int laid(net.minecraft.item.Item item) {
        int n = 0;
        for (net.minecraft.nbt.NbtElement e : d().memory.getCompound("bed_pockets").getList("items", net.minecraft.nbt.NbtElement.COMPOUND_TYPE)) {
            ItemStack s = ItemStack.fromNbt((net.minecraft.nbt.NbtCompound)e);
            n += s.isOf(item) ? s.getCount() : 0;
        }
        return n;
    }

    /**
     * Two chapters in one night. With the coin of false awakenings under one's pillow the morning after the room is not a true one: what is in the
     * pockets of the room stays in the room, what lies in the shoe box waits for the true morning, and nothing is there twice.
     */
    private static void coin() {
        after(5, () -> {
            up();
            p.getInventory().clear();
            p.getInventory().setStack(5, new ItemStack(Items.DIAMOND, 7));
            d().memory.remove("bed_pockets");
            d().memory.remove("bed_parcel");
            d().bump("nightmares_solved", 1);
            DevCoinDoor.lay(p, DevBedDoor.bedHead());
            DevBedDoor.night();
            carpet(true);
        });
        // (it is night a tick after it has been made so)
        after(5, () -> {
            p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            DevBedDoor.lieDown();
        });
        after(125, () -> {
            check("bed: asleep, with a coin under the pillow", SleepManager.isDreaming(p));
            awake(DreamWorld.origin(d().home()));
            Rooms.keep(server, d().home(), 1200);
            DevBedDoor.hold(() -> DevCoinDoor.ready(p));
        });
        after(40, () -> Rooms.crawl(p, d().home()));
        after(100, DevBedTest::whole);
        after(20, () -> {
            NightRun run = ours();
            check("bed: a false morning is made ready while one is in the room", inRoom(p) && run != null && DevCoinDoor.ready(p));
            quiet();
            p.getInventory().clear();
            p.getInventory().setStack(3, new ItemStack(BedItems.COG, 2));
            BlockPos nest = Gifts.nest(run, 1);
            Vec3d by = Rooms.local(Vec3d.ofBottomCenter(nest));
            put(by.x, by.y + 1.0, by.z);
            hold(new ItemStack(BedItems.BUTTON, 1));
            click(nest, Direction.UP);
            check("bed: something lies in the shoe box", rooms().getBlockEntity(nest) instanceof BedThings.HolderEntity h && p.getUuid().equals(h.by) && count(BedItems.BUTTON) == 0);
            // ---- a lucid moment in the middle of the dark
            put(70.0, 0.0, 100.0);
            run.set(NightRun.Phase.DARK, 2000, 40.0F);
            goer = DevBed2.dust(70.0, 0.0, 120.0, 1);
        });
        after(60, () -> {
            stood = goer.getPos();
            late = ours().ticks();
            feared = ours().fear();
            check("bed: something is up and on its way", !goer.thing() && goer.isAlive());
            DevCoinDoor.still(p);
        });
        after(70, () -> check("bed: in a lucid moment it stands where it stood, the night gets no later, and the child is not frightened", goer.getPos().distanceTo(stood) < 0.01 && ours().ticks() - late <= 1 && Math.abs(ours().fear() - feared) < 0.01F));
        after(90, () -> {
            check("bed: when it is over all of it goes on", goer.getPos().distanceTo(stood) > 1.0 && ours().ticks() - late > 30 && Math.abs(ours().fear() - feared) > 0.01F);
            quiet();
            ours().set(NightRun.Phase.DARK, NightRun.DARKNESS - 2, 5.0F);
        });
        after(NightRun.DAWN + 20, () -> {
            check("bed: the morning after the room is a false one, and the room is behind one", DevCoinDoor.in(p) && SleepManager.isAsleep(p) && !Pockets.aside(d()) && Rooms.runs().stream().noneMatch(r -> !r.players().isEmpty()));
            check("bed: in it one has what lay by the bed, and nothing out of the room", count(Items.DIAMOND) == 7 && count(BedItems.COG) == 0 && laid(BedItems.COG) == 2 && laid(Items.DIAMOND) == 0);
            DevCoinDoor.leave(p);
            check("bed: the true one gives one's own things back, and once", !SleepManager.isAsleep(p) && p.getWorld() == DevBedDoor.overworld() && count(Items.DIAMOND) == 7 && count(BedItems.COG) == 0 && laid(BedItems.COG) == 2
                && laid(Items.DIAMOND) == 0);
            List<BundleEntity> parcels = near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 8.0);
            check("bed: and only then the parcel lies under the bed: what was in the shoe box, and the badge for the night", parcels.size() == 1 && parcels.get(0).in().stream().anyMatch(s -> s.isOf(BedItems.BUTTON))
                && parcels.get(0).in().stream().filter(s -> java.util.Arrays.asList(BedItems.BADGES).contains(s.getItem())).count() == 1);
            check("bed: on the floor beside it, carpet or no carpet, and not on the pillow", parcels.size() == 1 && parcels.get(0).getY() < DevBedDoor.bedHead().getY() + 0.2 && parcels.get(0).getY() > DevBedDoor.bedHead().getY() + 0.05);
            parcels.forEach(Entity::discard);
            carpet(false);
            DevCoinDoor.forget(p);
        });
    }

    /** Lays a carpet about the bed, or takes it up again. */
    private static void carpet(boolean lies) {
        net.minecraft.server.world.ServerWorld w = DevBedDoor.overworld();
        BlockPos bed = DevBedDoor.bedHead();
        for (BlockPos q : BlockPos.iterate(bed.add(-3, 0, -3), bed.add(3, 0, 3))) {
            if (lies ? w.getBlockState(q).isAir() && w.getBlockState(q.down()).isSolidBlock(w, q.down()) : w.getBlockState(q).isOf(net.minecraft.block.Blocks.WHITE_CARPET)) {
                w.setBlockState(q, (lies ? net.minecraft.block.Blocks.WHITE_CARPET : net.minecraft.block.Blocks.AIR).getDefaultState(), 2);
            }
        }
    }
}
