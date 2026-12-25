package com.windykindy49.dreamrift.waking;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

/**
 * In whose skin a dreamer is. In the sixth morning it is not one's own: one is as large as one's cat, sees from where it sees, leaps as it leaps and has no hands. Both the server and
 * the games of those who see one there know of it; nothing of it is ever written down, and with the morning it is over.
 */
public final class Beast {
    /** How wide and how tall it is, how high its eyes are, how it leaps (a man: 0.42), and how fast it goes for each step of a man. */
    public enum Kind {
        CAT(0.55F, 0.6F, 0.44F, 0.54F, 0.12), DOG(0.6F, 0.8F, 0.66F, 0.46F, 0.12), PARROT(0.45F, 0.7F, 0.56F, 0.44F, 0.0), MOUSE(0.35F, 0.3F, 0.2F, 0.43F, -0.06);

        public final float wide, tall, eye, leap;
        final double haste;

        Kind(float wide, float tall, float eye, float leap, double haste) {
            this.wide = wide;
            this.tall = tall;
            this.eye = eye;
            this.leap = leap;
            this.haste = haste;
        }
    }

    /** What it is, how it looks (as its own record in the world has it), and whether it has the key between its teeth. */
    public record Shape(Kind kind, NbtCompound looks, boolean key) {
        EntityDimensions size() {
            return EntityDimensions.changing(this.kind.wide, this.kind.tall);
        }
    }

    private static final Map<UUID, Shape> HERE = new ConcurrentHashMap<>();
    /** The same as the game of whoever plays here knows it. */
    public static final Map<UUID, Shape> SEEN = new ConcurrentHashMap<>();
    private static final UUID HASTE = UUID.fromString("5b0c8f0e-6a2d-4a52-9a8e-0f1f6d3c2b61");

    private Beast() {
    }

    /** The shape this one is in, or null: their own. */
    public static Shape of(Entity e) {
        if (HERE.isEmpty() && SEEN.isEmpty() || !(e instanceof PlayerEntity) || e.getWorld() == null) {
            return null;
        }
        return (e.getWorld().isClient() ? SEEN : HERE).get(e.getUuid());
    }

    /** From now on this one is so. */
    static void turn(ServerPlayerEntity p, Shape shape) {
        HERE.put(p.getUuid(), shape);
        p.calculateDimensions();
        EntityAttributeInstance speed = p.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(HASTE);
            if (shape.kind.haste != 0.0) {
                speed.addTemporaryModifier(new EntityAttributeModifier(HASTE, "dreamrift beast", shape.kind.haste, EntityAttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
        tell(p);
    }

    /** And from now on oneself again. */
    static void back(ServerPlayerEntity p) {
        if (HERE.remove(p.getUuid()) == null) {
            return;
        }
        EntityAttributeInstance speed = p.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(HASTE);
        }
        p.calculateDimensions();
        tell(p);
    }

    /** Tells everybody who dreams this what this one is. */
    static void tell(ServerPlayerEntity whom) {
        for (ServerPlayerEntity p : whom.getServer().getPlayerManager().getPlayerList()) {
            if (p == whom || WakingWorld.is(p.getWorld())) {
                tell(p, whom);
            }
        }
    }

    static void tell(ServerPlayerEntity to, ServerPlayerEntity whom) {
        Shape s = HERE.get(whom.getUuid());
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeUuid(whom.getUuid());
        buf.writeBoolean(s != null);
        if (s != null) {
            buf.writeEnumConstant(s.kind);
            buf.writeNbt(s.looks);
            buf.writeBoolean(s.key);
        }
        WakingNet.send(to, WakingNet.BEAST, buf);
    }

    /** Nobody keeps a strange skin who is not where it was given to them. */
    static void tick(MinecraftServer server) {
        if (HERE.isEmpty() || server.getTicks() % 10 != 3) {
            return;
        }
        for (UUID id : HERE.keySet()) {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(id);
            if (p == null) {
                HERE.remove(id);
            } else if (!WakingWorld.is(p.getWorld())) {
                back(p);
            }
        }
    }

    static void forget() {
        HERE.clear();
    }

    /** What it says. */
    static SoundEvent voice(Kind kind) {
        return switch (kind) {
            case CAT -> SoundEvents.ENTITY_CAT_AMBIENT;
            case DOG -> SoundEvents.ENTITY_WOLF_AMBIENT;
            case PARROT -> SoundEvents.ENTITY_PARROT_AMBIENT;
            case MOUSE -> WakingThings.SQUEAK;
        };
    }

    /** What it says when it is content. */
    static SoundEvent content(Kind kind) {
        return switch (kind) {
            case CAT -> SoundEvents.ENTITY_CAT_PURR;
            case DOG -> SoundEvents.ENTITY_WOLF_PANT;
            case PARROT -> SoundEvents.ENTITY_PARROT_AMBIENT;
            case MOUSE -> WakingThings.SQUEAK;
        };
    }

    static void say(ServerWorld w, ServerPlayerEntity p, SoundEvent what, float volume) {
        w.playSound(null, p.getX(), p.getEyeY(), p.getZ(), what, p.getSoundCategory(), volume, 0.95F + w.random.nextFloat() * 0.1F);
    }
}
