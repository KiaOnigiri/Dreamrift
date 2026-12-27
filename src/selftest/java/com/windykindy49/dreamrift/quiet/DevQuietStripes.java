package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.quiet.guards.PlushEntity;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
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
    private static BlockPos b, owl, thrower, far;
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
            b = new BlockPos(5500, 150, 600);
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
    }
}
