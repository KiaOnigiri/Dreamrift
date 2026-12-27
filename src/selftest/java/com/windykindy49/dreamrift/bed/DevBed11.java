package com.windykindy49.dreamrift.bed;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.bed.entity.BundleEntity;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.entity.HandEntity;
import com.windykindy49.dreamrift.bed.entity.SitterEntity;
import com.windykindy49.dreamrift.bed.entity.SitterEntity.Wear;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Small;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Opened;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.bed.room.Sheet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** b11: the sixth night. The one on the chair is taken apart by light, and gets up in the dark with what is left; the hand under the edge of the bed; and what it is to be small. */
final class DevBed11 {
    private static SitterEntity sitter;
    private static HandEntity hand;
    private static float health;
    private static double drawn;
    private static int long_, most;
    private static Vec3d was;

    private DevBed11() {
    }

    private static void pull(double high, int times) {
        for (int i = 0; i < times; i++) {
            sitter.interactAt(p, new Vec3d(0.0, high, 0.0), Hand.MAIN_HAND);
        }
    }

    private static int needs() {
        return (SitterEntity.PULLS + 3) / 4;
    }

    static void script() {
        into(6);
        after(100, () -> {
            check("bed: in the sixth night the chair is bare, and what was on it sits on it", run().night() == 6 && (run().opened() & Opened.WAYS) == (Opened.HOUSE | Opened.WARDROBE | Opened.WOOD | Opened.CHAIR));
            Sheet s = Opened.sheet(Opened.CHAIR);
            int wrong = 0;
            for (int y = s.y0; y <= s.y1; y++) {
                for (int z = s.z0; z <= s.z1; z++) {
                    for (int x = s.x0; x <= s.x1; x++) {
                        BlockState want = com.windykindy49.dreamrift.bed.block.Mats.state(s.name(x, y, z)), is = state(x, y, z);
                        wrong += is != want && !is.contains(Properties.LIT) ? 1 : 0;
                    }
                }
            }
            check("bed: every block of the chair is where it is drawn", wrong == 0);
            Set<BlockPos> ways = DevBed10.reach(at(100, 0, 26));
            check("bed: by the braces one gets up on its seat", DevBed10.comes(ways, 110, 23, 39, 2));
            List<SitterEntity> all = about(SitterEntity.class);
            sitter = all.isEmpty() ? null : all.get(0);
            List<HandEntity> hands = about(HandEntity.class);
            hand = hands.isEmpty() ? null : hands.get(0);
            check("bed: by light he is a heap of clothes", sitter != null && sitter.thing() && sitter.how() == 0 && sitter.worn() == SitterEntity.ALL && Math.abs(Rooms.local(sitter.getPos()).y - 23.0) < 0.1);
            check("bed: and by the edge of the bed there lies a glove", hand != null && hand.how() == 0 && Rooms.local(hand.getPos()).x < Room.BED_X1 + 4.5 && Rooms.local(hand.getPos()).y < 0.1);
            run().foes.all().stream().filter(e -> e instanceof Foe && e != sitter && e != hand).toList().forEach(net.minecraft.entity.Entity::discard);
            // ---- one takes him apart
            p.getInventory().clear();
            put(p, 110.0, 23.0, 40.0, 0.0F, 0.0F);
            health = sitter.getHealth();
            sitter.damage(p.getDamageSources().playerAttack(p), 10.0F);
            check("bed: it is of no use to beat a heap of clothes", sitter.getHealth() == health);
            pull(9.6, needs() - 1);
            boolean yet = count(BedItems.WEAR[Wear.HAT.ordinal()]) == 0;
            pull(9.6, 1);
            check("bed: one has to pull for a while, and has his hat, and what was in it", yet && count(BedItems.WEAR[Wear.HAT.ordinal()]) == 1 && !sitter.has(Wear.HAT) && count(BedItems.BUTTON) >= 2 && knows("bed_sitter"));
            pull(0.5, needs());
            check("bed: from below one gets hold of his trousers", count(BedItems.WEAR[Wear.TROUSERS.ordinal()]) == 1 && !sitter.has(Wear.TROUSERS));
            // ---- into a basket with it
            put(p, 99.5, 0.0, 24.0, 180.0F, 0.0F);
            hold(new ItemStack(BedItems.WEAR[Wear.HAT.ordinal()]));
            p.getInventory().remove(x -> x.isOf(BedItems.WEAR[Wear.HAT.ordinal()]) && x != held(), 9, p.playerScreenHandler.getCraftingInput());
            BlockPos wicker = null;
            for (int z = 24; z > 8 && wicker == null; z--) {
                if (state(99, 4, z).isOf(com.windykindy49.dreamrift.bed.block.BedBlocks.WICKER)) {
                    wicker = at(99, 4, z);
                }
            }
            boolean laid = wicker != null && click(wicker, Direction.SOUTH).isAccepted();
            check("bed: what is laid in a basket is put away", laid && run().chair.put() == Wear.HAT.bit && held().isEmpty());
            // ---- the dark
            run().set(NightRun.Phase.DARK, 1, 40.0F);
            sitter.wakes = 30;
            hand.wakes = 30;
            put(p, 150.5, 0.0, 20.5, 0.0F, 0.0F);
        });
        after(70, () -> {
            check("bed: when it is dark, what is not in a basket has gone back to him", count(BedItems.WEAR[Wear.TROUSERS.ordinal()]) == 0 && sitter.has(Wear.TROUSERS) && !sitter.has(Wear.HAT));
            check("bed: he gets up", !sitter.thing() && sitter.how() == 1 && sitter.getHeight() > 14.0F);
        });
        after(50, () -> {
            was = Rooms.local(sitter.getPos());
            check("bed: and steps down from the chair", was.y < 0.1 && was.z < 35.0);
        });
        after(300, () -> {
            Vec3d at = Rooms.local(sitter.getPos());
            note("without his hat he has come from " + was + " to " + at);
            check("bed: without his hat he feels his way, but he goes", at.distanceTo(was) > 12.0 && at.distanceTo(was) < 300 * SitterEntity.PACE);
            Vec3d by = sitter.getPos().add(3.5, 0.0, 0.0);
            stand(p, rooms(), by.x, by.y, by.z, 90.0F, 0.0F);
            health = p.getHealth();
        });
        after(30, () -> {
            check("bed: without his hat he does not see one who stands beside him", p.getHealth() == health && sitter.getTarget() == null);
            sitter.wear(SitterEntity.ALL);
            Vec3d by = sitter.getPos().add(Vec3d.fromPolar(0.0F, sitter.getYaw()).multiply(3.5));
            stand(p, rooms(), by.x, by.y, by.z, 90.0F, 0.0F);
            long_ = most = 0;
        });
        for (int i = 0; i < 60; i++) {
            after(1, () -> {
                long_ = sitter.held() != 0 ? long_ + 1 : 0;
                most = Math.max(most, long_);
            });
        }
        after(1, () -> {
            note("he held one for " + most + " ticks");
            check("bed: with it he picks one up, looks, and throws one away, in less than a second", most > 5 && most < 20 && p.getHealth() < health);
            p.setHealth(20.0F);
            sitter.shoneFor(60);
            put(p, 150.5, 0.0, 20.5, 0.0F, 0.0F);
        });
        after(10, () -> {
            check("bed: in the light he falls in a heap where he is", sitter.thing() && sitter.how() == 2 && sitter.getHeight() < 3.5F);
            p.getInventory().clear();
            Vec3d by = sitter.getPos().add(2.0, 0.0, 0.0);
            stand(p, rooms(), by.x, by.y, by.z, 90.0F, 0.0F);
            pull(1.0, needs());
            check("bed: then he can be pulled apart too, but it comes apart at the seams", count(BedItems.SCRAP) >= 2 && !sitter.has(Wear.HAT));
            sitter.wear(Wear.TROUSERS.bit);
            sitter.shoneFor(60);
            pull(1.0, needs());
            check("bed: when there is nothing left on the hangers there is nobody", sitter.isRemoved() && deed(p, "undressed"));
            // ---- the hand
            bare(Room.BED_X1 + 1, 0, 140, Room.BED_X1 + 20, 3, 246);
            p.setHealth(20.0F);
            health = 20.0F;
            double[] at = {Room.BED_X1 + 14.0, 190.0};
            put(p, at[0], 0.0, at[1], 90.0F, 0.0F);
            most = 0;
        });
        for (int i = 0; i < 20; i++) {
            after(10, () -> most += hand.held() != 0 ? 1 : 0);
        }
        after(1, () -> {
            check("bed: whoever stays fourteen blocks from the bed is left alone", most == 0 && p.getHealth() == 20.0F && !hand.thing());
            // (it may be at the other end of the bed by now, and that would take it a while)
            hand.lie(76.0);
            put(p, Room.BED_X1 + 7.0, 0.0, 190.0, 90.0F, 0.0F);
            most = 0;
            health = 20.0F;
            drawn = 99.0;
        });
        for (int i = 0; i < 180; i++) {
            after(1, () -> {
                if (hand.held() != 0) {
                    most++;
                    // (the player of the script goes nowhere of themselves: here they go where they are pulled)
                    p.move(net.minecraft.entity.MovementType.SELF, p.getVelocity());
                    drawn = Math.min(drawn, Rooms.local(p.getPos()).x);
                }
                // (one mends quickly on a full stomach)
                health = Math.min(health, p.getHealth());
            });
        }
        after(1, () -> {
            note("the hand had one for " + most + " ticks of 180, and drew them to " + drawn + "; health " + health);
            check("bed: whoever comes nearer than ten is taken by it, and dragged, and let go", most > 0 && most < 75 && drawn < Room.BED_X1 + 4.0 && health < 20.0F && knows("bed_hand"));
            p.setHealth(20.0F);
            hand.shoneFor(12);
        });
        after(30, () -> {
            check("bed: it does not like its fingers shone at, and draws back under the bed", hand.how() == 3 && Rooms.local(hand.getPos()).x < Room.BED_X1 - 2.0);
            put(p, 100.0, 0.0, 120.0, 90.0F, 0.0F);
        });
        // (five seconds, and it is there again)
        after(150, () -> {
            boolean back = hand.how() != 3;
            int blows = 0;
            while (hand.how() != 3 && blows < 40) {
                hand.timeUntilRegen = 0;
                hand.damage(rooms().getDamageSources().playerAttack(p), 7.0F);
                blows++;
                if (hand.getHealth() == hand.getMaxHealth()) {
                    break;
                }
            }
            note("the hand had enough after " + blows + " blows of 7");
            check("bed: beaten it goes away for a while, and is whole again: it cannot be killed", back && blows > 4 && blows < 20 && hand.isAlive() && hand.getHealth() == hand.getMaxHealth() && !hand.damage(rooms().getDamageSources().playerAttack(p), 7.0F));
        });
        after(5, () -> {
            check("bed: and that is under the bed", hand.how() == 3);
            quiet();
            // ---- to be small
            put(p, 100.5, 0.0, 120.5, 0.0F, 0.0F);
            LIVE.add(p);
            hold(new ItemStack(BedItems.VIAL));
            double blow = p.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
            held().finishUsing(rooms(), p);
            check("bed: a sip of the vial makes one half a block high, and one's blow half as hard", Small.is(p) && p.getHeight() <= 0.5F && p.getStandingEyeHeight() < 0.5F && Math.abs(p.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) - blow * 0.5) < 0.01 && held().getDamage() == 1);
            check("bed: creatures notice one late then", p.getAttackDistanceScalingFactor(null) < 0.4);
            // a gap of half a block
            BlockPos gap = at(100, 0, 125);
            rooms().setBlockState(gap, Blocks.OAK_SLAB.getDefaultState().with(Properties.SLAB_TYPE, net.minecraft.block.enums.SlabType.TOP));
            Vec3d in = Vec3d.ofBottomCenter(gap);
            stand(p, rooms(), in.x, in.y, in.z, 0.0F, 0.0F);
            check("bed: there is room for one in a gap of half a block", rooms().isSpaceEmpty(p));
            p.removeStatusEffect(Small.SMALL);
            p.addStatusEffect(new StatusEffectInstance(Small.SMALL, 6, 0));
        });
        after(20, () -> {
            check("bed: where there is no room for one as one was, one does not grow", Small.is(p) && p.getHeight() <= 0.5F);
            put(p, 100.5, 0.0, 120.5, 0.0F, 0.0F);
            p.removeStatusEffect(Small.SMALL);
            p.addStatusEffect(new StatusEffectInstance(Small.SMALL, 6, 0));
        });
        after(20, () -> {
            check("bed: and where there is, one does", !Small.is(p) && p.getHeight() > 1.7F);
            rooms().setBlockState(at(100, 0, 125), Blocks.AIR.getDefaultState());
            LIVE.clear();
            run().set(NightRun.Phase.DAWN, NightRun.DAWN - 3, 0.0F);
        });
        after(20, () -> {
            check("bed: the sixth night watched through has its badge", Bed.story(d()) == 6 && !inRoom(p));
            List<BundleEntity> parcels = DevBedTest.near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 12.0);
            check("bed: and its gift is the vial", parcels.stream().anyMatch(b -> b.in().stream().anyMatch(s -> s.isOf(BedItems.VIAL)) && b.in().stream().anyMatch(s -> s.isOf(BedItems.BADGES[5]))));
            parcels.forEach(net.minecraft.entity.Entity::discard);
        });
    }
}
