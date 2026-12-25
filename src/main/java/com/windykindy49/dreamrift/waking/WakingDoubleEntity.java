package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Somebody with one's own face. He wears what one wears and is called what one is called, but for two letters. He does what one has done, and nothing
 * one has never done. What he is about at any time is in his {@link Mind}; by himself he only stands there. He holds everything in the other hand, as
 * one's reflection does. The same shape, without a mind of its own, is left where a mask of him is thrown ({@link SecondFace}).
 */
public class WakingDoubleEntity extends PathAwareEntity {
    /** What goes on in him. On the server only. */
    interface Mind {
        void tick(WakingDoubleEntity self, ServerWorld world);

        /** Whether a blow does anything to him at all. */
        default boolean strikes(WakingDoubleEntity self, DamageSource source, float amount) {
            return false;
        }

        /** He has been struck down. */
        default void fell(WakingDoubleEntity self) {
        }

        /** Struck down, whether he gives in and stays, instead of coming apart. */
        default boolean yields(WakingDoubleEntity self) {
            return false;
        }
    }

    private static final TrackedData<Optional<UUID>> WHO = DataTracker.registerData(WakingDoubleEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<String> NAME = DataTracker.registerData(WakingDoubleEntity.class, TrackedDataHandlerRegistry.STRING);
    /** Which parts of the skin are worn over the others: as its owner wears them. */
    private static final TrackedData<Byte> PARTS = DataTracker.registerData(WakingDoubleEntity.class, TrackedDataHandlerRegistry.BYTE);
    /** Whether he has the key at his belt. */
    private static final TrackedData<Boolean> KEY = DataTracker.registerData(WakingDoubleEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** What he has had to give back, a bit for each {@link Table.Part}; and whether he holds out his hand. */
    private static final TrackedData<Integer> LOST = DataTracker.registerData(WakingDoubleEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> HOLDS_OUT = DataTracker.registerData(WakingDoubleEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** Where the float of his rod lies, while he has cast it. */
    private static final TrackedData<Optional<BlockPos>> LINE = DataTracker.registerData(WakingDoubleEntity.class, TrackedDataHandlerRegistry.OPTIONAL_BLOCK_POS);
    Mind mind;
    /** Whether it can be walked into, as a person can. */
    private boolean body;
    private double walked;

    public WakingDoubleEntity(EntityType<? extends WakingDoubleEntity> type, World world) {
        super(type, world);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 1.0)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(WHO, Optional.empty());
        this.dataTracker.startTracking(NAME, "");
        this.dataTracker.startTracking(PARTS, (byte)127);
        this.dataTracker.startTracking(KEY, false);
        this.dataTracker.startTracking(LOST, 0);
        this.dataTracker.startTracking(HOLDS_OUT, false);
        this.dataTracker.startTracking(LINE, Optional.empty());
    }

    // ------------------------------------------------------------------------------------------------ whose face it is

    /** Makes him in the image of this player as they are now: the skin, the other hand, what they wear and hold; the name with two letters changed about. */
    static WakingDoubleEntity of(ServerPlayerEntity player, ServerWorld world, Mind mind) {
        WakingDoubleEntity self = WakingThings.DOUBLE.create(world);
        self.dataTracker.set(WHO, Optional.of(player.getUuid()));
        self.dataTracker.set(NAME, player.getGameProfile().getName());
        self.dataTracker.set(PARTS, player.getDataTracker().get(PARTS_OF_PLAYER));
        self.mind = mind;
        self.setLeftHanded(player.getMainArm() == Arm.RIGHT);
        self.setCustomName(Text.literal(called(player)));
        self.setCustomNameVisible(true);
        self.wear(player);
        self.setAiDisabled(true);
        self.setInvulnerable(true);
        self.setNoGravity(true);
        return self;
    }

    private static final TrackedData<Byte> PARTS_OF_PLAYER = PlayerParts.key();

    /**
     * What he is called: one's own name with two letters changed about, always the same two, so that one can come to know it. But he learns, and by the sixth morning he has it right.
     * Whoever stands by one when all is settled is called as he was at first: other people have to tell the two apart.
     */
    static String called(ServerPlayerEntity player) {
        com.windykindy49.dreamrift.core.Dreamer d = Waking.dreamer(player);
        String name = player.getGameProfile().getName();
        return d != null && !WakingData.passed(d) && WakingData.stage(d) >= LEARNT ? name : Oddities.swapped(name, new java.util.Random(player.getUuid().getLeastSignificantBits()));
    }

    /** After so many mornings he has one's name right. */
    static final int LEARNT = 5;

    /** By how much he is late in all he does, in ticks: half a second at first, and less with every morning he has had to learn in. */
    static int late(ServerPlayerEntity player) {
        com.windykindy49.dreamrift.core.Dreamer d = Waking.dreamer(player);
        return MathHelper.clamp(12 - (d == null ? 0 : WakingData.stage(d)), 6, 10);
    }

    /** Puts on copies of what the player wears and holds now: the look of it, not the thing. */
    void wear(ServerPlayerEntity player) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.equipStack(slot, copy(player.getEquippedStack(slot)));
            this.setEquipmentDropChance(slot, 0.0F);
        }
    }

    /** The same after what one has at home, when one has nothing on one here. */
    void wear(net.minecraft.entity.player.PlayerInventory real) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = switch (slot) {
                case MAINHAND -> real.getStack(0);
                case OFFHAND -> real.offHand.get(0);
                default -> real.armor.get(slot.getEntitySlotId());
            };
            this.equipStack(slot, copy(stack));
            this.setEquipmentDropChance(slot, 0.0F);
        }
    }

    // ------------------------------------------------------------------------------------------------ what he has given back

    boolean lost(Table.Part part) {
        return this.lost(part.ordinal());
    }

    /** By number: 0 to 3 what he wears from the head down, 4 the weapon and the hand that held it, 5 the shield and the other hand, 6 the voice, 7 the name, 8 the face. */
    public boolean lost(int part) {
        return (this.dataTracker.get(LOST) & 1 << part) != 0;
    }

    public boolean holdsOut() {
        return this.dataTracker.get(HOLDS_OUT);
    }

    void holdsOut(boolean yes) {
        this.dataTracker.set(HOLDS_OUT, yes);
    }

    /** This was never his. */
    void lose(Table.Part part) {
        this.dataTracker.set(LOST, this.dataTracker.get(LOST) | part.bit());
        switch (part) {
            case HELMET -> this.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
            case CHEST -> this.equipStack(EquipmentSlot.CHEST, ItemStack.EMPTY);
            case LEGS -> this.equipStack(EquipmentSlot.LEGS, ItemStack.EMPTY);
            case BOOTS -> this.equipStack(EquipmentSlot.FEET, ItemStack.EMPTY);
            case WEAPON -> this.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            case SHIELD -> this.equipStack(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            case NAME -> this.setCustomNameVisible(false);
            default -> {
            }
        }
    }

    void loseAll() {
        for (Table.Part part : Table.Part.values()) {
            this.lose(part);
        }
    }

    /** Another who has lost the same. */
    void lostAs(WakingDoubleEntity of) {
        this.dataTracker.set(LOST, of.dataTracker.get(LOST));
    }

    /** He is given all of it back, by the one whose it is. */
    void whole() {
        this.dataTracker.set(LOST, 0);
        this.setCustomNameVisible(true);
    }

    void key(boolean has) {
        this.dataTracker.set(KEY, has);
    }

    public boolean hasKey() {
        return this.dataTracker.get(KEY);
    }

    /** A thing as it looks: what it is, how it shines, how it is dyed and trimmed, and what it is enchanted with; not what is kept in it. */
    static ItemStack copy(ItemStack of) {
        if (of.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack copy = new ItemStack(of.getItem());
        NbtCompound from = of.getNbt();
        if (from != null) {
            for (String key : new String[]{"Enchantments", "Trim", "CustomModelData", "SkullOwner", "Potion", "BlockEntityTag"}) {
                NbtElement e = from.get(key);
                if (e == null) {
                    continue;
                }
                if (key.equals("BlockEntityTag")) {
                    // of a shield its pattern; of a box what is in it is nobody's to see
                    NbtCompound was = from.getCompound(key), pattern = new NbtCompound();
                    for (String k : new String[]{"Patterns", "Base", "id"}) {
                        if (was.contains(k)) {
                            pattern.put(k, was.get(k).copy());
                        }
                    }
                    if (!pattern.isEmpty() && was.contains("Patterns")) {
                        copy.getOrCreateNbt().put(key, pattern);
                    }
                } else {
                    copy.getOrCreateNbt().put(key, e.copy());
                }
            }
            if (from.getCompound("display").contains("color")) {
                copy.getOrCreateSubNbt("display").putInt("color", from.getCompound("display").getInt("color"));
            }
        }
        if (copy.isDamageable()) {
            copy.getOrCreateNbt().putBoolean("Unbreakable", true);
        }
        return copy;
    }

    public UUID who() {
        return this.dataTracker.get(WHO).orElse(null);
    }

    public String whoName() {
        return this.dataTracker.get(NAME);
    }

    public boolean part(int bit) {
        return (this.dataTracker.get(PARTS) & bit) != 0;
    }

    /** From here on he goes about on his own feet, is as heavy as anybody and can be struck. */
    void alive() {
        this.setAiDisabled(false);
        this.setInvulnerable(false);
        this.setNoGravity(false);
        this.body = true;
    }

    /** He goes about a house as whoever lives in it does: through its doors, and shuts them behind him. */
    void goesIndoors() {
        if (this.getNavigation() instanceof net.minecraft.entity.ai.pathing.MobNavigation ways) {
            ways.setCanPathThroughDoors(true);
            ways.setCanEnterOpenDoors(true);
            this.goalSelector.add(1, new net.minecraft.entity.ai.goal.LongDoorInteractGoal(this, true));
        }
    }

    /** He casts his rod out there, or, with null, has drawn it in. */
    void casts(BlockPos into) {
        this.dataTracker.set(LINE, Optional.ofNullable(into));
    }

    public BlockPos casting() {
        return this.dataTracker.get(LINE).orElse(null);
    }

    // ------------------------------------------------------------------------------------------------ what he does

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld() instanceof ServerWorld world) {
            if (this.mind != null) {
                this.mind.tick(this, world);
            } else if (this.age > 40) {
                // a face nobody has in mind any more
                this.discard();
            }
        }
    }

    @Override
    public void tickMovement() {
        this.tickHandSwing();
        super.tickMovement();
    }

    /** He is here now, looking there. For minds that carry him along instead of letting him walk. */
    void at(Vec3d pos, float yaw, float pitch) {
        double dx = pos.x - this.getX(), dz = pos.z - this.getZ();
        this.setPosition(pos.x, pos.y, pos.z);
        this.look(yaw, pitch);
        this.setBodyYaw(yaw);
        this.setOnGround(true);
        this.walked += Math.sqrt(dx * dx + dz * dz);
    }

    void look(float yaw, float pitch) {
        this.setYaw(yaw);
        this.setHeadYaw(yaw);
        this.setPitch(pitch);
    }

    /** Turns to look at this spot, no faster than so many degrees at a time. */
    void face(Vec3d at, float most) {
        double dx = at.x - this.getX(), dy = at.y - this.getEyeY(), dz = at.z - this.getZ();
        float yaw = (float)(MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F, pitch = (float)(-MathHelper.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI);
        float y = this.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(yaw - this.getYaw()), -most, most);
        this.look(y, this.getPitch() + MathHelper.clamp(pitch - this.getPitch(), -most, most));
    }

    void crouch(boolean yes) {
        if (yes != this.isSneaking()) {
            this.setSneaking(yes);
            this.setPose(yes ? EntityPose.CROUCHING : EntityPose.STANDING);
        }
    }

    /** The sound of a step on what lies under this spot; heard where it is made, which need not be where he is. */
    void step(Vec3d at, float volume) {
        BlockPos under = BlockPos.ofFloored(at.x, at.y - 0.2, at.z);
        BlockState st = this.getWorld().getBlockState(under);
        if (!st.isAir()) {
            BlockSoundGroup g = st.getSoundGroup();
            this.getWorld().playSound(null, at.x, at.y, at.z, g.getStepSound(), SoundCategory.PLAYERS, g.getVolume() * volume, g.getPitch());
        }
    }

    /** How far he has been carried since the last time this was asked. */
    double walked() {
        double w = this.walked;
        this.walked = 0.0;
        return w;
    }

    /** He is not there any more: what he was sewn of comes undone. */
    void apart() {
        if (this.getWorld() instanceof ServerWorld world && !this.isRemoved()) {
            world.spawnParticles(WakingThings.STITCH_PARTICLE, this.getX(), this.getY() + 0.95, this.getZ(), 26, 0.28, 0.55, 0.28, 0.0);
            world.spawnParticles(ModParticles.DREAM_DUST, this.getX(), this.getY() + 0.9, this.getZ(), 14, 0.25, 0.5, 0.25, 0.015);
            world.playSound(null, this.getX(), this.getY() + 1.0, this.getZ(), WakingThings.APART, SoundCategory.NEUTRAL, 0.8F, 0.95F + world.random.nextFloat() * 0.1F);
        }
        this.discard();
    }

    // ------------------------------------------------------------------------------------------------ blows

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isOf(DamageTypes.OUT_OF_WORLD) || source.isOf(DamageTypes.GENERIC_KILL)) {
            this.discard();
            return true;
        }
        return !this.getWorld().isClient() && this.mind != null && this.mind.strikes(this, source, amount) && super.damage(source, amount);
    }

    @Override
    public void onDeath(DamageSource source) {
        if (this.mind != null && this.mind.yields(this)) {
            this.setHealth(1.0F);
            return;
        }
        // he does not lie down and die: he comes apart
        if (this.mind != null) {
            this.mind.fell(this);
        }
        this.apart();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }

    /** Half a tone lower than one's own voice. */
    @Override
    public float getSoundPitch() {
        return super.getSoundPitch() * 0.944F;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.PLAYERS;
    }

    // ------------------------------------------------------------------------------------------------ what he is not

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return this.body;
    }

    @Override
    protected void pushAway(Entity entity) {
        if (this.body) {
            super.pushAway(entity);
        }
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    protected void dropEquipment(DamageSource source, int lootingMultiplier, boolean allowDrops) {
    }

    @Override
    public boolean canPickUpLoot() {
        return false;
    }

    @Override
    public boolean canBeLeashedBy(PlayerEntity player) {
        return false;
    }

    @Override
    public boolean canUsePortals() {
        return false;
    }

    @Override
    protected float getActiveEyeHeight(EntityPose pose, net.minecraft.entity.EntityDimensions dimensions) {
        return pose == EntityPose.CROUCHING ? 1.27F : 1.62F;
    }

    @Override
    public double getHeightOffset() {
        return -0.35;
    }

    /** One with a face is known at once, however far; nobody mistakes him for a beast. */
    @Override
    public boolean canTarget(LivingEntity target) {
        return super.canTarget(target) && !(target instanceof WakingDoubleEntity);
    }

    void swing() {
        this.swingHand(Hand.MAIN_HAND);
    }
}
