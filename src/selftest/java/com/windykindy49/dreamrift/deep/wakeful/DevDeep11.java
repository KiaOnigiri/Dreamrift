package com.windykindy49.dreamrift.deep.wakeful;

import static com.windykindy49.dreamrift.DevDeepDoor.after;
import static com.windykindy49.dreamrift.DevDeepDoor.check;
import static com.windykindy49.dreamrift.DevDeepDoor.note;
import static com.windykindy49.dreamrift.DevDeepDoor.until;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.Sleeper;
import com.windykindy49.dreamrift.deep.block.BottomBlocks;
import com.windykindy49.dreamrift.deep.vigil.Murmur;
import com.windykindy49.dreamrift.deep.vigil.Names;
import com.windykindy49.dreamrift.plane.Nights;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The eleventh sitting: true names, one property for each sort of thing; a word in his ear by a tin on a thread; and what hangs on a wall and keeps the phantoms off. */
public final class DevDeep11 {
    private static ServerPlayerEntity p;
    private static ServerWorld ow, deep;
    private static Things mine;
    private static ItemStack thing;
    private static LivingEntity one, two, other;
    private static Ocean ocean;
    private static int y, n;
    private static float was;
    private static double x;
    private static ArrowEntity arrow;
    private static TridentEntity trident;
    private static long day;

    private DevDeep11() {
    }

    /** A thing with three memories, and with a name if it is to have one, where such a thing belongs. */
    private static ItemStack thing(Item what, boolean named) {
        mine.all.clear();
        ItemStack s = new ItemStack(what);
        Wake.Kind kind = Wake.Kind.of(s);
        Things.Thing t = new Things.Thing(java.util.UUID.randomUUID(), 0L);
        List<Memories> fit = java.util.Arrays.stream(Memories.values()).filter(m -> m.suits(kind)).toList();
        for (int i = 0; i < 3 && i < fit.size(); i++) {
            t.memories.add(fit.get(i).id());
        }
        // it has lived through the last of what suits it most of all: that is what it is called by
        t.lived.put(fit.get(fit.size() - 1).counts, fit.get(fit.size() - 1).least * 50);
        mine.all.add(t);
        Wake.write(s, t.id, p, t.memories);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            p.equipStack(slot, ItemStack.EMPTY);
        }
        EquipmentSlot slot = switch (kind) {
            case HELMET -> EquipmentSlot.HEAD;
            case CHEST, ELYTRA -> EquipmentSlot.CHEST;
            case LEGS -> EquipmentSlot.LEGS;
            case BOOTS -> EquipmentSlot.FEET;
            default -> EquipmentSlot.MAINHAND;
        };
        p.equipStack(slot, s);
        thing = p.getEquippedStack(slot);
        if (named) {
            mine.named(p, thing);
        }
        return thing;
    }

    private static void well() {
        p.setHealth(p.getMaxHealth());
        p.timeUntilRegen = 0;
        p.hurtTime = 0;
        p.setFireTicks(0);
        p.clearStatusEffects();
        p.setVelocity(Vec3d.ZERO);
        p.fallDistance = 0.0F;
        p.setSneaking(false);
        p.setSprinting(false);
        p.clearActiveItem();
    }

    private static <T extends LivingEntity> T mob(EntityType<T> type, double x, double z) {
        T e = type.create(ow);
        e.refreshPositionAndAngles(x, y, z, 0.0F, 0.0F);
        if (e instanceof MobEntity m) {
            m.setPersistent();
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            e.equipStack(slot, new ItemStack(slot == EquipmentSlot.HEAD ? Items.IRON_HELMET : Items.AIR));
        }
        e.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(150.0);
        e.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).setBaseValue(1.0);
        e.setHealth(150.0F);
        ow.spawnEntity(e);
        return e;
    }

    private static void still(LivingEntity e) {
        ((MobEntity)e).setAiDisabled(true);
    }

    private static void clean() {
        for (Entity e : ow.getOtherEntities(p, new Box(p.getPos(), p.getPos()).expand(70.0), e -> !(e instanceof net.minecraft.entity.player.PlayerEntity))) {
            e.discard();
        }
    }

    private static BlockPos lay(int x, int up, int z, BlockState s) {
        BlockPos at = new BlockPos(x, y + up, z);
        ow.setBlockState(at, s, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        return at;
    }

    private static void bare() {
        for (BlockPos b : BlockPos.iterate(-20, y, -20, 24, y + 16, 24)) {
            if (!ow.getBlockState(b).isAir()) {
                ow.setBlockState(b, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
        for (BlockPos b : BlockPos.iterate(-20, y - 5, -20, 24, y - 1, 24)) {
            ow.setBlockState(b, Blocks.STONE.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
    }

    private static void stands(double x, double z, float yaw, float pitch) {
        p.teleport(ow, x, y, z, yaw, pitch);
        p.setHeadYaw(yaw);
        p.setOnGround(true);
        well();
    }

    private static int lying(Item what) {
        return ow.getEntitiesByClass(ItemEntity.class, new Box(p.getPos(), p.getPos()).expand(60.0), i -> i.getStack().isOf(what)).stream().mapToInt(i -> i.getStack().getCount()).sum();
    }

    private static boolean done(MinecraftServer server, String deed) {
        var a = server.getAdvancementLoader().get(com.windykindy49.dreamrift.Dreamrift.id(deed));
        return a != null && p.getAdvancementTracker().getProgress(a).isDone();
    }

    public static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevDeepDoor.player();
            ow = DevDeepDoor.overworld();
            y = DevDeepDoor.ground();
            deep = Deep.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            com.windykindy49.dreamrift.core.DreamerState.of(p).bump(com.windykindy49.dreamrift.plane.Nest.WINS, 1);
            p.getInventory().clear();
            mine = Things.of(p);
            mine.all.clear();
            day = ow.getTimeOfDay();
        });
        says(server);
        after(5, () -> {
            stands(0.5, 0.5, 0.0F, 0.0F);
            clean();
            bare();
        });
        strikes(server);
        works(server);
        shoots(server);
        worn(server);
        whisper(server);
        after(5, () -> {
            clean();
            bare();
            mine.all.clear();
            mine.save();
            p.getInventory().clear();
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                p.equipStack(slot, ItemStack.EMPTY);
            }
            Diver d = Diver.of(p);
            d.deeds = 0;
            d.murmured = -1L;
            d.save();
            ow.setTimeOfDay(day);
            ow.setWeather(6000, 0, false, false);
            well();
        });
    }

    // ---- the open hand
    private static void says(MinecraftServer server) {
        after(1, () -> {
            DevDeepDoor.night();
            SleepManager.fallAsleep(p, false);
            ocean = Ocean.of(p);
            Diver.of(p).newNight(p);
            BlockPos h = Names.hollow(ocean);
            deep.getChunk(h);
            p.teleport(deep, h.getX() + 0.5, h.getY() + 6, h.getZ() + 0.5, 0.0F, 0.0F);
            deep.getChunkManager().updatePosition(p);
        });
        DevDeepDoor.there(2);
        after(5, () -> {
            BlockPos h = Names.hollow(ocean);
            BlockPos.Mutable q = h.mutableCopy().move(0, 12, 0);
            while (!deep.getBlockState(q).isOf(DeepThings.SKIN) && q.getY() > Sleeper.BED) {
                q.move(0, -1, 0);
            }
            BlockPos hollow = q.toImmutable();
            note("the hollow of the open hand is " + (hollow.getY() - Sleeper.BED) + " blocks over the bed");
            check("a hand lies open there", () -> deep.getBlockState(hollow).isOf(DeepThings.SKIN) && Names.palm(ocean, hollow));
            check("the hand with the chain is not that one", () -> !Names.palm(ocean, new BlockPos(ocean.x(), hollow.getY(), ocean.z())));
            BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(hollow).add(0.0, 0.5, 0.0), Direction.UP, hollow, false);
            ocean.calm = false;
            thing(Items.IRON_SWORD, false);
            DevDeepDoor.told(p);
            p.interactionManager.interactBlock(p, deep, p.getMainHandStack(), Hand.MAIN_HAND, hit);
            check("as long as he sleeps lightly he says nothing", () -> !p.getMainHandStack().isEmpty() && !Names.busy() && DevDeepDoor.told(p).size() == 1);
            ocean.calm = true;
            Wake.memories(thing, List.of("undead", "night"));
            p.interactionManager.interactBlock(p, deep, p.getMainHandStack(), Hand.MAIN_HAND, hit);
            check("nor to a thing that remembers too little", () -> !p.getMainHandStack().isEmpty() && !Names.busy());
            thing(Items.IRON_SWORD, false);
            p.interactionManager.interactBlock(p, deep, p.getMainHandStack(), Hand.MAIN_HAND, hit);
            check("laid in his hand it hovers there", () -> p.getMainHandStack().isEmpty() && Names.busy());
        });
        until("out of his lips come letters", 120, () -> !deep.getEntitiesByType(EntityType.TEXT_DISPLAY, e -> true).isEmpty());
        after(1, () -> {
            check("one hears him mutter from his hand, though his lips are a hundred blocks off", () -> DevDeepDoor.heard(p).contains("dreamrift:entity.deep_sleeper.mutter"));
            net.minecraft.entity.Entity e = deep.getEntitiesByType(EntityType.TEXT_DISPLAY, l -> true).get(0);
            note("the word sets out " + Math.round(Math.sqrt(e.squaredDistanceTo(p))) + " blocks away");
            check("they come from his side, and from no farther off than one is shown anything", () -> e.getX() < p.getX() - 24.0 && p.getX() - e.getX() < deep.getServer().getPlayerManager().getViewDistance() * 16);
        });
        until("they stand together over his hand", 60, () -> deep.getEntitiesByType(EntityType.TEXT_DISPLAY, e -> e.squaredDistanceTo(Vec3d.ofCenter(Names.hollow(ocean))) < 14.0 * 14.0).size() == 1);
        until("and it is given back", 120, () -> !Names.busy());
        after(1, () -> {
            ItemEntity i = deep.getEntitiesByClass(ItemEntity.class, new Box(p.getPos(), p.getPos()).expand(60.0), e -> e.getStack().isOf(Items.IRON_SWORD)).stream().findFirst().orElseThrow();
            thing = i.getStack();
            note("the sword is called " + Wake.name(thing) + ": " + Memories.of(Wake.name(thing)).named().getString());
            check("it has a name now, by what it has lived through most", () -> "anvil".equals(Wake.name(thing)) && !i.cannotPickup() && !i.hasNoGravity());
            check("which stands with its owner too", () -> "anvil".equals(mine.get(thing).name));
            check("there is a deed for it", () -> done(server, "deep/true_name"));
            i.discard();
        });
        until("the letters go out", 200, () -> deep.getEntitiesByType(EntityType.TEXT_DISPLAY, e -> true).isEmpty());
        after(1, () -> {
            check("every memory has a name in both languages, and no two have the same", () -> {
                java.util.Set<String> all = new java.util.HashSet<>();
                for (Memories m : Memories.values()) {
                    all.add(m.named().getString());
                }
                return all.size() == Memories.values().length && all.stream().noneMatch(s -> s.startsWith("name.dreamrift"));
            });
            check("and every sort of thing something to do with one", () -> java.util.Arrays.stream(Wake.Kind.values()).noneMatch(k -> Named.tells(k).getString().startsWith("named.") || Named.tells(k).getString().contains("%s")));
            ocean.calm = false;
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
    }

    // ---- a sword, an axe, a shield
    private static void strikes(MinecraftServer server) {
        after(5, () -> {
            stands(0.5, 0.5, 0.0F, 0.0F);
            one = mob(EntityType.ZOMBIE, 2.5, 2.5);
            two = mob(EntityType.ZOMBIE, 4.5, 4.5);
            other = mob(EntityType.SKELETON, 3.5, 1.5);
            still(one);
            still(two);
            still(other);
            thing(Items.IRON_SWORD, false);
            one.damage(p.getDamageSources().playerAttack(p), 10.0F);
            check("without a name a sword strikes whom it strikes", () -> one.getHealth() < 150.0F && two.getHealth() == 150.0F && other.getHealth() == 150.0F);
            thing(Items.IRON_SWORD, true);
            one.timeUntilRegen = one.hurtTime = 0;
            one.setHealth(150.0F);
            one.damage(p.getDamageSources().playerAttack(p), 10.0F);
            float a = 150.0F - one.getHealth(), b = 150.0F - two.getHealth();
            note("a blow of " + a + " was felt by one of its kin as " + b);
            check("with a name its kin feel a quarter of the blow, and nobody else", () -> b > a * 0.18F && b < a * 0.36F && other.getHealth() == 150.0F);
            // in another's hand it is a sword
            clean();
        });
        after(1, () -> {
            thing(Items.SHIELD, true);
            stands(0.5, 0.5, 0.0F, 0.0F);
            p.equipStack(EquipmentSlot.MAINHAND, thing);
            one = mob(EntityType.ZOMBIE, 0.5, 3.0);
            two = mob(EntityType.ZOMBIE, 0.5, -3.0);
            still(one);
            still(two);
            p.setCurrentHand(Hand.MAIN_HAND);
            for (int i = 0; i < 8; i++) {
                DevDeepDoor.lives(p, false);
            }
            check("one stands behind the shield", () -> p.isBlocking());
            for (int i = 0; i < 4; i++) {
                p.timeUntilRegen = 0;
                p.damage(p.getDamageSources().mobAttack(one), 4.0F);
            }
            was = one.getHealth();
        });
        after(2, () -> {
            p.setSneaking(true);
            check("until one crouches it keeps what it has caught", () -> one.getHealth() == was);
        });
        after(3, () -> {
            float a = was - one.getHealth();
            note("of sixteen caught the shield gives back " + a);
            check("then it gives it back, to whoever is before one", () -> a > 8.0F && a < 17.0F && two.getHealth() == 150.0F);
            was = one.getHealth();
            p.setSneaking(false);
        });
        after(3, () -> p.setSneaking(true));
        after(3, () -> {
            check("and is empty after that", () -> one.getHealth() == was);
            clean();
        });
    }

    // ---- tools
    private static void works(MinecraftServer server) {
        after(5, () -> {
            stands(0.5, 0.5, 0.0F, 0.0F);
            thing(Items.IRON_AXE, true);
            for (int i = 0; i < 9; i++) {
                lay(3, i, 3, Blocks.OAK_LOG.getDefaultState());
            }
            lay(4, 7, 3, Blocks.OAK_LOG.getDefaultState());
            lay(3, 9, 3, Blocks.OAK_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, false).with(LeavesBlock.DISTANCE, 1));
            // and beside it a pillar somebody has built
            for (int i = 0; i < 5; i++) {
                lay(8, i, 3, Blocks.OAK_LOG.getDefaultState());
            }
            p.interactionManager.tryBreakBlock(new BlockPos(3, y, 3));
            p.interactionManager.tryBreakBlock(new BlockPos(8, y, 3));
        });
        after(20, () -> {
            check("a named axe fells the whole tree", () -> IntStream.range(0, 9).allMatch(i -> ow.getBlockState(new BlockPos(3, y + i, 3)).isAir()) && ow.getBlockState(new BlockPos(4, y + 7, 3)).isAir());
            check("and lets stand what has been built", () -> IntStream.range(1, 5).allMatch(i -> ow.getBlockState(new BlockPos(8, y + i, 3)).isOf(Blocks.OAK_LOG)));
            check("every log of it is there, and the axe has cut each of them", () -> lying(Items.OAK_LOG) == 11 && thing.getDamage() == 11);
            clean();
            for (int i = 0; i < 6; i++) {
                lay(3, i, 3, Blocks.OAK_LOG.getDefaultState());
            }
            lay(3, 6, 3, Blocks.OAK_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, false).with(LeavesBlock.DISTANCE, 1));
            p.setSneaking(true);
            p.interactionManager.tryBreakBlock(new BlockPos(3, y, 3));
        });
        after(20, () -> {
            check("whoever crouches cuts one log", () -> ow.getBlockState(new BlockPos(3, y + 1, 3)).isOf(Blocks.OAK_LOG));
            clean();
            bare();
            well();
            thing(Items.IRON_PICKAXE, true);
            for (BlockPos b : List.of(new BlockPos(3, y - 1, 3), new BlockPos(4, y - 1, 3), new BlockPos(4, y - 2, 4), new BlockPos(5, y - 3, 4))) {
                ow.setBlockState(b, Blocks.IRON_ORE.getDefaultState());
            }
            ow.setBlockState(new BlockPos(5, y - 4, 5), Blocks.DEEPSLATE_IRON_ORE.getDefaultState());
            ow.setBlockState(new BlockPos(3, y - 2, 2), Blocks.COAL_ORE.getDefaultState());
            p.interactionManager.tryBreakBlock(new BlockPos(3, y - 1, 3));
        });
        after(20, () -> {
            check("a named pickaxe takes out the whole vein, whatever rock it lies in", () -> lying(Items.RAW_IRON) == 5 && ow.getBlockState(new BlockPos(5, y - 4, 5)).isAir());
            check("and no other ore", () -> ow.getBlockState(new BlockPos(3, y - 2, 2)).isOf(Blocks.COAL_ORE));
            clean();
            bare();
            thing(Items.IRON_SHOVEL, true);
            for (int i = 1; i <= 5; i++) {
                lay(0, -i, 0, Blocks.DIRT.getDefaultState());
            }
            stands(0.5, 0.5, 0.0F, 90.0F);
            p.interactionManager.tryBreakBlock(new BlockPos(0, y - 1, 0));
        });
        after(10, () -> {
            check("a named shovel goes three deep", () -> IntStream.rangeClosed(1, 3).allMatch(i -> ow.getBlockState(new BlockPos(0, y - i, 0)).isAir()) && ow.getBlockState(new BlockPos(0, y - 4, 0)).isOf(Blocks.DIRT));
            clean();
            bare();
            stands(0.5, 0.5, 0.0F, 0.0F);
            thing(Items.IRON_HOE, true);
            CropBlock wheat = (CropBlock)Blocks.WHEAT;
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    lay(6 + dx, -1, 6 + dz, Blocks.FARMLAND.getDefaultState().with(net.minecraft.block.FarmlandBlock.MOISTURE, 7));
                    lay(6 + dx, 0, 6 + dz, wheat.withAge(dx == 0 && Math.abs(dz) < 2 ? 7 : 2));
                }
            }
            p.interactionManager.tryBreakBlock(new BlockPos(6, y, 6));
            check("a harvest with a named hoe hurries what stands about", () -> wheat.getAge(ow.getBlockState(new BlockPos(5, y, 6))) == 3 && wheat.getAge(ow.getBlockState(new BlockPos(8, y, 8))) == 3 && wheat.getAge(ow.getBlockState(new BlockPos(9, y, 6))) == 2);
            p.interactionManager.tryBreakBlock(new BlockPos(6, y, 7));
            check("not twice at once", () -> wheat.getAge(ow.getBlockState(new BlockPos(5, y, 6))) == 3);
            clean();
            bare();
        });
        after(5, () -> {
            thing(DeepThings.SOUNDER, true);
            thing.setDamage(thing.getMaxDamage() - 1);
            boolean broke = thing.damage(5, ow.getRandom(), p);
            check("an instrument with a name does not break", () -> !broke && thing.getDamage() == thing.getMaxDamage() - 1);
            ow.setTimeOfDay(24000L * 40 + 18000L);
        });
        after(45, () -> ow.setTimeOfDay(24000L * 41 + 500L));
        until("and by morning it is whole again", 100, () -> p.getMainHandStack().getDamage() == 0);
        after(1, () -> {
            thing(Items.FISHING_ROD, true);
            int treasures = 0, fish = 0;
            for (int i = 1; i <= Named.SEVENTH * 2; i++) {
                net.minecraft.entity.projectile.FishingBobberEntity bobber = new net.minecraft.entity.projectile.FishingBobberEntity(p, ow, 0, 0);
                List<ItemStack> got = Lines.caught(bobber, thing, List.of(new ItemStack(Items.COD)));
                boolean cod = got.size() == 1 && got.get(0).isOf(Items.COD);
                treasures += !cod && i % Named.SEVENTH == 0 ? 1 : 0;
                fish += cod && i % Named.SEVENTH != 0 ? 1 : 0;
                bobber.discard();
            }
            int t = treasures, f = fish;
            check("every seventh catch of a named rod is something else than a fish", () -> t == 2 && f == Named.SEVENTH * 2 - 2);
        });
    }

    // ---- what flies
    private static ArrowEntity shot(double aside, Item with) {
        stands(0.5, 0.5, 0.0F, 0.0F);
        ArrowEntity a = new ArrowEntity(ow, p);
        a.setPosition(0.5, y + 1.4, 1.5);
        a.setVelocity(aside, 0.03, 1.6);
        a.setDamage(4.0);
        ow.spawnEntity(a);
        return a;
    }

    private static void shoots(MinecraftServer server) {
        after(5, () -> {
            clean();
            one = mob(EntityType.ZOMBIE, 3.4, 17.5);
            still(one);
            thing(Items.BOW, false);
            arrow = shot(0.0, Items.BOW);
        });
        after(25, () -> {
            check("an arrow of a bow without a name goes where it was sent", () -> one.getHealth() == 150.0F);
            thing(Items.BOW, true);
            arrow = shot(0.0, Items.BOW);
        });
        after(25, () -> {
            note("with a name it took " + (150.0F - one.getHealth()));
            check("of one with a name it bends to a foe", () -> one.getHealth() < 150.0F);
            clean();
        });
        after(2, () -> {
            two = mob(EntityType.ZOMBIE, 0.5, 9.5);
            two.setOnGround(true);
            thing(Items.CROSSBOW, true);
            ((MobEntity)two).setTarget(p);
            arrow = shot(0.0, Items.CROSSBOW);
        });
        until("a bolt of a named crossbow holds whom it hits", 40, () -> two.getHealth() < 150.0F && two.hasStatusEffect(StatusEffects.SLOWNESS));
        after(4, () -> x = two.getZ());
        after(24, () -> check("they stand still", () -> Math.abs(two.getZ() - x) < 0.06));
        until("and go on after a while", 120, () -> Math.abs(two.getZ() - x) > 0.4);
        after(1, () -> {
            clean();
            stands(0.5, 0.5, 0.0F, 0.0F);
            two = mob(EntityType.ZOMBIE, 0.5, 12.5);
            two.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.0);
            thing(Items.TRIDENT, true);
            trident = new TridentEntity(ow, p, thing.copy());
            trident.setPosition(0.5, y + 1.4, 1.5);
            trident.setVelocity(0.0, 0.05, 2.2);
            ow.spawnEntity(trident);
        });
        until("a named trident pulls along whom it has hit", 120, () -> two.getHealth() < 150.0F && two.getZ() < 6.0);
        until("and comes back of itself", 200, () -> trident.isRemoved() || trident.distanceTo(p) < 3.0);
        after(1, () -> {
            clean();
            check("somebody else has none of all this", () -> {
                ServerPlayerEntity q = DevDeepDoor.fake(server, "Friend");
                boolean none = java.util.Arrays.stream(Wake.Kind.values()).noneMatch(k -> Named.is(q, thing, k)) && Named.is(p, thing, Wake.Kind.TRIDENT);
                server.getPlayerManager().remove(q);
                return none;
            });
        });
    }

    // ---- what is worn
    private static void worn(MinecraftServer server) {
        after(5, () -> {
            stands(0.5, 0.5, 0.0F, 0.0F);
            thing(Items.IRON_CHESTPLATE, true);
            p.damage(p.getDamageSources().mobAttack(mob(EntityType.ZOMBIE, 8.5, 8.5)), 400.0F);
            check("a named breastplate does not let one die", () -> p.isAlive() && p.getHealth() == 2.0F);
            check("and knows on which day it was", () -> Wake.saved(thing) == ow.getTimeOfDay() / 24000L);
            clean();
            check("once a day", () -> !ServerLiving.allows(p));
            thing(Items.IRON_LEGGINGS, true);
            well();
            p.setOnGround(false);
            p.fallDistance = 9.0F;
            Named.leaps(p);
            check("with named leggings one jumps once more in the air, and that breaks the fall", () -> p.fallDistance == 0.0F);
            p.fallDistance = 9.0F;
            Named.leaps(p);
            check("once", () -> p.fallDistance == 9.0F);
            p.fallDistance = 0.0F;
            p.setOnGround(true);
        });
        after(10, () -> {
            for (int dx = 0; dx < 6; dx++) {
                lay(6 + dx, -1, 0, Blocks.WATER.getDefaultState());
            }
            thing(Items.IRON_BOOTS, true);
            BlockPos w = new BlockPos(7, y - 1, 0);
            p.teleport(ow, 7.5, y, 0.5, -90.0F, 0.0F);
            check("water does not bear whoever stands", () -> ow.getBlockState(w).getCollisionShape(ow, w, net.minecraft.block.ShapeContext.of(p)).isEmpty());
            p.setSprinting(true);
            check("it bears named boots that run", () -> !ow.getBlockState(w).getCollisionShape(ow, w, net.minecraft.block.ShapeContext.of(p)).isEmpty());
            p.setSneaking(true);
            check("and lets them in if one crouches", () -> ow.getBlockState(w).getCollisionShape(ow, w, net.minecraft.block.ShapeContext.of(p)).isEmpty());
            thing(Items.IRON_BOOTS, false);
            p.setSneaking(false);
            p.setSprinting(true);
            check("other boots it bears never", () -> ow.getBlockState(w).getCollisionShape(ow, w, net.minecraft.block.ShapeContext.of(p)).isEmpty());
            stands(0.5, 0.5, 0.0F, -20.0F);
            thing(Items.ELYTRA, true);
            check("with named wings one takes off from the ground", () -> {
                p.setSneaking(true);
                boolean up = Ways.beats(p);
                return up && p.getVelocity().y > 1.0 && Named.rests(p) > Named.SOARS * 20 - 5;
            });
            p.setOnGround(true);
            check("and not again at once", () -> !Ways.beats(p));
            thing(Items.IRON_HELMET, true);
            check("a named helmet is one its owner sees by", () -> Named.is(p, p.getEquippedStack(EquipmentSlot.HEAD), Wake.Kind.HELMET));
        });
    }

    /** Whether the game would let this one live now, if it came to it. */
    private static final class ServerLiving {
        static boolean allows(ServerPlayerEntity who) {
            return !net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DEATH.invoker().allowDeath(who, who.getDamageSources().starve(), 1.0F);
        }
    }

    // ---- a word in his ear
    private static void whisper(MinecraftServer server) {
        after(5, () -> {
            stands(0.5, 0.5, 0.0F, 0.0F);
            Nights.forced = -1;
            ow.setTimeOfDay(24000L * 50 + 14000L);
            Diver d = Diver.of(p);
            d.deeds &= ~(1 << Sleeper.LAYER);
            d.murmured = -1L;
            p.equipStack(EquipmentSlot.MAINHAND, new ItemStack(DeepThings.TIN));
            DevDeepDoor.listens(p, "deep_tin");
            DevDeepDoor.told(p);
            DevDeepDoor.heard(p);
            p.getMainHandStack().use(ow, p, Hand.MAIN_HAND);
            check("whoever has not the gift hears nothing in it but breathing", () -> !Murmur.hears(p) && !DevDeepDoor.told(p).isEmpty());
            d.deeds |= 1 << Sleeper.LAYER;
            p.getItemCooldownManager().remove(DeepThings.TIN);
            p.getMainHandStack().use(ow, p, Hand.MAIN_HAND);
            check("whoever has it is listened to", () -> Murmur.hears(p) && DevDeepDoor.heard(p).contains("packet dreamrift:deep_tin"));
            int moon = ow.getMoonPhase();
            n = moon == 0 ? Murmur.NEW_MOON : Murmur.FULL_MOON;
            check("the moon is as one has asked for it", () -> Murmur.says(p, n) && ow.getMoonPhase() == (n == Murmur.NEW_MOON ? 4 : 0) && ow.getMoonPhase() != moon);
            check("there is a deed for it", () -> done(server, "deep/murmur"));
            check("till he has rested he does not hear that voice again", () -> !Murmur.hears(p) && !Murmur.says(p, Murmur.RAIN) && !ow.isRaining());
            long then = ow.getTimeOfDay();
            ow.setTimeOfDay(24000L * 51 + 13000L);
            check("the next night it stands as it ought to", () -> ow.getMoonPhase() == (int)((51 % 8 + 8) % 8));
            ow.setTimeOfDay(then);
            d.murmured = ow.getTime() - Murmur.RESTS;
            check("after seven days he does", () -> Murmur.hears(p) && Murmur.says(p, Murmur.WHALES));
            check("and that night whales go over the plane", () -> (Murmur.night(server) & Nights.MIGRATION) != 0);
            ow.setTimeOfDay(24000L * 51 + 13000L);
            check("for one night", () -> Murmur.night(server) == 0);
            ow.setTimeOfDay(then);
            net.minecraft.world.GameRules.BooleanRule turns = ow.getGameRules().get(net.minecraft.world.GameRules.DO_WEATHER_CYCLE);
            boolean did = turns.get();
            turns.set(true, server);
            d.murmured = -1L;
            check("rain", () -> Murmur.says(p, Murmur.RAIN) && ow.getLevelProperties().isRaining() && !ow.getLevelProperties().isThundering());
            d.murmured = -1L;
            check("thunder", () -> Murmur.says(p, Murmur.THUNDER) && ow.getLevelProperties().isThundering());
            d.murmured = -1L;
            check("and a clear sky", () -> Murmur.says(p, Murmur.CLEAR) && !ow.getLevelProperties().isRaining());
            turns.set(false, server);
            d.murmured = -1L;
            check("where the weather is to stand still nobody talks him into rain, and one may ask for something else", () -> !Murmur.says(p, Murmur.RAIN) && !ow.getLevelProperties().isRaining() && Murmur.hears(p));
            turns.set(did, server);
            check("he does not hear what cannot be said", () -> {
                d.murmured = -1L;
                return !Murmur.says(p, 7) && !Murmur.says(p, -1);
            });
            Nights.forced = 0;
            // the trophy
            check("without her phantoms may come", () -> !BottomBlocks.Folded.keeps(ow, p.getBlockPos()));
            lay(10, 2, 10, DeepThings.FOLDED.getDefaultState());
            check("where she hangs folded they do not", () -> BottomBlocks.Folded.keeps(ow, p.getBlockPos()));
            check("nor farther off than she keeps", () -> !BottomBlocks.Folded.keeps(ow, new BlockPos(10 + BottomBlocks.KEEPS + 4, y, 10)));
            lay(10, 2, 10, Blocks.AIR.getDefaultState());
            check("and when she has been taken down they may again", () -> !BottomBlocks.Folded.keeps(ow, p.getBlockPos()));
        });
    }
}
