package com.windykindy49.dreamrift.deep.vigil;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.Sleeper;
import com.windykindy49.dreamrift.deep.wakeful.Memories;
import com.windykindy49.dreamrift.deep.wakeful.Things;
import com.windykindy49.dreamrift.deep.wakeful.Wake;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * True names. A thing that has three memories is laid in his open hand, while he sleeps soundly. He mutters; out of his lips come letters, and stand together, and are what the thing is called; and it floats
 * back to whoever laid it there.
 */
public final class Names {
    /** How long it lies in the hand, in ticks. */
    public static int LASTS = 130;
    private static final int SPEAKS_AT = 72;
    /** By this the letters over his lips are known again, should the server stop while they stand there. */
    private static final String LETTERS = "dreamrift_deep_letters";

    private static final class Act {
        final UUID who;
        final ItemEntity lies;
        final Ocean ocean;
        final Vec3d at;
        int t;
        Memories name;

        Act(UUID who, ItemEntity lies, Ocean ocean, Vec3d at) {
            this.who = who;
            this.lies = lies;
            this.ocean = ocean;
            this.at = at;
        }
    }

    private static final List<Act> ALL = new ArrayList<>();

    private Names() {
    }

    static void init() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            ItemStack held = player.getStackInHand(hand);
            if (!Deep.is(world) || player.isSpectator() || !Wake.awake(held) || !world.getBlockState(hit.getBlockPos()).isOf(DeepThings.SKIN)) {
                return ActionResult.PASS;
            }
            if (!(player instanceof ServerPlayerEntity p)) {
                return ActionResult.SUCCESS;
            }
            Ocean ocean = Ocean.at(hit.getBlockPos().getX());
            if (ocean == null || !palm(ocean, hit.getBlockPos())) {
                return ActionResult.PASS;
            }
            lays(p, hand, ocean, hit.getPos());
            return ActionResult.SUCCESS;
        });
        ServerTickEvents.END_SERVER_TICK.register(Names::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            // (whatever lies there may be taken up again when the world is next opened)
            ALL.forEach(a -> freed(a.lies));
            ALL.clear();
            SAID.forEach(s -> s.letters.discard());
            SAID.clear();
        });
        ServerEntityEvents.ENTITY_LOAD.register((e, world) -> {
            // what a server left lying about that stopped in the middle of it: letters nobody says, and a thing that could not be taken up
            if (e.getType() == EntityType.TEXT_DISPLAY && e.getCommandTags().contains(LETTERS) && SAID.stream().noneMatch(s -> s.letters == e)) {
                world.getServer().execute(e::discard);
            } else if (e instanceof ItemEntity item && Deep.is(world) && item.hasNoGravity() && Wake.awake(item.getStack()) && ALL.stream().noneMatch(a -> a.lies == e)) {
                freed(item);
            }
        });
    }

    /** Whether this is a spot of the open hand: its hollow, or one of the fingers. */
    public static boolean palm(Ocean ocean, BlockPos pos) {
        int u = pos.getX() - ocean.x() - Sleeper.X - Sleeper.PALM_U, v = pos.getZ() - ocean.z() - Sleeper.Z - Sleeper.PALM_V;
        return Math.abs(u) <= 34 && v >= -34 && v <= 48 && pos.getY() >= Sleeper.BED;
    }

    /** The middle of the hollow, for the checks and for the pictures. */
    public static BlockPos hollow(Ocean ocean) {
        return new BlockPos(ocean.x() + Sleeper.X + Sleeper.PALM_U, Sleeper.BED + 24, ocean.z() + Sleeper.Z + Sleeper.PALM_V + 27);
    }

    private static void freed(ItemEntity e) {
        e.setNoGravity(false);
        e.setPickupDelay(0);
    }

    /** False if he says nothing to it; and why is said to whoever has laid it there. */
    public static boolean lays(ServerPlayerEntity p, Hand hand, Ocean ocean, Vec3d at) {
        ItemStack held = p.getStackInHand(hand);
        String no = !Wake.owns(p, held) || Things.of(p).get(held) == null ? "not_yours" : Wake.memories(held).size() < 3 ? "few" : !ocean.calm ? "lightly" : null;
        if (no != null) {
            p.sendMessage(Text.translatable("message.dreamrift.deep.name." + no), true);
            return false;
        }
        ServerWorld deep = p.getServerWorld();
        ItemEntity lies = new ItemEntity(deep, at.x, at.y + 0.25, at.z, held.copy(), 0.0, 0.0, 0.0);
        lies.setNoGravity(true);
        lies.setPickupDelayInfinite();
        p.setStackInHand(hand, ItemStack.EMPTY);
        ALL.add(new Act(p.getUuid(), lies, ocean, at.add(0.0, 0.25, 0.0)));
        deep.spawnEntity(lies);
        deep.playSound(null, at.x, at.y, at.z, DeepSounds.VELVET.getPlaceSound(), SoundCategory.PLAYERS, 0.8F, 0.8F);
        return true;
    }

    /** Whether something lies in the hand just now. */
    public static boolean busy() {
        return !ALL.isEmpty();
    }

    private static Vec3d lips(Ocean ocean) {
        return Frame.spot(ocean, Frame.FACE, 0.0, 43.0, Sleeper.face(0.0, 43.0, 1.0) + 1.0);
    }

    private static void tick(MinecraftServer server) {
        SAID.removeIf(s -> {
            s.letters.setPosition(s.letters.getX(), s.letters.getY() + 0.02, s.letters.getZ());
            if (s.letters.getWorld().getTime() >= s.till && !s.letters.isRemoved()) {
                s.letters.discard();
            }
            return s.letters.isRemoved();
        });
        if (ALL.isEmpty()) {
            return;
        }
        ServerWorld deep = Deep.world(server);
        for (Iterator<Act> it = ALL.iterator(); it.hasNext();) {
            Act a = it.next();
            if (deep == null || a.lies.isRemoved() || a.lies.getStack().isEmpty()) {
                it.remove();
                continue;
            }
            a.t++;
            // it hovers over the hollow, and goes up and down with his breath
            double up = Math.min(1.0, a.t / 30.0) * 0.55 + 0.12 * Math.sin(a.t * 0.06);
            a.lies.setPosition(a.at.x, a.at.y + up, a.at.z);
            a.lies.setVelocity(Vec3d.ZERO);
            Vec3d lips = lips(a.ocean);
            if (a.t == 12 || a.t == 40 || a.t == 58) {
                deep.playSound(null, lips.x, lips.y, lips.z, DeepSounds.SLEEPER_MUTTER, SoundCategory.NEUTRAL, 5.0F, 0.92F + deep.getRandom().nextFloat() * 0.16F);
            }
            if (a.t > 12 && a.t < SPEAKS_AT && a.t % 3 == 0) {
                deep.spawnParticles(DeepThings.SONG, lips.x + (deep.getRandom().nextDouble() - 0.5) * 16.0, lips.y + 0.5, lips.z + (deep.getRandom().nextDouble() - 0.5) * 2.0, 1, 0.3, 0.2, 0.3, 0.02);
            }
            ServerPlayerEntity who = server.getPlayerManager().getPlayer(a.who);
            if (a.t == SPEAKS_AT && who != null) {
                a.name = Things.of(who).named(who, a.lies.getStack());
                if (a.name != null) {
                    // (the entity shows a copy: it is told that there is something new to see)
                    a.lies.setStack(a.lies.getStack().copy());
                    says(deep, lips, a.name);
                    deep.playSound(null, a.at.x, a.at.y, a.at.z, DeepSounds.THING_NAMED, SoundCategory.PLAYERS, 1.4F, 1.0F);
                }
            }
            if (a.t > SPEAKS_AT && a.t < LASTS - 20 && a.t % 2 == 0) {
                double r = a.t * 0.35;
                deep.spawnParticles(DeepThings.WARM, a.at.x + Math.cos(r) * 0.7, a.at.y + up + 0.2, a.at.z + Math.sin(r) * 0.7, 1, 0.02, 0.05, 0.02, 0.0);
            }
            if (a.t >= LASTS) {
                freed(a.lies);
                if (who != null && who.getWorld() == deep && who.squaredDistanceTo(a.lies) < 48.0 * 48.0) {
                    Vec3d way = who.getEyePos().subtract(a.lies.getPos());
                    a.lies.setVelocity(way.multiply(0.11).add(0.0, 0.10, 0.0));
                    a.lies.velocityModified = true;
                    if (a.name != null) {
                        DeepDeeds.give(who, "true_name");
                        Diver.log(who, "deep_names");
                    }
                }
                it.remove();
            }
        }
    }

    /** What he says stands over his lips for a while, so large that one can read it from his hand. */
    private static void says(ServerWorld deep, Vec3d lips, Memories name) {
        Entity e = EntityType.TEXT_DISPLAY.create(deep);
        if (e == null) {
            return;
        }
        NbtCompound n = new NbtCompound();
        e.writeNbt(n);
        n.putString("text", Text.Serializer.toJson(Text.translatable("name.dreamrift.deep." + name.id()).styled(s -> s.withColor(0xFFE9B8))));
        n.putString("billboard", "center");
        n.putInt("background", 0);
        n.putBoolean("shadow", true);
        n.putFloat("view_range", 4.0F);
        n.put("brightness", brightness());
        n.put("transformation", stands(9.0F));
        e.readNbt(n);
        e.refreshPositionAndAngles(lips.x, lips.y + 7.0, lips.z + 3.0, 0.0F, 0.0F);
        e.addCommandTag(LETTERS);
        SAID.add(new Said(e, deep.getTime() + 120L));
        deep.spawnEntity(e);
    }

    private record Said(Entity letters, long till) {
    }

    private static final List<Said> SAID = new ArrayList<>();

    private static NbtCompound brightness() {
        NbtCompound b = new NbtCompound();
        b.putInt("sky", 15);
        b.putInt("block", 15);
        return b;
    }

    private static NbtCompound stands(float size) {
        NbtCompound t = new NbtCompound();
        t.put("translation", floats(0.0F, 0.0F, 0.0F));
        t.put("left_rotation", floats(0.0F, 0.0F, 0.0F, 1.0F));
        t.put("scale", floats(size, size, size));
        t.put("right_rotation", floats(0.0F, 0.0F, 0.0F, 1.0F));
        return t;
    }

    private static net.minecraft.nbt.NbtList floats(float... all) {
        net.minecraft.nbt.NbtList l = new net.minecraft.nbt.NbtList();
        for (float f : all) {
            l.add(net.minecraft.nbt.NbtFloat.of(f));
        }
        return l;
    }
}
