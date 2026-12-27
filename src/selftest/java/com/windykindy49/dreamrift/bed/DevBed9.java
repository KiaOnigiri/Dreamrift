package com.windykindy49.dreamrift.bed;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.bed.block.Bricks;
import com.windykindy49.dreamrift.bed.block.Doll;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.BrokenEntity;
import com.windykindy49.dreamrift.bed.entity.DollEntity;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.entity.SeamstressEntity;
import com.windykindy49.dreamrift.bed.entity.ShotEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.item.Toys2;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.House;
import com.windykindy49.dreamrift.bed.room.Opened;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.bed.room.Sheet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.state.property.Properties;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** b9: the fourth night. The doll's house opens over what stood there; its mistress gets up, goes about it by ear and by touch, and is given back her eye. */
final class DevBed9 {
    private static final int[] BRICK = {150, 0, 34};
    private static DollEntity doll;
    private static int highest, felt;
    private static float health;
    private static long began;

    private DevBed9() {
    }

    private static List<DollEntity> dolls() {
        return about(DollEntity.class);
    }

    private static Object got(String field) {
        try {
            java.lang.reflect.Field f = DollEntity.class.getDeclaredField(field);
            f.setAccessible(true);
            return f.get(doll);
        } catch (ReflectiveOperationException e) {
            return e;
        }
    }

    private static int lamps(boolean lit) {
        Sheet s = Opened.sheet(Opened.HOUSE);
        int n = 0;
        for (int y = s.y0; y <= s.y1; y++) {
            for (int z = s.z0; z <= s.z1; z++) {
                for (int x = s.x0; x <= s.x1; x++) {
                    if (s.name(x, y, z).contains("bed_doll_") && s.name(x, y, z).contains("lit=true")) {
                        BlockState is = state(x, y, z);
                        n += is.contains(Properties.LIT) && is.get(Properties.LIT) == lit ? 1 : 0;
                    }
                }
            }
        }
        return n;
    }

    static void script() {
        into(3);
        after(20, () -> {
            check("bed: the doll's house is shut in the third night", inRoom(p) && run().night() == 3 && run().opened() == 0 && !state(163, 3, House.Z1).isAir() && state(163, 3, 12).isOf(com.windykindy49.dreamrift.bed.block.BedBlocks.DARK) && dolls().isEmpty());
            // whoever had watched through more nights than were told of goes on where the tale does
            d().memory.remove("bed_story");
            d().counters.put("bed_nights", 9);
            boolean old = Bed.story(d()) == 3;
            d().counters.put("bed_nights", 2);
            check("bed: nights watched through before there was anything told of them do not skip what is told now", old && Bed.story(d()) == 2 && Opened.by(3) == 0 && Opened.by(4) == (Opened.HOUSE | Opened.BOOK1));
            // somebody has built where the front will swing
            rooms().setBlockState(at(157, 3, 30), Bricks.BLOCKS[0][DyeColor.RED.getId()].getDefaultState());
            rooms().setBlockState(at(BRICK[0], BRICK[1], BRICK[2]), Bricks.BLOCKS[0][DyeColor.BLUE.getId()].getDefaultState());
        });
        // out, and in again a night later, by the light under the bed as anybody would
        after(5, () -> {
            up();
            d().counters.put("bed_nights", 3);
            d().memory.putInt("bed_story", 3);
            sleep(p);
            Rooms.keep(server, d().home(), 1200);
            began = server.getTicks();
            Rooms.crawl(p, d().home());
        });
        after(3, () -> DevBedDoor.hold(() -> inRoom(p)));
        after(1, () -> {
            note("in the room of the fourth night after " + (server.getTicks() - began) + " ticks");
            check("bed: in the fourth night the doll's house stands open before one is in the room", run().night() == 4 && (run().opened() & Opened.WAYS) == Opened.HOUSE && server.getTicks() - began < 260);
            Sheet s = Opened.sheet(Opened.HOUSE);
            int wrong = 0, all = 0;
            String first = "";
            for (int y = s.y0; y <= s.y1; y++) {
                for (int z = s.z0; z <= s.z1; z++) {
                    for (int x = s.x0; x <= s.x1; x++) {
                        BlockState want = com.windykindy49.dreamrift.bed.block.Mats.state(s.name(x, y, z)), is = state(x, y, z);
                        all++;
                        if (is != want && !is.contains(Properties.LIT) && !is.isOf(Bricks.BLOCKS[0][DyeColor.RED.getId()])) {
                            wrong++;
                            first = first.isEmpty() ? x + " " + y + " " + z + " " + is + " for " + want : first;
                        }
                    }
                }
            }
            note("the house: " + all + " spots looked at, " + wrong + " wrong " + first);
            check("bed: every block of the opened house is where it is drawn", wrong == 0);
            check("bed: what somebody had built where the front swings is left standing", state(157, 3, 30).isOf(Bricks.BLOCKS[0][DyeColor.RED.getId()]) && state(BRICK[0], BRICK[1], BRICK[2]).isOf(Bricks.BLOCKS[0][DyeColor.BLUE.getId()]));
            rooms().setBlockState(at(157, 3, 30), com.windykindy49.dreamrift.bed.block.Mats.state(s.name(157, 3, 30)));
        });
        after(100, DevBedTest::whole);
        after(40, () -> {
            run().setNight(4);
            run().foes.all().stream().filter(e -> !(e instanceof DollEntity)).toList().forEach(net.minecraft.entity.Entity::discard);
            // ---- the evening: she sits, the lamps burn, things lie about
            doll = dolls().isEmpty() ? null : dolls().get(0);
            check("bed: its mistress sits by the fire and is a doll", doll != null && doll.sits() && doll.thing() && Rooms.local(doll.getPos()).squaredDistanceTo(new Vec3d(House.ARMCHAIR[0], House.ARMCHAIR[1], House.ARMCHAIR[2])) < 0.3);
            int lit = lamps(true);
            note("lamps lit " + lit + ", not lit " + lamps(false));
            check("bed: all its lamps burn in the evening", lit > 25 && lamps(false) == 0);
            check("bed: cups, needles and scraps lie about in it", about(FoundEntity.class, e -> e.stack().isOf(BedItems.CUP) || e.stack().isOf(BedItems.NEEDLE) || e.stack().isOf(BedItems.SCRAP)).size() > 6);
            check("bed: the page of the house is open to whoever comes in this night", knows("bed_doll_house"));
            // ---- what works in it
            p.getInventory().clear();
            hold(new ItemStack(BedItems.CUP, 2));
            put(p, 161.5, 2.0, 6.2, 180.0F, 30.0F);
            click(at(161, 2, 4), Direction.SOUTH);
            check("bed: a cup held to the stove is filled with cocoa", count(BedItems.CUP) == 1 && count(BedItems.COCOA) == 1);
            p.setHealth(8.0F);
            ItemStack cocoa = new ItemStack(BedItems.COCOA);
            hold(cocoa);
            ItemStack after = cocoa.finishUsing(rooms(), p);
            check("bed: cocoa mends three hearts and leaves the cup", p.getHealth() >= 14.0F && after.isEmpty() && count(BedItems.CUP) >= 1);
            p.setHealth(20.0F);
            p.getInventory().clear();
            put(p, 185.0, 2.0, 16.0, 0.0F, 0.0F);
            click(at(187, 2, 14), Direction.UP);
            boolean sat = p.hasVehicle();
            p.stopRiding();
            check("bed: one can sit down in its chairs", sat);
            check("bed: the ladder to the attic can be climbed", state(171, 20, 8).isIn(BlockTags.CLIMBABLE) && state(171, 25, 8).isIn(BlockTags.CLIMBABLE));
            // ---- the button on the sleeve
            check("bed: the black button hangs on the sleeve at the wardrobe", state(168, 17, 86).isOf(Doll.SEWN));
            ShotEntity shot = ShotEntity.of(rooms(), p, ShotEntity.MARBLE);
            Vec3d from = vec(160.5, 17.5, 86.5);
            shot.refreshPositionAndAngles(from.x, from.y, from.z, 0.0F, 0.0F);
            shot.setVelocity(1.4, 0.0, 0.0);
            rooms().spawnEntity(shot);
        });
        after(40, () -> {
            List<FoundEntity> fell = about(FoundEntity.class, e -> e.stack().isOf(BedItems.BLACK_BUTTON));
            check("bed: a marble brings it down", state(168, 17, 86).isAir() && fell.size() == 1 && Rooms.local(fell.get(0).getPos()).y < 9.0);
            put(p, 166.0, 0.0, 88.0, 0.0F, 0.0F);
            if (!fell.isEmpty()) {
                touch(fell.get(0));
            }
            check("bed: whoever picks it up has it, and the page of the doll", count(BedItems.BLACK_BUTTON) == 1 && knows("bed_doll"));
            // ---- the dark. (she alone is up)
            put(p, 164.0, 18.0, 19.0, 180.0F, 0.0F);
            p.setSneaking(true);
            run().set(NightRun.Phase.DARK, 1, 5.0F);
            doll.wakes = 60;
        });
        after(80, () -> {
            note("lamps still lit " + lamps(true));
            check("bed: her lamps go out one after another when the door shuts", lamps(true) == 0);
            check("bed: she gets up out of her chair", !doll.thing() && !doll.sits());
            highest = 0;
            felt = 0;
        });
        for (int i = 0; i < 60; i++) {
            int turn = i;
            after(30, () -> {
                Vec3d l = Rooms.local(doll.getPos());
                if (turn % 6 == 0) {
                    note("she: " + String.format("%.1f %.1f %.1f", l.x, l.y, l.z) + " been " + got("been") + " stands " + got("stands") + " stuck " + got("stuck") + " sound " + got("sound") + " way " + doll.getNavigation().getCurrentPath() + " size " + doll.size() + " v " + doll.getVelocity().horizontalLength());
                }
                highest = Math.max(highest, (int)l.y);
                felt += l.x > House.X0 && l.x < House.X1 + 1 && l.z < House.Z1 + 2 && l.y > 1.5 ? 1 : 0;
                doll.setHealth(70.0F);
            });
        }
        after(1, () -> {
            note("she was as high as " + highest + ", in the house " + felt + " of 60 times, now at " + Rooms.local(doll.getPos()));
            check("bed: she goes through her house, and up its stairs", highest >= 9 && felt > 40);
            check("bed: whoever crouches and is still she has not found", p.getHealth() == 20.0F);
            // ---- still beside her, and then not
            Vec3d by = doll.getPos().add(2.6, 0.0, 0.0);
            doll.getNavigation().stop();
            put(p, 186.0, 2.0, 18.0, 90.0F, 0.0F);
            Vec3d d = vec(182.5, 2.0, 18.0);
            doll.refreshPositionAndAngles(d.x, d.y, d.z, -90.0F, 0.0F);
            health = p.getHealth();
        });
        after(24, () -> {
            check("bed: nor does she go for one who stands still three steps from her", doll.getTarget() != p && p.getHealth() == health);
            doll.hears(p.getPos(), 1.0F);
            Vec3d d = vec(184.6, 2.0, 18.0);
            doll.refreshPositionAndAngles(d.x, d.y, d.z, -90.0F, 0.0F);
        });
        after(70, () -> {
            check("bed: but what her fingers come upon she takes by the face, and lets go of, and it hurts", p.getHealth() < health);
            check("bed: and she has let go", doll.held() == 0);
            // ---- light, and what she is given
            p.setHealth(20.0F);
            doll.shoneFor(60);
        });
        after(8, () -> {
            check("bed: in the light of a torch she is a doll again, where she stands", doll.thing() && !doll.sits());
            hold(new ItemStack(BedItems.BUTTON, 5));
            touch(doll);
            check("bed: another button is not what she wants", !run().house.sewn() && count(BedItems.BUTTON) == 5);
            float fear = run().fear();
            hold(new ItemStack(BedItems.BLACK_BUTTON));
            touch(doll);
            check("bed: the black one is: she sees, and is the seamstress", run().house.sewn() && doll.isRemoved() && about(SeamstressEntity.class).size() == 1 && count(BedItems.BLACK_BUTTON) == 0 && knows("bed_seamstress") && run().fear() < fear + 0.01F);
        });
        after(90, () -> {
            check("bed: her lamps burn again, though it is dark", lamps(false) == 0 && run().dark());
            // whatever stands in her light is a thing
            BrokenEntity b = new BrokenEntity(BedEntities.BROKEN, rooms());
            Vec3d in = vec(163.5, 2.0, 18.5);
            b.refreshPositionAndAngles(in.x, in.y, in.z, 0.0F, 0.0F);
            rooms().spawnEntity(b);
            run().foes.add(b);
            put(p, 100.0, 0.0, 150.0, 0.0F, 0.0F);
        });
        after(260, () -> {
            check("bed: and whatever comes into her house is a thing there", run().foes.all().stream().filter(e -> e instanceof BrokenEntity).allMatch(e -> ((BrokenEntity)e).thing()));
            SeamstressEntity s = about(SeamstressEntity.class).get(0);
            check("bed: she has gone up to her machine and sat down to it", s.sits() && Rooms.local(s.getPos()).squaredDistanceTo(new Vec3d(House.SEWING[0], House.SEWING[1], House.SEWING[2])) < 0.3);
            // ---- she mends, and she trades
            put(p, 163.5, 10.0, 16.5, 180.0F, 0.0F);
            p.getInventory().clear();
            ItemStack worn = new ItemStack(BedItems.SLINGSHOT);
            worn.setDamage(200);
            hold(worn);
            p.getInventory().setStack(5, new ItemStack(BedItems.BUTTON, SeamstressEntity.MENDS - 1));
            touch(s);
            boolean dear = held().getDamage() == 200 && count(BedItems.BUTTON) == SeamstressEntity.MENDS - 1;
            p.getInventory().setStack(5, new ItemStack(BedItems.BUTTON, SeamstressEntity.MENDS + 2));
            touch(s);
            check("bed: for three buttons she makes a worn toy as good as new, and for fewer she does not", dear && held().getDamage() == 0 && count(BedItems.BUTTON) == 2);
            hold(ItemStack.EMPTY);
            touch(s);
            check("bed: with nothing worn in one's hand one is shown what she has", p.currentScreenHandler instanceof net.minecraft.screen.MerchantScreenHandler && s.getCustomer() == p && s.getOffers().size() >= 8
                && s.getOffers().stream().allMatch(o -> o.getOriginalFirstBuyItem().isOf(BedItems.BUTTON) || o.getSellItem().isOf(BedItems.BUTTON)));
            p.closeHandledScreen();
            // ---- the rapier
            ItemStack r = new ItemStack(BedItems.RAPIER);
            double blow = r.getAttributeModifiers(net.minecraft.entity.EquipmentSlot.MAINHAND).get(EntityAttributes.GENERIC_ATTACK_DAMAGE).stream().mapToDouble(m -> m.getValue()).sum() + 1.0;
            quiet();
            DollEntity mark = new DollEntity(BedEntities.DOLL, rooms());
            put(p, 100.5, 0.0, 150.5, 0.0F, 0.0F);
            Vec3d m = vec(100.5, 0.0, 154.0);
            mark.refreshPositionAndAngles(m.x, m.y, m.z, 180.0F, 0.0F);
            mark.setAiDisabled(true);
            rooms().spawnEntity(mark);
            hold(r);
            p.setSneaking(false);
            float was = mark.getHealth();
            use();
            note("a lunge took " + (was - mark.getHealth()));
            check("bed: a needle with a button for a guard strikes as told, and its lunge goes four blocks", Math.abs(blow - Toys2.Rapier.BLOW) < 0.01 && mark.getHealth() < was - 3.0F && held().getDamage() == 2 && p.getItemCooldownManager().isCoolingDown(BedItems.RAPIER));
            mark.discard();
            check("bed: it is made on the pincushion of a needle, thread and a button", com.windykindy49.dreamrift.bed.item.Mending.ALL.stream().anyMatch(q -> q.broken() == BedItems.NEEDLE && q.result().isOf(BedItems.RAPIER)) && com.windykindy49.dreamrift.bed.item.Mending.toys() == 7);
            p.setSneaking(false);
            // ---- the ways to the bed know of the house that has opened
            int far = run().field.far(vec(164.5, 0.0, 33.5));
            check("bed: whoever lies between the open leaves finds the way out to the bed", far > 0 && far < 400);
            run().set(NightRun.Phase.DAWN, NightRun.DAWN - 3, 0.0F);
        });
        after(20, () -> {
            check("bed: the fourth night watched through has its badge", d().count("bed_nights") == 4 && Bed.story(d()) == 4 && !inRoom(p));
        });
        after(5, () -> {
            sleep(p);
            Rooms.keep(server, d().home(), 1200);
        });
        after(60, () -> Rooms.crawl(p, d().home()));
        after(3, () -> DevBedDoor.hold(() -> inRoom(p)));
        after(20, () -> {
            check("bed: in the nights after she sits at her machine from the start, and nobody walks in her house", run().house.sewn() && run().house.seamstress() != null && run().house.seamstress().sits() && dolls().isEmpty());
        });
    }
}
