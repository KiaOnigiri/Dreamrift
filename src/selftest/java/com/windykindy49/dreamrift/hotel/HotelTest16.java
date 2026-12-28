package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTest15.deed;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkIn;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkOut;
import static com.windykindy49.dreamrift.hotel.HotelTests.d;
import static com.windykindy49.dreamrift.hotel.HotelTests.guest;
import static com.windykindy49.dreamrift.hotel.HotelTests.hold;
import static com.windykindy49.dreamrift.hotel.HotelTests.hotel;
import static com.windykindy49.dreamrift.hotel.HotelTests.record;
import static com.windykindy49.dreamrift.hotel.HotelTests.server;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import com.windykindy49.dreamrift.hotel.entity.CartEntity;
import com.windykindy49.dreamrift.hotel.entity.ClockHandEntity;
import com.windykindy49.dreamrift.hotel.entity.DancerEntity;
import com.windykindy49.dreamrift.hotel.entity.EchoEntity;
import com.windykindy49.dreamrift.hotel.entity.ManagerEntity;
import com.windykindy49.dreamrift.hotel.entity.MatronEntity;
import com.windykindy49.dreamrift.hotel.room.Ballroom;
import com.windykindy49.dreamrift.hotel.room.Fight;
import com.windykindy49.dreamrift.hotel.waking.Lodging;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** The hundredth number: the hall, the clock in the middle of it, everything he does, one after another; and then the whole of it, by one guest and by two. */
final class HotelTest16 {
    private static HotelBot xaver, yrsa;
    private static Fight fight;
    private static Ballroom hall;
    private static int at, was, beaten;
    private static float life;
    private static Vec3d here;
    private static List<HotelFencer> fencers = List.of();
    private static final int[] STAGES = new int[4];
    private static boolean listens;

    private HotelTest16() {
    }

    private static <T extends Entity> List<T> all(Class<T> type) {
        return hotel().getEntitiesByClass(type, hall.room.space().expand(4.0), e -> e.isAlive());
    }

    private static ManagerEntity he() {
        return fight.boss();
    }

    /** Before him, so many blocks off. */
    private static void before(HotelBot b, double far) {
        Vec3d f = Vec3d.fromPolar(0.0F, he().getYaw());
        b.moveTo(new Vec3d(he().getX() + f.x * far, floor(), he().getZ() + f.z * far), 0.0F, 0.0F);
        b.look(he().getPos().add(0.0, 2.0, 0.0));
    }

    private static double floor() {
        Room.Place p = hall.room.spot(fight.isTurned() ? "dome" : "hall");
        return p.floor().y;
    }

    private static void strike(HotelBot b, float by) {
        b.p.swingHand(net.minecraft.util.Hand.MAIN_HAND);
        he().damage(b.p.getDamageSources().playerAttack(b.p), by);
    }

    private static void heal(HotelBot... all) {
        for (HotelBot b : all) {
            b.p.setHealth(20.0F);
            b.p.getHungerManager().setFoodLevel(20);
        }
    }

    private static void ask(HotelBot b) {
        before(b, 2.6);
        b.touch(he());
    }

    /** Lets the fight go on till he stands, and nothing goes on but time. */
    private static boolean stands() {
        return fight.on() && (he().act() == ManagerEntity.STANDS || he().act() == ManagerEntity.COUNTS) && !fight.repeats();
    }

    private static void arrive(Supplier<HotelBot> who, java.util.function.Consumer<HotelBot> is, String name) {
        HotelTest9.climb(who, b -> {
            is.accept(b);
            HotelTest13.seasoned(b);
            record(b).setCard(GuestCards.BLACK);
        }, name, 100);
        after(1, () -> {
            hall = (Ballroom)who.get().room().kind;
            fight = hall.fight();
        });
    }

    static void script() {
        after(1, () -> {
            if (!listens) {
                listens = true;
                Master.EVENT.register((guest, times) -> beaten += times);
            }
            beaten = 0;
        });
        arrive(() -> xaver, b -> xaver = b, "Xaver");

        // ------------------------------------------------------------------------------------------------ before anything has begun
        until("the hall fills with those who dance", 200, () -> all(DancerEntity.class).size() >= 13);
        after(3, () -> {
            check("in the hundredth number a clock stands in the middle of a hall", fight != null && he() != null && he().act() == ManagerEntity.CLOCK && !fight.on());
            check("and those who have overslept once too often dance about it, thirteen couples of them", all(DancerEntity.class).size() == 13 && all(DancerEntity.class).stream().allMatch(d -> d.state() == DancerEntity.DANCES && Math.abs(d.getY() - floor()) < 0.1));
            check("the door at the far end has no number", hall.room.exit.number.isEmpty());
            xaver.p.getInventory().clear();
            for (BlockPos p : BlockPos.iterate(hall.room.at, hall.room.at.add(hall.room.plan.sx - 1, hall.room.plan.sy - 1, hall.room.plan.sz - 1))) {
                if (hotel().getBlockState(p).isOf(HotelBlocks.UMBRELLA_STAND)) {
                    xaver.moveTo(HotelBot.beside(hotel(), xaver.p.getPos(), p.toImmutable()), 0.0F, 0.0F);
                    xaver.use(p.toImmutable());
                    xaver.use(p.toImmutable());
                    break;
                }
            }
            check("there is one cane for everybody", xaver.count(HotelItems.CANE) == 1);
            xaver.moveTo(fight.boss().getPos().add(0.0, 0.0, -9.0), 0.0F, 0.0F);
        });
        after(6, () -> {
            check("the hall is in the book", Sonnik.knows(d(xaver), "hotel_hall"));
            at = server.getTicks();
        });
        after(200, () -> {
            check("nobody is asked to do anything", !fight.on() && he().act() == ManagerEntity.CLOCK);
            ask(xaver);
        });
        after(2, () -> {
            check("a hand on the clock, and he bows", fight.on() && he().act() == ManagerEntity.BOWS && fight.guests().contains(xaver.p.getUuid()));
            check("he has 240 of life for one guest", fight.life() == Fight.LIFE && Fight.LIFE == 240.0F);
            check("the arch is shut behind them", hotel().getBlockState(hall.room.spot("gate").pos()).isOf(HotelBlocks.VELVET));
            check("there is a chapter about him", record(xaver).met("manager") && Sonnik.knows(d(xaver), "hotel_manager"));
            check("this is no safe place now", !hall.isSafe());
            Hotel.tryWake(xaver.p);
            check("and whoever wants to wake is asked whether they mean it", com.windykindy49.dreamrift.core.SleepManager.isAsleep(xaver.p) && xaver.lodger() != null && xaver.lodger().wakeAsked > 0 && fight.on());
        });

        // ------------------------------------------------------------------------------------------------ the case, and three knocks
        until("then he stands", 120, HotelTest16::stands);
        after(1, () -> {
            was = 0;
            at = fight.openings();
        });
        until("one hand knocks as fast as it likes", 90, () -> {
            heal(xaver);
            before(xaver, 2.6);
            strike(xaver, 8.0F);
            return ++was > 60;
        });
        after(1, () -> check("and does not get it open", fight.openings() == at && !he().open() && fight.life() == Fight.LIFE));
        after(1, () -> check("those who danced have made room and look on from the gallery", all(DancerEntity.class).size() == 13 && all(DancerEntity.class).stream().allMatch(d -> d.state() == DancerEntity.STANDS && d.getY() > hall.room.spot("hall").floor().y + 7.5)));
        until("he winds his watch", 400, () -> {
            heal(xaver);
            if (he().act() != ManagerEntity.WINDS) {
                before(xaver, 2.6);
                if (he().since() % 10 == 0) {
                    strike(xaver, 8.0F);
                }
            }
            return he().act() == ManagerEntity.WINDS && fight.backs() == 0;
        });
        after(1, () -> {
            Lodger l = xaver.lodger();
            Trace.Step s = l.trace.ago(Fight.BACK - Fight.TELL + he().since());
            here = s == null ? null : s.pos();
            xaver.moveTo(he().getPos().add(6.0, floor() - he().getY(), 6.0), 0.0F, 0.0F);
            xaver.p.setHealth(9.0F);
        });
        until("and time is put back", Fight.TELL + 10, () -> fight.backs() == 1);
        after(1, () -> {
            check("all stand where they stood five seconds ago (" + (here == null ? "?" : here.distanceTo(xaver.p.getPos())) + ")", here != null && here.distanceTo(xaver.p.getPos()) < 1.6);
            // (it was twenty then, unless he had just struck; it was nine a moment ago)
            check("with the health they had (" + xaver.p.getHealth() + ")", xaver.p.getHealth() > 9.5F);
            check("one's eyes are told", xaver.word("hotel_time") != null);
            check("and somebody stands where one stood", fight.repeats());
        });
        after(2, () -> check("in one's own skin", fight.echoes() == 1 && all(EchoEntity.class).stream().anyMatch(e -> xaver.p.getUuid().equals(e.owner()))));
        until("knock when it knocks, and the case flies open", 110, () -> {
            heal(xaver);
            before(xaver, 2.6);
            // (whenever the echo of oneself strikes, or in the middle between two blows of its)
            if (he().since() % 10 == 5 || he().knocks() > 0) {
                strike(xaver, 8.0F);
            }
            return he().open();
        });
        after(1, () -> {
            check("there is a deed for it", deed(xaver, "case_open"));
            life = fight.life();
            here = he().getPos();
            Vec3d f = Vec3d.fromPolar(0.0F, he().getYaw());
            xaver.moveTo(new Vec3d(here.x - f.x * 2.0, floor(), here.z - f.z * 2.0), 0.0F, 0.0F);
            strike(xaver, 8.0F);
            check("from behind there is only oak", fight.life() == life);
            before(xaver, 2.4);
            strike(xaver, 8.0F);
            check("from before there is a pendulum", fight.life() == life - 8.0F);
            strike(xaver, 40.0F);
            check("no blow counts for more than thirteen", fight.life() == life - 8.0F - Fight.MOST);
            strike(xaver, 0.2F);
            check("and none for less than one", fight.life() == life - 8.0F - Fight.MOST - Fight.LEAST);
            at = server.getTicks();
            was = he().since();
        });
        until("the case falls to again", Fight.OPENS[0] + 20, () -> !he().open());
        until("up again, he keeps a hand on the door", 60, () -> fight.guarded() && he().guards());
        after(1, () -> {
            at = fight.openings();
            was = 0;
        });
        until("and three hands on it are of no use", 40, () -> {
            heal(xaver);
            if (fight.guarded()) {
                was++;
                xaver.p.swingHand(net.minecraft.util.Hand.MAIN_HAND);
                for (int i = 0; i < 3; i++) {
                    fight.knocked(new Object());
                }
            }
            return was > 6;
        });
        after(1, () -> check("it stays shut", fight.openings() == at && !he().open()));
        after(1, () -> check("after five seconds or so, and nothing more can be done to him", server.getTicks() - at + was >= Fight.OPENS[0] - 4 && fight.stage() == 0));
        until("he takes his watch out again", 900, () -> {
            heal(xaver);
            before(xaver, 7.0);
            return he().act() == ManagerEntity.WINDS && he().since() > 4;
        });
        after(1, () -> {
            check("so far he has never turned his back", !fight.shy());
            for (int i = 0; i < 3; i++) {
                fight.knocked(new Object());
            }
            check("three hands at once break in on him at it", he().open() && fight.shy());
        });
        until("the next time", 1400, () -> {
            heal(xaver);
            if (he().act() != ManagerEntity.WINDS) {
                before(xaver, 5.0);
            }
            return he().act() == ManagerEntity.WINDS && he().since() > Fight.TELL - 8;
        });
        after(1, () -> check("he turns his back on the one who is nearest", Vec3d.fromPolar(0.0F, he().getYaw()).dotProduct(xaver.p.getPos().subtract(he().getPos()).multiply(1.0, 0.0, 1.0).normalize()) < -0.5));
        until("and time is put back all the same", Fight.TELL + 10, () -> fight.repeats());
        after(1, () -> check("and he is not shy any more", !fight.shy()));

        // ------------------------------------------------------------------------------------------------ what the clock does to the hall
        change("WET", 2, () -> fight.isWet(), () -> check("the floor is under water", hotel().getBlockState(BlockPos.ofFloored(xaver.p.getX(), floor(), xaver.p.getZ())).isOf(HotelBlocks.HIGH_WATER)));
        change("DARK", 1, () -> fight.isDark(), () -> {
        });
        after(40, () -> {
            long burn = hall.room.lamps.stream().filter(p -> HotelWays3.burns(hall.room, p) && p.getY() > floor() - 2.0 && p.getY() < floor() + 20.0 && p.toCenterPos().subtract(hall.room.spot("hall").floor()).horizontalLength() < 21.5).count();
            check("no lamp burns in it (" + burn + ")", burn == 0);
        });
        change("GLASS", 3, () -> fight.mirrored(), () -> {
            List<ManagerEntity> two = all(ManagerEntity.class);
            check("there are two of him", two.size() == 2 && two.stream().filter(ManagerEntity::glass).count() == 1);
            ManagerEntity g = two.stream().filter(ManagerEntity::glass).findFirst().orElseThrow();
            Vec3d m = hall.room.spot("hall").floor();
            check("one the image of the other", Math.abs(g.getX() - m.x + he().getX() - m.x) < 0.01 && Math.abs(g.getZ() - he().getZ()) < 0.01);
            at = fight.openings();
            for (int i = 0; i < 3; i++) {
                g.damage(xaver.p.getDamageSources().playerAttack(xaver.p), 8.0F);
            }
            check("which feels nothing at all", fight.openings() == at);
        });
        change("TURNED", 0, () -> fight.isTurned(), () -> {
            check("what was the ceiling is the floor", xaver.p.getY() < hall.room.spot("hall").floor().y - 6.0 && he().getY() < hall.room.spot("hall").floor().y - 6.0);
            check("and whoever fell from what was the floor fell softly (" + was + ")", was == 0);
            xaver.moveTo(new Vec3d(xaver.p.getX(), floor(), xaver.p.getZ()), 0.0F, 0.0F);
        });
        until("and the ceiling again a round later", 700, () -> {
            heal(xaver);
            before(xaver, 7.0);
            return !fight.isTurned();
        });

        // ------------------------------------------------------------------------------------------------ whom he rings for
        staff("cart", () -> {
            CartEntity c = all(CartEntity.class).stream().findFirst().orElse(null);
            if (c != null && c.squaredDistanceTo(xaver.p) < 9.0) {
                xaver.moveTo(xaver.p.getPos().add(3.0, 0.0, 3.0), 0.0F, 0.0F);
            }
        });
        staff("matron", () -> {
            if (!xaver.lodger().lies()) {
                Room r = hall.room;
                BlockPos bed = null;
                for (BlockPos p : BlockPos.iterate(r.at, r.at.add(r.plan.sx - 1, r.plan.sy - 1, r.plan.sz - 1))) {
                    if (hotel().getBlockState(p).isOf(HotelBlocks.BED) && p.toCenterPos().distanceTo(hall.room.spot("hall").floor()) < 24.0 && Math.abs(p.getY() - floor()) < 2.0) {
                        bed = p.toImmutable();
                        break;
                    }
                }
                if (bed == null) {
                    return;
                }
                Vec3d v = HotelBot.beside(hotel(), Vec3d.ofBottomCenter(bed).add(hall.room.spot("hall").floor().subtract(Vec3d.ofBottomCenter(bed)).multiply(1.0, 0.0, 1.0).normalize().multiply(3.0)), bed);
                xaver.moveTo(v == null ? Vec3d.ofBottomCenter(bed.up()) : v, 0.0F, 0.0F);
                xaver.use(bed);
            }
        });
        after(1, () -> xaver.p.stopRiding());
        staff("bellhop", () -> {
            BellhopEntity b = all(BellhopEntity.class).stream().findFirst().orElse(null);
            if (server.getTicks() % 40 == 0) {
                Dreamrift.LOG.info("SELFTEST note: he rings at " + fight.clock() + ", he is at " + he().act() + "/" + he().since() + ", the bellhop " + (b == null ? "not there" : b.state() + " at " + b.distanceTo(xaver.p) + " from the guest and " + b.distanceTo(he()) + " from him"));
            }
            if (b != null && b.state() == BellhopEntity.ASKS) {
                if (xaver.count(HotelItems.TIP) == 0) {
                    xaver.p.getInventory().insertStack(Found.mark(new ItemStack(HotelItems.TIP, 2), xaver.lodger().stay));
                }
                HotelTests.take(xaver, HotelItems.TIP);
                xaver.touch(b);
            }
        });
        after(1, () -> check("there is a deed for it", deed(xaver, "own_staff")));

        // ------------------------------------------------------------------------------------------------ the second stage and the third
        stage(1);
        after(1, () -> check("he has gone on to the next page", he().stage() == 1));
        stage(2);
        after(2, () -> {
            check("in the last hour he stands in the middle and counts", fight.count() == 13 && he().count() == 13 && Math.hypot(he().getX() - hall.room.spot("hall").floor().x, he().getZ() - hall.room.spot("hall").floor().z) < 0.01);
            check("and the great hand goes round", all(ClockHandEntity.class).size() == 1);
            at = fight.dial().length;
            check("the great clock shows how many hours are left", at == 4 && fight.dial()[3] == 13);
        });
        until("three hours are gone", 500, () -> {
            heal(xaver);
            before(xaver, 1.9);
            return fight.count() <= 10 && fight.fell() == 3;
        });
        after(20, () -> {
            check("and with them so much of the floor", hotel().getBlockState(BlockPos.ofFloored(hall.room.spot("hall").floor().add(0.0, -1.0, -10.0))).isAir());
            heal(xaver);
            // (the hand may have struck them a moment ago, and then the game counts only what is more than that)
            xaver.p.timeUntilRegen = 0;
            xaver.moveTo(hall.room.spot("hall").floor().add(0.0, -7.0, -10.0), 0.0F, 0.0F);
        });
        until("whoever falls is set down again", 60, () -> xaver.lodger().crossing == null && xaver.p.getY() > floor() - 1.0);
        after(1, () -> {
            check("and has paid for it (" + xaver.p.getHealth() + ")", xaver.p.getHealth() <= 20.0F - Fight.FALL + 1.0F);
            heal(xaver);
            ClockHandEntity h = all(ClockHandEntity.class).get(0);
            Vec3d along = Vec3d.fromPolar(0.0F, h.points() + 14.0F);
            here = hall.room.spot("hall").floor().add(along.multiply(4.0));
            xaver.moveTo(here, 0.0F, 0.0F);
        });
        until("the hand sweeps whoever does not leap", 60, () -> xaver.p.getHealth() < 20.0F);
        after(1, () -> {
            at = fight.count();
            fight.felled();
        });
        after(3, () -> check("opened, he gives back three hours", fight.count() == Math.min(13, at + Fight.PUT_BACK)));
        until("he shuts his case", Fight.FELLED + 30, () -> !he().open());

        // ------------------------------------------------------------------------------------------------ nought
        until("he counts to the end", 13 * Fight.COUNT_EVERY + 300, () -> {
            if (SleepManager.isAsleep(xaver.p)) {
                heal(xaver);
                before(xaver, 1.9);
            }
            return !fight.on();
        });
        after(6, () -> {
            check("and all of them are signed out", !SleepManager.isAsleep(xaver.p) && Stay.lodger(xaver.p) == null);
            check("that was no victory", Master.times(d(xaver)) == 0 && beaten == 0);
            xaver.p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        });
        until("the hall is taken down", 6000, () -> HotelState.of(server).dirty.isEmpty());

        // ------------------------------------------------------------------------------------------------ the whole of it, alone
        after(2, () -> xaver.p.getInventory().clear());
        whole("alone, with an iron sword and iron on", () -> xaver, 72);
        after(3, () -> {
            check("he has been stopped once", Master.times(d(xaver)) == 1 && beaten == 1);
            check("the one who has stopped him has his watch, a key, thirteen tips and thirteen dreams", xaver.count(HotelItems.WATCH) == 1 && xaver.count(HotelItems.STRANGE_KEY) == 1 && Found.tips(xaver.p.getInventory()) >= 13
                && xaver.count(com.windykindy49.dreamrift.registry.ModItems.DREAM) >= 13);
            check("a number on the key", !Things.StrangeKey.number(HotelTest1.find(xaver, HotelItems.STRANGE_KEY)).isEmpty());
            check("the card of a permanent guest", record(xaver).card() == GuestCards.PERMANENT);
            check("and deeds", deed(xaver, "stopped") && deed(xaver, "stopped_alone"));
            check("the door at the far end has its number, and opens", !hall.room.exit.number.isEmpty());
            check("the arch is open", !hotel().getBlockState(hall.room.spot("gate").pos()).isOf(HotelBlocks.VELVET));
            net.minecraft.block.BlockState under = hotel().getBlockState(BlockPos.ofFloored(hall.room.spot("hall").floor().add(0.0, -1.0, -10.0)));
            check("the hall is whole (" + under + ", " + fight.fell() + ")", !under.isAir() && fight.fell() == 0);
        });
        until("one after another those who danced there go home", 900, () -> all(DancerEntity.class).isEmpty());
        checkOut(() -> xaver);
        after(2, () -> {
            check("what was won is at home with them", xaver.count(HotelItems.WATCH) == 1 && xaver.count(HotelItems.STRANGE_KEY) == 1);
            xaver.p.getInventory().clear();
        });
        until("the hall is taken down", 6000, () -> HotelState.of(server).dirty.isEmpty());

        // ------------------------------------------------------------------------------------------------ and by two
        after(2, () -> {
            yrsa = guest("Yrsa", true);
            HotelTest13.seasoned(yrsa);
            record(yrsa).reach(100);
            record(yrsa).setCard(GuestCards.BLACK);
        });
        checkIn(() -> xaver, "Xaver");
        after(2, () -> {
            DevSelfTest.night();
            HotelTests.home(yrsa);
            hold(yrsa, new ItemStack(HotelItems.CARD));
            if (Hotel.inVials(yrsa.p.getInventory()) < Hotel.DEPOSIT) {
                yrsa.p.getInventory().insertStack(HotelTests.vial(20));
            }
            yrsa.use(HotelTests.head(yrsa));
        });
        after(2, () -> yrsa.p.trySleep(HotelTests.head(yrsa)));
        until("Yrsa comes to the same lobby", 300, () -> yrsa.room() != null && yrsa.room() == xaver.room());
        for (int i = 0; i < 2; i++) {
            Supplier<HotelBot> who = i == 0 ? () -> xaver : () -> yrsa;
            after(2, () -> {
                HotelBot b = who.get();
                record(b).addTips(3);
                HotelScreens.openLift(b.p, 0);
                b.p.currentScreenHandler.onButtonClick(b.p, 10);
            });
            until("the lift takes them up", 500, () -> who.get().room() != null && who.get().room().number == 100 && who.get().lodger().crossing == null);
        }
        after(3, () -> {
            hall = (Ballroom)xaver.room().kind;
            fight = hall.fight();
            check("for one who has stopped him before the far door has a number at once", !hall.room.exit.number.isEmpty());
            for (HotelBot b : new HotelBot[]{xaver, yrsa}) {
                arm(b);
                b.moveTo(he().getPos().add(b == xaver ? -1.5 : 1.5, 0.0, -4.0), 0.0F, 0.0F);
            }
            ask(xaver);
        });
        after(2, () -> check("he has twice his life and more for two (" + fight.life() + ")", fight.guests().size() == 2 && fight.life() == Fight.LIFE * (1.0F + Fight.MORE)));
        until("together they knock him open at once", 260, () -> {
            heal(xaver, yrsa);
            if (he().act() != ManagerEntity.BOWS) {
                before(xaver, 2.6);
                yrsa.moveTo(xaver.p.getPos().add(0.6, 0.0, 0.0), 0.0F, 0.0F);
                strike(xaver, 6.0F);
                strike(yrsa, 6.0F);
            }
            return he().open();
        });
        after(1, () -> {
            check("before time has ever been put back", fight.backs() == 0);
            begin(72, xaver, yrsa);
            fencers.forEach(f -> f.apples = 2);
        });
        after(1, () -> hall.room.here().forEach(l -> l.player().getHungerManager().setSaturationLevel(12.0F)));
        until("and stop him together", 16000, HotelTest16::goes);
        after(1, () -> {
            told("by two");
            check("both of them live", fight.won() && Stay.lodger(xaver.p) != null && Stay.lodger(yrsa.p) != null);
        });
        after(110, () -> {
            check("and both have been given all of it", Master.times(d(xaver)) == 2 && Master.times(d(yrsa)) == 1 && yrsa.count(HotelItems.WATCH) == 1 && record(yrsa).card() == GuestCards.PERMANENT && deed(yrsa, "stopped") && !deed(yrsa, "stopped_alone"));
        });
        checkOut(() -> xaver);
        checkOut(() -> yrsa);
        until("the whole hotel is taken down", 6000, () -> HotelState.of(server).dirty.isEmpty());
        HotelTest1.gone("nothing is left of it", 0);
        after(1, () -> {
            xaver.leaveGame();
            yrsa.leaveGame();
        });
    }

    // ------------------------------------------------------------------------------------------------ steps that come again

    private static void change(String name, int what, java.util.function.BooleanSupplier so, Runnable then) {
        until("he stands", 700, () -> {
            heal(xaver);
            before(xaver, 7.0);
            return stands();
        });
        after(1, () -> fight.hurry(0.0F, what));
        until("at the next stroke: " + name, 700, () -> {
            heal(xaver);
            if (!fight.isTurned()) {
                before(xaver, 7.0);
                was = -1;
            } else {
                // (as far as they have fallen by now, two ticks after they have begun to)
                was = was < 0 ? 100 : (int)xaver.p.fallDistance;
                xaver.p.fallDistance = 15.0F;
            }
            return so.getAsBoolean() && was < 100;
        });
        after(24, then);
    }

    private static void staff(String who, Runnable meanwhile) {
        until("he stands, on the floor and not on the ceiling", 1400, () -> {
            heal(xaver);
            before(xaver, 6.0);
            fight.hurry(0.0F, 2);
            // (early enough for whoever comes to get there before the next stroke)
            return stands() && !fight.isTurned() && fight.clock() < 60;
        });
        after(1, () -> {
            fight.send(who);
            at = fight.openings();
        });
        until("the " + who + " comes when he rings, and he is knocked down by one of his own", 420, () -> {
            heal(xaver);
            if (fight.staffed() == null) {
                before(xaver, 6.0);
            }
            meanwhile.run();
            return he().open();
        });
        until("he gets up", Fight.FELLED + 30, () -> !he().open());
    }

    /** Takes from him what he has left in this stage. */
    private static void stage(int next) {
        until("he stands", 700, () -> {
            heal(xaver);
            before(xaver, 6.0);
            return stands();
        });
        after(1, () -> fight.felled());
        until("so much is taken from him that a new stage begins: " + next, Fight.FELLED + 10, () -> {
            heal(xaver);
            before(xaver, 2.4);
            strike(xaver, 13.0F);
            return fight.stage() == next;
        });
    }

    private static void arm(HotelBot b) {
        b.p.getInventory().clear();
        b.p.getInventory().selectedSlot = 0;
        b.p.getInventory().setStack(0, new ItemStack(Items.IRON_SWORD));
        b.p.getInventory().setStack(1, Found.mark(new ItemStack(HotelItems.TIP, 4), b.lodger().stay));
        b.p.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        b.p.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        b.p.equipStack(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
        b.p.equipStack(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        heal(b);
        b.p.getHungerManager().setSaturationLevel(12.0F);
    }

    private static void begin(int minds, HotelBot... all) {
        fencers = HotelFencer.of(fight, minds, all);
        at = server.getTicks();
        java.util.Arrays.fill(STAGES, 0);
    }

    /** One tick of all who fight. Returns whether it is over. */
    private static boolean goes() {
        fencers.forEach(HotelFencer::tick);
        int s = fight.won() ? 3 : fight.stage();
        if (STAGES[s] == 0) {
            STAGES[s] = server.getTicks() - at + 1;
        }
        return !fight.on();
    }

    private static void told(String how) {
        Dreamrift.LOG.info("SELFTEST note: the fight " + how + ": " + (server.getTicks() - at) / 20 + " s, stages after " + STAGES[1] / 20 + ", " + STAGES[2] / 20 + " and " + STAGES[3] / 20 + " s; opened " + fight.openings() + " times, put back " + fight.backs() + " times; " + fencers);
    }

    private static void whole(String how, Supplier<HotelBot> who, int minds) {
        checkIn(who, "Xaver");
        after(2, () -> {
            HotelBot b = who.get();
            record(b).addTips(3);
            HotelScreens.openLift(b.p, 0);
            b.p.currentScreenHandler.onButtonClick(b.p, 10);
        });
        until("up to the hall", 500, () -> who.get().room() != null && who.get().room().number == 100 && who.get().lodger().crossing == null);
        after(3, () -> {
            hall = (Ballroom)who.get().room().kind;
            fight = hall.fight();
            arm(who.get());
            ask(who.get());
            begin(minds, who.get());
        });
        until("he is fought " + how, 16000, HotelTest16::goes);
        after(1, () -> {
            told(how);
            check("one guest can stop him " + how, fight.won());
        });
        after(110, () -> {
        });
    }
}
