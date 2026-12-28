package com.windykindy49.dreamrift.deep;

import static com.windykindy49.dreamrift.DevDeepDoor.after;
import static com.windykindy49.dreamrift.DevDeepDoor.check;
import static com.windykindy49.dreamrift.DevDeepDoor.note;
import static com.windykindy49.dreamrift.DevDeepDoor.until;
import static com.windykindy49.dreamrift.deep.DevDeep6.done;
import static com.windykindy49.dreamrift.deep.DevDeep6.look;
import static com.windykindy49.dreamrift.deep.DevDeep9.eyes;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.block.BottomBlocks;
import com.windykindy49.dreamrift.deep.entity.BundleEntity;
import com.windykindy49.dreamrift.deep.entity.InsomniaEntity;
import com.windykindy49.dreamrift.deep.entity.LidEntity;
import com.windykindy49.dreamrift.deep.entity.TearEntity;
import com.windykindy49.dreamrift.deep.entity.ThoughtEntity;
import com.windykindy49.dreamrift.deep.entity.WithinEntity;
import com.windykindy49.dreamrift.deep.vigil.Dawns;
import com.windykindy49.dreamrift.deep.vigil.Frame;
import com.windykindy49.dreamrift.deep.vigil.Lids;
import com.windykindy49.dreamrift.deep.vigil.Lullaby;
import com.windykindy49.dreamrift.deep.vigil.Rig;
import com.windykindy49.dreamrift.deep.vigil.Smile;
import com.windykindy49.dreamrift.deep.vigil.Vigil;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;

/** The tenth sitting: the one who sleeps, and the one who does not. His face, his lids, the seven bells; how she sits there and does not begin; light, blows, photographs, the lullaby; the three places; the end of it, both ways; and what the waking world has of it. */
public final class DevDeep10 {
    private static ServerPlayerEntity p;
    private static ServerWorld deep;
    private static Ocean ocean;
    private static Vigil v;
    private static float was, lid;
    private static int n, level;
    private static long day;
    private static boolean cycle;
    private static final List<String> HEARD = new ArrayList<>();

    private DevDeep10() {
    }

    private static <T extends Entity> List<T> all(Class<T> kind, double r) {
        return deep.getEntitiesByClass(kind, new Box(p.getPos(), p.getPos()).expand(r), e -> !e.isRemoved());
    }

    private static void go(Vec3d to) {
        deep.getChunk(BlockPos.ofFloored(to));
        p.stopRiding();
        p.teleport(deep, to.x, to.y, to.z, 0.0F, 0.0F);
        p.setVelocity(Vec3d.ZERO);
        deep.getChunkManager().updatePosition(p);
    }

    private static void well() {
        p.setHealth(p.getMaxHealth());
        p.timeUntilRegen = 0;
        p.hurtTime = 0;
        p.clearStatusEffects();
        p.setVelocity(Vec3d.ZERO);
        Diver.of(p).memory = Diver.of(p).most();
    }

    private static InsomniaEntity she() {
        return v != null ? v.she() : all(InsomniaEntity.class, 120.0).stream().findFirst().orElse(null);
    }

    /** One looks into this and that eye of hers with whatever is in one's hand. */
    private static void stares() {
        InsomniaEntity e = she();
        if (e == null) {
            return;
        }
        Vec3d[] on = Vigil.eyesOf(e);
        List<Integer> open = new ArrayList<>(IntStream.range(0, on.length).filter(i -> !e.shut(i)).boxed().toList());
        open.sort(java.util.Comparator.comparingDouble(i -> on[i].squaredDistanceTo(p.getEyePos())));
        if (!open.isEmpty()) {
            eyes(p, on[open.get(n / 24 % Math.min(12, open.size()))]);
        }
        n++;
    }

    private static void holds(ItemStack s) {
        p.setStackInHand(Hand.MAIN_HAND, s);
        p.setStackInHand(Hand.OFF_HAND, ItemStack.EMPTY);
    }

    private static BlockPos bell(int frame, int sign) {
        int[] signs = Lullaby.signs(ocean.seed);
        int i = IntStream.range(0, 7).filter(k -> signs[k] == sign).findFirst().orElseThrow();
        return Lullaby.at(ocean, frame, i);
    }

    private static void ring(int frame, int sign) {
        BlockPos b = bell(frame, sign);
        BottomBlocks.LullabyBell.ring(deep, b, deep.getBlockState(b), p);
    }

    private static int has(net.minecraft.item.Item what) {
        int n = 0;
        for (int i = 0; i < p.getInventory().size(); i++) {
            n += p.getInventory().getStack(i).isOf(what) ? p.getInventory().getStack(i).getCount() : 0;
        }
        return n;
    }

    private static int tins;

    private static int lies(net.minecraft.item.Item what) {
        return all(net.minecraft.entity.ItemEntity.class, 40.0).stream().filter(e -> e.getStack().isOf(what)).mapToInt(e -> e.getStack().getCount()).sum();
    }

    /** She stays where she is and does nothing of her own while something else is looked at. */
    private static void calmly(int state) {
        v.does(state);
        v.open(20.0F);
        well();
    }

    /** A little way over the lid and before it, wherever that is. */
    private static Vec3d before(int frame, double up) {
        return Frame.spot(ocean, frame, Frame.U + 1.0, Frame.V + 3.0, Frame.TOP + up);
    }

    public static void script(MinecraftServer server) {
        DevDeep9.begins(server);
        after(1, () -> {
            p = DevDeepDoor.player();
            deep = Deep.world(server);
            ocean = Ocean.of(p);
            v = null;
            ocean.calm = false;
            Diver d = Diver.of(p);
            d.deeds &= ~(1 << Sleeper.LAYER);
            d.talk = 0;
            go(before(Frame.FACE, 14.0));
        });
        DevDeepDoor.there(3);
        lies(server);
        sits(server);
        fights(server);
        turns(server);
        ends(server);
        again(server);
        dawns(server);
        after(5, () -> {
            Diver d = Diver.of(p);
            d.deeds = d.parts = d.talk = 0;
            d.save();
            ocean.calm = false;
            p.getInventory().clear();
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
        });
    }

    // ---- he lies there
    private static void lies(MinecraftServer server) {
        after(10, () -> {
            int skin = 0, wrong = 0;
            for (int du = -40; du <= 40; du += 5) {
                for (int dv = -60; dv <= 70; dv += 5) {
                    if (Sleeper.lid(du, dv) || Sleeper.nostril(du, dv) || Sleeper.face(du, dv, 0.0) < 6.0) {
                        continue;
                    }
                    int top = (int)Math.round(Sleeper.face(du, dv, 0.0));
                    boolean here = false;
                    for (int h = top - 2; h <= top + 2; h++) {
                        BlockPos b = Frame.block(ocean, Frame.FACE, du, dv, h);
                        deep.getChunk(b);
                        here |= !deep.getBlockState(b).isAir();
                    }
                    skin += here ? 1 : 0;
                    wrong += here ? 0 : 1;
                }
            }
            int s = skin, w = wrong;
            note("the skin of his face is where it ought to be at " + skin + " spots, and not at " + wrong);
            check("a face lies at the bottom, as large as it was reckoned", () -> s > 250 && w == 0);
            check("the seven bells hang on it, and the same seven on the wall it becomes, each sign once", () -> IntStream.range(0, 7).allMatch(i -> {
                for (int f = 0; f < 2; f++) {
                    BlockPos b = bell(f, i);
                    deep.getChunk(b);
                    if (!deep.getBlockState(b).isOf(DeepThings.LULLABY_BELL) || deep.getBlockState(b).get(BottomBlocks.LullabyBell.SIGN) != i) {
                        return false;
                    }
                }
                return true;
            }));
        });
    }

    /** Whether the middle of the lid she sits on bears one. */
    private static boolean bears() {
        return deep.getBlockState(Frame.block(ocean, Frame.FACE, (int)Frame.U, (int)Frame.V, (int)Math.round(Frame.TOP) - 1)).isOf(DeepThings.BEARS);
    }

    // ---- she sits there
    private static void sits(MinecraftServer server) {
        until("two lids lie over his eyes, and she sits on one", 200, () -> all(LidEntity.class, 90.0).size() == 2 && all(InsomniaEntity.class, 90.0).size() == 1);
        after(5, () -> {
            // as it is left when everybody wakes with the lid wide open
            all(LidEntity.class, 90.0).stream().filter(l -> !l.other()).forEach(LidEntity::discard);
            com.windykindy49.dreamrift.deep.vigil.Lids.lay(deep, ocean, Frame.FACE, 0.0, 1.0);
            check("an open lid bears nobody", () -> !bears());
        });
        until("a lid that was left open bears one again when somebody comes back", 200, () -> all(LidEntity.class, 90.0).size() == 2 && bears());
        after(1, () -> {
            InsomniaEntity e = she();
            check("all her eyes are open", () -> e.awake() == 100 && e.state() == Rig.SITS);
            check("she sits on the lid of the nearer eye", () -> e.middle().distanceTo(Frame.middle(ocean, Frame.FACE)) < 14.0);
            check("one can stand on a lid that is shut", DevDeep10::bears);
            holds(new ItemStack(Items.STICK));
            n = 0;
        });
        for (int i = 0; i < 12; i++) {
            after(10, DevDeep10::stares);
        }
        after(1, () -> check("she looks at whoever is there, and does not begin", () -> Vigil.of(ocean) == null && she().awake() == 100 && she().looks() == p && p.getHealth() == p.getMaxHealth()));
        after(1, () -> {
            holds(new ItemStack(Items.LANTERN));
            n = 0;
        });
        until("a light in one of them shuts it", 400, () -> {
            stares();
            return she().awake() == 99;
        });
        after(1, () -> check("at that she only stirs", () -> Vigil.of(ocean) == null));
        until("and in a second one: it begins", 400, () -> {
            stares();
            return Vigil.of(ocean) != null;
        });
        after(1, () -> {
            v = Vigil.of(ocean);
            check("two of the hundred are shut, the first and the second", () -> she().awake() == 98 && v.awake() == 98);
        });
    }

    // ---- what she does, and what one does
    private static void fights(MinecraftServer server) {
        after(60, () -> {
            holds(ItemStack.EMPTY);
            calmly(Rig.HOLDS);
            lid = v.open();
        });
        after(80, () -> {
            note("in four seconds the lid went up from " + lid + " to " + v.open() + " hundredths");
            check("while she holds it the lid goes up", () -> v.open() > lid + 3.0F && v.open() < lid + 12.0F);
            check("and it is seen on his face", () -> all(LidEntity.class, 90.0).stream().filter(l -> !l.other()).anyMatch(l -> Math.abs(l.target() - v.open() / 100.0F) < 0.03F));
            lid = v.open();
            she().timeUntilRegen = 0;
            she().damage(p.getDamageSources().playerAttack(p), Vigil.SHAKES);
            check("a hard blow drives her off it", () -> v.state() == Rig.RISES && v.open() < lid);
            lid = v.open();
        });
        after(25, () -> check("while nobody holds it it sinks", () -> v.open() < lid));
        // the gust
        after(1, () -> {
            calmly(Rig.FLIES);
            go(she().middle().add(0.0, 1.0, 9.0));
            v.attack(deep, p, Rig.GUST);
            was = p.getHealth();
        });
        until("a gust of her wings carries one off", 60, () -> p.getVelocity().length() > 0.5);
        after(1, () -> {
            check("and hurts a little", () -> p.getHealth() < was);
            // the stare
            calmly(Rig.FLIES);
            go(before(Frame.FACE, 8.0));
            v.attack(deep, p, Rig.GAZE);
            was = p.getHealth();
        });
        until("all the eyes of a wing look at one, and it is hot there", Rig.GAZE_LASTS + 10, () -> p.getHealth() < was - 2.0F);
        after(1, () -> {
            calmly(Rig.FLIES);
            v.attack(deep, p, Rig.GAZE);
            was = p.getHealth();
        });
        after(Rig.STRIKES - 4, () -> go(p.getPos().add(6.0, 0.0, 0.0)));
        after(14, () -> {
            check("whoever goes aside in time is spared", () -> p.getHealth() == was);
            calmly(Rig.FLIES);
            v.attack(deep, p, Rig.THINKS);
        });
        until("thoughts come out of her head", 60, () -> all(ThoughtEntity.class, 80.0).size() >= 3);
        after(20, () -> {
            v.does(Rig.HOLDS);
            holds(new ItemStack(Items.LANTERN));
        });
        until("they are put to sleep by a light as well", 500, () -> {
            v.open(20.0F);
            all(ThoughtEntity.class, 80.0).stream().filter(t -> !t.sleeps()).min(java.util.Comparator.comparingDouble(t -> t.squaredDistanceTo(p))).ifPresent(t -> eyes(p, t.getPos().add(0.0, 0.35, 0.0)));
            return all(ThoughtEntity.class, 80.0).stream().anyMatch(ThoughtEntity::sleeps);
        });
        after(1, () -> {
            all(ThoughtEntity.class, 90.0).forEach(Entity::discard);
            holds(ItemStack.EMPTY);
            calmly(Rig.FLIES);
            go(Frame.middle(ocean, Frame.FACE).add(0.0, 6.0, 4.0));
            v.attack(deep, p, Rig.DUST);
            was = p.getHealth();
        });
        until("what falls from her wings slows one down", 200, () -> {
            v.open(20.0F);
            return p.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOWNESS);
        });
        // a photograph
        after(1, () -> {
            calmly(Rig.HOLDS);
            go(before(Frame.FACE, 12.0));
        });
        until("she comes back to her lid", 200, () -> {
            v.open(20.0F);
            return she().squaredDistanceTo(p) < 24.0 * 24.0;
        });
        after(1, () -> {
            calmly(Rig.HOLDS);
            ItemStack photo = new ItemStack(DeepThings.PHOTO);
            photo.getOrCreateNbt().putInt("Photo", 1);
            photo.getOrCreateNbt().putInt("Holds", Memory.NUMBERS | Memory.COLOURS);
            holds(photo);
            n = 0;
            stares();
            int then = she().awake();
            note("she is " + she().distanceTo(p) + " blocks off, and " + then + " of her eyes are open");
            boolean looks = Vigil.photo(p, photo);
            note("she looks: " + looks + ", and then " + she().awake() + " are open; the photograph: " + photo.getNbt() + ", state " + v.state());
            check("shown a photograph she cannot help looking", () -> looks && she().awake() == then - Vigil.PHOTO_SHUTS - 2 * Vigil.PHOTO_MORE);
            check("and it is white after that", () -> photo.getNbt().getInt("Faded") >= Diver.PHOTO_HOLDS && done(server, "deep/photo_shown"));
            int now = she().awake();
            check("at a white one there is nothing to look at", () -> Vigil.photo(p, photo) && she().awake() == now);
        });
        // the lullaby
        after(1, () -> {
            holds(ItemStack.EMPTY);
            calmly(Rig.HOLDS);
            v.open(60.0F);
            ring(Frame.FACE, 0);
            check("a right bell brings the lid down a little", () -> Math.abs(v.open() - 60.0F + Vigil.BELL_LOWERS) < 0.01F && Lullaby.on(ocean) == 1);
            ring(Frame.FACE, 4);
            check("a wrong one sends it up, and the tune is begun anew", () -> Math.abs(v.open() - 60.0F) < 0.01F && Lullaby.on(ocean) == 0);
        });
        for (int i = 0; i < 7; i++) {
            int k = i;
            after(9, () -> {
                calmly(v.state() == Rig.DREAMS ? Rig.DREAMS : Rig.HOLDS);
                v.open(60.0F);
                ring(Frame.FACE, k);
            });
        }
        after(1, () -> {
            check("rung in the order in which one came down they put her to sleep", () -> v.state() == Rig.DREAMS);
            lid = v.open();
        });
        after(Vigil.SONG_LASTS / 2, () -> {
            note("while she sleeps the lid came down from " + lid + " to " + v.open() + " in " + Vigil.SONG_LASTS / 2 + " ticks");
            check("and meanwhile the lid comes down", () -> v.open() < lid - Vigil.SONG_LOWERS * 0.35F);
        });
    }

    // ---- from one place to the next
    private static void turns(MinecraftServer server) {
        after(1, () -> {
            calmly(Rig.FLIES);
            HEARD.clear();
            v.shuts(deep, she().awake() - Vigil.TURNS_AT);
        });
        until("with sixty-five left she gives a start", 20, () -> v.state() == Rig.STARTLED);
        until("he turns his head, and one is before a wall that is his face", 600, () -> v.frame() == Frame.WALL && Frame.at(ocean, p.getX()) == Frame.WALL);
        DevDeepDoor.there(2);
        until("his lids are there too, and she", 200, () -> all(LidEntity.class, 90.0).stream().filter(l -> l.frame() == Frame.WALL).count() == 2 && she() != null && she().squaredDistanceTo(p) < 90.0 * 90.0);
        after(1, () -> {
            check("one hangs there in the water, before the lashes, with nothing in one's way", () -> deep.getBlockState(p.getBlockPos()).isAir() && Deep.wet(deep, p.getBlockPos()));
            check("she has sixty-five eyes yet", () -> she().awake() == Vigil.TURNS_AT);
            well();
        });
        until("a tear runs out of the corner of his eye", Vigil.TEARS + 100, () -> {
            v.open(20.0F);
            well();
            return !all(TearEntity.class, 120.0).isEmpty();
        });
        until("it swells before it runs", 200, () -> {
            v.open(20.0F);
            return all(TearEntity.class, 120.0).stream().anyMatch(t -> t.full() > 0.95F);
        });
        after(1, () -> {
            calmly(Rig.FLIES);
            Diver.of(p).memory = 40.0F;
            p.setHealth(8.0F);
            TearEntity t = all(TearEntity.class, 120.0).get(0);
            go(t.getPos().add(0.0, 0.4, 0.0));
        });
        until("whoever it goes over remembers more, and is the better for it", 40, () -> Diver.of(p).memory > 60.0F && p.getHealth() > 12.0F);
        after(1, () -> {
            go(before(Frame.WALL, 14.0));
            calmly(Rig.FLIES);
            ring(Frame.WALL, 0);
            check("the bells play there as well", () -> Lullaby.on(ocean) == 1);
            HEARD.clear();
            DevDeepDoor.heard(p);
            v.shuts(deep, she().awake() - Vigil.ENTERS_AT);
        });
        until("with thirty left she goes in under the lid, and one after her", 700, () -> v.frame() == Frame.WITHIN && Frame.at(ocean, p.getX()) == Frame.WITHIN);
        DevDeepDoor.there(2);
        until("there is a round room there", 200, () -> !all(WithinEntity.class, 90.0).isEmpty());
        until("and in its window one sees who is asleep", 100, () -> {
            HEARD.addAll(DevDeepDoor.heard(p));
            v.open(40.0F);
            well();
            return HEARD.contains("packet dreamrift:deep_sleepers");
        });
        after(1, () -> {
            Vec3d c = Frame.middle(ocean, Frame.WITHIN);
            int shut = 0, open = 0;
            for (int i = 0; i < 400; i++) {
                double u = Math.acos(1.0 - 2.0 * (i + 0.5) / 400.0), a = i * 2.39996;
                Vec3d way = new Vec3d(Math.sin(u) * Math.cos(a), Math.cos(u), Math.sin(u) * Math.sin(a));
                boolean stops = false;
                for (double r = Frame.EYE_R - 3.0; r < Frame.EYE_R + 5.0 && !stops; r += 0.5) {
                    BlockPos b = BlockPos.ofFloored(c.add(way.multiply(r)));
                    stops = !deep.getBlockState(b).getCollisionShape(deep, b).isEmpty();
                }
                shut += stops ? 1 : 0;
                open += stops ? 0 : 1;
            }
            int o = open;
            note("the eye is whole at " + shut + " of 400 spots");
            check("nobody falls out of it", () -> o == 0);
        });
    }

    // ---- the end
    private static void ends(MinecraftServer server) {
        after(1, () -> {
            well();
            holds(new ItemStack(Items.LANTERN));
            calmly(Rig.FLIES);
            v.open(40.0F);
            ThoughtEntity one = DeepThings.THOUGHT.create(deep);
            one.of(3, p);
            one.refreshPositionAndAngles(p.getX() + 3.0, p.getY() + 1.0, p.getZ(), 0.0F, 0.0F);
            deep.spawnEntity(one);
            v.shuts(deep, she().awake());
        });
        until("with none left there are only her own two", 20, () -> v.state() == Rig.LAST);
        after(2, () -> check("and her thoughts have shut their eyes, too", () -> all(ThoughtEntity.class, 90.0).stream().allMatch(ThoughtEntity::sleeps)));
        after(98, () -> {
            check("a light only keeps her awake", () -> v.state() == Rig.LAST && she().calms() == 0.0F);
            check("nobody has been hurt meanwhile", () -> p.getHealth() == p.getMaxHealth());
            was = v.open();
            holds(ItemStack.EMPTY);
            ocean.calm = false;
            // (another sitting may have had the better of her with this one: here it is the first time)
            com.windykindy49.dreamrift.core.DreamerState.of(p).memory.remove("keepsake.insomnia");
            level = p.totalExperience;
            HEARD.clear();
            DevDeepDoor.heard(p);
            p.getStatHandler().setStat(p, Stats.CUSTOM.getOrCreateStat(Stats.TIME_SINCE_REST), 90000);
        });
        until("one puts it out and lies still, and she folds her wings", Vigil.STILL + 80, () -> v.state() == Rig.FOLDS);
        until("he sleeps soundly", 600, () -> {
            HEARD.addAll(DevDeepDoor.heard(p));
            return ocean.calm;
        });
        after(2, () -> {
            HEARD.addAll(DevDeepDoor.heard(p));
            check("one is by his face again", () -> Frame.at(ocean, p.getX()) == Frame.FACE && SleepManager.isAsleep(p));
            check("she is gone, and nothing of hers is left", () -> all(InsomniaEntity.class, 150.0).isEmpty() && all(ThoughtEntity.class, 150.0).isEmpty() && Vigil.of(ocean) == null);
            tins = has(DeepThings.TIN);
            check("she is given to one's dream as any trophy is, and a second one stays in the hand", () -> {
                com.windykindy49.dreamrift.core.Dreamer d = com.windykindy49.dreamrift.core.DreamerState.of(p);
                d.known.remove("trophy.dreamrift:deep_insomnia");
                ItemStack two = new ItemStack(DeepThings.FOLDED_ITEM, 2);
                holds(two);
                two.use(p.getWorld(), p, Hand.MAIN_HAND);
                boolean given = two.getCount() == 1 && d.known.contains("trophy.dreamrift:deep_insomnia");
                two.use(p.getWorld(), p, Hand.MAIN_HAND);
                holds(ItemStack.EMPTY);
                return given && two.getCount() == 1;
            });
            check("one has the gift of the layer, and knows more", () -> Diver.of(p).gift(Sleeper.LAYER) && p.totalExperience >= level + 400 && done(server, "deep/insomnia") && done(server, "deep/gift_6"));
            check("a warm wind blows over all the world", () -> HEARD.contains("packet dreamrift:deep_warm"));
            check("and nobody owes a night's sleep any more", () -> p.getStatHandler().getStat(Stats.CUSTOM.getOrCreateStat(Stats.TIME_SINCE_REST)) == 0);
            check("the corners of his mouth begin to go up", () -> Smile.goes(ocean));
        });
        until("and after a while he smiles", 400, () -> !Smile.goes(ocean));
        until("she does not come back of herself", 1, () -> true);
        after(118, () -> {
            // (the pockets are full of what the other sittings have left in them: what has no room there lies at one's feet, and is not lost)
            note("the tin: " + tins + " and " + lies(DeepThings.TIN) + " at one's feet; she: " + has(DeepThings.FOLDED_ITEM) + " and " + lies(DeepThings.FOLDED_ITEM));
            check("one has her folded, and a tin on a thread", () -> has(DeepThings.FOLDED_ITEM) + lies(DeepThings.FOLDED_ITEM) == 1 && tins + lies(DeepThings.TIN) == 1);
        });
        after(2, () -> check("nobody sits on the lid any more", () -> all(InsomniaEntity.class, 150.0).isEmpty() && all(LidEntity.class, 90.0).stream().allMatch(l -> l.target() == 0.0F)));
    }

    // ---- once more, and the other way it can end
    private static void again(MinecraftServer server) {
        for (int i = 6; i >= 0; i--) {
            int k = i;
            after(9, () -> {
                go(before(Frame.FACE, 14.0));
                ring(Frame.FACE, k);
            });
        }
        after(1, () -> {
            v = Vigil.of(ocean);
            check("rung backwards the lullaby calls her", () -> v != null && v.state() == Rig.COMES);
        });
        until("she comes from far, with all her eyes open", 200, () -> v.state() != Rig.COMES && she().awake() == 100);
        after(1, () -> {
            v.does(Rig.HOLDS);
            v.open(99.7F);
            p.getInventory().clear();
            p.getInventory().insertStack(new ItemStack(DeepThings.SCRAP, 4));
            p.getInventory().insertStack(new ItemStack(DeepThings.PEARL, 1));
            Diver.of(p).deeds &= ~(1 << White.LAYER);
            HEARD.clear();
        });
        until("the lid is open altogether, and everybody wakes", 200, () -> !SleepManager.isAsleep(p));
        after(2, () -> {
            check("what was gathered stays at the bottom", () -> has(DeepThings.SCRAP) == 0 && has(DeepThings.PEARL) == 0);
            check("he does not sleep soundly any more", () -> !ocean.calm && Vigil.of(ocean) == null);
            check("up there the dawns are not to be relied upon", () -> Dawns.left() == Dawns.FALSE);
            check("there is a deed for that as well, and the ferrywoman will ask", () -> done(server, "deep/wide_awake") && (Diver.of(p).talk & Ferry.WOKE) != 0);
        });
    }

    // ---- what the waking world has of it
    private static void dawns(MinecraftServer server) {
        after(1, () -> {
            ServerWorld ow = DevDeepDoor.overworld();
            cycle = ow.getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE);
            day = ow.getTimeOfDay();
            ow.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(true, server);
            long from = day / 24000L * 24000L;
            ow.setTimeOfDay(from + 22000L);
            int back = 0, steps = 0;
            boolean falls = false;
            long now = ow.getTimeOfDay();
            while (now < from + 24000L && steps++ < 9000) {
                // as the game itself lets a tick go by
                ow.setTimeOfDay(ow.getTimeOfDay() + 1L);
                Dawns.tick(ow);
                boolean down = ow.getTimeOfDay() < now;
                back += down && !falls ? 1 : 0;
                falls = down;
                now = ow.getTimeOfDay();
            }
            int b = back, s = steps;
            note("the dawn went back " + back + " times, and it was day after " + steps + " ticks");
            check("the dawn begins, goes back, begins again, goes back; and then it is day", () -> b == Dawns.FALSE && Dawns.left() == 0 && s < 9000);
            ow.setTimeOfDay(day);
            ow.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(cycle, server);
        });
    }
}
