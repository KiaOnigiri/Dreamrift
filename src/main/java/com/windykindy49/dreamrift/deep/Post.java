package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.deep.block.BottomBlocks;
import com.windykindy49.dreamrift.deep.entity.StatueEntity;
import com.windykindy49.dreamrift.deep.entity.TrainEntity;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.StatType;
import net.minecraft.stat.Stats;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

/**
 * The letters of the white plain. Four of them lie about there, with something about somebody on them instead of a name, for four who stand and wait. Whoever has their letter remembers who they are, and
 * gets into the train. The fifth is for the one who has brought all the others and never had any himself; and he has one more in his bag, and that is for whoever stands before him.
 */
public final class Post {
    public static final int GIRL = 0, FISHER = 1, WOMAN = 2, LAMPLIGHTER = 3, POSTMAN = 4, SELF = 5;
    private static final int FOUR = 15, ALL = 63;
    /** How long after the last letter has been read the train begins to move, in ticks. */
    public static final int LEAVES = 160;

    private Post() {
    }

    // ---- letters as things
    public static ItemStack letter(int who) {
        ItemStack s = new ItemStack(DeepThings.ADDRESSED);
        s.getOrCreateNbt().putInt("Who", who);
        return s;
    }

    /** Whom it is for, or -1. */
    public static int who(ItemStack s) {
        return s.isOf(DeepThings.ADDRESSED) && s.hasNbt() ? s.getNbt().getInt("Who") : -1;
    }

    public static boolean given(Ocean ocean, int who) {
        return (ocean.post >> who & 1) != 0;
    }

    private static boolean carried(ServerWorld deep, Ocean ocean, int who) {
        for (ServerPlayerEntity p : Deep.company(deep, ocean)) {
            PlayerInventory inv = p.getInventory();
            for (int i = 0; i < inv.size(); i++) {
                if (who(inv.getStack(i)) == who) {
                    return true;
                }
            }
        }
        return false;
    }

    public static BlockPos spot(Ocean ocean, int who) {
        int[] at = White.LETTERS[who];
        return new BlockPos(ocean.x() + at[0], who == LAMPLIGHTER ? White.TOP + 2 : White.TOP + 1, ocean.z() + at[1]);
    }

    public static BlockPos box(Ocean ocean) {
        return new BlockPos(ocean.x() + White.BOX_X, White.TOP + 2, ocean.z() + White.BOX_Z);
    }

    // ---- what stands there
    /** Seconds there: who waits is there, what lies about for them lies there unless somebody carries it, and as long as somebody waits, so does the train. */
    static void settled(ServerWorld deep, Ocean ocean) {
        if (ocean.gone) {
            // (whoever read their letter far from the halt has seen no train off: what stands there in its stead is to go all the same)
            if (rails(deep, ocean)) {
                TrainEntity.bears(deep, ocean, false);
            }
            return;
        }
        for (int who = 0; who < 4; who++) {
            BlockPos at = spot(ocean, who);
            if (!Ground.lies(deep, at.getX() >> 4, at.getZ() >> 4)) {
                continue;
            }
            boolean lies = deep.getBlockState(at).isOf(DeepThings.ENVELOPE), ought = !given(ocean, who) && !carried(deep, ocean, who);
            if (lies != ought) {
                deep.setBlockState(at, ought ? DeepThings.ENVELOPE.getDefaultState().with(BottomBlocks.Envelope.WHO, who).with(Properties.HORIZONTAL_FACING, Direction.fromHorizontal(who)) : Blocks.CAVE_AIR.getDefaultState());
            }
        }
        BlockPos box = box(ocean);
        BlockState is = Ground.lies(deep, box.getX() >> 4, box.getZ() >> 4) ? deep.getBlockState(box) : null;
        if (is != null && is.isOf(DeepThings.MAILBOX)) {
            boolean ought = boxed(deep, ocean) >= 0;
            if (is.get(BottomBlocks.Mailbox.FULL) != ought) {
                deep.setBlockState(box, is.with(BottomBlocks.Mailbox.FULL, ought));
                if (ought) {
                    deep.playSound(null, box, DeepSounds.MAILBOX, SoundCategory.BLOCKS, 1.4F, 1.0F);
                }
            }
        }
        for (int who = 0; who <= SELF; who++) {
            int w = who;
            int[] at = White.STAND[who];
            BlockPos p = new BlockPos(ocean.x() + at[0], White.TOP + 1, ocean.z() + at[1]);
            if (given(ocean, who) || !DeepLife.there(deep, p)) {
                continue;
            }
            List<StatueEntity> all = deep.getEntitiesByClass(StatueEntity.class, new Box(p).expand(90.0, 12.0, 90.0), s -> !s.isRemoved() && s.who() == w);
            if (all.isEmpty()) {
                StatueEntity s = DeepThings.STATUE.create(deep);
                s.stand(who, ocean, at[0] + 0.5, at[1] + 0.5, at[2]);
                deep.spawnEntity(s);
            }
        }
        if (given(ocean, LAMPLIGHTER)) {
            // the third of the lamps burns again
            BlockPos lamp = White.dark(ocean);
            if (Ground.lies(deep, lamp.getX() >> 4, lamp.getZ() >> 4) && deep.getBlockState(lamp).isOf(Blocks.TINTED_GLASS)) {
                deep.setBlockState(lamp, DeepThings.LAMP.getDefaultState());
                deep.playSound(null, lamp, net.minecraft.sound.SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 0.9F, 0.8F);
            }
        }
        BlockPos rails = new BlockPos(ocean.x() + TrainEntity.STANDS, White.TOP + 1, ocean.z() + White.RAILS);
        if (rails(deep, ocean) && deep.getEntitiesByClass(TrainEntity.class, new Box(rails).expand(60.0, 12.0, 12.0), t -> !t.isRemoved()).isEmpty()) {
            TrainEntity t = DeepThings.TRAIN.create(deep);
            t.refreshPositionAndAngles(rails.getX() + 0.5, White.TOP + 1, rails.getZ() + 0.5, -90.0F, 0.0F);
            t.aboard(ocean.post & 31);
            deep.spawnEntity(t);
            TrainEntity.bears(deep, ocean, true);
            if (given(ocean, SELF)) {
                t.leaves(LEAVES);                                            // (it was about to go when everybody woke)
            }
        }
    }

    /**
     * Whose letter lies in the box, or -1: the postman's, once the four have theirs; and after him one's own, as long as nobody has it on them and it has not been read. Whoever wakes with it unread takes it home,
     * and from there nothing brings it back.
     */
    private static int boxed(ServerWorld deep, Ocean ocean) {
        int who = (ocean.post & FOUR) != FOUR ? -1 : !given(ocean, POSTMAN) ? POSTMAN : !given(ocean, SELF) ? SELF : -1;
        return who < 0 || carried(deep, ocean, who) ? -1 : who;
    }

    /** Whether the ground lies there where the train stands: what it is made of when one runs against it reaches fifteen blocks to either side. */
    private static boolean rails(ServerWorld deep, Ocean ocean) {
        BlockPos rails = new BlockPos(ocean.x() + TrainEntity.STANDS, White.TOP + 1, ocean.z() + White.RAILS);
        return DeepLife.there(deep, rails) && DeepLife.there(deep, rails.west(16)) && DeepLife.there(deep, rails.east(16));
    }

    private static TrainEntity train(ServerWorld deep, Ocean ocean) {
        BlockPos rails = new BlockPos(ocean.x() + TrainEntity.STANDS, White.TOP + 1, ocean.z() + White.RAILS);
        List<TrainEntity> all = deep.getEntitiesByClass(TrainEntity.class, new Box(rails).expand(60.0, 12.0, 12.0), t -> !t.isRemoved());
        return all.isEmpty() ? null : all.get(0);
    }

    // ---- what one does
    /** Picked up out of the snow. */
    public static void pick(ServerPlayerEntity player, BlockPos pos, int who) {
        player.getWorld().setBlockState(pos, Blocks.CAVE_AIR.getDefaultState());
        player.getWorld().playSound(null, pos, DeepSounds.LETTER, SoundCategory.PLAYERS, 0.9F, 1.0F);
        player.getInventory().offerOrDrop(letter(who));
        Diver.log(player, "deep_white");
    }

    public static void box(ServerPlayerEntity player, BlockPos pos, BlockState state) {
        player.getWorld().playSound(null, pos, DeepSounds.MAILBOX, SoundCategory.BLOCKS, 0.9F, state.get(BottomBlocks.Mailbox.FULL) ? 1.0F : 1.15F);
        if (state.get(BottomBlocks.Mailbox.FULL)) {
            Ocean ocean = Deep.is(player.getWorld()) ? Ocean.at(player.getX()) : null;
            player.getWorld().setBlockState(pos, state.with(BottomBlocks.Mailbox.FULL, false));
            player.getInventory().offerOrDrop(ocean != null && given(ocean, POSTMAN) ? own(player) : letter(POSTMAN));
        }
    }

    /** Held out to one of those who wait. True if it was theirs. */
    public static boolean give(ServerPlayerEntity player, StatueEntity to, ItemStack letter) {
        Ocean ocean = Ocean.at(to.getX());
        ServerWorld deep = player.getServerWorld();
        int who = who(letter);
        if (ocean == null || who < 0 || given(ocean, to.who())) {
            return false;
        }
        if (who != to.who()) {
            to.no();
            return false;
        }
        letter.decrement(1);
        ocean.post |= 1 << who;
        Ocean.dirty();
        to.remembers();
        Diver.log(player, "deep_white");
        DeepDeeds.give(player, "letter");
        TrainEntity train = train(deep, ocean);
        if (train != null) {
            train.boards(who);
        }
        if (who == LAMPLIGHTER) {
            // what he has to do is done: his light he leaves to those who have farther to go
            for (ServerPlayerEntity p : Deep.company(deep, ocean)) {
                if (p.squaredDistanceTo(to) < 64.0 * 64.0) {
                    p.getInventory().offerOrDrop(new ItemStack(Items.LANTERN));
                }
            }
        }
        if (who == POSTMAN) {
            // he feels about in his bag, and there is one left
            for (ServerPlayerEntity p : Deep.company(deep, ocean)) {
                if (p.squaredDistanceTo(to) < 64.0 * 64.0) {
                    p.getInventory().offerOrDrop(own(p));
                    deep.playSound(null, p.getBlockPos(), DeepSounds.LETTER, SoundCategory.PLAYERS, 0.9F, 0.9F);
                }
            }
        }
        return true;
    }

    /** The letter to oneself: what one has done in this world, as the game has counted it. */
    public static ItemStack own(ServerPlayerEntity player) {
        ItemStack s = letter(SELF);
        NbtCompound n = s.getOrCreateNbt();
        n.putString("Name", player.getGameProfile().getName());
        n.putInt("Days", (int)(count(player, Stats.PLAY_TIME) / 24000));
        n.putInt("Slept", com.windykindy49.dreamrift.core.DreamerState.of(player).fullSleeps + count(player, Stats.SLEEP_IN_BED));
        n.putInt("Walked", (count(player, Stats.WALK_ONE_CM) + count(player, Stats.SPRINT_ONE_CM) + count(player, Stats.CROUCH_ONE_CM)) / 100000);
        n.putInt("Died", count(player, Stats.DEATHS));
        n.putInt("Fish", count(player, Stats.FISH_CAUGHT));
        n.putInt("Bred", count(player, Stats.ANIMALS_BRED));
        n.putInt("Jumped", count(player, Stats.JUMP));
        n.putInt("Bread", player.getStatHandler().getStat(Stats.USED, Items.BREAD));
        return s;
    }

    private static int count(ServerPlayerEntity player, Identifier what) {
        return player.getStatHandler().getStat(Stats.CUSTOM, what);
    }

    /** Whoever has read what they wrote to themselves is ready: so is the train. */
    public static void read(ServerPlayerEntity player) {
        Ocean ocean = Deep.is(player.getWorld()) ? Ocean.at(player.getX()) : null;
        if (ocean == null || ocean.gone || !given(ocean, POSTMAN) || given(ocean, SELF)) {
            return;
        }
        ocean.post |= 1 << SELF;
        Ocean.dirty();
        ServerWorld deep = player.getServerWorld();
        for (StatueEntity s : deep.getEntitiesByClass(StatueEntity.class, player.getBoundingBox().expand(140.0), s -> s.who() == SELF)) {
            s.remembers();
        }
        TrainEntity train = train(deep, ocean);
        if (train != null) {
            train.leaves(LEAVES);
        } else {
            left(deep, ocean);
        }
    }

    /** It has gone into the white. Nobody waits there any more; and whoever has seen them off has what the layer gives. */
    public static void left(ServerWorld deep, Ocean ocean) {
        if (ocean.gone) {
            return;
        }
        ocean.gone = true;
        ocean.post = ALL;
        Ocean.dirty();
        for (ServerPlayerEntity p : Deep.company(deep, ocean)) {
            if (Deep.layer(p.getY()) == White.LAYER) {
                Diver.log(p, "deep_white");
                Diver.of(p).done(p, White.LAYER);
            }
        }
    }
}
