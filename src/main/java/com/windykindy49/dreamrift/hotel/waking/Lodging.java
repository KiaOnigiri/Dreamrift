package com.windykindy49.dreamrift.hotel.waking;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.hotel.Decor;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomPlan;
import com.windykindy49.dreamrift.hotel.RoomPlans;
import com.windykindy49.dreamrift.hotel.Works;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import com.windykindy49.dreamrift.hotel.entity.HotelStaff;
import com.windykindy49.dreamrift.hotel.entity.ManagerEntity;
import com.windykindy49.dreamrift.hotel.entity.ServiceDoorEntity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.Merchant;
import net.minecraft.world.PersistentState;

/**
 * The key to another's number. Whoever is struck with it is checked in for thirteen seconds: a door shuts behind them, and when it opens again they are where they were, and none too well. A great one is
 * not to be kept for longer than three. A player finds themselves in a corridor with thirteen doors, and the one with the number on the key leads out sooner. Nothing and nobody is ever lost by it: who
 * is checked in is written down, and comes back also after the world has been shut.
 */
public final class Lodging {
    /** For how long, a great one, and from how much life on somebody is one of those; how long the key has to rest, in ticks. */
    public static int STAYS = 260, GREAT = 60, RESTS = 100;
    public static float GREAT_LIFE = 150.0F;
    /** For how long whoever comes back is weak. */
    public static int WEAK = 200;
    /** Whether it works on players at all. */
    public static boolean PLAYERS = true;
    private static final String TAG = "dreamrift.lodged";
    private static final int CELLS = 16, FAR = -8000;

    /** Somebody who is checked in: a creature as it was written down, or a player who stands in a corridor. */
    private static final class Guest {
        String world = "";
        double x, y, z;
        float yaw;
        long until;
        NbtCompound creature;
        UUID player;
        String number = "";
        int cell = -1;

        NbtCompound write() {
            NbtCompound n = new NbtCompound();
            n.putString("World", this.world);
            n.putDouble("X", this.x);
            n.putDouble("Y", this.y);
            n.putDouble("Z", this.z);
            n.putFloat("Yaw", this.yaw);
            n.putLong("Until", this.until);
            n.putString("Number", this.number);
            if (this.creature != null) {
                n.put("Creature", this.creature);
            }
            if (this.player != null) {
                n.putUuid("Player", this.player);
            }
            return n;
        }

        static Guest read(NbtCompound n) {
            Guest g = new Guest();
            g.world = n.getString("World");
            g.x = n.getDouble("X");
            g.y = n.getDouble("Y");
            g.z = n.getDouble("Z");
            g.yaw = n.getFloat("Yaw");
            g.until = n.getLong("Until");
            g.number = n.getString("Number");
            g.creature = n.contains("Creature") ? n.getCompound("Creature") : null;
            g.player = n.containsUuid("Player") ? n.getUuid("Player") : null;
            return g;
        }
    }

    public static final class Register extends PersistentState {
        private final List<Guest> guests = new ArrayList<>();

        static Register of(MinecraftServer server) {
            return server.getOverworld().getPersistentStateManager().getOrCreate(Register::read, Register::new, "dreamrift_hotel_lodging");
        }

        @Override
        public NbtCompound writeNbt(NbtCompound n) {
            NbtList list = new NbtList();
            this.guests.forEach(g -> list.add(g.write()));
            n.put("Guests", list);
            return n;
        }

        private static Register read(NbtCompound n) {
            Register r = new Register();
            for (NbtElement e : n.getList("Guests", NbtElement.COMPOUND_TYPE)) {
                r.guests.add(Guest.read((NbtCompound)e));
            }
            return r;
        }
    }

    /** Great ones, and those who are led by somebody, are not taken away, only out of sight: till when, and how they were before. */
    private static final Map<LivingEntity, long[]> HIDDEN = new HashMap<>();

    private Lodging() {
    }

    /** A key with some number on it, from 1 to 13. */
    public static ItemStack key(Random random) {
        ItemStack s = new ItemStack(HotelItems.STRANGE_KEY);
        s.getOrCreateNbt().putString("Number", Integer.toString(1 + random.nextInt(13)));
        return s;
    }

    static void init() {
        // (if the world went down while a great one was out of sight)
        ServerEntityEvents.ENTITY_LOAD.register((e, world) -> {
            if (e instanceof LivingEntity l && e.getCommandTags().contains(TAG) && !HIDDEN.containsKey(l)) {
                show(l, new long[]{0L, 0L, 0L, 0L});
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> {
            ServerPlayerEntity p = handler.player;
            for (Guest g : new ArrayList<>(Register.of(server).guests)) {
                if (p.getUuid().equals(g.player) && !p.isDisconnected()) {
                    back(server, p, g, false);
                }
            }
        }));
    }

    static void clear() {
        HIDDEN.clear();
    }

    /** Whether they stand in such a corridor yet. There are other ways out of it than its door: whoever was asleep there wakes in their bed, or somebody has sent for them. */
    private static boolean in(ServerPlayerEntity p) {
        return Hotel.is(p.getWorld()) && p.getZ() < FAR + 200;
    }

    /** Whether somebody stands in a corridor of the hotel now, awake and against their will. */
    public static boolean stays(ServerPlayerEntity p) {
        return guest(p) != null;
    }

    private static Guest guest(ServerPlayerEntity p) {
        for (Guest g : Register.of(p.getServer()).guests) {
            if (p.getUuid().equals(g.player)) {
                return g;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------ checked in

    /** Somebody has been struck with the key. Returns whether they are gone. */
    public static boolean lodge(LivingEntity who, String number) {
        if (!(who.getWorld() instanceof ServerWorld w) || Hotel.is(w) || Hotel.world(w.getServer()) == null || !who.isAlive() || who instanceof HotelStaff || who instanceof ArmorStandEntity || who instanceof ManagerEntity
            || HIDDEN.containsKey(who)) {
            return false;
        }
        long now = w.getServer().getOverworld().getTime();
        if (who instanceof ServerPlayerEntity p) {
            return PLAYERS && !p.isCreative() && !p.isSpectator() && guest(p) == null && player(w, p, number, now);
        }
        if (!(who instanceof MobEntity)) {
            return false;
        }
        who.stopRiding();
        who.removeAllPassengers();
        if (who instanceof Merchant m && m.getCustomer() != null) {
            // (whoever was dealing with them would go on dealing with nobody, and what was sold would be for sale again afterwards)
            m.setCustomer(null);
        }
        door(w, who.getPos(), who.getYaw(), number, true);
        boolean great = who.getMaxHealth() > GREAT_LIFE || who.getType() == EntityType.WITHER || who.getType() == EntityType.ENDER_DRAGON;
        if (great || led(who, w)) {
            HIDDEN.put(who, new long[]{now + (great ? GREAT : STAYS), who.isInvisible() ? 1L : 0L, who.isInvulnerable() ? 1L : 0L, ((MobEntity)who).isAiDisabled() ? 1L : 0L});
            who.addCommandTag(TAG);
            who.setInvisible(true);
            who.setInvulnerable(true);
            ((MobEntity)who).setAiDisabled(true);
            return true;
        }
        Guest g = new Guest();
        g.world = w.getRegistryKey().getValue().toString();
        g.x = who.getX();
        g.y = who.getY();
        g.z = who.getZ();
        g.yaw = who.getYaw();
        g.until = now + STAYS;
        g.number = number;
        ((MobEntity)who).detachLeash(true, true);
        NbtCompound n = new NbtCompound();
        if (!who.saveSelfNbt(n)) {
            return false;
        }
        g.creature = n;
        Register r = Register.of(w.getServer());
        r.guests.add(g);
        r.markDirty();
        // (it goes somewhere else, and is no more dead than whoever goes through a portal: whatever lets fall what it carries when it is done away with keeps it)
        who.remove(Entity.RemovalReason.CHANGED_DIMENSION);
        return true;
    }

    /**
     * Whether this creature must not come back as another, though it be the same to look at: whoever leads it, a fight, a night or its master, would not know it again. That holds for the mod's own; for
     * whatever is not to be written down at all; and for everything in a dream, which may be over by then, and somebody else's lie in the same place.
     */
    private static boolean led(LivingEntity who, ServerWorld w) {
        return Registries.ENTITY_TYPE.getId(who.getType()).getNamespace().equals(Dreamrift.ID) || w.getRegistryKey().getValue().getNamespace().equals(Dreamrift.ID) || !who.shouldSave();
    }

    /** A door of the house where somebody goes in, or comes out. */
    private static void door(ServerWorld w, Vec3d at, float yaw, String number, boolean in) {
        ServiceDoorEntity d = HotelEntities.SERVICE_DOOR.create(w);
        if (d != null) {
            d.shown(number, true, in ? 24 : 32);
            d.refreshPositionAndAngles(at.x, at.y, at.z, yaw, 0.0F);
            w.spawnEntity(d);
        }
        w.playSound(null, at.x, at.y + 1.0, at.z, in ? HotelSounds.KEY_TURNS : HotelSounds.DOOR_OPENS, SoundCategory.PLAYERS, 1.0F, 1.0F);
        w.spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, at.x, at.y + 1.0, at.z, 14, 0.4, 0.7, 0.4, 0.01);
    }

    // ------------------------------------------------------------------------------------------------ the corridor with thirteen doors

    private static BlockPos cell(int i) {
        return new BlockPos(64 * i, 128, FAR);
    }

    /** Where the corridor of this cell stands, from corner to corner. */
    private static int[] box(RoomPlan plan, int cell) {
        BlockPos at = cell(cell).add(-plan.sx / 2, -1, 0);
        return new int[]{at.getX(), at.getY(), at.getZ(), at.getX() + plan.sx - 1, at.getY() + plan.sy - 1, at.getZ() + plan.sz - 1};
    }

    private static boolean player(ServerWorld w, ServerPlayerEntity p, String number, long now) {
        RoomPlan plan = RoomPlans.plan("strange_corridor");
        Decor decor = plan == null ? null : RoomPlans.decor(plan.decor);
        if (decor == null) {
            return false;
        }
        Register r = Register.of(w.getServer());
        int cell = 0;
        for (boolean free = false; !free; cell += free ? 0 : 1) {
            int c = cell;
            free = r.guests.stream().noneMatch(g -> g.cell == c);
            if (cell > CELLS) {
                return false;
            }
        }
        Guest g = new Guest();
        g.world = w.getRegistryKey().getValue().toString();
        g.x = p.getX();
        g.y = p.getY();
        g.z = p.getZ();
        g.yaw = p.getYaw();
        g.until = now + STAYS;
        g.number = number;
        g.player = p.getUuid();
        g.cell = cell;
        r.guests.add(g);
        r.markDirty();
        ServerWorld hotel = Hotel.world(w.getServer());
        BlockPos at = cell(cell).add(-plan.sx / 2, -1, 0);
        List<String> numbers = new ArrayList<>();
        for (int i = 1; i <= 13; i++) {
            numbers.add(Integer.toString(i));
        }
        Collections.shuffle(numbers, new Random(now ^ p.getUuid().getLeastSignificantBits()));
        // (somebody may have come out of this very corridor a moment ago, and it is still being taken down)
        Works.settle(hotel, box(plan, cell));
        Room.lay(hotel, plan, decor, at, new ArrayList<>());
        int k = 0;
        for (RoomPlan.Spot s : plan.spots) {
            if (s.id().equals("door") && k < 13) {
                BlockPos q = at.add(s.x(), s.y(), s.z());
                BlockState st = HotelBlocks.DOOR_NAVY.getDefaultState().with(DoorBlock.FACING, s.facing());
                hotel.setBlockState(q, st.with(DoorBlock.HALF, DoubleBlockHalf.LOWER), net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
                hotel.setBlockState(q.up(), st.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
                if (hotel.getBlockEntity(q) instanceof HotelDoorBlock.Entity e) {
                    e.set(numbers.get(k++), HotelDoorBlock.ROOM, false, false);
                }
            }
        }
        door(w, p.getPos(), p.getYaw(), number, true);
        p.stopRiding();
        BlockPos in = at.add(plan.in.x(), plan.in.y(), plan.in.z());
        com.windykindy49.dreamrift.core.SleepManager.move(p, hotel, in.getX() + 0.5, in.getY(), in.getZ() + 0.5, 0.0F, 0.0F);
        HotelNet.place(p, "still");
        HotelNet.sky(p, HotelNet.NOTHING);
        p.playSound(HotelSounds.DOOR_CLOSES, SoundCategory.BLOCKS, 1.0F, 0.9F);
        return true;
    }

    /** One who has been checked in lays a hand on a door. */
    public static void touch(ServerPlayerEntity p, BlockPos pos) {
        Guest g = guest(p);
        BlockState st = p.getWorld().getBlockState(pos);
        if (g == null || !(st.getBlock() instanceof HotelDoorBlock)) {
            return;
        }
        BlockPos low = HotelDoorBlock.lower(st, pos);
        if (p.getWorld().getBlockEntity(low) instanceof HotelDoorBlock.Entity e && e.number.equals(g.number)) {
            p.playSound(HotelSounds.RIGHT, SoundCategory.PLAYERS, 0.9F, 1.0F);
            back(p.getServer(), p, g, false);
            Hotel.grant(p, "found_the_door");
            return;
        }
        p.getWorld().playSound(null, low, HotelSounds.DOOR_LOCKED, SoundCategory.BLOCKS, 0.8F, 1.0F);
        ((ServerWorld)p.getWorld()).addSyncedBlockEvent(low, st.getBlock(), HotelDoorBlock.SHAKE, 1);
    }

    // ------------------------------------------------------------------------------------------------ and out

    private static ServerWorld world(MinecraftServer server, String id) {
        Identifier i = Identifier.tryParse(id);
        ServerWorld w = i == null ? null : server.getWorld(RegistryKey.of(RegistryKeys.WORLD, i));
        return w == null ? server.getOverworld() : w;
    }

    private static void weak(LivingEntity e) {
        e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, WEAK, 1));
        e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, WEAK / 2, 0));
    }

    private static void back(MinecraftServer server, ServerPlayerEntity p, Guest g, boolean weak) {
        Register r = Register.of(server);
        r.guests.remove(g);
        r.markDirty();
        if (!in(p)) {
            // (nobody is fetched back from where they have gone since: least of all into a dream they have woken from)
            raze(g);
            return;
        }
        ServerWorld w = world(server, g.world);
        if (g.cell < 0) {
            // (which of the corridors it was is not written down, but is to be seen by where they stand; unless somebody else has been put there since)
            int c = (int)Math.round(p.getX() / 64.0);
            g.cell = r.guests.stream().anyMatch(o -> o.cell == c) ? -1 : c;
        }
        things(g, w);
        door(w, new Vec3d(g.x, g.y, g.z), g.yaw, g.number, false);
        com.windykindy49.dreamrift.core.SleepManager.move(p, w, g.x, g.y, g.z, g.yaw, 0.0F);
        p.fallDistance = 0.0F;
        if (weak) {
            weak(p);
        }
        raze(g);
    }

    /** What they have let fall in the corridor goes out with them: it would be taken down with it. */
    private static void things(Guest g, ServerWorld w) {
        RoomPlan plan = g.cell < 0 ? null : RoomPlans.plan("strange_corridor");
        ServerWorld hotel = Hotel.world(w.getServer());
        if (plan == null || hotel == null) {
            return;
        }
        int[] b = box(plan, g.cell);
        for (ItemEntity e : hotel.getEntitiesByClass(ItemEntity.class, new Box(b[0], b[1], b[2], b[3] + 1.0, b[4] + 1.0, b[5] + 1.0), Entity::isAlive)) {
            w.spawnEntity(new ItemEntity(w, g.x, g.y + 0.3, g.z, e.getStack().copy()));
            e.discard();
        }
    }

    private static void raze(Guest g) {
        RoomPlan plan = g.cell < 0 ? null : RoomPlans.plan("strange_corridor");
        if (plan != null) {
            Works.clear(box(plan, g.cell));
        }
    }

    private static void show(LivingEntity e, long[] was) {
        e.removeScoreboardTag(TAG);
        e.setInvisible(was[1] != 0L);
        e.setInvulnerable(was[2] != 0L);
        if (e instanceof MobEntity m) {
            m.setAiDisabled(was[3] != 0L);
        }
    }

    static void tick(MinecraftServer server) {
        long now = server.getOverworld().getTime();
        if (!HIDDEN.isEmpty()) {
            for (Map.Entry<LivingEntity, long[]> e : new ArrayList<>(HIDDEN.entrySet())) {
                LivingEntity l = e.getKey();
                if (l.isRemoved()) {
                    HIDDEN.remove(l);
                } else if (now >= e.getValue()[0]) {
                    HIDDEN.remove(l);
                    show(l, e.getValue());
                    door((ServerWorld)l.getWorld(), l.getPos(), l.getYaw(), "", false);
                    weak(l);
                } else if (!l.isInvisible()) {
                    // (the game itself gives it its looks back whenever some effect on it begins or ends)
                    l.setInvisible(true);
                }
            }
        }
        Register r = Register.of(server);
        if (r.guests.isEmpty()) {
            return;
        }
        for (Guest g : new ArrayList<>(r.guests)) {
            boolean stays = now < g.until && g.until - now <= STAYS * 2L;
            if (g.player != null) {
                ServerPlayerEntity p = server.getPlayerManager().getPlayer(g.player);
                if (p != null && p.isAlive() && !(stays && in(p))) {
                    back(server, p, g, true);
                }
                continue;
            }
            if (stays) {
                continue;
            }
            ServerWorld w = world(server, g.world);
            BlockPos at = BlockPos.ofFloored(g.x, g.y, g.z);
            if (!Ground.lies(w, at) || !w.shouldTickEntity(at)) {
                // (nobody is there to see it come back; it comes when somebody is)
                continue;
            }
            r.guests.remove(g);
            r.markDirty();
            Entity e = EntityType.loadEntityWithPassengers(g.creature, w, x -> {
                x.refreshPositionAndAngles(g.x, g.y, g.z, g.yaw, x.getPitch());
                return x;
            });
            if (e != null && w.getEntity(e.getUuid()) == null) {
                door(w, new Vec3d(g.x, g.y, g.z), g.yaw, g.number, false);
                e.setVelocity(Vec3d.ZERO);
                e.fallDistance = 0.0F;
                w.spawnEntity(e);
                if (e instanceof LivingEntity l) {
                    weak(l);
                }
                if (e instanceof MobEntity m) {
                    m.setTarget(null);
                }
            }
        }
    }

    /** For checks: how many are checked in now. */
    public static int count(MinecraftServer server) {
        return Register.of(server).guests.size() + HIDDEN.size();
    }
}
