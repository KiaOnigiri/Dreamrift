package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.entity.SandmanEntity;
import com.windykindy49.dreamrift.forge.Forge;
import com.windykindy49.dreamrift.forge.ForgeBlock;
import com.windykindy49.dreamrift.plane.SandmanShop;
import com.windykindy49.dreamrift.quiet.entity.MagpieEntity;
import com.windykindy49.dreamrift.quiet.entity.MoonMothEntity;
import com.windykindy49.dreamrift.quiet.entity.ThiefEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.TradeOffer;

/** q13: a forge that waits, the sack of the Sandman, a cocoon: what is taken from them and by whom, how it is got back, and what they are in the morning. */
final class DevQuietGoods {
    private static BlockPos b, chair, spot;
    private static ServerPlayerEntity p;
    private static Duty duty;
    private static ThiefEntity thief;
    private static MagpieEntity magpie;
    private static SandmanEntity sandman;
    private static MoonMothEntity moth;
    private static float was;
    private static int had;

    private DevQuietGoods() {
    }

    private static BlockPos isl(int x, int y, int z) {
        return duty.island.dreamt(b.add(x, y, z));
    }

    private static void probe(String what, java.util.function.Supplier<Ward> ward) {
        after(6, () -> {
            Duty.waits = Duty.probes = true;
            Ward w = ward.get();
            duty = Duty.probe(ow, w);
            w.begins(ow);
        });
        until(what + ": the house is laid", 600, () -> duty.phase == Duty.READY);
        after(1, () -> {
            duty.phase = Duty.RUNS;
            duty.ticks = duty.ten + 10;
        });
    }

    private static void close(boolean well) {
        after(2, () -> {
            duty.foes.values().forEach(MobEntity::discard);
            duty.foes.clear();
            duty.well = duty.won = well;
            if (duty.ward instanceof Silk) {
                // (of the night by the cocoon several have had a part each, and nobody the whole)
                duty.stayer = p.getUuid();
            } else if (duty.ward instanceof Thing t) {
                t.by = p.getUuid();
            }
            duty.over();
            Duty.waits = Duty.probes = false;
        });
    }

    @SuppressWarnings("unchecked")
    private static <T extends MobEntity> T come(Hours.Who who, int x, int z) {
        duty.foes.values().forEach(MobEntity::discard);
        duty.foes.clear();
        duty.gates = new java.util.ArrayList<>(List.of(new Duty.Gate(duty.island.index(isl(x, 0, z)), Vec3d.ofBottomCenter(isl(x, 0, z)))));
        return (T)duty.send(who, duty.gates.get(0), 0);
    }

    private static boolean pillow(MobEntity e, float much) {
        p.setStackInHand(Hand.MAIN_HAND, new ItemStack(QuietThings.PILLOW));
        e.timeUntilRegen = 0;
        return e.damage(p.getDamageSources().playerAttack(p), much);
    }

    /** How much of it there is in the pockets one dreams with. */
    private static int slept(net.minecraft.item.Item what) {
        PlayerInventory dream = new PlayerInventory(p);
        dream.readNbt(DreamerState.of(p).dreamInventory);
        return dream.count(what);
    }

    private static List<ItemEntity> lying(net.minecraft.item.Item what) {
        return duty.world.getEntitiesByClass(ItemEntity.class, new Box(isl(0, 0, 0)).expand(24.0), e -> e.getStack().isOf(what));
    }

    static void script(MinecraftServer server) {
        after(1, () -> {
            DevSelfTest.night();
            b = new BlockPos(5100, 150, 600);
            DevHouses.hold(ow, b, true);
            DevHouses.land(ow, b, 33);
            DevHouses.room(ow, b, true);
            p = DevQuiet.guest(server, "Keeper", b.add(1, 0, 2));
            spot = b.add(0, 0, -2);
            chair = b.add(2, 0, -2);
            ow.setBlockState(spot, ModBlocks.ONIRIC_FORGE.getDefaultState());
            ForgeBlock.Entity forge = (ForgeBlock.Entity)ow.getBlockEntity(spot);
            forge.owner = p.getUuid();
            check("a forge that is cold is nothing to sit by", Ward.by(ow, chair, p) == null);
            ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
            Forge.open(sword, 1);
            Forge.Combo easy = Forge.combos().stream().filter(c -> !c.big() && c.essence().isEmpty() && c.vial() == 0 && c.catalysts().size() == 1 && Forge.fits(c.target(), sword)).findFirst().orElseThrow();
            forge.setStack(ForgeBlock.THING, sword);
            forge.setStack(ForgeBlock.CRYSTAL, new ItemStack(ModItems.MATURE_ONIRITE));
            forge.setStack(ForgeBlock.FIRST, easy.catalysts().get(0).getMatchingStacks()[0].copyWithCount(1));
            check("everything is laid: " + easy.property(), forge.status(p) == ForgeBlock.READY);
            check("and now it is", Ward.by(ow, chair, p) instanceof Heat h && h.stage() == 2);
            forge.owner = java.util.UUID.randomUUID();
            check("but only for whoever it belongs to", Ward.by(ow, chair, p) == null);
            forge.owner = p.getUuid();
        });
        // ---- the forge
        probe("the forge", () -> Ward.by(ow, chair, p));
        after(3, () -> {
            ServerPlayerEntity other = DevQuiet.guest(server, "Helper", b.add(1, 0, 3));
            check("whoever comes along may sit down by it as well, though it is not theirs", Ward.by(ow, chair, other) instanceof Heat h && h.id.equals(duty.ward.id));
            check("it stands there with what is on it", duty.ward.shown.kind() == WardEntity.FORGE && !ItemStack.fromNbt(duty.ward.shown.looks().getCompound("thing")).isEmpty());
            was = duty.ward.left();
            for (int n = 0; n < 40; n++) {
                duty.ward.tended(p, n);
            }
            check("the bellows do it good: " + was + " " + duty.ward.left(), duty.ward.left() > was + 0.03F);
            was = duty.ward.left();
            check("a drop goes up in steam, and it is the colder for it", duty.splashed(duty.ward.shown.getPos().add(1.0, 0.0, 0.0)) && duty.ward.left() < was - 0.05F);
            was = duty.ward.left();
            duty.bares();
            check("a draught fans it", duty.ward.left() > was + 0.03F);
            thief = come(Hours.Who.THIEF, 0, 9);
        });
        until("a thief gets to it, and gets hold of something", 700, () -> thief.laden());
        // (he takes it on one tick, and turns to go on the next)
        after(2, () -> {
            check("he has it in his tongs: " + thief.getMainHandStack() + ", he does " + thief.state(), thief.getMainHandStack().isOf(QuietMore.TONGS_FULL) && thief.state() == ThiefEntity.RUNS_OFF);
            was = duty.ward.left();
        });
        after(20, () -> {
            check("he runs: " + thief.squaredDistanceTo(Vec3d.ofCenter(isl(0, 0, -2))), thief.squaredDistanceTo(Vec3d.ofCenter(isl(0, 0, -2))) > 4.0);
            check("a blow, and he lets it fall", pillow(thief, 1.0F) && !thief.laden() && lying(QuietMore.EMBER).size() == 1);
            lying(QuietMore.EMBER).forEach(ItemEntity::discard);
            p.getInventory().clear();
            p.getInventory().insertStack(new ItemStack(QuietMore.EMBER, 2));
            was = duty.ward.left();
            for (int n = 0; n < 17; n++) {
                duty.ward.tended(p, n);
            }
            check("what is brought back is where it was: " + was + " " + duty.ward.left(), p.getInventory().count(QuietMore.EMBER) == 0 && duty.ward.left() > was + 0.1F);
            for (int n = 0; n < 36; n++) {
                p.getInventory().setStack(n, new ItemStack(Items.COBBLESTONE, 64));
            }
            ItemStack ember = new ItemStack(QuietMore.EMBER);
            Pockets.gives(p, ember);
            check("with full pockets one can carry it back as well", ember.isEmpty() && p.getInventory().count(QuietMore.EMBER) == 1);
            check("and open a door with it in one's hand", Pockets.works(new ItemStack(QuietMore.EMBER)));
            p.getInventory().clear();
            thief = come(Hours.Who.THIEF, 0, 9);
        });
        until("another gets hold of something", 700, () -> thief.laden());
        until("and is off with it, where he came from", 700, () -> thief.isRemoved());
        after(1, () -> {
            check("he is nobody's any more", !duty.foes.containsValue(thief) && lying(QuietMore.EMBER).isEmpty());
            // (whoever it belongs to has left the game, and the others have sat there till morning)
            ((ForgeBlock.Entity)ow.getBlockEntity(spot)).owner = java.util.UUID.randomUUID();
        });
        close(true);
        after(3, () -> {
            ForgeBlock.Entity forge = (ForgeBlock.Entity)ow.getBlockEntity(spot);
            ItemStack sword = forge.getStack(ForgeBlock.THING);
            List<Forge.Prop> props = Forge.props(sword);
            check("in the morning there are two properties in it: " + props, props.size() == 2 && !props.get(0).id().equals(props.get(1).id()));
            check("one of them has no socket, and cannot be had out", Forge.used(sword) == 1 && Forge.removable(sword) && Forge.removeLast(sword) != null && Forge.props(sword).size() == 1 && !Forge.removable(sword) && Forge.removeLast(sword) == null);
            check("no thing is as lucky twice", Forge.gift(sword, ow.random) == null);
            forge.clear();
            ow.setBlockState(spot, Blocks.AIR.getDefaultState());
            // ---- the sack
            sandman = ModEntities.SANDMAN.create(ow);
            sandman.refreshPositionAndAngles(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0.0F, 0.0F);
            ow.spawnEntity(sandman);
        });
        after(4, () -> {
            sandman.setOnGround(true);
            check("one can sit by him who puts everybody to sleep", Ward.by(ow, chair, p) instanceof Sack);
        });
        probe("the sack", () -> {
            sandman.setOnGround(true);
            return Ward.by(ow, chair, p);
        });
        after(3, () -> {
            check("he has nodded off", sandman.naps() && duty.ward.shown.kind() == WardEntity.SACK);
            thief = come(Hours.Who.THIEF, 0, 9);
        });
        until("with a spoon this time", 700, () -> thief.laden());
        after(1, () -> {
            check("and full of sand", thief.getMainHandStack().isOf(QuietMore.SPOON_FULL) && thief.kind() == 1);
            was = duty.ward.left();
            duty.bares();
            check("a draught does it no good", duty.ward.left() < was - 0.03F);
            thief.discard();
            had = slept(ModItems.DREAM);
            DreamerState.of(p).asleep = true;
            duty.ward.gives(p, DreamerState.of(p));
            Sack.pays(p);
            check("as long as one sleeps yet he does not pay: it would melt with whatever else is there", slept(ModItems.DREAM) == had);
            DreamerState.of(p).asleep = false;
            Sack.pays(p);
            int paid = slept(ModItems.DREAM) - had;
            check("he pays into the pockets one dreams with: " + paid, paid >= Sack.DREAMS);
            Sack.pays(p);
            check("and once", slept(ModItems.DREAM) - had == paid);
            TradeOffer first = SandmanShop.offers(p).get(0);
            check("and asks less for a week: " + first.getOriginalFirstBuyItem().getCount() + " " + first.getAdjustedFirstBuyItem().getCount(), Quiet.favoured(p) && first.getAdjustedFirstBuyItem().getCount() < first.getOriginalFirstBuyItem().getCount());
        });
        close(true);
        after(3, () -> {
            check("he is up again, and still there", !sandman.naps() && sandman.isAlive());
            sandman.discard();
            // ---- the cocoon
            ow.setBlockState(spot, QuietMore.COCOON.getDefaultState());
            check("one can sit by a cocoon", Ward.by(ow, chair, p) instanceof Silk s && s.stage() == 3);
        });
        probe("the cocoon", () -> Ward.by(ow, chair, p));
        after(30, () -> {
            check("in the dark nothing ails it", duty.ward.shown.mood() == WardEntity.SLEEPS);
            duty.world.setBlockState(isl(1, 0, -2), Blocks.TORCH.getDefaultState());
        });
        after(60, () -> {
            check("by a lamp it is too bright for it", duty.ward.shown.mood() == WardEntity.WHIMPERS && duty.ward.left() < 0.735F);
            duty.world.setBlockState(isl(1, 0, -2), Blocks.AIR.getDefaultState());
            magpie = come(Hours.Who.MAGPIE, 0, 12);
        });
        until("a magpie comes, and sits down on it", 600, () -> magpie.state() == MagpieEntity.SITS);
        after(2, () -> was = duty.ward.left());
        after(50, () -> {
            check("and pecks: " + was + " " + duty.ward.left(), duty.ward.left() < was - 0.02F);
            check("a blow drives it off", pillow(magpie, 1.0F) && magpie.isAlive());
        });
        after(20, () -> {
            check("but not for long", magpie.state() == MagpieEntity.FLIES && !magpie.isRemoved());
            ItemEntity e = new ItemEntity(duty.world, isl(2, 0, 2).getX() + 0.5, isl(2, 0, 2).getY() + 0.2, isl(2, 0, 2).getZ() + 0.5, new ItemStack(Items.GOLD_NUGGET), 0.0, 0.0, 0.0);
            e.setPickupDelayInfinite();
            duty.world.spawnEntity(e);
        });
        until("what glitters is dearer to it", 500, () -> magpie.getMainHandStack().isOf(Items.GOLD_NUGGET));
        until("and with that it is gone", 200, () -> magpie.isRemoved());
        after(1, () -> check("the nugget with it", lying(Items.GOLD_NUGGET).isEmpty()));
        close(true);
        after(3, () -> {
            List<MoonMothEntity> all = ow.getEntitiesByClass(MoonMothEntity.class, new Box(spot).expand(6.0), e -> true);
            check("somebody has come out of it", all.size() == 1 && ow.getBlockState(spot).isAir());
            moth = all.get(0);
            check("and heeds whoever has sat there", moth.isOwner(p) && moth.hatching());
        });
        // (they dry only while the game goes on where it is, and that begins a little after somebody is back there)
        until("its wings are dry", 900, () -> !moth.hatching());
        after(1, () -> {
            p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            p.setSneaking(false);
            moth.interact(p, Hand.MAIN_HAND);
            check("one can sit on it, " + (moth.getY() - spot.getY()) + " above where it hung", p.getVehicle() == moth && moth.getControllingPassenger() == p);
            was = moth.strength();
            note("the moth is " + moth.age + " ticks old");
            moth.setPosition(moth.getX(), moth.getY() + 20.0, moth.getZ());
            moth.setOnGround(false);
        });
        after(30, () -> {
            if (moth.strength() >= was) {
                note("the moth is " + moth.age + " ticks old, at " + moth.getPos() + ", removed " + moth.isRemoved() + ", rides " + moth.getFirstPassenger() + ", its place goes on " + ow.shouldTickEntity(moth.getBlockPos())
                    + ", on the ground " + moth.isOnGround() + ", another at " + ow.getEntitiesByClass(MoonMothEntity.class, new Box(spot).expand(60.0), e -> e != moth));
            }
            check("in the air it costs it strength: " + moth.strength(), moth.strength() < was);
            check("and the game does not take whoever rides it for somebody who hangs there by themselves", moth.hasNoGravity());
            moth.setPosition(moth.getX(), moth.getY() + 140.0, moth.getZ());
            // (whoever sits on it is taken along at the next tick only)
            moth.updatePassengerPosition(p);
            p.stopRiding();
            net.minecraft.entity.effect.StatusEffectInstance dust = p.getStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOW_FALLING);
            // (how long the way down takes to the lowest ground they can drift to, as the game counts it)
            int low = Integer.MAX_VALUE, takes = 0;
            for (int x = -24; x <= 24; x += 4) {
                for (int z = -24; z <= 24; z += 4) {
                    low = Math.min(low, ow.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, p.getBlockX() + x, p.getBlockZ() + z));
                }
            }
            for (double y = p.getY(), v = 0.0; y > low; takes++) {
                v = (v - 0.01) * 0.98;
                y += v;
            }
            check("whoever gets off high up comes down as a feather all the way: from " + (int)p.getY() + " to " + low + " it takes " + takes + ", and the dust lasts "
                + (dust == null ? 0 : dust.getDuration()), p.getY() - low > 100.0 && dust != null && dust.getDuration() >= takes);
            p.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOW_FALLING);
            moth.discard();
            p.teleport(ow, b.getX() + 0.5, b.getY(), b.getZ() + 0.5, 0.0F, 0.0F);
            // ---- and too early
            ow.setBlockState(spot, QuietMore.COCOON.getDefaultState());
        });
        probe("another cocoon", () -> Ward.by(ow, chair, p));
        after(3, () -> duty.ward.beset(1000.0F));
        until("it opens too early", 200, () -> duty.phase >= Duty.ENDS);
        until("and that is that", 300, () -> duty.phase == Duty.OVER);
        after(2, () -> {
            Duty.waits = Duty.probes = false;
            check("what comes out is what went in", ow.getBlockState(spot).isAir() && !ow.getEntitiesByClass(com.windykindy49.dreamrift.entity.DreamMothEntity.class, new Box(spot).expand(8.0), e -> true).isEmpty()
                && ow.getEntitiesByClass(MoonMothEntity.class, new Box(spot).expand(8.0), e -> true).isEmpty());
            note("the forge, the sack and the cocoon have been seen to");
        });
    }
}
