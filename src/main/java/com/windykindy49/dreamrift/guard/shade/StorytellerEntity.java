package com.windykindy49.dreamrift.guard.shade;

import com.windykindy49.dreamrift.core.Deeds;
import com.windykindy49.dreamrift.core.FirstDreamer;
import com.windykindy49.dreamrift.guard.Comer;
import com.windykindy49.dreamrift.guard.Dreamt;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.guard.Through;
import com.windykindy49.dreamrift.guard.night.Grounds;
import com.windykindy49.dreamrift.guard.night.SpindleEntity;
import com.windykindy49.dreamrift.quiet.QuietMore;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import com.windykindy49.dreamrift.quiet.Stripes;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillageGossipType;
import net.minecraft.world.World;

/**
 * What the teller of tales does. When an enemy comes within hearing the book opens and reads itself aloud, page after page; they come and sit down round it, as many as it has pages. Whoever has heard enough of it by
 * the end goes home. But if one of them is struck, everybody has heard that, and the story is over. In one night a story is good for as many as it has pages, whether they come all at once or one by one, and
 * wherever it is told.
 */
public class StorytellerEntity extends BlockEntity implements Dreamt {
    /** For how long it reads a page, in ticks. */
    public static int PAGE = 160;
    /** How many pages it reads of a book, and by that how many sit down at the most. */
    public static int MOST = 12;
    /** How far it is heard, in blocks. */
    public static double HEARS = 12.0;
    /** How often the voice begins anew, in ticks. */
    static final int BREATH = 44;
    /** For how many in a night one of them has a voice, whatever books are put on it. */
    public static int VOICE = 24;
    /** Whoever is not in their place after so many ticks sits down where they are. */
    private static final int WALKS = 140;
    /** Every so many ticks it sees to those who have been called. */
    private static final int LEADS = 5;

    /** Somebody's place, how long they have been on their way to it, whether they sit, and on which page they came. */
    private static final class Seat {
        private Vec3d at;
        private final int from;
        private int walks;
        private boolean sits;

        private Seat(Vec3d at, int from) {
            this.at = at;
            this.from = from;
        }
    }

    private ItemStack book = ItemStack.EMPTY;
    private UUID owner;
    private Tales.Story story = Tales.Story.NONE;
    // ---- of this moment
    private boolean telling, friendly, still, fresh;
    private int page, since;
    private double farther = 1.0;
    private final Map<MobEntity, Seat> seats = new LinkedHashMap<>();
    /** How many have sat before it, and in which night that was. */
    private int spent;
    private long spentIn = -1L;
    // ---- what whoever looks at it knows
    private int pages;
    private int[] listeners = new int[0];
    private String text = "";
    private boolean old;
    public StorytellerMotion motion;

    public StorytellerEntity(BlockPos pos, BlockState state) {
        super(ShadeGuards.STORYTELLER_ENTITY, pos, state);
    }

    // ---- what is kept
    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.containsUuid("Owner")) {
            this.owner = nbt.getUuid("Owner");
        }
        if (nbt.contains("Telling")) {
            // (as it is told to whoever looks on)
            this.telling = nbt.getBoolean("Telling");
            this.page = nbt.getInt("Page");
            this.pages = nbt.getInt("Pages");
            this.old = nbt.getBoolean("Old");
            this.text = nbt.getString("Text");
            this.listeners = nbt.getIntArray("Listeners");
        } else {
            this.holds(ItemStack.fromNbt(nbt.getCompound("Book")));
            this.spent = nbt.getInt("Spent");
            this.spentIn = nbt.contains("SpentIn") ? nbt.getLong("SpentIn") : -1L;
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        if (this.owner != null) {
            nbt.putUuid("Owner", this.owner);
        }
        this.writeWhatStays(nbt);
    }

    private NbtCompound writeWhatStays(NbtCompound nbt) {
        if (!this.book.isEmpty()) {
            nbt.put("Book", this.book.writeNbt(new NbtCompound()));
        }
        return this.writeVoice(nbt);
    }

    private NbtCompound writeVoice(NbtCompound nbt) {
        if (this.spent > 0) {
            nbt.putInt("Spent", this.spent);
            nbt.putLong("SpentIn", this.spentIn);
        }
        return nbt;
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        NbtCompound n = new NbtCompound();
        boolean old = this.oldStory();
        n.putBoolean("Telling", this.telling);
        n.putInt("Page", this.page);
        n.putInt("Pages", this.length());
        n.putBoolean("Old", old);
        if (this.telling && !old && this.page < this.story.pages().size()) {
            String s = this.story.pages().get(this.page).replaceAll("\\s+", " ").strip();
            n.putString("Text", s.length() > 200 ? s.substring(0, s.offsetByCodePoints(0, Math.min(180, s.codePointCount(0, s.length())))) : s);
        }
        n.putIntArray("Listeners", this.seats.entrySet().stream().filter(e -> e.getValue().sits).mapToInt(e -> e.getKey().getId()).toArray());
        return n;
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    private void tell() {
        if (this.world instanceof ServerWorld w) {
            w.getChunkManager().markForUpdate(this.pos);
        }
    }

    @Override
    public void markRemoved() {
        super.markRemoved();
        if (this.world instanceof ServerWorld w) {
            this.lets(w, null, false);
        }
    }

    // ---- the book on it
    private void holds(ItemStack what) {
        this.book = what;
        this.story = Tales.Story.of(what, Math.max(1, MOST));
        this.pages = this.length();
    }

    ItemStack book() {
        return this.book;
    }

    /** One that is only dreamt of has no book of its own: it tells the old story, the one everybody has in their dreams. */
    private boolean oldStory() {
        return this.book.isEmpty() && this.dreamt();
    }

    private int length() {
        return this.oldStory() ? FirstDreamer.PAGES : this.story.pages().size();
    }

    /** Puts a book on it. Says whether there is anything in it to tell. */
    boolean takes(ItemStack what) {
        if (Tales.Story.of(what, 1) == Tales.Story.NONE) {
            return false;
        }
        this.holds(what.copyWithCount(1));
        this.fresh = this.world instanceof ServerWorld w && this.places(w) > 0;
        this.markDirty();
        this.tell();
        return true;
    }

    /** Takes it off again. */
    ItemStack gives() {
        if (this.world instanceof ServerWorld w && this.telling) {
            this.breaks(w, null);
        }
        ItemStack was = this.book;
        this.holds(ItemStack.EMPTY);
        this.fresh = false;
        this.markDirty();
        this.tell();
        return was;
    }

    /** What has been taken up has its book with it, if it is that of one whose guards keep what they have; else the book lies beside it. (And one that has talked itself hoarse tonight is no less so for having been set down elsewhere.) */
    List<ItemStack> takenUp(List<ItemStack> all) {
        if (this.world instanceof ServerWorld w && this.voice(w) < VOICE) {
            for (ItemStack s : all) {
                if (s.isOf(ShadeGuards.STORYTELLER_ITEM)) {
                    BlockItem.setBlockEntityNbt(s, ShadeGuards.STORYTELLER_ENTITY, this.writeVoice(new NbtCompound()));
                }
            }
        }
        if (this.book.isEmpty()) {
            return all;
        }
        if (Grounds.keeps(this.world, this.owner)) {
            boolean kept = false;
            for (ItemStack s : all) {
                if (s.isOf(ShadeGuards.STORYTELLER_ITEM)) {
                    BlockItem.setBlockEntityNbt(s, ShadeGuards.STORYTELLER_ENTITY, this.writeWhatStays(new NbtCompound()));
                    kept = true;
                }
            }
            if (kept) {
                return all;
            }
            // (nothing is left of the stand itself, for something has gone off beside it: the book lies there none the less)
        }
        List<ItemStack> with = new ArrayList<>(all);
        with.add(this.book.copy());
        return with;
    }

    // ---- what it is told, and what one can ask of it
    void belongs(PlayerEntity p) {
        this.owner = p.getUuid();
        this.markDirty();
        this.stands();
    }

    private void stands() {
        Grounds.stands(this.world, this.pos, this.owner, ShadeGuards.STORYTELLER);
    }

    UUID owner() {
        return this.owner;
    }

    boolean dreamt() {
        return this.world != null && Grounds.dreamt(this.world, this.owner);
    }

    public boolean telling() {
        return this.telling;
    }

    public int page() {
        return this.page;
    }

    public int pages() {
        return this.pages;
    }

    /** Whether there is a place in its story yet tonight. */
    public boolean fresh() {
        return this.fresh;
    }

    /** What is on the page it reads; null if that is one of the old story. */
    public String text() {
        return this.old ? null : this.text;
    }

    /** By what number whoever looks on knows those who sit here. */
    public int[] listeners() {
        return this.listeners;
    }

    int sit() {
        return (int)this.seats.values().stream().filter(s -> s.sits).count();
    }

    int called() {
        return this.seats.size();
    }

    int signal() {
        return this.telling ? Math.min(15, this.page + 1) : 0;
    }

    /** The middle of the open book. */
    public Vec3d eyes() {
        return new Vec3d(this.pos.getX() + 0.5, this.pos.getY() + 1.05, this.pos.getZ() + 0.5);
    }

    /** Where the open book leans, a little before the back of its chair. */
    Vec3d leans() {
        Direction back = this.getCachedState().get(Storyteller.FACING).getOpposite();
        return new Vec3d(this.pos.getX() + 0.5 + back.getOffsetX() * 0.16, this.pos.getY() + 0.86, this.pos.getZ() + 0.5 + back.getOffsetZ() * 0.16);
    }

    // ------------------------------------------------------------------------------------------------ the tick

    static void tick(World world, BlockPos pos, BlockState state, StorytellerEntity e) {
        if (world instanceof ServerWorld w) {
            e.tick(w);
        }
    }

    /** Which story it has. */
    Tales.Story story() {
        return this.story;
    }

    /** For how many more there is a place just now. */
    private int places(ServerWorld w) {
        return this.oldStory() ? this.length() - this.seats.size() : Math.min(Tales.room(w, this.pos, this.story), this.voice(w) - this.seats.size());
    }

    /** For how many more its voice lasts tonight. (On an island it is one night till the watch is over.) */
    int voice(ServerWorld w) {
        return this.spentIn == night(w) ? Math.max(0, VOICE - this.spent) : VOICE;
    }

    private static long night(ServerWorld w) {
        return QuietWorld.is(w) ? -2L : Grounds.morning(w);
    }

    /** All who sit here have had their share of it. */
    private void speaks(ServerWorld w) {
        if (this.oldStory() || this.seats.isEmpty()) {
            return;
        }
        this.spent = (this.spentIn == night(w) ? this.spent : 0) + this.seats.size();
        this.spentIn = night(w);
        this.markDirty();
    }

    /** So many more have heard it. */
    private void heardBy(ServerWorld w, int more) {
        if (!this.oldStory() && more > 0) {
            Tales.heard(w, this.pos, this.story, more);
        }
        this.fresh = this.places(w) > 0;
    }

    private void tick(ServerWorld w) {
        boolean hushed = Foes.hushed(w, Vec3d.ofCenter(this.pos));
        long now = w.getTime() + Grounds.turn(this.pos);
        if (now % 20L == 0L) {
            this.farther = Grounds.sight(w, this.pos, this.owner);
            this.fresh = this.places(w) > 0;
        }
        if (now % 200L == 0L) {
            this.stands();
        }
        if (now % 4L == 0L || hushed) {
            this.still = hushed || Grounds.alone(w, this.pos, this.owner) || w.isReceivingRedstonePower(this.pos) || Grounds.nightmare(w, this.pos);
            if (this.still && this.telling) {
                this.lets(w, null, false);
                this.shuts(w, ShadeGuards.STORY_SHUTS);
                return;
            }
        }
        if (!this.telling) {
            if (this.getCachedState().get(Storyteller.TELLS)) {
                // (one that is dreamt of, and was reading at home when that was: here it has not begun yet)
                w.setBlockState(this.pos, this.getCachedState().with(Storyteller.TELLS, false), Block.NOTIFY_LISTENERS);
            }
            if (!this.still && this.fresh && now % 10L == 0L && Foes.first(w, this.eyes(), HEARS * this.farther, e -> this.foe(w, e)) != null) {
                this.begins(w, false);
            }
            return;
        }
        this.since++;
        if (this.since % BREATH == 6 && this.since + BREATH / 2 < PAGE) {
            this.sounds(w, ShadeGuards.STORY_VOICE, 1.0F, 0.94F + w.random.nextFloat() * 0.12F);
        }
        if (now % 10L == 0L) {
            this.looksAbout(w);
        }
        if (now % LEADS == 0L) {
            this.leads(w);
        }
        if (this.since >= PAGE) {
            this.since = 0;
            this.chills(w);
            if (++this.page >= this.length()) {
                this.ends(w);
            } else {
                this.sounds(w, ShadeGuards.STORY_PAGE, 0.9F, 0.95F + w.random.nextFloat() * 0.1F);
                this.says();
            }
        }
    }

    private void sounds(ServerWorld w, SoundEvent what, float loud, float pitch) {
        Vec3d at = this.eyes();
        w.playSound(null, at.x, at.y, at.z, what, SoundCategory.BLOCKS, loud, pitch);
    }

    /** Whatever looks at it from without, a comparator or an eye, sees that something has changed. */
    private void says() {
        this.tell();
        if (this.world != null) {
            this.world.updateComparators(this.pos, this.getCachedState().getBlock());
        }
    }

    // ------------------------------------------------------------------------------------------------ the story

    /** Begins to read; to its friends as well, if somebody has asked it to. */
    boolean begins(ServerWorld w, boolean friendly) {
        if (this.telling || this.places(w) <= 0 || this.still) {
            return false;
        }
        this.telling = true;
        this.friendly = friendly;
        this.page = this.since = 0;
        w.setBlockState(this.pos, this.getCachedState().with(Storyteller.TELLS, true), Block.NOTIFY_LISTENERS);
        this.sounds(w, ShadeGuards.STORY_OPENS, 1.0F, 0.97F + w.random.nextFloat() * 0.06F);
        this.looksAbout(w);
        this.says();
        return true;
    }

    private void shuts(ServerWorld w, SoundEvent with) {
        this.telling = false;
        if (w.getBlockState(this.pos).isOf(ShadeGuards.STORYTELLER)) {
            w.setBlockState(this.pos, this.getCachedState().with(Storyteller.TELLS, false), Block.NOTIFY_LISTENERS);
        }
        this.sounds(w, with, 1.0F, 0.97F + w.random.nextFloat() * 0.06F);
        this.says();
    }

    /**
     * Everybody gets up before the end; and if somebody has disturbed them, that is whom they are after. Whoever has heard how a story begins has heard it, so that their places are gone, and if it is {@code spoilt}
     * nobody else wants to hear it tonight either.
     */
    private void lets(ServerWorld w, LivingEntity after, boolean spoilt) {
        int sat = this.seats.size();
        this.speaks(w);
        for (MobEntity e : List.copyOf(this.seats.keySet())) {
            Tales.rises(e, this);
            if (after != null && Foes.monster(e) && e.canTarget(after)) {
                e.setTarget(after);
            }
        }
        this.seats.clear();
        this.heardBy(w, spoilt ? this.length() : sat);
    }

    /** It is broken off in the middle. */
    private void breaks(ServerWorld w, LivingEntity by) {
        this.lets(w, by, true);
        this.shuts(w, ShadeGuards.STORY_BROKEN);
    }

    /** One of those who listen has been hurt. If somebody has struck them everybody has seen it. */
    void disturbed(MobEntity e, LivingEntity by) {
        if (this.chilling) {
            return;
        }
        if (by instanceof PlayerEntity && this.world instanceof ServerWorld w && this.telling) {
            this.breaks(w, by);
        } else {
            Tales.rises(e, this);
            this.seats.remove(e);
            this.tell();
        }
    }

    /** The story is one of those that are not read to children before they sleep, and this is a page of it. */
    private boolean chilling;

    /** Every page of such a one gets under the skin of whoever sits there; but nobody dies of a story. */
    private void chills(ServerWorld w) {
        double much = Stripes.SCARES;
        if (much <= 0.0 || !Stripes.grimly(w, this.pos)) {
            return;
        }
        this.chilling = true;
        try {
            for (Map.Entry<MobEntity, Seat> s : this.seats.entrySet()) {
                MobEntity e = s.getKey();
                if (s.getValue().sits && !(e instanceof VillagerEntity) && e.getHealth() > much + 0.5) {
                    Through.presses(e, w.getDamageSources().create(QuietMore.GRIM), (float)much);
                }
            }
        } finally {
            this.chilling = false;
        }
    }

    /** The last page has been read. */
    private void ends(ServerWorld w) {
        int home = 0;
        ServerPlayerEntity p = this.owner == null ? null : w.getServer().getPlayerManager().getPlayer(this.owner);
        for (Map.Entry<MobEntity, Seat> s : List.copyOf(this.seats.entrySet())) {
            MobEntity e = s.getKey();
            // (whoever has come in the second half has understood nothing of it, but from one that has learnt to tell a story)
            boolean all = s.getValue().from * 2 <= this.length() || Stripes.knows(w, this.pos);
            if (e instanceof VillagerEntity v) {
                Tales.rises(e, this);
                if (all) {
                    this.pleased(w, v);
                }
            } else if (all && Foes.boss(e)) {
                Tales.rises(e, this);
            } else if (all) {
                Tales.home(e, this, this.eyes());
                home++;
            } else {
                Tales.rises(e, this);
            }
        }
        this.speaks(w);
        this.seats.clear();
        // (people remember it, and tell it to one another)
        this.heardBy(w, this.friendly ? this.length() : home);
        this.shuts(w, ShadeGuards.STORY_SHUTS);
        if (p != null && home > 0) {
            Deeds.grant(p, "story_heard");
        }
    }

    /** A villager who has heard a new story to the end thinks well of whoever it belongs to: as well as it was long. */
    private void pleased(ServerWorld w, VillagerEntity v) {
        if (this.owner != null) {
            v.getGossip().startGossip(this.owner, VillageGossipType.MINOR_POSITIVE, this.length());
        }
        w.spawnParticles(ParticleTypes.HAPPY_VILLAGER, v.getX(), v.getBodyY(0.8), v.getZ(), 7, 0.35, 0.35, 0.35, 0.0);
    }

    // ------------------------------------------------------------------------------------------------ whoever listens

    /** Whoever has more life in them than this does not sit down for a story: a Warden, a Wither. */
    private static final float GREAT = 150.0F;

    /** An enemy who has ears, and feet to come on, and is not so great that no story sends them home. (Whoever comes for something has a way of their own to come, and is in nobody's way.) */
    private boolean foe(ServerWorld w, LivingEntity e) {
        return e instanceof PathAwareEntity m && Foes.monster(e) && !(e instanceof GuardianEntity) && e.getMaxHealth() <= GREAT && (e instanceof Comer || !e.hasNoGravity()) && this.may(w, m);
    }

    private boolean may(ServerWorld w, MobEntity e) {
        // (whoever cannot forget what it has come for has no ears for a story: so it is with whatever has been wound up)
        return Tales.free(e) && !Mind.busy(e) && Mind.lets(e, Mind.Way.CALLED) && Mind.lets(e, Mind.Way.LOST) && !e.isAiDisabled() && !e.hasVehicle() && !e.hasPassengers() && !e.isSubmergedInWater() && !SpindleEntity.caught(e)
            && (e instanceof Comer || w.isSpaceEmpty(e, e.getBoundingBox().contract(0.06)));
    }

    private boolean friend(ServerWorld w, LivingEntity e) {
        return this.friendly && e instanceof VillagerEntity v && v.isAlive() && !v.isSleeping() && v.getCustomer() == null && this.may(w, v);
    }

    /** Strikes off whoever is gone, and calls whoever else has come within hearing while there is a place. */
    private void looksAbout(ServerWorld w) {
        boolean changed = this.seats.keySet().removeIf(e -> {
            boolean gone = !e.isAlive() || e.isRemoved() || e.getWorld() != w || e.squaredDistanceTo(this.eyes()) > 32.0 * 32.0;
            if (gone) {
                Tales.rises(e, this);
            }
            return gone;
        });
        while (this.places(w) > 0) {
            LivingEntity e = Foes.first(w, this.eyes(), HEARS * this.farther, x -> this.foe(w, x) || this.friend(w, x));
            if (!(e instanceof MobEntity m)) {
                break;
            }
            this.seats.put(m, new Seat(this.place(w, m), this.page));
            Tales.sits(m, this);
            changed = true;
        }
        if (changed) {
            this.tell();
        }
    }

    /** The nearest place that nobody has: six close about it, and ten behind those. */
    private Vec3d place(ServerWorld w, MobEntity e) {
        Vec3d best = null;
        for (int i = 0; i < 16; i++) {
            double r = i < 6 ? 2.6 : 4.2, a = i < 6 ? Math.PI / 6.0 + i * Math.PI / 3.0 : (i - 6) * Math.PI / 5.0;
            double x = this.pos.getX() + 0.5 + Math.cos(a) * r, z = this.pos.getZ() + 0.5 + Math.sin(a) * r;
            Vec3d at = this.floor(w, x, z);
            if (at == null || this.seats.values().stream().anyMatch(s -> s.at.squaredDistanceTo(at) < 0.8)) {
                continue;
            }
            // (first those in front)
            if (best == null || at.squaredDistanceTo(e.getPos()) + (i < 6 ? 0.0 : 24.0) < best.squaredDistanceTo(e.getPos()) + (best.squaredDistanceTo(this.eyes()) < 12.0 ? 0.0 : 24.0)) {
                best = at;
            }
        }
        return best == null ? e.getPos() : best;
    }

    private Vec3d floor(ServerWorld w, double x, double z) {
        for (int dy : new int[]{0, 1, -1, 2, -2}) {
            BlockPos under = BlockPos.ofFloored(x, this.pos.getY() + dy - 1, z);
            var shape = w.getBlockState(under).getCollisionShape(w, under);
            if (shape.isEmpty()) {
                continue;
            }
            double y = under.getY() + shape.getMax(net.minecraft.util.math.Direction.Axis.Y);
            if (w.isSpaceEmpty(new Box(x - 0.3, y + 0.01, z - 0.3, x + 0.3, y + 1.85, z + 0.3)) && w.getFluidState(BlockPos.ofFloored(x, y + 0.1, z)).isEmpty()) {
                return new Vec3d(x, y, z);
            }
        }
        return null;
    }

    /** Every few ticks: whoever has been called comes, sits down, and stays for as long as it reads, with their eyes on the book. */
    private void leads(ServerWorld w) {
        Vec3d eyes = this.eyes();
        boolean changed = false;
        for (Map.Entry<MobEntity, Seat> one : this.seats.entrySet()) {
            MobEntity e = one.getKey();
            Seat s = one.getValue();
            Mind.of(e).call(s.at, LEADS * 3, 0.6, eyes);
            if (s.sits) {
                float yaw = (float)Math.toDegrees(MathHelper.atan2(eyes.z - e.getZ(), eyes.x - e.getX())) - 90.0F;
                e.setYaw(MathHelper.stepUnwrappedAngleTowards(e.getYaw(), yaw, 40.0F));
                e.bodyYaw = e.getYaw();
                continue;
            }
            double dx = s.at.x - e.getX(), dz = s.at.z - e.getZ();
            boolean here = dx * dx + dz * dz < 0.6 * 0.6 && Math.abs(s.at.y - e.getY()) < 1.7;
            if (here || (s.walks += LEADS) > WALKS) {
                // (whoever cannot get to their place sits down where they are)
                s.at = here ? s.at : e.getPos();
                s.sits = true;
                changed = true;
                this.sounds(w, ShadeGuards.STORY_SITS, 0.35F, 0.85F + e.getRandom().nextFloat() * 0.3F);
            }
        }
        if (changed) {
            this.tell();
        }
    }

    // ------------------------------------------------------------------------------------------------ for whoever looks at it

    static void seen(World world, BlockPos pos, BlockState state, StorytellerEntity e) {
        if (e.motion == null) {
            e.motion = new StorytellerMotion(e.telling);
        }
        e.motion.tick(world, e);
    }

    /** How brightly the candle on it burns. */
    static int light(BlockState state) {
        return state.get(Storyteller.TELLS) ? 9 : 0;
    }

    /** For a page, and for pictures: it stands as if it told this page. */
    public void pictured(int page, int pages, String text) {
        this.telling = page >= 0;
        this.page = MathHelper.clamp(page, 0, Math.max(0, pages - 1));
        this.pages = pages;
        this.text = text;
    }
}
