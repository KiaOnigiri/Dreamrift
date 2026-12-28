package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.Deeds;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.net.Net;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * "The Thirteenth Hour": a hotel that stands in a dream. This is where it touches the rest of the mod: how one falls asleep into it, how one
 * wakes out of it and with what, the lone door with the number 1 that stands in the dream of whoever has been out on the common plane, and what
 * may not be done to the hotel's own walls.
 */
public final class Hotel {
    public static final RegistryKey<World> WORLD = RegistryKey.of(RegistryKeys.WORLD, Dreamrift.id("hotel"));
    /** What a sleep spent in the hotel is called in the dreamer's record. */
    public static final String HOST = "hotel";
    /** At this hour of the waking world the hotel wakes its guests: a little before the hour at which a held night stops. */
    public static final long DAWN = 22400L;

    /** How many dreams are taken as a deposit when the card is put under the pillow. */
    public static int DEPOSIT = 8;
    /** How many can check in together, and how near one another their bodies have to lie. */
    public static int COMPANY = 4;
    public static double COMPANY_REACH = 8.0;
    /** How long a stay lasts that began by day, in ticks. */
    public static int DAY_STAY = 9600;
    /** How long before dawn the clock strikes, and how much longer than others a guest with a silver card may stay. */
    public static int CLOCK_WARNS = 1200, LATE_CHECKOUT = 1200;
    /** A later morning, bought at the desk: by how many ticks, and how many times a night. And how many bottles of night a stay takes. */
    public static int LATER = 2400, LATER_MOST = 3, POURS = 3;
    /** How long an opened door waits for those who are behind. */
    public static int DOOR_WAITS = 200;
    /** How many rooms a guest has been in lately are not shown to them again while there are others. */
    public static int REMEMBERS = 16;
    /** How many numbers back the cart takes, a third ring of the bell, and a door that lies. */
    public static int CART_BACK = 5, BELL_BACK = 5, LIAR_BACK = 3;
    /** How many numbers back whoever has been put to sleep in the middle of the dream wakes up, and what it takes off the night, in ticks. */
    public static int OVERSLEPT_BACK = 3, OVERSLEPT = 1200;
    /** How long a card is missed before the Porter sends a new one, in ticks of the waking world. */
    public static int NEW_CARD = 24000;

    private static final Set<Item> NOT_HERE = Set.of(net.minecraft.item.Items.ENDER_PEARL, net.minecraft.item.Items.CHORUS_FRUIT, net.minecraft.item.Items.ENDER_EYE);
    private static final TagKey<Item> DENIED = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("hotel_denied"));

    private Hotel() {
    }

    public static boolean is(World world) {
        return world != null && world.getRegistryKey() == WORLD;
    }

    public static ServerWorld world(MinecraftServer server) {
        return server.getWorld(WORLD);
    }

    /** Whether the hotel is open on this server at all. */
    public static boolean enabled(MinecraftServer server) {
        return com.windykindy49.dreamrift.core.Rules.hotel && world(server) != null;
    }

    /** Whether the server has asked for a gentler hotel: no chases in the dark, no voices. */
    public static boolean gentle() {
        return com.windykindy49.dreamrift.core.Rules.hotelGentle;
    }

    public static void init() {
        HotelSounds.init();
        HotelParticles.init();
        HotelBlocks.init();
        HotelEntities.init();
        HotelItems.init();
        HotelEffects.init();
        HotelScreens.init();
        RoomKinds.init();
        RoomPlans.init();
        RoomCommand.init();
        HotelNet.initServer();
        com.windykindy49.dreamrift.hotel.waking.Waking.init();
        com.windykindy49.dreamrift.hotel.own.Own.init();
        com.windykindy49.dreamrift.hotel.wing.Wing.init();

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            Stay.forget();
            Works.forget();
            ENTRIES.clear();
            READY.clear();
            ASKED.clear();
            // what was left standing when the server went down is taken away before anybody comes
            for (int[] box : new ArrayList<>(HotelState.of(server).dirty)) {
                Works.add(new Works.Clear(box));
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            Stay.forget();
            Works.forget();
            ENTRIES.clear();
            READY.clear();
            ASKED.clear();
        });
        ServerTickEvents.END_SERVER_TICK.register(Hotel::tick);
        EntitySleepEvents.START_SLEEPING.register((entity, pos) -> {
            if (entity instanceof ServerPlayerEntity player && enabled(player.getServer()) && SleepManager.headboardNear(player.getWorld(), pos)) {
                prepare(player, pos);
            }
        });
        com.windykindy49.dreamrift.core.Leaving.tell((player, server) -> Unseen.forget(player.getUuid()));
        com.windykindy49.dreamrift.waking.LucidCallback.EVENT.register((player, ticks, signs) -> onLucidMoment(player, ticks));

        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) -> !is(world) || player.isCreative());
        AttackBlockCallback.EVENT.register((player, world, hand, pos, dir) -> {
            if (!is(world) || player.isCreative() || player.isSpectator()) {
                return ActionResult.PASS;
            }
            if (player instanceof ServerPlayerEntity p) {
                strike(p, pos);
            }
            return ActionResult.SUCCESS;
        });
        UseBlockCallback.EVENT.register(Hotel::use);
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            return is(world) && !player.isCreative() && (NOT_HERE.contains(stack.getItem()) || stack.isIn(DENIED)) ? TypedActionResult.fail(stack) : TypedActionResult.pass(stack);
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!is(entity.getWorld())) {
                return true;
            }
            // one company does not hurt one another, and nobody comes to harm behind a curtain
            if (entity instanceof ServerPlayerEntity p) {
                Lodger l = Stay.lodger(p);
                if (l != null && l.crossing != null) {
                    return false;
                }
                if (l == null && com.windykindy49.dreamrift.hotel.waking.Lodging.stays(p) && !source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                    // (nor to whoever is checked in against their will: what they would leave behind in that corridor nobody would ever find)
                    return false;
                }
                return !(source.getAttacker() instanceof ServerPlayerEntity by && by != p);
            }
            return true;
        });
    }

    // ------------------------------------------------------------------------------------------------ the tick

    /** What the hotel has cost the server in each of its last hundred ticks, in nanoseconds. */
    private static final long[] COST = new long[100];

    private static void tick(MinecraftServer server) {
        long from = System.nanoTime();
        work(server);
        COST[server.getTicks() % COST.length] = System.nanoTime() - from;
    }

    /** Milliseconds a tick, on the average of the last hundred. What its people cost who walk about in it is not in this. */
    public static double cost() {
        long all = 0L;
        for (long c : COST) {
            all += c;
        }
        return all / 1.0E6 / COST.length;
    }

    /** What it cost in the tick just gone, in milliseconds. */
    public static double cost(MinecraftServer server) {
        return COST[server.getTicks() % COST.length] / 1.0E6;
    }

    /** How the house does, in a line, for whoever looks after the server. */
    public static Text report() {
        int guests = 0;
        for (Stay s : Stay.all()) {
            guests += s.lodgers.size();
        }
        return Text.translatable("command.dreamrift.hotel.busy", guests, Stay.all().size(), String.format(java.util.Locale.ROOT, "%.2f", cost()));
    }

    private static void work(MinecraftServer server) {
        ServerWorld world = world(server);
        if (world == null) {
            return;
        }
        Works.tick(world, HotelState.of(server));
        Stay.tickAll();
        entries(server);
        asked(server);
        if (server.getTicks() % 40 == 7) {
            // a thing in the pocket opens the chapter about it
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                for (int i = 0; i < p.getInventory().size(); i++) {
                    String entry = HotelItems.TEACH.get(p.getInventory().getStack(i).getItem());
                    if (entry != null) {
                        teach(p, entry);
                    }
                }
            }
        }
        if (server.getTicks() % 100 == 11) {
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                keepCard(p);
            }
        }
    }

    /** How the last night in the hotel ended, as the dream book words it: the bill is written there, and nowhere else. */
    public static void notes(Dreamer d, Map<String, Text> notes) {
        if (!d.memory.contains("hotel") || !HotelGuest.of(d).raw().contains("bill")) {
            return;
        }
        NbtCompound bill = HotelGuest.of(d).raw().getCompound("bill");
        MutableText note = Text.translatable("sonnik.dreamrift.hotel_out.note." + bill.getString("how"));
        if (bill.contains("number")) {
            note.append(" ").append(Text.translatable("sonnik.dreamrift.hotel_out.note.bill", bill.getInt("number"), bill.getInt("kept"), bill.getInt("lost")));
        }
        if (bill.getInt("tips") > 0) {
            note.append(" ").append(Text.translatable("sonnik.dreamrift.hotel_out.note.supper", bill.getInt("tips")));
        }
        if (bill.getBoolean("called")) {
            note.append(" ").append(Text.translatable("sonnik.dreamrift.hotel_out.note.called"));
        }
        notes.put("hotel_out", note);
    }

    /** A guest who has lost the card finds another in the pocket after a day. */
    private static void keepCard(ServerPlayerEntity p) {
        Dreamer d = DreamerState.peek(p.getServer(), p.getUuid());
        if (d == null || !d.memory.contains("hotel") || d.asleep || !enabled(p.getServer())) {
            return;
        }
        HotelGuest g = HotelGuest.of(d);
        if (!g.known()) {
            return;
        }
        long now = p.getServer().getOverworld().getTime();
        if (g.pillowed() || p.getInventory().contains(new ItemStack(HotelItems.CARD)) || p.getEnderChestInventory().containsAny(Set.of(HotelItems.CARD))) {
            g.setCardSeen(now);
        } else if (now - g.cardSeen() > NEW_CARD && p.getInventory().getEmptySlot() >= 0) {
            g.setCardSeen(now);
            p.getInventory().insertStack(new ItemStack(HotelItems.CARD));
            p.playSound(HotelSounds.BELL, SoundCategory.PLAYERS, 0.4F, 1.0F);
            DreamerState.of(p.getServer()).markDirty();
        }
    }

    // ------------------------------------------------------------------------------------------------ checking in

    /** The card is put under the pillow of a bed. The deposit is taken out of the vials the guest carries. */
    static boolean underPillow(ServerPlayerEntity p, BlockPos head, ItemStack card) {
        if (!enabled(p.getServer())) {
            return false;
        }
        HotelGuest g = HotelGuest.of(p);
        // in a false morning everything goes as it does awake, and nothing of it is true: the hotel is not to wait by a bed that is none
        boolean seems = SleepManager.isAsleep(p) && !SleepManager.isDreaming(p);
        if (SleepManager.isAsleep(p) && !seems) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.pillow_asleep"), true);
            return false;
        }
        if (g.pillowed()) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.pillow_taken"), true);
            return false;
        }
        if (!SleepManager.headboardNear(p.getWorld(), head)) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.no_headboard"), true);
            return false;
        }
        int need = Math.max(0, DEPOSIT - g.credit());
        if (!p.isCreative() && inVials(p.getInventory()) < need) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.no_deposit"), true);
            return false;
        }
        int paid = p.isCreative() ? 0 : DEPOSIT;
        if (paid > 0) {
            int left = need;
            for (int i = 0; i < p.getInventory().size() && left > 0; i++) {
                ItemStack s = p.getInventory().getStack(i);
                if (s.getItem() instanceof DreamVialItem) {
                    int take = Math.min(left, DreamVialItem.dreams(s));
                    DreamVialItem.setDreams(s, DreamVialItem.dreams(s) - take);
                    left -= take;
                }
            }
            if (!seems) {
                g.setCredit(g.credit() - (DEPOSIT - need));
            }
        }
        if (!seems) {
            g.setKnown();
            g.setDeposit(paid);
            g.setPillow(p.getWorld().getRegistryKey().getValue().toString(), head);
        }
        card.decrement(1);
        p.getWorld().playSound(null, head, net.minecraft.sound.SoundEvents.BLOCK_WOOL_PLACE, SoundCategory.BLOCKS, 0.7F, 1.2F);
        // what has been paid goes in after the card
        ((net.minecraft.server.world.ServerWorld)p.getWorld()).spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, head.getX() + 0.5, head.getY() + 0.7, head.getZ() + 0.5, 12, 0.25, 0.1, 0.25, 0.0);
        learn(p, "hotel_card");
        return true;
    }

    static int inVials(PlayerInventory inv) {
        int n = 0;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.getItem() instanceof DreamVialItem) {
                n += DreamVialItem.dreams(s);
            }
        }
        return n;
    }

    /** Puts dreams back into the vials that have room for them; what has none is put on the guest's account. */
    static void refund(PlayerInventory inv, HotelGuest g, int dreams) {
        int left = dreams;
        for (int i = 0; i < inv.size() && left > 0; i++) {
            ItemStack s = inv.getStack(i);
            if (s.getItem() instanceof DreamVialItem) {
                int in = Math.min(left, DreamVialItem.capacity(s) - DreamVialItem.dreams(s));
                DreamVialItem.setDreams(s, DreamVialItem.dreams(s) + in);
                left -= in;
            }
        }
        if (left > 0) {
            g.setCredit(g.credit() + left);
        }
    }

    /** The card is taken back from under the pillow, and the deposit with it. */
    private static boolean fromPillow(ServerPlayerEntity p, BlockPos head) {
        Dreamer d = DreamerState.peek(p.getServer(), p.getUuid());
        if (d == null || !d.memory.contains("hotel")) {
            return false;
        }
        HotelGuest g = HotelGuest.of(d);
        BlockPos at = g.pillow(p.getWorld().getRegistryKey().getValue().toString());
        if (at == null || !at.equals(head)) {
            return false;
        }
        g.clearPillow();
        refund(p.getInventory(), g, g.deposit());
        g.setDeposit(0);
        p.getInventory().offerOrDrop(new ItemStack(HotelItems.CARD));
        p.getWorld().playSound(null, head, net.minecraft.sound.SoundEvents.BLOCK_WOOL_BREAK, SoundCategory.BLOCKS, 0.7F, 1.2F);
        DreamerState.of(p.getServer()).markDirty();
        return true;
    }

    /** Whether falling asleep in this bed is checking in: the card lies under its pillow, or companions have paid for this one to come back. */
    public static boolean claims(ServerPlayerEntity p, Dreamer d, ServerWorld from, BlockPos bed) {
        if (!enabled(p.getServer()) || !d.memory.contains("hotel")) {
            return false;
        }
        HotelGuest g = HotelGuest.of(d);
        BlockPos at = g.pillow(from.getRegistryKey().getValue().toString());
        return at != null && at.equals(bed) || g.recalled() != 0 && Stay.byId(g.recalled()) != null;
    }

    private static final Map<UUID, Stay> READY = new HashMap<>();

    /** Somebody has lain down on a card: the lobby is made ready while they fall asleep. */
    private static void prepare(ServerPlayerEntity p, BlockPos bed) {
        Dreamer d = DreamerState.peek(p.getServer(), p.getUuid());
        if (d != null && claims(p, d, p.getServerWorld(), bed)) {
            lobby(p, d, p.getPos());
        }
    }

    /** The lobby somebody is about to come to: that of their company, or one of their own, which is put up from now on and waits for them a while. */
    private static Room lobby(ServerPlayerEntity p, Dreamer d, Vec3d body) {
        Stay s = joins(p, d, body);
        if (s == null) {
            s = READY.get(p.getUuid());
            if (s == null || !Stay.all().contains(s)) {
                s = Stay.open(world(p.getServer()), p.getUuid().getLeastSignificantBits() ^ p.getServer().getOverworld().getTime());
                READY.put(p.getUuid(), s);
            }
            s.idle = 0;
        }
        return s.anchor(0);
    }

    /** The stay somebody comes to now. */
    private static Stay house(ServerPlayerEntity p, Dreamer d) {
        Stay s = lobby(p, d, new Vec3d(d.bodyX, d.bodyY, d.bodyZ)).stay;
        READY.remove(p.getUuid());
        return s;
    }

    /** The company this sleeper belongs to: whose bodies lie near, or who has called them back. */
    private static Stay joins(ServerPlayerEntity p, Dreamer d, Vec3d at) {
        HotelGuest g = HotelGuest.of(d);
        if (g.recalled() != 0) {
            return Stay.byId(g.recalled());
        }
        // (whoever comes by the lone door is asleep already, and their body lies elsewhere)
        String where = d.asleep ? d.bodyWorld : p.getWorld().getRegistryKey().getValue().toString();
        for (Stay s : Stay.all()) {
            if (s.lodgers.isEmpty() || s.lodgers.size() >= COMPANY) {
                continue;
            }
            for (Lodger l : s.lodgers.values()) {
                ServerPlayerEntity o = l.player();
                Dreamer od = o == null ? null : DreamerState.of(o);
                if (od != null && od.bodyWorld.equals(where)
                    && new Vec3d(od.bodyX, od.bodyY, od.bodyZ).squaredDistanceTo(at) <= COMPANY_REACH * COMPANY_REACH) {
                    return s;
                }
            }
        }
        return null;
    }

    /** One who falls asleep on the card comes to the lobby. Called by the falling asleep itself, with the dream inventory already in the pockets. */
    public static DreamWorld.Built enter(MinecraftServer server, ServerPlayerEntity p, Dreamer d) {
        HotelGuest g = HotelGuest.of(d);
        boolean recalled = g.recalled() != 0 && Stay.byId(g.recalled()) != null;
        Stay s = house(p, d);
        g.setRecalled(0);
        if (g.pillowed()) {
            g.clearPillow();
            g.raw().putBoolean("cardIn", true);
        }
        int landing = recalled ? s.highest() : 0;
        return new DreamWorld.Built(admit(p, g, s, landing), false, 0, 0, 0);
    }

    private static Vec3d admit(ServerPlayerEntity p, HotelGuest g, Stay s, int landing) {
        s.admit(p, landing);
        g.setStay(s.id);
        com.windykindy49.dreamrift.hotel.wing.GuestBook.begins(g);
        g.raw().remove("left");
        HotelState.Line line = HotelState.of(p.getServer()).line(p.getUuid());
        line.name = p.getGameProfile().getName();
        line.nights++;
        Room.Place at = s.anchor(landing).spot("arrive");
        return at == null ? Vec3d.ofBottomCenter(s.anchor(landing).entrance()) : at.floor();
    }

    /** They stand in the lobby now: they are turned the right way, and the place greets them. */
    public static void arrived(ServerPlayerEntity p) {
        Lodger l = Stay.lodger(p);
        if (l == null) {
            return;
        }
        Room.Place at = l.stay.anchor(l.number).spot("arrive");
        if (at != null) {
            Folds.to(p, at.floor(), at.facing().asRotation());
        }
        l.was = p.getPos();
        l.put = 0;
        learn(p, "hotel_lobby");
        grant(p, "root");
    }

    // ------------------------------------------------------------------------------------------------ the lone door

    /** A lone door that stands in somebody's own dream: where, and when it was knocked on last. */
    private static final Map<UUID, BlockPos> ENTRIES = new HashMap<>();

    /** Whether the door with the number 1 is to stand in this dreamer's dream: after the first walk on the common plane, until they have been inside. */
    public static boolean doorStands(MinecraftServer server, Dreamer d) {
        return enabled(server) && d.rank >= Dreamer.RANK_WALKER && !HotelGuest.of(d).known();
    }

    /** Hangs the lone door somewhere the dreamer can walk to, a little way off from where they come to themselves. Returns where, or null. */
    public static BlockPos furnish(ServerWorld world, ServerPlayerEntity p, Dreamer d, List<BlockPos> room, List<BlockPos> all, BlockPos o) {
        ENTRIES.remove(p.getUuid());
        if (d.rank < Dreamer.RANK_WALKER || !doorStands(p.getServer(), d) || room.isEmpty()) {
            return null;
        }
        Set<BlockPos> walked = PlayerDreams.reach(world, room, o);
        BlockPos start = room.get(0), best = null;
        Direction way = Direction.SOUTH;
        double score = Double.MAX_VALUE;
        for (BlockPos b : walked) {
            double dist = Math.sqrt(b.getSquaredDistance(start));
            if (dist < 4.0 || dist > 26.0 || !world.getBlockState(b.down()).isSideSolidFullSquare(world, b.down(), Direction.UP)) {
                continue;
            }
            // (where there is a carpet it is set in the carpet)
            boolean free = Ground.bare(world, b);
            for (int y = 1; y < 3; y++) {
                free &= world.getBlockState(b.up(y)).isAir();
            }
            if (!free) {
                continue;
            }
            for (Direction f : Direction.Type.HORIZONTAL) {
                // one comes up to its face over free ground
                BlockPos before = b.offset(f.getOpposite());
                if (!walked.contains(before) || !Ground.bare(world, before) || !world.getBlockState(before.up()).isAir()) {
                    continue;
                }
                double towards = (start.getX() - b.getX()) * -f.getOffsetX() + (start.getZ() - b.getZ()) * -f.getOffsetZ();
                double sc = Math.abs(dist - 8.0) - (towards > 0 ? 2.0 : 0.0);
                if (sc < score) {
                    score = sc;
                    best = b;
                    way = f;
                }
            }
        }
        if (best == null) {
            return null;
        }
        BlockState st = HotelBlocks.DOOR_MAHOGANY.getDefaultState().with(DoorBlock.FACING, way);
        world.setBlockState(best, st.with(DoorBlock.HALF, DoubleBlockHalf.LOWER), Works.FLAGS);
        world.setBlockState(best.up(), st.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), Works.FLAGS);
        if (world.getBlockEntity(best) instanceof HotelDoorBlock.Entity e) {
            e.set("1", HotelDoorBlock.ENTRY, true, false);
        }
        ENTRIES.put(p.getUuid(), best.toImmutable());
        return best;
    }

    /** Where the lone door stands tonight in this player's dream, or null. */
    public static BlockPos entry(UUID who) {
        return ENTRIES.get(who);
    }

    private static void entries(MinecraftServer server) {
        if (ENTRIES.isEmpty() || server.getTicks() % 20 != 7) {
            return;
        }
        ServerWorld dreams = DreamWorld.world(server);
        for (Map.Entry<UUID, BlockPos> e : new ArrayList<>(ENTRIES.entrySet())) {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(e.getKey());
            BlockPos at = e.getValue();
            if (p == null || !SleepManager.isAsleep(p) || !(dreams.getBlockState(at).getBlock() instanceof HotelDoorBlock)) {
                ENTRIES.remove(e.getKey());
                continue;
            }
            if (!DreamWorld.isDreamWorld(p.getWorld()) || !p.getBlockPos().isWithinDistance(at, 30.0)) {
                continue;
            }
            Dreamer d = DreamerState.of(p);
            HotelGuest g = HotelGuest.of(d);
            if (!g.open() && p.getBlockPos().isWithinDistance(at, 14.0)) {
                g.setOpen();
                learn(p, "hotel_door");
            }
            if (dreams.getBlockState(at).get(DoorBlock.OPEN)) {
                if (p.getBlockPos().isWithinDistance(at, 14.0)) {
                    // (it stands open, and what is behind it stays there while anybody is near)
                    lobby(p);
                }
            } else if (server.getTicks() / 20 % 9 == Math.floorMod(at.hashCode(), 9)) {
                dreams.playSound(null, at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5, HotelSounds.KNOCKS, SoundCategory.BLOCKS, 1.4F, 0.95F);
                dreams.addSyncedBlockEvent(at, dreams.getBlockState(at).getBlock(), HotelDoorBlock.SHAKE, 2);
            }
        }
    }

    /** Who has laid a hand on the lone door, where it stands, and for how long they have been waiting for it to give way. */
    private static final Map<UUID, Asked> ASKED = new HashMap<>();

    private static final class Asked {
        final BlockPos door;
        int waited;

        Asked(BlockPos door) {
            this.door = door;
        }
    }

    /** A hand is laid on the lone door. A key is turned on its other side, and it gives way as soon as there is something behind it. */
    public static void touchEntry(ServerPlayerEntity p, BlockPos pos, HotelDoorBlock.Entity door) {
        ServerWorld w = p.getServerWorld();
        learn(p, "hotel_door");
        if (w.getBlockState(pos).get(DoorBlock.OPEN)) {
            swing(w, pos, false);
        } else if (enabled(p.getServer()) && !lobby(p).ready()) {
            if (ASKED.putIfAbsent(p.getUuid(), new Asked(pos.toImmutable())) == null) {
                w.playSound(null, pos, HotelSounds.KEY_TURNS, SoundCategory.BLOCKS, 0.9F, 0.9F);
                w.addSyncedBlockEvent(pos, w.getBlockState(pos).getBlock(), HotelDoorBlock.SHAKE, 1);
            }
        } else {
            swing(w, pos, true);
        }
    }

    private static Room lobby(ServerPlayerEntity p) {
        Dreamer d = DreamerState.of(p);
        return lobby(p, d, new Vec3d(d.bodyX, d.bodyY, d.bodyZ));
    }

    private static void swing(ServerWorld w, BlockPos pos, boolean open) {
        for (BlockPos b : new BlockPos[]{pos, pos.up()}) {
            BlockState st = w.getBlockState(b);
            if (st.getBlock() instanceof HotelDoorBlock) {
                w.setBlockState(b, st.with(DoorBlock.OPEN, open), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
        w.playSound(null, pos, open ? HotelSounds.DOOR_OPENS : HotelSounds.DOOR_CLOSES, SoundCategory.BLOCKS, 0.9F, 1.0F);
    }

    private static void asked(MinecraftServer server) {
        if (ASKED.isEmpty()) {
            return;
        }
        for (Map.Entry<UUID, Asked> e : new ArrayList<>(ASKED.entrySet())) {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(e.getKey());
            Asked a = e.getValue();
            if (p == null || !DreamWorld.isDreamWorld(p.getWorld()) || !(p.getWorld().getBlockState(a.door).getBlock() instanceof HotelDoorBlock) || p.getWorld().getBlockState(a.door).get(DoorBlock.OPEN)) {
                ASKED.remove(e.getKey());
            } else if (lobby(p).ready() || ++a.waited > Stay.WAITS) {
                ASKED.remove(e.getKey());
                swing(p.getServerWorld(), a.door, true);
            }
        }
    }

    /** Somebody has gone through the lone door: behind it is the lobby. */
    public static void throughEntry(ServerPlayerEntity p, BlockPos pos) {
        if (!enabled(p.getServer()) || p.isDisconnected() || !SleepManager.isDreaming(p) || !DreamWorld.isDreamWorld(p.getWorld()) || Stay.of(p.getUuid()) != null) {
            return;
        }
        Dreamer d = DreamerState.of(p);
        // those who are in this dream by its dreamer's leave cannot stay in it without them
        if (d.hostType.isEmpty() && d.guestOf == null) {
            for (ServerPlayerEntity o : new ArrayList<>(p.getServer().getPlayerManager().getPlayerList())) {
                if (o != p && p.getUuid().equals(DreamerState.of(o).guestOf) && SleepManager.isAsleep(o)) {
                    PlayerDreams.expel(o);
                }
            }
        }
        Stay s = house(p, d);
        HotelGuest g = HotelGuest.of(d);
        g.setOpen();
        ENTRIES.remove(p.getUuid());
        com.windykindy49.dreamrift.core.Nightmares.end(p, d);
        Vec3d at = admit(p, g, s, 0);
        d.guestOf = null;
        d.guestPlot = -1;
        d.hostType = HOST;
        d.stormy = false;
        SleepManager.move(p, world(p.getServer()), at.x, at.y, at.z, 180.0F, 0.0F);
        Net.storm(p, false);
        arrived(p);
    }

    /** The same from the common plane, by the door that turns in a river there. Returns whether they are in the hall now. */
    public static boolean throughPlane(ServerPlayerEntity p) {
        if (!enabled(p.getServer()) || p.isDisconnected() || !SleepManager.isDreaming(p) || !com.windykindy49.dreamrift.plane.Plane.is(p.getWorld()) || Stay.of(p.getUuid()) != null) {
            return false;
        }
        Dreamer d = DreamerState.of(p);
        Stay s = house(p, d);
        com.windykindy49.dreamrift.core.Nightmares.end(p, d);
        Vec3d at = admit(p, HotelGuest.of(d), s, 0);
        d.guestOf = null;
        d.guestPlot = -1;
        d.hostType = HOST;
        d.stormy = false;
        d.onPlane = false;
        d.viaPlane = false;
        p.stopRiding();
        SleepManager.move(p, world(p.getServer()), at.x, at.y, at.z, 180.0F, 0.0F);
        p.fallDistance = 0.0F;
        Net.storm(p, false);
        arrived(p);
        return true;
    }

    /** The landing a door of the staff leads to: the highest this guest has been to. It is made ready from now on, and waits a while. */
    public static Room service(ServerPlayerEntity p) {
        Dreamer d = DreamerState.of(p);
        Stay s = lobby(p, d, new Vec3d(d.bodyX, d.bodyY, d.bodyZ)).stay;
        return s.anchor(HotelGuest.of(d).landing());
    }

    /** Somebody has gone through a door of the staff, out of whatever dream they were in. What they have gathered there stays with them: they have not woken. */
    public static boolean throughService(ServerPlayerEntity p) {
        if (!enabled(p.getServer()) || p.isDisconnected() || !SleepManager.isDreaming(p) || is(p.getWorld()) || Stay.of(p.getUuid()) != null) {
            return false;
        }
        Dreamer d = DreamerState.of(p);
        // those who are in this dream by its dreamer's leave cannot stay in it without them
        if (d.hostType.isEmpty() && d.guestOf == null) {
            for (ServerPlayerEntity o : new ArrayList<>(p.getServer().getPlayerManager().getPlayerList())) {
                if (o != p && p.getUuid().equals(DreamerState.of(o).guestOf) && SleepManager.isAsleep(o)) {
                    PlayerDreams.expel(o);
                }
            }
        }
        Stay s = house(p, d);
        HotelGuest g = HotelGuest.of(d);
        ENTRIES.remove(p.getUuid());
        // each of the other places is left as one leaves it by waking
        com.windykindy49.dreamrift.bed.Rooms.beforeWake(p, d, SleepManager.Wake.SELF);
        com.windykindy49.dreamrift.hotel.own.Own.beforeWake(p, d);
        com.windykindy49.dreamrift.deep.Deep.onWake(p, SleepManager.Wake.SELF);
        com.windykindy49.dreamrift.plane.Plane.onWake(p, d);
        com.windykindy49.dreamrift.core.Nightmares.end(p, d);
        // (whose candle has been taken has no other, whichever way one goes out with it)
        com.windykindy49.dreamrift.core.Crypt.onWake(p, d);
        Vec3d at = admit(p, g, s, g.landing());
        d.guestOf = null;
        d.guestPlot = -1;
        d.intruder = false;
        d.candle = null;
        d.hostUuid = null;
        d.hostType = HOST;
        d.stormy = false;
        d.deep = false;
        p.stopRiding();
        SleepManager.move(p, world(p.getServer()), at.x, at.y, at.z, 180.0F, 0.0F);
        p.fallDistance = 0.0F;
        Net.storm(p, false);
        arrived(p);
        return true;
    }

    // ------------------------------------------------------------------------------------------------ checking out

    /** A guest pays the bill and wakes with everything. */
    public static void checkOut(ServerPlayerEntity p) {
        Lodger l = Stay.lodger(p);
        if (l != null) {
            l.leaving = true;
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        }
    }

    /** The key for waking is pressed in the hotel. In the lobby and on a landing that is a check-out; in a room it has to be meant: it costs the night's finds. */
    public static void tryWake(ServerPlayerEntity p) {
        Lodger l = Stay.lodger(p);
        if (l == null) {
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            return;
        }
        if (settled(l)) {
            checkOut(p);
            return;
        }
        if (l.wakeAsked > 0 && l.stay.ticks - l.wakeAsked < 80) {
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        } else {
            l.wakeAsked = l.stay.ticks;
            p.sendMessage(Text.translatable("message.dreamrift.hotel.wake_here"), true);
        }
    }

    /** Whether they stand in the lobby or on a landing. The hundredth number is one, but not for those who fight its master: the way to the desk is shut to them, and to wake is to run away. */
    private static boolean settled(Lodger l) {
        return l != null && l.room != null && l.room.lane == null && !(l.room.kind instanceof com.windykindy49.dreamrift.hotel.room.Ballroom b && b.fights(l));
    }

    /** A guest wakes, but not into the waking world: into a false morning. The stay is over all the same, and the bill is made out now and not when they wake in earnest. */
    public static void left(ServerPlayerEntity p, Dreamer d, SleepManager.Wake reason) {
        if (is(p.getWorld())) {
            onWake(p, d, reason);
            HotelGuest.of(d).raw().putBoolean("left", true);
        }
    }

    /** Called from the waking itself, while the dream inventory is still in the pockets: settles the bill. */
    public static void onWake(ServerPlayerEntity p, Dreamer d, SleepManager.Wake reason) {
        ENTRIES.remove(p.getUuid());
        if (!HOST.equals(d.hostType)) {
            // what a bellhop has brought into another dream is its owner's, and goes home with them from there
            for (ItemStack stack : Found.brought(p.getInventory())) {
                d.pending.add(stack.writeNbt(new NbtCompound()));
            }
            return;
        }
        HotelGuest g = HotelGuest.of(d);
        if (g.raw().getBoolean("left")) {
            g.raw().remove("left");
            return;
        }
        Stay s = Stay.of(p.getUuid());
        Lodger l = s == null ? null : s.lodgers.get(p.getUuid());
        Found.Outcome o = l != null && l.leaving ? Found.Outcome.CHECKED_OUT : switch (reason) {
            case SELF -> settled(l) ? Found.Outcome.CHECKED_OUT : Found.Outcome.EVICTED;
            case HOURGLASS, TIMEOUT, LEFT, ENDED -> Found.Outcome.DAWN;
            default -> Found.Outcome.EVICTED;
        };
        if (l != null && o != Found.Outcome.EVICTED) {
            com.windykindy49.dreamrift.hotel.entity.BellhopEntity.handIn(l);
        }
        Found.Bill bill = Found.settle(p.getInventory(), s != null ? s.id : g.stay(), o);
        for (ItemStack stack : bill.home()) {
            d.pending.add(stack.writeNbt(new NbtCompound()));
        }
        g.addTips(bill.tips());
        int uneaten = l == null ? 0 : RoomService.settle(l, g);
        for (ItemStack stack : g.forBed()) {
            if (!stack.isEmpty()) {
                d.pending.add(Found.clean(stack.copy()).writeNbt(new NbtCompound()));
            }
        }
        g.setForBed(List.of());
        if (g.raw().getBoolean("cardIn")) {
            g.raw().remove("cardIn");
            d.pending.add(new ItemStack(HotelItems.CARD).writeNbt(new NbtCompound()));
        }
        boolean forfeit = o == Found.Outcome.EVICTED && g.deposit() > 0;
        if (o != Found.Outcome.EVICTED) {
            refund(p.getInventory(), g, g.deposit());
        }
        g.setDeposit(0);
        g.setStay(0);
        g.setCardSeen(p.getServer().getOverworld().getTime());
        HotelNet.tremble(p, 0);
        p.removeStatusEffect(HotelEffects.TREMBLE);
        learn(p, "hotel_out");
        if (o == Found.Outcome.CHECKED_OUT) {
            grant(p, "checked_out");
        }
        // (what was said over the hotbar last was said in the hotel, and is not to hang before one's own bedroom)
        p.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.OverlayMessageS2CPacket(Text.empty()));
        // how it ended is heard: the bell of the desk, the hour, or a door that is shut behind one
        p.playSound(o == Found.Outcome.CHECKED_OUT ? HotelSounds.BELL : o == Found.Outcome.DAWN ? HotelSounds.CLOCK_STRIKES : HotelSounds.DOOR_CLOSES, SoundCategory.PLAYERS, 0.8F, o == Found.Outcome.EVICTED ? 0.8F : 1.0F);
        NbtCompound written = new NbtCompound();
        written.putString("how", switch (o) {
            case CHECKED_OUT -> "checked_out";
            case DAWN -> "dawn";
            default -> forfeit ? "evicted_deposit" : "evicted";
        });
        int number = l == null ? g.landing() : l.number;
        if (number > 0 || bill.kept() + bill.lost() > 0) {
            written.putInt("number", number);
            written.putInt("kept", bill.kept());
            written.putInt("lost", bill.lost());
        }
        written.putInt("tips", uneaten);
        g.raw().put("bill", written);
        Sonnik.call(p, "hotel_out");
        if (s != null) {
            if (o == Found.Outcome.EVICTED && s.lodgers.size() > 1) {
                s.evicted.add(p.getUuid());
            }
            s.leave(p.getUuid());
        }
    }

    /** Companions have paid for one who was evicted: the hotel rings, and any bed by a headboard leads back to them till dawn. */
    static void callBack(ServerPlayerEntity p, Stay s) {
        HotelGuest.of(p).setRecalled(s.id);
        p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        p.playSound(HotelSounds.PHONE_RINGS, SoundCategory.PLAYERS, 0.9F, 1.0F);
        HotelGuest.of(p).raw().getCompound("bill").putBoolean("called", true);
        Sonnik.call(p, "hotel_out");
    }

    // ------------------------------------------------------------------------------------------------ progress

    /** The chapters about the floors above the twentieth number, each opened by the first door of its floor. */
    private static final String[] FLOORS = {"hotel_linen", "hotel_flood", "hotel_upside", "hotel_garden", "hotel_night", "hotel_luggage", "hotel_yesterday", "hotel_yours"};

    static void reached(ServerPlayerEntity p, int number) {
        learn(p, "hotel_numbers");
        if (number > 20 && (number - 21) / 10 < FLOORS.length) {
            learn(p, FLOORS[(number - 21) / 10]);
        }
        if (number == 1 || number == 12 || number == 14 || number == 20) {
            grant(p, "number_" + number);
        }
        com.windykindy49.dreamrift.hotel.wing.Wing.reached(p, number);
    }

    static void landed(ServerPlayerEntity p, int landing, boolean news) {
        p.playSound(HotelSounds.LIFT_DING, SoundCategory.AMBIENT, 0.6F, 1.0F);
        learn(p, "hotel_landing");
        grant(p, "landing_" + landing);
    }

    private static void teach(ServerPlayerEntity p, String entry) {
        Dreamer d = DreamerState.peek(p.getServer(), p.getUuid());
        if (d == null || !Sonnik.knows(d, entry)) {
            learn(p, entry);
        }
    }

    /** A chapter about the hotel is learnt. There are none before its door has stood in one's dream. */
    public static void learn(ServerPlayerEntity p, String entry) {
        HotelGuest.of(p).setOpen();
        Sonnik.learn(p, entry);
    }

    /** One of the hotel's own deeds is done. */
    public static void grant(ServerPlayerEntity p, String deed) {
        if (!deed.equals("root")) {
            Deeds.grant(p, "hotel/root");
        }
        Deeds.grant(p, "hotel/" + deed);
    }

    /** Somebody has come to themselves in the middle of the dream: for so long nothing of the hotel moves about their company, and a door that lies loses its number for good. */
    public static void onLucidMoment(ServerPlayerEntity p, int ticks) {
        Lodger l = Stay.lodger(p);
        if (l == null) {
            return;
        }
        l.stay.lucidUntil = p.getServer().getOverworld().getTime() + ticks;
        for (Room r : l.stay.standing()) {
            for (RoomDoor d : r.doors) {
                if (d.role == RoomDoor.Role.LIAR && d.hangs()) {
                    d.number = "";
                    d.show();
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ hands

    /** Things that answer to a touch. Looking at anything else, one can eat, drink and draw a bow. */
    static boolean answers(BlockState st) {
        Block b = st.getBlock();
        return b instanceof HotelDoorBlock || b instanceof Furniture.Holder || b instanceof Furniture.Wardrobe || b instanceof Furniture.Seat || b instanceof Furniture.Curtain
            || b instanceof com.windykindy49.dreamrift.hotel.block.HotelLamp && !(b instanceof Fittings.Chandelier || b instanceof Fittings.Hearth || b instanceof Fittings.DoorLamp)
            || b instanceof Fittings.DeskBell || b instanceof Fittings.Piano || b instanceof Fittings.TeaSet || b instanceof Fittings.GuestBook || b instanceof Fittings.Booklets
            || b == HotelBlocks.DOLLHOUSE || b == HotelBlocks.PHONE || b == HotelBlocks.LIFT_PANEL || b == HotelBlocks.BED || b == HotelBlocks.KEY_RACK || b == HotelBlocks.BATH || b == HotelBlocks.CLOCK || b == HotelBlocks.BUD
            || b instanceof com.windykindy49.dreamrift.hotel.block.Late.Cord || b instanceof com.windykindy49.dreamrift.hotel.block.Late.Note || b instanceof com.windykindy49.dreamrift.hotel.block.Late.GrandClock
            || b instanceof com.windykindy49.dreamrift.hotel.block.Late.Latch || b instanceof com.windykindy49.dreamrift.hotel.block.Late.SmallDoor || b == com.windykindy49.dreamrift.hotel.wing.WingThings.GIFT
            || Stash.holds(st);
    }

    private static ActionResult use(PlayerEntity player, World world, Hand hand, BlockHitResult hit) {
        if (!is(world)) {
            return pillow(player, world, hand, hit);
        }
        if (player.isSpectator() || player.isCreative() && player.isSneaking()) {
            return ActionResult.PASS;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState st = world.getBlockState(pos);
        ItemStack held = player.getStackInHand(hand);
        if (world.isClient()) {
            boolean usable = !held.isEmpty() && !(held.getItem() instanceof BlockItem);
            return hand == Hand.MAIN_HAND && (answers(st) || !usable) ? ActionResult.SUCCESS : usable ? ActionResult.PASS : ActionResult.FAIL;
        }
        ServerPlayerEntity p = (ServerPlayerEntity)player;
        if (hand == Hand.MAIN_HAND && com.windykindy49.dreamrift.hotel.waking.Lodging.stays(p)) {
            com.windykindy49.dreamrift.hotel.waking.Lodging.touch(p, pos);
            return ActionResult.SUCCESS;
        }
        Lodger l = Stay.lodger(p);
        if (l != null && l.heldBy != null) {
            return ActionResult.FAIL;
        }
        if (hand == Hand.MAIN_HAND && l != null) {
            Room r = l.stay.roomAt(pos.toCenterPos());
            RoomDoor d = r == null ? null : r.doorAt(pos);
            if (d == null) {
                d = l.stay.passed(l, pos);
            }
            if (d != null) {
                if (held.isOf(HotelItems.SIGN) && !d.open && !d.room.closed()) {
                    return held.useOnBlock(new net.minecraft.item.ItemUsageContext(p, hand, hit)).isAccepted() ? ActionResult.SUCCESS : ActionResult.FAIL;
                }
                l.stay.touch(l, d);
                return ActionResult.SUCCESS;
            }
            if (r != null) {
                if (com.windykindy49.dreamrift.hotel.wing.Wing.used(l, r, pos, st) || com.windykindy49.dreamrift.hotel.room.Fears.used(l, r, pos, st) || com.windykindy49.dreamrift.hotel.room.Yours.used(l, r, pos) || r.kind.used(l, pos, st, hit, hand)) {
                    return ActionResult.SUCCESS;
                }
                BlockPos base = Stash.base(st, pos);
                Stash stash = r.stashes.get(base);
                if (stash != null) {
                    // crouching one means to hide in a wardrobe at once, and not to look what is in it first
                    boolean hides = st.getBlock() instanceof Furniture.Wardrobe && p.isSneaking() && held.isEmpty();
                    if (hides || !stash.open(p) && st.getBlock() instanceof Furniture.Wardrobe) {
                        Furniture.Wardrobe.hide(p, world, base);
                    }
                    return ActionResult.SUCCESS;
                }
            }
        }
        if (hand == Hand.MAIN_HAND && answers(st) && st.onUse(world, p, hand, hit).isAccepted()) {
            return ActionResult.SUCCESS;
        }
        return p.isCreative() ? ActionResult.PASS : ActionResult.FAIL;
    }

    /** In the waking world: the card is put under the pillow, and felt for there with an empty hand; a sign is hung on a door, and a hairpin put into a lock. */
    private static ActionResult pillow(PlayerEntity player, World world, Hand hand, BlockHitResult hit) {
        ItemStack held = player.getStackInHand(hand);
        if (!player.isSpectator() && meant(held, world, hit.getBlockPos()) && !player.getItemCooldownManager().isCoolingDown(held.getItem())) {
            // with the card in hand nobody means to lie down, nor to open the door with a sign in it: the thing goes first
            return world.isClient() ? ActionResult.SUCCESS : held.useOnBlock(new net.minecraft.item.ItemUsageContext(player, hand, hit)).isAccepted() ? ActionResult.SUCCESS : ActionResult.FAIL;
        }
        if (world.isClient() || hand != Hand.MAIN_HAND || !player.isSneaking() || !player.getMainHandStack().isEmpty() || !(player instanceof ServerPlayerEntity p)) {
            return ActionResult.PASS;
        }
        BlockState st = world.getBlockState(hit.getBlockPos());
        if (!(st.getBlock() instanceof BedBlock)) {
            return ActionResult.PASS;
        }
        BlockPos head = st.get(BedBlock.PART) == BedPart.HEAD ? hit.getBlockPos() : hit.getBlockPos().offset(st.get(BedBlock.FACING));
        return fromPillow(p, head) ? ActionResult.SUCCESS : ActionResult.PASS;
    }

    /** Whether a thing of the hotel is held to something it is meant for, that would otherwise answer to the hand itself: a bed, a door, a lock. */
    private static boolean meant(ItemStack held, World world, BlockPos pos) {
        Block b = world.getBlockState(pos).getBlock();
        if (held.isOf(HotelItems.CARD)) {
            return b instanceof BedBlock;
        }
        if (held.isOf(HotelItems.SIGN)) {
            // (a door with a sign on it opens as any other)
            return b instanceof DoorBlock && com.windykindy49.dreamrift.hotel.entity.HotelSignEntity.on(world, HotelDoorBlock.lower(world.getBlockState(pos), pos)) == null;
        }
        // (whether there is a lock on a chest is known to the server alone: there an open one is simply opened)
        return held.isOf(HotelItems.HAIRPIN) && world.getBlockEntity(pos) instanceof net.minecraft.block.entity.LockableContainerBlockEntity c
            && (world.isClient() || com.windykindy49.dreamrift.hotel.waking.Locks.locked(c));
    }

    private static final Map<BlockPos, int[]> STRUCK = new HashMap<>();

    /** The walls of the hotel do not break. Its wallpaper tears: three blows, and a strip hangs loose. */
    private static void strike(ServerPlayerEntity p, BlockPos pos) {
        Lodger l = Stay.lodger(p);
        BlockState st = p.getWorld().getBlockState(pos);
        if (l == null || l.lastBlow > l.stay.ticks - 5) {
            return;
        }
        l.lastBlow = l.stay.ticks;
        if (l.room != null && (com.windykindy49.dreamrift.hotel.room.Yours.used(l, l.room, pos) || l.room.kind.struck(l, pos, st))) {
            return;
        }
        if (st.isFullCube(p.getWorld(), pos) && com.windykindy49.dreamrift.hotel.entity.NeighbourEntity.heard(l, pos)) {
            return;
        }
        com.windykindy49.dreamrift.hotel.entity.OversleeperEntity.disturb(p.getWorld(), pos.toCenterPos(), 16.0F);
        if (st.getBlock() instanceof Fittings.Wallpaper && !st.get(Fittings.Wallpaper.TORN)) {
            int[] n = STRUCK.computeIfAbsent(pos.toImmutable(), k -> new int[2]);
            n[0] = l.stay.ticks - n[1] > 100 ? 1 : n[0] + 1;
            n[1] = l.stay.ticks;
            boolean cut = p.getMainHandStack().isOf(net.minecraft.item.Items.SHEARS) || p.getMainHandStack().getItem() instanceof net.minecraft.item.SwordItem;
            if (n[0] >= (cut ? 1 : 3)) {
                STRUCK.remove(pos);
                tear(p.getServerWorld(), pos);
            } else {
                p.getWorld().playSound(null, pos, HotelSounds.PAPER_TEARS, SoundCategory.BLOCKS, 0.4F, 1.4F);
            }
        }
        if (STRUCK.size() > 200) {
            STRUCK.clear();
        }
    }

    public static void tear(ServerWorld world, BlockPos pos) {
        BlockState st = world.getBlockState(pos);
        if (st.getBlock() instanceof Fittings.Wallpaper && !st.get(Fittings.Wallpaper.TORN)) {
            world.setBlockState(pos, st.with(Fittings.Wallpaper.TORN, true), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            world.playSound(null, pos, HotelSounds.PAPER_TEARS, SoundCategory.BLOCKS, 1.0F, 1.0F);
            world.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(net.minecraft.particle.ParticleTypes.BLOCK, st), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 14, 0.5, 0.4, 0.5, 0.02);
        }
    }

    /** Whether this block is one the hotel is built of. */
    static boolean own(Block b) {
        return Registries.BLOCK.getId(b).getNamespace().equals(Dreamrift.ID);
    }
}
