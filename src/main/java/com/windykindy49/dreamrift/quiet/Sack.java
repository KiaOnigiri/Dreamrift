package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.core.Compat;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.SandmanEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * The sack of the Sandman. He who puts everybody to sleep has never been put to sleep himself; but when somebody sits down on such a chair beside him he does so too, only for a moment, and is gone. It is not he who has to be
 * watched over then: nothing wakes him. It is what he sleeps on.
 */
public final class Sack extends Thing {
    /** What goes with every spoon, with a gust of wind, and with a drop of water; and what a second of heaping it up brings back. */
    public static double LOAD = 8.0, BLOWN = 5.0, WET = 4.0, HEAPED = 0.7;
    /** What he pays in dreams at the least, and how much more for a sack from which nothing is gone; and for how long he asks less at his stall of whoever has watched over him, in ticks. */
    public static int DREAMS = 10, AND_DREAMS = 22, FAVOUR = 168000;
    /** How many of his dreams are due to somebody still. */
    static final String DUE = "sand_due";
    /** By how much less, as a part of the price. */
    public static double CHEAPER = 0.25;
    private final Direction side;
    private int hands;

    private Sack(ServerWorld from, SandmanEntity whose) {
        super(whose.getUuid(), from, whose.getBlockPos());
        this.side = Direction.fromRotation(whose.bodyYaw);
        this.name = whose.getDisplayName().copy();
    }

    /** He himself, somewhere by the chair, with nobody he is dealing with; not he who keeps a stall. */
    static Sack by(ServerWorld world, BlockPos chair, ServerPlayerEntity who) {
        for (SandmanEntity s : world.getEntitiesByClass(SandmanEntity.class, new Box(chair).expand(BY + 1.6, 2.0, BY + 1.6), s -> s.isAlive() && s.isOnGround() && !s.keepsStall() && !s.tradesLost() && !s.hasCustomer())) {
            if (!Compat.guarded(world, s.getBlockPos(), who)) {
                return new Sack(world, s);
            }
        }
        return null;
    }

    @Override
    int stage() {
        return 2;
    }

    @Override
    Hours.Night night() {
        return Hours.Night.SACK;
    }

    private void says(ServerWorld from, ServerPlayerEntity to, String what) {
        from.playSound(null, this.home, com.windykindy49.dreamrift.registry.ModSounds.SANDMAN_NO, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        to.sendMessage(Text.translatable("chat.type.text", this.name, Text.translatable("quiet.dreamrift." + what + ".sandman")), false);
    }

    @Override
    void declines(ServerWorld from, ServerPlayerEntity who) {
        this.says(from, who, "not_yet");
    }

    @Override
    void enough(ServerWorld from, ServerPlayerEntity who) {
        this.says(from, who, "enough");
    }

    @Override
    void begins(ServerWorld from) {
        if (from.getEntity(this.id) instanceof SandmanEntity s) {
            s.naps(true);
            from.playSound(null, this.home, QuietThings.STIRS, SoundCategory.NEUTRAL, 0.8F, 0.8F);
        }
    }

    @Override
    boolean still(ServerWorld from) {
        return from.getEntity(this.id) instanceof SandmanEntity s ? s.isAlive() : !from.shouldTickEntity(this.home);
    }

    @Override
    void keep(ServerWorld from) {
        if (from.getEntity(this.id) instanceof SandmanEntity s) {
            s.naps(true);
        }
    }

    /** Whoever has watched over it is paid out of it, into the pockets they have where he is at home; and he does not forget them for a week. */
    @Override
    void gives(ServerPlayerEntity to, Dreamer d) {
        NbtCompound own = Quiet.data(d);
        own.putInt(DUE, own.getInt(DUE) + Math.min(64, DREAMS + Math.round(AND_DREAMS * this.left())));
        own.putLong("favour", to.getServer().getOverworld().getTime() + FAVOUR);
        to.sendMessage(Text.translatable("chat.type.text", this.name, Text.translatable("quiet.dreamrift.thanks.sandman")), false);
    }

    /** What he pays is put there when they are awake again, and is written down till then: whatever dreams there are in those pockets when one wakes melt, as they do every morning. Where there is no room for it they have it in their hands. */
    static void pays(ServerPlayerEntity player) {
        Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
        int due = Quiet.peek(d).getInt(DUE);
        if (due <= 0 || SleepManager.isAsleep(player)) {
            return;
        }
        Quiet.data(d).remove(DUE);
        PlayerInventory dream = new PlayerInventory(player);
        dream.readNbt(d.dreamInventory);
        for (int left = due; left > 0; left -= 64) {
            ItemStack pay = new ItemStack(ModItems.DREAM, Math.min(64, left));
            dream.insertStack(pay);
            if (!pay.isEmpty()) {
                player.getInventory().offerOrDrop(pay);
            }
        }
        d.dreamInventory = dream.writeNbt(new NbtList());
        DreamerState.of(player.getServer()).markDirty();
    }

    /** If the sack is empty he starts up, sees it, and is gone. */
    @Override
    void leave(ServerWorld from, boolean well) {
        if (from.getEntity(this.id) instanceof SandmanEntity s) {
            s.naps(false);
            if (!well) {
                s.robbed();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ on the island

    @Override
    Direction side() {
        return this.side;
    }

    @Override
    void enter(ServerWorld into) {
        this.shows(into, WardEntity.SACK);
    }

    private void runs(double x, double y, double z, int many) {
        this.duty.world.spawnParticles(ModParticles.SAND_CLOUD, x, y, z, many, 0.2, 0.1, 0.2, 0.01);
    }

    private void loses(double much, int many) {
        Vec3d at = this.shown.getPos();
        this.calm = 0;
        this.lose(much);
        this.shown.stir();
        this.runs(at.x, at.y + 0.8, at.z, many);
    }

    @Override
    void bare(int by) {
        this.loses(BLOWN, 10);
        this.duty.world.playSound(null, this.duty.island.here, QuietMore.SAND_SCOOPED, SoundCategory.BLOCKS, 0.7F, 0.9F);
    }

    @Override
    public void struck() {
        this.loses(BLOWN, 10);
    }

    @Override
    boolean splashed(Vec3d at) {
        if (at.squaredDistanceTo(this.shown.getPos()) > 1.9 * 1.9) {
            return false;
        }
        this.loses(WET, 4);
        return true;
    }

    @Override
    ItemStack scooped() {
        if (this.has < 4.0F) {
            return ItemStack.EMPTY;
        }
        this.loses(LOAD, 6);
        return new ItemStack(QuietMore.SPOONFUL);
    }

    @Override
    Item tool(boolean full) {
        return full ? QuietMore.SPOON_FULL : QuietMore.SPOON;
    }

    @Override
    void tended(ServerPlayerEntity by, int ticks) {
        this.hands = 8;
        this.shown.tend(2);
        if (this.duty.pressed()) {
            return;
        }
        if (this.returns(by, QuietMore.SPOONFUL, ticks, LOAD)) {
            this.duty.world.playSound(null, this.duty.island.here, QuietMore.SAND_BACK, SoundCategory.BLOCKS, 0.9F, 0.95F + this.duty.world.random.nextFloat() * 0.1F);
            return;
        }
        this.lose(-HEAPED / 20.0);
        if (ticks % 30 == 5) {
            this.duty.world.playSound(null, this.duty.island.here, QuietMore.SAND_BACK, SoundCategory.BLOCKS, 0.35F, 0.85F);
        }
    }

    @Override
    void tick() {
        this.calm++;
        this.lifts(QuietMore.SPOONFUL);
        if (this.hands > 0) {
            this.hands--;
        } else {
            this.shown.tend(0);
        }
        this.shown.depth(this.left());
    }

    /** What he asks of whoever has watched over his sack of late, at his stall. */
    static void cheaper(ServerPlayerEntity player, net.minecraft.village.TradeOfferList goods) {
        if (Quiet.ON != 0 && Quiet.favoured(player)) {
            goods.forEach(o -> o.setSpecialPrice(-(int)Math.floor(o.getOriginalFirstBuyItem().getCount() * CHEAPER)));
        }
    }
}
