package com.windykindy49.dreamrift.deep.wakeful;

import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.wakeful.Wake.Kind;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** The ways one goes in what one wears: how far, over what, in what, and what the things worn make of it. */
public final class Ways {
    private static final UUID LIGHTER = UUID.fromString("5f1f4f7e-6a8e-4b53-9f0a-6d5b1d0f7a31");

    private static final class Trace {
        private Vec3d was;
        private String world = "";
        private float health = 20.0F;
        private double walked, climbed, ridden, swum, sands, ice, flown;
        private long night = -1L;
        private int beat, stared;
    }

    private static final Map<UUID, Trace> ALL = new HashMap<>();

    private Ways() {
    }

    static void leave() {
        ALL.clear();
    }

    static void gone(ServerPlayerEntity player) {
        ALL.remove(player.getUuid());
    }

    private static boolean any(ServerPlayerEntity p) {
        for (int i = 0; i < p.getInventory().size(); i++) {
            if (Wake.awake(p.getInventory().getStack(i))) {
                return true;
            }
        }
        return false;
    }

    static void tick(MinecraftServer server) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            Trace t = ALL.get(p.getUuid());
            if (t == null) {
                if ((server.getTicks() + p.getId()) % 20 == 0 && any(p)) {
                    ALL.put(p.getUuid(), new Trace());
                }
                continue;
            }
            if ((server.getTicks() + p.getId()) % 400 == 0) {
                Things.of(p).save();
                if (!any(p)) {
                    ALL.remove(p.getUuid());
                    lighter(p, 0.0);
                    continue;
                }
            }
            if (p.isAlive() && !p.isSpectator()) {
                tick(p, t);
            }
        }
    }

    private static ItemStack worn(LivingEntity p, EquipmentSlot slot) {
        return p.getEquippedStack(slot);
    }

    private static void tick(ServerPlayerEntity p, Trace t) {
        Vec3d at = p.getPos();
        String world = Things.world(p);
        Vec3d d = t.was == null || !world.equals(t.world) ? Vec3d.ZERO : at.subtract(t.was);
        t.was = at;
        t.world = world;
        double far = d.length(), flat = d.horizontalLength();
        ItemStack legs = worn(p, EquipmentSlot.LEGS), boots = worn(p, EquipmentSlot.FEET), chest = worn(p, EquipmentSlot.CHEST), head = worn(p, EquipmentSlot.HEAD);
        BlockState under = p.getSteppingBlockState();
        // (a leap from one end of the world to another is not a walk)
        if (far > 0.001 && far < 8.0) {
            if (p.hasVehicle()) {
                t.ridden += flat;
            } else if (p.isFallFlying()) {
                t.flown += far;
            } else if (p.isTouchingWater()) {
                t.swum += far;
            } else if (p.isClimbing() && d.y > 0.0) {
                t.climbed += d.y;
            } else if (p.isOnGround()) {
                t.walked += flat;
                if (under.isIn(BlockTags.SAND) || under.isIn(BlockTags.SOUL_SPEED_BLOCKS)) {
                    t.sands += flat;
                } else if (under.isIn(BlockTags.ICE)) {
                    t.ice += flat;
                }
            }
        }
        if (p.age % 20 == 0) {
            int walked = (int)t.walked, climbed = (int)t.climbed, ridden = (int)t.ridden, swum = (int)t.swum, sands = (int)t.sands, ice = (int)t.ice, flown = (int)t.flown;
            t.walked -= walked;
            t.climbed -= climbed;
            t.ridden -= ridden;
            t.swum -= swum;
            t.sands -= sands;
            t.ice -= ice;
            t.flown -= flown;
            Things.lived(p, legs, "walked", walked, walked + walked / 4);
            Things.lived(p, legs, "climbed", climbed, climbed * 10);
            Things.lived(p, legs, "ridden", ridden, ridden);
            Things.lived(p, legs, "swum", swum, swum * 4);
            Things.lived(p, boots, "sands", sands, 0);
            Things.lived(p, boots, "ice", ice, 0);
            Things.lived(p, boots, null, 0, walked + walked / 4);
            Things.lived(p, chest, "flown", Kind.of(chest) == Kind.ELYTRA ? flown : 0, Kind.of(chest) == Kind.ELYTRA ? flown * 2 : 0);
            seconds(p, t, head, chest);
            for (int i = 0; i < p.getInventory().size(); i++) {
                Things.about(p, p.getInventory().getStack(i));
            }
        }
        // whoever was all but dead a moment ago, and lives
        if (t.health > 2.0F && p.getHealth() <= 2.0F) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                Things.lived(p, worn(p, slot), slot == EquipmentSlot.CHEST ? "saved" : null, slot == EquipmentSlot.CHEST ? 1 : 0, 300);
                Things.place(p, worn(p, slot), "close");
            }
            Things.place(p, p.getMainHandStack(), "close");
        }
        t.health = p.getHealth();
        // fire goes out twice as fast on a breastplate that has burnt often
        if (p.getFireTicks() > 1 && p.age % 2 == 0 && Wake.has(p, chest, "fire")) {
            p.setFireTicks(p.getFireTicks() - 1);
        }
        if (p.age % 5 == 0) {
            double quicker = (under.isOf(Blocks.DIRT_PATH) && (Wake.has(p, p.getMainHandStack(), "path") || Wake.has(p, p.getOffHandStack(), "path")) ? Worth.PATH / 100.0 : 0.0)
                + ((under.isIn(BlockTags.SAND) || under.isIn(BlockTags.SOUL_SPEED_BLOCKS)) && Wake.has(p, boots, "sands") ? Worth.SANDS / 100.0 : 0.0);
            lighter(p, quicker);
        }
        if (t.beat > 0) {
            t.beat--;
        }
        if (t.stared > 0) {
            t.stared--;
        }
    }

    private static void seconds(ServerPlayerEntity p, Trace t, ItemStack head, ItemStack chest) {
        Things.lived(p, head, "under", p.isSubmergedIn(FluidTags.WATER) ? 1 : 0, p.isSubmergedIn(FluidTags.WATER) ? 8 : 0);
        if (Kind.of(chest) == Kind.CHEST) {
            Things.lived(p, chest, "burnt", p.isOnFire() ? 1 : 0, p.isOnFire() ? 20 : 0);
            Things.lived(p, chest, "poisoned", p.hasStatusEffect(StatusEffects.POISON) ? 1 : 0, p.hasStatusEffect(StatusEffects.POISON) ? 20 : 0);
        }
        // a night by one's own bed
        BlockPos bed = p.getSpawnPointPosition();
        if (bed != null && p.getSpawnPointDimension() == p.getWorld().getRegistryKey() && bed.isWithinDistance(p.getPos(), 16.0)) {
            long day = p.getServer().getOverworld().getTimeOfDay() / 24000L;
            boolean new_ = t.night >= 0L && day > t.night;
            for (int i = 0; i < p.getInventory().size(); i++) {
                ItemStack s = p.getInventory().getStack(i);
                if (new_) {
                    Things.lived(p, s, "home", 1, 50);
                }
                if (s.isDamaged() && p.getServer().getTicks() / 20 % Math.max(1, Worth.HOME) == 0 && Wake.has(p, s, "home")) {
                    s.setDamage(s.getDamage() - 1);
                }
            }
            t.night = day;
        } else {
            t.night = -1L;
        }
    }

    private static void lighter(ServerPlayerEntity p, double by) {
        EntityAttributeInstance speed = p.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        EntityAttributeModifier has = speed.getModifier(LIGHTER);
        if ((has == null ? 0.0 : has.getValue()) != by) {
            speed.removeModifier(LIGHTER);
            if (by > 0.0) {
                speed.addTemporaryModifier(new EntityAttributeModifier(LIGHTER, "Deep sleep: a way it knows", by, EntityAttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
    }

    // ---- asked on both sides, or by whoever moves
    /** How far one falls as far as harm goes. */
    public static float falls(LivingEntity who, float far) {
        if (who instanceof PlayerEntity p && far > 3.0F) {
            ItemStack boots = worn(p, EquipmentSlot.FEET);
            if (p instanceof ServerPlayerEntity sp && !p.isCreative()) {
                Things.lived(sp, boots, "fallen", (int)far, 30 + (int)far * 8);
                if (far > 18.0F) {
                    Things.place(sp, boots, "fell");
                }
            }
            return Wake.has(p, boots, "falls") ? far - Worth.FALLS : far;
        }
        return far;
    }

    public static float tires(PlayerEntity p, float by) {
        return p.isSprinting() && !p.isTouchingWater() && Wake.has(p, worn(p, EquipmentSlot.LEGS), "road") ? by * (1.0F - Worth.ROAD / 100.0F) : by;
    }

    public static double climbs(LivingEntity who, double up) {
        return up > 0.0 && who instanceof PlayerEntity p && Wake.has(p, worn(p, EquipmentSlot.LEGS), "ladder") ? up * (1.0 + Worth.LADDER / 100.0) : up;
    }

    public static float swims(LivingEntity who, float push) {
        if (!(who instanceof PlayerEntity p)) {
            return push;
        }
        return push * (1.0F + (Wake.has(p, worn(p, EquipmentSlot.LEGS), "current") ? Worth.CURRENT / 100.0F : 0.0F)
            + (Wake.has(p, p.getMainHandStack(), "tide") || Wake.has(p, p.getOffHandStack(), "tide") ? Worth.TIDE / 100.0F : 0.0F));
    }

    public static float slips(LivingEntity who, float slippery) {
        return slippery > 0.6F && who instanceof PlayerEntity p && Wake.has(p, worn(p, EquipmentSlot.FEET), "ice") ? 0.6F : slippery;
    }

    /** Whether sand of souls does not hold these boots. */
    public static boolean treads(LivingEntity who) {
        return who instanceof PlayerEntity p && Wake.has(p, worn(p, EquipmentSlot.FEET), "sands");
    }

    /** One tick under water: every third of them costs a helmet that knows it no air. */
    public static int breathes(LivingEntity who, int was, int left) {
        return left < was && who instanceof PlayerEntity p && Wake.has(p, worn(p, EquipmentSlot.HEAD), "breath") && p.age % (100 + Math.max(1, Worth.BREATH)) < Worth.BREATH ? was : left;
    }

    /** An enderman feels itself looked at. False if a helmet knows how to look past it. */
    public static boolean stared(PlayerEntity p, EndermanEntity by) {
        ItemStack head = worn(p, EquipmentSlot.HEAD);
        if (p instanceof ServerPlayerEntity sp && Wake.awake(head)) {
            Trace t = ALL.get(p.getUuid());
            if (t != null && t.stared == 0) {
                t.stared = 100;
                Things.lived(sp, head, "gazes", 1, 100);
            }
        }
        return !Wake.has(p, head, "gaze");
    }

    /** A rocket has carried one on. */
    static void rocket(ServerPlayerEntity p) {
        ItemStack wings = worn(p, EquipmentSlot.CHEST);
        if (Kind.of(wings) == Kind.ELYTRA) {
            Things.lived(p, wings, "rockets", 1, 60);
        }
    }

    /** One beats one's wings: once in a while that carries one on as a rocket would. */
    public static boolean beats(ServerPlayerEntity p) {
        if (p.isOnGround() && !p.isFallFlying()) {
            return p.isSneaking() && Named.soars(p);
        }
        Trace t = ALL.computeIfAbsent(p.getUuid(), k -> new Trace());
        if (!p.isFallFlying() || t.beat > 0 || !Wake.has(p, worn(p, EquipmentSlot.CHEST), "wingbeat")) {
            return false;
        }
        t.beat = Worth.WINGBEAT * 20;
        Vec3d look = p.getRotationVec(1.0F), v = p.getVelocity();
        p.setVelocity(v.multiply(0.6).add(look.multiply(0.95)).add(0.0, 0.28, 0.0));
        p.velocityModified = true;
        p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), DeepSounds.WINGBEAT, SoundCategory.PLAYERS, 0.9F, 1.0F);
        return true;
    }

    /** For the checks: how many ticks one's wings have to rest yet. */
    public static int rests(ServerPlayerEntity p) {
        Trace t = ALL.get(p.getUuid());
        return t == null ? 0 : t.beat;
    }

    /** For the checks: from now on this one is followed. */
    public static void follow(ServerPlayerEntity p) {
        ALL.computeIfAbsent(p.getUuid(), k -> new Trace());
    }
}
