package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.blocksInPlot;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.d;
import static com.windykindy49.dreamrift.DevSelfTest.inPlot;
import static com.windykindy49.dreamrift.DevSelfTest.ow;

import com.google.gson.JsonParser;
import com.windykindy49.dreamrift.core.DreamLife;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Gaze;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.Remembered;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.WeakRaid;
import com.windykindy49.dreamrift.item.DreamItems;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.DrownedEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PillagerEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.VillagerProfession;
import net.minecraft.village.raid.Raid;

/**
 * What the concept says of playing alone: what creatures remember and the map folded of three shards; a thread of sleep on a
 * villager and a look out of its eyes; a seed in the dream of a raid captain and the raid that comes weakened; a horse in the dream
 * and on the plane; the lasting dream of a villager that grows with its trade.
 */
public final class DevSelfTest5w {
    private static ServerPlayerEntity p;
    private static DrownedEntity drowned;
    private static PillagerEntity captain;
    private static VillagerEntity villager;
    private static HorseEntity horse;
    private static int cobbles, benches;

    private DevSelfTest5w() {
    }

    private static <T extends MobEntity> T put(T mob, double x, double z, boolean asleep) {
        mob.refreshPositionAndAngles(x, Y, z, 0.0F, 0.0F);
        mob.setPersistent();
        mob.setAiDisabled(true);
        ow.spawnEntity(mob);
        if (asleep) {
            Slumber.sleep(mob, 12000);
        }
        return mob;
    }

    private static int shardsInPlot() {
        int n = 0;
        for (ItemEntity e : inPlot(ItemEntity.class)) {
            n += Remembered.is(e.getStack()) ? 1 : 0;
        }
        return n;
    }

    /** Takes the shards of creatures' memories out of the dreamer's pockets (and nothing else: what the other sittings count stays). */
    private static void noShards() {
        for (int i = 0; i < p.getInventory().size(); i++) {
            if (Remembered.is(p.getInventory().getStack(i))) {
                p.getInventory().setStack(i, ItemStack.EMPTY);
            }
        }
    }

    /** One of the shards the dreamer carries. */
    private static ItemStack held() {
        for (int i = 0; i < p.getInventory().size(); i++) {
            if (Remembered.is(p.getInventory().getStack(i))) {
                return p.getInventory().getStack(i);
            }
        }
        return ItemStack.EMPTY;
    }

    private static int carried() {
        int n = 0;
        for (int i = 0; i < p.getInventory().size(); i++) {
            n += Remembered.is(p.getInventory().getStack(i)) ? 1 : 0;
        }
        return n;
    }

    static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevSelfTest.p;
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.clearStatusEffects();
            p.setHealth(20.0F);
            p.teleport(ow, 6.5, Y, 6.5, 0.0F, 0.0F);
            DevSelfTest.night();
            drowned = put(EntityType.DROWNED.create(ow), 20.5, 6.5, true);
            captain = EntityType.PILLAGER.create(ow);
            captain.setPatrolLeader(true);
            captain.equipStack(EquipmentSlot.HEAD, Raid.getOminousBanner());
            put(captain, 20.5, 9.5, true);
            villager = EntityType.VILLAGER.create(ow);
            villager.setVillagerData(villager.getVillagerData().withProfession(VillagerProfession.CARTOGRAPHER).withLevel(3));
            villager.setExperience(1);
            put(villager, 20.5, 12.5, true);
            horse = EntityType.HORSE.create(ow);
            horse.setTame(true);
            horse.setOwnerUuid(p.getUuid());
            horse.saddle(null);
            put(horse, 9.5, 8.5, false);
            // ---- what is described
            Remembered.Memory ship = Remembered.of(drowned), chart = Remembered.of(villager);
            VillagerEntity farmer = EntityType.VILLAGER.create(ow);
            farmer.setVillagerData(farmer.getVillagerData().withProfession(VillagerProfession.FARMER));
            String bad;
            try {
                Remembered.read(new Identifier("dreamrift_test", "dreamrift_memories/none.json"), JsonParser.parseString("{\"creatures\": [\"minecraft:no_such_thing\"], \"remembers\": [\"minecraft:igloo\"]}").getAsJsonObject());
                bad = null;
            } catch (Exception e) {
                bad = e.getMessage();
            }
            check("four memories of creatures come with the mod: a cartographer's, an enderman's, a drowned's, a pillager's; a villager of another trade remembers no place",
                Remembered.all().size() == 4 && ship != null && ship.place().equals("shipwreck") && chart != null && chart.place().equals("chart") && Remembered.of(farmer) == null
                    && Remembered.of(captain) != null && Remembered.of(EntityType.ENDERMAN.create(ow)) != null && Remembered.of(EntityType.COW.create(ow)) == null);
            check("a memory described badly is refused with a word of what is wrong", bad != null && bad.contains("no_such_thing"));
            ItemStack one = Remembered.shard(ship, drowned);
            check("its shard is a shard of memory that says whose it is, what place, and that three fold into a map", Remembered.is(one) && DreamItems.Shard.read(DreamItems.Shard.data(one)).size() == 3);
            check("the captain of a patrol is known for one, and no other raider is", WeakRaid.captain(captain) && !WeakRaid.captain(EntityType.PILLAGER.create(ow)) && !WeakRaid.captain(drowned));
            p.removeStatusEffect(ModEffects.WEARINESS);
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            List<AbstractHorseEntity> twins = new ArrayList<>(inPlot(AbstractHorseEntity.class));
            twins.removeIf(h -> !DreamLife.steed(h));
            Dreamrift.LOG.info("SELFTEST note: alone: dreaming " + SleepManager.isDreaming(p) + ", horses in the dream " + twins.size());
            check("a tamed horse that stood by the bed comes into the dream, saddled as it was, and the horse in the waking world stays where it was",
                SleepManager.isDreaming(p) && twins.size() == 1 && twins.get(0).isSaddled() && p.getUuid().equals(twins.get(0).getOwnerUuid()) && horse.isAlive());
            check("with the horse under one, one comes out on the plane on it, and the streams do not carry it", !twins.isEmpty() && p.startRiding(twins.get(0), true));
            Plane.enter(p, d());
        });
        after(40, () -> {
            Entity under = p.getVehicle();
            Dreamrift.LOG.info("SELFTEST note: alone: on the plane " + Plane.is(p.getWorld()) + ", riding " + under);
            check("on horseback onto the plane: the horse has come too, and one is on it still", Plane.is(p.getWorld()) && under != null && DreamLife.steed(under) && under.getWorld() == p.getWorld());
            Plane.home(p, d());
        });
        after(40, () -> {
            check("and back into one's dream on it", DreamWorld.isDreamWorld(p.getWorld()) && p.getVehicle() != null && DreamLife.steed(p.getVehicle()));
            p.stopRiding();
            // ---- the dream of a drowned
            check("the dream of a drowned is entered", SleepManager.visit(p, d(), drowned));
        });
        after(5, () -> {
            check("in the dream of a creature that remembers a place lies a shard of that memory, one", shardsInPlot() == 1);
            check("a thread of sleep does not hold on a creature that has no owner, and a seed does not take in its dream", !PlayerDreams.tieCreature(p, d()) && !WeakRaid.seed(p, d())
                && !WeakRaid.seeded(drowned));
            SleepManager.visit(p, d(), drowned);
        });
        after(5, () -> {
            check("the same creature gives one shard a day: a second dream of it has none", shardsInPlot() == 0);
            // ---- the dream of the captain
            check("the dream of a captain is entered", SleepManager.visit(p, d(), captain));
        });
        after(5, () -> {
            boolean took = WeakRaid.seed(p, d());
            check("in the dream of the captain of a patrol a seed takes, once", took && WeakRaid.seeded(captain) && !WeakRaid.seed(p, d()));
            // ---- the dream of a villager
            check("the dream of a villager is entered", SleepManager.visit(p, d(), villager));
        });
        after(5, () -> {
            cobbles = blocksInPlot(Blocks.COBBLESTONE);
            benches = blocksInPlot(Blocks.CARTOGRAPHY_TABLE);
            Dreamrift.LOG.info("SELFTEST note: alone: the dream of a cartographer of the third level: cobblestone " + cobbles + ", cartography tables " + benches + ", shards " + shardsInPlot());
            check("the dream of a villager has the bench of its trade at the stall, and a cartographer's has a shard of what he has charted", benches == 1 && shardsInPlot() == 1);
            check("a thread of sleep is tied to a villager in its dream", PlayerDreams.tieCreature(p, d()) && PlayerDreams.tiedAny(p, d()).who() == villager);
            VillagerEntity novice = EntityType.VILLAGER.create(ow);
            novice.setVillagerData(novice.getVillagerData().withProfession(VillagerProfession.CARTOGRAPHER).withLevel(1));
            put(novice, 23.5, 12.5, true);
            MADE_LATE.add(novice);
            SleepManager.visit(p, d(), novice);
        });
        after(5, () -> {
            int small = blocksInPlot(Blocks.COBBLESTONE);
            Dreamrift.LOG.info("SELFTEST note: alone: the dream of a novice: cobblestone " + small);
            check("the dream of a villager grows with its trade: a novice's islet is the smaller", small > 100 && cobbles > small + 60);
            SleepManager.visit(p, d(), villager);
        });
        after(5, () -> {
            check("and it is a lasting dream: the same villager's is the same islet again", blocksInPlot(Blocks.COBBLESTONE) == cobbles && blocksInPlot(Blocks.CARTOGRAPHY_TABLE) == 1);
            // ---- out of the eyes of the villager: it has to be awake
            boolean asleepNo = !Gaze.throughCreature(p, villager);
            Slumber.rouse(villager);
            boolean looks = Gaze.throughCreature(p, villager);
            check("through the eyes of the one the thread is tied to: not while it sleeps; when it is awake, yes", asleepNo && looks && Gaze.looking(p) && p.getCameraEntity() == villager && p.getWorld() == ow);
        });
        after(10, () -> {
            Gaze.end(p);
            check("the look over, the dreamer is back in the dream, asleep", !Gaze.looking(p) && SleepManager.isAsleep(p) && DreamWorld.isDreamWorld(p.getWorld()) && p.getCameraEntity() == p);
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(10, () -> {
            p.clearStatusEffects();
            p.setHealth(20.0F);
            // ---- three shards fold into a map
            Remembered.Memory chart = Remembered.of(villager), ship = Remembered.of(drowned);
            noShards();
            p.getInventory().insertStack(Remembered.shard(chart, villager));
            p.getInventory().insertStack(Remembered.shard(chart, villager));
            boolean few = Remembered.fold(p, held()) == null && carried() == 2;
            p.getInventory().insertStack(Remembered.shard(chart, villager));
            BlockPos charted = Remembered.place(ow, chart, villager.getBlockPos());
            ItemStack map = charted == null ? null : Remembered.fold(p, held());
            Dreamrift.LOG.info("SELFTEST note: alone: what the cartographer has charted " + charted + ", the map " + map + ", shards left " + carried());
            check("two shards are too few and are left with one; three of one kind fold into a map to the place, and the three are gone", few && (charted == null ? carried() == 3
                : map != null && map.getItem() instanceof FilledMapItem && map.hasCustomName() && carried() == 0));
            // (on a flat world there is no sea and no ship in it: the memory is too faint, and nothing is taken)
            noShards();
            for (int i = 0; i < 3; i++) {
                p.getInventory().insertStack(Remembered.shard(ship, drowned));
            }
            BlockPos sunk = Remembered.place(ow, ship, drowned.getBlockPos());
            ItemStack to = Remembered.fold(p, held());
            check("where the place is not to be found the shards are left with one", sunk == null ? to == null && carried() == 3 : to != null && carried() == 0);
            noShards();
            // ---- the weak raid
            captain.damage(ow.getDamageSources().playerAttack(p), 1000.0F);
            boolean omen = d().memory.getBoolean("weak_omen");
            Raid raid = new Raid(7001, ow, p.getBlockPos());
            WeakRaid.raised(p, raid);
            PillagerEntity raider = EntityType.PILLAGER.create(ow);
            raider.refreshPositionAndAngles(24.5, Y, 6.5, 0.0F, 0.0F);
            ow.spawnEntity(raider);
            WeakRaid.joins(ow, raid, raider);
            Raid other = new Raid(7002, ow, p.getBlockPos());
            PillagerEntity sound = EntityType.PILLAGER.create(ow);
            sound.refreshPositionAndAngles(24.5, Y, 9.5, 0.0F, 0.0F);
            ow.spawnEntity(sound);
            WeakRaid.joins(ow, other, sound);
            Dreamrift.LOG.info("SELFTEST note: alone: omen " + omen + ", weak raid " + WeakRaid.weak(ow, raid) + ", a raider of it " + raider.getHealth() + "/" + raider.getMaxHealth()
                + " weak " + raider.hasStatusEffect(StatusEffects.WEAKNESS) + "; a raider of another raid " + sound.getHealth());
            check("whoever kills the captain with a seed in his dream carries a weak omen, and the raid it raises is a weak raid", omen && WeakRaid.weak(ow, raid)
                && !d().memory.getBoolean("weak_omen") && !WeakRaid.weak(ow, other));
            check("a raider of a weak raid comes with a fifth less of life, weak and slow; one of another raid comes whole", Math.abs(raider.getHealth() - raider.getMaxHealth() * 0.8F) < 0.01F
                && raider.hasStatusEffect(StatusEffects.WEAKNESS) && raider.hasStatusEffect(StatusEffects.SLOWNESS) && sound.getHealth() == sound.getMaxHealth()
                && !sound.hasStatusEffect(StatusEffects.WEAKNESS));
            raider.discard();
            sound.discard();
            drowned.discard();
            villager.discard();
            horse.discard();
            for (Entity e : MADE_LATE) {
                e.discard();
            }
            MADE_LATE.clear();
            d().memory.remove("threads");
            d().memory.remove("memories_laid");
            DevSelfTest.day();
        });
        after(25, () -> {
            int left = 0;
            for (Entity e : Plane.world(server).iterateEntities()) {
                left += DreamLife.steed(e) ? 1 : 0;
            }
            check("no horse out of a dream is left on the plane when its owner has woken", left == 0);
        });
    }

    private static final List<Entity> MADE_LATE = new ArrayList<>();
}
