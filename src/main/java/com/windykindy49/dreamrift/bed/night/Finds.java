package com.windykindy49.dreamrift.bed.night;

import com.windykindy49.dreamrift.bed.block.Bricks;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.room.House;
import com.windykindy49.dreamrift.bed.room.Room;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.Vec3d;

/** What was lost in the room and can be found: strewn anew when an evening begins. The toys lie where a child would have left them, the rest where such things roll. */
public final class Finds {
    /** How many small things lie about in the first night, and how many more in each later one. */
    public static int SMALL = 34, SMALL_MORE = 8;

    /** A toy that lies in one place from a certain night on, until somebody has taken it. */
    private record Toy(int night, int x, int y, int z, java.util.function.Supplier<ItemStack> what) {
    }

    private static List<Toy> toys;
    private final NightRun run;
    private final ArrayDeque<Object[]> todo = new ArrayDeque<>();

    Finds(NightRun run) {
        this.run = run;
    }

    private static Toy toy(int night, int x, int y, int z, Item what, int n) {
        return new Toy(night, x, y, z, () -> Toys.fresh(what).copyWithCount(n));
    }

    private static List<Toy> toys() {
        if (toys == null) {
            List<Toy> t = new ArrayList<>();
            // the first night: what one needs to get through it lies near, in the light
            t.add(toy(1, 66, 0, 128, BedItems.TORCH, 1));
            t.add(toy(1, 17, 0, 104, BedItems.BLANKET, 1));
            t.add(toy(1, 20, 0, 110, BedItems.PEG, 4));
            t.add(toy(1, 132, 0, 92, BedItems.BROKEN_PISTOL, 1));
            t.add(toy(1, 104, 0, 66, BedItems.BROKEN_YOYO, 1));
            t.add(toy(1, 143, 0, 126, BedItems.PLANE, 1));
            // the second: the town
            t.add(toy(2, 100, 0, 200, BedItems.BROKEN_SLINGSHOT, 1));
            t.add(toy(2, 143, 0, 192, BedItems.BROKEN_TOP, 1));
            t.add(toy(2, 154, 0, 158, BedItems.BROKEN_CAR, 1));
            t.add(toy(2, 90, 0, 192, BedItems.DOMINO, 12));
            // the third: the desk, and a bear that fell out of the chest
            t.add(toy(3, 164, 0, 220, BedItems.BROKEN_BEAR, 1));
            t.add(toy(3, 98, Room.DESK_TOP + 1, 22, BedItems.ALBUM, 1));
            int[][] at = {{118, 27}, {115, 12}, {128, 20}, {96, 29}, {129, 13}, {114, 8}, {130, 29}, {115, 20}};
            for (int i = 0; i < at.length; i++) {
                t.add(toy(3, at[i][0], Room.DESK_TOP, at[i][1], BedItems.CRAYONS[i], 1));
            }
            toys = t;
        }
        return toys;
    }

    private static String name(ItemStack s) {
        return "got." + Registries.ITEM.getId(s.getItem()).getPath();
    }

    /** One of the things that lie in one place has been taken: it does not lie there again. */
    void taken(ItemStack s) {
        for (Toy t : toys()) {
            if (t.what.get().isOf(s.getItem())) {
                this.run.record().putBoolean(name(s), true);
            }
        }
    }

    void scatter() {
        NbtCompound r = this.run.record();
        Random dice = new Random(this.run.count() * 104729L + this.run.plot * 17L);
        int night = this.run.night();
        List<Toy> again = new ArrayList<>();
        for (Toy t : toys()) {
            if (t.night <= night) {
                if (!r.getBoolean(name(t.what.get()))) {
                    this.later(t.what.get(), t.x + 0.5, t.y, t.z + 0.5, dice.nextFloat() * 360.0F);
                } else if (!t.what.get().isOf(BedItems.BLANKET)) {
                    again.add(t);
                }
            }
        }
        // now and then one of those turns up a second time, as such things do
        if (!again.isEmpty() && dice.nextInt(2) == 0) {
            Toy t = again.get(dice.nextInt(again.size()));
            int[] p = spot(dice, night, this.run.opened());
            this.later(t.what.get(), p[0] + 0.5, 0.0, p[1] + 0.5, dice.nextFloat() * 360.0F);
        }
        // the other sock of each of tonight's snakes
        int[][] socks = {{126, 60}, {46, 172}, {164, 232}, {82, 233}, {24, 88}, {168, 116}, {66, 152}};
        for (int i = 0; i < 2; i++) {
            int[] p = socks[Math.floorMod(this.run.count() * 3 + i * 4, socks.length)];
            this.later(Toys.Sock.of(Foes.sockOf(this.run, i)), p[0] + 0.5, 0.0, p[1] + 0.5, dice.nextFloat() * 360.0F);
        }
        int n = SMALL + (Math.min(night, 4) - 1) * SMALL_MORE;
        for (int i = 0; i < n; i++) {
            int[] p = spot(dice, night, this.run.opened());
            this.later(small(dice, night), p[0] + 0.2 + dice.nextDouble() * 0.6, 0.0, p[1] + 0.2 + dice.nextDouble() * 0.6, dice.nextFloat() * 360.0F);
        }
        if (this.run.house.open()) {
            // what lies about in the doll's house: cups on the tables, needles and scraps where she sews
            for (int[] p : House.FINDS) {
                if (dice.nextInt(4) > 0) {
                    ItemStack what = switch (p[3]) {
                        case 0 -> new ItemStack(BedItems.CUP);
                        case 1 -> new ItemStack(BedItems.NEEDLE, 1 + dice.nextInt(2));
                        case 2 -> new ItemStack(BedItems.SCRAP, 1 + dice.nextInt(3));
                        case 3 -> new ItemStack(BedItems.BUTTON, 2 + dice.nextInt(3));
                        default -> new ItemStack(dice.nextBoolean() ? BedItems.THREAD : BedItems.BEAD, 2 + dice.nextInt(2));
                    };
                    this.later(what, p[0] + 0.3 + dice.nextDouble() * 0.4, p[1] + 0.02, p[2] + 0.3 + dice.nextDouble() * 0.4, dice.nextFloat() * 360.0F);
                }
            }
        }
        if (this.run.closet.open()) {
            for (int[] p : com.windykindy49.dreamrift.bed.room.Wardrobe.FINDS) {
                if (dice.nextInt(5) > 0) {
                    ItemStack what = switch (p[3]) {
                        case 0 -> new ItemStack(BedItems.FUR, 1 + dice.nextInt(2));
                        case 1 -> new ItemStack(BedItems.SILK, 1 + dice.nextInt(2));
                        case 2 -> new ItemStack(BedItems.HOOK);
                        case 3 -> new ItemStack(BedItems.SEED, 1 + dice.nextInt(2));
                        case 4 -> new ItemStack(BedItems.LAVENDER);
                        default -> new ItemStack(BedItems.CANDLE);
                    };
                    this.later(what, p[0] + 0.3 + dice.nextDouble() * 0.4, p[1] + 0.3, p[2] + 0.3 + dice.nextDouble() * 0.4, dice.nextFloat() * 360.0F);
                }
            }
        }
        if (night >= 3) {
            for (int i = 0; i < 8; i++) {
                int x = 90 + dice.nextInt(48), z = 6 + dice.nextInt(24);
                this.later(new ItemStack(dice.nextInt(3) == 0 ? BedItems.CLIP : BedItems.PAPER, 1 + dice.nextInt(2)), x + 0.5, Room.DESK_TOP + 1.2, z + 0.5, dice.nextFloat() * 360.0F);
            }
        }
    }

    private static ItemStack small(Random dice, int night) {
        int k = dice.nextInt(night == 1 ? 34 : 50);
        if (k < 7) {
            return new ItemStack(BedItems.THREAD, 1 + dice.nextInt(3));
        }
        if (k < 13) {
            return new ItemStack(BedItems.BUTTON, 1 + dice.nextInt(2));
        }
        if (k < 18) {
            return new ItemStack(BedItems.BEAD, 2 + dice.nextInt(4));
        }
        if (k < 21) {
            return new ItemStack(BedItems.RUBBER);
        }
        if (k < 23) {
            return new ItemStack(BedItems.COTTON, 1 + dice.nextInt(2));
        }
        if (k < 25) {
            return new ItemStack(BedItems.COIN);
        }
        if (k < 27) {
            return new ItemStack(BedItems.PAPER, 1 + dice.nextInt(2));
        }
        if (k < 29) {
            return new ItemStack(BedItems.PEG, 1 + dice.nextInt(2));
        }
        if (k < 30) {
            return new ItemStack(BedItems.MATCHBOX);
        }
        if (k < 31) {
            return new ItemStack(BedItems.SPOOL);
        }
        if (k < 34) {
            return new ItemStack(BedItems.MARBLE, 1 + dice.nextInt(3));
        }
        if (k < 39) {
            return new ItemStack(BedItems.SPRING, 1 + dice.nextInt(2));
        }
        if (k < 44) {
            return new ItemStack(BedItems.COG, 1 + dice.nextInt(2));
        }
        if (k < 46) {
            return new ItemStack(BedItems.DOMINO, 3 + dice.nextInt(4));
        }
        return Bricks.handful(net.minecraft.util.math.random.Random.create(dice.nextLong()));
    }

    /** Somewhere on the floor where a thing may have rolled: into the carpet, under the edge of something, anywhere. */
    static int[] spot(Random dice, int night, int opened) {
        for (int tries = 0; tries < 400; tries++) {
            int x, z, how = dice.nextInt(10);
            if (how < 5) {
                x = Room.CARPET_X0 + 2 + dice.nextInt(Room.CARPET_X1 - Room.CARPET_X0 - 3);
                z = Room.CARPET_Z0 + 2 + dice.nextInt(Room.CARPET_Z1 - Room.CARPET_Z0 - 3);
                if (!Room.path(x, z) && dice.nextInt(3) > 0) {
                    continue;
                }
            } else if (how < 7 && night >= 2) {
                x = Room.TOWN_X0 + dice.nextInt(Room.TOWN_X1 - Room.TOWN_X0);
                z = Room.TOWN_Z0 - 14 + dice.nextInt(Room.TOWN_Z1 - Room.TOWN_Z0 + 14);
            } else {
                x = 2 + dice.nextInt(Room.W - 4);
                z = 2 + dice.nextInt(Room.L - 4);
                // near something that stands there, for the most part
                boolean near = false;
                for (int a = -3; a <= 3; a++) {
                    near |= x + a > 0 && x + a < Room.W && !Field.free(opened, x + a, z) || z + a > 0 && z + a < Room.L && !Field.free(opened, x, z + a);
                }
                if (!near && dice.nextInt(4) > 0) {
                    continue;
                }
            }
            // (not where the little house stands, and not deep under the bed: there one does not go yet)
            if (Field.free(opened, x, z) && Math.max(Math.abs(x - Room.GLADE_X), Math.abs(z - Room.GLADE_Z)) > 6 && !(x < Room.BED_X1 - 7 && z > Room.BED_Z0 + 7) && x < Room.W - 3) {
                return new int[]{x, z};
            }
        }
        return new int[]{Room.GLADE_X + 13, Room.GLADE_Z};
    }

    private void later(ItemStack what, double x, double y, double z, float yaw) {
        this.todo.add(new Object[]{what, this.run.at(x, y, z), yaw});
    }

    void tick() {
        // a few at a time: nobody sees the whole room at once
        for (int i = 0; i < 6 && !this.todo.isEmpty(); i++) {
            Object[] t = this.todo.poll();
            Vec3d at = (Vec3d)t[1];
            FoundEntity e = new FoundEntity(BedEntities.FOUND, this.run.world());
            e.refreshPositionAndAngles(at.x, at.y + 0.02, at.z, (Float)t[2], 0.0F);
            e.lie((ItemStack)t[0], false, this.run.count());
            this.run.world().spawnEntity(e);
        }
    }
}
