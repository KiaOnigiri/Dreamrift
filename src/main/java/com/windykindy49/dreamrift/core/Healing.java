package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.registry.ModParticles;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.village.VillageGossipType;

/**
 * Other people's nightmares. A villager or a pet with a bad dream shows it in the waking world by dark sparks over it while it sleeps.
 * One goes into its dream with the spindle and beats the nightmare there by its rule; the villager is grateful, the pet is stronger for a day.
 */
public final class Healing {
    /** The mark on a creature whose sleep is troubled; the rule of its nightmare is kept beside it. */
    public static final String TROUBLED = "dreamrift.bad_dream";
    private static final String RULE = "dreamrift.rule.";

    private Healing() {
    }

    public static boolean troubled(MobEntity mob) {
        return mob.getCommandTags().contains(TROUBLED);
    }

    public static boolean canBeTroubled(Entity e) {
        return e instanceof VillagerEntity || e instanceof TameableEntity t && t.isTamed();
    }

    /** The rule of this creature's nightmare. A villager's comes from its trade, a pet's from its kind. */
    public static Fear rule(MobEntity mob) {
        for (String tag : mob.getCommandTags()) {
            if (tag.startsWith(RULE)) {
                Fear f = Fear.byId(tag.substring(RULE.length()));
                if (f != null) {
                    return f;
                }
            }
        }
        return Fear.CHASE;
    }

    public static void trouble(MobEntity mob, Fear rule) {
        if (!troubled(mob)) {
            Invasion.grow(mob.getServer(), 1);
        }
        mob.addCommandTag(TROUBLED);
        mob.getCommandTags().removeIf(t -> t.startsWith(RULE));
        mob.addCommandTag(RULE + rule.id);
    }

    public static void calm(MobEntity mob) {
        mob.removeScoreboardTag(TROUBLED);
        mob.getCommandTags().removeIf(t -> t.startsWith(RULE));
    }

    /** The fear that fits a creature: the hint to it is in its trade or its ways. */
    public static Fear fitting(MobEntity mob) {
        if (mob instanceof VillagerEntity v) {
            String trade = net.minecraft.registry.Registries.VILLAGER_PROFESSION.getId(v.getVillagerData().getProfession()).getPath();
            return switch (trade) {
                case "librarian", "cartographer" -> Fear.DOORS;
                case "cleric" -> Fear.DARKNESS;
                case "farmer", "fisherman" -> Fear.MIRE;
                case "armorer", "weaponsmith", "toolsmith" -> Fear.DOUBLE;
                case "shepherd", "leatherworker" -> Fear.FAMILIAR;
                case "mason", "fletcher" -> Fear.FALLING;
                case "butcher" -> Fear.CHASE;
                case "nitwit" -> Fear.LATENESS;
                default -> Fear.SILENCE;
            };
        }
        String kind = net.minecraft.registry.Registries.ENTITY_TYPE.getId(mob.getType()).getPath();
        return switch (kind) {
            case "wolf" -> Fear.CHASE;
            case "cat" -> Fear.SILENCE;
            case "parrot" -> Fear.FALLING;
            case "horse", "donkey", "mule", "llama" -> Fear.MIRE;
            default -> Fear.FAMILIAR;
        };
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 40 != 0) {
                return;
            }
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                ServerWorld world = player.getServerWorld();
                if (DreamWorld.isDreamWorld(world) || !SleepManager.isAwakened(player)) {
                    continue;
                }
                for (MobEntity mob : world.getEntitiesByClass(MobEntity.class, player.getBoundingBox().expand(32.0, 12.0, 32.0), Healing::canBeTroubled)) {
                    boolean asleep = Slumber.sleeps(mob);
                    if (troubled(mob)) {
                        if (asleep) {
                            // dark sparks over the sleeper: this one dreams badly
                            world.spawnParticles(ModParticles.NIGHTMARE_DUST, mob.getX(), mob.getY() + mob.getHeight() + 0.3, mob.getZ(), 4, 0.25, 0.2, 0.25, 0.01);
                        }
                    } else if (asleep && server.getTicks() % 1200 == 0) {
                        // now and then a sleeper's dream turns bad; near a stained headboard, more often
                        int stains = 0;
                        for (net.minecraft.util.math.BlockPos p : net.minecraft.util.math.BlockPos.iterate(mob.getBlockPos().add(-12, -4, -12), mob.getBlockPos().add(12, 4, 12))) {
                            if (world.getBlockState(p).isOf(com.windykindy49.dreamrift.registry.ModBlocks.DREAMER_HEADBOARD)) {
                                stains = Math.max(stains, Seepage.stains(world, p));
                            }
                        }
                        if (mob.getRandom().nextInt(stains >= 2 ? 6 : 24) == 0) {
                            trouble(mob, fitting(mob));
                        }
                    }
                }
            }
        });
    }

    /** The nightmare of {@code host} was beaten in its dream by {@code player}. */
    public static void healed(ServerPlayerEntity player, Dreamer d, MobEntity host) {
        Invasion.shrink(player.getServer(), 1);
        calm(host);
        d.bump("healed", 1);
        Sonnik.learn(player, "healing");
        if (host instanceof VillagerEntity villager) {
            villager.getGossip().startGossip(player.getUuid(), VillageGossipType.MAJOR_POSITIVE, 20);
            villager.getGossip().startGossip(player.getUuid(), VillageGossipType.MINOR_POSITIVE, 25);
            d.earned.add(Gifts.GRATITUDE);
            d.known.add("grateful." + villager.getUuid());
        } else {
            // a pet that slept well is stronger for a day
            host.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 24000, 0, true, false, true));
            host.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 24000, 0, true, false, true));
            host.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 600, 0, true, false, true));
        }
    }

    /** The morning gift Gratitude: the villager whose nightmare was healed leaves a present by its bed. */
    public static void thank(ServerPlayerEntity player, Dreamer d) {
        ServerWorld world = player.getServerWorld();
        for (VillagerEntity v : world.getEntitiesByClass(VillagerEntity.class, player.getBoundingBox().expand(48.0), e -> d.known.contains("grateful." + e.getUuid()))) {
            d.known.remove("grateful." + v.getUuid());
            ItemStack gift = switch (world.random.nextInt(4)) {
                case 0 -> new ItemStack(Items.EMERALD, 2 + world.random.nextInt(3));
                case 1 -> new ItemStack(Items.BREAD, 4);
                case 2 -> new ItemStack(com.windykindy49.dreamrift.registry.ModItems.DREAM_POLLEN, 3);
                default -> new ItemStack(Items.COOKIE, 6);
            };
            net.minecraft.util.math.BlockPos at = v.getSleepingPosition().orElse(v.getBlockPos());
            ItemEntity drop = new ItemEntity(world, at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5, gift);
            drop.setPickupDelay(20);
            world.spawnEntity(drop);
            world.spawnParticles(net.minecraft.particle.ParticleTypes.HEART, v.getX(), v.getBodyY(1.0) + 0.3, v.getZ(), 5, 0.3, 0.2, 0.3, 0.0);
            return;
        }
        // the villager is not near: the thanks wait in the token of its goodwill
        player.giveItemStack(new ItemStack(Items.EMERALD, 2));
    }
}
