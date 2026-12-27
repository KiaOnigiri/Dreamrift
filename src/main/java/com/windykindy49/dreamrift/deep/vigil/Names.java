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
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * True names. A thing that has three memories is laid in his open hand, while he sleeps soundly. He mutters; out of his lips come letters, and stand together, and are what the thing is called; and it floats
 * back to whoever laid it there.
 */
public final class Names {
    /** How long it lies in the hand, in ticks. */
    public static int LASTS = 130;
    private static final int SPEAKS_AT = 72;
    /** The word needs so long from his lips to his hand, and then stands there so long; and from no farther off than so many blocks one hears him mutter, wherever one is by his hand. */
    private static final int COMES = 46, STANDS = 110, HEARD = 40;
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
            s.t++;
            double k = MathHelper.clamp(s.t / (double)COMES, 0.0, 1.0), on = k * k * (3.0 - 2.0 * k);
            Vec3d at = s.from.lerp(s.to, on).add(0.0, Math.sin(on * Math.PI) * 9.0 + Math.max(0, s.t - COMES) * 0.008, 0.0);
            s.letters.setPosition(at);
            if (k < 1.0 && s.letters.getWorld() instanceof ServerWorld deep) {
                far(deep, DeepThings.SONG, at, 0.5);
            }
            if (s.t >= COMES + STANDS && !s.letters.isRemoved()) {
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
                mutters(deep, lips, 0.92F + deep.getRandom().nextFloat() * 0.16F);
            }
            if (a.t > 12 && a.t < SPEAKS_AT && a.t % 3 == 0) {
                far(deep, DeepThings.SONG, lips.add((deep.getRandom().nextDouble() - 0.5) * 16.0, 0.5, (deep.getRandom().nextDouble() - 0.5) * 2.0), 0.3);
            }
            ServerPlayerEntity who = server.getPlayerManager().getPlayer(a.who);
            if (a.t == SPEAKS_AT && who != null) {
                a.name = Things.of(who).named(who, a.lies.getStack());
                if (a.name != null) {
                    // (the entity shows a copy: it is told that there is something new to see)
                    a.lies.setStack(a.lies.getStack().copy());
                    says(deep, within(deep, a.at, lips), a.at, a.name);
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

    /** On the way from somebody to something far off: the farthest spot of it that whoever stands there is still shown. */
    private static Vec3d within(ServerWorld deep, Vec3d from, Vec3d far) {
        double most = Math.max(24.0, (deep.getServer().getPlayerManager().getViewDistance() - 2) * 16.0), is = Math.hypot(far.x - from.x, far.z - from.z);
        return is <= most ? far : from.lerp(far, most / is);
    }

    /** His lips are a hundred blocks from his hand: whoever stands there hears him from that side, and as if he were not so far away. */
    private static void mutters(ServerWorld deep, Vec3d lips, float pitch) {
        for (ServerPlayerEntity p : deep.getPlayers()) {
            double is = p.getEyePos().distanceTo(lips);
            if (is < 160.0) {
                Vec3d at = is <= HEARD ? lips : p.getEyePos().lerp(lips, HEARD / is);
                p.networkHandler.sendPacket(new PlaySoundS2CPacket(Registries.SOUND_EVENT.getEntry(DeepSounds.SLEEPER_MUTTER), SoundCategory.NEUTRAL, at.x, at.y, at.z, 5.0F, pitch, deep.getRandom().nextLong()));
            }
        }
    }

    /** Something small in the air that is seen from far away as well. */
    private static void far(ServerWorld deep, ParticleEffect what, Vec3d at, double wide) {
        for (ServerPlayerEntity p : deep.getPlayers()) {
            deep.spawnParticles(p, what, true, at.x, at.y, at.z, 1, wide, wide * 0.6, wide, 0.02);
        }
    }

    /** What he says comes out of his lips, goes over to his hand, and stands there for a while over the thing whose name it is. */
    private static void says(ServerWorld deep, Vec3d lips, Vec3d hand, Memories name) {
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
        n.put("transformation", stands(3.0F));
        e.readNbt(n);
        // (it stands on that side of the thing where he lies, a little over it)
        Vec3d way = lips.subtract(hand).multiply(1.0, 0.0, 1.0).normalize(), to = hand.add(way.multiply(5.0)).add(0.0, 4.5, 0.0);
        e.refreshPositionAndAngles(lips.x, lips.y + 1.0, lips.z, 0.0F, 0.0F);
        e.addCommandTag(LETTERS);
        SAID.add(new Said(e, e.getPos(), to));
        deep.spawnEntity(e);
    }

    /** A word on its way, and then where it was to go. */
    private static final class Said {
        final Entity letters;
        final Vec3d from, to;
        int t;

        Said(Entity letters, Vec3d from, Vec3d to) {
            this.letters = letters;
            this.from = from;
            this.to = to;
        }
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
