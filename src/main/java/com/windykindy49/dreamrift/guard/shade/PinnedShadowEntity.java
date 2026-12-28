package com.windykindy49.dreamrift.guard.shade;

import com.windykindy49.dreamrift.guard.Comer;
import com.windykindy49.dreamrift.guard.Dreamt;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.Through;
import com.windykindy49.dreamrift.guard.night.Grounds;
import com.windykindy49.dreamrift.quiet.Guards;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import com.windykindy49.dreamrift.quiet.Stripes;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/**
 * Somebody's shadow, with a pin through it. It does what they do, a moment later: it turns as they turn, crouches when they crouch, walks where it stands. As long as nobody is about it lies on the floor like any
 * other; when an enemy comes it gets up. If they strike, it strikes, with the same weapon and half as hard; if they shoot, it shoots; and if their hand is empty it presses what is before it. It cannot be hurt,
 * for there is nothing to it: only light can wipe it out.
 */
public class PinnedShadowEntity extends Entity implements Dreamt {
    /** By how many ticks it is behind them. */
    public static int LATE = 8;
    /** How hard it strikes, of what they would do. */
    public static float STRENGTH = 0.5F;
    /** How far it strikes, and how far it shoots, in blocks. */
    public static double REACH = 3.5, SHOOTS = 16.0;
    /** Where it is as bright as this there is no shadow. */
    public static int LIGHT = 12;

    public static final int SNEAKS = 1, USES = 2, OTHER_HAND = 4, SITS = 8;
    /** It is there; it goes back to whose it is; it is wiped out. */
    public static final byte STAYS = 0, BACK = 1, WIPED = 2;
    private static final int KEPT = 64, NOTICES = 10;
    private static final TrackedData<Optional<UUID>> OWNER = DataTracker.registerData(PinnedShadowEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<Integer> HOW = DataTracker.registerData(PinnedShadowEntity.class, TrackedDataHandlerRegistry.INTEGER), BLOWS = DataTracker.registerData(PinnedShadowEntity.class, TrackedDataHandlerRegistry.INTEGER),
        AT = DataTracker.registerData(PinnedShadowEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Float> PACE = DataTracker.registerData(PinnedShadowEntity.class, TrackedDataHandlerRegistry.FLOAT), HOP = DataTracker.registerData(PinnedShadowEntity.class, TrackedDataHandlerRegistry.FLOAT),
        LAID = DataTracker.registerData(PinnedShadowEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Boolean> UP = DataTracker.registerData(PinnedShadowEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Byte> GOING = DataTracker.registerData(PinnedShadowEntity.class, TrackedDataHandlerRegistry.BYTE);
    @SuppressWarnings("unchecked")
    private static final TrackedData<ItemStack>[] WORN = new TrackedData[EquipmentSlot.values().length];

    static {
        for (int i = 0; i < WORN.length; i++) {
            WORN[i] = DataTracker.registerData(PinnedShadowEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);
        }
    }

    /** How its owner was in one tick. */
    private static final class Step {
        float yaw, pitch, pace, hop, rested, might;
        int how;
        boolean strikes, known;
        ItemStack hand = ItemStack.EMPTY, other = ItemStack.EMPTY;
    }

    /** One shot of theirs that it has yet to repeat. */
    private record Shot(long due, float hurts) {
    }

    private final Step[] steps = new Step[KEPT];
    private final Deque<Shot> shots = new ArrayDeque<>();
    private long day = -1L, taken;
    private int lit, gone, risen;
    /** It is only dreamt of, on the island of a watch, as it lies by that house awake: nobody has a pin or a shadow the less for it. */
    private boolean dreamt;
    private boolean swung, alone, asleep;
    private double farther = 1.0;
    /** What it has learnt by standing guard in the quiet hour: whoever it strikes every guard has an eye on; and how much harder it strikes. */
    private boolean points;
    private float harder = 1.0F;
    /** For the eyes: how far it has got up, how far its arm is in a blow, and how much of it there is to be seen. */
    public float rise, wasRise, shown, wasShown;
    public int swing = 100;
    private int blowsSeen = -1;
    public Vec3d lunge = Vec3d.ZERO;

    public PinnedShadowEntity(EntityType<? extends PinnedShadowEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
        for (int i = 0; i < KEPT; i++) {
            this.steps[i] = new Step();
        }
    }

    PinnedShadowEntity(ServerWorld world, Vec3d at, PlayerEntity of, long day) {
        this(ShadeGuards.PINNED_SHADOW, world);
        this.refreshPositionAndAngles(at.x, at.y, at.z, of.getYaw(), 0.0F);
        this.day = day;
        this.dataTracker.set(OWNER, Optional.of(of.getUuid()));
        this.dataTracker.set(LAID, lies(world, at, of.getYaw()));
        this.wears(of);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(OWNER, Optional.empty());
        this.dataTracker.startTracking(HOW, 0);
        this.dataTracker.startTracking(BLOWS, 0);
        this.dataTracker.startTracking(AT, -1);
        this.dataTracker.startTracking(PACE, 0.0F);
        this.dataTracker.startTracking(HOP, 0.0F);
        this.dataTracker.startTracking(LAID, 0.0F);
        this.dataTracker.startTracking(UP, false);
        this.dataTracker.startTracking(GOING, STAYS);
        for (TrackedData<ItemStack> w : WORN) {
            this.dataTracker.startTracking(w, ItemStack.EMPTY);
        }
    }

    // ---- what is to be seen of it
    public UUID owner() {
        return this.dataTracker.get(OWNER).orElse(null);
    }

    public boolean is(int how) {
        return (this.dataTracker.get(HOW) & how) != 0;
    }

    public ItemStack worn(EquipmentSlot slot) {
        return this.dataTracker.get(WORN[slot.ordinal()]);
    }

    public float pace() {
        return this.dataTracker.get(PACE);
    }

    public float hop() {
        return this.dataTracker.get(HOP);
    }

    /** Which way it lies when it lies. */
    public float laid() {
        return this.dataTracker.get(LAID);
    }

    /** Whether it stands. */
    public boolean up() {
        return this.dataTracker.get(UP);
    }

    public byte going() {
        return this.dataTracker.get(GOING);
    }

    /** Whom it strikes at, or null. */
    public Entity at() {
        int id = this.dataTracker.get(AT);
        return id < 0 ? null : this.getWorld().getEntityById(id);
    }

    /** How often it has struck, for checks. */
    int blows() {
        return this.dataTracker.get(BLOWS);
    }

    private <T> void say(TrackedData<T> what, T now) {
        if (!this.dataTracker.get(what).equals(now)) {
            this.dataTracker.set(what, now);
        }
    }

    private void wear(EquipmentSlot slot, ItemStack stack) {
        if (!ItemStack.areEqual(stack, this.worn(slot))) {
            this.dataTracker.set(WORN[slot.ordinal()], stack.copy());
        }
    }

    private void wears(PlayerEntity p) {
        for (EquipmentSlot s : EquipmentSlot.values()) {
            if (s.getType() == EquipmentSlot.Type.ARMOR) {
                this.wear(s, p.getEquippedStack(s));
            }
        }
    }

    /** Which way it falls: away from whoever pins it, or as near to that as there is floor for the whole length of it. */
    private static float lies(ServerWorld world, Vec3d at, float yaw) {
        float best = yaw;
        int most = -1;
        for (int turn : new int[]{0, 30, -30, 60, -60, 90, -90, 130, -130, 180}) {
            double a = Math.toRadians(yaw + turn);
            int n = 0;
            for (double far = 0.5; far < 2.2; far += 0.4) {
                Vec3d there = at.add(-Math.sin(a) * far, 0.0, Math.cos(a) * far);
                net.minecraft.util.math.Box spot = new net.minecraft.util.math.Box(there, there).expand(0.12, 0.0, 0.12);
                n += world.isSpaceEmpty(spot.stretch(0.0, 0.3, 0.0).offset(0.0, 0.02, 0.0)) && !world.isSpaceEmpty(spot.stretch(0.0, -0.1, 0.0)) ? 1 : 0;
            }
            if (n > most) {
                most = n;
                best = yaw + turn;
            }
        }
        return MathHelper.wrapDegrees(best);
    }

    // ------------------------------------------------------------------------------------------------ where there is no shadow

    /** Whether it is too bright here for any shadow. */
    static boolean bright(ServerWorld world, BlockPos pos) {
        return Math.max(world.getLightLevel(LightType.BLOCK, pos), world.getLightLevel(LightType.SKY, pos) - world.getAmbientDarkness()) >= LIGHT;
    }

    // ------------------------------------------------------------------------------------------------ the tick

    @Override
    public void tick() {
        super.tick();
        if (!(this.getWorld() instanceof ServerWorld w)) {
            this.seen();
            return;
        }
        if (this.going() != STAYS) {
            if (++this.gone > 18) {
                this.discard();
            }
            return;
        }
        boolean hushed = Foes.hushed(w, this.getPos());
        if (this.age % 20 == 1 && !this.dreamt && !Shadows.mine(w.getServer(), this.owner(), this.getUuid())) {
            // whoever it belonged to has had it back meanwhile
            this.discard();
            return;
        }
        if (this.age % 10 == 0 && this.looksAbout(w, hushed)) {
            return;
        }
        ServerPlayerEntity p = this.owner() == null ? null : w.getServer().getPlayerManager().getPlayer(this.owner());
        if (p == null) {
            return;
        }
        Step then = this.steps[(int)Math.floorMod(this.taken - LATE(), (long)KEPT)];
        this.take(p);
        if (this.taken <= LATE() || !then.known) {
            return;
        }
        this.repeats(w, p, then, hushed || this.alone || this.asleep);
    }

    private static int LATE() {
        return MathHelper.clamp(LATE, 0, KEPT - 2);
    }

    /** Twice a second: whether it is too bright, whether it is morning, whether there is anybody about. Says whether that was the end of it. */
    private boolean looksAbout(ServerWorld w, boolean hushed) {
        this.lit = bright(w, this.getBlockPos()) ? this.lit + 1 : 0;
        if (this.lit >= 2) {
            this.wiped(w);
            return true;
        }
        // (by the first light it goes home, but on an island, where it is night till the watch is over; and where there is no floor any more there is nothing to be pinned to)
        if (Grounds.day(w) != this.day && !QuietWorld.is(w) || w.isSpaceEmpty(this, this.getBoundingBox().offset(0.0, -0.4, 0.0))) {
            this.home(w);
            return true;
        }
        this.alone = !Muster.attended(w, this.getPos(), this.owner());
        this.asleep = Grounds.nightmare(w, this.getBlockPos());
        this.farther = Grounds.sight(w, this.getBlockPos(), this.owner());
        this.points = Stripes.knows(w, this.getBlockPos());
        this.harder = (float)Stripes.grim(w, this.getBlockPos());
        if (this.age % 200 == 0) {
            this.enters(w);
        }
        boolean foe = !hushed && !this.alone && !this.asleep && Foes.first(w, this.chest(), NOTICES * this.farther, this::foe) != null;
        this.risen = foe ? 40 : Math.max(0, this.risen - 10);
        this.say(UP, this.risen > 0);
        return false;
    }

    /** Whether the line of this place on the roll is free, or its own: where a flower stands or a rug lies it is theirs, and with it what is written there of them. */
    private boolean lined(ServerWorld w) {
        String who = Muster.who(w, this.getBlockPos());
        return who == null || who.equals(this.getType().getTranslationKey());
    }

    /** It is on the roll; off it by itself a minute after nobody has said so any more. */
    void enters(ServerWorld w) {
        if (this.dreamt || !this.lined(w)) {
            return;
        }
        Muster.enter(w, this.getBlockPos(), this.owner(), this.getType().getTranslationKey(), w.getServer().getOverworld().getTime() + 1200L);
    }

    /** Takes down how its owner is now. */
    private void take(ServerPlayerEntity p) {
        Step was = this.steps[(int)Math.floorMod(this.taken - 1L, (long)KEPT)], now = this.steps[(int)(this.taken % KEPT)];
        now.known = true;
        now.yaw = p.getYaw();
        now.pitch = p.getPitch();
        double dx = p.getX() - p.prevX, dz = p.getZ() - p.prevZ, went = Math.sqrt(dx * dx + dz * dz);
        now.pace = went > 2.0 ? 0.0F : (float)Math.min(1.0, went * 4.0);
        BlockPos under = p.getBlockPos();
        now.hop = p.isOnGround() || p.hasVehicle() || p.getAbilities().flying || p.isTouchingWater() ? 0.0F : (float)MathHelper.clamp(p.getY() - this.floor(p, under), 0.0, 1.3);
        boolean uses = p.isUsingItem();
        now.how = (p.isInSneakingPose() ? SNEAKS : 0) | (uses ? USES : 0) | (uses && p.getActiveHand() == Hand.OFF_HAND ? OTHER_HAND : 0) | (p.hasVehicle() ? SITS : 0);
        now.hand = same(was.hand, p.getMainHandStack());
        now.other = same(was.other, p.getOffHandStack());
        now.rested = p.getAttackCooldownProgress(0.5F);
        // a swing is new in the one tick after it was begun
        boolean fresh = p.handSwinging && p.handSwingTicks < 0;
        // (whoever only looks on lifts no hand anywhere)
        now.strikes = fresh && !this.swung && !p.isSpectator();
        this.swung = fresh;
        if (now.strikes) {
            // (the swing itself has already tired the arm: what counts is how rested it was before)
            now.rested = was.known ? was.rested : 1.0F;
            now.might = (float)p.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        }
        this.taken++;
        if (this.taken % 10L == 0L) {
            this.wears(p);
        }
    }

    private static ItemStack same(ItemStack was, ItemStack now) {
        return ItemStack.areEqual(was, now) ? was : now.copy();
    }

    /** How high the ground is that they have jumped off. */
    private double floor(ServerPlayerEntity p, BlockPos under) {
        for (int i = 0; i < 3; i++) {
            if (!p.getWorld().getBlockState(under.down(i)).getCollisionShape(p.getWorld(), under.down(i)).isEmpty()) {
                return under.getY() - i + p.getWorld().getBlockState(under.down(i)).getCollisionShape(p.getWorld(), under.down(i)).getMax(net.minecraft.util.math.Direction.Axis.Y);
            }
        }
        return p.getY();
    }

    /** And does as they did. */
    private void repeats(ServerWorld w, ServerPlayerEntity p, Step s, boolean idle) {
        Entity at = this.at();
        if (at == null) {
            this.setYaw(s.yaw);
            this.setPitch(s.pitch);
        } else if (!at.isAlive() || --this.struck <= 0) {
            this.say(AT, -1);
        }
        this.say(HOW, s.how);
        this.say(PACE, Math.round(s.pace * 8.0F) / 8.0F);
        this.say(HOP, Math.round(s.hop * 16.0F) / 16.0F);
        this.wear(EquipmentSlot.MAINHAND, s.hand);
        this.wear(EquipmentSlot.OFFHAND, s.other);
        if (s.strikes) {
            this.say(BLOWS, this.blows() + 1);
            if (!idle) {
                this.strikes(w, p, s);
            }
        }
        while (!this.shots.isEmpty() && this.shots.peek().due <= this.taken) {
            Shot shot = this.shots.poll();
            if (!idle) {
                this.shoots(w, shot);
            }
        }
    }

    private int struck;

    // ------------------------------------------------------------------------------------------------ what it does

    /** A monster; and whoever has been pointed out as an enemy, where players may fight. */
    private boolean foe(LivingEntity e) {
        return Foes.monster(e, Comer.Blow.IRON) || Foes.marked(e) && Foes.stranger(e, this.owner()) && Grounds.war((ServerWorld)this.getWorld());
    }

    private Vec3d chest() {
        return this.getPos().add(0.0, 1.2, 0.0);
    }

    private LivingEntity near(ServerWorld w, double reach) {
        Vec3d from = this.chest();
        return Foes.first(w, from, reach * this.farther, e -> this.foe(e) && Through.shown(e) && (Through.clear(w, from, e.getPos().add(0.0, e.getHeight() * 0.55, 0.0), e) || Through.clear(w, from, e.getEyePos(), e)));
    }

    /** It turns to somebody and is at them. */
    private void turnsTo(LivingEntity e, int ticks) {
        Vec3d v = e.getPos().subtract(this.getPos());
        this.setYaw((float)Math.toDegrees(Math.atan2(-v.x, v.z)));
        this.setPitch((float)-Math.toDegrees(Math.atan2(e.getBodyY(0.5) - this.getY() - 1.5, Math.hypot(v.x, v.z))));
        this.say(AT, e.getId());
        this.struck = ticks;
        this.risen = Math.max(this.risen, 40);
        this.say(UP, true);
    }

    private void strikes(ServerWorld w, ServerPlayerEntity p, Step s) {
        LivingEntity e = this.near(w, REACH);
        if (e == null) {
            if (s.hand.isEmpty()) {
                this.presses(w, p, s);
            }
            return;
        }
        this.turnsTo(e, 7);
        // as hard as the arm was rested, like any blow
        float rested = 0.2F + s.rested * s.rested * 0.8F, hurts = (s.might * rested + EnchantmentHelper.getAttackDamage(s.hand, e.getGroup()) * s.rested) * STRENGTH * this.harder;
        w.playSound(null, this.getX(), this.getY() + 1.0, this.getZ(), ShadeGuards.SHADOW_STRIKES, SoundCategory.NEUTRAL, 0.8F, 0.92F + w.random.nextFloat() * 0.16F);
        if (Through.softly(e, ShadeGuards.byShadow(w), hurts)) {
            if (this.points) {
                Foes.mark(e, 60);
            }
            Vec3d v = e.getPos().subtract(this.getPos());
            e.takeKnockback(0.2 + (0.4 * s.rested + 0.5 * EnchantmentHelper.getLevel(net.minecraft.enchantment.Enchantments.KNOCKBACK, s.hand)) * STRENGTH, -v.x, -v.z);
            int fire = EnchantmentHelper.getLevel(net.minecraft.enchantment.Enchantments.FIRE_ASPECT, s.hand);
            if (fire > 0) {
                e.setOnFireFor(fire * 2);
            }
            Shadows.struck(p, e);
        }
    }

    /** With an empty hand, and nobody there to push, it presses what is before it: a button, a door, a bell. */
    private void presses(ServerWorld w, ServerPlayerEntity p, Step s) {
        if (!p.getMainHandStack().isEmpty()) {
            // (they have taken something in their hand meanwhile: that is none of its business, and is not to be used on a door they are nowhere near)
            return;
        }
        Vec3d eye = this.getPos().add(0.0, (s.how & SNEAKS) != 0 ? 1.27 : 1.62, 0.0), look = Vec3d.fromPolar(s.pitch, s.yaw);
        BlockHitResult hit = w.raycast(new RaycastContext(eye, eye.add(look.multiply(3.2)), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, this));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        BlockState state = w.getBlockState(hit.getBlockPos());
        if (!state.isIn(ShadeGuards.PRESSES) || !w.canPlayerModifyAt(p, hit.getBlockPos()) || UseBlockCallback.EVENT.invoker().interact(p, w, Hand.MAIN_HAND, hit) != ActionResult.PASS) {
            return;
        }
        this.risen = Math.max(this.risen, 20);
        this.say(UP, true);
        if (state.onUse(w, p, Hand.MAIN_HAND, hit).isAccepted()) {
            w.playSound(null, hit.getBlockPos(), ShadeGuards.SHADOW_PRESSES, SoundCategory.NEUTRAL, 0.6F, 0.95F + w.random.nextFloat() * 0.1F);
        }
    }

    /** Its owner has let something fly, that hurts so much. */
    void shot(float hurts) {
        if (this.shots.size() < 12) {
            this.shots.add(new Shot(this.taken + LATE(), hurts));
        }
    }

    private void shoots(ServerWorld w, Shot shot) {
        LivingEntity e = this.near(w, SHOOTS);
        if (e == null) {
            return;
        }
        this.turnsTo(e, 10);
        Vec3d from = this.getPos().add(0.0, 1.45, 0.0);
        w.spawnEntity(new ShadowShotEntity(w, from, e, shot.hurts * STRENGTH * this.harder));
        w.playSound(null, from.x, from.y, from.z, ShadeGuards.SHADOW_SHOOTS, SoundCategory.NEUTRAL, 0.8F, 0.95F + w.random.nextFloat() * 0.1F);
    }

    // ------------------------------------------------------------------------------------------------ how it ends

    private void goes(ServerWorld w, byte how) {
        this.dataTracker.set(GOING, how);
        this.say(AT, -1);
        this.say(UP, how == WIPED);
        if (!this.dreamt && this.lined(w)) {
            Muster.leave(w, this.getBlockPos());
        }
    }

    /** It is with whoever it belongs to again, and the pin with it. */
    void home(ServerWorld w) {
        if (this.going() == STAYS) {
            this.goes(w, BACK);
            w.playSound(null, this.getX(), this.getY(), this.getZ(), ShadeGuards.SHADOW_BACK, SoundCategory.NEUTRAL, 0.8F, 1.0F);
            if (!this.dreamt) {
                Shadows.back(w.getServer(), this.owner());
            }
        }
    }

    @Override
    public void dreamt(Vec3d off) {
        this.dreamt = true;
    }

    boolean dreamt() {
        return this.dreamt;
    }

    /** A light has wiped it out. The pin lies there; its owner has no shadow till the morning. */
    void wiped(ServerWorld w) {
        if (this.going() == STAYS) {
            this.goes(w, WIPED);
            w.playSound(null, this.getX(), this.getY(), this.getZ(), ShadeGuards.SHADOW_FADES, SoundCategory.NEUTRAL, 1.0F, 1.0F);
            if (this.dreamt) {
                return;
            }
            Shadows.wiped(w.getServer(), this.owner());
            net.minecraft.entity.ItemEntity pin = new net.minecraft.entity.ItemEntity(w, this.getX(), this.getY() + 0.15, this.getZ(), new ItemStack(ShadeGuards.SHADOW_PIN), 0.0, 0.1, 0.0);
            pin.setNeverDespawn();
            w.spawnEntity(pin);
        }
    }

    /** Pulled out by whoever has put it in. */
    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND || this.going() != STAYS || this.dreamt) {
            return ActionResult.PASS;
        }
        if (this.getWorld() instanceof ServerWorld w) {
            if (player.getUuid().equals(this.owner()) || player.getAbilities().creativeMode) {
                this.home(w);
                if (QuietWorld.is(w) && player instanceof ServerPlayerEntity p && !p.getAbilities().creativeMode) {
                    // (there the pin is only the likeness of one, and is in their pocket again at once, with the light that was in it)
                    p.getInventory().offerOrDrop(new ItemStack(ShadeGuards.SHADOW_PIN));
                    Guards.back(p);
                }
            } else {
                player.sendMessage(Text.translatable("message.dreamrift.shadow_pin.not_yours"), true);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    // ------------------------------------------------------------------------------------------------ for whoever looks at it

    /** For a page: the shadow of whoever reads it, on its feet. */
    public void pictured(PlayerEntity reader) {
        this.dataTracker.set(OWNER, Optional.of(reader.getUuid()));
        this.rise = this.wasRise = this.shown = this.wasShown = 1.0F;
        this.onPage = true;
        this.wears(reader);
        this.wear(EquipmentSlot.MAINHAND, reader.getMainHandStack().getItem() instanceof net.minecraft.item.ToolItem ? reader.getMainHandStack() : new ItemStack(net.minecraft.item.Items.IRON_SWORD));
    }

    public boolean onPage() {
        return this.onPage;
    }

    private boolean onPage;

    private void seen() {
        this.wasRise = this.rise;
        this.wasShown = this.shown;
        this.rise = MathHelper.clamp(this.rise + (this.up() ? 0.14F : -0.07F), 0.0F, 1.0F);
        this.shown = MathHelper.clamp(this.shown + (this.going() != STAYS ? -0.08F : 0.10F), 0.0F, 1.0F);
        int blows = this.blows();
        if (blows != this.blowsSeen) {
            this.swing = this.blowsSeen < 0 ? 100 : 0;
            this.blowsSeen = blows;
        } else {
            this.swing++;
        }
        Entity at = this.at();
        Vec3d to = at == null ? Vec3d.ZERO : at.getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0);
        double far = to.length();
        this.lunge = far < 0.01 || this.swing > 7 ? Vec3d.ZERO : to.multiply(Math.min(1.5, Math.max(0.0, far - 0.9)) / far * Math.sin(Math.PI * MathHelper.clamp((this.swing + 1.0) / 8.0, 0.0, 1.0)));
    }

    // ------------------------------------------------------------------------------------------------ there is nothing to it

    @Override
    public boolean canHit() {
        return this.going() == STAYS;
    }

    /** (A hand can take hold of the pin; an arrow flies through.) */
    @Override
    public boolean canBeHitByProjectile() {
        return false;
    }

    @Override
    public boolean handleAttack(Entity attacker) {
        return true;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    @Override
    public net.minecraft.block.piston.PistonBehavior getPistonBehavior() {
        return net.minecraft.block.piston.PistonBehavior.IGNORE;
    }

    @Override
    public boolean canUsePortals() {
        return false;
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(ShadeGuards.SHADOW_PIN);
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 96.0 * 96.0;
    }

    // ---- what is kept
    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.dataTracker.set(OWNER, nbt.containsUuid("Owner") ? Optional.of(nbt.getUuid("Owner")) : Optional.empty());
        this.dataTracker.set(LAID, nbt.getFloat("Laid"));
        this.day = nbt.getLong("Day");
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        if (this.owner() != null) {
            nbt.putUuid("Owner", this.owner());
        }
        nbt.putFloat("Laid", this.laid());
        nbt.putLong("Day", this.day);
    }
}
