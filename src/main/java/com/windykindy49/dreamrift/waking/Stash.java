package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.Dreamrift;
import java.lang.reflect.Method;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * Everything that is really a dreamer's, put by for as long as a false morning lasts: what they carried in the dream, the chest of the End, their
 * experience, what works in their blood, how whole and how fed they are, where they would come back to life. In the false morning they have copies;
 * when it is over, whichever way it ends, this is given back to the last thing, and of the copies nothing is left.
 */
public final class Stash {
    private Stash() {
    }

    public static NbtCompound take(ServerPlayerEntity p) {
        NbtCompound n = new NbtCompound();
        n.put("inventory", p.getInventory().writeNbt(new NbtList()));
        n.putInt("slot", p.getInventory().selectedSlot);
        n.put("ender", p.getEnderChestInventory().toNbtList());
        n.putInt("level", p.experienceLevel);
        n.putFloat("progress", p.experienceProgress);
        n.putInt("experience", p.totalExperience);
        n.putInt("score", p.getScore());
        NbtList effects = new NbtList();
        for (StatusEffectInstance e : p.getStatusEffects()) {
            effects.add(e.writeNbt(new NbtCompound()));
        }
        n.put("effects", effects);
        n.putFloat("health", p.getHealth());
        n.putFloat("absorption", p.getAbsorptionAmount());
        n.putInt("food", p.getHungerManager().getFoodLevel());
        n.putFloat("saturation", p.getHungerManager().getSaturationLevel());
        n.putFloat("exhaustion", p.getHungerManager().getExhaustion());
        if (p.getSpawnPointPosition() != null) {
            n.put("spawn", NbtHelper.fromBlockPos(p.getSpawnPointPosition()));
            n.putString("spawnWorld", p.getSpawnPointDimension().getValue().toString());
            n.putFloat("spawnAngle", p.getSpawnAngle());
            n.putBoolean("spawnForced", p.isSpawnForced());
        }
        NbtCompound worn = Trinkets.write(p);
        if (worn != null) {
            n.put("trinkets", worn);
        }
        return n;
    }

    public static void give(ServerPlayerEntity p, NbtCompound n) {
        p.getInventory().clear();
        p.getInventory().readNbt(n.getList("inventory", NbtElement.COMPOUND_TYPE).copy());
        p.getInventory().selectedSlot = Math.max(0, Math.min(8, n.getInt("slot")));
        p.getEnderChestInventory().readNbtList(n.getList("ender", NbtElement.COMPOUND_TYPE).copy());
        p.experienceProgress = n.getFloat("progress");
        p.totalExperience = n.getInt("experience");
        p.setExperienceLevel(n.getInt("level"));
        p.setScore(n.getInt("score"));
        p.clearStatusEffects();
        for (NbtElement e : n.getList("effects", NbtElement.COMPOUND_TYPE)) {
            StatusEffectInstance effect = StatusEffectInstance.fromNbt((NbtCompound)e);
            if (effect != null) {
                p.addStatusEffect(effect);
            }
        }
        p.setHealth(Math.max(1.0F, n.getFloat("health")));
        p.setAbsorptionAmount(n.getFloat("absorption"));
        p.getHungerManager().setFoodLevel(n.getInt("food"));
        p.getHungerManager().setSaturationLevel(n.getFloat("saturation"));
        p.getHungerManager().setExhaustion(n.getFloat("exhaustion"));
        p.extinguish();
        if (n.contains("spawn")) {
            p.setSpawnPoint(RegistryKey.of(RegistryKeys.WORLD, new Identifier(n.getString("spawnWorld"))), NbtHelper.toBlockPos(n.getCompound("spawn")), n.getFloat("spawnAngle"), n.getBoolean("spawnForced"), false);
        } else {
            p.setSpawnPoint(net.minecraft.world.World.OVERWORLD, null, 0.0F, false, false);
        }
        if (n.contains("trinkets")) {
            Trinkets.read(p, n.getCompound("trinkets"));
        }
        p.playerScreenHandler.syncState();
    }

    /** What the mod of the same name keeps on a player outside their pockets. It is asked by name, so that nothing here needs it. */
    private static final class Trinkets {
        private static boolean looked;
        private static Method find, write, read;

        private static Object worn(ServerPlayerEntity p) throws ReflectiveOperationException {
            if (!looked) {
                looked = true;
                if (FabricLoader.getInstance().isModLoaded("trinkets")) {
                    find = Class.forName("dev.emi.trinkets.api.TrinketsApi").getMethod("getTrinketComponent", LivingEntity.class);
                    Class<?> component = Class.forName("dev.emi.trinkets.api.TrinketComponent");
                    write = component.getMethod("writeToNbt", NbtCompound.class);
                    read = component.getMethod("readFromNbt", NbtCompound.class);
                }
            }
            return find == null ? null : ((Optional<?>)find.invoke(null, p)).orElse(null);
        }

        static NbtCompound write(ServerPlayerEntity p) {
            try {
                Object worn = worn(p);
                if (worn != null) {
                    NbtCompound n = new NbtCompound();
                    write.invoke(worn, n);
                    return n;
                }
            } catch (ReflectiveOperationException | LinkageError e) {
                Dreamrift.LOG.warn("The trinkets of {} could not be put by for a false morning", p.getGameProfile().getName(), e);
            }
            return null;
        }

        static void read(ServerPlayerEntity p, NbtCompound n) {
            try {
                Object worn = worn(p);
                if (worn != null) {
                    read.invoke(worn, n.copy());
                }
            } catch (ReflectiveOperationException | LinkageError e) {
                Dreamrift.LOG.warn("The trinkets of {} could not be given back after a false morning", p.getGameProfile().getName(), e);
            }
        }
    }
}
