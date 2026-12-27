package com.windykindy49.dreamrift.bed;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.bed.entity.BogeyEntity;
import com.windykindy49.dreamrift.bed.entity.BundleEntity;
import com.windykindy49.dreamrift.bed.entity.CaptainEntity;
import com.windykindy49.dreamrift.bed.entity.DustEntity;
import com.windykindy49.dreamrift.bed.entity.TrainEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.night.Bogeyman;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.core.Companions;
import com.windykindy49.dreamrift.entity.CompanionEntity;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

/** b20: he plays at being large again. Whoever's room it is asks him, and nobody else; he comes when it is dark, or, if it is dark already, at once. One leaves in the middle of it, loses, wins; and each time he is who he was before. */
final class DevBed20 {
    private static BogeyEntity him;
    private static int n, was;

    private DevBed20() {
    }

    private static Bogeyman man() {
        return run().bogeyman;
    }

    /** He is asked, and answered with the third drawing. */
    private static boolean plays() {
        if (man().known() == Bogeyman.WITH) {
            if (!Bogeyman.asked(p)) {
                return false;
            }
        } else {
            // (as the game does it: first at the spot one looks at)
            if (!man().him().interactAt(p, Vec3d.ZERO, Hand.MAIN_HAND).isAccepted()) {
                return false;
            }
        }
        man().chosen(p, Bogeyman.PLAYS);
        return man().plays() && man().his();
    }

    private static boolean lies() {
        return man().him() != null && !man().him().isRemoved() && man().him().stage() == BogeyEntity.LUMP;
    }

    private static boolean vast() {
        him = man().him();
        return him != null && !him.isRemoved() && him.stage() == BogeyEntity.VAST;
    }

    /** Whether nobody is about but those who are there on his night as well. */
    private static boolean alone() {
        return run().foes.all().stream().allMatch(e -> e instanceof CaptainEntity || e instanceof TrainEntity || e instanceof DustEntity);
    }

    /** He is no larger than anybody by now, and one makes a face at him till he has to laugh. How long that took is told in ticks. */
    private static void laughs(IntConsumer told) {
        after(1, () -> {
            n = 0;
            run().set(NightRun.Phase.DARK, 600, 12.0F);
        });
        after(50, () -> him = man().him());
        for (int i = 0; i < 44; i++) {
            after(3, () -> {
                if (him != null && !him.isRemoved() && him.stage() == BogeyEntity.SMALL) {
                    Vec3d by = him.getPos().add(2.6, 0.0, 0.0);
                    p.teleport(rooms(), by.x, by.y, by.z, 90.0F, 0.0F);
                    turn(p, 90.0F, 0.0F);
                    ItemStack t = Toys.fresh(BedItems.TORCH);
                    t.getOrCreateNbt().putBoolean("on", true);
                    hold(t);
                    p.setSneaking(true);
                    n++;
                }
            });
        }
        after(2, () -> {
            p.setSneaking(false);
            told.accept(n * 3);
        });
    }

    /** What there is of these in the parcels by one's bed; they are taken away. */
    private static int parcels(java.util.function.Predicate<ItemStack> what) {
        List<BundleEntity> all = near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 12.0);
        return all.stream().flatMap(b -> b.in().stream()).filter(what).mapToInt(ItemStack::getCount).sum();
    }

    private static void clears() {
        near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 12.0).forEach(net.minecraft.entity.Entity::discard);
    }

    static void script() {
        after(2, () -> {
            up();
            clears();
            d().memory.putString("bogey", "guards");
            d().memory.remove("companion");
            d().memory.remove("bed_parcel");
            d().counters.remove("bogey_games");
            d().awakened = true;
        });
        into(8);
        after(40, () -> {
            check("bed: he lies where he is, and nobody comes", lies() && !man().his() && man().ready());
            ServerPlayerEntity guest = DevBedDoor.fake(server, "Guest");
            guest.teleport(rooms(), him().x + 1.0, him().y, him().z, 90.0F, 0.0F);
            man().asks(guest);
            man().chosen(guest, Bogeyman.PLAYS);
            man().chosen(p, Bogeyman.PLAYS);
            check("bed: a guest asks him nothing, neither for themselves nor in the name of whoever's room it is", !man().plays() && lies());
            server.getPlayerManager().remove(guest);
            was = run().foes.all().size();
            boolean plays = plays();
            note("there were " + was + " about, and are " + run().foes.all().size());
            check("bed: asked in the evening he is gone from where he lay, everybody makes way for him, and it is evening still", plays && man().him() == null && run().phase() == NightRun.Phase.EVENING && man().burning() == Bogeyman.LAMPS && alone() && run().foes.all().size() < was);
        });
        after(80, () -> {
            check("bed: till it is dark nobody comes", man().him() == null && run().phase() == NightRun.Phase.EVENING && run().darkness() == Bogeyman.LASTS);
            run().set(NightRun.Phase.DARK, 1, 5.0F);
        });
        after(130, () -> {
            check("bed: in the dark all four lights go out, and he is there, as large as ever he was", vast() && man().burning() == 0 && run().fear() >= Bogeyman.CUPBOARD && alone());
            // ---- off in the middle of it
            run().set(NightRun.Phase.DARK, 300, 88.0F);
            up();
        });
        after(90, () -> {
            float fear = BedState.of(server).room(d().home()).getFloat("fear");
            note("the child is afraid by " + fear + " once nobody is there");
            check("bed: whoever leaves in the middle of it has lost nothing, and the child is as it was", run() == null && d().memory.getString("bogey").equals("guards") && d().count("bogey_games") == 0 && fear < 6.0F);
        });
        // ---- back in the same sleep, or in another: nothing of it goes on by itself
        into(8);
        after(40, () -> {
            check("bed: he lies there again, and nothing of the game goes on by itself", lies() && !man().his() && !man().plays());
            run().set(NightRun.Phase.DARK, 2000, 20.0F);
        });
        after(130, () -> {
            check("bed: nor in the dark", lies() && !man().his() && man().burning() == Bogeyman.LAMPS);
            check("bed: asked in the dark he has the dark to himself, from its beginning", plays() && run().ticks() < 5 && run().phase() == NightRun.Phase.DARK && alone() && man().him() == null);
        });
        after(130, () -> {
            check("bed: and he is there", vast() && man().burning() == 0);
            run().frighten(100.0F);
        });
        after(10, () -> check("bed: when the child cries he is small at once, and is what he was", run().phase() == NightRun.Phase.CRY && !man().plays() && lies() && man().known() == Bogeyman.GUARDS && d().count("bogey_games") == 0));
        after(NightRun.CRYING + 40, () -> {
            check("bed: one wakes as after any night, and there are no buttons for it", !inRoom(p) && Bogeyman.guards(d()) && parcels(s -> s.isOf(BedItems.BUTTON)) == 0);
            clears();
            Companions.joins(p, d(), "bogey");
            d().memory.putString("bogey", "with");
        });
        // ---- he who goes along plays as well
        into(8);
        after(40, () -> {
            CompanionEntity with = Companions.with(p);
            check("bed: he goes along", with != null && with.getKind() == CompanionEntity.BOGEY && !man().his());
            check("bed: he who goes along can be asked as well", plays() && man().step() == 0);
        });
        after(20, () -> {
            check("bed: he does not go along while he is about to be large", Companions.with(p) == null && Companions.kind(d()) == CompanionEntity.BOGEY && man().known() == Bogeyman.WITH);
            run().set(NightRun.Phase.DARK, 1, 5.0F);
        });
        after(130, () -> check("bed: he is there", vast()));
        laughs(took -> {
            note("he held out " + took + " ticks");
            was = took;
            check("bed: laughed small, he is with the one he goes with, and it grows light", !man().plays() && man().him() == null && man().known() == Bogeyman.WITH && d().count("bogey_games") == 1 && run().phase() == NightRun.Phase.DAWN && run().fear() < 1.0F && man().burning() == Bogeyman.LAMPS);
        });
        after(10, () -> check("bed: and goes along again", Companions.with(p) != null && Companions.with(p).getKind() == CompanionEntity.BOGEY));
        after(NightRun.DAWN + 30, () -> {
            int buttons = parcels(s -> s.isOf(BedItems.BUTTON)), wax = parcels(s -> List.of(BedItems.CRAYONS).contains(s.getItem()));
            note(buttons + " buttons and " + wax + " crayons in the morning");
            check("bed: in the morning there are buttons for it, and a crayon", !inRoom(p) && buttons == Bogeyman.PRIZE && wax >= 1);
            clears();
        });
        // ---- and each time he tries a little harder
        into(8);
        after(40, () -> {
            check("bed: the next time he tries a little harder", plays() && man().step() == 1);
            run().set(NightRun.Phase.DARK, 1, 5.0F);
        });
        after(130, () -> check("bed: and the child is a little more afraid when he comes", vast() && run().fear() > Bogeyman.COMES + 1.0F));
        laughs(took -> {
            note("he held out " + took + " ticks, and " + was + " the time before");
            check("bed: he can be laughed small all the same", took > 0 && !man().plays() && d().count("bogey_games") == 2 && run().phase() == NightRun.Phase.DAWN);
        });
        after(NightRun.DAWN + 30, () -> {
            check("bed: there is a button more for it", parcels(s -> s.isOf(BedItems.BUTTON)) == Bogeyman.PRIZE + 1);
            clears();
            d().counters.put("bogey_games", 40);
        });
        into(8);
        after(40, () -> {
            check("bed: but not without an end", plays() && man().step() == Bogeyman.HARDER);
            run().set(NightRun.Phase.DARK, 1, 5.0F);
        });
        after(130, () -> {
            check("bed: then too he can still be got the better of: the child is not beside itself when he comes", vast() && run().fear() < 90.0F);
            // ---- and if the morning comes before he is laughed small, that is no harm either
            run().set(NightRun.Phase.DARK, run().darkness() - 1, 50.0F);
        });
        after(20, () -> check("bed: when it grows light he is small, whether he has been laughed at or not", run().phase() == NightRun.Phase.DAWN && !man().plays() && man().him() == null && Companions.with(p) != null && d().count("bogey_games") == 40));
        after(NightRun.DAWN + 30, () -> {
            check("bed: and there are no buttons for that", parcels(s -> s.isOf(BedItems.BUTTON)) == 0);
            clears();
            up();
            d().memory.remove("bogey");
            d().memory.remove("companion");
            d().counters.remove("bogey_games");
        });
    }

    private static Vec3d him() {
        return man().him().getPos();
    }
}
