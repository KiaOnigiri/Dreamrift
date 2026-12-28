package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.shade.ShadeGuards;
import com.windykindy49.dreamrift.guard.shade.StorytellerEntity;
import com.windykindy49.dreamrift.guard.shade.Tales;
import com.windykindy49.dreamrift.guard.strange.HungryRugBlock;
import com.windykindy49.dreamrift.guard.strange.HungryRugEntity;
import com.windykindy49.dreamrift.guard.strange.NowhereDoorEntity;
import com.windykindy49.dreamrift.guard.strange.ScarecrowEntity;
import com.windykindy49.dreamrift.guard.strange.Strange;
import com.windykindy49.dreamrift.quiet.guards.PlushEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** q14: what those who stand guard learn by it: who has a night more to its name after a watch, and who has not; what is forgotten and what is not; and how one tells one of them how to go on. */
final class DevQuietStripes {
    /** (known from the first: where everything stands is reckoned from it before the first step is taken) */
    private static final BlockPos b = new BlockPos(5500, 150, 600);
    private static BlockPos owl, thrower, far;
    private static ServerPlayerEntity p, other;
    private static PlushEntity plush;

    private DevQuietStripes() {
    }

    /** Set down by hand, as anybody would. */
    private static void sets(ServerPlayerEntity by, Block what, BlockPos at) {
        by.setStackInHand(Hand.MAIN_HAND, new ItemStack(what));
        BlockHitResult on = new BlockHitResult(Vec3d.ofBottomCenter(at), Direction.UP, at.down(), false);
        ActionResult r = ((BlockItem)what.asItem()).place(new ItemPlacementContext(by, Hand.MAIN_HAND, by.getMainHandStack(), on));
        if (!r.isAccepted()) {
            note("could not set down " + what);
        }
    }

    private static ActionResult dye(ServerPlayerEntity by, net.minecraft.item.Item what, BlockPos at) {
        by.setStackInHand(Hand.MAIN_HAND, new ItemStack(what, 2));
        return net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.invoker().interact(by, ow, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(at), Direction.UP, at, false));
    }

    static void script(MinecraftServer server) {
        after(1, () -> {
            DevSelfTest.night();
            DevHouses.hold(ow, b, true);
            DevHouses.land(ow, b, 40);
            p = DevQuiet.guest(server, "Sergeant", b);
            other = DevQuiet.guest(server, "Civilian", b.add(1, 0, 1));
            owl = b.add(3, 0, 0);
            thrower = b.add(-3, 0, 0);
            far = b.add(37, 0, 0);
            sets(p, Registries.BLOCK.get(Dreamrift.id("stone_owl")), owl);
            sets(other, QuietThings.THROWER, thrower);
            sets(p, QuietThings.SINGER, far);
            plush = QuietThings.PLUSH.create(ow);
            plush.sets(p, Vec3d.ofBottomCenter(b.add(0, 0, 4)), 0.0F);
            ow.spawnEntity(plush);
        });
        after(4, () -> {
            check("all of them are on the roll: " + Muster.about(ow, b, 50.0).size(), Muster.about(ow, b, 50.0).size() == 4 && Muster.about(ow, b, Island.REACH).size() == 3);
            check("to begin with none of them has a stripe", Stripes.count(ow, owl) == 0 && Stripes.better(ow, owl) == 1.0);
            for (int n = 0; n < Stripes.FIRST; n++) {
                Stripes.served(ow, b, Set.of(p.getUuid()));
            }
            check("after three watches there is one", Stripes.count(ow, owl) == 1 && Stripes.better(ow, owl) > 1.0 && !Stripes.knows(ow, owl));
            check("not for one that stood too far off, nor for one of somebody who has not watched", Stripes.count(ow, far) == 0 && Stripes.count(ow, thrower) == 0);
            check("and for the giant, though he is no block", Stripes.count(ow, BlockPos.ofFloored(plush.getPos())) == 1);
            check("no dye is of any use yet", dye(p, Items.BLUE_DYE, owl) == ActionResult.PASS);
            for (int n = Stripes.FIRST; n < Stripes.SECOND; n++) {
                Stripes.served(ow, b, Set.of(p.getUuid(), other.getUuid()));
            }
            check("after seven there are two, and it has learnt something", Stripes.count(ow, owl) == 2 && Stripes.knows(ow, owl));
            for (int n = Stripes.SECOND; n < Stripes.THIRD; n++) {
                Stripes.served(ow, b, Set.of(p.getUuid(), other.getUuid()));
            }
            check("after fifteen there are three", Stripes.count(ow, owl) == 3 && !Stripes.quietly(ow, owl) && !Stripes.grimly(ow, owl));
            check("nobody but its owner tells it how to go on", dye(other, Items.BLUE_DYE, owl) == ActionResult.PASS);
            check("with blue it goes on quietly", dye(p, Items.BLUE_DYE, owl) == ActionResult.SUCCESS && Stripes.quietly(ow, owl) && p.getMainHandStack().getCount() == 1);
            check("with red it goes on grimly", dye(p, Items.RED_DYE, owl) == ActionResult.SUCCESS && Stripes.grimly(ow, owl) && !Stripes.quietly(ow, owl) && Stripes.grim(ow, owl) == Stripes.GRIMMER);
            check("a second time there is nothing to be said", dye(p, Items.RED_DYE, owl) == ActionResult.PASS);
            PlushEntity twin = QuietThings.PLUSH.create(ow);
            twin.sets(p, Vec3d.ofBottomCenter(b.add(3, 0, 4)), 0.0F);
            ow.spawnEntity(twin);
            for (int n = 0; n < Stripes.THIRD; n++) {
                Stripes.served(ow, b, Set.of(p.getUuid()));
            }
            for (PlushEntity one : new PlushEntity[]{plush, twin}) {
                p.setStackInHand(Hand.MAIN_HAND, new ItemStack(one == twin ? Items.RED_DYE : Items.BLUE_DYE));
                net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.invoker().interact(p, ow, Hand.MAIN_HAND, one, null);
            }
            check("of two giants side by side each does what it has been told itself", Stripes.quietly(ow, plush.post()) && Stripes.grimly(ow, twin.post()));
            Muster.leave(ow, twin.post());
            twin.discard();
            // ---- taken up
            ow.setBlockState(owl, Blocks.AIR.getDefaultState());
        });
        after(5, () -> {
            sets(p, Registries.BLOCK.get(Dreamrift.id("stone_owl")), owl);
            check("taken up it has forgotten all of it", Stripes.count(ow, owl) == 0);
        });
        after(2, () -> {
            for (int n = 0; n < Stripes.FIRST; n++) {
                Stripes.served(ow, b, Set.of(p.getUuid()));
            }
            // (as if the Bogey had been beaten)
            com.windykindy49.dreamrift.core.DreamerState.of(p).memory.putString("bogey", "beaten");
            check("the guards of whoever has beaten the Bogey remember", Muster.won(server, p.getUuid(), Muster.Won.BOGEY) && Stripes.count(ow, owl) == 1);
            ow.setBlockState(owl, Blocks.AIR.getDefaultState());
        });
        after(5, () -> {
            sets(p, Registries.BLOCK.get(Dreamrift.id("stone_owl")), owl.south());
            check("wherever it is set down again", Stripes.count(ow, owl.south()) == 1);
            com.windykindy49.dreamrift.core.DreamerState.of(p).memory.remove("bogey");
            plush.discard();
            for (BlockPos q : new BlockPos[]{owl, owl.south(), thrower, far}) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState());
            }
            p.getInventory().clear();
            other.getInventory().clear();
        });
        // ---- those that are gone by every morning, and those that nobody has been near for a while
        after(3, () -> {
            String shadow = "entity.dreamrift.pinned_shadow", giant = "entity.dreamrift.quiet_plush_giant";
            long now = server.getOverworld().getTime();
            Muster.enter(ow, owl, p.getUuid(), shadow, now + 6000L);
            Muster.enter(ow, thrower, p.getUuid(), giant, now + 2L);
            for (int n = 0; n < Stripes.FIRST; n++) {
                Stripes.served(ow, b, Set.of(p.getUuid()));
            }
            Muster.leave(ow, owl);
        });
        after(10, () -> {
            long now = server.getOverworld().getTime();
            Muster.enter(ow, owl.south(2), p.getUuid(), "entity.dreamrift.pinned_shadow", now + 6000L);
            check("somebody's shadow remembers by itself", Stripes.count(ow, owl.south(2)) == 1);
            Muster.leave(ow, owl.south(2));
            Muster.roll(p);
            check("one whose time is up is struck off", Muster.who(ow, thrower) == null);
            Muster.enter(ow, thrower, p.getUuid(), "entity.dreamrift.quiet_plush_giant", now + 6000L);
            check("and has forgotten nothing when it is back", Stripes.count(ow, thrower) == 1);
            Muster.leave(ow, thrower);
        });
        late();
    }

    private static final List<ZombieEntity> FOES = new ArrayList<>();
    private static int every, page, locked;
    private static float was;

    private static ZombieEntity foe(BlockPos at) {
        ZombieEntity z = EntityType.ZOMBIE.create(ow);
        z.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
        z.setPersistent();
        ow.spawnEntity(z);
        FOES.add(z);
        return z;
    }

    private static void done(BlockPos... of) {
        for (BlockPos q : of) {
            ow.setBlockState(q, Blocks.AIR.getDefaultState());
        }
        FOES.forEach(net.minecraft.entity.Entity::discard);
        FOES.clear();
    }

    /** One of them is set down, and has fifteen nights to its name and red dye on it. */
    private static void old(Block what, BlockPos at) {
        sets(p, what, at);
        for (int n = 0; n < Stripes.THIRD; n++) {
            Stripes.served(ow, b, Set.of(p.getUuid()));
        }
        check("it goes about it grimly: " + what, dye(p, Items.RED_DYE, at) == ActionResult.SUCCESS && Stripes.knows(ow, at) && Stripes.grimly(ow, at));
        p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
    }

    /** The five that came last: each does what it has learnt. */
    private static void late() {
        BlockPos rug = b.add(8, 0, 8), crow = b.add(8, 0, -8), door = b.add(-8, 0, 8), second = b.add(-18, 0, 8), tale = b.add(-8, 0, -8);
        after(3, () -> {
            DevSelfTest.night();
            every = ScarecrowEntity.EVERY;
            page = StorytellerEntity.PAGE;
            locked = NowhereDoorEntity.LOCKED;
            ScarecrowEntity.EVERY = 20;
            StorytellerEntity.PAGE = 40;
            NowhereDoorEntity.LOCKED = 20;
            for (ServerPlayerEntity q : new ServerPlayerEntity[]{p, other}) {
                // (nobody looks)
                q.teleport(ow, b.getX() + 0.5, b.getY(), b.getZ() + 0.5, 0.0F, 90.0F);
            }
            old(Strange.HUNGRY_RUG, rug);
        });
        until("the rug has got used to the place", HungryRugEntity.FULL + 40, () -> ow.getBlockState(rug).get(HungryRugBlock.MOOD) == HungryRugBlock.Mood.HUNGRY);
        after(1, () -> foe(rug).setPosition(rug.getX() + 1.3, rug.getY(), rug.getZ() + 0.5));
        until("the rug reaches for one who only stands beside it", 60, () -> ow.getBlockState(rug).get(HungryRugBlock.MOOD) == HungryRugBlock.Mood.HOLDS);
        after(1, () -> {
            done(rug);
            old(Strange.SCARECROW, crow);
        });
        after(30, () -> {
            foe(crow.add(4, 0, 0));
            foe(crow.add(6, 0, 0));
        });
        until("the scarecrow takes one, and the other shies away", 400, () -> FOES.stream().anyMatch(net.minecraft.entity.Entity::isRemoved) && FOES.stream().anyMatch(z -> !z.isRemoved() && Mind.of(z).way() == Mind.Way.TURNED));
        after(1, () -> {
            done(crow);
            old(Strange.NOWHERE_DOOR, door);
            sets(p, Strange.NOWHERE_DOOR, second);
        });
        after(60, () -> {
            check("what one of two doors has learnt the other knows as well", Stripes.count(ow, second) == 3 && Stripes.grimly(ow, second));
            foe(door.add(0, 0, 4));
            was = FOES.get(0).getHealth();
        });
        until("whoever has come out of the door is the worse for it", 700, () -> FOES.get(0).getHealth() < was && FOES.get(0).squaredDistanceTo(Vec3d.ofBottomCenter(second)) < 36.0);
        after(1, () -> {
            check("and does not know what they were after", Mind.of(FOES.get(0)).way() == Mind.Way.LOST);
            done(door, second);
            old(ShadeGuards.STORYTELLER, tale);
            p.interactionManager.changeGameMode(net.minecraft.world.GameMode.CREATIVE);
            ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
            net.minecraft.nbt.NbtList pages = new net.minecraft.nbt.NbtList();
            for (String one : new String[]{"There was once a house in which something walked about under the floor", "And whoever went to look did not come up again", "Till one night it knocked"}) {
                pages.add(net.minecraft.nbt.NbtString.of(net.minecraft.text.Text.Serializer.toJson(net.minecraft.text.Text.literal(one))));
            }
            book.getOrCreateNbt().put("pages", pages);
            book.getNbt().putString("title", "Under the Floor");
            book.getNbt().putString("author", "Nobody");
            p.setStackInHand(Hand.MAIN_HAND, book);
            p.interactionManager.interactBlock(p, ow, book, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(tale).add(0.0, 0.5, 0.0), Direction.UP, tale, false));
            p.interactionManager.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            foe(tale.add(4, 0, 0));
        });
        until("somebody sits down to a story that is none for children", 300, () -> Tales.listens(FOES.get(0)));
        after(1, () -> was = FOES.get(0).getHealth());
        until("a page of it hurts, and they listen on", 200, () -> FOES.get(0).getHealth() < was && Tales.listens(FOES.get(0)));
        after(1, () -> {
            done(tale);
            ScarecrowEntity.EVERY = every;
            StorytellerEntity.PAGE = page;
            NowhereDoorEntity.LOCKED = locked;
            p.getInventory().clear();
        });
    }
}
