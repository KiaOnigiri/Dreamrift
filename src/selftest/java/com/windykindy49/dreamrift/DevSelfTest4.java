package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;
import static com.windykindy49.dreamrift.DevSelfTest.hold;

import com.windykindy49.dreamrift.block.CryptBlocks;
import com.windykindy49.dreamrift.core.Crypt;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.Healing;
import com.windykindy49.dreamrift.core.Places;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.TerrorFight;
import com.windykindy49.dreamrift.entity.CryptGuardEntity;
import com.windykindy49.dreamrift.entity.NightTerrorEntity;
import com.windykindy49.dreamrift.entity.SandmanEntity;
import com.windykindy49.dreamrift.entity.TerrorShadowEntity;
import com.windykindy49.dreamrift.item.MidnightItems;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.gen.structure.Structure;

/** The checks of the fourth stage: the things of midnight, the Sandman, the Black Crypt, its guard and its key, the third candle, the altar and the fight with the Night Terror. */
final class DevSelfTest4 {
    private static ServerPlayerEntity p;
    private static ServerWorld ow;
    private static int Y;
    private static CowEntity cow;
    private static VillagerEntity villager;
    private static SandmanEntity sandman, sandman2;
    private static BlockBox box;
    private static BlockPos altar, post;
    private static final List<BlockPos> seals = new ArrayList<>(), braziers = new ArrayList<>();
    private static CryptGuardEntity guard;
    private static NightTerrorEntity boss;
    private static TerrorShadowEntity shadow;
    private static int candles;

    private DevSelfTest4() {
    }

    private static void use(BlockPos pos) {
        ow.getBlockState(pos).onUse(ow, p, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false));
    }

    private static void awake() {
        if (SleepManager.isAsleep(p)) {
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        p.removeStatusEffect(ModEffects.WEARINESS);
        p.removeStatusEffect(ModEffects.DROWSINESS);
    }

    private static int lit() {
        int n = 0;
        for (BlockPos b : braziers) {
            if (ow.getBlockState(b).get(CryptBlocks.Brazier.LIT)) {
                n++;
            }
        }
        return n;
    }

    private static int clear(Item item) {
        int n = 0;
        for (int i = 0; i < p.getInventory().size(); i++) {
            if (p.getInventory().getStack(i).isOf(item)) {
                n += p.getInventory().getStack(i).getCount();
                p.getInventory().setStack(i, ItemStack.EMPTY);
            }
        }
        return n;
    }

    static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
            awake();
            p.setInvulnerable(true);
            p.setHealth(p.getMaxHealth());
            d().rank = Math.max(d().rank, Dreamer.RANK_LUCID);
            d().badDream = false;
            p.teleport(ow, 1100.5, Y, 1100.5, 0.0F, 0.0F);
            ow.setTimeOfDay(ow.getTimeOfDay() - ow.getTimeOfDay() % 24000L + 24000L + 18000L);
            p.equipStack(EquipmentSlot.CHEST, new ItemStack(ModItems.MIDNIGHT_CLOAK));
        });
        // the world around one who has just arrived takes a moment to come alive
        after(30, () -> {
            check("the cloak of midnight: in the dark one is seen from half as far, and wakes no sleeper", Math.abs(MidnightItems.unseen(p) - 0.5) < 0.001 && MidnightItems.quiet(p));
            ow.setBlockState(p.getBlockPos().north(), Blocks.GLOWSTONE.getDefaultState());
        });
        // (light is worked out beside the game, and on a machine with much to do that takes more than a tick or two)
        after(20, () -> {
            check("in the light the cloak hides nothing", MidnightItems.unseen(p) == 1.0);
            ow.setBlockState(p.getBlockPos().north(), Blocks.AIR.getDefaultState());
            p.equipStack(EquipmentSlot.CHEST, ItemStack.EMPTY);
            cow = EntityType.COW.create(ow);
            cow.refreshPositionAndAngles(1103.5, Y, 1100.5, 0.0F, 0.0F);
            cow.setPersistent();
            ow.spawnEntity(cow);
            ItemStack lantern = new ItemStack(ModItems.VIGIL_LANTERN);
            lantern.getOrCreateNbt().putBoolean("Lit", true);
            hold(lantern);
            Slumber.sand(cow);
            check("the lantern of vigil: while it burns, no one near can be put to sleep", !Slumber.sleeps(cow) && MidnightItems.vigil(cow));
            hold(ItemStack.EMPTY);
            Slumber.sand(cow);
            check("put out, it shelters no one", Slumber.sleeps(cow));
            villager = EntityType.VILLAGER.create(ow);
            villager.refreshPositionAndAngles(1100.5, Y, 1103.5, 0.0F, 0.0F);
            villager.setPersistent();
            villager.setAiDisabled(true);
            ow.spawnEntity(villager);
            Slumber.sleep(villager, 100000);
            ItemStack dagger = new ItemStack(ModItems.NIGHTMARE_DAGGER);
            hold(dagger);
            dagger.getItem().postHit(dagger, villager, p);
            check("the dagger of nightmare: a blow on a sleeper gives it a bad dream", Healing.troubled(villager));
            Healing.calm(villager);
            hold(ItemStack.EMPTY);
            sandman = Crypt.sandman(ow, p);
            check("the Sandman comes at night, with pollen's worth of sand, pages and one night candle", sandman != null && sandman.getOffers().size() == 4
                && sandman.getOffers().get(3).getSellItem().isOf(ModItems.NIGHT_CANDLE) && sandman.getOffers().get(3).getMaxUses() == 1
                && sandman.getOffers().get(0).getAdjustedFirstBuyItem().isOf(ModItems.DREAM_POLLEN));
            check("one Sandman at a time", Crypt.sandman(ow, p) == null);
        });
        after(3, () -> {
            Slumber.rouse(cow);
            cow.removeStatusEffect(ModEffects.SLEEP);
        });
        after(3, () -> {
            if (sandman != null) {
                sandman.damage(ow.getDamageSources().mobAttack(cow), 1.0F);
            }
            check("struck, he throws his sand and is gone", sandman != null && sandman.isRemoved() && Slumber.sleeps(cow));
            cow.discard();
            sandman2 = Crypt.sandman(ow, p);
            DevSelfTest.day();
        });
        after(115, () -> {
            check("at dawn he is gone anyway", sandman2 != null && sandman2.isRemoved());
            // a hill deep enough to hold the crypt, and the crypt in it
            for (BlockPos q : BlockPos.iterate(new BlockPos(1198, Y, 1198), new BlockPos(1272, Y + 29, 1272))) {
                ow.setBlockState(q, Blocks.STONE.getDefaultState(), 2);
            }
        });
        after(3, () -> {
            DevSelfTest3b.plant(server, ow, "dreamrift:black_crypt", 1200, 1200);
            Structure st = server.getRegistryManager().get(RegistryKeys.STRUCTURE).get(Crypt.STRUCTURE);
            StructureStart start = ow.getChunk(1200 >> 4, 1200 >> 4).getStructureStart(st);
            box = start == null || !start.hasChildren() ? null : Places.boxOf(start);
            seals.clear();
            braziers.clear();
            BlockPos house = null;
            if (box != null) {
                for (BlockPos q : BlockPos.iterate(box.getMinX(), box.getMinY(), box.getMinZ(), box.getMaxX(), box.getMaxY(), box.getMaxZ())) {
                    BlockState s = ow.getBlockState(q);
                    if (s.isOf(ModBlocks.CRYPT_SEAL)) {
                        seals.add(q.toImmutable());
                    } else if (s.isOf(ModBlocks.VIGIL_BRAZIER)) {
                        braziers.add(q.toImmutable());
                    } else if (s.isOf(ModBlocks.BLACK_ALTAR)) {
                        altar = q.toImmutable();
                    } else if (s.isOf(Blocks.DEEPSLATE_TILES) && q.getY() == box.getMinY() + 26 && ow.getBlockState(q.up()).isAir() && ow.getBlockState(q.up(2)).isAir() && house == null) {
                        house = q.up().toImmutable();
                    }
                }
                List<CryptGuardEntity> guards = ow.getEntitiesByClass(CryptGuardEntity.class, Box.from(box).expand(2.0), e -> true);
                guard = guards.size() == 1 ? guards.get(0) : null;
            }
            Dreamrift.LOG.info("SELFTEST note: crypt " + box + " seals=" + seals.size() + " braziers=" + braziers.size() + " altar=" + altar + " guard=" + guard + " house=" + house);
            check("the Black Crypt: a sealed door, an altar, six braziers and one guard", box != null && seals.size() == 9 && braziers.size() == 6 && altar != null && guard != null);
            if (guard == null || altar == null) {
                return;
            }
            post = guard.getBlockPos();
            check("the stair can be walked from the house above down to the guard", house != null && DevSelfTest3b.walkable(ow, house, post));
            check("the place knows itself", Crypt.boxAt(ow, post) != null && Crypt.boxAt(ow, altar) != null && Crypt.boxAt(ow, new BlockPos(1100, Y, 1100)) == null);
            ow.setBlockState(post.up(3), Blocks.GLOWSTONE.getDefaultState());
            check("no light carried into the crypt lasts", Crypt.snuff(ow, post, 7) >= 1 && ow.getBlockState(post.up(3)).isAir());
            ow.getEntitiesByClass(ItemEntity.class, new Box(post).expand(8.0), e -> true).forEach(ItemEntity::discard);
            guard.damage(ow.getDamageSources().playerAttack(p), 100000.0F);
            check("the guard cannot be killed: beaten down, it kneels", guard.isAlive() && guard.isKneeling() && guard.getHealth() >= 1.0F);
            check("and while it kneels nothing touches it", !guard.damage(ow.getDamageSources().playerAttack(p), 100.0F));
            Slumber.sleep(guard, 100000);
            p.teleport(ow, post.getX() + 0.5, post.getY(), post.getZ() + 0.5, 0.0F, 0.0F);
            check("the guard can be put to sleep", Slumber.sleeps(guard));
        });
        after(3, () -> {
            if (guard == null) {
                return;
            }
            hold(new ItemStack(ModItems.DREAM_SPINDLE));
            ModItems.DREAM_SPINDLE.useOnEntity(p.getMainHandStack(), p, guard, Hand.MAIN_HAND);
        });
        after(12, () -> {
            List<ItemEntity> keys = DevSelfTest.inPlot(ItemEntity.class).stream().filter(e -> e.getStack().isOf(ModItems.CRYPT_KEY)).toList();
            check("the dream of the guard holds the key", SleepManager.isDreaming(p) && d().hostType.equals("dreamrift:crypt_guard") && keys.size() == 1);
            keys.forEach(k -> {
                p.getInventory().insertStack(k.getStack().copy());
                k.discard();
            });
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(3, () -> {
            check("the key comes out of the dream", countItem(ModItems.CRYPT_KEY) == 1);
            p.removeStatusEffect(ModEffects.WEARINESS);
            if (seals.isEmpty()) {
                return;
            }
            hold(ItemStack.EMPTY);
            use(seals.get(0));
            check("without the key the seal stays", ow.getBlockState(seals.get(0)).isOf(ModBlocks.CRYPT_SEAL));
            ItemStack key = ItemStack.EMPTY;
            for (int i = 0; i < p.getInventory().size(); i++) {
                if (p.getInventory().getStack(i).isOf(ModItems.CRYPT_KEY)) {
                    key = p.getInventory().getStack(i);
                }
            }
            hold(key);
            use(seals.get(4));
            check("the key opens the whole door, and is spent", seals.stream().allMatch(s -> ow.getBlockState(s).isAir()) && countItem(ModItems.CRYPT_KEY) == 0);
            // the third candle: in the dream of a villager, for the Lucid
            villager = EntityType.VILLAGER.create(ow);
            villager.refreshPositionAndAngles(post.getX() + 0.5, post.getY(), post.getZ() + 0.5, 0.0F, 0.0F);
            villager.setPersistent();
            villager.setAiDisabled(true);
            ow.spawnEntity(villager);
            Slumber.sleep(villager, 100000);
            candles = clear(ModItems.NIGHT_CANDLE);
            hold(new ItemStack(ModItems.DREAM_SPINDLE));
            ModItems.DREAM_SPINDLE.useOnEntity(p.getMainHandStack(), p, villager, Hand.MAIN_HAND);
        });
        after(12, () -> {
            List<ItemEntity> lying = DevSelfTest.inPlot(ItemEntity.class).stream().filter(e -> e.getStack().isOf(ModItems.NIGHT_CANDLE)).toList();
            check("a night candle burns in the dream of a villager, for the Lucid", SleepManager.isDreaming(p) && lying.size() == 1 && d().candle != null);
            lying.forEach(k -> {
                p.getInventory().insertStack(k.getStack().copy());
                k.discard();
            });
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(3, () -> {
            check("taken, it comes out of the dream, and that villager has no other", countItem(ModItems.NIGHT_CANDLE) == 1 && villager.getCommandTags().contains(Crypt.CANDLE_TAKEN));
            p.removeStatusEffect(ModEffects.WEARINESS);
            villager.discard();
            d().known.remove("omen.crypt");
            // a flat world grows no crypts of its own to be found: the omen is told of the one that was planted
            net.minecraft.text.Text omen = Crypt.calls(p, d()) ? Crypt.tell(p, d(), p.getBlockPos().add(300, 0, -400), altar) : null;
            Dreamrift.LOG.info("SELFTEST note: omen " + (omen == null ? null : omen.getString()));
            check("an omen shows the Lucid where the crypt lies", omen != null && d().known.contains("omen.crypt") && Crypt.calls(p, d()));
            if (altar == null) {
                return;
            }
            // the altar; the one who lights it stands by a brazier, two steps in from it
            BlockPos fire = braziers.get(0);
            p.teleport(ow, fire.getX() + 0.5 + Math.signum(altar.getX() - fire.getX()) * 2.0, altar.getY(), fire.getZ() + 0.5 + Math.signum(altar.getZ() - fire.getZ()) * 2.0, 0.0F, 0.0F);
            hold(new ItemStack(ModItems.NIGHT_CANDLE, 3));
            use(altar);
            use(altar);
            hold(new ItemStack(Items.FLINT_AND_STEEL));
            use(altar);
            check("two candles do not call it", ow.getBlockState(altar).get(CryptBlocks.Altar.CANDLES) == 2 && TerrorFight.near(ow, altar, 48.0) == null);
            hold(new ItemStack(ModItems.NIGHT_CANDLE, 1));
            use(altar);
            hold(new ItemStack(Items.FLINT_AND_STEEL));
            use(altar);
            check("three candles by day do not call it either", ow.getBlockState(altar).get(CryptBlocks.Altar.CANDLES) == 3 && !ow.getBlockState(altar).get(CryptBlocks.Altar.LIT));
            braziers.forEach(b -> CryptBlocks.Brazier.light(ow, b, true));
            ow.setTimeOfDay(ow.getTimeOfDay() - ow.getTimeOfDay() % 24000L + 24000L + 18000L);
            use(altar);
            List<NightTerrorEntity> all = ow.getEntitiesByClass(NightTerrorEntity.class, new Box(altar).expand(20.0), e -> true);
            boss = all.size() == 1 ? all.get(0) : null;
            check("at midnight three candles call the Night Terror, and the hall goes dark", boss != null && ow.getBlockState(altar).get(CryptBlocks.Altar.LIT) && lit() == 0
                && boss.getLevel() == 1 && boss.getMaxHealth() == 300.0F);
        });
        after(75, () -> {
            if (boss == null) {
                return;
            }
            float before = boss.getHealth();
            check("in the dark nothing wounds it", boss.isVeiled() && !boss.damage(ow.getDamageSources().playerAttack(p), 20.0F) && boss.getHealth() == before);
            braziers.forEach(b -> CryptBlocks.Brazier.light(ow, b, true));
        });
        // (as soon as it has risen altogether)
        DevSelfTest.until("its veil falls in the light", 60, () -> boss == null || !boss.isVeiled());
        after(1, () -> {
            if (boss == null) {
                return;
            }
            float before = boss.getHealth();
            check("light brought back, it can be wounded", !boss.isVeiled() && boss.damage(ow.getDamageSources().playerAttack(p), 20.0F) && boss.getHealth() < before
                && TerrorFight.of(boss).participants.contains(p.getUuid()));
        });
        after(200, () -> {
            if (boss == null) {
                return;
            }
            check("it puts the light out again", lit() <= 4);
            // all dark: now it can put the one who stands there to sleep
            braziers.forEach(b -> CryptBlocks.Brazier.light(ow, b, false));
            p.removeStatusEffect(ModEffects.WEARINESS);
        });
        after(260, () -> {
            if (boss == null) {
                return;
            }
            TerrorFight fight = TerrorFight.of(boss);
            List<TerrorShadowEntity> shades = DreamWorld.world(server).getEntitiesByClass(TerrorShadowEntity.class, new Box(DreamWorld.origin(fight.plot)).expand(40.0), e -> true);
            shadow = shades.size() == 1 ? shades.get(0) : null;
            Dreamrift.LOG.info("SELFTEST note: terror dreaming=" + SleepManager.isDreaming(p) + " terror=" + d().terror + " shades=" + shades.size() + " state=" + boss.getState() + " at " + p.getBlockPos());
            check("one who stands in the dark is put to sleep, and wakes in its nightmare, where its shadow stands", SleepManager.isDreaming(p) && boss.getUuid().equals(d().terror)
                && d().hostType.equals(TerrorFight.KIND) && shadow != null && SleepManager.plotOf(d()) == fight.plot);
            check("with everyone asleep it does not strike: it hangs over them and mends", boss.getState() == NightTerrorEntity.FEED);
            if (shadow != null) {
                shadow.setAiDisabled(true);
                shadow.damage(ow.getDamageSources().playerAttack(p), 5.0F);
            }
        });
        after(3, () -> {
            if (boss == null || shadow == null) {
                return;
            }
            float before = boss.getHealth();
            check("while the shadow is wounded the body can be hurt in the dark", !boss.isVeiled() && lit() == 0 && boss.damage(ow.getDamageSources().magic(), 10.0F) && boss.getHealth() < before);
            shadow.damage(ow.getDamageSources().playerAttack(p), 100000.0F);
        });
        after(4, () -> {
            if (boss == null) {
                return;
            }
            check("the shadow falls: the sleeper wakes, and the Terror is struck down", !SleepManager.isAsleep(p) && boss.getState() == NightTerrorEntity.STUNNED && !boss.isVeiled()
                && !p.hasStatusEffect(ModEffects.WEARINESS));
            clear(ModItems.NIGHT_CANDLE);
            boss.damage(ow.getDamageSources().playerAttack(p), 1000000.0F);
        });
        after(25, () -> {
            if (boss == null) {
                return;
            }
            check("beaten: the sting for everyone who fought, a victory counted, the altar bare, the braziers burning", !boss.isAlive() && countItem(ModItems.NIGHTMARE_STING) == 1
                && d().count(MidnightItems.WINS) == 1 && ow.getBlockState(altar).get(CryptBlocks.Altar.CANDLES) == 0 && !ow.getBlockState(altar).get(CryptBlocks.Altar.LIT) && lit() == 6
                && TerrorFight.near(ow, altar, 48.0) == null && !Crypt.calls(p, d()));
            for (Item thing : new Item[]{ModItems.MIDNIGHT_CLOAK, ModItems.VIGIL_LANTERN, ModItems.NIGHTMARE_DAGGER, ModItems.NIGHTMARE_TROPHY, ModItems.TERROR_TROPHY}) {
                clear(thing);
            }
            int stings = 0, cloaks = 0, candlesWon = 0, trophies = 0;
            for (int i = 0; i < 300; i++) {
                for (ItemStack s : TerrorFight.loot(p, ow, p.getPos())) {
                    stings += s.isOf(ModItems.NIGHTMARE_STING) ? 1 : 0;
                    cloaks += s.isOf(ModItems.MIDNIGHT_CLOAK) ? 1 : 0;
                    candlesWon += s.isOf(ModItems.NIGHT_CANDLE) ? 1 : 0;
                    trophies += s.isOf(ModItems.NIGHTMARE_TROPHY) ? 1 : 0;
                }
            }
            Dreamrift.LOG.info("SELFTEST note: loot of 300: stings=" + stings + " cloaks=" + cloaks + " candles=" + candlesWon + " trophies=" + trophies);
            check("the spoils: the sting every time, the rest by chance", stings == 300 && cloaks > 70 && cloaks < 140 && candlesWon > 110 && candlesWon < 190 && trophies == 0);
            p.getInventory().insertStack(new ItemStack(ModItems.MIDNIGHT_CLOAK));
            cloaks = 0;
            trophies = 0;
            for (int i = 0; i < 200; i++) {
                for (ItemStack s : TerrorFight.loot(p, ow, p.getPos())) {
                    cloaks += s.isOf(ModItems.MIDNIGHT_CLOAK) ? 1 : 0;
                    trophies += s.isOf(ModItems.NIGHTMARE_TROPHY) ? 1 : 0;
                }
            }
            check("a thing one already has comes as a trophy of nightmare", cloaks == 0 && trophies > 40);
            check("things of midnight are as strong as their owner's victories", MidnightItems.level(p) == 1 && d().bump(MidnightItems.WINS, 1) == 2 && MidnightItems.level(p) == 2
                && d().bump(MidnightItems.WINS, 5) == 7 && MidnightItems.level(p) == 3);
            ItemStack head = new ItemStack(ModItems.TERROR_TROPHY);
            hold(head);
            head.getItem().use(ow, p, Hand.MAIN_HAND);
            check("the head of the Terror goes into one's own dream", d().known.contains("trophy.dreamrift:night_terror") && countItem(ModItems.TERROR_TROPHY) == 0);
            hold(ItemStack.EMPTY);
            p.setInvulnerable(false);
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
            awake();
            // ---- the ground of a dream comes up from its middle outwards, all of it in the end, and goes when it is let go of
            DreamWorld.hold(server, HOLDS, FAR);
            rim = middle = 0;
        });
        DevSelfTest.until("the whole of a dream is up", 2400, () -> {
            middle += up(server, 3) ? 1 : 0;
            rim += up(server, 9) ? 1 : 0;
            return rim > 0;
        });
        after(20, () -> {
            check("the middle of it was there before the rim", middle > 1);
            check("and it stays up, for as long as it is kept", up(server, 9));
            DreamWorld.release(server, HOLDS);
        });
        DevSelfTest.until("let go of, it goes", 600, () -> !up(server, 0));
    }

    private static final java.util.UUID HOLDS = java.util.UUID.nameUUIDFromBytes("holds".getBytes());
    private static final int FAR = 90;
    private static int middle, rim;

    private static boolean up(MinecraftServer server, int r) {
        net.minecraft.util.math.ChunkPos at = new net.minecraft.util.math.ChunkPos(DreamWorld.origin(FAR));
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (DreamWorld.world(server).getChunkManager().getWorldChunk(at.x + x, at.z + z) == null) {
                    return false;
                }
            }
        }
        return true;
    }
}
