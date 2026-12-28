package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.in;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;
import static com.windykindy49.dreamrift.quiet.DevQuiet.pockets;
import static com.windykindy49.dreamrift.quiet.DevQuiet.sit;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.quiet.entity.LightEntity;
import com.windykindy49.dreamrift.quiet.entity.SeatEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.event.GameEvent;

/** q1: how one gets there, what is there, how one is heard, and how one gets out again with all that is one's own. */
final class DevQuietIn {
    static int whole;
    static BlockPos at, chair, grown, by;
    static ServerPlayerEntity p, stranger;
    static VillagerEntity child, man;
    static String had;
    static float depth;
    static Duty duty;
    static MobEntity foe;
    static Vec3d stood;

    private DevQuietIn() {
    }

    static void script(MinecraftServer server) {
        after(1, () -> {
            Duty.waits = true;
            at = new BlockPos(600, 150, 600);
            DevHouses.hold(ow, at, true);
            DevHouses.land(ow, at, 33);
            DevHouses.room(ow, at, true);
            chair = DevHouses.bed(ow, at.add(-1, 0, -2));
            ow.setBlockState(at.add(3, 0, 3), Blocks.CHEST.getDefaultState());
            ((ChestBlockEntity)ow.getBlockEntity(at.add(3, 0, 3))).setStack(0, new ItemStack(Items.EMERALD, 5));
            ow.setBlockState(at.add(6, 0, 6), Blocks.BRICKS.getDefaultState());
            // and beside the house a second bed, with a grown man in it
            grown = at.add(10, 0, 0);
            by = DevHouses.bed(ow, grown);
            DevSelfTest.night();
            child = DevHouses.sleeper(ow, at.add(-1, 0, -2), true, VillagerProfession.NONE);
            man = DevHouses.sleeper(ow, grown, false, VillagerProfession.LIBRARIAN);
            p = DevQuiet.guest(server, "Watcher", at);
            stranger = DevQuiet.guest(server, "Stranger", at.add(0, 0, 1));
            DreamerState.of(stranger).rank = Dreamer.RANK_NONE;
            p.getInventory().setStack(3, new ItemStack(Items.IRON_SWORD));
            p.getInventory().setStack(4, new ItemStack(Items.WHITE_CARPET, 20));
            p.getInventory().setStack(5, new ItemStack(Items.ENDER_CHEST));
            p.getInventory().setStack(7, new ItemStack(Items.FILLED_MAP));
            p.getInventory().setStack(20, new ItemStack(Items.TORCH, 9));
            p.setHealth(13.0F);
            p.addExperienceLevels(7);
            had = pockets(p);
        });
        after(4, () -> {
            check("a child sleeps, and a grown man", child.isSleeping() && man.isSleeping());
            sit(stranger, chair);
            check("one can sit on the chair", stranger.getVehicle() instanceof SeatEntity);
        });
        after(Duty.NODS + 40, () -> {
            check("whoever has never slept by a headboard does not nod off on it", !SleepManager.isAsleep(stranger) && stranger.getVehicle() instanceof SeatEntity && Duty.all().isEmpty());
            stranger.stopRiding();
            check("one gets up beside it", stranger.getPos().distanceTo(Vec3d.ofBottomCenter(chair)) < 1.9 && stranger.getY() >= chair.getY() - 0.01);
            sit(p, by);
        });
        after(Duty.NODS + 40, () -> {
            check("by a grown man nobody nods off who has not watched over a child yet", !SleepManager.isAsleep(p) && Duty.all().isEmpty() && p.getVehicle() instanceof SeatEntity);
            p.stopRiding();
            // (with a parrot on their shoulder)
            net.minecraft.entity.passive.ParrotEntity parrot = net.minecraft.entity.EntityType.PARROT.create(ow);
            parrot.refreshPositionAndAngles(p.getX(), p.getY(), p.getZ(), 0.0F, 0.0F);
            parrot.setOwner(p);
            ow.spawnEntity(parrot);
            p.setOnGround(true);
            check("a parrot gets up on their shoulder", parrot.mountOnto(p) && !p.getShoulderEntityLeft().isEmpty());
            sit(p, chair);
        });
        until("one nods off by a child", 400, () -> in(p));
        after(2, () -> {
            duty = Duty.of(p.getUuid());
            // (asked by name: whoever is in another world is nobody's owner here)
            List<net.minecraft.entity.passive.ParrotEntity> birds = ow.getEntitiesByClass(net.minecraft.entity.passive.ParrotEntity.class, new net.minecraft.util.math.Box(at).expand(12.0), e -> p.getUuid().equals(e.getOwnerUuid()));
            check("the parrot has stayed by the chair", birds.size() == 1 && p.getShoulderEntityLeft().isEmpty() && p.getShoulderEntityRight().isEmpty());
            birds.forEach(net.minecraft.entity.Entity::discard);
            check("and is on the island, on the same chair", duty != null && duty.phase == Duty.RUNS && p.getVehicle() instanceof SeatEntity s && s.chair().equals(duty.island.dreamt(chair)));
            BlockPos here = duty.island.dreamt(at);
            check("the house is there", duty.world.getBlockState(here.add(4, 1, 1)).isOf(Blocks.OAK_PLANKS) && duty.world.getBlockState(here.add(6, 0, 6)).isOf(Blocks.BRICKS) && duty.world.getBlockState(here.add(0, 0, 4)).isOf(Blocks.OAK_DOOR));
            check("the land about it ends, and there is nothing beyond", duty.world.getBlockState(here.add(20, -1, 0)).isOf(Blocks.GRASS_BLOCK) && duty.world.getBlockState(here.add(32, -1, 0)).isAir());
            check("the bed is one that can be rocked", duty.world.getBlockState(here.add(-1, 0, -2)).isOf(QuietThings.BED) && duty.world.getBlockState(here.add(-1, 0, -1)).isOf(QuietThings.BED));
            WardEntity w = duty.ward.shown;
            check("a child lies in it", w != null && !w.isRemoved() && w.kind() == WardEntity.BABY && w.colour() == net.minecraft.util.DyeColor.BLUE.getId());
            check("one has the pillow in one's hands, and a little light", p.getMainHandStack().isOf(QuietThings.PILLOW) && p.getInventory().count(QuietThings.MOONLIGHT) == Duty.LIGHT);
            check("what is only what it is has come along, what leads elsewhere has not", p.getInventory().count(Items.IRON_SWORD) == 1 && p.getInventory().count(Items.WHITE_CARPET) == 20 && p.getInventory().count(Items.TORCH) == 9
                && p.getInventory().count(Items.ENDER_CHEST) == 0 && p.getInventory().count(Items.FILLED_MAP) == 0);
            SleepingBodyEntity body = SleepManager.body(p.getUuid());
            check("the body sits on the chair", body != null && body.sits() && body.getBlockPos().equals(chair));
            check("the child is kept asleep", child.hasStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.SLEEP));
            check("a night by a child has five hours", duty.hours == 5);
            check("nobody else dreams of what is kept there: the chest", duty.world.getBlockEntity(here.add(3, 0, 3)) instanceof ChestBlockEntity c && (server.isSingleplayer() || c.isEmpty()));
            note("island cut and laid; field in " + duty.field(Field.Gait.FOOT).took + " us");
            depth = duty.ward.left();
        });
        // ---- how one is heard
        after(5, () -> {
            p.stopRiding();
            Vec3d near = Vec3d.ofBottomCenter(duty.island.dreamt(at));
            float was = duty.ward.left();
            duty.world.emitGameEvent(GameEvent.STEP, near, GameEvent.Emitter.of(p, Blocks.OAK_PLANKS.getDefaultState()));
            float bare = was - duty.ward.left();
            p.equipStack(net.minecraft.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
            was = duty.ward.left();
            duty.world.emitGameEvent(GameEvent.STEP, near, GameEvent.Emitter.of(p, Blocks.OAK_PLANKS.getDefaultState()));
            float shod = was - duty.ward.left();
            was = duty.ward.left();
            duty.world.emitGameEvent(GameEvent.STEP, near, GameEvent.Emitter.of(p, Blocks.WHITE_CARPET.getDefaultState()));
            float soft = was - duty.ward.left();
            was = duty.ward.left();
            duty.world.emitGameEvent(GameEvent.STEP, near.add(12.0, 0.0, 0.0), GameEvent.Emitter.of(p, Blocks.OAK_PLANKS.getDefaultState()));
            float far = was - duty.ward.left();
            p.setSneaking(true);
            was = duty.ward.left();
            duty.world.emitGameEvent(GameEvent.STEP, near, GameEvent.Emitter.of(p, Blocks.OAK_PLANKS.getDefaultState()));
            float softly = was - duty.ward.left();
            p.setSneaking(false);
            was = duty.ward.left();
            duty.world.emitGameEvent(GameEvent.BLOCK_PLACE, near.add(12.0, 0.0, 0.0), GameEvent.Emitter.of(p, Blocks.OAK_PLANKS.getDefaultState()));
            float set = was - duty.ward.left();
            was = duty.ward.left();
            duty.world.emitGameEvent(GameEvent.BLOCK_PLACE, near.add(18.0, 0.0, 0.0), GameEvent.Emitter.of(p, Blocks.OAK_PLANKS.getDefaultState()));
            float beyond = was - duty.ward.left();
            note("heard: barefoot " + bare + ", in boots " + shod + ", on wool " + soft + ", twelve blocks off " + far + ", softly " + softly + ", a block set twelve off " + set + ", eighteen off " + beyond);
            check("a step is heard, in boots the more", bare > 0.0F && shod > bare * 2.0F);
            check("on wool it is not, nor from afar, nor when one goes softly", soft == 0.0F && far == 0.0F && softly == 0.0F);
            check("a block that is set down is heard from farther off, and from beyond that nothing is", set > 0.0F && beyond == 0.0F);
        });
        after(2, () -> {
            foe = duty.send(Hours.Who.SLEEPLESS, new Duty.Gate(0, Vec3d.ofBottomCenter(duty.island.dreamt(at.add(0, 0, 1)))), 0);
            foe.setAiDisabled(true);
            p.getInventory().selectedSlot = p.getInventory().main.indexOf(p.getInventory().main.stream().filter(s -> s.isOf(QuietThings.PILLOW)).findFirst().orElse(ItemStack.EMPTY));
        });
        after(24, () -> {
            // the pillow makes no noise, a sword does
            // (nobody ticks a player whose game is not there)
            for (int i = 0; i < 24; i++) {
                p.playerTick();
            }
            float was = duty.ward.left(), health = foe.getHealth();
            PillowItem.strike(p, foe);
            note("the pillow takes " + (health - foe.getHealth()) + " and throws at " + foe.getVelocity());
            check("a blow with the pillow hurts, throws, and is not heard", foe.getHealth() < health && foe.getVelocity().horizontalLength() > 0.4 && duty.ward.left() == was);
            foe.timeUntilRegen = 0;
            was = duty.ward.left();
            foe.damage(p.getDamageSources().playerAttack(p), 5.0F);
            check("any other blow is heard", duty.ward.left() < was);
            p.setHealth(p.getMaxHealth());
            foe.setAiDisabled(false);
            p.teleport(duty.world, foe.getX() + 0.9, foe.getY(), foe.getZ(), 90.0F, 0.0F);
        });
        after(4, () -> foe.setAttacker(p));
        after(26, () -> {
            check("by a cradle whoever is struck does not strike back", foe.getTarget() == null && p.getHealth() == p.getMaxHealth());
            foe.timeUntilRegen = 0;
            foe.damage(p.getDamageSources().playerAttack(p), 100.0F);
            check("whoever is driven off is gone", !duty.foes.containsKey(foe.getUuid()));
        });
        after(25, () -> {
            List<LightEntity> left = duty.world.getEntitiesByClass(LightEntity.class, foe.getBoundingBox().expand(9.0), e -> true);
            note("of the moon there lies " + left.size() + ", and gathered are " + p.getInventory().count(QuietThings.MOONLIGHT));
            check("the moon leaves something of them", left.size() + p.getInventory().count(QuietThings.MOONLIGHT) == Duty.LIGHT + 2);
            stood = p.getPos();
            left.stream().findFirst().ifPresent(e -> p.requestTeleport(e.getX() + 1.5, stood.y, e.getZ()));
        });
        until("it goes to whoever is near", 80, () -> p.getInventory().count(QuietThings.MOONLIGHT) == Duty.LIGHT + 2);
        after(1, () -> p.requestTeleport(stood.x, stood.y, stood.z));
        // ---- hands on the bed
        after(1, () -> {
            depth = duty.ward.left();
            duty.ward.shown.interact(p, net.minecraft.util.Hand.MAIN_HAND);
            check("with both hands on the bed one strikes nobody", Duty.busy(p));
        });
        after(2, () -> check("the bed is rocked", duty.ward.shown.tend() == 2 && duty.ward.left() >= depth));
        after(12, () -> {
            check("and stands still when one lets go", duty.ward.shown.tend() == 0 && !Duty.busy(p));
            ((Sleeper)duty.ward).bare(2);
        });
        for (int i = 0; i < 9; i++) {
            after(4, () -> duty.ward.shown.interact(p, net.minecraft.util.Hand.MAIN_HAND));
        }
        after(2, () -> check("a blanket that has slid is drawn up", duty.ward.shown.cover() == 0));
        // ---- a wall is nothing to them, with a gap in it or without; and what becomes of a wall there changes nothing here
        after(1, () -> {
            BlockPos here = duty.island.dreamt(at);
            whole = duty.field(Field.Gait.FOOT).far(duty.island.index(here.add(5, 0, 0)));
            duty.world.setBlockState(here.add(4, 0, 0), Blocks.AIR.getDefaultState());
            duty.world.setBlockState(here.add(4, 1, 0), Blocks.AIR.getDefaultState());
        });
        after(3, () -> {
            Field f = duty.field(Field.Gait.FOOT);
            BlockPos here = duty.island.dreamt(at);
            int gap = f.far(duty.island.index(here.add(5, 0, 0))), other = f.far(duty.island.index(here.add(-6, 0, 0)));
            note("through the wall " + whole + ", through a gap in it " + gap + ", from behind the house " + other);
            check("a wall keeps nobody back, and a gap in it brings nobody there much sooner", whole > 0 && whole < 90 && gap <= whole && whole <= gap * 1.35 + 4.0);
            check("and here the wall stands", ow.getBlockState(at.add(4, 0, 0)).isOf(Blocks.OAK_PLANKS));
        });
        // ---- struck down: up on one's chair, and back again
        after(1, () -> p.damage(p.getDamageSources().magic(), 1000.0F));
        after(4, () -> {
            check("whoever is struck down starts up on their chair", !SleepManager.isAsleep(p) && p.getWorld() == ow && p.isAlive() && p.getVehicle() instanceof SeatEntity s && s.chair().equals(chair));
            check("with all that is theirs", pockets(p).equals(had) && Math.abs(p.getHealth() - 13.0F) < 0.01F && p.experienceLevel == 7);
            check("the watch goes on without them", duty.phase == Duty.RUNS);
        });
        until("they nod off again by themselves", 500, () -> in(p));
        after(2, () -> {
            check("into the same night", Duty.of(p.getUuid()) == duty && duty.ticks > 200);
            // ---- and over the rim
            p.stopRiding();
            BlockPos o = duty.island.here;
            p.teleport(duty.world, o.getX() + 40.0, o.getY() - 70.0, o.getZ(), 0.0F, 0.0F);
        });
        after(5, () -> check("whoever falls off the rim starts up as well", !SleepManager.isAsleep(p) && p.getVehicle() instanceof SeatEntity && pockets(p).equals(had)));
        until("and is back once more", 500, () -> in(p));
        // ---- somebody is sent there who does not sleep at all
        after(1, () -> {
            BlockPos o = duty.island.here;
            stranger.teleport(duty.world, o.getX() + 45.0, o.getY(), o.getZ(), 0.0F, 0.0F);
        });
        after(2, () -> stranger.damage(stranger.getDamageSources().outOfWorld(), 1000.0F));
        after(3, () -> check("whoever has been sent there and falls is back where everybody begins", stranger.isAlive() && stranger.getWorld() == ow && in(p) && duty.phase == Duty.RUNS));
        // ---- getting up by oneself
        after(100, () -> {
            duty.rises(p);
            check("one is asked once whether to leave a sleeper alone", in(p));
            duty.rises(p);
            check("and then gets up", !SleepManager.isAsleep(p) && p.getWorld() == ow && pockets(p).equals(had));
        });
        after(10, () -> check("and does not nod off again on the same chair", p.getVehicle() instanceof SeatEntity s && s.spent));
        until("when nobody watches any more the sleeper wakes, and nothing is left of it", 900, () -> Duty.all().isEmpty());
        after(3, () -> {
            check("the child has been woken here too", !child.hasStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.SLEEP) && !child.isSleeping());
            check("nothing here has changed", ow.getBlockState(at.add(-1, 0, -2)).isOf(Blocks.BLUE_BED) && ow.getBlockState(chair).isOf(QuietThings.CHAIR) && ((ChestBlockEntity)ow.getBlockEntity(at.add(3, 0, 3))).getStack(0).getCount() == 5);
            int left = 0;
            for (net.minecraft.entity.Entity e : QuietWorld.world(server).iterateEntities()) {
                left++;
            }
            check("nobody is left there", left == 0);
            note("a tick of it: " + Duty.spent / Math.max(1, Duty.counted) + " us on the whole, " + Duty.longest + " at the most");
            note("the longest of each kind of step: " + Duty.STEPS);
            p.stopRiding();
        });
        after(5, () -> {
            child.discard();
            man.discard();
            DevHouses.hold(ow, at, false);
            Duty.waits = false;
            server.getPlayerManager().remove(stranger);
        });
    }
}
