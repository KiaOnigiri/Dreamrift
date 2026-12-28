package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.block.CryptBlocks;
import com.windykindy49.dreamrift.entity.NightTerrorEntity;
import com.windykindy49.dreamrift.entity.TerrorShadowEntity;
import com.windykindy49.dreamrift.item.MidnightItems;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * One fight with the Night Terror. It is fought in two layers at once. In the waking world the Terror puts the lights out, and in the
 * dark it cannot be wounded; and it puts those who fight it to sleep. Whoever falls asleep near it wakes in a nightmare that all the
 * sleepers of the fight share, where the shadow of the Terror stands: while the shadow is being wounded the body in the waking world can
 * be hurt whatever the light, and when the shadow falls the body is struck down for a while. Alone, one goes from layer to layer; two can
 * divide them.
 */
public final class TerrorFight {
    public static final Identifier LOOT = Dreamrift.id("bosses/night_terror");
    public static final String KIND = "dreamrift:night_terror";
    /** The plots of dreams these nightmares are played on: far from the plots of dreamers. */
    private static final int FIRST_PLOT = 20000, PLOTS = 4096;
    public static final int ARENA = 13;
    /** How long a wound of the shadow keeps the body open, and how long the body lies struck down when the shadow falls. */
    public static int WOUND = 100, STUN = 260;
    /** Holds the ground of its nightmare as long as the fight goes on: whoever is put to sleep is there at once, and the server does not wait for the ground. */
    private static final net.minecraft.server.world.ChunkTicketType<UUID> PLACE = net.minecraft.server.world.ChunkTicketType.create("dreamrift_terror", UUID::compareTo, 100);
    private static final Map<UUID, TerrorFight> FIGHTS = new HashMap<>();
    private static int nextPlot;

    public final UUID boss;
    public final BlockPos altar;
    public final int level;
    public final int players;
    public final int plot;
    public final Set<UUID> participants = new HashSet<>();
    public final Set<UUID> sleepers = new HashSet<>();
    private UUID shadow;
    private float shadowHealth = -1.0F;
    public long woundedUntil, stunUntil;
    private int empty;
    /** Whether anything has been laid for its nightmare yet. */
    private boolean laid;

    private TerrorFight(UUID boss, BlockPos altar, int level, int players) {
        this.boss = boss;
        this.altar = altar;
        this.level = level;
        this.players = players;
        this.plot = FIRST_PLOT + nextPlot++ % PLOTS;
    }

    public static void forgetAll() {
        FIGHTS.clear();
    }

    public static TerrorFight of(NightTerrorEntity boss) {
        return FIGHTS.computeIfAbsent(boss.getUuid(), id -> new TerrorFight(id, boss.getAltar(), boss.getLevel(), boss.getPlayers()));
    }

    public static TerrorFight byBoss(UUID boss) {
        return boss == null ? null : FIGHTS.get(boss);
    }

    private static NightTerrorEntity entity(ServerWorld world, TerrorFight f) {
        Entity e = world.getEntity(f.boss);
        return e instanceof NightTerrorEntity t && t.isAlive() ? t : null;
    }

    /** The fight going on around this spot, if there is one. */
    public static TerrorFight near(ServerWorld world, BlockPos pos, double reach) {
        for (TerrorFight f : FIGHTS.values()) {
            if (f.altar.getSquaredDistance(pos) <= reach * reach && entity(world, f) != null) {
                return f;
            }
        }
        return null;
    }

    /** The altar is lit: the Terror comes. Returns false if it is already here. */
    public static boolean summon(ServerWorld world, BlockPos altar, ServerPlayerEntity by) {
        if (near(world, altar, 48.0) != null) {
            return false;
        }
        List<ServerPlayerEntity> here = world.getPlayers(p -> !p.isSpectator() && p.squaredDistanceTo(Vec3d.ofCenter(altar)) < 28.0 * 28.0);
        int level = Math.min(3, DreamerState.of(by).count(MidnightItems.WINS) + 1);
        NightTerrorEntity boss = ModEntities.NIGHT_TERROR.create(world);
        boss.setup(altar, level, Math.max(1, here.size()));
        boss.refreshPositionAndAngles(altar.getX() + 0.5, altar.getY() + 2.6, altar.getZ() + 0.5, by.getYaw() + 180.0F, 0.0F);
        world.spawnEntity(boss);
        TerrorFight fight = of(boss);
        BlockState state = world.getBlockState(altar);
        if (state.isOf(ModBlocks.BLACK_ALTAR)) {
            world.setBlockState(altar, state.with(CryptBlocks.Altar.LIT, true), 3);
        }
        for (BlockPos b : fight.braziers(world)) {
            CryptBlocks.Brazier.light(world, b, false);
        }
        Crypt.snuff(world, altar, 14);
        world.playSound(null, altar, ModSounds.TERROR_SUMMON, SoundCategory.HOSTILE, 3.0F, 1.0F);
        world.spawnParticles(ParticleTypes.LARGE_SMOKE, altar.getX() + 0.5, altar.getY() + 1.5, altar.getZ() + 0.5, 80, 0.6, 1.0, 0.6, 0.02);
        for (ServerPlayerEntity p : here) {
            Sonnik.learn(p, "terror");
        }
        return true;
    }

    public List<BlockPos> braziers(ServerWorld world) {
        List<BlockPos> out = new ArrayList<>();
        for (BlockPos p : BlockPos.iterate(this.altar.add(-15, -3, -15), this.altar.add(15, 6, 15))) {
            if (world.getBlockState(p).isOf(ModBlocks.VIGIL_BRAZIER)) {
                out.add(p.toImmutable());
            }
        }
        return out;
    }

    /** The Terror puts the light out: the lit braziers nearest to it, as many as its level allows, and every lesser light in the hall. */
    public int dim(ServerWorld world, Vec3d from) {
        List<BlockPos> lit = new ArrayList<>();
        for (BlockPos b : this.braziers(world)) {
            if (world.getBlockState(b).get(CryptBlocks.Brazier.LIT)) {
                lit.add(b);
            }
        }
        lit.sort((a, b) -> Double.compare(a.getSquaredDistance(from), b.getSquaredDistance(from)));
        int n = Math.min(lit.size(), 1 + this.level);
        for (int i = 0; i < n; i++) {
            CryptBlocks.Brazier.light(world, lit.get(i), false);
        }
        Crypt.snuff(world, this.altar, 14);
        return n;
    }

    public boolean open(long now) {
        return now < this.woundedUntil || now < this.stunUntil;
    }

    public boolean stunned(long now) {
        return now < this.stunUntil;
    }

    /** Once a second from the Terror itself: a fight no one is left in ends. */
    public void second(NightTerrorEntity boss) {
        ServerWorld world = (ServerWorld)boss.getWorld();
        ServerWorld dreams = DreamWorld.world(world.getServer());
        if (dreams != null) {
            dreams.getChunkManager().addTicket(PLACE, new net.minecraft.util.math.ChunkPos(DreamWorld.origin(this.plot)), 3, this.boss);
        }
        this.sleepers.removeIf(id -> {
            ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(id);
            return p == null || !SleepManager.isAsleep(p);
        });
        boolean anyone = !this.sleepers.isEmpty() || !world.getPlayers(p -> p.isAlive() && !p.isSpectator() && !p.isCreative() && p.squaredDistanceTo(Vec3d.ofCenter(this.altar)) < 40.0 * 40.0).isEmpty();
        this.empty = anyone ? 0 : this.empty + 1;
        if (this.empty > 30) {
            this.fail(boss);
        }
    }

    // ------------------------------------------------------------------------------------------------ the nightmare

    /** The fight a player falling asleep here would be drawn into. */
    public static TerrorFight claim(ServerPlayerEntity player) {
        return DreamWorld.isDreamWorld(player.getWorld()) ? null : near(player.getServerWorld(), player.getBlockPos(), 30.0);
    }

    /** A fighter has fallen asleep: they come into the nightmare of the fight, which is built when the first of them does. */
    public DreamWorld.Built enter(MinecraftServer server, ServerPlayerEntity player) {
        ServerWorld dreams = DreamWorld.world(server);
        BlockPos o = DreamWorld.origin(this.plot);
        boolean first = this.sleepers.isEmpty();
        if (first) {
            this.build(dreams, o);
        }
        this.sleepers.add(player.getUuid());
        this.participants.add(player.getUuid());
        if (first) {
            TerrorShadowEntity s = ModEntities.TERROR_SHADOW.create(dreams);
            s.setup(this.boss, this.level, this.players);
            if (this.shadowHealth > 0.0F) {
                s.setHealth(Math.min(s.getMaxHealth(), this.shadowHealth));
            }
            s.refreshPositionAndAngles(o.getX() + 0.5, o.getY(), o.getZ() + 7.5, 180.0F, 0.0F);
            dreams.spawnEntity(s);
            this.shadow = s.getUuid();
        }
        int n = this.sleepers.size();
        return new DreamWorld.Built(new Vec3d(o.getX() + 0.5 + (n % 2 == 0 ? 2 : -2) * ((n - 1) / 2), o.getY(), o.getZ() - 7.5), false, 0, 0, 0);
    }

    /** The hall of the crypt as the nightmare has it: the same floor, the same altar, no walls, and nothing under it. */
    private void build(ServerWorld dreams, BlockPos o) {
        this.laid = true;
        wipe(dreams, o);
        for (int dz = -ARENA; dz <= ARENA; dz++) {
            for (int dx = -ARENA; dx <= ARENA; dx++) {
                double r = Math.sqrt(dx * dx + dz * dz);
                if (r > ARENA + 0.3) {
                    continue;
                }
                boolean ring = Math.abs(r - 9.0) < 0.6 || Math.abs(r - 4.0) < 0.6;
                dreams.setBlockState(o.add(dx, -1, dz), (ring ? Blocks.GILDED_BLACKSTONE : (dx + dz & 1) == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.DEEPSLATE_TILES).getDefaultState(), 2);
                if (r < ARENA - 2.5) {
                    dreams.setBlockState(o.add(dx, -2, dz), Blocks.BLACKSTONE.getDefaultState(), 2);
                }
                if (r < ARENA - 6.5) {
                    dreams.setBlockState(o.add(dx, -3, dz), ModBlocks.DREAMSTONE.getDefaultState(), 2);
                }
            }
        }
        for (int i = 0; i < 6; i++) {
            double a = Math.PI / 6.0 + i * Math.PI / 3.0;
            BlockPos p = o.add((int)Math.round(Math.cos(a) * 9.0), 0, (int)Math.round(Math.sin(a) * 9.0));
            dreams.setBlockState(p, Blocks.POLISHED_BLACKSTONE_WALL.getDefaultState(), 2);
            dreams.setBlockState(p.up(), Blocks.POLISHED_BLACKSTONE_WALL.getDefaultState(), 2);
            dreams.setBlockState(p.up(2), Blocks.SOUL_LANTERN.getDefaultState(), 2);
        }
        dreams.setBlockState(o, ModBlocks.BLACK_ALTAR.getDefaultState().with(CryptBlocks.Altar.CANDLES, 3).with(CryptBlocks.Altar.LIT, true), 2);
    }

    private static void wipe(ServerWorld dreams, BlockPos o) {
        for (BlockPos p : BlockPos.iterate(o.add(-ARENA - 3, -5, -ARENA - 3), o.add(ARENA + 3, 8, ARENA + 3))) {
            if (!dreams.getBlockState(p).isAir()) {
                dreams.setBlockState(p, Blocks.AIR.getDefaultState(), 2);
            }
        }
        for (Entity e : dreams.getEntitiesByClass(Entity.class, new Box(o).expand(ARENA + 30, 60.0, ARENA + 30), e -> !(e instanceof PlayerEntity))) {
            e.discard();
        }
    }

    /** A sleeper of the fight has woken, for whatever reason. When the last of them has, the shadow withdraws, keeping its wounds. */
    public void leave(MinecraftServer server, UUID player) {
        this.sleepers.remove(player);
        if (this.sleepers.isEmpty() && this.shadow != null) {
            ServerWorld dreams = DreamWorld.world(server);
            Entity s = dreams.getEntity(this.shadow);
            if (s instanceof TerrorShadowEntity shade && shade.isAlive()) {
                this.shadowHealth = shade.getHealth();
            }
            this.shadow = null;
            wipe(dreams, DreamWorld.origin(this.plot));
        }
    }

    public void shadowWounded(ServerWorld dreams, Entity by) {
        this.woundedUntil = dreams.getServer().getOverworld().getTime() + WOUND;
        if (by instanceof ServerPlayerEntity p) {
            this.participants.add(p.getUuid());
        }
    }

    /** The shadow has fallen: every sleeper of the fight wakes, and the Terror itself is struck down for a while. */
    public void shadowDown(MinecraftServer server) {
        this.stunUntil = server.getOverworld().getTime() + STUN;
        this.shadowHealth = -1.0F;
        for (UUID id : new ArrayList<>(this.sleepers)) {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(id);
            if (p != null && SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
                p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ how it ends

    private void close(NightTerrorEntity boss, boolean won) {
        FIGHTS.remove(this.boss);
        ServerWorld world = (ServerWorld)boss.getWorld();
        BlockState state = world.getBlockState(this.altar);
        if (state.isOf(ModBlocks.BLACK_ALTAR)) {
            world.setBlockState(this.altar, state.with(CryptBlocks.Altar.LIT, false).with(CryptBlocks.Altar.CANDLES, 0), 3);
        }
        if (won) {
            for (BlockPos b : this.braziers(world)) {
                CryptBlocks.Brazier.light(world, b, true);
            }
        }
        for (UUID id : new ArrayList<>(this.sleepers)) {
            ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(id);
            if (p != null && SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
                p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            }
        }
        this.sleepers.clear();
        if (this.laid) {
            wipe(DreamWorld.world(world.getServer()), DreamWorld.origin(this.plot));
        }
    }

    /** No one is left to fight: the Terror goes back where it came from, and the candles are spent. */
    public void fail(NightTerrorEntity boss) {
        ServerWorld world = (ServerWorld)boss.getWorld();
        world.spawnParticles(ParticleTypes.LARGE_SMOKE, boss.getX(), boss.getBodyY(0.5), boss.getZ(), 60, 0.6, 1.2, 0.6, 0.02);
        world.playSound(null, boss.getBlockPos(), ModSounds.LIGHT_DIES, SoundCategory.HOSTILE, 2.0F, 0.5F);
        this.close(boss, false);
        boss.discard();
    }

    private static boolean owns(ServerPlayerEntity player, Dreamer d, Item item) {
        if (player.getEnderChestInventory().containsAny(Set.of(item)) || player.getInventory().containsAny(Set.of(item))) {
            return true;
        }
        if (d.asleep && d.realInventory != null) {
            String id = Registries.ITEM.getId(item).toString();
            for (NbtElement e : d.realInventory) {
                if (e instanceof NbtCompound c && id.equals(c.getString("id"))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** What one who fought takes from it. A thing of midnight the player has already comes as a trophy of nightmare instead. */
    public static List<ItemStack> loot(ServerPlayerEntity player, ServerWorld world, Vec3d at) {
        LootTable table = world.getServer().getLootManager().getLootTable(LOOT);
        LootContextParameterSet params = new LootContextParameterSet.Builder(world).add(LootContextParameters.ORIGIN, at).add(LootContextParameters.THIS_ENTITY, player).build(LootContextTypes.GIFT);
        List<ItemStack> out = new ArrayList<>();
        Dreamer d = DreamerState.of(player);
        boolean first = d.count(MidnightItems.WINS) == 0;
        if (first) {
            // its head for certain the first time, and by chance after that
            out.add(new ItemStack(ModItems.TERROR_TROPHY));
        }
        for (ItemStack stack : table.generateLoot(params)) {
            if (first && stack.isOf(ModItems.TERROR_TROPHY)) {
                continue;
            }
            boolean thing = stack.isOf(ModItems.MIDNIGHT_CLOAK) || stack.isOf(ModItems.VIGIL_LANTERN) || stack.isOf(ModItems.NIGHTMARE_DAGGER);
            out.add(thing && owns(player, d, stack.getItem()) ? new ItemStack(ModItems.NIGHTMARE_TROPHY) : stack);
        }
        return out;
    }

    /** The Terror is beaten. Everyone who wounded it or held the other layer of the fight takes their own spoils. */
    public void win(NightTerrorEntity boss) {
        ServerWorld world = (ServerWorld)boss.getWorld();
        MinecraftServer server = world.getServer();
        for (UUID id : this.participants) {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(id);
            if (p == null) {
                continue;
            }
            Dreamer d = DreamerState.of(p);
            List<ItemStack> loot = loot(p, world, boss.getPos());
            d.bump(MidnightItems.WINS, 1);
            com.windykindy49.dreamrift.forge.ForgeEffects.bossBeaten(p);
            for (ItemStack stack : loot) {
                if (d.asleep) {
                    d.pending.add(stack.writeNbt(new NbtCompound()));
                } else if (!p.getInventory().insertStack(stack)) {
                    p.dropItem(stack, false);
                }
            }
            DayDiary.note(p, DayDiary.VICTORY, KIND, 95);
            Sonnik.learn(p, "midnight");
            if (d.known.add("starred.boss.terror")) {
                Stars.earn(p, "boss");
            }
        }
        this.close(boss, true);
    }

    /** Whether the player belongs to the same fight as the other: such sleepers do not harm one another. */
    public static boolean together(Dreamer a, Dreamer b) {
        return a.terror != null && a.terror.equals(b.terror);
    }

    static void tellNightmare(ServerPlayerEntity player) {
        Net.nightmare(player, true);
    }
}
