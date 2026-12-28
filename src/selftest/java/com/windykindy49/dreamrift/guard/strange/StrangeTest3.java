package com.windykindy49.dreamrift.guard.strange;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.anna;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.bob;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.clear;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.click;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.ground;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.hold;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.listen;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.put;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.said;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.times;
import static com.windykindy49.dreamrift.guard.watch.WatchTest1.unground;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.watch.WatchTest1;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** The scarecrow: whom it goes for, what keeps it from it, where it stands after that, what it is to a field, and what it is in a dream. */
public final class StrangeTest3 {
    /** Where it stands, and where somebody is penned in behind glass, in its sight. */
    private static final BlockPos AT = new BlockPos(-300, Y, 640), PEN = AT.add(8, 0, 0);
    private static MinecraftServer server;
    private static final List<MobEntity> rabbits = new java.util.ArrayList<>();
    private static int hops;
    private static MobEntity guest;
    private static BlockPos dreamt;
    private static ScarecrowEntity.Look was;

    private StrangeTest3() {
    }

    private static void note(String s) {
        Dreamrift.LOG.info("SELFTEST note: the scarecrow: " + s);
    }

    private static ScarecrowEntity it() {
        return ScarecrowBlock.entity(ow, AT);
    }

    /** They stand there, by so many blocks from its poles, and look that way. */
    private static void looks(ServerPlayerEntity who, double x, double z, double tx, double tz) {
        looks(who, ow, Vec3d.ofBottomCenter(AT), x, z, tx, tz);
    }

    private static void looks(ServerPlayerEntity who, ServerWorld w, Vec3d o, double x, double z, double tx, double tz) {
        float yaw = (float)(MathHelper.atan2(tz - z, tx - x) * 180.0F / (float)Math.PI) - 90.0F;
        who.teleport(w, o.x + x, o.y, o.z + z, yaw, 0.0F);
        who.setYaw(yaw);
        who.setHeadYaw(yaw);
        who.setPitch(0.0F);
    }

    /** With their back to all of it, and near enough to hear it. */
    private static void away(ServerPlayerEntity who) {
        looks(who, who == bob ? 6.0 : 1.0, 10.0, who == bob ? 6.0 : 1.0, 40.0);
    }

    private static <T extends MobEntity> T pen(EntityType<T> type) {
        T e = put(type, ow, PEN.getX() + 0.5, Y, PEN.getZ() + 0.5, false);
        guest = e;
        return e;
    }

    private static void glass(boolean there) {
        for (Direction d : Direction.Type.HORIZONTAL) {
            for (int y = 0; y < 3; y++) {
                ow.setBlockState(PEN.offset(d).up(y), (there ? Blocks.GLASS : Blocks.AIR).getDefaultState(), 2);
            }
        }
    }

    private static void ready() {
        StrangeStraw.ready(ow, AT);
    }

    private static boolean deed() {
        return anna.getAdvancementTracker().getProgress(server.getAdvancementLoader().get(Dreamrift.id("deeds/scarecrow_takes"))).isDone();
    }

    private static boolean there(Vec3d at, BlockPos where) {
        return at.distanceTo(Vec3d.ofBottomCenter(where)) < 0.9;
    }

    public static void script(MinecraftServer s) {
        server = WatchTest1.server = s;
        after(2, () -> {
            DevSelfTest.night();
            ground(AT, 40);
            for (BlockPos q : BlockPos.iterate(AT.add(-24, 0, -24), AT.add(24, 8, 24))) {
                if (!ow.getBlockState(q).isAir()) {
                    ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
                }
            }
            anna = DevSelfTest.fakePlayer(server, "Annushka");
            bob = DevSelfTest.fakePlayer(server, "Boris");
            away(bob);
            anna.teleport(ow, AT.getX() + 0.5, Y, AT.getZ() + 3.5, 180.0F, 0.0F);
            hold(anna, new ItemStack(Strange.SCARECROW_ITEM));
            click(anna, AT.down(), Direction.UP);
            check("two poles are set up, and somebody hangs on them", ow.getBlockState(AT).isOf(Strange.SCARECROW) && ow.getBlockState(AT.up()).isOf(Strange.SCARECROW)
                && ow.getBlockState(AT.up()).get(ScarecrowBlock.HALF) == DoubleBlockHalf.UPPER && ow.getBlockState(AT).get(ScarecrowBlock.FACING) == Direction.SOUTH && it() != null && !it().out() && anna.getMainHandStack().isEmpty());
            check("it is on the roll, and its chapter is open", Muster.of(server, anna.getUuid()) == 1 && Sonnik.knows(DreamerState.of(anna), "guard_scarecrow"));
            glass(true);
        });
        after(1, () -> com.windykindy49.dreamrift.DevBedDoor.hold(() -> ow.getWorldChunk(AT).getLevelType().isAfter(net.minecraft.server.world.ChunkLevelType.ENTITY_TICKING) && ow.shouldTickEntity(AT)));
        after(12, () -> {
            check("a comparator beside it knows that it is there", ow.getBlockState(AT).getComparatorOutput(ow, AT) == 15 && ow.getBlockState(AT.up()).getComparatorOutput(ow, AT.up()) == 15);
            // ---- as long as somebody looks
            pen(EntityType.ZOMBIE);
            ready();
            looks(anna, 4.0, 9.0, 4.0, 0.0);
        });
        after(40, () -> {
            check("as long as both are looked at nothing happens", guest.isAlive() && !it().out());
            looks(anna, 4.0, 0.0, 8.0, 0.0);
        });
        after(40, () -> {
            check("nor while somebody looks at the zombie", guest.isAlive() && !it().out());
            looks(anna, 4.0, 0.0, 0.0, 0.0);
        });
        after(40, () -> {
            check("nor while somebody looks at it", guest.isAlive() && !it().out() && !deed());
            listen(anna);
            away(anna);
        });
        until("nobody looks", 80, () -> it().out());
        after(1, () -> {
            listen(anna);
            was = it().look();
            note("it stands at " + was + ", the zombie is " + guest.getRemovalReason());
            check("nobody looks, and there is one zombie less", guest.isRemoved() && it().out() && there(was.at(), PEN));
            check("and nothing is left of it", ow.getEntitiesByClass(Entity.class, new Box(PEN).expand(6.0), e -> e instanceof ItemEntity || e instanceof ExperienceOrbEntity).isEmpty());
            check("the deed is done, and there was something to be heard", deed() && times("block.scarecrow.take") == 1 && times("block.scarecrow.rustle") == 1);
            check("its poles are bare, and a comparator knows it", ow.getBlockState(AT).isOf(Strange.SCARECROW) && ow.getBlockState(AT).getComparatorOutput(ow, AT) == 0);
            looks(anna, 4.0, 9.0, 8.0, 0.0);
        });
        after(90, () -> {
            check("it stands there without a stir as long as somebody looks", it().look().equals(was));
            away(anna);
        });
        until("it is back", 160, () -> !it().out());
        after(1, () -> {
            check("and when nobody does it is on its poles again", !it().out() && it().look().pose() < ScarecrowEntity.RESTS && ow.getBlockState(AT).getComparatorOutput(ow, AT) == 15);
            pen(EntityType.ZOMBIE);
        });
        after(20, () -> {
            check("it takes one, and then it waits", guest.isAlive() && !it().out());
            // (it has picked up something of somebody's; the shovel is its own)
            guest.equipStack(EquipmentSlot.OFFHAND, new ItemStack(Items.DIAMOND, 3));
            guest.setEquipmentDropChance(EquipmentSlot.OFFHAND, 2.0F);
            guest.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SHOVEL));
            ready();
        });
        until("the second", 60, () -> guest.isRemoved());
        after(1, () -> {
            List<ItemEntity> left = ow.getEntitiesByClass(ItemEntity.class, new Box(PEN).expand(6.0), e -> true);
            check("and goes for the next after that", guest.isRemoved() && it().out());
            check("what they have picked up somewhere stays, and nothing else", left.size() == 1 && left.get(0).getStack().isOf(Items.DIAMOND) && left.get(0).getStack().getCount() == 3);
            left.forEach(Entity::discard);
            // ---- whom it lets be
            pen(EntityType.ZOMBIE).setCustomName(Text.literal("Fred"));
            ready();
        });
        after(140, () -> {
            check("whoever has a name is let be, and meanwhile it has gone back", guest.isAlive() && !it().out());
            clear();
            pen(EntityType.HUSK).getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(60.0);
            guest.setHealth(60.0F);
            ready();
        });
        after(40, () -> {
            check("whoever has too much life in them is too much for it", guest.isAlive() && !it().out());
            guest.setHealth(30.0F);
        });
        until("the strong one", 60, () -> guest.isRemoved());
        after(1, () -> {
            check("until they have less", guest.isRemoved());
            for (BlockPos q : BlockPos.iterate(AT.add(4, 0, -3), AT.add(4, 4, 3))) {
                ow.setBlockState(q, Blocks.STONE.getDefaultState(), 2);
            }
            pen(EntityType.HUSK);
            ready();
        });
        after(140, () -> {
            check("it has to have seen them", guest.isAlive() && !it().out());
            for (BlockPos q : BlockPos.iterate(AT.add(4, 0, -3), AT.add(4, 4, 3))) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
            }
            clear();
            put(ModEntities.NIGHT_TERROR, ow, AT.getX() - 19.5, Y, AT.getZ() + 0.5, true);
        });
        after(24, () -> pen(EntityType.HUSK));
        after(40, () -> {
            check("where a boss is it is an old coat and nothing else", guest.isAlive() && !it().out() && it().sleeps());
            clear();
            glass(false);
            // ---- people
            bob.setHealth(20.0F);
            looks(bob, 7.0, 2.0, 30.0, 2.0);
            ready();
        });
        after(60, () -> {
            check("people its master does not know are none of its business", bob.getHealth() == 20.0F && !it().out() && !it().sleeps());
            hold(bob, ItemStack.EMPTY);
            listen(bob);
            click(bob, AT.up(), Direction.SOUTH);
        });
        after(2, () -> {
            listen(bob);
            check("and they have nothing to tell it", said.stream().anyMatch(m -> m.contains("Annushka")) && !ow.getBlockState(AT).get(ScarecrowBlock.STRANGERS));
            hold(anna, ItemStack.EMPTY);
            listen(anna);
            click(anna, AT.up(), Direction.SOUTH);
        });
        after(2, () -> {
            listen(anna);
            check("its master has", said.stream().anyMatch(m -> m.contains("other players")) && ow.getBlockState(AT).get(ScarecrowBlock.STRANGERS) && ow.getBlockState(AT.up()).get(ScarecrowBlock.STRANGERS));
            ready();
        });
        until("he is struck", 80, () -> bob.getHealth() < 20.0F);
        after(1, () -> {
            Vec3d by = it().look().at().subtract(bob.getPos());
            note("he has " + bob.getHealth() + ", it stands " + by + " from him");
            check("then they are struck from behind, and live", Math.abs(bob.getHealth() - (20.0F - (float)ScarecrowEntity.HARM)) < 0.6F && it().out() && by.length() < 1.5 && by.dotProduct(bob.getRotationVector()) < 0.0);
            click(anna, AT, Direction.UP);
            bob.setHealth(20.0F);
            away(bob);
        });
        // ---- the field
        after(1, () -> {
            BlockPos near = AT.add(3, -1, 3), far = AT.add(17, -1, 0);
            for (BlockPos q : new BlockPos[]{near, far}) {
                ow.setBlockState(q, Blocks.FARMLAND.getDefaultState(), 2);
            }
            FarmlandBlock.setToDirt(bob, ow.getBlockState(near), ow, near);
            FarmlandBlock.setToDirt(bob, ow.getBlockState(far), ow, far);
            check("near it nobody tramples a field, and farther off they do", ow.getBlockState(near).isOf(Blocks.FARMLAND) && ow.getBlockState(far).isOf(Blocks.DIRT));
            for (BlockPos q : new BlockPos[]{near, far}) {
                ow.setBlockState(q, Blocks.GRASS_BLOCK.getDefaultState(), 2);
            }
            // (many of them: at night one or the other would lie down on the way)
            rabbits.clear();
            hops = 0;
            for (int k = 0; k < 12; k++) {
                double a = Math.PI * k / 6.0;
                rabbits.add(put(EntityType.RABBIT, ow, AT.getX() + 0.5 + Math.cos(a) * 3.5, Y, AT.getZ() + 0.5 + Math.sin(a) * 3.5, false));
            }
            looks(anna, 3.0, 4.0, 3.0, 40.0);
            MobEntity f = put(EntityType.PHANTOM, ow, AT.getX() + 3.5, Y + 9.0, AT.getZ() + 6.5, false);
            f.setTarget(anna);
        });
        after(12, () -> check("no phantom comes down on whoever is at work there", WatchTest1.made.stream().noneMatch(e -> e.getType() == EntityType.PHANTOM && e.isAlive() && ((MobEntity)e).getTarget() != null)));
        until("the rabbits are gone", 300, () -> {
            List<MobEntity> near = rabbits.stream().filter(e -> e.getPos().distanceTo(Vec3d.ofBottomCenter(AT)) <= ScarecrowEntity.FIELD).toList();
            if (++hops % 100 == 0) {
                near.forEach(e -> note("after " + hops + " a rabbit is still at " + e.getPos().subtract(Vec3d.ofBottomCenter(AT)) + ", " + com.windykindy49.dreamrift.guard.Mind.of(e).way()));
            }
            return near.isEmpty();
        });
        after(1, () -> {
            // (a stone beside it, and on that water, which runs at the height of its head)
            ow.setBlockState(AT.east(), Blocks.STONE.getDefaultState());
            ow.setBlockState(AT.east().up(), Blocks.WATER.getDefaultState());
            check("and rabbits go round it", rabbits.stream().allMatch(e -> e.isAlive() && e.getPos().distanceTo(Vec3d.ofBottomCenter(AT)) > ScarecrowEntity.FIELD));
            clear();
        });
        after(20, () -> {
            check("water does not wash it off its poles", !ow.getFluidState(AT.east().up().north()).isEmpty() && ow.getBlockState(AT).isOf(Strange.SCARECROW) && ow.getBlockState(AT.up()).isOf(Strange.SCARECROW));
            for (BlockPos q : BlockPos.iterate(AT.add(-12, 0, -12), AT.add(12, 1, 12))) {
                if (ow.getBlockState(q).isOf(Blocks.WATER) || ow.getBlockState(q).isOf(Blocks.STONE)) {
                    ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
                }
            }
            // ---- taken up
            List<ItemStack> as = Block.getDroppedStacks(ow.getBlockState(AT), ow, AT, it(), anna, ItemStack.EMPTY);
            check("taken up it is a scarecrow like any other", as.size() == 1 && ItemStack.canCombine(as.get(0), new ItemStack(Strange.SCARECROW_ITEM)));
            check("its upper half gives nothing by itself", Block.getDroppedStacks(ow.getBlockState(AT.up()), ow, AT.up(), null, anna, ItemStack.EMPTY).isEmpty());
            // ---- in a dream
            away(anna);
            check("its master lies down", StrangeDream.lies(anna, AT));
        });
        until("the master of the scarecrow dreams", 600, () -> SleepManager.isDreaming(anna) && anna.getWorld() != ow);
        after(40, () -> {
            ServerWorld dw = StrangeDream.world(anna);
            dreamt = StrangeDream.find(anna, b -> b.isOf(Strange.SCARECROW) && b.get(ScarecrowBlock.HALF) == DoubleBlockHalf.LOWER);
            note("the scarecrow in the dream: " + dreamt);
            check("where one dreams of the place it stands in, it stands there too, on its poles", dreamt != null && ScarecrowBlock.entity(dw, dreamt) != null && !ScarecrowBlock.entity(dw, dreamt).out());
            StrangeDream.empty(anna, dreamt, false);
            looks(anna, dw, Vec3d.ofBottomCenter(dreamt), 0.0, 5.0, 0.0, 20.0);
        });
        until("it is awake there", 60, () -> !ScarecrowBlock.entity(StrangeDream.world(anna), dreamt).sleeps() && ScarecrowBlock.entity(StrangeDream.world(anna), dreamt).owner() != null);
        after(1, () -> {
            StrangeDream.empty(anna, dreamt, true);
            guest = put(ModEntities.UNINVITED, StrangeDream.world(anna), dreamt.getX() + 3.5, dreamt.getY() + 0.1, dreamt.getZ() + 0.5, false);
            StrangeStraw.ready(StrangeDream.world(anna), dreamt);
        });
        until("the Uninvited is gone", 160, () -> guest.isRemoved());
        after(1, () -> {
            check("whoever has walked into a dream unasked is gone while its dreamer looks the other way", guest.isRemoved() && ScarecrowBlock.entity(StrangeDream.world(anna), dreamt).out());
            check("broken there it leaves nothing", Block.getDroppedStacks(StrangeDream.world(anna).getBlockState(dreamt), StrangeDream.world(anna), dreamt, StrangeDream.world(anna).getBlockEntity(dreamt), anna, ItemStack.EMPTY).isEmpty());
            DreamerState.of(anna).nightmare = "darkness";
        });
        after(20, () -> {
            check("and in a nightmare it is asleep", ScarecrowBlock.entity(StrangeDream.world(anna), dreamt).sleeps());
            clear();
            DreamerState.of(anna).nightmare = "";
            SleepManager.wake(anna, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(20, () -> {
            hold(anna, ItemStack.EMPTY);
            ow.breakBlock(AT.up(), true, anna);
            check("broken by its upper half it is one thing", ow.getBlockState(AT).isAir() && ow.getBlockState(AT.up()).isAir()
                && ow.getEntitiesByClass(ItemEntity.class, new Box(AT).expand(4.0), e -> e.getStack().isOf(Strange.SCARECROW_ITEM)).size() == 1 && Muster.of(server, anna.getUuid()) == 0);
            ow.getEntitiesByClass(ItemEntity.class, new Box(AT).expand(80.0), e -> true).forEach(Entity::discard);
            server.getPlayerManager().remove(anna);
            server.getPlayerManager().remove(bob);
            unground(AT, 40);
            DevSelfTest.day();
        });
        // ---- and how one comes by it
        com.windykindy49.dreamrift.waking.DevStraw.script(s);
    }
}
