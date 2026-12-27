package com.windykindy49.dreamrift.bed;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Opened;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.advancement.Advancement;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The sittings of the chapter «Under the bed», and what they share. */
public final class DevBedTest {
    public static ServerPlayerEntity p;
    public static MinecraftServer server;
    private static NbtList before;
    private static boolean quietWas;
    private static int carsWere, sleeplessWere;

    private DevBedTest() {
    }

    /** Those who live as somebody at a game of their own does: they hold what they hold, use what they use; but they do not walk of themselves. */
    public static final Set<ServerPlayerEntity> LIVE = new java.util.LinkedHashSet<>();

    private static void live() {
        if (Rooms.waited() && DevBedDoor.goes()) {
            // (how long a room takes is a matter of the machine, and at this pace that is many ticks)
            DevBedDoor.hold(() -> !Rooms.waited());
        }
        for (ServerPlayerEntity who : List.copyOf(LIVE)) {
            Vec3d at = who.getPos();
            float yaw = who.getYaw(), pitch = who.getPitch();
            boolean rides = who.hasVehicle();
            who.playerTick();
            if (!rides && !who.hasVehicle() && who.isAlive()) {
                who.updatePositionAndAngles(at.x, at.y, at.z, yaw, pitch);
            }
        }
    }

    public static void script(MinecraftServer s, Set<String> skip) {
        server = s;
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.START_SERVER_TICK.register(x -> live());
        if (!skip.contains("b1")) {
            sit(DevBed1::script);
        }
        if (!skip.contains("b2")) {
            sit(DevBed2::script);
        }
        if (!skip.contains("b3")) {
            sit(DevBed3::script);
        }
        if (!skip.contains("b4")) {
            sit(DevBed4::script);
        }
        if (!skip.contains("b5")) {
            sit(DevBed5::script);
        }
        if (!skip.contains("b6")) {
            sit(DevBed6::script);
        }
        if (!skip.contains("b7")) {
            sit(DevBed7::script);
        }
        if (!skip.contains("b8")) {
            sit(DevBed8::script);
        }
        if (!skip.contains("b9")) {
            sit(DevBed9::script);
        }
        if (!skip.contains("b10")) {
            sit(DevBed10::script);
        }
        if (!skip.contains("b11")) {
            sit(DevBed11::script);
        }
        if (!skip.contains("b12")) {
            sit(DevBed12::script);
        }
        if (!skip.contains("b13")) {
            sit(com.windykindy49.dreamrift.bed.other.DevBed13::script);
        }
        if (!skip.contains("b14")) {
            sit(com.windykindy49.dreamrift.bed.other.DevBed14::script);
        }
        if (!skip.contains("b15")) {
            sit(com.windykindy49.dreamrift.bed.other.DevBed15::script);
        }
        if (!skip.contains("b16")) {
            sit(com.windykindy49.dreamrift.bed.other.DevBed16::script);
        }
        if (!skip.contains("b17")) {
            sit(com.windykindy49.dreamrift.bed.other.DevBed17::script);
        }
        if (!skip.contains("b18")) {
            sit(com.windykindy49.dreamrift.bed.other.DevBed18::script);
        }
        if (!skip.contains("b19")) {
            sit(com.windykindy49.dreamrift.bed.other.DevBed19::script);
        }
        if (!skip.contains("b20")) {
            sit(DevBed20::script);
        }
    }

    private static void sit(Runnable script) {
        after(5, DevBedTest::begin);
        script.run();
        after(5, DevBedTest::end);
    }

    // ------------------------------------------------------------------ the stage
    public static void begin() {
        p = DevBedDoor.player();
        if (SleepManager.isAsleep(p)) {
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        // (the sittings before may have left them anywhere, in the deep and out at sea: they go to sleep by their own bed)
        BlockPos bed = DevBedDoor.bedHead();
        if (bed != null) {
            stand(p, DevBedDoor.overworld(), bed.getX() - 1.5, DevBedDoor.ground(), bed.getZ() + 0.5, 0.0F, 0.0F);
        }
        before = p.getInventory().writeNbt(new NbtList());
        quietWas = com.windykindy49.dreamrift.core.Nightmares.quiet;
        com.windykindy49.dreamrift.core.Nightmares.quiet = true;
        // (no car happens by: in its light everything is a thing for a while, and what is being looked at would not be there. The one that is looked at is called)
        carsWere = com.windykindy49.dreamrift.bed.night.Child.CAR_EVERY;
        com.windykindy49.dreamrift.bed.night.Child.CAR_EVERY = 1000000;
        // (nor does anybody who cannot sleep come to where the script's player lies: a sitting is longer than a night)
        sleeplessWere = com.windykindy49.dreamrift.core.TimeRules.SLEEPLESS_EVERY;
        com.windykindy49.dreamrift.core.TimeRules.SLEEPLESS_EVERY = 100000000;
        DevBedDoor.overworld().getEntitiesByClass(net.minecraft.entity.mob.HostileEntity.class, p.getBoundingBox().expand(64.0), e -> true).forEach(Entity::discard);
        p.getInventory().clear();
        p.clearStatusEffects();
        p.setHealth(20.0F);
        p.getHungerManager().setFoodLevel(20);
    }

    /** Gives the player of the script back what the other sittings count on, and leaves nothing of the chapter behind that could stir them. */
    public static void end() {
        LIVE.clear();
        up();
        com.windykindy49.dreamrift.core.Nightmares.quiet = quietWas;
        com.windykindy49.dreamrift.bed.night.Child.CAR_EVERY = carsWere;
        com.windykindy49.dreamrift.core.TimeRules.SLEEPLESS_EVERY = sleeplessWere;
        p.getInventory().clear();
        p.getInventory().readNbt(before);
        p.clearStatusEffects();
        p.setHealth(20.0F);
        DreamerState.of(p).counters.put("nightmares_solved", 0);
    }

    public static Dreamer d() {
        return DreamerState.of(p);
    }

    public static ServerWorld rooms() {
        return Rooms.world(server);
    }

    public static ServerWorld dreams() {
        return DreamWorld.world(server);
    }

    public static NightRun run() {
        return Rooms.run(d().home());
    }

    /** Lays all that ever comes open in the room of nobody, whose ground comes bit by bit and in no order at all. Gives how many spots are not as they are drawn. */
    public static int laidAmiss(int plot, long seed) {
        int places = Opened.WARDROBE | Opened.WOOD | Opened.BACK | Opened.BOOK1 | Opened.BOOK2 | Opened.BOOK3;
        java.util.Random dice = new java.util.Random(seed);
        Set<Long> there = new java.util.HashSet<>();
        Openings o = new Openings(rooms(), plot, places, c -> there.contains(c) || dice.nextInt(12) == 0 && rooms().getChunk(ChunkPos.getPackedX(c), ChunkPos.getPackedZ(c)) != null && there.add(c));
        long since = System.nanoTime();
        while (!o.tick() && System.nanoTime() - since < 60_000_000_000L) {
            Thread.onSpinWait();
        }
        int amiss = 0;
        for (int place : Opened.ALL) {
            if ((places & place) == 0) {
                continue;
            }
            com.windykindy49.dreamrift.bed.room.Sheet s = Opened.sheet(place);
            for (int y = s.y0; y <= s.y1; y++) {
                for (int z = s.z0; z <= s.z1; z++) {
                    for (int x = s.x0; x <= s.x1; x++) {
                        BlockState want = com.windykindy49.dreamrift.bed.block.Mats.state(Opened.at(places, x, y, z)), is = rooms().getBlockState(Rooms.pos(plot, x, y, z));
                        amiss += is == want || is.isOf(want.getBlock()) && is.contains(net.minecraft.state.property.Properties.LIT) ? 0 : 1;
                    }
                }
            }
        }
        return amiss;
    }

    /** For the pictures: the little house of a dreamer around whom nothing stands. */
    public static void toyHouse(NightRun run, java.util.UUID whose) {
        LittleHouse.lay(run, whose, new net.minecraft.nbt.NbtCompound());
    }

    public static boolean inRoom(ServerPlayerEntity who) {
        return Rooms.is(who.getWorld());
    }

    /** Asleep at once, where one stands. */
    public static boolean sleep(ServerPlayerEntity who) {
        who.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        boolean is = SleepManager.fallAsleep(who, false);
        if (is) {
            awake(DreamWorld.origin(SleepManager.plotOf(DreamerState.of(who))));
        }
        return is;
    }

    /** The middle of a dream is kept awake: the script's player does not walk, and the world does not wake about it of itself. */
    public static void awake(BlockPos o) {
        ChunkPos c = new ChunkPos(o);
        for (int dz = -2; dz <= 2; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                dreams().setChunkForced(c.x + dx, c.z + dz, true);
                dreams().getChunk(c.x + dx, c.z + dz);
            }
        }
    }

    public static void up() {
        if (SleepManager.isAsleep(p)) {
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        }
    }

    /** Asleep, and into the room by the light under the bed. It takes the room a while to be there. */
    public static void into(int night) {
        after(3, () -> {
            up();
            d().bump("nightmares_solved", 1);
            d().counters.put("bed_nights", night - 1);
            d().memory.putInt("bed_story", Math.min(NightRun.TOLD, night - 1));
            sleep(p);
            Rooms.keep(server, d().home(), 1200);
        });
        after(100, () -> Rooms.crawl(p, d().home()));
        // (it is made off the main thread and nobody waits for it; on a machine that has much else to do that is a while at this pace. So the script waits)
        after(100, DevBedTest::whole);
        after(60, () -> {
            if (!inRoom(p)) {
                note("not in the room: asleep " + SleepManager.isDreaming(p) + " lit " + Rooms.lit(server, d(), d().home()) + " world " + p.getWorld().getRegistryKey().getValue());
            }
        });
    }

    /** Whether all of the room is awake: what lies in its corners is there for whoever looks for it. */
    private static boolean stirs() {
        BlockPos a = at(0, 0, 0), b = at(com.windykindy49.dreamrift.bed.room.Room.W, 0, com.windykindy49.dreamrift.bed.room.Room.L);
        for (int z = a.getZ() >> 4; z <= b.getZ() >> 4; z++) {
            for (int x = a.getX() >> 4; x <= b.getX() >> 4; x++) {
                if (!rooms().shouldTickEntity(new BlockPos(x << 4, a.getY(), z << 4))) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Waits till every piece of the room is there. */
    public static void whole() {
        DevBedDoor.hold(DevBedTest::stirs);
        BlockPos a = at(-2, 0, -2), b = at(com.windykindy49.dreamrift.bed.room.Room.W + 2, 0, com.windykindy49.dreamrift.bed.room.Room.L + 2);
        for (int z = a.getZ() >> 4; z <= b.getZ() >> 4; z++) {
            for (int x = a.getX() >> 4; x <= b.getX() >> 4; x++) {
                rooms().getChunk(x, z);
            }
        }
    }

    // ------------------------------------------------------------------ the hands
    /** Sets the player down in the room, in its own measure. */
    public static void put(ServerPlayerEntity who, double x, double y, double z, float yaw, float pitch) {
        Vec3d at = Rooms.at(SleepManager.plotOf(DreamerState.of(who)), x, y, z);
        stand(who, rooms(), at.x, at.y, at.z, yaw, pitch);
    }

    /** Sets a player down somewhere, looking somewhere. (Of one at a game of their own the head turns with the body as they tick; of these it is turned here.) */
    public static void stand(ServerPlayerEntity who, ServerWorld world, double x, double y, double z, float yaw, float pitch) {
        who.teleport(world, x, y, z, yaw, pitch);
        world.getChunkManager().updatePosition(who);
        who.setVelocity(Vec3d.ZERO);
        who.fallDistance = 0.0F;
        turn(who, yaw, pitch);
    }

    public static void turn(ServerPlayerEntity who, float yaw, float pitch) {
        who.setYaw(yaw);
        who.setPitch(pitch);
        who.prevYaw = who.headYaw = who.prevHeadYaw = who.bodyYaw = who.prevBodyYaw = yaw;
        who.prevPitch = pitch;
    }

    public static void put(double x, double y, double z) {
        put(p, x, y, z, 0.0F, 0.0F);
    }

    public static BlockPos at(int x, int y, int z) {
        return Rooms.pos(d().home(), x, y, z);
    }

    public static Vec3d vec(double x, double y, double z) {
        return Rooms.at(d().home(), x, y, z);
    }

    public static BlockState state(int x, int y, int z) {
        return rooms().getBlockState(at(x, y, z));
    }

    public static void hold(ItemStack stack) {
        p.getInventory().selectedSlot = 0;
        p.getInventory().setStack(0, stack);
    }

    public static ItemStack held() {
        return p.getMainHandStack();
    }

    /** A click with what is in the hand on a side of a block, as the game takes it from a client. */
    public static ActionResult click(BlockPos pos, Direction side) {
        return click(p, pos, side);
    }

    public static ActionResult click(ServerPlayerEntity who, BlockPos pos, Direction side) {
        Vec3d hit = Vec3d.ofCenter(pos).add(side.getOffsetX() * 0.5, side.getOffsetY() * 0.5, side.getOffsetZ() * 0.5);
        return who.interactionManager.interactBlock(who, who.getWorld(), who.getMainHandStack(), Hand.MAIN_HAND, new BlockHitResult(hit, side, pos, false));
    }

    /** A click with what is in the hand at nothing. */
    public static ActionResult use() {
        return p.interactionManager.interactItem(p, p.getWorld(), p.getMainHandStack(), Hand.MAIN_HAND);
    }

    /** Draws once from where the player is set down, the way they are made to look. True if anything was drawn. */
    public static boolean wax(com.windykindy49.dreamrift.bed.draw.CrayonItem.Wax wax, double x, double y, double z, float yaw, float pitch) {
        put(p, x, y, z, yaw, pitch);
        return wax(wax);
    }

    /** The same from where they stand. */
    public static boolean wax(com.windykindy49.dreamrift.bed.draw.CrayonItem.Wax wax) {
        Item item = com.windykindy49.dreamrift.bed.item.BedItems.CRAYONS[wax.ordinal()];
        if (!held().isOf(item)) {
            hold(new ItemStack(item));
        }
        int worn = held().getDamage();
        p.getItemCooldownManager().remove(item);
        if (wax == com.windykindy49.dreamrift.bed.draw.CrayonItem.Wax.BLACK || wax == com.windykindy49.dreamrift.bed.draw.CrayonItem.Wax.PINK) {
            use();
        } else {
            item.usageTick(p.getWorld(), p, held(), 71990);
        }
        return held().isEmpty() || held().getDamage() > worn;
    }

    public static ActionResult touch(Entity e) {
        return p.interact(e, Hand.MAIN_HAND);
    }

    public static int count(Item item) {
        return p.getInventory().count(item);
    }

    public static <T extends Entity> List<T> about(Class<T> type, Predicate<T> which) {
        return rooms().getEntitiesByClass(type, Rooms.box(d().home()).expand(4.0), which);
    }

    public static <T extends Entity> List<T> about(Class<T> type) {
        return about(type, e -> !e.isRemoved());
    }

    public static <T extends Entity> List<T> near(ServerWorld world, Class<T> type, Vec3d at, double reach) {
        return world.getEntitiesByClass(type, new Box(at, at).expand(reach), e -> !e.isRemoved());
    }

    /** Takes away whatever somebody has set up or drawn in this part of the room: the sittings before have been here too, and a light they left makes a thing of everything. */
    public static void bare(int x0, int y0, int z0, int x1, int y1, int z1) {
        for (BlockPos q : BlockPos.iterate(at(x0, y0, z0), at(x1, y1, z1))) {
            BlockState s = rooms().getBlockState(q);
            if (!s.isAir() && s.getHardness(rooms(), q) >= 0.0F) {
                rooms().setBlockState(q, net.minecraft.block.Blocks.AIR.getDefaultState());
            }
        }
    }

    /** The room without what gets up in it, for sittings that look at something else. */
    public static void quiet() {
        for (Foe f : run().foes.up()) {
            f.discard();
        }
        run().foes.clear();
    }

    public static boolean deed(ServerPlayerEntity who, String id) {
        Advancement a = server.getAdvancementLoader().get(Dreamrift.id("bed/" + id));
        return a != null && who.getAdvancementTracker().getProgress(a).isDone();
    }

    public static boolean knows(String entry) {
        return com.windykindy49.dreamrift.core.Sonnik.knows(d(), entry);
    }
}
