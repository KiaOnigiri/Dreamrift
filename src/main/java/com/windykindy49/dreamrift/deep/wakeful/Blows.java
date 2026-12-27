package com.windykindy49.dreamrift.deep.wakeful;

import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.wakeful.Wake.Kind;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Blows given and taken: what a woken weapon makes of them, what armour lets through, and what either has lived through by them. */
public final class Blows {
    /** Till when a blow answers the one a shield has caught, by the clock of the server. */
    private static final Map<UUID, Integer> ANSWERS = new HashMap<>();
    /** When each last had a second of poison spared. */
    private static final Map<UUID, Integer> SPARED = new HashMap<>();

    private Blows() {
    }

    static void init() {
        ServerLivingEntityEvents.AFTER_DEATH.register(Blows::killed);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((who, source, amount) -> !(who instanceof ServerPlayerEntity p) || !spared(p, source, amount));
    }

    static void leave() {
        ANSWERS.clear();
        SPARED.clear();
    }

    /** Every blow passes here before it lands. */
    public static float passes(LivingEntity target, DamageSource source, float amount) {
        if (target.getWorld().isClient() || amount <= 0.0F || target.isDead()) {
            return amount;
        }
        if (source.getAttacker() instanceof ServerPlayerEntity by && by != target && !Named.busy()) {
            amount = given(by, target, source, amount);
            Named.struck(by, target, source, amount);
        }
        return target instanceof ServerPlayerEntity player ? taken(player, source, amount) : amount;
    }

    /** What it was struck with: what is in the hand, or what it was shot from. */
    static ItemStack weapon(ServerPlayerEntity by, DamageSource source) {
        if (source.getSource() == by) {
            ItemStack held = by.getMainHandStack();
            Kind kind = Wake.awake(held) ? Kind.of(held) : null;
            return kind != null && kind.strikes() ? held : ItemStack.EMPTY;
        }
        return source.getSource() instanceof PersistentProjectileEntity shot ? Shots.weapon(shot) : ItemStack.EMPTY;
    }

    static boolean undead(LivingEntity e) {
        return e.getGroup() == EntityGroup.UNDEAD;
    }

    static boolean crawls(LivingEntity e) {
        return e.getGroup() == EntityGroup.ARTHROPOD;
    }

    static boolean raids(LivingEntity e) {
        return e.getGroup() == EntityGroup.ILLAGER || e.getType().isIn(EntityTypeTags.RAIDERS);
    }

    /** Something bad out of a dream, but none of the great ones. */
    static boolean nightmare(ServerPlayerEntity by, LivingEntity e) {
        return e instanceof Monster && e.canUsePortals() && e.getMaxHealth() < 200.0F && SleepManager.isAsleep(by);
    }

    static boolean night(World world) {
        return world.getRegistryKey() == World.OVERWORLD && world.isNight();
    }

    private static int crowd(ServerPlayerEntity by) {
        return by.getWorld().getEntitiesByClass(LivingEntity.class, by.getBoundingBox().expand(6.0), e -> e != by && e.isAlive() && e instanceof Monster).size();
    }

    private static float given(ServerPlayerEntity by, LivingEntity target, DamageSource source, float amount) {
        ItemStack w = weapon(by, source);
        float k = 1.0F;
        boolean hand = source.getSource() == by;
        Integer answers = ANSWERS.get(by.getUuid());
        if (hand && answers != null && answers >= by.getServer().getTicks()) {
            k += Worth.ANSWER / 100.0F;
        }
        if (Wake.awake(w)) {
            boolean fresh = target.hurtTime <= 0;
            k += more(by, target, w, "undead", undead(target), Worth.UNDEAD) + more(by, target, w, "crawlers", crawls(target), Worth.CRAWLERS) + more(by, target, w, "raiders", raids(target), Worth.RAIDERS)
                + more(by, target, w, "brink", by.getHealth() <= 6.0F, Worth.BRINK) + more(by, target, w, "first", target.getHealth() >= target.getMaxHealth(), Worth.FIRST)
                + more(by, target, w, "night", night(by.getWorld()), Worth.NIGHT) + more(by, target, w, "nightmares", nightmare(by, target), Worth.NIGHTMARES)
                + more(by, target, w, "storm", by.getWorld().hasRain(target.getBlockPos()) || by.getWorld().isThundering(), Worth.STORM);
            if (Wake.has(by, w, "crowd")) {
                k += Math.min(4, crowd(by)) * Worth.CROWD / 100.0F;
            }
            if (source.getSource() instanceof PersistentProjectileEntity shot) {
                Named.hit(by, target, shot, w);
                double far = Shots.far(shot, target);
                boolean flies = !target.isOnGround() && !target.isTouchingWater() && !target.hasVehicle();
                k += more(by, target, w, "far", far >= 20.0, Worth.FAR) + more(by, target, w, "wings", flies, Worth.WINGS);
                if (fresh) {
                    Things.lived(by, w, "far", far >= 25.0 ? 1 : 0, 0);
                    Things.lived(by, w, "wings", flies ? 1 : 0, 60);
                }
            } else if (fresh) {
                Things.lived(by, w, "first", target.getHealth() >= target.getMaxHealth() ? 1 : 0, 10);
            }
            if (target instanceof CreeperEntity creeper && Wake.has(by, w, "fuse")) {
                ((com.windykindy49.dreamrift.mixin.deep.FuseAccessor)creeper).dreamrift$fuse(0);
                creeper.setFuseSpeed(-1);
            }
        }
        return amount * k;
    }

    private static float more(ServerPlayerEntity by, LivingEntity target, ItemStack w, String memory, boolean when, int hundredths) {
        return when && Wake.has(by, w, memory) ? hundredths / 100.0F : 0.0F;
    }

    static void answers(ServerPlayerEntity player) {
        ANSWERS.put(player.getUuid(), player.getServer().getTicks() + Worth.ANSWERS_FOR);
    }

    static boolean answering(ServerPlayerEntity player) {
        return ANSWERS.getOrDefault(player.getUuid(), -1) >= player.getServer().getTicks();
    }

    // ---- taken
    private static final EquipmentSlot[] WORN = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /** Of whom this piece has had the most blows; empty if of nobody yet. */
    static String worst(ServerPlayerEntity player, ItemStack stack) {
        Things.Thing t = Things.of(player).get(stack);
        String worst = "";
        int most = 0;
        if (t != null) {
            for (Map.Entry<String, Integer> e : t.lived.entrySet()) {
                if (e.getKey().startsWith("by.") && e.getValue() > most) {
                    most = e.getValue();
                    worst = e.getKey().substring(3);
                }
            }
        }
        return worst;
    }

    private static float taken(ServerPlayerEntity p, DamageSource source, float amount) {
        float k = 1.0F;
        boolean grudge = false, fresh = p.hurtTime <= 0;
        LivingEntity by = source.getAttacker() instanceof LivingEntity e && e != p ? e : null;
        String kind = by == null ? "" : Registries.ENTITY_TYPE.getId(by.getType()).toString();
        boolean shot = source.isIn(DamageTypeTags.IS_PROJECTILE);
        for (EquipmentSlot slot : WORN) {
            ItemStack a = p.getEquippedStack(slot);
            if (!Wake.awake(a)) {
                continue;
            }
            if (by != null) {
                if (fresh) {
                    Things.lived(p, a, "hurt", 1, 50);
                    Things.lived(p, a, "by." + kind, 1, 0);
                }
                grudge |= Wake.has(p, a, "grudge") && worst(p, a).equals(kind);
            }
            if (shot && slot == EquipmentSlot.HEAD) {
                if (fresh) {
                    Things.lived(p, a, "shot", 1, 0);
                }
                k -= Wake.has(p, a, "whistle") ? Worth.WHISTLE / 100.0F : 0.0F;
            }
            if (slot == EquipmentSlot.CHEST) {
                k -= p.getHealth() <= 6.0F && Wake.has(p, a, "fear") ? Worth.FEAR / 100.0F : 0.0F;
                if (source.isOf(DamageTypes.FLY_INTO_WALL)) {
                    if (fresh) {
                        Things.lived(p, a, "crashes", 1, 200);
                    }
                    k -= Wake.has(p, a, "wall") ? Worth.WALL / 100.0F : 0.0F;
                }
            }
            k -= slot == EquipmentSlot.LEGS && p.hasVehicle() && Wake.has(p, a, "saddle") ? Worth.SADDLE / 100.0F : 0.0F;
        }
        k -= grudge ? Worth.GRUDGE / 100.0F : 0.0F;
        k -= source.isIn(DamageTypeTags.IS_FIRE) && Wake.has(p, p.getMainHandStack(), "lava") ? Worth.LAVA / 100.0F : 0.0F;
        return amount * Math.max(0.2F, k);
    }

    /** What does not reach one at all: hot stone under boots that know it, every other second of poison. */
    private static boolean spared(ServerPlayerEntity p, DamageSource source, float amount) {
        if (source.isOf(DamageTypes.HOT_FLOOR)) {
            ItemStack boots = p.getEquippedStack(EquipmentSlot.FEET);
            if (p.hurtTime <= 0) {
                Things.lived(p, boots, "embers", 1, 20);
            }
            return Wake.has(p, boots, "embers");
        }
        if (source.isOf(DamageTypes.MAGIC) && source.getAttacker() == null && amount <= 1.0F && p.hasStatusEffect(StatusEffects.POISON) && Wake.has(p, p.getEquippedStack(EquipmentSlot.CHEST), "poison")) {
            int now = p.getServer().getTicks();
            if (now - SPARED.getOrDefault(p.getUuid(), -1000) > 40) {
                SPARED.put(p.getUuid(), now);
                return true;
            }
            SPARED.remove(p.getUuid());
        }
        return false;
    }

    // ---- killed
    private static void killed(LivingEntity e, DamageSource source) {
        if (!(source.getAttacker() instanceof ServerPlayerEntity by) || by == e) {
            return;
        }
        ItemStack w = weapon(by, source);
        if (!Wake.awake(w)) {
            return;
        }
        ServerWorld world = by.getServerWorld();
        boolean foe = e instanceof Monster;
        Things.lived(by, w, "undead", undead(e) ? 1 : 0, foe ? 100 : 50);
        Things.lived(by, w, "crawlers", crawls(e) ? 1 : 0, 0);
        Things.lived(by, w, "raiders", raids(e) ? 1 : 0, 0);
        Things.lived(by, w, "creepers", e instanceof CreeperEntity ? 1 : 0, 0);
        Things.lived(by, w, "brink", by.getHealth() <= 6.0F ? 1 : 0, 0);
        Things.lived(by, w, "crowd", foe && crowd(by) >= 3 ? 1 : 0, 0);
        Things.lived(by, w, "night", foe && night(world) ? 1 : 0, 0);
        Things.lived(by, w, "nightmares", nightmare(by, e) ? 1 : 0, 0);
        Things.lived(by, w, "storm", world.hasRain(e.getBlockPos()) || world.isThundering() ? 1 : 0, 0);
        Things.lived(by, w, "tide", e.isTouchingWater() || by.isTouchingWater() ? 1 : 0, 0);
        if (e instanceof AnimalEntity && !e.isBaby()) {
            Things.lived(by, w, "herd", 1, 0);
            if (Wake.has(by, w, "herd")) {
                herd(world, by, e, source);
            }
        }
        if (foe && e.getMaxHealth() >= 80.0F) {
            Things.place(by, w, "great");
        }
    }

    /** One more of what it leaves. */
    private static void herd(ServerWorld world, ServerPlayerEntity by, LivingEntity e, DamageSource source) {
        LootTable table = world.getServer().getLootManager().getLootTable(e.getLootTable());
        LootContextParameterSet set = new LootContextParameterSet.Builder(world).add(LootContextParameters.THIS_ENTITY, e).add(LootContextParameters.ORIGIN, e.getPos()).add(LootContextParameters.DAMAGE_SOURCE, source)
            .addOptional(LootContextParameters.KILLER_ENTITY, by).addOptional(LootContextParameters.DIRECT_KILLER_ENTITY, source.getSource()).add(LootContextParameters.LAST_DAMAGE_PLAYER, by).build(LootContextTypes.ENTITY);
        List<ItemStack> all = table.generateLoot(set, world.getRandom().nextLong());
        all.removeIf(ItemStack::isEmpty);
        if (!all.isEmpty()) {
            e.dropStack(all.get(MathHelper.nextInt(world.getRandom(), 0, all.size() - 1)).copyWithCount(1));
        }
    }
}
