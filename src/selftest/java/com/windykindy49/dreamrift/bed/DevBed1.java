package com.windykindy49.dreamrift.bed;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.entity.BundleEntity;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.entity.UnderlightEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** b1: that nothing of the chapter begins of itself; the way in and out, the two sets of pockets, the shoe box and the parcel; that everything has a name, a face and a voice. */
final class DevBed1 {
    private static String dreamPockets;
    private static int laterTicks;
    private static ServerPlayerEntity stranger;

    private DevBed1() {
    }

    static JsonObject json(String path) {
        try (InputStreamReader in = new InputStreamReader(DevBed1.class.getResourceAsStream(path), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(in).getAsJsonObject();
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean is(String path) {
        return DevBed1.class.getResource(path) != null;
    }

    private static List<Identifier> mine(net.minecraft.registry.Registry<?> r) {
        return r.getIds().stream().filter(i -> i.getNamespace().equals("dreamrift") && i.getPath().startsWith("bed_")).sorted().toList();
    }

    private static void faces() {
        JsonObject en = json("/assets/dreamrift/lang/en_us.json"), ru = json("/assets/dreamrift/lang/ru_ru.json"), sounds = json("/assets/dreamrift/sounds.json");
        List<String> bare = new ArrayList<>();
        for (Identifier i : mine(Registries.ITEM)) {
            String key = Registries.ITEM.get(i).getTranslationKey();
            if (!en.has(key) || !ru.has(key)) {
                bare.add("name " + i.getPath());
            }
            JsonObject model = json("/assets/dreamrift/models/item/" + i.getPath() + ".json");
            if (model == null) {
                bare.add("picture " + i.getPath());
            } else if (model.has("overrides")) {
                // a thing with more than one picture: each has its number, no two the same, and none above one, for the game cuts them off there
                java.util.Set<String> seen = new java.util.HashSet<>();
                model.getAsJsonArray("overrides").forEach(e -> {
                    JsonObject when = e.getAsJsonObject().getAsJsonObject("predicate");
                    String other = e.getAsJsonObject().get("model").getAsString();
                    boolean near = when.entrySet().stream().allMatch(v -> v.getValue().getAsDouble() >= 0.0 && v.getValue().getAsDouble() <= 1.0);
                    if (!near || !seen.add(when.toString()) || !is("/assets/dreamrift/models/" + other.substring(other.indexOf(':') + 1) + ".json")) {
                        bare.add("another picture " + i.getPath() + " " + when + " " + other);
                    }
                });
            }
        }
        for (Identifier i : mine(Registries.BLOCK)) {
            String key = Registries.BLOCK.get(i).getTranslationKey();
            if (!en.has(key) || !ru.has(key)) {
                bare.add("name of a block " + i.getPath());
            }
            if (!is("/assets/dreamrift/blockstates/" + i.getPath() + ".json")) {
                bare.add("state " + i.getPath());
            }
        }
        for (Identifier i : mine(Registries.ENTITY_TYPE)) {
            String key = Registries.ENTITY_TYPE.get(i).getTranslationKey();
            if (!en.has(key) || !ru.has(key)) {
                bare.add("name of a creature " + i.getPath());
            }
        }
        int heard = 0;
        for (Identifier i : Registries.SOUND_EVENT.getIds()) {
            if (!i.getNamespace().equals("dreamrift") || !i.getPath().startsWith("bed.") && !i.getPath().startsWith("block.bed_")) {
                continue;
            }
            heard++;
            if (!sounds.has(i.getPath())) {
                bare.add("sound " + i.getPath());
                continue;
            }
            JsonObject s = sounds.getAsJsonObject(i.getPath());
            String sub = s.has("subtitle") ? s.get("subtitle").getAsString() : "";
            // (nothing is written under what never ceases, nor under a landing; and what every block says is written by the game)
            boolean mute = i.getPath().startsWith("bed.air_") || i.getPath().startsWith("bed.music_") || i.getPath().endsWith(".fall");
            if (mute ? !sub.isEmpty() : !sub.startsWith("subtitles.block.generic.") && (!en.has(sub) || !ru.has(sub))) {
                bare.add("subtitle " + i.getPath());
            }
            s.getAsJsonArray("sounds").forEach(e -> {
                String f = e.isJsonObject() ? e.getAsJsonObject().get("name").getAsString() : e.getAsString();
                if (!is("/assets/dreamrift/sounds/" + f.substring(f.indexOf(':') + 1) + ".ogg")) {
                    bare.add("file " + f);
                }
            });
        }
        note("items " + mine(Registries.ITEM).size() + " blocks " + mine(Registries.BLOCK).size() + " creatures " + mine(Registries.ENTITY_TYPE).size() + " sounds " + heard);
        if (!bare.isEmpty()) {
            note("without: " + bare);
        }
        check("bed: every item, block, creature and sound of the chapter has its name in both languages, its picture, its file", bare.isEmpty() && heard > 120);
        // the bytes with which creatures tell what they do: none that the game takes for something else (it asks a sniffer of 63, a guardian of 21)
        java.util.Set<Byte> theirs = new java.util.HashSet<>(), ours = new java.util.HashSet<>();
        try {
            for (java.lang.reflect.Field f : net.minecraft.entity.EntityStatuses.class.getFields()) {
                theirs.add(f.getByte(null));
            }
            for (java.lang.reflect.Field f : com.windykindy49.dreamrift.bed.entity.Signs.class.getFields()) {
                ours.add(f.getByte(null));
            }
        } catch (IllegalAccessException e) {
            note("signs: " + e);
        }
        check("bed: the four signs of its creatures are none of the game's own " + theirs.size(), ours.size() == 4 && theirs.size() > 40 && java.util.Collections.disjoint(ours, theirs));
        List<String> odd = new ArrayList<>();
        for (Identifier i : mine(Registries.BLOCK)) {
            for (BlockState s : Registries.BLOCK.get(i).getStateManager().getStates()) {
                if (s.getLuminance() < 0 || s.getLuminance() > 15) {
                    odd.add(s.toString());
                }
            }
        }
        check("bed: no block of the chapter shines more than light can", odd.isEmpty());
    }

    static void script() {
        // ---- nothing begins of itself
        after(3, () -> {
            faces();
            Dreamer d = d();
            d.counters.put("nightmares_solved", 0);
            d.counters.put("bed_nights", 0);
            d.memory.getKeys().stream().filter(k -> k.startsWith("bed_")).toList().forEach(d.memory::remove);
            check("bed: before a nightmare has been answered nothing of the chapter is known, and none of its deeds are done", Sonnik.ENTRIES.stream().filter(e -> e.startsWith("bed_")).noneMatch(DevBedTest::knows)
                && !deed(p, "root") && Sonnik.ENTRIES.stream().filter(e -> e.startsWith("bed_")).count() == 33);
            DevBedDoor.night();
            DevBedDoor.lieDown();
        });
        after(90, () -> {
            check("bed: asleep in one's own dream", SleepManager.isDreaming(p) && DreamWorld.isDreamWorld(p.getWorld()));
            awake(DreamWorld.origin(d().home()));
        });
        after(60, () -> {
            BlockPos o = DreamWorld.origin(d().home());
            check("bed: to one who has answered no nightmare there is no light under the bed, and no way in", near(dreams(), UnderlightEntity.class, Vec3d.ofCenter(o), 6.0).isEmpty()
                && !Rooms.crawl(p, d().home()) && Rooms.runs().isEmpty());
            d().bump("nightmares_solved", 1);
        });
        after(45, () -> {
            BlockPos o = DreamWorld.origin(d().home());
            List<UnderlightEntity> lights = near(dreams(), UnderlightEntity.class, Vec3d.ofCenter(o), 6.0);
            check("bed: once a nightmare has been answered there is light under the bed of the dream, one light and no more", lights.size() == 1);
            // one stands by it, and walks about on the bed: nothing happens of itself
            p.teleport(dreams(), o.getX() + 0.5, o.getY() + 0.6, o.getZ() + 0.5, 0.0F, 0.0F);
            laterTicks = server.getTicks();
        });
        after(400, () -> {
            BlockPos o = DreamWorld.origin(d().home());
            check("bed: however long one stays by it, one is in the room only when one creeps in oneself", DreamWorld.isDreamWorld(p.getWorld()) && Rooms.runs().isEmpty() && !knows("bed_room") && !deed(p, "root")
                && near(dreams(), UnderlightEntity.class, Vec3d.ofCenter(o), 6.0).size() == 1);
            // ---- in
            p.getInventory().setStack(0, new ItemStack(Items.IRON_SWORD));
            p.getInventory().setStack(20, new ItemStack(Items.BREAD, 7));
            p.getInventory().armor.set(3, new ItemStack(Items.IRON_HELMET));
            p.getInventory().offHand.set(0, new ItemStack(Items.SHIELD));
            dreamPockets = p.getInventory().writeNbt(new net.minecraft.nbt.NbtList()).toString();
            check("bed: one can creep in now", Rooms.crawl(p, d().home()));
            check("bed: and not twice at once", !Rooms.crawl(p, d().home()));
        });
        after(230, () -> {
            NightRun run = run();
            check("bed: and one is in the room, by the foot of the great bed, with empty pockets", inRoom(p) && run != null && Rooms.local(p.getPos()).distanceTo(new Vec3d(Room.ENTRY[0], Room.ENTRY[1], Room.ENTRY[2])) < 2.0
                && p.getInventory().isEmpty());
            if (run == null) {
                return;
            }
            check("bed: it is evening, the first night, and the page of the book and the deed are there", run.phase() == NightRun.Phase.EVENING && run.night() == 1 && knows("bed_light") && knows("bed_room")
                && deed(p, "root"));
            check("bed: the ground is under one's feet", !rooms().getBlockState(p.getBlockPos().down()).getCollisionShape(rooms(), p.getBlockPos().down()).isEmpty());
            check("bed: there is something to be found", about(FoundEntity.class).size() >= 20);
            // the room is somebody's: nothing of it is broken
            BlockPos floor = at(60, -1, 40);
            p.interactionManager.tryBreakBlock(floor);
            check("bed: nothing of the room can be broken", rooms().getBlockState(floor).isOf(BedBlocks.BOARDS));
            // a thing is taken up
            FoundEntity lies = about(FoundEntity.class).stream().filter(f -> f.stack().isOf(BedItems.BUTTON)).findFirst().orElse(null);
            boolean took = lies != null;
            if (lies != null) {
                put(Rooms.local(lies.getPos()).x, Rooms.local(lies.getPos()).y, Rooms.local(lies.getPos()).z);
                int many = lies.stack().getCount();
                touch(lies);
                took = lies.isRemoved() && count(BedItems.BUTTON) == many && d().count("bed_found") >= many;
            }
            check("bed: what lies about is taken up with a touch, and opens its page", took && knows("bed_finds"));
            p.getInventory().setStack(5, new ItemStack(BedItems.COG, 4));
            laterTicks = run.ticks();
            // ---- out by the crack
            BlockPos crack = null;
            for (int z = Room.CRACK_Z - 1; z <= Room.CRACK_Z + Room.CRACK_WIDE + 1 && crack == null; z++) {
                for (int x = -3; x <= 1 && crack == null; x++) {
                    if (state(x, 0, z).isOf(BedBlocks.CRACK)) {
                        crack = at(x, 0, z);
                    }
                }
            }
            check("bed: there is a crack in the skirting board, and one can stand before it", crack != null && state(1, 0, Room.CRACK_Z + 1).isAir());
            if (crack != null) {
                rooms().getBlockState(crack).onEntityCollision(rooms(), crack, p);
            }
        });
        after(3, () -> {
            check("bed: whoever goes into the crack is by the bed of their dream again, with what they had in their pockets there, to the last crumb", DreamWorld.isDreamWorld(p.getWorld()) && !Pockets.aside(d())
                && p.getInventory().writeNbt(new net.minecraft.nbt.NbtList()).toString().equals(dreamPockets));
        });
        after(60, () -> {
            check("bed: with nobody in it the night of the room stands still, and is put away", Rooms.runs().isEmpty());
            Rooms.crawl(p, d().home());
        });
        after(60, () -> {
            NightRun run = run();
            check("bed: in the same sleep one comes back into the same evening, where it was left, and has in one's pockets what one had in the room", inRoom(p) && run != null && run.ticks() >= laterTicks
                && run.ticks() < laterTicks + 130 && count(BedItems.COG) == 4 && count(BedItems.BUTTON) >= 1 && p.getInventory().armor.get(3).isEmpty());
            // ---- the shoe box
            ItemStack[] three = {new ItemStack(BedItems.SPRING, 2), new ItemStack(BedItems.MARBLE, 9), new ItemStack(BedItems.COIN)};
            boolean laid = true;
            for (int i = 0; i < 3; i++) {
                BlockPos nest = Gifts.nest(run, i);
                laid &= rooms().getBlockEntity(nest) instanceof BedThings.HolderEntity;
                put(Rooms.local(nest).getX() + 0.5, Rooms.local(nest).getY() + 1.0, Rooms.local(nest).getZ() + 0.5);
                hold(three[i].copy());
                click(nest, Direction.UP);
                laid &= rooms().getBlockEntity(nest) instanceof BedThings.HolderEntity h && ItemStack.areEqual(h.stack, three[i]) && held().isEmpty();
            }
            check("bed: in the shoe box there are three hollows, and each takes one thing, a whole handful of it", laid);
            // one is taken out again and another laid there instead: three are three
            BlockPos first = Gifts.nest(run, 0);
            click(first, Direction.UP);
            boolean back = count(BedItems.SPRING) == 2;
            hold(new ItemStack(BedItems.CLIP, 3));
            click(first, Direction.UP);
            check("bed: and gives it back", back && rooms().getBlockEntity(first) instanceof BedThings.HolderEntity h && h.stack.isOf(BedItems.CLIP));
            // ---- woken in the middle of it
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(5, () -> {
            check("bed: whoever is woken in the room wakes in their own bed, with what they had awake", !SleepManager.isAsleep(p) && p.getWorld() == DevBedDoor.overworld() && !Pockets.aside(d())
                && count(BedItems.COG) == 0 && count(Items.IRON_SWORD) == 0);
            List<BundleEntity> parcels = near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 6.0);
            boolean right = parcels.size() == 1 && parcels.get(0).parcel() && parcels.get(0).in().size() == 3 && parcels.get(0).in().stream().anyMatch(s -> s.isOf(BedItems.CLIP) && s.getCount() == 3)
                && parcels.get(0).in().stream().anyMatch(s -> s.isOf(BedItems.MARBLE) && s.getCount() == 9) && parcels.get(0).in().stream().anyMatch(s -> s.isOf(BedItems.COIN));
            check("bed: and under the bed lies a parcel, with what was laid in the shoe box and nothing else", right);
            if (!parcels.isEmpty()) {
                stranger = DevBedDoor.fake(server, "Burglar");
                stranger.teleport(DevBedDoor.overworld(), p.getX(), p.getY(), p.getZ(), 0.0F, 0.0F);
                stranger.interact(parcels.get(0), net.minecraft.util.Hand.MAIN_HAND);
                boolean kept = !parcels.get(0).isRemoved() && stranger.getInventory().isEmpty();
                server.getPlayerManager().remove(stranger);
                touch(parcels.get(0));
                check("bed: the parcel is nobody else's; opened, it gives everything", kept && parcels.get(0).isRemoved() && count(BedItems.MARBLE) == 9 && count(BedItems.CLIP) == 3 && count(BedItems.COIN) == 1);
            }
            p.getInventory().clear();
            // ---- the next sleep
            sleep(p);
            Rooms.crawl(p, d().home());
        });
        after(230, () -> {
            NightRun run = run();
            note("the next sleep: in the room " + inRoom(p) + (run == null ? "" : ", ticks " + run.ticks() + ", night " + run.night() + ", nights begun " + run.count()) + ", cogs " + count(BedItems.COG));
            check("bed: the next sleep has a new evening, and what one had in the pockets of the room is still in them", inRoom(p) && run != null && run.ticks() < 240 && run.night() == 1 && count(BedItems.COG) == 4
                && run.count() == 2);
            if (run == null) {
                return;
            }
            check("bed: nor is anything left in the shoe box of what has been carried off", rooms().getBlockEntity(Gifts.nest(run, 1)) instanceof BedThings.HolderEntity h && h.stack.isEmpty());
            // ---- one leaves the game
            BlockPos nest = Gifts.nest(run, 2);
            hold(new ItemStack(BedItems.BEAD, 12));
            click(nest, Direction.UP);
            p.getInventory().setStack(6, new ItemStack(BedItems.COTTON, 5));
            SleepManager.wake(p, SleepManager.Wake.LEFT, 0.0F, null);
        });
        after(3, () -> {
            check("bed: one who leaves the game wakes, and nothing is lost: what was laid in the box is under the bed, what was in the pockets stays in the pockets of the room", !SleepManager.isAsleep(p)
                && count(BedItems.COTTON) == 0 && near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 6.0).stream().anyMatch(b -> b.in().stream().anyMatch(s -> s.isOf(BedItems.BEAD) && s.getCount() == 12))
                && d().memory.getCompound("bed_pockets").toString().contains("bed_cotton"));
            near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 6.0).forEach(net.minecraft.entity.Entity::discard);
            // ---- the keeper of the server shuts the chapter
            sleep(p);
            Bed.OPEN = 0;
        });
        after(45, () -> {
            check("bed: when the keeper of the server has shut the chapter there is no light and no way in", near(dreams(), UnderlightEntity.class, Vec3d.ofCenter(DreamWorld.origin(d().home())), 6.0).isEmpty()
                && !Rooms.crawl(p, d().home()));
            Bed.OPEN = 1;
            // ---- and in a nightmare there is none either
            d().nightmare = "pursuit";
        });
        after(45, () -> {
            check("bed: in a dream that a nightmare holds there is none either", !Rooms.crawl(p, d().home()));
            d().nightmare = "";
            Rooms.crawl(p, d().home());
        });
        after(230, () -> {
            // ---- the server goes down with somebody in the room
            NightRun run = run();
            check("bed: in the room once more", inRoom(p) && run != null);
            if (run != null) {
                hold(new ItemStack(BedItems.RUBBER, 6));
                click(Gifts.nest(run, 0), Direction.UP);
            }
            Rooms.stop();
            boolean still = about(com.windykindy49.dreamrift.bed.entity.Foe.class).isEmpty() && Rooms.runs().isEmpty();
            SleepManager.wake(p, SleepManager.Wake.LEFT, 0.0F, null);
            check("bed: when the server goes down nothing gets lost: nobody of the night is left in the room, and what lay in the shoe box is under the bed", still
                && near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 6.0).stream().anyMatch(b -> b.in().stream().anyMatch(s -> s.isOf(BedItems.RUBBER) && s.getCount() == 6)));
            near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 6.0).forEach(net.minecraft.entity.Entity::discard);
        });
    }
}
