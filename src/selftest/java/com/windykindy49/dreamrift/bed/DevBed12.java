package com.windykindy49.dreamrift.bed;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.bed.block.StarLamp;
import com.windykindy49.dreamrift.bed.block.Switches;
import com.windykindy49.dreamrift.bed.entity.BogeyEntity;
import com.windykindy49.dreamrift.bed.entity.BundleEntity;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.night.Bogeyman;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Below;
import com.windykindy49.dreamrift.bed.room.Opened;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.core.Companions;
import com.windykindy49.dreamrift.entity.CompanionEntity;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** b12: the seventh night. He who is as large as the child is afraid: four lights, a drawing on his face, and somebody who makes one at him; what becomes of him; and what one brings from there. */
final class DevBed12 {
    private static BogeyEntity him;
    private static float fear;
    private static Vec3d was;
    private static long late;
    private static int n;
    private static List<ZombieEntity> foes = List.of();

    private DevBed12() {
    }

    private static Bogeyman man() {
        return run().bogeyman;
    }

    private static BlockPos knob(int lamp) {
        int[] s = Bogeyman.switches()[lamp];
        return at(s[0], s[1], s[2]);
    }

    private static Direction looks(int lamp) {
        return state(Bogeyman.switches()[lamp][0], Bogeyman.switches()[lamp][1], Bogeyman.switches()[lamp][2]).get(com.windykindy49.dreamrift.bed.block.Mats.FACING);
    }

    /** One goes to a switch and touches it. */
    private static boolean touches(int lamp) {
        BlockPos k = knob(lamp);
        Direction way = looks(lamp);
        Vec3d by = Vec3d.ofBottomCenter(k.offset(way, 2)).add(0.0, -1.0, 0.0);
        stand(p, rooms(), by.x, by.y, by.z, way.getOpposite().asRotation(), 0.0F);
        p.getInventory().setStack(p.getInventory().selectedSlot, ItemStack.EMPTY);
        return click(k, way).isAccepted();
    }

    private static ItemStack torch() {
        ItemStack t = Toys.fresh(BedItems.TORCH);
        t.getOrCreateNbt().putBoolean("on", true);
        return t;
    }

    static void script() {
        after(2, () -> {
            up();
            // two things of one's own that are no more: a sword that burns, a stone the void has
            d().memory.remove("bed_lost");
            d().memory.remove("bogey");
            d().memory.remove("companion");
            d().awakened = true;
            ServerWorld w = DevBedDoor.overworld();
            ItemStack sword = new ItemStack(Items.IRON_SWORD);
            sword.addEnchantment(net.minecraft.enchantment.Enchantments.SHARPNESS, 2);
            ItemEntity a = p.dropItem(sword, true, false), b = p.dropItem(new ItemStack(Items.COBBLESTONE, 5), false, true);
            a.damage(w.getDamageSources().lava(), 20.0F);
            b.refreshPositionAndAngles(b.getX(), w.getBottomY() - 80.0, b.getZ(), 0.0F, 0.0F);
            // a box with something in it, which spills that as it burns
            ItemStack box = new ItemStack(Items.SHULKER_BOX);
            net.minecraft.nbt.NbtCompound in = new net.minecraft.nbt.NbtCompound();
            net.minecraft.inventory.Inventories.writeNbt(in, net.minecraft.util.collection.DefaultedList.ofSize(27, new ItemStack(Items.DIAMOND, 3)));
            net.minecraft.item.BlockItem.setBlockEntityNbt(box, net.minecraft.block.entity.BlockEntityType.SHULKER_BOX, in);
            p.dropItem(box, true, false).damage(w.getDamageSources().cactus(), 20.0F);
            // and one which was woken in the deep
            com.windykindy49.dreamrift.deep.wakeful.Things.of(p).waits.clear();
            p.dropItem(com.windykindy49.dreamrift.deep.wakeful.DevDeep8.show(p, Items.IRON_AXE, 1, "-", java.util.List.of()), true, false).damage(w.getDamageSources().lava(), 20.0F);
        });
        after(5, () -> {
            check("bed: what burns and what falls out of the world is remembered, if one was awake", Lost.count(d()) == 3);
            net.minecraft.nbt.NbtList kept = d().memory.getList("bed_lost", net.minecraft.nbt.NbtElement.COMPOUND_TYPE);
            check("bed: of a box that burns the box is lost, and not once more what it has spilt", kept.stream().map(e -> ItemStack.fromNbt((net.minecraft.nbt.NbtCompound)e)).filter(e -> e.isOf(Items.SHULKER_BOX) && !e.hasNbt()).count() == 1
                && DevBedDoor.overworld().getEntitiesByClass(ItemEntity.class, p.getBoundingBox().expand(24.0), e -> e.getStack().isOf(Items.DIAMOND)).stream().mapToInt(e -> e.getStack().getCount()).sum() == 81);
            DevBedDoor.overworld().getEntitiesByClass(ItemEntity.class, p.getBoundingBox().expand(24.0), e -> e.getStack().isOf(Items.DIAMOND)).forEach(net.minecraft.entity.Entity::discard);
            kept.removeIf(e -> ItemStack.fromNbt((net.minecraft.nbt.NbtCompound)e).isOf(Items.SHULKER_BOX));
            com.windykindy49.dreamrift.deep.wakeful.Things woken = com.windykindy49.dreamrift.deep.wakeful.Things.of(p);
            check("bed: a thing woken in the deep that burns waits there, and is not under the bed as well", woken.waits.size() == 1 && woken.waits.get(0).isOf(Items.IRON_AXE));
            woken.waits.clear();
            woken.all.clear();
            woken.save();
        });
        into(7);
        after(100, () -> {
            check("bed: in the seventh night there is a way in under the bed", run().night() == 7 && (run().opened() & Opened.WAYS) == (Opened.HOUSE | Opened.WARDROBE | Opened.WOOD | Opened.CHAIR | Opened.BELOW));
            Set<BlockPos> ways = DevBed10.reach(at((int)Room.ENTRY[0], 0, (int)Room.ENTRY[2]));
            int there = 0, lost = 0, hands = 0;
            for (int[] h : Below.HIDES) {
                there += DevBed10.comes(ways, h[0], 0, h[1], 2) ? 1 : 0;
            }
            for (int[] h : Below.LOST) {
                lost += DevBed10.comes(ways, h[0], 0, h[1], 2) ? 1 : 0;
            }
            check("bed: one gets to every place there where somebody may hide, or something lie", there == Below.HIDES.length && lost == Below.LOST.length);
            boolean all = true;
            for (int i = 0; i < Bogeyman.LAMPS; i++) {
                all &= rooms().getBlockState(knob(i)).isOf(Switches.SWITCH) && rooms().getBlockState(knob(i)).get(Properties.LIT) && man().on(i);
            }
            check("bed: there are four lights, each with a switch of its own, and in the evening all of them burn", all);
            // a switch is as large as what a hand has to find in the dark; whichever cell of it one touches, it is that switch
            int cells = 0;
            boolean each = true;
            put(p, 100.5, 0.0, 100.5, 0.0F, 0.0F);
            for (int i = 0; i < Bogeyman.LAMPS; i++) {
                for (BlockPos q : Switches.whole(knob(i), looks(i), rooms().getBlockState(knob(i)).get(Switches.KIND), true).keySet()) {
                    BlockState is = rooms().getBlockState(q);
                    cells++;
                    for (int twice = 0; twice < 2 && each; twice++) {
                        boolean on = man().on(i);
                        each = is.isOf(Switches.SWITCH) && is.onUse(rooms(), p, Hand.MAIN_HAND, new net.minecraft.util.hit.BlockHitResult(q.toCenterPos(), looks(i), q, false)).isAccepted() && man().on(i) != on
                            && rooms().getBlockState(knob(i)).get(Properties.LIT) != on;
                    }
                }
            }
            note("the switches stand in " + cells + " cells");
            check("bed: a switch is larger than a block, and every cell of it switches", each && cells == 9 + 6 + 2 + 3 && man().burning() == 4);
            // and a cord leads from each light to it
            int cord = 0, gaps = 0;
            int[][] runs = {{1, 4, 128, 1, 8, 128}, {1, 0, 248, 1, 63, 248}, {2, 0, 248, 52, 0, 248}, {52, 0, 229, 52, 0, 247}, {142, 41, 9, 142, 113, 9}};
            for (int[] r : runs) {
                for (BlockPos q : BlockPos.iterate(at(r[0], r[1], r[2]), at(r[3], r[4], r[5]))) {
                    cord += rooms().getBlockState(q).isOf(Switches.WIRE) ? 1 : 0;
                    gaps += rooms().getBlockState(q).isOf(Switches.WIRE) ? 0 : 1;
                }
            }
            note("cords: " + cord + " cells, " + gaps + " missing");
            check("bed: and a cord leads to it from the light that it is for", cord > 200 && gaps == 0);
            for (int i = 0; i < Bogeyman.LAMPS; i++) {
                Vec3d by = Rooms.local(Vec3d.ofBottomCenter(knob(i).offset(looks(i), 2)));
                // (from wherever one stands it has to be within the reach of an arm)
                Vec3d k = Vec3d.ofCenter(knob(i));
                boolean can = ways.stream().anyMatch(q -> q.toCenterPos().add(0.0, 1.1, 0.0).squaredDistanceTo(k) < 4.2 * 4.2);
                note("switch " + i + " in front of " + by + ": " + (can ? "one gets there" : "nobody gets there"));
                hands += can ? 1 : 0;
            }
            check("bed: one gets to every switch on one's own feet", hands == Bogeyman.LAMPS);
            // ---- what one has lost
            List<FoundEntity> found = about(FoundEntity.class, e -> e.stack().isOf(Items.IRON_SWORD));
            boolean under = found.size() == 1 && Rooms.local(found.get(0).getPos()).x < Room.BED_X1;
            if (under) {
                put(p, 44.0, 0.0, 200.0, 0.0F, 0.0F);
                p.getInventory().clear();
                touch(found.get(0));
            }
            check("bed: under it lies the best of what one has lost; it is one's own again, but only in the morning", under && Lost.count(d()) == 1 && count(Items.IRON_SWORD) == 0 && found.get(0).isRemoved());
            quiet();
            run().set(NightRun.Phase.DARK, 1, 40.0F);
            put(p, 134.5, 0.0, 30.5, 90.0F, 0.0F);
        });
        after(50, () -> {
            int on = 0;
            for (int i = 0; i < Bogeyman.LAMPS; i++) {
                on += man().on(i) ? 1 : 0;
            }
            check("bed: the door shuts, and a while later all four go out at once", on == 0 && man().him() == null);
        });
        after(80, () -> {
            him = man().him();
            check("bed: he is there, higher than the bed, and the child is much afraid", him != null && him.stage() == BogeyEntity.VAST && run().fear() >= Bogeyman.CUPBOARD && him.big() > 3.0F && knows("bed_bogey"));
            was = him.getPos();
        });
        after(220, () -> {
            double went = him.getPos().distanceTo(was);
            note("in 220 ticks he has gone " + went);
            check("bed: he goes to the bed, a step at a time", went > 14.0 && went < 90.0 && him.stage() == BogeyEntity.VAST);
            fear = run().fear();
            him.damage(p.getDamageSources().playerAttack(p), 10.0F);
            check("bed: to strike him only makes him larger", run().fear() > fear + 1.0F && him.getHealth() == him.getMaxHealth());
            fear = run().fear();
            boolean click = touches(Bogeyman.DESK);
            check("bed: a light that is lit takes some of the fear away at once", click && man().on(Bogeyman.DESK) && run().fear() < fear - 3.0F);
            touches(Bogeyman.FAIRY);
            touches(Bogeyman.WINDOW);
            touches(Bogeyman.MOON);
        });
        after(60, () -> {
            int lit = 0, dull = 0;
            for (int z = 150; z < 246; z++) {
                for (int y = 54; y <= 64; y++) {
                    if (state(1, y, z).isOf(Switches.FAIRY)) {
                        lit += state(1, y, z).get(Properties.LIT) ? 1 : 0;
                        dull += state(1, y, z).get(Properties.LIT) ? 0 : 1;
                    }
                }
            }
            check("bed: the coloured lights burn over the bed", lit > 80 && dull == 0);
            check("bed: with the four of them lit he is no higher than a cupboard", him.stage() == BogeyEntity.LARGE && run().fear() < Bogeyman.CUPBOARD);
        });
        after(60, () -> {
            check("bed: and is that large, and no larger", Math.abs(him.big() - BogeyEntity.SIZES[BogeyEntity.LARGE]) < 0.9F);
            n = man().burning();
            late = 0;
            put(p, 150.5, 0.0, 100.5, 90.0F, 0.0F);
            // (he goes to a light and claps it out; how long he takes depends on where he stands)
            long till = server().getTicks() + 700;
            DevBedDoor.hold(() -> man().burning() < n || server().getTicks() > till);
        });
        after(1, () -> {
            check("bed: he goes to one of them and claps it out", man().burning() == n - 1);
            run().set(NightRun.Phase.DARK, 600, 52.0F);
            him.shoneOn(p);
            check("bed: with a torch in his eyes he holds his hands before them", him.does() == BogeyEntity.SHRINKS);
            // ---- up his fur
            double r = BogeyEntity.WIDE + 0.1;
            Vec3d by = him.getPos().add(Vec3d.fromPolar(0.0F, him.bodyYaw).multiply(r)).add(0.0, 1.5, 0.0);
            stand(p, rooms(), by.x, by.y, by.z, him.bodyYaw + 180.0F, 0.0F);
            p.setOnGround(false);
            check("bed: by his fur one can climb", BogeyEntity.climbed(p) == him && p.isClimbing());
            double y = p.getY();
            for (int i = 0; i < 40; i++) {
                p.setOnGround(false);
                him.carries(p, new Vec3d(0.0, 0.0, 1.0), false);
            }
            double far = Math.hypot(p.getX() - him.getX(), p.getZ() - him.getZ());
            check("bed: whoever goes on goes up, and stays on the outside of him", p.getY() > y + 6.0 && far > BogeyEntity.WIDE * 0.7 && far < BogeyEntity.WIDE + 0.8);
            hold(new ItemStack(BedItems.CRAYONS[com.windykindy49.dreamrift.bed.draw.CrayonItem.Wax.values().length - 1]));
            fear = run().fear();
            him.interactAt(p, Vec3d.ZERO, Hand.MAIN_HAND);
            check("bed: from there one can draw on his face, and he has to laugh", him.drawn() == 1 && him.does() == BogeyEntity.LAUGHS && run().fear() < fear - 8.0F && held().getDamage() > 0);
            him.interactAt(p, Vec3d.ZERO, Hand.MAIN_HAND);
            check("bed: but not while he laughs", him.drawn() == 1);
            put(p, 150.5, 0.0, 100.5, 90.0F, 0.0F);
            him.interactAt(p, Vec3d.ZERO, Hand.MAIN_HAND);
            check("bed: nor from far below", him.drawn() == 1);
            run().set(NightRun.Phase.DARK, 700, Bogeyman.ANYBODY - 4.0F);
        });
        after(30, () -> {
            Vec3d l = Rooms.local(him.getPos());
            check("bed: when the child is hardly afraid he is no larger than anybody, and under the bed", him.stage() == BogeyEntity.SMALL && l.x < Room.BED_X1 && l.z > Room.BED_Z0 && l.y < 2.0 && him.getHeight() < 2.0F);
            was = him.getPos();
            stand(p, rooms(), was.x + 5.0, was.y, was.z, 90.0F, 0.0F);
        });
        after(70, () -> {
            note("he was at " + Rooms.local(was) + " and is at " + Rooms.local(him.getPos()));
            check("bed: he runs from whoever comes", him.getPos().distanceTo(was) > 4.0 && Rooms.local(him.getPos()).x < Room.BED_X1 + 1.0);
            fear = run().fear();
            him.timeUntilRegen = 0;
            him.damage(p.getDamageSources().playerAttack(p), 3.0F);
            check("bed: to strike him then is worse than ever", run().fear() > fear + 6.0F);
            run().set(NightRun.Phase.DARK, 800, 12.0F);
            n = 0;
        });
        for (int i = 0; i < 40; i++) {
            after(3, () -> {
                if (him.stage() == BogeyEntity.SMALL) {
                    Vec3d by = him.getPos().add(2.6, 0.0, 0.0);
                    p.teleport(rooms(), by.x, by.y, by.z, 90.0F, 0.0F);
                    turn(p, 90.0F, 0.0F);
                    hold(torch());
                    p.setSneaking(true);
                    n++;
                }
            });
        }
        after(2, () -> {
            p.setSneaking(false);
            note("he held out " + n * 3 + " ticks");
            check("bed: he cannot help laughing at one who has a torch under the chin", him.stage() == BogeyEntity.LUMP && n > 8 && n < 40 && deed(p, "bogey_laughed") && knows("bed_bogey_after"));
            check("bed: then nobody is afraid of him, and every light burns", run().fear() < 1.0F && man().burning() == Bogeyman.LAMPS);
            // ---- what becomes of him
            touch(him);
            man().chosen(p, Bogeyman.COMES_ALONG);
            check("bed: he goes with whoever takes him along", him.isRemoved() && man().known() == Bogeyman.WITH && Companions.kind(d()) == CompanionEntity.BOGEY && Companions.collared(d()));
            check("bed: and with that the night is over", run().phase() == NightRun.Phase.DAWN);
        });
        after(NightRun.DAWN + 30, () -> {
            check("bed: the seventh night watched through has its badge", Bed.story(d()) == 7 && !inRoom(p));
            List<BundleEntity> parcels = near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 12.0);
            check("bed: its gift is the night light, and with it lies what one had lost", parcels.stream().anyMatch(b -> b.in().stream().anyMatch(s -> s.isOf(BedItems.STAR_LAMP)) && b.in().stream().anyMatch(s -> s.isOf(BedItems.BADGES[6]))
                && b.in().stream().anyMatch(s -> s.isOf(Items.IRON_SWORD) && s.hasEnchantments())));
            parcels.forEach(net.minecraft.entity.Entity::discard);
            // ---- awake, by night, on a level place of its own: what counts is what they do, and not what stands about where one has slept
            DevBedDoor.overworld().setTimeOfDay(18000L);
            d().memory.remove("bogey_grew");
            level(true);
            LIVE.add(p);
        });
        after(20, () -> {
            CompanionEntity with = Companions.with(p);
            check("bed: he is with one awake too, and wears no collar for it", with != null && with.getKind() == CompanionEntity.BOGEY && !with.isSpark() && with.getLarge() == 0.0F);
            ServerWorld w = DevBedDoor.overworld();
            java.util.ArrayList<ZombieEntity> all = new java.util.ArrayList<>();
            for (int i = 0; i < 4; i++) {
                ZombieEntity z = new ZombieEntity(w);
                z.refreshPositionAndAngles(p.getX() + 5.0 + i * 0.6, p.getY(), p.getZ() + i * 3.0 - 6.0, 90.0F, 0.0F);
                z.setPersistent();
                w.spawnEntity(z);
                z.setTarget(p);
                all.add(z);
            }
            // (one of them has a wall behind it and on both sides: there is no straight way off for it)
            BlockPos nook = BlockPos.ofFloored(all.get(0).getPos());
            for (BlockPos q : BlockPos.iterate(nook.add(-1, 0, -1), nook.add(1, 2, 1))) {
                if (q.getZ() != nook.getZ() || q.getX() > nook.getX()) {
                    w.setBlockState(q, Blocks.STONE.getDefaultState());
                }
            }
            foes = all;
        });
        after(24, () -> {
            CompanionEntity with = Companions.with(p);
            check("bed: when too many are after one he is as large as he ever was", with != null && with.getLarge() > 2.0F && !Bogle.can(p, d()));
        });
        after(90, () -> {
            double far = foes.stream().mapToDouble(z -> z.distanceTo(p)).min().orElse(0.0);
            note("the nearest of them is " + far + " away");
            check("bed: and they run", far > 9.0 && foes.stream().allMatch(z -> z.getTarget() == null));
            check("bed: but not for long, and once a night", Companions.with(p) != null && Companions.with(p).getLarge() == 0.0F && !Bogle.can(p, d()));
            foes.forEach(net.minecraft.entity.Entity::discard);
            LIVE.clear();
            // ---- the night light
            ServerWorld w = DevBedDoor.overworld();
            BlockPos on = BlockPos.ofFloored(p.getX() + 4.0, p.getY(), p.getZ()), by = on.add(9, 0, 3), out = on.add(StarLamp.KEEPS + 6, 0, 0);
            int without = 0, within = 0, beyond = 0, dark = 0;
            for (int i = 0; i < 60; i++) {
                without += HostileEntity.canSpawnInDark(EntityType.ZOMBIE, w, SpawnReason.NATURAL, by, w.random) ? 1 : 0;
            }
            net.minecraft.block.BlockState before = w.getBlockState(on);
            w.setBlockState(on, StarLamp.LAMP.getDefaultState());
            for (int i = 0; i < 60; i++) {
                within += HostileEntity.canSpawnInDark(EntityType.ZOMBIE, w, SpawnReason.NATURAL, by, w.random) ? 1 : 0;
                beyond += HostileEntity.canSpawnInDark(EntityType.ZOMBIE, w, SpawnReason.NATURAL, out, w.random) ? 1 : 0;
            }
            boolean off = click(p, on, Direction.UP).isAccepted() && !w.getBlockState(on).get(Properties.LIT);
            for (int i = 0; i < 60; i++) {
                dark += HostileEntity.canSpawnInDark(EntityType.ZOMBIE, w, SpawnReason.NATURAL, by, w.random) ? 1 : 0;
            }
            note("of 60: without the light " + without + ", under it " + within + ", beyond it " + beyond + ", when it is put out " + dark);
            check("bed: under the stars of the night light no monster comes out of the dark", without > 0 && within == 0 && off && dark > 0);
            w.setBlockState(on, before);
            // ---- what the badges do
            p.clearStatusEffects();
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 200, 0));
            int half = p.getStatusEffect(StatusEffects.DARKNESS).getDuration();
            d().memory.putInt("bed_story", 4);
            p.removeStatusEffect(StatusEffects.DARKNESS);
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 200, 0));
            int whole = p.getStatusEffect(StatusEffects.DARKNESS).getDuration();
            p.clearStatusEffects();
            check("bed: whoever has watched five nights is in the dark for half as long", half == 100 && whole == 200 && Badges.noticed(p) < 1.0 && !Badges.bold(p));
            d().memory.putInt("bed_story", 7);
            check("bed: and whoever has watched six is not slow with fright", Badges.bold(p));
            level(false);
        });
        // ---- he can be left there after all
        into(8);
        after(100, () -> {
            check("bed: in a later night nobody comes", man().known() == Bogeyman.WITH && !man().his() && man().him() == null);
            boolean asks = Bogeyman.asked(p);
            man().chosen(p, Bogeyman.STAYS);
            check("bed: in one's own room one can think again, and he stays under the bed", asks && man().known() == Bogeyman.GUARDS && Companions.kind(d()) == -1 && man().him() != null && man().him().stage() == BogeyEntity.LUMP && Bogeyman.guards(d()));
            run().set(NightRun.Phase.DARK, 1, 5.0F);
        });
        after(200, () -> {
            check("bed: the night is a night like others then", run().phase() == NightRun.Phase.DARK && man().him() != null && man().him().stage() == BogeyEntity.LUMP && man().burning() == Bogeyman.LAMPS);
            up();
            d().memory.remove("bogey");
        });
        // ---- on a machine that has much else to do one may be under the bed before all of the night has been laid open
        after(120, () -> {
            up();
            d().counters.put("bed_nights", 6);
            d().memory.putInt("bed_story", 6);
            sleep(p);
            int plot = d().home();
            BedState.of(server()).room(plot).putInt("opened", 0);
            for (int[] k : Bogeyman.switches()) {
                rooms().setBlockState(Rooms.pos(plot, k[0], k[1], k[2]), Blocks.AIR.getDefaultState());
            }
            for (BlockPos q : BlockPos.iterate(Rooms.pos(plot, 36, 0, 206), Rooms.pos(plot, 40, 4, 214))) {
                rooms().setBlockState(q, Blocks.AIR.getDefaultState(), net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
            }
            Rooms.enter(p, plot);
        });
        after(2, () -> {
            boolean all = inRoom(p) && run().night() == 7 && (run().opened() & Opened.WAYS) == (Opened.HOUSE | Opened.WARDROBE | Opened.WOOD | Opened.CHAIR | Opened.BELOW);
            for (int i = 0; i < Bogeyman.LAMPS && all; i++) {
                all = rooms().getBlockState(knob(i)).isOf(Switches.SWITCH) && man().on(i);
            }
            int there = 0;
            for (BlockPos q : BlockPos.iterate(at(36, 0, 206), at(40, 4, 214))) {
                there += rooms().getBlockState(q).isAir() ? 0 : 1;
            }
            note("of a brick under the bed " + there + " blocks");
            check("bed: whoever is in before all of the night has been laid open finds it open", all && there >= 32);
            up();
        });
    }

    /** Where the level place is, and where one stood before. */
    private static BlockPos floor;
    private static Vec3d slept;

    /** A floor of stone under the open sky, high over whatever land there is, and the player on it; or it is taken away again, and they are where they were. */
    private static void level(boolean there) {
        ServerWorld w = DevBedDoor.overworld();
        if (there) {
            slept = p.getPos();
            floor = new BlockPos(p.getBlockX(), 220, p.getBlockZ());
        }
        for (BlockPos q : BlockPos.iterate(floor.add(-10, -1, -24), floor.add(44, -1, 24))) {
            w.setBlockState(q, (there ? Blocks.STONE : Blocks.AIR).getDefaultState());
        }
        if (there) {
            stand(p, w, floor.getX() + 0.5, floor.getY(), floor.getZ() + 0.5, -90.0F, 0.0F);
        } else {
            stand(p, w, slept.x, slept.y, slept.z, 0.0F, 0.0F);
        }
    }

    private static net.minecraft.server.MinecraftServer server() {
        return p.getServer();
    }
}
