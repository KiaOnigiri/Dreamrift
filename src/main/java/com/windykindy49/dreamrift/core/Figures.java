package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.entity.FigureEntity;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

/**
 * A dream about you. Whoever has had to do with a player remembers them: one they fought, one they shared a dream with, one who wrote
 * to them; a villager they traded with, a creature they struck and let live. In the dream of the one who remembers stands the figure
 * of the one remembered, such as they were at that moment, in what they wore and with what they held. A dreamer who walks into such a
 * dream meets themselves as another saw them.
 */
public final class Figures {
    public static final String FOUGHT = "fought", TRADED = "traded", SHARED = "shared", WROTE = "wrote";
    /** How long a player keeps the memory of another, and how long a creature does, in ticks of the world. */
    public static final long PLAYER_REMEMBERS = 7L * 24000L, MOB_REMEMBERS = 3L * 24000L;
    /** How many a dreamer remembers at once, how many figures stand in one dream, how many creatures the world keeps memories for. */
    public static final int KEPT = 6, MOST = 3, MOBS = 96;
    /** The dreams one has of meeting one's own figure, the first time in each dreamer's dream. */
    public static final int REWARD = 4;
    private static final EquipmentSlot[] WORN = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};

    private Figures() {
    }

    public static void init() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (amount > 0.0F && source.getAttacker() instanceof ServerPlayerEntity by && entity != by && !by.isSpectator()) {
                if (entity instanceof ServerPlayerEntity struck) {
                    remember(DreamerState.peek(by.getServer(), struck.getUuid()), by, FOUGHT);
                    remember(DreamerState.peek(by.getServer(), by.getUuid()), struck, FOUGHT);
                } else if (entity instanceof MobEntity mob && !DreamWorld.isDreamWorld(mob.getWorld()) && !com.windykindy49.dreamrift.plane.Plane.is(mob.getWorld())
                    && !(mob instanceof com.windykindy49.dreamrift.entity.UninvitedEntity)) {
                    rememberMob(mob, by, FOUGHT);
                }
            }
            return true;
        });
        // a creature that has died remembers no one
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof MobEntity && entity.getServer() != null) {
                DreamerState.of(entity.getServer()).meetings.remove(entity.getUuid().toString());
            }
        });
    }

    /** A thing as it is remembered: what it was, and whether it shone; not what was written on it or kept in it. */
    private static ItemStack remembered(ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack copy = new ItemStack(stack.getItem());
        if (stack.hasNbt()) {
            NbtCompound from = stack.getNbt();
            for (String key : new String[]{"Enchantments", "Trim"}) {
                if (from.contains(key)) {
                    copy.getOrCreateNbt().put(key, from.get(key).copy());
                }
            }
            if (from.contains("display", NbtElement.COMPOUND_TYPE) && from.getCompound("display").contains("color")) {
                copy.getOrCreateSubNbt("display").putInt("color", from.getCompound("display").getInt("color"));
            }
        }
        return copy;
    }

    private static NbtCompound entry(ServerPlayerEntity whom, String how) {
        NbtCompound e = new NbtCompound();
        e.putUuid("id", whom.getUuid());
        e.putString("name", whom.getGameProfile().getName());
        e.putString("how", how);
        e.putLong("t", whom.getServer().getOverworld().getTime());
        NbtList gear = new NbtList();
        for (EquipmentSlot slot : WORN) {
            gear.add(remembered(whom.getEquippedStack(slot)).writeNbt(new NbtCompound()));
        }
        e.put("gear", gear);
        return e;
    }

    private static NbtList with(NbtList list, NbtCompound entry, int most) {
        NbtList out = new NbtList();
        out.add(entry);
        for (NbtElement e : list) {
            if (out.size() < most && !((NbtCompound)e).getUuid("id").equals(entry.getUuid("id"))) {
                out.add(e);
            }
        }
        return out;
    }

    /** This dreamer will remember that player, as they are now. One who has never slept under a headboard has no dreams to remember anyone in. */
    public static void remember(Dreamer d, ServerPlayerEntity whom, String how) {
        if (d == null || !d.awakened) {
            return;
        }
        NbtList met = d.memory.getList("met", NbtElement.COMPOUND_TYPE);
        // a blow in the middle of a fight does not paint the picture again and again
        if (!met.isEmpty() && met.getCompound(0).getUuid("id").equals(whom.getUuid()) && met.getCompound(0).getString("how").equals(how)
            && whom.getServer().getOverworld().getTime() - met.getCompound(0).getLong("t") < 200L) {
            return;
        }
        d.memory.put("met", with(met, entry(whom, how), KEPT));
    }

    /** This creature will remember that player. */
    public static void rememberMob(MobEntity mob, ServerPlayerEntity whom, String how) {
        MinecraftServer server = whom.getServer();
        NbtCompound all = DreamerState.of(server).meetings;
        String key = mob.getUuid().toString();
        NbtCompound m = all.getCompound(key);
        NbtList who = m.getList("who", NbtElement.COMPOUND_TYPE);
        long now = server.getOverworld().getTime();
        if (!who.isEmpty() && who.getCompound(0).getUuid("id").equals(whom.getUuid()) && who.getCompound(0).getString("how").equals(how) && now - m.getLong("t") < 200L) {
            return;
        }
        m.put("who", with(who, entry(whom, how), MOST));
        m.putLong("t", now);
        all.put(key, m);
        while (all.getSize() > MOBS) {
            String oldest = null;
            long t = Long.MAX_VALUE;
            for (String k : all.getKeys()) {
                if (!k.equals(key) && all.getCompound(k).getLong("t") < t) {
                    t = all.getCompound(k).getLong("t");
                    oldest = k;
                }
            }
            all.remove(oldest);
        }
        DreamerState.of(server).markDirty();
    }

    /** Whom this dreamer remembers still, the newest first. */
    public static List<NbtCompound> remembered(MinecraftServer server, Dreamer d) {
        List<NbtCompound> out = new ArrayList<>();
        long now = server.getOverworld().getTime();
        for (NbtElement e : d.memory.getList("met", NbtElement.COMPOUND_TYPE)) {
            if (now - ((NbtCompound)e).getLong("t") <= PLAYER_REMEMBERS && out.size() < MOST) {
                out.add((NbtCompound)e);
            }
        }
        return out;
    }

    /** Whom this creature remembers still. */
    public static List<NbtCompound> rememberedBy(MinecraftServer server, UUID mob) {
        List<NbtCompound> out = new ArrayList<>();
        NbtCompound m = DreamerState.of(server).meetings.getCompound(mob.toString());
        long now = server.getOverworld().getTime();
        for (NbtElement e : m.getList("who", NbtElement.COMPOUND_TYPE)) {
            if (now - ((NbtCompound)e).getLong("t") <= MOB_REMEMBERS) {
                out.add((NbtCompound)e);
            }
        }
        return out;
    }

    private static FigureEntity stand(ServerWorld world, BlockPos at, BlockPos facing, NbtCompound e, String keeper, boolean keeperIsPlayer, String keeperKey) {
        FigureEntity figure = ModEntities.FIGURE.create(world);
        figure.setup(e.getUuid("id"), e.getString("name"), e.getString("how"), keeper, keeperIsPlayer, keeperKey);
        NbtList gear = e.getList("gear", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < WORN.length && i < gear.size(); i++) {
            figure.equipStack(WORN[i], ItemStack.fromNbt(gear.getCompound(i)));
        }
        float yaw = (float)(Math.atan2(facing.getZ() - at.getZ(), facing.getX() - at.getX()) * 180.0 / Math.PI) - 90.0F;
        figure.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0.0F);
        figure.setBodyYaw(yaw);
        figure.setHeadYaw(yaw);
        figure.setCustomName(Text.translatable("entity.dreamrift.figure.named", e.getString("name")));
        world.spawnEntity(figure);
        return figure;
    }

    /** In a dreamer's own dream stand those they remember, on spots that are free and can be walked to. They face the bed. */
    static void furnishOwn(ServerWorld world, ServerPlayerEntity player, Dreamer d, List<BlockPos> spots, BlockPos bed, java.util.Random random) {
        List<BlockPos> free = new ArrayList<>(spots);
        for (NbtCompound e : remembered(player.getServer(), d)) {
            if (free.isEmpty()) {
                return;
            }
            BlockPos at = free.remove(random.nextInt(free.size()));
            free.removeIf(s -> s.getSquaredDistance(at) < 4.0);
            stand(world, at, bed, e, player.getGameProfile().getName(), true, player.getUuid().toString());
        }
    }

    /** In the dream of a creature stand those it remembers. */
    static void furnishMob(DreamWorld.Plan plan, ServerPlayerEntity player, Dreamer d, BlockPos o, BlockPos entry) {
        if (d.hostUuid == null || d.hostType.isEmpty()) {
            return;
        }
        List<BlockPos> free = new ArrayList<>();
        for (BlockPos s : plan.spots) {
            if (s.getSquaredDistance(entry) > 9.0 && s.getSquaredDistance(o) > 4.0 && plan.world.getBlockState(s).getCollisionShape(plan.world, s).isEmpty()
                && plan.world.getBlockState(s.up()).getCollisionShape(plan.world, s.up()).isEmpty()) {
                free.add(s);
            }
        }
        String keeper = Registries.ENTITY_TYPE.get(new net.minecraft.util.Identifier(d.hostType)).getTranslationKey();
        for (NbtCompound e : rememberedBy(player.getServer(), d.hostUuid)) {
            if (free.isEmpty()) {
                return;
            }
            BlockPos at = free.remove(plan.random.nextInt(free.size()));
            free.removeIf(s -> s.getSquaredDistance(at) < 4.0);
            stand(plan.world, at, entry, e, keeper, false, d.hostUuid.toString());
        }
    }

    /** Someone lays a hand on a figure. One's own tells how one is remembered, and the first time in each dreamer's dream it gives a little of oneself back. */
    public static void touch(ServerPlayerEntity player, FigureEntity figure) {
        Text keeper = figure.keeperIsPlayer() ? Text.literal(figure.keeper()) : Text.translatable(figure.keeper());
        boolean own = player.getUuid().equals(figure.getWho());
        boolean keepers = figure.keeperIsPlayer() && figure.keeperKey().equals(player.getUuid().toString());
        ServerWorld world = player.getServerWorld();
        if (keepers) {
            player.sendMessage(Text.translatable("message.dreamrift.figure.mine." + figure.getHow(), figure.getWhoName()).formatted(Formatting.GRAY), true);
        } else if (!own) {
            player.sendMessage(Text.translatable("message.dreamrift.figure.other." + figure.getHow(), figure.getWhoName(), keeper).formatted(Formatting.GRAY), true);
        } else {
            player.sendMessage(Text.translatable("message.dreamrift.figure.you." + figure.getHow(), keeper).formatted(Formatting.LIGHT_PURPLE), true);
            Dreamer d = DreamerState.of(player);
            NbtList seen = d.memory.getList("figures_seen", NbtElement.STRING_TYPE);
            boolean before = false;
            for (NbtElement e : seen) {
                before |= e.asString().equals(figure.keeperKey());
            }
            if (!before) {
                seen.add(0, NbtString.of(figure.keeperKey()));
                while (seen.size() > 48) {
                    seen.remove(seen.size() - 1);
                }
                d.memory.put("figures_seen", seen);
                d.bump("figures_met", 1);
                ItemStack dreams = new ItemStack(ModItems.DREAM, REWARD);
                if (!player.getInventory().insertStack(dreams)) {
                    ItemEntity dropped = player.dropItem(dreams, false);
                    if (dropped != null) {
                        dropped.setPickupDelay(0);
                    }
                }
                world.spawnParticles(ModParticles.DREAM_DUST, figure.getX(), figure.getBodyY(0.6), figure.getZ(), 20, 0.3, 0.5, 0.3, 0.02);
            }
            Sonnik.learn(player, "dream_of_you");
        }
        world.playSound(null, figure.getBlockPos(), ModSounds.FIGURE_TOUCH, SoundCategory.NEUTRAL, 0.8F, own ? 1.1F : 0.9F);
    }
}
