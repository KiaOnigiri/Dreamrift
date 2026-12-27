package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.blocksInPlot;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.d;
import static com.windykindy49.dreamrift.DevSelfTest.inPlot;
import static com.windykindy49.dreamrift.DevSelfTest.ow;

import com.google.gson.JsonParser;
import com.windykindy49.dreamrift.core.DayDiary;
import com.windykindy49.dreamrift.core.DiaryEvents;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.DreamMoteEntity;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import java.util.List;
import net.minecraft.advancement.Advancement;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Events of the day that are described by data: that the files are read and the bad ones are refused with words, that each of the
 * four conditions writes its event into the diary of the one it happened to, that an event that comes once comes once, and that
 * what an event puts into the dream stands there, with a path to it.
 */
public final class DevSelfTest5u {
    private static ServerPlayerEntity p;
    private static int motesBefore;

    private DevSelfTest5u() {
    }

    private static boolean told(String id) {
        for (NbtCompound e : d().diary) {
            if (e.getString("type").equals(DiaryEvents.TYPE) && e.getString("data").equals(id)) {
                return true;
            }
        }
        return false;
    }

    private static String refused(String json) {
        try {
            DiaryEvents.read(new Identifier("dreamrift_test", "tried"), JsonParser.parseString(json).getAsJsonObject());
            return null;
        } catch (Exception e) {
            return String.valueOf(e.getMessage());
        }
    }

    private static void kill(EntityType<? extends LivingEntity> type, double x, double z) {
        LivingEntity e = type.create(ow);
        e.refreshPositionAndAngles(x, Y, z, 0.0F, 0.0F);
        ow.spawnEntity(e);
        e.damage(ow.getDamageSources().playerAttack(p), 1000.0F);
    }

    private static void earn(MinecraftServer server, String id) {
        Advancement a = server.getAdvancementLoader().get(new Identifier(id));
        for (String c : new java.util.ArrayList<>((java.util.Collection<String>)p.getAdvancementTracker().getProgress(a).getUnobtainedCriteria())) {
            p.getAdvancementTracker().grantCriterion(a, c);
        }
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
            d().diary.clear();
            // ---- what is described
            DiaryEvents.Event witch = DiaryEvents.get("dreamrift:witch"), spawner = DiaryEvents.get("dreamrift:spawner"), bastion = DiaryEvents.get("dreamrift:bastion");
            check("the events of the day that come with the mod are read from data: a spawner broken, a shrieker broken, a bastion found, a stronghold found, a witch killed",
                witch != null && spawner != null && bastion != null && DiaryEvents.get("dreamrift:stronghold") != null && DiaryEvents.get("dreamrift:shrieker") != null);
            check("each as it is written: its condition, its weight, the islet, the creature and the dreams", witch != null && witch.when().equals(DiaryEvents.KILLED)
                && witch.what().equals("minecraft:witch") && witch.weight() == 38 && witch.radius() == 3 && witch.mob() == EntityType.WITCH && witch.mobs() == 1 && witch.dreams() == 3
                && witch.blocks().size() == 11 && witch.floor().isOf(Blocks.MUD) && !witch.once() && spawner.when().equals(DiaryEvents.BROKE) && spawner.radius() == 5 && bastion.once());
            check("another pack's events are read beside them", DiaryEvents.get("dreamrift_test:nether") != null && DiaryEvents.get("dreamrift_test:pig_once") != null);
            check("an event described badly is left out, and the others are not the worse for it", DiaryEvents.get("dreamrift_test:bad_two") == null && DiaryEvents.get("dreamrift_test:bad_key") == null
                && DiaryEvents.get("dreamrift_test:bad_far") == null && DiaryEvents.all().size() == 7);
            String two = refused("{\"when\": {\"killed\": \"minecraft:cow\", \"broke\": \"minecraft:stone\"}, \"puts\": {}}"),
                none = refused("{\"when\": {}, \"puts\": {}}"),
                key = refused("{\"when\": {\"broke\": \"minecraft:stone\"}, \"puts\": {\"build\": {\"key\": {\"a\": \"minecraft:stone\"}, \"layers\": [[\"ab\"]]}}}"),
                far = refused("{\"when\": {\"broke\": \"minecraft:stone\"}, \"puts\": {\"radius\": 3, \"blocks\": [{\"at\": [9, 0, 0], \"block\": \"minecraft:stone\"}]}}"),
                mob = refused("{\"when\": {\"broke\": \"minecraft:stone\"}, \"puts\": {\"mob\": {\"type\": \"minecraft:no_such_thing\"}}}"),
                tag = refused("{\"when\": {\"entered\": \"#minecraft:somewhere\"}, \"puts\": {}}");
            Dreamrift.LOG.info("SELFTEST note: diary data: refused with: " + two + " | " + none + " | " + key + " | " + far + " | " + mob + " | " + tag);
            check("and it is said what is wrong with it: two conditions, none, a letter the key does not name, a block off the islet, a creature that is not, a tag where none can be",
                two != null && two.contains("two conditions") && none != null && none.contains("none of") && key != null && key.contains("'b'") && far != null && far.contains("off the islet")
                    && mob != null && mob.contains("no_such_thing") && tag != null && tag.contains("#minecraft:somewhere"));

            // ---- broke
            BlockPos cage = new BlockPos(9, Y, 6);
            ow.setBlockState(cage, Blocks.SPAWNER.getDefaultState());
            p.interactionManager.tryBreakBlock(cage);
            boolean brokeTold = told("dreamrift:spawner");
            ow.setBlockState(cage, Blocks.STONE.getDefaultState());
            p.interactionManager.tryBreakBlock(cage);
            check("breaking the block an event names writes it into the diary of who broke it, and breaking another block writes nothing", brokeTold && d().diary.size() == 1);
            // ---- killed; and an event that comes once (named by a tag of creatures)
            kill(EntityType.WITCH, 9.5, 8.5);
            check("killing the creature an event names writes it down", told("dreamrift:witch") && d().diary.size() == 2);
            kill(EntityType.PIG, 9.5, 9.5);
            boolean first = told("dreamrift_test:pig_once");
            d().diary.removeIf(e -> e.getString("data").equals("dreamrift_test:pig_once"));
            kill(EntityType.PIG, 9.5, 9.5);
            kill(EntityType.WITCH, 9.5, 8.5);
            check("an event that comes once is written down once and never again; one that does not, every day it happens, and once a day", first && !told("dreamrift_test:pig_once")
                && d().known.contains("diary.dreamrift_test:pig_once") && told("dreamrift:witch") && d().diary.size() == 2);
            // ---- advancement: what was earned before the diary first looked is another day's
            // (the diary has looked at this dreamer already, in the sleeps of other sittings: for this check it has not)
            d().known.removeIf(k -> k.startsWith("diary."));
            earn(server, "minecraft:nether/find_bastion");
            DiaryEvents.poll(p, d());
            boolean before = !told("dreamrift:bastion") && d().known.contains("diary.dreamrift:bastion");
            earn(server, "minecraft:story/follow_ender_eye");
            DiaryEvents.poll(p, d());
            boolean earned = told("dreamrift:stronghold");
            d().diary.removeIf(e -> e.getString("data").equals("dreamrift:stronghold"));
            DiaryEvents.poll(p, d());
            check("an advancement earned since the last sleep is written down as one falls asleep, once; what was earned before the diary first looked is not", before && earned
                && !told("dreamrift:stronghold"));
            // ---- entered
            ServerWorld nether = server.getWorld(World.NETHER);
            p.teleport(nether, 0.5, 200.0, 0.5, 0.0F, 0.0F);
        });
        after(3, () -> {
            boolean entered = told("dreamrift_test:nether");
            p.teleport(ow, 6.5, Y, 6.5, 0.0F, 0.0F);
            p.setHealth(20.0F);
            p.extinguish();
            check("coming into the dimension an event names writes it down", entered);
        });
        after(5, () -> {
            // ---- the dream: four are written, three come. The spawner (48), the stronghold (46), the islet of the other pack (here 40); the witch (38) is the faintest
            d().diary.clear();
            DayDiary.note(p, DiaryEvents.TYPE, "dreamrift:spawner", 48);
            DayDiary.note(p, DiaryEvents.TYPE, "dreamrift:stronghold", 46);
            DayDiary.note(p, DiaryEvents.TYPE, "dreamrift:witch", 38);
            DayDiary.note(p, DiaryEvents.TYPE, "dreamrift_test:nether", 40);
            // (and one the data no longer describes, brighter than all: it brings nothing and takes no one's place)
            DayDiary.note(p, DiaryEvents.TYPE, "dreamrift_test:gone", 99);
            p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            SleepManager.fallAsleep(p, false);
        });
        after(5, () -> {
            ServerWorld dw = DreamWorld.world(server);
            boolean dreaming = SleepManager.isDreaming(p);
            int bars = blocksInPlot(Blocks.IRON_BARS), moss = blocksInPlot(Blocks.MOSSY_COBBLESTONE), frames = blocksInPlot(Blocks.END_PORTAL_FRAME), bricks = blocksInPlot(Blocks.STONE_BRICKS),
                mud = blocksInPlot(Blocks.MUD), rack = blocksInPlot(Blocks.NETHERRACK), webs = blocksInPlot(Blocks.COBWEB);
            List<ShadeEntity> shades = inPlot(ShadeEntity.class);
            long zombies = shades.stream().filter(s -> s.getSource() == EntityType.ZOMBIE).count(), fish = shades.stream().filter(s -> s.getSource() == EntityType.SILVERFISH).count();
            int motes = inPlot(DreamMoteEntity.class).size();
            Dreamrift.LOG.info("SELFTEST note: diary data: dreaming " + dreaming + " bars " + bars + " mossy " + moss + " frames " + frames + " bricks " + bricks + " mud " + mud + " netherrack " + rack
                + " webs " + webs + " shades " + shades.size() + " (zombie " + zombies + ", silverfish " + fish + ") motes " + motes + " paths " + DreamWorld.LANDINGS.size());
            check("the three brightest come into the dream, each an islet of its own: the cage on its mossy stone, the ring in its old brick, and the islet of the other pack",
                dreaming && bars == 10 && moss >= 80 && webs == 2 && frames == 7 && bricks >= 70 && rack >= 25 && blocksInPlot(Blocks.CRYING_OBSIDIAN) == 1);
            check("the faintest of the four does not come, nor one the data no longer describes; and the diary is empty", mud == 0 && d().diary.isEmpty());
            check("the creatures of an event walk there as shades in their shape, and its dreams lie there", zombies == 1 && fish == 2 && shades.stream().noneMatch(ShadeEntity::isFromDiary) && motes >= 8);
            boolean all = !DreamWorld.LANDINGS.isEmpty();
            int ashore = 0;
            BlockPos o = DreamWorld.origin(d().plot);
            for (BlockPos landing : DreamWorld.LANDINGS) {
                boolean ok = DevSelfTest3b.walkable(dw, p.getBlockPos(), landing);
                if (!ok) {
                    Dreamrift.LOG.error("SELFTEST note: no way on foot from " + p.getBlockPos() + " to " + landing);
                    if (all) {
                        DevSelfTest3b.map(dw, p.getBlockPos(), 90, 30);
                    }
                    BlockPos near = new BlockPos(3, 100, 11);
                    for (int y = 98; y <= 102; y++) {
                        for (int z = 8; z <= 15; z++) {
                            StringBuilder line = new StringBuilder();
                            for (int x = -2; x <= 8; x++) {
                                line.append(net.minecraft.registry.Registries.BLOCK.getId(dw.getBlockState(new BlockPos(x, y, z)).getBlock()).getPath()).append(' ');
                            }
                            Dreamrift.LOG.info("SELFTEST blocks y " + y + " z " + z + " from x -2: " + line);
                        }
                    }
                }
                all &= ok;
                double far = Math.sqrt(landing.getSquaredDistance(o.getX(), landing.getY(), o.getZ()));
                ashore += far >= DiaryEvents.OUT - 6.5 && far <= DiaryEvents.OUT + 6.5 ? 1 : 0;
            }
            Dreamrift.LOG.info("SELFTEST note: diary data: paths " + DreamWorld.LANDINGS.size() + ", of them ashore on an islet of an event " + ashore);
            check("a path leads from the bed to each of the three islets, and can be walked to its end", all && ashore >= 3);
            for (ShadeEntity s : shades) {
                s.discard();
            }
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(10, () -> {
            p.clearStatusEffects();
            p.setHealth(20.0F);
            d().diary.clear();
            DevSelfTest.day();
        });
    }
}
