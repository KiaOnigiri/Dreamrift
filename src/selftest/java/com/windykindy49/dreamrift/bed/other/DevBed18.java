package com.windykindy49.dreamrift.bed.other;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;
import static com.windykindy49.dreamrift.bed.other.DevOther.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.WayEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Theme;
import com.windykindy49.dreamrift.bed.room.Wardrobe;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

/** b18: together. By the back of the wardrobe to a friend who sleeps in a dream of their own, and home; both through the door to another child; and the night watched through by a friend's bed. */
public final class DevBed18 {
    private static ServerPlayerEntity friend;
    private static WayEntity door;
    private static net.minecraft.nbt.NbtCompound mine;

    private DevBed18() {
    }

    private static Dreamer f() {
        return DreamerState.of(friend);
    }

    public static void script() {
        into(8);
        after(5, () -> {
            quiet();
            d().memory.remove("bed_stickers");
            d().memory.remove("bed_parcel");
            friend = DevBedDoor.fake(server, "Friend");
            stand(friend, DevBedDoor.overworld(), 12.5, DevBedDoor.ground(), 4.5, 0.0F, 0.0F);
            f().bump("nightmares_solved", 1);
            f().counters.put("bed_nights", 7);
            f().memory.putInt("bed_story", 7);
            good("a friend falls asleep in a dream of their own", sleep(friend) && f().home() != d().home() && f().guestOf == null);
            Rooms.keep(server, f().home(), 1200);
            good("while they are not in their room there is no door to it", run().ways.friends().isEmpty());
        });
        after(100, () -> Rooms.crawl(friend, f().home()));
        till("the friend is in their room", () -> Rooms.is(friend.getWorld()));
        after(100, () -> {
            door = run().ways.friends().get(friend.getUuid());
            WayEntity other = Rooms.run(f().home()).ways.friends().get(p.getUuid());
            good("in the back of the wardrobe there is a door to the friend, and one to oneself in theirs", door != null && door.kind() == WayEntity.FRIEND && door.name().equals("Friend") && other != null && other.kind() == WayEntity.FRIEND);
            put(p, Wardrobe.X1 - 3.0, Wardrobe.FLOOR, Wardrobe.DOORS[1], -90.0F, 0.0F);
            hold(ItemStack.EMPTY);
            if (door != null) {
                touch(door);
            }
            good("it opens", Elsewhere.goes(p));
        });
        till("one is at the friend's", () -> Rooms.run(p) == Rooms.run(f().home()));
        after(60, () -> {
            NightRun theirs = Rooms.run(f().home());
            var l = Rooms.local(p.getPos());
            note("at the friend's at " + l);
            good("one comes out of the friend's wardrobe, and they are two there", theirs != null && theirs.players().size() == 2 && l.x > Wardrobe.X1 - 6.0 && (run() == null || run().players().isEmpty()));
            WayEntity home = theirs.ways.friends().get(p.getUuid());
            good("and one of the doors there leads home", home != null && home.kind() == WayEntity.HOME && home.plot == d().home());
            if (home != null) {
                touch(home);
            }
        });
        till("home", () -> Rooms.run(p) == run());
        after(60, () -> {
            good("one is among one's own coats", run().players().contains(p) && Rooms.local(p.getPos()).x > Wardrobe.X1 - 6.0);
            // ---- the friend comes, and both go to another child
            choose(Theme.DINOS, Dread.STORM, 13L);
            WayEntity here = Rooms.run(f().home()).ways.friends().get(p.getUuid());
            if (here != null) {
                friend.getInventory().clear();
                friend.interact(here, net.minecraft.util.Hand.MAIN_HAND);
            }
        });
        till("the friend is here", () -> Rooms.run(friend) == run());
        after(40, () -> {
            good("the friend comes by the same way", run().players().size() == 2);
            touch(run().ways.child());
        });
        after(6, () -> Elsewhere.goes(friend, d().home()));
        till("both are there", () -> Elsewhere.at(p) != null && Elsewhere.at(friend) == Elsewhere.at(p));
        after(20, () -> {
            Visit v = visit();
            good("two watch by the bed of another child", v != null && v.players().size() == 2);
            if (v != null) {
                v.stand(NightRun.Phase.DARK, Visit.DARKNESS - 3, 10.0F);
            }
        });
        till("their morning", () -> Elsewhere.at(p) == null && Elsewhere.at(friend) == null);
        after(40, () -> {
            int n = Stickers.of(Theme.DINOS, Dread.STORM);
            good("each of them has a sticker for it, and both are where they came from", Stickers.has(d(), n) && Stickers.has(f(), n) && run().players().size() == 2);
            // ---- a night of the friend's: whoever has watched there with them
            WayEntity home = run().ways.friends().get(friend.getUuid());
            good("the friend's way home is there", home != null && home.kind() == WayEntity.HOME);
            if (home != null) {
                friend.interact(home, net.minecraft.util.Hand.MAIN_HAND);
            }
        });
        till("the friend is home", () -> Rooms.run(friend) != null && Rooms.run(friend).plot == f().home());
        after(60, () -> {
            put(p, Wardrobe.X1 - 3.0, Wardrobe.FLOOR, Wardrobe.DOORS[1], -90.0F, 0.0F);
            WayEntity again = run().ways.friends().get(friend.getUuid());
            good("and there is a door to them again", again != null && again.kind() == WayEntity.FRIEND);
            if (again != null) {
                touch(again);
            }
        });
        till("at the friend's, and one's own night is over", () -> Rooms.run(p) == Rooms.run(f().home()));
        after(60, () -> {
            // ---- somebody has stayed at home and seen the night through there
            Rooms.run(f().home()).set(NightRun.Phase.EVENING, 300, 0.0F);
            mine = com.windykindy49.dreamrift.bed.BedState.of(server).room(d().home());
            mine.putBoolean("over", true);
            WayEntity home = Rooms.run(f().home()).ways.friends().get(p.getUuid());
            if (home != null) {
                touch(home);
            }
        });
        till("home from there", () -> Rooms.run(p) != Rooms.run(f().home()));
        after(20, () -> {
            good("whoever comes home when their night is over does not begin another", SleepManager.isDreaming(p) && !Rooms.is(p.getWorld()) && mine.getBoolean("over"));
            mine.putBoolean("over", false);
            Rooms.keep(server, d().home(), 1200);
        });
        after(100, () -> Rooms.crawl(p, d().home()));
        till("in one's own room again", () -> Rooms.run(p) != null && Rooms.run(p) == run());
        after(60, () -> {
            WayEntity again = run().ways.friends().get(friend.getUuid());
            if (again != null) {
                put(p, Wardrobe.X1 - 3.0, Wardrobe.FLOOR, Wardrobe.DOORS[1], -90.0F, 0.0F);
                touch(again);
            }
        });
        till("at the friend's once more", () -> Rooms.run(p) == Rooms.run(f().home()));
        after(20, () -> {
            NightRun theirs = Rooms.run(f().home());
            theirs.foes.up().forEach(net.minecraft.entity.Entity::discard);
            theirs.foes.clear();
            theirs.set(NightRun.Phase.DAWN, 1, 0.0F);
        });
        till("both are awake", () -> !SleepManager.isAsleep(p) && !SleepManager.isAsleep(friend));
        after(20, () -> {
            good("a night watched through by a friend's bed is worth a sticker of its own", Stickers.has(d(), Stickers.FRIEND) && !Stickers.has(f(), Stickers.FRIEND));
        });
        // ---- the host wakes while both are with another child
        into(8);
        after(5, () -> {
            quiet();
            sleep(friend);
            Rooms.keep(server, f().home(), 1200);
        });
        after(100, () -> Rooms.crawl(friend, f().home()));
        till("the friend is in their room again", () -> Rooms.is(friend.getWorld()));
        after(60, () -> {
            WayEntity here = Rooms.run(f().home()).ways.friends().get(p.getUuid());
            if (here != null) {
                friend.interact(here, net.minecraft.util.Hand.MAIN_HAND);
            }
        });
        till("the friend is here again", () -> Rooms.run(friend) == run());
        after(40, () -> {
            choose(Theme.DINOS, Dread.HEIGHT, 13L);
            touch(run().ways.child());
        });
        after(6, () -> Elsewhere.goes(friend, d().home()));
        till("both are there again", () -> Elsewhere.at(p) != null && Elsewhere.at(friend) == Elsewhere.at(p));
        after(20, () -> {
            friend.getInventory().clear();
            friend.getInventory().setStack(2, new ItemStack(BedItems.PILLOW, 2));
            friend.getInventory().setStack(3, new ItemStack(BedItems.COIN, 2));
            up();
        });
        after(20, () -> {
            String pockets = f().memory.getCompound("bed_pockets").toString();
            note("the guest is in " + friend.getWorld().getRegistryKey().getValue() + ", with " + pockets);
            good("a guest whom a waking host puts out has what is theirs, and nothing that was only lent", SleepManager.isDreaming(friend) && !Rooms.is(friend.getWorld()) && pockets.contains("bed_coin") && !pockets.contains("bed_pillow"));
            SleepManager.wake(friend, SleepManager.Wake.WOKEN, 0.0F, null);
            server.getPlayerManager().remove(friend);
        });
    }
}
