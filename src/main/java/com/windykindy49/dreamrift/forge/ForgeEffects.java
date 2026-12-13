package com.windykindy49.dreamrift.forge;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.tag.convention.v1.ConventionalBlockTags;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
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
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

/** What the properties of the forge do. Each is small, has its condition, and does not grow with the thing it is set in. */
public final class ForgeEffects {
    private static final UUID GOLEM = UUID.fromString("5b0c6c4e-7a11-4d59-9d0a-3f2a8d1e6a01"), FOX = UUID.fromString("5b0c6c4e-7a11-4d59-9d0a-3f2a8d1e6a02");
    public static final int DASH = 60, AIR_STEP_REST = 400, FEAR_REST = 600, FEAR_LASTS = 80, LULL_REST = 600, SAND_REST = 400;
    /** Until what tick of its world a player just woken by a blow takes no hurt. */
    private static final Map<UUID, Long> DASHING = new HashMap<>();
    private static final Map<UUID, Long> RESTS = new HashMap<>();
    /** Creatures in flight: {until what tick, from where (x, z)}. */
    private static final Map<MobEntity, double[]> FLEEING = new WeakHashMap<>();
    /** The longest a spell of drowsiness or a bad dream has been seen to have left, for those whom calm is at work on. */
    private static final Map<UUID, Map<StatusEffect, Integer>> CALMED = new HashMap<>();

    private ForgeEffects() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(ForgeEffects::tick);
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> !(entity instanceof ServerPlayerEntity player) || dying(player));
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, killer, killed) -> {
            if (killer instanceof ServerPlayerEntity player) {
                killed(world, player, killed);
            }
        });
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
            if (world instanceof ServerWorld sw && player instanceof ServerPlayerEntity sp) {
                mined(sw, sp, pos, state, be);
            }
        });
    }

    public static boolean night(World world) {
        return world.getDimension().hasSkyLight() && !world.isDay();
    }

    private static boolean rested(String what, UUID who, long now, int rest) {
        String key = what + who;
        Long until = RESTS.get(UUID.nameUUIDFromBytes(key.getBytes()));
        if (until != null && until > now) {
            return false;
        }
        RESTS.put(UUID.nameUUIDFromBytes(key.getBytes()), now + rest);
        return true;
    }

    /** How strongly a property bears on a player, by the way of the server: from nothing to its full strength. */
    private static double againstPlayers() {
        return Math.max(0.0, Math.min(1.0, Rules.number(Rules.Row.FORGE)));
    }

    // ------------------------------------------------------------------------------------------------ blows

    /** Every blow that is about to land goes through here: some properties change how hard it lands, others answer it. */
    public static float hurt(LivingEntity victim, DamageSource source, float amount) {
        if (victim.getWorld().isClient() || amount <= 0.0F) {
            return amount;
        }
        long now = victim.getWorld().getTime();
        if (victim instanceof ServerPlayerEntity player) {
            Long dash = DASHING.get(player.getUuid());
            if (dash != null && dash > now && !source.isOf(DamageTypes.OUT_OF_WORLD) && !source.isOf(DamageTypes.GENERIC_KILL)) {
                return 0.0F;
            }
            if (source.isOf(DamageTypes.FALL) && Forge.has(player, "cloud_sole")) {
                amount *= 2.0F / 3.0F;
            }
            if (player.blockedByShield(source) && night(player.getWorld())) {
                ItemStack shield = player.getActiveItem();
                if (Forge.sockets(shield) == 1 && Forge.deedOf(shield) == Forge.Deed.BLOCKED) {
                    deed(player, shield, Forge.Deed.BLOCKED);
                }
            }
        }
        if (!(source.getAttacker() instanceof LivingEntity attacker) || attacker == victim) {
            return amount;
        }
        boolean melee = source.getSource() == attacker;
        ItemStack weapon = attacker.getMainHandStack();
        if (melee) {
            Forge.Prop hunter = Forge.prop(weapon, "hunter");
            if (hunter != null && hunter.mob() != null && hunter.mob().equals(Registries.ENTITY_TYPE.getId(victim.getType()).toString())) {
                amount *= 1.25F;
            }
            if (Forge.has(weapon, "lulling") && Forge.bump(weapon, "hits") % 5 == 0) {
                if (!(victim instanceof PlayerEntity)) {
                    Slumber.drowse(victim);
                } else if (againstPlayers() > 0.0 && rested("lull", victim.getUuid(), now, LULL_REST)) {
                    victim.addStatusEffect(new StatusEffectInstance(ModEffects.DROWSINESS, (int)(200 * againstPlayers()), 0));
                }
            }
            if (Forge.has(weapon, "fear") && victim instanceof MobEntity mob && mob.getMaxHealth() <= 100.0F && !Slumber.immune(mob) && rested("fear", attacker.getUuid(), now, FEAR_REST)) {
                FLEEING.put(mob, new double[]{now + FEAR_LASTS, attacker.getX(), attacker.getZ()});
                if (victim.getWorld() instanceof ServerWorld sw) {
                    sw.spawnParticles(ModParticles.NIGHTMARE_DUST, mob.getX(), mob.getBodyY(0.7), mob.getZ(), 12, 0.3, 0.3, 0.3, 0.02);
                    sw.playSound(null, mob.getBlockPos(), ModSounds.FORGE_FEAR, SoundCategory.PLAYERS, 0.8F, 1.0F);
                }
            }
            if (victim instanceof ServerPlayerEntity struck && attacker.squaredDistanceTo(struck) <= 16.0 && Forge.has(struck, "sand_hide") && rested("sand", struck.getUuid(), now, SAND_REST)) {
                if (!(attacker instanceof PlayerEntity)) {
                    Slumber.drowse(attacker);
                } else if (againstPlayers() > 0.0) {
                    attacker.addStatusEffect(new StatusEffectInstance(ModEffects.DROWSINESS, (int)(200 * againstPlayers()), 0));
                }
            }
        } else if (source.getSource() instanceof PersistentProjectileEntity) {
            ItemStack bow = Forge.holder(attacker, "sleepy_string");
            if (bow != null && Forge.bump(bow, "shots") % 5 == 0) {
                // as a sleepy dart would
                LivingEntity target = victim;
                Slumber.later(() -> {
                    if (target.isAlive()) {
                        Slumber.sandBy(target, attacker);
                    }
                });
            }
        }
        return amount;
    }

    private static void killed(ServerWorld world, ServerPlayerEntity player, Entity killed) {
        ItemStack weapon = player.getMainHandStack();
        if (Forge.has(weapon, "dream_harvest") && killed instanceof MobEntity && night(world) && world.random.nextFloat() < 0.15F) {
            ItemEntity drop = new ItemEntity(world, killed.getX(), killed.getY() + 0.3, killed.getZ(), new ItemStack(ModItems.DREAM_POLLEN));
            world.spawnEntity(drop);
        }
        if (killed instanceof SleeplessEntity) {
            for (ItemStack held : new ItemStack[]{weapon, player.getOffHandStack()}) {
                if (Forge.sockets(held) == 1 && Forge.deedOf(held) == Forge.Deed.KILLS && Forge.forgeable(held)) {
                    deed(player, held, Forge.Deed.KILLS);
                    break;
                }
            }
        }
    }

    private static void mined(ServerWorld world, ServerPlayerEntity player, BlockPos pos, BlockState state, net.minecraft.block.entity.BlockEntity be) {
        ItemStack tool = player.getMainHandStack();
        if (Plane.is(world) && Forge.sockets(tool) == 1 && Forge.deedOf(tool) == Forge.Deed.MINED && Forge.forgeable(tool) && state.getHardness(world, pos) > 0.0F) {
            deed(player, tool, Forge.Deed.MINED);
        }
        if (Forge.has(tool, "moon_lode") && state.isIn(ConventionalBlockTags.ORES) && night(world) && !player.isCreative() && Forge.bump(tool, "ores") % 10 == 0) {
            for (ItemStack stack : Block.getDroppedStacks(state, world, pos, be, player, tool)) {
                Block.dropStack(world, pos, stack);
            }
            world.spawnParticles(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 14, 0.3, 0.3, 0.3, 0.03);
            world.playSound(null, pos, ModSounds.FORGE_LODE, SoundCategory.BLOCKS, 0.8F, 1.0F);
        }
        // the noise of digging wakes whatever sleeps close by, unless the hand is a quiet one
        if (state.getHardness(world, pos) > 0.0F && !Forge.has(tool, "quiet_hand")) {
            Slumber.noise(world, pos, 5.0);
        }
    }

    /** Whether this one's digging makes no sound that anything hears. */
    public static boolean quietHand(Entity entity) {
        return entity instanceof LivingEntity living && Forge.has(living.getMainHandStack(), "quiet_hand");
    }

    /** Whether this one's steps wake no sleeper: by night, in boots with a soft step. */
    public static boolean softStep(LivingEntity entity) {
        return night(entity.getWorld()) && Forge.has(entity, "soft_step");
    }

    /** Whether nothing can put this one to sleep just now: a shield with a ward on it is raised. */
    public static boolean warded(LivingEntity entity) {
        return entity.isBlocking() && Forge.has(entity.getActiveItem(), "ward");
    }

    /** Whether a property of what a sleeper's body wears is at work on the sleeper now. */
    public static boolean asleepHas(MinecraftServer server, UUID sleeper, String property) {
        Dreamer d = DreamerState.peek(server, sleeper);
        return d != null && d.asleep && d.memory.getList("forged", NbtElement.STRING_TYPE).contains(net.minecraft.nbt.NbtString.of(property));
    }

    /** A fish has been landed with this rod. */
    public static void fished(ServerPlayerEntity player, ItemStack rod, Vec3d at) {
        ServerWorld world = player.getServerWorld();
        if (Forge.sockets(rod) == 1 && Forge.deedOf(rod) == Forge.Deed.CAUGHT) {
            deed(player, rod, Forge.Deed.CAUGHT);
        }
        if (Forge.has(rod, "moon_catch") && night(world) && world.random.nextFloat() < 0.12F) {
            EntityType<?>[] fish = {EntityType.COD, EntityType.SALMON, EntityType.TROPICAL_FISH, EntityType.PUFFERFISH};
            ItemEntity drop = new ItemEntity(world, at.x, at.y, at.z, DreamFragmentItem.of(fish[world.random.nextInt(fish.length)]));
            double dx = player.getX() - at.x, dy = player.getY() - at.y, dz = player.getZ() - at.z, far = Math.sqrt(dx * dx + dy * dy + dz * dz);
            drop.setVelocity(dx * 0.1, dy * 0.1 + Math.sqrt(far) * 0.08, dz * 0.1);
            world.spawnEntity(drop);
        }
    }

    // ------------------------------------------------------------------------------------------------ death

    /** A player is about to die. Returns whether they do. */
    private static boolean dying(ServerPlayerEntity player) {
        if (DreamWorld.isDreamWorld(player.getWorld()) || Plane.is(player.getWorld()) || SleepManager.isAsleep(player)) {
            return true;
        }
        ItemStack chest = Forge.holder(player, "sleep_not_death");
        if (chest != null && Forge.count(chest, "spent") == 0) {
            // not death but sleep: the body drops where it stands with one heart in it
            Forge.setCount(chest, "spent", 1);
            player.setHealth(2.0F);
            player.clearStatusEffects();
            player.extinguish();
            ServerWorld world = player.getServerWorld();
            world.spawnParticles(ModParticles.DREAM_DUST, player.getX(), player.getBodyY(0.5), player.getZ(), 40, 0.5, 0.8, 0.5, 0.05);
            world.playSound(null, player.getBlockPos(), ModSounds.FORGE_SAVED, SoundCategory.PLAYERS, 1.0F, 1.0F);
            player.sendMessage(Text.translatable("message.dreamrift.forge.saved").formatted(Formatting.LIGHT_PURPLE), false);
            Slumber.putToSleep(player);
            return false;
        }
        if (!player.getWorld().getGameRules().getBoolean(GameRules.KEEP_INVENTORY)) {
            keepLoyal(player);
        }
        return true;
    }

    /** What is loyal does not fall with the rest when its owner dies: it goes to wait in its owner's own dream. Returns how many things went. */
    public static int keepLoyal(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        NbtList waiting = d.memory.getList("loyal", NbtElement.COMPOUND_TYPE);
        int kept = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (Forge.has(stack, "loyalty")) {
                NbtCompound entry = new NbtCompound();
                entry.putUuid("Id", UUID.randomUUID());
                entry.put("Item", stack.writeNbt(new NbtCompound()));
                waiting.add(entry);
                player.getInventory().setStack(i, ItemStack.EMPTY);
                kept++;
            }
        }
        if (kept > 0) {
            d.memory.put("loyal", waiting);
        }
        return kept;
    }

    /** What waits in this dreamer's dream, as the things themselves, each marked with what it is waiting as. */
    public static List<ItemStack> waiting(Dreamer d) {
        List<ItemStack> out = new ArrayList<>();
        for (NbtElement e : d.memory.getList("loyal", NbtElement.COMPOUND_TYPE)) {
            ItemStack stack = ItemStack.fromNbt(((NbtCompound)e).getCompound("Item"));
            if (!stack.isEmpty()) {
                stack.getOrCreateSubNbt(Forge.TAG).putUuid("Waiting", ((NbtCompound)e).getUuid("Id"));
                out.add(stack);
            }
        }
        return out;
    }

    /** Whether this is a loyal thing found in the dream where it waited: such a thing goes out of the dream with its finder. */
    public static boolean found(ItemStack stack) {
        return stack.hasNbt() && stack.getNbt().contains(Forge.TAG) && stack.getNbt().getCompound(Forge.TAG).containsUuid("Waiting");
    }

    /** The dreamer wakes with what they found: it waits no longer. */
    public static void carriedOut(Dreamer d, ItemStack stack) {
        UUID id = stack.getNbt().getCompound(Forge.TAG).getUuid("Waiting");
        stack.getNbt().getCompound(Forge.TAG).remove("Waiting");
        NbtList waiting = d.memory.getList("loyal", NbtElement.COMPOUND_TYPE);
        waiting.removeIf(e -> ((NbtCompound)e).getUuid("Id").equals(id));
        d.memory.put("loyal", waiting);
    }

    // ------------------------------------------------------------------------------------------------ sleep

    private static void deed(ServerPlayerEntity player, ItemStack stack, Forge.Deed deed) {
        int n = Forge.bump(stack, deed.key);
        if (n >= deed.need) {
            opened(player, stack, 2);
        }
    }

    private static void opened(ServerPlayerEntity player, ItemStack stack, int socket) {
        Forge.open(stack, socket);
        player.sendMessage(Text.translatable("message.dreamrift.forge.opened." + socket, stack.getName()).formatted(Formatting.AQUA), false);
        player.getWorld().playSound(null, player.getBlockPos(), ModSounds.FORGE_NOTCH, SoundCategory.PLAYERS, 0.8F, 1.2F);
        Sonnik.learn(player, "sockets");
    }

    /** The things a sleeper is said not to have parted with: the armour on the body, and everything forgeable in the pockets. */
    private static List<ItemStack> kept(ServerPlayerEntity player) {
        List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (Forge.forgeable(stack)) {
                out.add(stack);
            }
        }
        return out;
    }

    /** A sleep is over, and the sleeper has their own things about them again. */
    public static void sleepEnded(ServerPlayerEntity player, Dreamer d, SleepManager.Wake reason, boolean full, long slept, boolean longNight) {
        for (ItemStack stack : kept(player)) {
            if (slept >= 1200L && Forge.has(stack, "sleep_mending") && stack.isDamaged()) {
                stack.setDamage(Math.max(0, stack.getDamage() - Math.max(1, stack.getMaxDamage() / 10)));
            }
            if (full) {
                if (Forge.count(stack, "spent") > 0) {
                    Forge.setCount(stack, "spent", 0);
                }
                // who has had to do with the forge has the sleeps of their things counted towards the first socket
                if (Forge.sockets(stack) == 0 && Sonnik.knows(d, "forge") && Forge.bump(stack, "sleeps") >= Forge.SLEEPS) {
                    opened(player, stack, 1);
                }
            }
            if (longNight && reason.own && Forge.sockets(stack) == 1 && Forge.deedOf(stack) == Forge.Deed.LONG_NIGHT && player.getInventory().armor.contains(stack)) {
                deed(player, stack, Forge.Deed.LONG_NIGHT);
            }
            if (d.memory.getBoolean("boss_won")) {
                bossSocket(player, stack);
            }
        }
        d.memory.remove("boss_won");
        d.memory.remove("forged");
        com.windykindy49.dreamrift.net.Net.forged(player, List.of());
        if (full) {
            ServerWorld bodyWorld = player.getServer().getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
            if (bodyWorld != null) {
                BlockPos body = BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ);
                for (BlockPos p : BlockPos.iterate(body.add(-8, -4, -8), body.add(8, 4, 8))) {
                    if (bodyWorld.getBlockState(p).isOf(ModBlocks.ONIRIC_FORGE) && bodyWorld.getBlockEntity(p) instanceof ForgeBlock.Entity forge) {
                        forge.complete(player);
                    }
                }
            }
        }
    }

    private static void bossSocket(ServerPlayerEntity player, ItemStack stack) {
        boolean about = player.getInventory().armor.contains(stack) || stack == player.getMainHandStack() || stack == player.getOffHandStack();
        if (about && Forge.sockets(stack) == 2 && Forge.forgeable(stack)) {
            opened(player, stack, 3);
        }
    }

    /** One of the two great nightmares has been beaten by this player among others. */
    public static void bossBeaten(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        if (d.asleep) {
            // their things are on the body: the socket opens when they are back in it
            d.memory.putBoolean("boss_won", true);
            return;
        }
        for (ItemStack stack : kept(player)) {
            bossSocket(player, stack);
        }
    }

    // ------------------------------------------------------------------------------------------------ what goes on all the time

    private static void modifier(ServerPlayerEntity player, net.minecraft.entity.attribute.EntityAttribute attribute, UUID id, String name, double value, EntityAttributeModifier.Operation op, boolean on) {
        EntityAttributeInstance instance = player.getAttributeInstance(attribute);
        if (instance == null) {
            return;
        }
        boolean has = instance.getModifier(id) != null;
        if (on && !has) {
            instance.addTemporaryModifier(new EntityAttributeModifier(id, name, value, op));
        } else if (!on && has) {
            instance.removeModifier(id);
        }
    }

    private static void tick(MinecraftServer server) {
        int ticks = server.getTicks();
        if (ticks % 5 == 0 && !FLEEING.isEmpty()) {
            for (Iterator<Map.Entry<MobEntity, double[]>> it = FLEEING.entrySet().iterator(); it.hasNext();) {
                Map.Entry<MobEntity, double[]> e = it.next();
                MobEntity mob = e.getKey();
                if (!mob.isAlive() || mob.getWorld().getTime() > e.getValue()[0]) {
                    it.remove();
                    continue;
                }
                mob.setTarget(null);
                Vec3d from = new Vec3d(e.getValue()[1], mob.getY(), e.getValue()[2]);
                Vec3d to = mob instanceof PathAwareEntity walker ? NoPenaltyTargeting.findFrom(walker, 12, 6, from) : null;
                if (to == null) {
                    Vec3d away = mob.getPos().subtract(from).multiply(1.0, 0.0, 1.0);
                    to = mob.getPos().add(away.lengthSquared() < 1.0e-4 ? new Vec3d(1.0, 0.0, 0.0) : away.normalize().multiply(8.0));
                }
                mob.getNavigation().startMovingTo(to.x, to.y, to.z, 1.4);
            }
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (player.isSpectator() || !player.isAlive()) {
                continue;
            }
            World world = player.getWorld();
            boolean night = night(world);
            if ((ticks + player.getId()) % 2 == 0 && player.isSubmergedInWater() && player.getAir() < player.getMaxAir() && Forge.has(player, "fish_breath")) {
                // every other breath is not spent
                player.setAir(player.getAir() + 1);
            }
            if ((ticks + player.getId()) % 5 == 0 && Forge.has(player, "cat_ward")) {
                for (PhantomEntity phantom : world.getEntitiesByClass(PhantomEntity.class, player.getBoundingBox().expand(40.0), p -> p.getTarget() == player)) {
                    phantom.setTarget(null);
                }
            }
            if ((ticks + player.getId()) % 20 != 0) {
                continue;
            }
            if (night && world.isSkyVisible(player.getBlockPos().up()) && Forge.has(player, "moon_gaze")) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 320, 0, true, false, false));
            }
            modifier(player, EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, GOLEM, "Weight of a golem", 0.5, EntityAttributeModifier.Operation.ADDITION, Forge.has(player, "golem_weight"));
            modifier(player, EntityAttributes.GENERIC_MOVEMENT_SPEED, FOX, "Run of a fox", 0.1, EntityAttributeModifier.Operation.MULTIPLY_TOTAL, night && Forge.has(player, "fox_run"));
            // calm: what makes one drowsy or sours one's sleep lasts half as long
            if (Forge.has(player, "calm")) {
                Map<StatusEffect, Integer> seen = CALMED.computeIfAbsent(player.getUuid(), k -> new HashMap<>());
                for (StatusEffect effect : new StatusEffect[]{ModEffects.DROWSINESS, ModEffects.BAD_DREAM}) {
                    StatusEffectInstance has = player.getStatusEffect(effect);
                    if (has == null) {
                        seen.remove(effect);
                    } else if (has.getDuration() > seen.getOrDefault(effect, 0) + 20 && has.getDuration() > 40) {
                        // a new spell of it, or one made longer: half of it is taken away at once
                        int half = has.getDuration() / 2;
                        player.removeStatusEffect(effect);
                        player.addStatusEffect(new StatusEffectInstance(effect, half, has.getAmplifier(), has.isAmbient(), has.shouldShowParticles(), has.shouldShowIcon()));
                        seen.put(effect, half);
                    } else {
                        seen.put(effect, has.getDuration());
                    }
                }
            } else {
                CALMED.remove(player.getUuid());
            }
            // a light sleeper is woken by a stranger who comes close to the body
            if (SleepManager.isAsleep(player) && Forge.has(player, "light_sleep")) {
                SleepingBodyEntity body = SleepManager.body(player.getUuid());
                if (body != null) {
                    PlayerEntity near = body.getWorld().getClosestPlayer(body.getX(), body.getY(), body.getZ(), 6.0,
                        e -> !e.isSpectator() && e != player && !(e instanceof ServerPlayerEntity other && (SleepManager.agreed(other, player) || SleepManager.agreed(player, other))));
                    if (near != null) {
                        player.sendMessage(Text.translatable("message.dreamrift.forge.light_sleep").formatted(Formatting.YELLOW), false);
                        SleepManager.wake(player, SleepManager.Wake.WOKEN, 0.0F, null);
                    }
                }
            }
        }
        if (ticks % 200 == 0) {
            long now = server.getOverworld().getTime();
            RESTS.values().removeIf(until -> until + 24000L < now);
        }
    }

    /** Whether this player sees outlines by a property of the forge just now. */
    public static boolean sees(ServerPlayerEntity player) {
        return night(player.getWorld()) && Forge.has(player, "third_eye")
            || Forge.has(player, "bat_sense") && player.getWorld().getLightLevel(player.getBlockPos().up()) == 0;
    }

    /** Adds to what a player sees outlined: sleepers by night for the third eye, creatures close by in full darkness for the sense of a bat. */
    public static void outlines(ServerPlayerEntity player, List<Integer> ids, List<Integer> colors, int calm, int troubled) {
        World world = player.getWorld();
        if (night(world) && Forge.has(player, "third_eye")) {
            for (Entity e : world.getOtherEntities(player, player.getBoundingBox().expand(16.0), Slumber::sleeps)) {
                if (!ids.contains(e.getId())) {
                    ids.add(e.getId());
                    colors.add(com.windykindy49.dreamrift.core.Outlines.troubled(e) ? troubled : calm);
                }
            }
        }
        if (Forge.has(player, "bat_sense") && world.getLightLevel(player.getBlockPos().up()) == 0) {
            for (Entity e : world.getOtherEntities(player, player.getBoundingBox().expand(8.0), e -> e instanceof MobEntity)) {
                if (!ids.contains(e.getId())) {
                    ids.add(e.getId());
                    colors.add(0xB8B8C8);
                }
            }
        }
    }

    /** One woken by a blow, in leggings that know how: for three seconds nothing hurts them, and they are not held fast. Returns whether it was so. */
    public static boolean dash(ServerPlayerEntity player, boolean had) {
        if (!had) {
            return false;
        }
        DASHING.put(player.getUuid(), player.getWorld().getTime() + DASH);
        player.getServerWorld().spawnParticles(ModParticles.DREAM_DUST, player.getX(), player.getBodyY(0.5), player.getZ(), 20, 0.4, 0.6, 0.4, 0.04);
        player.getWorld().playSound(null, player.getBlockPos(), ModSounds.FORGE_DASH, SoundCategory.PLAYERS, 0.9F, 1.0F);
        return true;
    }

    /** A second jump, asked for from the air. Returns whether it was given. */
    public static boolean airStep(ServerPlayerEntity player) {
        if (player.isOnGround() || player.isTouchingWater() || player.getAbilities().flying || player.hasVehicle() || !Forge.has(player, "air_step")
            || !rested("air", player.getUuid(), player.getWorld().getTime(), AIR_STEP_REST)) {
            return false;
        }
        Vec3d v = player.getVelocity();
        player.setVelocity(v.x, 0.62, v.z);
        player.velocityModified = true;
        player.fallDistance = 0.0F;
        player.getServerWorld().spawnParticles(ModParticles.DREAM_DUST, player.getX(), player.getY(), player.getZ(), 14, 0.3, 0.05, 0.3, 0.02);
        player.getWorld().playSound(null, player.getBlockPos(), ModSounds.FORGE_AIR_STEP, SoundCategory.PLAYERS, 0.7F, 1.0F);
        return true;
    }

    /** For checks: forgets every rest and every flight. */
    public static void reset() {
        RESTS.clear();
        DASHING.clear();
        FLEEING.clear();
        CALMED.clear();
    }

    /** For checks: whether a creature is in flight. */
    public static boolean fleeing(MobEntity mob) {
        return FLEEING.containsKey(mob);
    }
}
