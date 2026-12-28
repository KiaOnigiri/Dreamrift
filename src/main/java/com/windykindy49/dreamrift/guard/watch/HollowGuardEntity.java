package com.windykindy49.dreamrift.guard.watch;

import com.windykindy49.dreamrift.core.Compat;
import com.windykindy49.dreamrift.core.Deeds;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.guard.Comer;
import com.windykindy49.dreamrift.guard.Dreamt;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.Through;
import com.windykindy49.dreamrift.quiet.Firm;
import com.windykindy49.dreamrift.quiet.Guards;
import com.windykindy49.dreamrift.quiet.QuietGear;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LightBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.control.BodyControl;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.EulerAngle;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A suit of armour that has got up from its stand, because a candle has been lit in its helmet. There is nobody in it. It keeps the place it stood in, with whatever has been put into its hands, and when the
 * candle is out it is an armour stand again, in that place, with every thing it had. What it wears is written down apart from what is seen on it: whatever may happen to the one, the other comes home.
 */
public class HollowGuardEntity extends PathAwareEntity implements Dreamt {
    /** The least a candle burns, in ticks; it does not go out before the morning either. */
    public static int BURNS = 12000;
    /** How far from its post the guard goes for an enemy, in blocks; and how far for one that has been pointed out to it. */
    public static double STAYS = 11.0, STAYS_MARKED = 20.0;
    /** How far it shoots, in blocks. */
    public static double SHOOTS = 20.0;
    /** How wide its round is when it has a light in its hand, in blocks from its post. */
    public static double ROUND = 6.0;
    /** While nobody is there to fight, a dent comes out of it every so many ticks. */
    public static int MENDS = 50;
    /** How much of what a thing can bear it loses when the guard is beaten: 0.25 for a quarter. */
    public static double WORN = 0.25;

    public static final int RISES = 0, STANDS = 1, GOES = 2, SINKS = 3;
    /** How long it takes to get up, and to come to rest. */
    public static final int RISE = 44, SINK = 26;
    /** From when till when monsters come out of the dark. */
    private static final long DUSK = 12542L, DAWN = 23460L;
    private static final String ROLL = "entity.dreamrift.hollow_guard";
    /** The mark on a stand whose guard minded strangers, and after it whose guard it was. */
    private static final String MINDS = "dreamrift.minds.";
    private static final int STRANGERS = 1, FOLLOWS = 2, SMALL = 4, ARMS = 8, PLATE = 16, WOOD = 32, HUSHED = 64;

    private static final TrackedData<Byte> STATE = DataTracker.registerData(HollowGuardEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Byte> FLAGS = DataTracker.registerData(HollowGuardEntity.class, TrackedDataHandlerRegistry.BYTE);
    /** How much of the candle is left, in fifteenths. */
    private static final TrackedData<Byte> WAX = DataTracker.registerData(HollowGuardEntity.class, TrackedDataHandlerRegistry.BYTE);
    /** The pose of the stand it has got up from: head, body, left arm, right arm, left leg, right leg. */
    @SuppressWarnings("unchecked")
    private static final TrackedData<EulerAngle>[] POSE = new TrackedData[6];

    static {
        for (int i = 0; i < POSE.length; i++) {
            POSE[i] = DataTracker.registerData(HollowGuardEntity.class, TrackedDataHandlerRegistry.ROTATION);
        }
    }

    /** The stand as it was, all of it but for what was on it; and what is on it, in truth. */
    private NbtCompound stand = new NbtCompound();
    private final Map<EquipmentSlot, ItemStack> truth = new EnumMap<>(EquipmentSlot.class);
    /** The mark of the candle it was raised with: there is one guard to a candle, and no copy of it (see {@link LaidDown}). */
    private UUID candle = UUID.randomUUID();
    private static final Map<UUID, HollowGuardEntity> BURNING = new HashMap<>();
    private Vec3d home = Vec3d.ZERO;
    private float homeYaw;
    private UUID owner;
    /** When the candle was lit, how much wax there was in it then, and how long it was to burn: in ticks. */
    private long lit;
    private int wax = BURNS, full = BURNS;
    /** How much farther than others it sees and goes: its master has got the better of the Night Terror. */
    private double keen = 1.0;
    /** What it has learnt by standing guard in the quiet hour: to hold its shield before whoever is beside it; and to go on felt, if whoever has set it wants that. */
    private boolean shelters, softly;
    private static final UUID GRIM = UUID.fromString("8a1f6c1e-7f0a-4a55-9a4e-5b0c3f1d2e77");
    private int since, strikesIn, coolsIn, guardIn, stuck, onRound, waits, glance, away, heardIn;
    private float glanceYaw;
    private boolean struck, over, loaded, alone, night;
    /** The place it has on the roll of the guards; and where it was when it was given that, for another may have been standing on the roll with the very same place. */
    private BlockPos post, stood;
    private BlockPos light;
    /** It is only dreamt of, on the island of a watch, as it stands by that house awake. */
    private boolean dreamt;
    private final Map<UUID, Integer> beyond = new HashMap<>();
    // ---- on the side of whoever looks at it
    private float rest, wasRest, cold, wasCold, low, wasLow;
    private int shown;

    public HollowGuardEntity(EntityType<? extends HollowGuardEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.0F);
        this.setPersistent();
        this.setPathfindingPenalty(PathNodeType.DANGER_FIRE, 8.0F);
        this.setPathfindingPenalty(PathNodeType.WATER, 4.0F);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.setEquipmentDropChance(slot, 0.0F);
        }
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.30).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 1.0)
            .add(EntityAttributes.GENERIC_ATTACK_SPEED, 4.0).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.4);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, (byte)RISES);
        this.dataTracker.startTracking(FLAGS, (byte)0);
        this.dataTracker.startTracking(WAX, (byte)15);
        for (TrackedData<EulerAngle> p : POSE) {
            this.dataTracker.startTracking(p, new EulerAngle(0.0F, 0.0F, 0.0F));
        }
    }

    // ------------------------------------------------------------------------------------------------ asked by others

    public int state() {
        return this.dataTracker.get(STATE);
    }

    private void state(int state) {
        if (this.state() != state) {
            this.dataTracker.set(STATE, (byte)state);
            this.since = 0;
        }
    }

    private boolean flag(int f) {
        return (this.dataTracker.get(FLAGS) & f) != 0;
    }

    private void flag(int f, boolean on) {
        byte b = this.dataTracker.get(FLAGS);
        this.dataTracker.set(FLAGS, (byte)(on ? b | f : b & ~f));
    }

    /** Whether it goes for players it does not know. */
    public boolean minds() {
        return this.flag(STRANGERS);
    }

    public boolean follows() {
        return this.flag(FOLLOWS);
    }

    public UUID owner() {
        return this.owner;
    }

    public Vec3d home() {
        return this.home;
    }

    public float homeYaw() {
        return this.homeYaw;
    }

    /** How much of the candle is left, 0 to 1. */
    public float wax() {
        return this.dataTracker.get(WAX) / 15.0F;
    }

    public EulerAngle pose(int part) {
        return this.dataTracker.get(POSE[part]);
    }

    /** What it has in this place, whatever may be seen there. */
    public ItemStack has(EquipmentSlot slot) {
        return this.truth.getOrDefault(slot, ItemStack.EMPTY);
    }

    /** For the pictures: the moment of what it does that it is held at; -1 and it goes on as it does. */
    public static float held = -1.0F;

    /** How much it holds itself as the stand did, 0 to 1, for whoever draws it. */
    public float rest(float delta) {
        if (held >= 0.0F && this.state() == RISES) {
            return MathHelper.clamp(1.0F - (held - 16.0F) * 0.09F, 0.0F, 1.0F);
        }
        return this.age == 0 ? this.still() : MathHelper.lerp(delta, this.wasRest, this.rest);
    }

    /** How cold its flame is, 0 to 1: it burns blue when it minds strangers too. */
    public float cold(float delta) {
        return MathHelper.lerp(delta, this.wasCold, this.cold);
    }

    /** How low its flame has sunk, 0 to 1: so it does while a boss is about, for that fight is not its own. */
    public float low(float delta) {
        return MathHelper.lerp(delta, this.wasLow, this.low);
    }

    /** Whether there is wood to be seen as it gets up and as it comes to rest; and of what sort the stand is. */
    public boolean wood() {
        return this.flag(WOOD);
    }

    public boolean woodenArms() {
        return this.flag(ARMS);
    }

    public boolean woodenPlate() {
        return this.flag(PLATE);
    }

    /** Ticks since it began to do what it does, for whoever draws it. */
    public float shown(float delta) {
        return held >= 0.0F ? held : this.shown + delta;
    }

    /** The one that has got up from this stand and is still about; null if there is none. */
    static HollowGuardEntity risen(UUID stand) {
        for (HollowGuardEntity g : BURNING.values()) {
            if (!g.isRemoved() && !g.over && g.stand.containsUuid("UUID") && g.stand.getUuid("UUID").equals(stand)) {
                return g;
            }
        }
        return null;
    }

    /** The world they were about in has been shut: none of them is kept, and that world with them. */
    static void forget() {
        BURNING.clear();
    }

    /** Whom it would raise its hand against, if they came near enough. */
    public boolean wants(LivingEntity e) {
        return e != this && !(e instanceof HollowGuardEntity) && (Foes.monster(e, Comer.Blow.IRON) || this.minds() && this.fair() && Foes.stranger(e, this.owner));
    }

    /** Whether players are fought on this server at all. */
    private boolean fair() {
        return this.getServer() != null && this.getServer().isPvpEnabled() && Rules.mode() != Rules.Mode.PEACEFUL;
    }

    // ------------------------------------------------------------------------------------------------ getting up

    /** A candle is lit in the helmet of an armour stand. Whether it has caught. */
    static boolean raise(ServerPlayerEntity p, ArmorStandEntity stand, ItemStack candle) {
        ServerWorld world = p.getServerWorld();
        NbtCompound was = stand.writeNbt(new NbtCompound());
        boolean island = QuietWorld.is(world);
        String no = !island && SleepManager.isAsleep(p) || Owls.dreamt(world) || Foes.hushed(world, stand.getPos()) ? "elsewhere" : stand.getEquippedStack(EquipmentSlot.HEAD).isEmpty() ? "helmet" : null;
        if (no != null) {
            p.sendMessage(Text.translatable("message.dreamrift.watch_candle." + no), true);
            return false;
        }
        // (one that has been set up for good by whoever made the map is not to be taken from its place; nor one on land that is guarded from this player. On an island all stands are as firm as the walls, and get up all the same)
        if (Compat.guarded(world, stand.getBlockPos(), p) || stand.isMarker() || stand.isRemoved() || stand.isInvulnerable() && !island || was.getInt("DisabledSlots") != 0 || stand.hasVehicle() || stand.hasPassengers()) {
            return false;
        }
        HollowGuardEntity g = Watch.HOLLOW_GUARD.create(world);
        if (g == null || !Muster.room(p, stand.getBlockPos())) {
            return false;
        }
        g.stand = was;
        g.owner = p.getUuid();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            g.truth.put(slot, stand.getEquippedStack(slot).copy());
        }
        g.flag(SMALL, stand.isSmall());
        g.flag(ARMS, stand.shouldShowArms());
        g.flag(PLATE, !stand.shouldHideBasePlate());
        g.flag(WOOD, !stand.isInvisible());
        g.dress();
        EulerAngle[] pose = {stand.getHeadRotation(), stand.getBodyRotation(), stand.getLeftArmRotation(), stand.getRightArmRotation(), stand.getLeftLegRotation(), stand.getRightLegRotation()};
        for (int i = 0; i < pose.length; i++) {
            g.dataTracker.set(POSE[i], pose[i]);
        }
        g.home = stand.getPos();
        g.homeYaw = stand.getYaw();
        if (stand.getCommandTags().contains(MINDS + p.getUuid()) && g.fair() && Muster.won(world.getServer(), p.getUuid(), Muster.Won.BOGEY)) {
            g.flag(STRANGERS, true);
        }
        g.light(world, WatchCandleItem.wax(candle));
        g.enroll(world);
        g.refreshPositionAndAngles(stand.getX(), stand.getY(), stand.getZ(), stand.getYaw(), 0.0F);
        g.setBodyYaw(stand.getYaw());
        g.setHeadYaw(stand.getYaw());
        g.prevBodyYaw = g.prevHeadYaw = stand.getYaw();
        g.setCustomName(stand.getCustomName());
        g.setCustomNameVisible(stand.isCustomNameVisible());
        if (stand.getCommandTags().contains(QuietGear.SOFT)) {
            g.addCommandTag(QuietGear.SOFT);
        }
        g.setHealth(g.getMaxHealth());
        if (!world.spawnEntity(g)) {
            Muster.leave(world, g.post);
            return false;
        }
        stand.discard();
        if (!p.getAbilities().creativeMode) {
            candle.decrement(1);
        }
        Vec3d eyes = g.getEyePos();
        world.playSound(null, eyes.x, eyes.y, eyes.z, Watch.CANDLE_LIT, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        world.playSound(null, eyes.x, eyes.y, eyes.z, Watch.GUARD_RISES, SoundCategory.NEUTRAL, 1.0F, 0.97F + world.random.nextFloat() * 0.06F);
        world.spawnParticles(ModParticles.DREAM_DUST, g.getX(), g.getBodyY(0.5), g.getZ(), 18, 0.25, 0.6, 0.25, 0.01);
        Sonnik.learn(p, "guard_hollow");
        Sonnik.learn(p, "guard_muster");
        Deeds.grant(p, "hollow_guard");
        return true;
    }

    /**
     * Has itself put down on the roll of those who stand guard: here is its post, or here it is on its way, and till then its candle burns, unless the night is held up. Each of them has a line of its own,
     * though one may have walked off and another have got up in the very same place.
     */
    private void enroll(ServerWorld world) {
        if (this.dreamt) {
            return;
        }
        BlockPos at = BlockPos.ofFloored(this.follows() ? this.getPos() : this.home);
        String who = this.post == null ? null : Muster.who(world, this.post);
        boolean mine = who == null || who.equals(ROLL);
        if (this.post == null || !mine || !at.equals(this.stood)) {
            if (this.post != null && mine) {
                Muster.leave(world, this.post);
            }
            this.stood = at;
            while (Muster.who(world, at) != null) {
                at = at.up();
            }
            this.post = at;
        }
        Muster.enter(world, this.post, this.owner, ROLL, world.getServer().getOverworld().getTime() + this.left(world) + 1200L);
    }

    /** The candle is another one from now on, with so much wax in it. */
    private void light(ServerWorld world, int wax) {
        this.lit = world.getTime();
        this.wax = wax;
        this.full = wax < BURNS ? BURNS : Math.max(1, this.left(world));
        this.shorten(world);
    }

    /** How long the candle has still to burn, in ticks: at the least its own time, and a whole one by night till the sun is up. It does not reckon with a night that stands still. */
    private int left(ServerWorld world) {
        long own = Math.max(0L, this.lit + this.wax - world.getTime());
        return (int)(!night(world) || this.wax < BURNS ? own : Math.max(own, DAWN - hour(world)));
    }

    private static long hour(ServerWorld world) {
        return world.getServer().getOverworld().getTimeOfDay() % 24000L;
    }

    /** Whether it is night over the beds of the world. A thunderstorm in the afternoon is none, however dark it may be. */
    private static boolean night(ServerWorld world) {
        long hour = hour(world);
        return hour >= DUSK && hour < DAWN;
    }

    /** What is seen of the candle is as long as what is left of it. */
    private int shorten(ServerWorld world) {
        int left = this.left(world);
        this.dataTracker.set(WAX, (byte)MathHelper.clamp(MathHelper.ceil(15.0F * left / this.full), left > 0 ? 1 : 0, 15));
        return left;
    }

    /** What comes back of the candle if it is put out now: all of it, if it has only just been lit; and with whoever has got the better of the Bogey, all that has not burnt. */
    private ItemStack stub(ServerWorld world) {
        if (world.getTime() - this.lit < 200L) {
            return WatchCandleItem.of(this.wax);
        }
        return Muster.won(world.getServer(), this.owner, Muster.Won.BOGEY) ? WatchCandleItem.of(Math.min(BURNS - 1, this.left(world))) : ItemStack.EMPTY;
    }

    // ------------------------------------------------------------------------------------------------ what it wears

    /** Puts on it what it has. */
    private void dress() {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack has = this.has(slot);
            if (EnchantmentHelper.getLevel(Enchantments.LOOTING, has) > 0) {
                has = luckless(has);
            }
            if (!same(has, this.getEquippedStack(slot))) {
                super.equipStack(slot, has.copy());
            }
        }
    }

    /** Whatever is taken from it or put on it by any other hand is taken and put in truth. */
    @Override
    public void equipStack(EquipmentSlot slot, ItemStack stack) {
        this.truth.put(slot, stack.copy());
        super.equipStack(slot, stack);
    }

    /** A copy of a thing without the luck that is on it: what falls to a guard is no more than would fall to a golem. (It goes on shimmering all the same.) */
    private static ItemStack luckless(ItemStack stack) {
        ItemStack s = stack.copy();
        for (NbtElement e : s.getEnchantments()) {
            if (e instanceof NbtCompound n && EnchantmentHelper.getIdFromNbt(n) != null && EnchantmentHelper.getIdFromNbt(n).equals(EnchantmentHelper.getEnchantmentId(Enchantments.LOOTING))) {
                EnchantmentHelper.writeLevelToNbt(n, 0);
            }
        }
        return s;
    }

    /** Whether what is seen is what it has; a crossbow may have been drawn meanwhile. */
    private static boolean same(ItemStack has, ItemStack seen) {
        if (has.isOf(Items.CROSSBOW) && seen.isOf(Items.CROSSBOW)) {
            return has.getDamage() == seen.getDamage() && EnchantmentHelper.get(has).equals(EnchantmentHelper.get(seen));
        }
        return ItemStack.areEqual(has, seen);
    }

    /** What is given to it to hold, or to wear: it hands back what it had there before. */
    private void give(ServerPlayerEntity p, Hand hand, ItemStack held) {
        EquipmentSlot slot = MobEntity.getPreferredEquipmentSlot(held);
        if (slot == EquipmentSlot.MAINHAND && shines(held) > 0 && !this.has(EquipmentSlot.MAINHAND).isEmpty() && shines(this.has(EquipmentSlot.MAINHAND)) == 0) {
            slot = EquipmentSlot.OFFHAND;
        }
        ItemStack one = held.copyWithCount(1), before = this.has(slot);
        if (!p.getAbilities().creativeMode) {
            held.decrement(1);
        }
        this.truth.put(slot, one);
        this.clearActiveItem();
        this.dress();
        if (!before.isEmpty()) {
            if (p.getStackInHand(hand).isEmpty()) {
                p.setStackInHand(hand, before);
            } else if (!p.getInventory().insertStack(before)) {
                p.dropItem(before, false);
            }
        }
        this.playSound(Watch.GUARD_STIRS, 0.8F, 1.0F);
    }

    /** How brightly a thing shines in a hand, 0 if it does not: a torch, a lantern, whatever is set down and gives light. */
    static int shines(ItemStack stack) {
        if (stack.isOf(ModItems.MOON_LANTERN)) {
            return 12;
        }
        int n = stack.getItem() instanceof BlockItem b ? b.getBlock().getDefaultState().getLuminance() : 0;
        return n < 7 ? 0 : n;
    }

    private int lamp() {
        return Math.max(shines(this.has(EquipmentSlot.MAINHAND)), shines(this.has(EquipmentSlot.OFFHAND)));
    }

    /** The light goes where it goes: a block of nothing but light, taken along. */
    private void carryLight(ServerWorld world) {
        int n = this.state() == RISES ? 0 : this.lamp();
        BlockPos at = this.getBlockPos().up();
        if (n > 0 && at.equals(this.light)) {
            return;
        }
        this.dim(world);
        if (n > 0 && world.getBlockState(at).isAir()) {
            this.sets(world, at, Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15, Math.min(15, n)));
            this.light = at.toImmutable();
        }
    }

    private void dim(ServerWorld world) {
        if (this.light != null && world.getBlockState(this.light).isOf(Blocks.LIGHT)) {
            this.sets(world, this.light, Blocks.AIR.getDefaultState());
        }
        this.light = null;
    }

    /** (Nothing can be set on an island by hand; the light it goes about with is no work of anybody's hand.) */
    private void sets(ServerWorld world, BlockPos at, BlockState what) {
        Firm.own(() -> world.setBlockState(at, what, 3));
    }

    // ------------------------------------------------------------------------------------------------ hands laid on it

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND || player.isSpectator()) {
            return ActionResult.PASS;
        }
        if (!(player instanceof ServerPlayerEntity p)) {
            return ActionResult.SUCCESS;
        }
        if (this.state() == RISES || this.state() == SINKS) {
            return ActionResult.CONSUME;
        }
        ItemStack held = p.getStackInHand(hand);
        if (!Foes.owner(p, this.owner)) {
            p.sendMessage(Text.translatable("message.dreamrift.hollow_guard.not_yours", Foes.name(p.getServer(), this.owner)), true);
        } else if (held.isOf(Watch.WATCH_CANDLE) && !p.isSneaking()) {
            // (one that is hardly longer than what is burning there stays in the hand)
            if (WatchCandleItem.wax(held) > this.left(p.getServerWorld()) + BURNS / 10) {
                this.light(p.getServerWorld(), WatchCandleItem.wax(held));
                if (!p.getAbilities().creativeMode) {
                    held.decrement(1);
                }
                this.playSound(Watch.CANDLE_LIT, 1.0F, 1.0F);
            }
        } else if (p.isSneaking() && !held.isEmpty()) {
            ItemStack stub = p.getAbilities().creativeMode ? ItemStack.EMPTY : this.stub(p.getServerWorld());
            if (!stub.isEmpty() && !p.getInventory().insertStack(stub)) {
                p.dropItem(stub, false);
            }
            if (!this.dreamt) {
                Guards.back(p);
            }
            this.snuff();
        } else if (p.isSneaking()) {
            this.follow(!this.follows());
            this.say(p, this.follows() ? "follows" : "stays");
        } else if (!held.isEmpty()) {
            this.give(p, hand, held);
        } else if (!this.minds() && !this.fair()) {
            this.say(p, "no_pvp");
        } else {
            this.flag(STRANGERS, !this.minds());
            this.setTarget(null);
            this.playSound(Watch.GUARD_STIRS, 0.8F, this.minds() ? 0.9F : 1.1F);
            this.say(p, this.minds() ? "strangers" : "monsters");
        }
        return ActionResult.SUCCESS;
    }

    private void say(ServerPlayerEntity p, String what) {
        p.sendMessage(Text.translatable("message.dreamrift.hollow_guard." + what), true);
    }

    private void follow(boolean on) {
        this.flag(FOLLOWS, on);
        this.setTarget(null);
        this.getNavigation().stop();
        this.playSound(Watch.GUARD_STIRS, 0.8F, 1.0F);
        if (!on) {
            this.settleHere();
        }
        this.state(on ? GOES : STANDS);
    }

    /** From now on its post is where it is. */
    private void settleHere() {
        this.home = this.getPos();
        this.homeYaw = this.getYaw();
        if (this.getWorld() instanceof ServerWorld world) {
            this.enroll(world);
        }
    }

    private void snuff() {
        this.clearActiveItem();
        this.setTarget(null);
        this.getNavigation().stop();
        this.flag(ARMS, this.arms());
        if (this.state() != SINKS) {
            this.playSound(Watch.GUARD_SINKS, 1.0F, 1.0F);
        }
        this.state(SINKS);
    }

    /** Whether the stand it will be has arms: what it was given to hold has to be taken out of somebody's hands. */
    private boolean arms() {
        return this.stand.getBoolean("ShowArms") || !this.has(EquipmentSlot.MAINHAND).isEmpty() || !this.has(EquipmentSlot.OFFHAND).isEmpty();
    }

    // ------------------------------------------------------------------------------------------------ every tick

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.flicker();
        }
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (STATE.equals(data)) {
            this.shown = 0;
        } else if (FLAGS.equals(data)) {
            this.calculateDimensions();
        }
    }

    private float still() {
        int s = this.state();
        return s == STANDS || s == SINKS || s == RISES && this.shown < 16 ? 1.0F : 0.0F;
    }

    /** What is to be seen of it besides itself: how it comes to stand, and now and then a spark out of the visor. */
    private void flicker() {
        this.shown++;
        this.wasRest = this.rest;
        this.wasCold = this.cold;
        this.wasLow = this.low;
        int s = this.state();
        this.rest += MathHelper.clamp(this.still() - this.rest, -0.09F, 0.09F);
        this.cold += MathHelper.clamp((this.minds() ? 1.0F : 0.0F) - this.cold, -0.09F, 0.09F);
        this.low += MathHelper.clamp((this.flag(HUSHED) ? 1.0F : 0.0F) - this.low, -0.07F, 0.07F);
        if (this.age <= 1) {
            this.rest = this.wasRest = this.still();
            this.cold = this.wasCold = this.minds() ? 1.0F : 0.0F;
        }
        if (this.random.nextInt(s == GOES ? 10 : 26) == 0 && (s != RISES || this.shown > 8)) {
            Vec3d f = Vec3d.fromPolar(this.getPitch(), this.headYaw).multiply(0.3);
            this.getWorld().addParticle(this.random.nextInt(3) == 0 ? ParticleTypes.SMOKE : ModParticles.DREAM_DUST, this.getX() + f.x + (this.random.nextDouble() - 0.5) * 0.2, this.getEyeY() + 0.05 + this.random.nextDouble() * 0.15,
                this.getZ() + f.z + (this.random.nextDouble() - 0.5) * 0.2, 0.0, 0.012, 0.0);
        }
    }

    @Override
    protected void mobTick() {
        ServerWorld world = (ServerWorld)this.getWorld();
        boolean hushed = Foes.hushed(world, this.getPos());
        if (hushed != this.flag(HUSHED)) {
            this.flag(HUSHED, hushed);
        }
        super.mobTick();
        this.since++;
        if ((!this.loaded || this.age % 20 == 7) && this.copy(world)) {
            return;
        }
        if (!this.loaded) {
            // (it has been away with its piece of the world: what is seen on it is not to be trusted)
            this.loaded = true;
            this.dress();
        }
        if (this.age % 5 == 0) {
            this.dress();
        }
        this.beyond.values().removeIf(t -> t < this.age);
        this.heardIn = Math.max(0, this.heardIn - 1);
        this.carryLight(world);
        if (this.state() == RISES) {
            this.hold(this.homeYaw);
            if (this.since >= RISE) {
                this.state(STANDS);
            }
            return;
        }
        if (this.state() == SINKS) {
            this.hold(this.follows() ? this.getYaw() : this.homeYaw);
            if (this.since >= SINK) {
                this.rest(world, false);
            }
            return;
        }
        if (this.age % (this.follows() ? 100 : 600) == 0 || this.post == null) {
            this.enroll(world);
        }
        if (this.age % 20 == 0) {
            this.keen = Muster.sight(world, this.post, this.owner);
            this.learns(world);
            boolean night = night(world);
            if (this.night && !night && Muster.won(world.getServer(), this.owner, Muster.Won.EATER)) {
                this.setHealth(this.getMaxHealth());
            }
            this.night = night;
            if (this.shorten(world) <= 0 && this.getTarget() == null && (this.follows() || this.state() == STANDS || this.away > 400 || hushed || this.alone)) {
                this.snuff();
                return;
            }
        }
        if (this.age % 10 == 0) {
            this.alone = !Muster.attended(world, this.getPos(), this.owner);
        }
        if (hushed || this.alone && !(this.follows() && this.leader(world) != null)) {
            // a boss is about, and he and all he has brought along are none of its business; or there is nobody here to guard. It lets its arms hang and stands where it is, and only the candle burns on
            this.setTarget(null);
            this.clearActiveItem();
            this.hold(this.getYaw());
            return;
        }
        this.look(world);
        LivingEntity foe = this.getTarget();
        if (foe != null) {
            this.away = 0;
            this.state(GOES);
            this.fight(world, foe);
            return;
        }
        this.clearActiveItem();
        if (this.age % MENDS == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal(1.0F);
        }
        if (this.follows()) {
            this.walkAlong(world);
        } else if (this.lamp() > 0) {
            this.goRound(world);
        } else {
            this.goHome(world);
        }
    }

    /** Whether there is, or has been, another with this candle: then there is nothing in this one, and it is gone with all that was seen on it. */
    private boolean copy(ServerWorld world) {
        HollowGuardEntity other = BURNING.get(this.candle);
        if (!QuietWorld.is(world) && LaidDown.of(world.getServer()).has(this.candle) || other != null && other != this && !other.isRemoved() && other.getServer() == world.getServer()) {
            this.over = true;
            this.dim(world);
            this.vanish(world);
            this.discard();
            return true;
        }
        BURNING.put(this.candle, this);
        return false;
    }

    /** Stands still and looks where it looked. */
    private void hold(float yaw) {
        this.getNavigation().stop();
        this.setVelocity(0.0, this.getVelocity().y, 0.0);
        this.setYaw(yaw);
        this.setBodyYaw(yaw);
        this.setHeadYaw(yaw);
        this.setPitch(0.0F);
    }

    /** By the house it guards somebody keeps a watch, and there it is as well: it has its post there, and a candle of its own. */
    @Override
    public void dreamt(Vec3d off) {
        this.dreamt = true;
        this.home = this.home.add(off);
        BlockPos by = new BlockPos((int)Math.round(off.x), (int)Math.round(off.y), (int)Math.round(off.z));
        // (it is on no roll there; but by the place it has on the one at home whoever wants to know anything of it finds it)
        this.stood = BlockPos.ofFloored(this.home);
        this.post = this.post == null ? this.stood : this.post.add(by);
        // (the light it had with it has come along as well, and goes on with it)
        this.light = this.light == null ? null : this.light.add(by);
        this.candle = UUID.randomUUID();
        this.stand.remove("UUID");
    }

    // ------------------------------------------------------------------------------------------------ whom it sees to

    /** With its own eyes, as all who stand guard see: past whoever cannot be seen, unless they have been pointed out; and through walls where those are nothing. */
    @Override
    public boolean canSee(Entity e) {
        return (!(e instanceof LivingEntity l) || Through.shown(l)) && (Through.walls(this.getWorld()) && e.getWorld() == this.getWorld() || super.canSee(e));
    }

    /** The place it keeps: its post, or whoever it goes along with. */
    private Vec3d middle(ServerWorld world) {
        Vec3d with = this.follows() ? this.leader(world) : null;
        return with != null ? with : this.follows() ? this.getPos() : this.home;
    }

    private double keeps(LivingEntity e) {
        double far = Foes.pressing(e) > 0 ? STAYS_MARKED : STAYS;
        return this.keen * (this.shoots() ? Math.max(far, SHOOTS) : far);
    }

    private void look(ServerWorld world) {
        Vec3d mid = this.middle(world);
        LivingEntity had = this.getTarget();
        if (had != null && (!had.isAlive() || had.isRemoved() || !this.wants(had) || had.getWorld() != world || Math.sqrt(had.squaredDistanceTo(mid)) > this.keeps(had) + 2.0 || this.beyond.containsKey(had.getUuid()))) {
            this.setTarget(had = null);
        }
        if (this.age % (had == null ? 5 : 10) != 0) {
            return;
        }
        LivingEntity best = null;
        double least = Double.MAX_VALUE, reach = this.keen * Math.max(STAYS_MARKED, this.shoots() ? SHOOTS : STAYS);
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, Box.of(mid, reach * 2.0, 16.0, reach * 2.0), this::wants)) {
            int presses = Foes.pressing(e);
            if (Math.sqrt(e.squaredDistanceTo(mid)) > this.keeps(e) || this.beyond.containsKey(e.getUuid())) {
                continue;
            }
            // (it does not run from one to the next: whoever it has begun with is as near again as they are. And it looks only at whoever would be the first)
            double d = e.squaredDistanceTo(this) * (e == had ? 0.4 : 1.0) - presses * 10000.0;
            if (d < least && (presses > 0 || this.getVisibilityCache().canSee(e))) {
                least = d;
                best = e;
            }
        }
        if (best != had) {
            this.setTarget(best);
            this.stuck = 0;
        }
    }

    /** Whoever it goes along with: where they are, or where they lie asleep. Null if that is in no place it can walk to. */
    private Vec3d leader(ServerWorld world) {
        ServerPlayerEntity p = this.owner == null ? null : world.getServer().getPlayerManager().getPlayer(this.owner);
        if (p == null || !p.isAlive() || p.isSpectator()) {
            return null;
        }
        if (SleepManager.isAsleep(p) && p.getWorld() != world) {
            SleepingBodyEntity body = SleepManager.body(this.owner);
            return body != null && body.getWorld() == world ? body.getPos() : null;
        }
        return p.getWorld() == world ? p.getPos() : null;
    }

    // ------------------------------------------------------------------------------------------------ fighting

    private boolean shoots() {
        ItemStack s = this.has(EquipmentSlot.MAINHAND);
        return s.getItem() instanceof BowItem || s.getItem() instanceof CrossbowItem;
    }

    /** Whether it has something in its hand to strike with, or only the hand. */
    private boolean armed() {
        ItemStack s = this.has(EquipmentSlot.MAINHAND);
        return !this.shoots() && !s.getAttributeModifiers(EquipmentSlot.MAINHAND).get(EntityAttributes.GENERIC_ATTACK_DAMAGE).isEmpty();
    }

    private boolean shielded() {
        ItemStack s = this.has(EquipmentSlot.OFFHAND);
        return s.getItem().getUseAction(s) == UseAction.BLOCK;
    }

    private void fight(ServerWorld world, LivingEntity foe) {
        this.lookAtEntity(foe, 40.0F, 40.0F);
        this.getLookControl().lookAt(foe, 40.0F, 40.0F);
        this.strikesIn = Math.max(0, this.strikesIn - 1);
        double dx = foe.getX() - this.getX(), dz = foe.getZ() - this.getZ(), far = Math.sqrt(dx * dx + dz * dz);
        double reach = 1.95 * this.getScaleFactor() + foe.getWidth() * 0.5;
        boolean sees = this.getVisibilityCache().canSee(foe), near = far < reach && foe.getY() - this.getY() < 2.6 && this.getY() - foe.getBodyY(1.0) < 1.2 && sees;
        if (this.shoots() && !near) {
            this.shoot(world, foe, far, sees);
            return;
        }
        if (near) {
            this.getNavigation().stop();
            if (this.strikesIn == 0) {
                this.strike(world, foe);
            }
        } else if (this.age % 6 == 0) {
            // whoever has the nail in their hands is run to
            boolean way = this.getNavigation().startMovingTo(foe, Foes.pressing(foe) == 2 ? 1.35 : 1.15);
            this.stuck = way && !this.getNavigation().isIdle() ? Math.max(0, this.stuck - 3) : this.stuck + 6;
            if (this.stuck > 60) {
                this.beyond.put(foe.getUuid(), this.age + 200);
                this.setTarget(null);
            }
        }
        this.shield(foe, far);
    }

    /** Whoever sleeps while it fights for them hears something of it, as one hears the street through a pillow. */
    private void heard() {
        ServerPlayerEntity p = this.heardIn > 0 || this.owner == null || this.getServer() == null ? null : this.getServer().getPlayerManager().getPlayer(this.owner);
        if (p != null && p.getWorld() != this.getWorld() && SleepManager.isAsleep(p)) {
            this.heardIn = 26 + this.random.nextInt(18);
            p.playSound(Watch.GUARD_FIGHTS_IN_DREAM, SoundCategory.NEUTRAL, 0.9F, 0.94F + this.random.nextFloat() * 0.12F);
        }
    }

    /** Between one blow and the next the shield is up. */
    private void shield(LivingEntity foe, double far) {
        if (!this.shielded()) {
            return;
        }
        this.guardIn = Math.max(0, this.guardIn - 1);
        boolean shot = foe instanceof MobEntity m && m.isHolding(s -> s.getItem() instanceof BowItem || s.getItem() instanceof CrossbowItem);
        boolean up = this.guardIn == 0 && (far < 5.0 && this.strikesIn > 2 || shot && far > 2.5);
        if (up && !this.isUsingItem()) {
            this.setCurrentHand(Hand.OFF_HAND);
        } else if (!up && this.isUsingItem() && this.getActiveHand() == Hand.OFF_HAND) {
            this.clearActiveItem();
        }
    }

    private void strike(ServerWorld world, LivingEntity foe) {
        this.clearActiveItem();
        this.guardIn = 2;
        this.swingHand(Hand.MAIN_HAND);
        this.heard();
        ItemStack held = this.has(EquipmentSlot.MAINHAND);
        if (!this.armed()) {
            // with bare hands it does not strike: it shoves
            this.strikesIn = 16;
            this.playSound(Watch.GUARD_PUSHES, 0.9F, 0.95F + this.random.nextFloat() * 0.1F);
            if (foe.damage(this.getDamageSources().mobAttack(this), 1.0F)) {
                foe.takeKnockback(1.1, this.getX() - foe.getX(), this.getZ() - foe.getZ());
                this.letGo(foe);
            }
            return;
        }
        this.strikesIn = Math.max(8, MathHelper.ceil(20.0 / Math.max(0.5, this.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED))));
        this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 0.8F, 0.9F);
        this.tryAttack(foe);
        this.letGo(foe);
        if (!(held.getItem() instanceof SwordItem)) {
            return;
        }
        float by = 1.0F + EnchantmentHelper.getSweepingMultiplier(this) * (float)this.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        boolean swept = false;
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, foe.getBoundingBox().expand(1.0, 0.25, 1.0), e -> e != foe && this.wants(e) && e.squaredDistanceTo(this) < 9.0)) {
            e.takeKnockback(0.4, this.getX() - e.getX(), this.getZ() - e.getZ());
            swept |= e.damage(this.getDamageSources().mobAttack(this), by);
            this.letGo(e);
        }
        if (swept) {
            Vec3d f = Vec3d.fromPolar(0.0F, this.getYaw());
            world.spawnParticles(ParticleTypes.SWEEP_ATTACK, this.getX() + f.x, this.getBodyY(0.5), this.getZ() + f.z, 0, f.x, 0.0, f.z, 0.0);
            this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 0.8F, 1.0F);
        }
    }

    private void learns(ServerWorld world) {
        this.shelters = com.windykindy49.dreamrift.quiet.Stripes.knows(world, this.post);
        this.softly = com.windykindy49.dreamrift.quiet.Stripes.quietly(world, this.post);
        net.minecraft.entity.attribute.EntityAttributeInstance blow = this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        double more = com.windykindy49.dreamrift.quiet.Stripes.grim(world, this.post) - 1.0;
        net.minecraft.entity.attribute.EntityAttributeModifier has = blow == null ? null : blow.getModifier(GRIM);
        if (blow != null && (has == null ? 0.0 : has.getValue()) != more) {
            blow.removeModifier(GRIM);
            if (more > 0.0) {
                blow.addTemporaryModifier(new net.minecraft.entity.attribute.EntityAttributeModifier(GRIM, "Grim watch", more, net.minecraft.entity.attribute.EntityAttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
    }

    /** The place by which it is on the roll; null as long as it is not. */
    public BlockPos post() {
        return this.post;
    }

    /** Whether it holds its shield before whoever stands beside it as well. */
    public boolean shelters() {
        return this.shelters && this.isAlive() && this.shielded();
    }

    @Override
    public boolean occludeVibrationSignals() {
        return this.softly || super.occludeVibrationSignals();
    }

    /** A creeper blows itself up beside somebody; and in here there is nobody. */
    private void letGo(LivingEntity e) {
        if (e instanceof CreeperEntity c) {
            c.setAttacker(null);
            if (c.getTarget() == this) {
                c.setTarget(null);
            }
        }
    }

    private void shoot(ServerWorld world, LivingEntity foe, double far, boolean sees) {
        ItemStack held = this.getMainHandStack();
        boolean cross = held.getItem() instanceof CrossbowItem;
        if (!sees || far > SHOOTS * this.keen) {
            if (this.age % 8 == 0 && !this.getNavigation().startMovingTo(foe, 1.0) && (this.stuck += 8) > 80) {
                this.beyond.put(foe.getUuid(), this.age + 200);
                this.setTarget(null);
                return;
            }
        } else {
            this.stuck = 0;
            this.getNavigation().stop();
            if (far < 5.0 && this.getPos().squaredDistanceTo(this.home) < STAYS * STAYS) {
                this.getMoveControl().strafeTo(-0.6F, (this.getId() & 1) == 0 ? 0.3F : -0.3F);
            }
        }
        this.coolsIn = Math.max(0, this.coolsIn - 1);
        if (cross && CrossbowItem.isCharged(held)) {
            if (sees && this.coolsIn == 0) {
                int many = EnchantmentHelper.getLevel(Enchantments.MULTISHOT, held) > 0 ? 1 : 0;
                for (int i = -many; i <= many; i++) {
                    this.loose(world, foe, 1.0F, 3.0F, i * 10.0F, held);
                }
                this.playSound(SoundEvents.ITEM_CROSSBOW_SHOOT, 1.0F, 1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
                CrossbowItem.setCharged(held, false);
                this.coolsIn = 8;
            }
            return;
        }
        if (this.isUsingItem() && this.getActiveHand() == Hand.MAIN_HAND) {
            int t = this.getItemUseTime();
            if (cross && t >= CrossbowItem.getPullTime(held)) {
                this.clearActiveItem();
                CrossbowItem.setCharged(held, true);
                this.playSound(SoundEvents.ITEM_CROSSBOW_LOADING_END, 1.0F, 1.0F);
                this.coolsIn = 10;
            } else if (!cross && t >= 20 && sees) {
                this.clearActiveItem();
                this.loose(world, foe, BowItem.getPullProgress(t), 2.6F, 0.0F, held);
                this.playSound(SoundEvents.ENTITY_ARROW_SHOOT, 1.0F, 1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
                this.coolsIn = 14;
            }
        } else if (sees && this.coolsIn == 0) {
            this.clearActiveItem();
            this.setCurrentHand(Hand.MAIN_HAND);
        }
    }

    /** Lets an arrow go at somebody: to where they will be, and as much higher as it will fall. */
    private void loose(ServerWorld world, LivingEntity foe, float pull, float speed, float aside, ItemStack with) {
        GuardArrow a = new GuardArrow(world, this);
        a.applyEnchantmentEffects(this, pull);
        if (with.getItem() instanceof CrossbowItem) {
            a.setShotFromCrossbow(true);
            a.setSound(SoundEvents.ITEM_CROSSBOW_HIT);
            a.setPierceLevel((byte)EnchantmentHelper.getLevel(Enchantments.PIERCING, with));
        }
        double t = this.distanceTo(foe) / speed;
        double x = foe.getX() + (foe.getX() - foe.prevX) * t - this.getX(), z = foe.getZ() + (foe.getZ() - foe.prevZ) * t - this.getZ();
        double y = foe.getBodyY(0.55) - a.getY() + 0.026 * t * t;
        Vec3d to = new Vec3d(x, y, z).rotateY((float)Math.toRadians(aside));
        a.setVelocity(to.x, to.y, to.z, speed, 1.2F);
        world.spawnEntity(a);
        this.heard();
    }

    // ------------------------------------------------------------------------------------------------ when there is nobody to fight

    /** Goes along with its owner, and stands by whoever of them lies asleep. */
    private void walkAlong(ServerWorld world) {
        this.state(GOES);
        Vec3d with = this.leader(world);
        if (with == null) {
            this.getNavigation().stop();
            return;
        }
        double far = Math.sqrt(this.squaredDistanceTo(with));
        if (far > 18.0) {
            for (int i = 0; i < 12; i++) {
                BlockPos at = BlockPos.ofFloored(with).add(this.random.nextInt(7) - 3, this.random.nextInt(3) - 1, this.random.nextInt(7) - 3);
                if (Math.abs(at.getX() - with.x) + Math.abs(at.getZ() - with.z) > 2.0 && this.fits(world, at)) {
                    this.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, this.getYaw(), 0.0F);
                    this.getNavigation().stop();
                    break;
                }
            }
        } else if (far > 4.0) {
            if (this.age % 8 == 0) {
                this.getNavigation().startMovingTo(with.x, with.y, with.z, far > 9.0 ? 1.3 : 1.05);
            }
        } else if (far < 3.0) {
            this.getNavigation().stop();
            this.idle(this.getYaw());
        }
    }

    /** Whether it can stand here. */
    private boolean fits(ServerWorld world, BlockPos at) {
        // (a carpet is no wall)
        Box b = this.getDimensions(EntityPose.STANDING).getBoxAt(Vec3d.ofBottomCenter(at)).withMinY(at.getY() + 0.14);
        return com.windykindy49.dreamrift.core.Ground.firm(world, at.down()) && world.isSpaceEmpty(this, b) && !world.containsFluid(b);
    }

    /** With a light in its hand it walks about its post in a ring, stands at every turn of it and looks out into the dark. */
    private void goRound(ServerWorld world) {
        this.state(GOES);
        if (this.waits > 0) {
            this.waits--;
            Vec3d out = this.getPos().subtract(this.home);
            this.idle((float)(MathHelper.atan2(out.z, out.x) * 180.0 / Math.PI) - 90.0F);
            return;
        }
        if (this.getNavigation().isIdle()) {
            if (this.since > 5 && this.onRound > 0 && this.getPos().squaredDistanceTo(this.home) > 4.0 && this.random.nextInt(3) > 0) {
                this.waits = 30 + this.random.nextInt(50);
            }
            for (int i = 0; i < 8; i++) {
                double a = this.onRound++ * Math.PI / 5.0;
                BlockPos at = this.ground(world, this.home.x + Math.cos(a) * ROUND, this.home.y, this.home.z + Math.sin(a) * ROUND);
                if (at != null && this.getNavigation().startMovingTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.72)) {
                    return;
                }
            }
            if (this.getPos().squaredDistanceTo(this.home) > 2.0) {
                this.getNavigation().startMovingTo(this.home.x, this.home.y, this.home.z, 0.8);
            }
            this.waits = 40;
        }
    }

    private BlockPos ground(ServerWorld world, double x, double y, double z) {
        for (int up : new int[]{0, 1, -1, 2, -2, 3, -3}) {
            BlockPos at = BlockPos.ofFloored(x, y + up, z);
            if (this.fits(world, at)) {
                return at;
            }
        }
        return null;
    }

    /** Back to where it stood, to a hair; and then it stands as it stood. */
    private void goHome(ServerWorld world) {
        double far = Math.sqrt(this.squaredDistanceTo(this.home));
        if (this.state() == STANDS && far < 0.6) {
            this.away = 0;
            this.setPosition(this.home);
            this.setVelocity(0.0, 0.0, 0.0);
            this.idle(this.homeYaw);
            return;
        }
        this.state(GOES);
        this.away++;
        if (far < 0.16) {
            this.setPosition(this.home);
            float off = MathHelper.wrapDegrees(this.homeYaw - this.getYaw());
            this.idle(this.getYaw() + MathHelper.clamp(off, -9.0F, 9.0F));
            if (Math.abs(off) < 1.0F) {
                this.state(STANDS);
            }
        } else if (far < 1.3) {
            this.getNavigation().stop();
            this.getMoveControl().moveTo(this.home.x, this.home.y, this.home.z, far < 0.5 ? 0.45 : 0.7);
            if (this.away % 40 == 39 || far < 0.3 && this.away % 10 == 9) {
                this.refreshPositionAndAngles(this.home.x, this.home.y, this.home.z, this.getYaw(), 0.0F);
            }
        } else if (this.away % 10 == 1) {
            this.getNavigation().startMovingTo(this.home.x, this.home.y, this.home.z, 1.0);
        }
        // (if there is no way back, it is there all the same: that is how it is with what one has dreamt)
        if (this.away > (far > 40.0 ? 40 : 300) && far > 1.3) {
            this.vanish(world);
            this.refreshPositionAndAngles(this.home.x, this.home.y, this.home.z, this.homeYaw, 0.0F);
            this.vanish(world);
            this.away = 0;
        }
    }

    private void vanish(ServerWorld world) {
        world.spawnParticles(ModParticles.DREAM_DUST, this.getX(), this.getBodyY(0.5), this.getZ(), 24, 0.25, 0.6, 0.25, 0.02);
    }

    /** Stands facing this way, and now and then turns its helmet a little to one side and to the other. */
    private void idle(float yaw) {
        this.setYaw(yaw);
        this.setBodyYaw(yaw);
        if (--this.glance <= 0) {
            boolean back = this.glanceYaw != 0.0F;
            this.glanceYaw = back ? 0.0F : (this.random.nextFloat() - 0.5F) * 70.0F;
            this.glance = back ? 90 + this.random.nextInt(160) : 30 + this.random.nextInt(40);
            if (!back && this.random.nextInt(3) == 0) {
                this.playSound(Watch.GUARD_STIRS, 0.25F, 1.1F + this.random.nextFloat() * 0.1F);
            }
        }
        float to = yaw + this.glanceYaw;
        this.setHeadYaw(this.headYaw + MathHelper.clamp(MathHelper.wrapDegrees(to - this.headYaw), -6.0F, 6.0F));
        this.setPitch(0.0F);
    }

    // ------------------------------------------------------------------------------------------------ and an armour stand again

    /** The candle is out, or the guard has been beaten: where it had its post there is an armour stand, and on it all it had. */
    private void rest(ServerWorld world, boolean beaten) {
        if (this.over) {
            return;
        }
        this.over = true;
        BURNING.remove(this.candle, this);
        // (what happens on an island is remembered nowhere)
        boolean island = QuietWorld.is(world);
        if (!island) {
            LaidDown.of(world.getServer()).add(this.candle);
        }
        if (this.post != null && !this.dreamt) {
            Muster.leave(world, this.post);
        }
        this.dim(world);
        Vec3d at = this.follows() ? this.safe(world) : this.home;
        if (!Ground.lies(world, BlockPos.ofFloored(at))) {
            at = this.getPos();
        }
        float yaw = this.follows() ? this.getYaw() : this.homeYaw;
        NbtCompound n = this.stand.copy();
        NbtList pos = new NbtList(), turn = new NbtList(), worn = new NbtList(), held = new NbtList();
        pos.add(NbtDouble.of(at.x));
        pos.add(NbtDouble.of(at.y));
        pos.add(NbtDouble.of(at.z));
        turn.add(NbtFloat.of(yaw));
        turn.add(NbtFloat.of(0.0F));
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
            worn.add(this.kept(slot, beaten).writeNbt(new NbtCompound()));
        }
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND}) {
            held.add(this.kept(slot, beaten).writeNbt(new NbtCompound()));
        }
        n.put("Pos", pos);
        n.put("Rotation", turn);
        n.put("Motion", new NbtList());
        n.put("ArmorItems", worn);
        n.put("HandItems", held);
        n.putBoolean("ShowArms", this.arms());
        n.remove("Fire");
        n.remove("FallDistance");
        if (this.hasCustomName()) {
            n.putString("CustomName", Text.Serializer.toJson(this.getCustomName()));
        }
        ArmorStandEntity s = EntityType.ARMOR_STAND.create(world);
        boolean stands = false;
        if (s != null) {
            s.readNbt(n);
            if (world.getEntity(s.getUuid()) != null) {
                s.setUuid(MathHelper.randomUuid(this.random));
            }
            // (whom it minded, it minds again when it gets up the next time: with whoever has got the better of the Bogey)
            s.getCommandTags().removeIf(t -> t.startsWith(MINDS));
            if (this.getCommandTags().contains(QuietGear.SOFT)) {
                // (what has been glued under its boots stays there)
                s.addCommandTag(QuietGear.SOFT);
            }
            if (this.minds() && Muster.won(world.getServer(), this.owner, Muster.Won.BOGEY)) {
                s.addCommandTag(MINDS + this.owner);
            }
            boolean[] did = {false};
            Firm.own(() -> did[0] = world.spawnEntity(s));
            stands = did[0];
        }
        if (stands && beaten && !island) {
            Map<EquipmentSlot, int[]> lost = new EnumMap<>(EquipmentSlot.class);
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                int before = this.has(slot).getDamage(), after = this.kept(slot, true).getDamage();
                if (after > before) {
                    lost.put(slot, new int[]{before, after});
                }
            }
            LaidDown.of(world.getServer()).beaten(world, s.getBlockPos(), s.getUuid(), this.owner, lost);
        }
        if (!stands) {
            // there is no place for a stand here: then for what was on it
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                ItemStack has = this.kept(slot, beaten);
                if (!has.isEmpty()) {
                    this.dropStack(has);
                }
            }
            this.dropStack(new ItemStack(Items.ARMOR_STAND));
        }
        double top = at.y + 1.7 * this.getScaleFactor();
        world.spawnParticles(ParticleTypes.SMOKE, at.x, top, at.z, 7, 0.08, 0.05, 0.08, 0.012);
        world.playSound(null, at.x, top, at.z, Watch.CANDLE_OUT, SoundCategory.NEUTRAL, 0.9F, 1.0F);
        if (beaten) {
            world.playSound(null, this.getX(), this.getBodyY(0.5), this.getZ(), Watch.GUARD_FALLS, SoundCategory.NEUTRAL, 1.2F, 1.0F);
            this.vanish(world);
        }
        this.discard();
    }

    /** What it has in this place, as it goes back: if it has been beaten, a quarter the worse for it, but never broken. */
    private ItemStack kept(EquipmentSlot slot, boolean beaten) {
        ItemStack s = this.has(slot).copy();
        if (beaten && s.isDamageable()) {
            s.setDamage(Math.min(s.getMaxDamage() - 1, s.getDamage() + (int)Math.ceil(s.getMaxDamage() * WORN)));
        }
        return s;
    }

    /** Where it can be set down without being lost: here, if here there is ground; or the nearest place there is; or beside its owner; or where it had its post last. */
    private Vec3d safe(ServerWorld world) {
        BlockPos here = this.getBlockPos();
        if (this.fits(world, here)) {
            return this.getPos();
        }
        Vec3d with = this.leader(world);
        for (BlockPos mid : with == null ? new BlockPos[]{here} : new BlockPos[]{here, BlockPos.ofFloored(with)}) {
            for (BlockPos p : BlockPos.iterateOutwards(mid, 6, 6, 6)) {
                if (this.fits(world, p)) {
                    return Vec3d.ofBottomCenter(p);
                }
            }
        }
        return with != null ? with : this.home;
    }

    @Override
    public void onDeath(DamageSource source) {
        if (this.getWorld() instanceof ServerWorld world) {
            this.rest(world, true);
        }
    }

    /** Whoever takes it out of the world, by whatever means: what it had stays. */
    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy() && !this.over && this.getWorld() instanceof ServerWorld world && !QuietWorld.is(world) && !this.stand.isEmpty()) {
            this.rest(world, false);
            return;
        }
        BURNING.remove(this.candle, this);
        super.remove(reason);
    }

    // ------------------------------------------------------------------------------------------------ what can be done to it

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld() instanceof ServerWorld world && source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            // out of the world, or by the word of an operator: nobody has beaten it, and it is a stand again where it had its post
            this.rest(world, false);
            return true;
        }
        if (source.getAttacker() instanceof ServerPlayerEntity p && Foes.friend(p, this.owner)) {
            return false;
        }
        if (this.state() == RISES || this.state() == SINKS) {
            return false;
        }
        this.struck = true;
        try {
            boolean hit = super.damage(source, amount);
            if (hit && source.getAttacker() instanceof LivingEntity by) {
                this.heard();
                if (this.wants(by)) {
                    // whoever has struck it from afar is not safe there: it goes as far for them as for one that has been pointed out
                    Foes.mark(by, 200);
                }
            }
            return hit;
        } finally {
            this.struck = false;
        }
    }

    /** (A totem in its hand is not used up for it: it would be lost, and there is nobody here to be saved.) */
    @Override
    public ItemStack getStackInHand(Hand hand) {
        ItemStack s = super.getStackInHand(hand);
        return this.struck && s.isOf(Items.TOTEM_OF_UNDYING) ? ItemStack.EMPTY : s;
    }

    /** There is nobody in there for a potion, a poison or a sleep to take hold of. */
    @Override
    public boolean canHaveStatusEffect(StatusEffectInstance effect) {
        return false;
    }

    @Override
    public boolean canUsePortals() {
        return false;
    }

    @Override
    protected boolean canStartRiding(Entity entity) {
        return false;
    }

    @Override
    public boolean canBeLeashedBy(PlayerEntity player) {
        return false;
    }

    @Override
    public boolean canBreatheInWater() {
        return true;
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    @Override
    public boolean canPickUpLoot() {
        return false;
    }

    @Override
    public boolean isBaby() {
        return this.flag(SMALL);
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        return super.getDimensions(pose);
    }

    @Override
    protected float getActiveEyeHeight(EntityPose pose, EntityDimensions dimensions) {
        return dimensions.height * 0.88F;
    }

    @Override
    public EntityGroup getGroup() {
        return EntityGroup.DEFAULT;
    }

    @Override
    public boolean isPushable() {
        return this.state() == GOES && super.isPushable();
    }

    /** At its post it turns nothing but its helmet. */
    @Override
    protected BodyControl createBodyControl() {
        return new BodyControl(this) {
            @Override
            public void tick() {
                if (HollowGuardEntity.this.state() == GOES) {
                    super.tick();
                }
            }
        };
    }

    /** For the pictures: whether it minds strangers (1, 0), whether its flame has sunk (2, 3), and what it does; -1 for as it is. */
    void shown(int how, int state) {
        if (how >= 0) {
            this.flag(how < 2 ? STRANGERS : HUSHED, how == 1 || how == 2);
        }
        if (state >= 0) {
            this.state(state);
        }
    }

    /** For a picture of it: in iron, with a sword and a shield. */
    public void pictured() {
        Item[] worn = {Items.IRON_SWORD, Items.SHIELD, Items.IRON_BOOTS, Items.IRON_LEGGINGS, Items.IRON_CHESTPLATE, Items.IRON_HELMET};
        for (int i = 0; i < worn.length; i++) {
            this.equipStack(EquipmentSlot.values()[i], new ItemStack(worn[i]));
        }
        this.dataTracker.set(STATE, (byte)GOES);
    }

    // ------------------------------------------------------------------------------------------------ what is heard of it

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(Watch.GUARD_STEPS, 0.35F, 0.95F + this.random.nextFloat() * 0.1F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return Watch.GUARD_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }

    // ------------------------------------------------------------------------------------------------ what is written down

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.put("Stand", this.stand);
        nbt.putUuid("Candle", this.candle);
        NbtCompound has = new NbtCompound();
        this.truth.forEach((slot, stack) -> has.put(slot.getName(), stack.writeNbt(new NbtCompound())));
        nbt.put("Has", has);
        nbt.putDouble("HomeX", this.home.x);
        nbt.putDouble("HomeY", this.home.y);
        nbt.putDouble("HomeZ", this.home.z);
        nbt.putFloat("HomeYaw", this.homeYaw);
        nbt.putLong("Lit", this.lit);
        nbt.putInt("Wax", this.wax);
        nbt.putInt("Full", this.full);
        nbt.putByte("State", this.dataTracker.get(STATE));
        nbt.putByte("Flags", this.dataTracker.get(FLAGS));
        if (this.owner != null) {
            nbt.putUuid("Owner", this.owner);
        }
        if (this.light != null) {
            nbt.putLong("Light", this.light.asLong());
        }
        if (this.post != null) {
            nbt.putLong("Post", this.post.asLong());
            nbt.putLong("Stood", this.stood.asLong());
        }
        NbtList pose = new NbtList();
        for (TrackedData<EulerAngle> p : POSE) {
            pose.add(this.dataTracker.get(p).toNbt());
        }
        nbt.put("StandPose", pose);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.stand = nbt.getCompound("Stand");
        this.candle = nbt.containsUuid("Candle") ? nbt.getUuid("Candle") : this.candle;
        NbtCompound has = nbt.getCompound("Has");
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.truth.put(slot, ItemStack.fromNbt(has.getCompound(slot.getName())));
        }
        this.home = nbt.contains("HomeX") ? new Vec3d(nbt.getDouble("HomeX"), nbt.getDouble("HomeY"), nbt.getDouble("HomeZ")) : this.getPos();
        this.homeYaw = nbt.getFloat("HomeYaw");
        this.lit = nbt.getLong("Lit");
        this.wax = nbt.contains("Wax") ? nbt.getInt("Wax") : BURNS;
        this.full = Math.max(1, nbt.getInt("Full"));
        this.owner = nbt.containsUuid("Owner") ? nbt.getUuid("Owner") : null;
        this.light = nbt.contains("Light") ? BlockPos.fromLong(nbt.getLong("Light")) : null;
        this.post = nbt.contains("Post") ? BlockPos.fromLong(nbt.getLong("Post")) : null;
        this.stood = nbt.contains("Post") ? BlockPos.fromLong(nbt.getLong("Stood")) : null;
        this.dataTracker.set(FLAGS, nbt.getByte("Flags"));
        this.dataTracker.set(STATE, nbt.contains("State") ? nbt.getByte("State") : (byte)GOES);
        NbtList pose = nbt.getList("StandPose", NbtElement.LIST_TYPE);
        for (int i = 0; i < POSE.length && i < pose.size(); i++) {
            this.dataTracker.set(POSE[i], new EulerAngle(pose.getList(i)));
        }
        this.loaded = false;
        this.setPersistent();
    }
}
