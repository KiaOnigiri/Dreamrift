package com.windykindy49.dreamrift.bed.night;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.WayEntity;
import com.windykindy49.dreamrift.bed.other.Elsewhere;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Opened;
import com.windykindy49.dreamrift.bed.room.Theme;
import com.windykindy49.dreamrift.bed.room.Wardrobe;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

/** The doors in the back of the wardrobe: which of them there are just now. That to another child is there once in a night; one to a friend for as long as the friend is in their own room; and whoever is a guest has one that leads home. */
public final class Ways {
    private final NightRun run;
    private WayEntity child;
    private final Map<UUID, WayEntity> friends = new HashMap<>();
    private final Map<UUID, Integer> where = new HashMap<>();

    Ways(NightRun run) {
        this.run = run;
    }

    private WayEntity door(int place) {
        WayEntity w = new WayEntity(BedEntities.WAY, this.run.world());
        Vec3d at = this.run.at(Wardrobe.X1 + 0.94, Wardrobe.FLOOR, Wardrobe.DOORS[place]);
        w.refreshPositionAndAngles(at.x, at.y, at.z, 90.0F, 0.0F);
        return w;
    }

    private void hang(WayEntity w) {
        this.run.world().spawnEntity(w);
        this.run.keep(w);
    }

    void lay() {
        this.child = null;
        this.friends.clear();
        this.where.clear();
        this.tick();
    }

    public WayEntity child() {
        return this.child;
    }

    public Map<UUID, WayEntity> friends() {
        return this.friends;
    }

    void tick() {
        int open = this.run.opened();
        if ((open & Opened.WOOD) == 0) {
            return;
        }
        boolean back = (open & Opened.BACK) != 0;
        boolean waits = back && Elsewhere.waits(this.run.server, this.run.plot);
        if (back && (this.child == null || this.child.isRemoved())) {
            // (the door is there on every night. What hangs on it is there only as long as somebody waits behind it)
            this.child = this.door(0);
            NbtCompound tonight = Elsewhere.tonight(this.run.server, this.run.plot);
            this.child.child(this.run.plot, Theme.of(tonight.getInt("theme")), Dread.of(tonight.getInt("dread")));
            this.hang(this.child);
        }
        if (this.child != null) {
            this.child.waits(waits);
        }
        Map.Entry<UUID, Dreamer> host = Rooms.owner(this.run.server, this.run.plot);
        Set<UUID> there = new HashSet<>();
        for (ServerPlayerEntity p : this.run.server.getPlayerManager().getPlayerList()) {
            if (!SleepManager.isDreaming(p) || host == null || p.getUuid().equals(host.getKey())) {
                continue;
            }
            Dreamer d = DreamerState.of(p);
            boolean guest = Rooms.run(p) == this.run && d.guestOf == null && d.home() != this.run.plot;
            // (a friend whose room is their own tonight, and who is in it)
            boolean friend = back && !guest && d.guestOf == null && Rooms.run(p) != null && Rooms.run(p).plot == d.home();
            if (!guest && !friend) {
                continue;
            }
            there.add(p.getUuid());
            WayEntity had = this.friends.get(p.getUuid());
            if (had != null && !had.isRemoved() && had.kind() == (guest ? WayEntity.HOME : WayEntity.FRIEND)) {
                continue;
            }
            if (had != null) {
                had.discard();
                this.friends.remove(p.getUuid());
                this.where.remove(p.getUuid());
            }
            int place = guest ? back ? 4 : 0 : 0;
            if (!guest) {
                for (int i = 3; i >= 1; i--) {
                    place = this.where.containsValue(i) ? place : i;
                }
                if (place == 0) {
                    // (there are three places to draw a door)
                    continue;
                }
            } else if (this.where.containsValue(place)) {
                continue;
            }
            WayEntity w = this.door(place);
            w.friend(guest ? d.home() : d.home(), p.getUuid(), p.getGameProfile().getName(), guest);
            this.hang(w);
            this.friends.put(p.getUuid(), w);
            this.where.put(p.getUuid(), place);
        }
        this.friends.entrySet().removeIf(e -> {
            if (there.contains(e.getKey())) {
                return false;
            }
            e.getValue().discard();
            this.where.remove(e.getKey());
            return true;
        });
    }
}
