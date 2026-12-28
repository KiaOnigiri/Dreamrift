package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.quiet.block.SpentLightBlock;
import com.windykindy49.dreamrift.quiet.entity.AlarmEntity;
import com.windykindy49.dreamrift.quiet.entity.CreakEntity;
import com.windykindy49.dreamrift.quiet.entity.DraughtEntity;
import com.windykindy49.dreamrift.quiet.entity.LightEntity;
import com.windykindy49.dreamrift.quiet.entity.MosquitoEntity;
import com.windykindy49.dreamrift.quiet.entity.RushCatEntity;
import com.windykindy49.dreamrift.quiet.entity.ShadowEntity;
import com.windykindy49.dreamrift.quiet.entity.ThoughtEntity;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;

/** q5: those who come after midnight, each with what they do and with what is to be done about it. */
final class DevQuietFoes {
    static Duty duty;
    static BlockPos b;
    static ServerPlayerEntity p;
    static DraughtEntity draught;
    static ShadowEntity shadow;
    static CreakEntity creak;
    static ThoughtEntity thought;
    static AlarmEntity alarm;
    static RushCatEntity cat;
    static MosquitoEntity fly;
    static float was, size;
    static int times, count;
    static Vec3d from;

    private DevQuietFoes() {
    }

    private static BlockPos isl(int x, int y, int z) {
        return duty.island.dreamt(b.add(x, y, z));
    }

    @SuppressWarnings("unchecked")
    private static <T extends MobEntity> T come(Hours.Who who, int x, int z) {
        for (MobEntity e : List.copyOf(duty.foes.values())) {
            e.discard();
        }
        duty.foes.clear();
        ((Sleeper)duty.ward).depth = 90.0F;
        return (T)duty.send(who, new Duty.Gate(0, Vec3d.ofBottomCenter(isl(x, 0, z))), 0);
    }

    private static void put(int x, int y, int z, BlockState s) {
        duty.world.setBlockState(isl(x, y, z), s, 3);
    }

    private static BlockState at(int x, int y, int z) {
        return duty.world.getBlockState(isl(x, y, z));
    }

    private static void door(boolean open) {
        ((DoorBlock)Blocks.OAK_DOOR).setOpen(null, duty.world, at(0, 0, 4), isl(0, 0, 4), open);
    }

    private static boolean pillow(MobEntity e, float much) {
        p.setStackInHand(Hand.MAIN_HAND, new ItemStack(QuietThings.PILLOW));
        e.timeUntilRegen = 0;
        return e.damage(p.getDamageSources().playerAttack(p), much);
    }

    /** The same out of the air: they have nothing in their hand then. */
    private static void thrown(MobEntity e) {
        p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
        PillowItem.lands(duty.world, new com.windykindy49.dreamrift.quiet.entity.PillowShotEntity(QuietThings.SHOT, duty.world), p, e, new Vec3d(0.0, 0.0, 1.0), 0.5F);
    }

    private static boolean sword(MobEntity e, float much) {
        p.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        e.timeUntilRegen = 0;
        return e.damage(p.getDamageSources().playerAttack(p), much);
    }

    /** (Nobody is to wake of it: this is only a check.) */
    private static boolean kept(boolean what) {
        ((Sleeper)duty.ward).depth = Math.max(60.0F, ((Sleeper)duty.ward).depth);
        return what;
    }

    /** (for whoever looks for a fault: where it is, and how far it has yet to go) */
    private static void tells(MobEntity e, Field.Gait gait) {
        Field f = duty.field(gait);
        int at = duty.island.index(e.getBlockPos());
        StringBuilder way = new StringBuilder();
        for (int n = 0, on = at; n < 14 && on >= 0; n++) {
            way.append(' ').append(duty.island.at(on).subtract(isl(0, 0, 0)).toShortString()).append('=').append(f.far(on)).append(f.solid(on) ? "#" : "");
            int turn = f.way(on);
            if (turn < 0) {
                break;
            }
            on = Field.go(on, turn);
        }
        note(e.getType().getUntranslatedName() + (e.isRemoved() ? " (gone)" : "") + " is at " + e.getPos().subtract(Vec3d.ofBottomCenter(isl(0, 0, 0))) + ", goes " + e.getVelocity() + ", the door " + at(0, 0, 4) + "; its way:" + way);
    }

    private static int light() {
        return duty.world.getEntitiesByClass(LightEntity.class, new net.minecraft.util.math.Box(isl(0, 0, 0)).expand(24.0), e -> true).size();
    }

    static void script(MinecraftServer server) {
        after(1, () -> {
            Duty.waits = true;
            Duty.probes = true;
            DevSelfTest.night();
            b = new BlockPos(3300, 150, 600);
            DevHouses.hold(ow, b, true);
            DevHouses.land(ow, b, 33);
            DevHouses.room(ow, b, true);
            BlockPos chair = DevHouses.bed(ow, b.add(-1, 0, -2));
            DevHouses.sleeper(ow, b.add(-1, 0, -2), false, VillagerProfession.FARMER);
            ow.setBlockState(b.add(3, 0, 3), Blocks.TORCH.getDefaultState());
            ow.setBlockState(b.add(3, 1, 0), Blocks.WALL_TORCH.getDefaultState().with(net.minecraft.block.WallTorchBlock.FACING, Direction.WEST));
            ow.setBlockState(b.add(0, 3, 0), Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
            ow.setBlockState(b.add(-3, 0, 0), Blocks.RED_CANDLE.getDefaultState().with(Properties.LIT, true));
            // (not behind the back of the chair: a draught that goes about the bed does not blow through that)
            ow.setBlockState(b.add(3, 0, 0), Blocks.JACK_O_LANTERN.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.SOUTH));
            p = DevQuietWays.DevSelfTestPlayer.any(server);
            duty = null;
            times = chair.getX();
        });
        after(6, () -> duty = Duty.probe(ow, Ward.by(ow, b.add(1, 0, -2), p)));
        until("the room is laid", 600, () -> duty.phase == Duty.READY);
        after(1, () -> {
            duty.phase = Duty.RUNS;
            duty.ticks = duty.ten + 10;
            check("the lamps of the house burn there", at(3, 0, 3).isOf(Blocks.TORCH) && at(0, 3, 0).isOf(Blocks.LANTERN) && at(-3, 0, 0).get(Properties.LIT) && at(3, 0, 0).isOf(Blocks.JACK_O_LANTERN));
        });
        // ---- the draught
        after(4, () -> draught = come(Hours.Who.DRAUGHT, 0, 9));
        until("where everything is shut a draught whistles at the door and goes elsewhere", DraughtEntity.WHISTLES + 260, () -> kept(!duty.foes.containsValue(draught) && draught.isRemoved()));
        after(1, () -> {
            check("and nothing has gone out", at(3, 0, 3).isOf(Blocks.TORCH) && at(-3, 0, 0).get(Properties.LIT) && !at(0, 0, 4).get(DoorBlock.OPEN));
            // (a doorway without a door, and cloth in it)
            was = duty.field(Field.Gait.AIR).far(duty.island.index(isl(0, 0, 9)));
            put(0, 1, 4, Blocks.AIR.getDefaultState());
            put(0, 0, 4, Blocks.AIR.getDefaultState());
        });
        after(3, () -> {
            size = duty.field(Field.Gait.AIR).far(duty.island.index(isl(0, 0, 9)));
            put(0, 1, 4, Blocks.RED_WALL_BANNER.getDefaultState().with(net.minecraft.block.WallBannerBlock.FACING, Direction.SOUTH));
        });
        after(3, () -> {
            float cloth = duty.field(Field.Gait.AIR).far(duty.island.index(isl(0, 0, 9)));
            check("cloth in a doorway is as good as a door against a draught: " + was + ", open " + size + ", cloth " + cloth, size < 120.0F && cloth >= 400.0F && was >= 400.0F);
            BlockState d = Blocks.OAK_DOOR.getDefaultState().with(DoorBlock.FACING, Direction.NORTH);
            duty.world.setBlockState(isl(0, 0, 4), d, 18);
            duty.world.setBlockState(isl(0, 1, 4), d.with(DoorBlock.HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER), 18);
            door(true);
        });
        after(4, () -> draught = come(Hours.Who.DRAUGHT, 0, 9));
        until("where a door stands open it comes in, and to the bed", 420, () -> {
            if (duty.ticks % 40 == 0) {
                tells(draught, Field.Gait.AIR);
            }
            return kept(draught.there());
        });
        until("one light after another goes out", 300, () -> kept(at(3, 0, 3).isOf(QuietThings.SPENT) && at(3, 1, 0).isOf(QuietThings.SPENT) && at(0, 3, 0).isOf(QuietThings.SPENT) && !at(-3, 0, 0).get(Properties.LIT) && at(3, 0, 0).isOf(QuietThings.SPENT)));
        after(1, () -> {
            check("the door has fallen shut behind it", !at(0, 0, 4).get(DoorBlock.OPEN));
            check("of a torch there is a torch with a black head", at(3, 0, 3).get(SpentLightBlock.LOOKS) == SpentLightBlock.Looks.TORCH && at(3, 1, 0).get(SpentLightBlock.LOOKS) == SpentLightBlock.Looks.WALL
                && at(3, 1, 0).get(SpentLightBlock.FACING) == Direction.WEST && at(0, 3, 0).get(SpentLightBlock.LOOKS) == SpentLightBlock.Looks.AS_IT_WAS);
        });
        until("it is dark there", 60, () -> kept(duty.world.getLightLevel(net.minecraft.world.LightType.BLOCK, isl(2, 0, 3)) == 0));
        until("it pulls the blanket off", 200, () -> kept(((Sleeper)duty.ward).shown.cover() > 0));
        after(1, () -> {
            float h = draught.getHealth();
            check("a sword goes through it", !sword(draught, 6.0F) && draught.getHealth() == h);
            check("a pillow does not", pillow(draught, 3.0F) && draught.getHealth() < h);
            float then = draught.getHealth();
            thrown(draught);
            check("nor does one that has been thrown", draught.getHealth() < then);
            count = light();
            pillow(draught, 30.0F);
        });
        after(2, () -> {
            check("and it is gone, and the moon leaves something of it", !duty.foes.containsValue(draught) && light() == count + 2);
            for (int[] q : new int[][]{{3, 0, 3}, {3, 1, 0}, {0, 3, 0}, {-3, 0, 0}, {3, 0, 0}}) {
                check("a touch lights it again: " + at(q[0], q[1], q[2]).getBlock(), SpentLightBlock.lights(duty.world, isl(q[0], q[1], q[2])));
            }
            check("and everything is what it was", at(3, 0, 3).isOf(Blocks.TORCH) && at(3, 1, 0).isOf(Blocks.WALL_TORCH) && at(0, 3, 0).isOf(Blocks.LANTERN) && at(0, 3, 0).get(LanternBlock.HANGING) && at(-3, 0, 0).get(Properties.LIT)
                && at(3, 0, 0).isOf(Blocks.JACK_O_LANTERN) && at(3, 0, 0).get(Properties.HORIZONTAL_FACING) == Direction.SOUTH);
            // ---- the shadow: first it has to be dark
            for (int[] q : new int[][]{{3, 0, 3}, {3, 1, 0}, {0, 3, 0}, {-3, 0, 0}, {3, 0, 0}}) {
                put(q[0], q[1], q[2], Blocks.AIR.getDefaultState());
            }
            door(true);
            while (((Sleeper)duty.ward).shown.cover() > 0) {
                ((Sleeper)duty.ward).shown.cover(0);
            }
        });
        after(4, () -> shadow = come(Hours.Who.SHADOW, 0, 9));
        until("a shadow comes along the floor, and sits down on one's chest", 500, () -> kept(shadow.sits() && shadow.getPos().distanceTo(duty.chest()) < 0.3));
        after(2, () -> {
            check("it weighs on them", duty.pressed());
            was = duty.ward.left();
            duty.soothes(20.0F);
            duty.ward.tended(p, 5);
            check("and nothing one does for them is of any use now", duty.ward.left() <= was);
            float h = shadow.getHealth();
            check("a blow goes through it", !sword(shadow, 8.0F) && !pillow(shadow, 8.0F) && shadow.getHealth() == h);
            float heard = duty.ward.left();
            shadow.emitGameEvent(net.minecraft.world.event.GameEvent.ENTITY_DAMAGE);
            check("nor does anybody hear it dwindle", duty.ward.left() == heard);
            check("a torch in one's hand is a lamp, a stick is none", ShadowEntity.lamp(new ItemStack(Items.TORCH)) && ShadowEntity.lamp(new ItemStack(Items.LANTERN)) && !ShadowEntity.lamp(new ItemStack(Items.STICK)));
        });
        after(40, () -> {
            check("they sleep the worse for it", duty.ward.left() < was - 0.015);
            put(0, 0, -1, Blocks.TORCH.getDefaultState());
        });
        until("in the light of a lamp it is gone", 160, () -> kept(!duty.foes.containsValue(shadow) && !shadow.isAlive()));
        after(6, () -> {
            check("and they breathe freely again", !duty.pressed());
            put(0, 0, -1, Blocks.AIR.getDefaultState());
            door(true);
        });
        // ---- the creak
        after(4, () -> creak = come(Hours.Who.CREAK, 0, 9));
        until("somebody walks to the bed", 500, () -> kept(creak.there()));
        after(1, () -> {
            check("nobody is to be seen", !creak.seen() && creak.isInvisible());
            was = duty.ward.left();
        });
        after(100, () -> {
            note("the creaking about the bed took " + (was - duty.ward.left()) + " in five seconds");
            check("but it is heard", duty.ward.left() < was - 0.01);
            sword(creak, 1.0F);
            check("a blow shows it", creak.seen() && !creak.isInvisible());
        });
        after(60, () -> check("for a moment", !creak.seen()));
        after(1, () -> {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    if (at(x, 0, z).isAir()) {
                        put(x, 0, z, Blocks.WHITE_CARPET.getDefaultState());
                    }
                }
            }
            creak = come(Hours.Who.CREAK, 0, 9);
            from = creak.getPos();
        });
        after(330, () -> {
            check("where carpets lie it cannot set a foot: " + creak.getPos().subtract(Vec3d.ofBottomCenter(isl(0, 0, 0))), !creak.there() && creak.isAlive());
            check("but it has come up to them", creak.getPos().distanceTo(from) > 2.5);
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    if (at(x, 0, z).isOf(Blocks.WHITE_CARPET)) {
                        put(x, 0, z, Blocks.AIR.getDefaultState());
                    }
                }
            }
        });
        // ---- the thought
        after(3, () -> {
            thought = come(Hours.Who.THOUGHT, 0, 14);
            size = thought.size();
        });
        until("a thought rolls to the bed", 500, () -> kept(thought.there()));
        after(1, () -> {
            check("and has grown on the way: from " + size + " to " + thought.size(), thought.size() > size + 0.2);
            com.windykindy49.dreamrift.quiet.entity.PillowShotEntity.shot(duty.world, thought.getPos().add(3.0, 1.0, 0.0), thought.getPos().add(0.0, 0.3, 0.0));
        });
        after(30, () -> {
            check("a pillow that bursts beside it lets it be", !thought.isRemoved() && kept(thought.isAlive()) && duty.world.getEntitiesByClass(com.windykindy49.dreamrift.quiet.entity.PillowShotEntity.class, thought.getBoundingBox().expand(9.0), e -> true).isEmpty());
            was = duty.ward.left();
            size = thought.size();
        });
        after(60, () -> {
            check("nobody sleeps through that", duty.ward.left() < was - 0.02);
            sword(thought, 3.0F);
            List<MobEntity> now = List.copyOf(duty.foes.values());
            check("struck, it goes to pieces: " + now.size(), thought.isRemoved() && now.size() >= 2 && now.stream().allMatch(e -> e instanceof ThoughtEntity t && t.size() < size));
            thought = (ThoughtEntity)now.get(0);
            for (int i = 1; i < now.size(); i++) {
                now.get(i).discard();
                duty.foes.remove(now.get(i).getUuid());
            }
            count = light();
            times = 0;
        });
        until("whoever takes hold of its end has it undone", 200, () -> {
            if (thought.isAlive() && times++ % 4 == 0) {
                thought.interactMob(p, Hand.MAIN_HAND);
                check("one sees who has hold of it", thought.puller() == null || thought.puller() == p);
            }
            return kept(thought.isRemoved());
        });
        after(2, () -> {
            check("and nothing is left of it but light", duty.foes.isEmpty() && light() >= count + 4);
            alarm = come(Hours.Who.ALARM, 0, 14);
        });
        // ---- the alarm clock
        until("an alarm clock runs to the bed, and rings", 400, () -> alarm.state() == AlarmEntity.RINGING);
        after(1, () -> was = duty.ward.left());
        after(AlarmEntity.RING - 6, () -> check("that costs a great deal of sleep: " + (was - duty.ward.left()), duty.ward.left() < was - 0.18));
        until("and then there is nothing left of it", 60, () -> kept(alarm.isRemoved() && duty.foes.isEmpty()));
        after(1, () -> {
            alarm = come(Hours.Who.ALARM, 0, 9);
            thrown(alarm);
            check("one that is thrown knocks it over", alarm.state() == AlarmEntity.OVER);
            alarm.discard();
            duty.foes.clear();
            alarm = come(Hours.Who.ALARM, 0, 9);
            pillow(alarm, 2.0F);
            check("a pillow knocks it over, and does it no harm", alarm.state() == AlarmEntity.OVER && alarm.getHealth() == alarm.getMaxHealth());
            from = alarm.getPos();
        });
        after(30, () -> {
            check("it lies there and kicks", alarm.state() == AlarmEntity.OVER && Math.hypot(alarm.getX() - from.x, alarm.getZ() - from.z) < 1.5);
            was = duty.ward.left();
            p.setStackInHand(Hand.MAIN_HAND, new ItemStack(QuietThings.PILLOW));
            count = light();
            alarm.interactMob(p, Hand.MAIN_HAND);
            check("the pillow on it, and that is the end of it", alarm.isRemoved() && duty.foes.isEmpty() && light() == count + 3);
        });
        after(3, () -> {
            check("and nobody has heard anything", duty.ward.left() >= was - 0.005);
            alarm = come(Hours.Who.ALARM, 0, 9);
            sword(alarm, 100.0F);
            check("broken, it rings where it stands", alarm.isAlive() && alarm.state() == AlarmEntity.RINGING);
        });
        until("till it has run down", AlarmEntity.RING + 20, () -> kept(alarm.isRemoved()));
        // ---- the cat
        after(1, () -> {
            cat = come(Hours.Who.CAT, 0, 8);
            from = cat.getPos();
        });
        until("at four in the morning a cat is off", 200, () -> kept(cat.getPos().distanceTo(from) > 5.0));
        after(1, () -> {
            var guard = Registries.BLOCK.getEntryList(Muster.GUARDS).flatMap(l -> l.stream().findFirst());
            times = guard.isPresent() ? 1 : 0;
            if (times == 1) {
                BlockState g = guard.get().value().getDefaultState();
                for (int i = -6; i <= 6; i++) {
                    for (int k = 6; k <= 12; k++) {
                        if ((i + k) % 2 == 0) {
                            put(i, 0, k, g);
                        }
                    }
                }
                cat.refreshPositionAndAngles(isl(0, 0, 9), 0.0F, 0.0F);
            }
        });
        until("whatever stands guard in its way goes over", 400, () -> {
            boolean over = times == 0;
            for (int i = -6; i <= 6; i++) {
                for (int k = 6; k <= 12; k++) {
                    over |= Foes.down(duty.world, isl(i, 0, k));
                }
            }
            return kept(over);
        });
        after(1, () -> {
            for (int i = -6; i <= 6; i++) {
                for (int k = 6; k <= 12; k++) {
                    put(i, 0, k, Blocks.AIR.getDefaultState());
                }
            }
            float h = cat.getHealth();
            sword(cat, 9.0F);
            check("nobody strikes the cat", cat.getHealth() == h);
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            times = 0;
        });
        until("stroked three times it comes to its senses", 200, () -> {
            if (times++ % 16 == 0) {
                cat.interactMob(p, Hand.MAIN_HAND);
            }
            return kept(cat.ours());
        });
        after(1, () -> {
            // (from out of doors, and everything is shut)
            door(false);
            cat.refreshPositionAndAngles(isl(0, 0, 9), 0.0F, 0.0F);
        });
        until("and lies down by the bed, whatever is shut", 300, () -> kept(cat.squaredDistanceTo(duty.head()) < 10.0 && cat.isInSittingPose()));
        after(20, () -> {
            ((Sleeper)duty.ward).depth = 60.0F;
            was = 0.6F;
        });
        after(100, () -> {
            check("one sleeps the better for its purring: " + duty.ward.left(), duty.ward.left() > was + 0.02);
            fly = (MosquitoEntity)duty.send(Hours.Who.MOSQUITO, new Duty.Gate(0, Vec3d.ofBottomCenter(isl(0, 0, 3))), 0);
        });
        until("and whatever flies there it sees to", 500, () -> kept(fly == null || !fly.isAlive()));
        after(1, () -> {
            check("the cat is still there", cat.isAlive() && cat.ours());
            duty.over();
            Duty.waits = false;
            Duty.probes = false;
        });
    }
}
