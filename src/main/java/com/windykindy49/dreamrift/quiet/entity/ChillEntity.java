package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.PillowItem;
import com.windykindy49.dreamrift.quiet.QuietThings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.CarpetBlock;
import net.minecraft.block.DyedCarpetBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The Chill. He means no harm: he is frozen to the bone, and an egg is the only warm thing far and wide, so he goes down on his knees by it and takes it in his arms, and it grows cold. Whoever strikes him feels it in their
 * own fingers. A fire on his way is as good to him, for a while; and one who gives him something to put about his shoulders has a friend, and sees him go.
 */
public class ChillEntity extends NightEntity {
    /** How much warmth he takes in a second; how much more a flame does to him; and what it costs whoever strikes him with a bare hand, in ticks of freezing. */
    public static double DRAWS = 2.3, MELTS = 2.5;
    public static int FREEZES = 90;
    /** How far off he sees a fire, how long he sits by one, and how long he stands there with a rug about his shoulders before he goes. */
    public static int SEES = 8, SITS = 260, CONTENT = 70;
    public static final byte GOES = 0, HOLDS = 1, BASKS = 2, WARM = 3;
    /** What one can put about his shoulders. */
    private static final TagKey<net.minecraft.item.Item> COVERS = TagKey.of(RegistryKeys.ITEM, com.windykindy49.dreamrift.Dreamrift.id("quiet_covers"));

    private static final TrackedData<Byte> STATE = DataTracker.registerData(ChillEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Byte> RUG = DataTracker.registerData(ChillEntity.class, TrackedDataHandlerRegistry.BYTE);
    private final List<BlockPos> sat = new ArrayList<>();
    private int content;
    /** On the side of whoever looks: how far he is on his knees, how far his arms are out to a fire, and how far he has straightened up. */
    public float kneels, kneelsBefore, basks, basksBefore, warm, warmBefore;

    public ChillEntity(EntityType<? extends ChillEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return made(20.0, 0.17);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, GOES);
        this.dataTracker.startTracking(RUG, (byte)-1);
    }

    public byte state() {
        return this.dataTracker.get(STATE);
    }

    private void state(byte now) {
        if (this.state() != now) {
            this.dataTracker.set(STATE, now);
        }
    }

    /** Of what colour the rug is that somebody has given him; -1 if nobody has. */
    public int rug() {
        return this.dataTracker.get(RUG);
    }

    @Override
    protected void comes(Duty duty) {
        if (this.rug() >= 0) {
            this.leaves(duty);
            return;
        }
        boolean there = this.stride.tick(duty, 1.0);
        this.there(there);
        this.state(there ? HOLDS : GOES);
        if (there) {
            Vec3d head = duty.head();
            this.faces(head, 14.0F);
            duty.beset((float)DRAWS / 20.0F);
            if (this.age % 9 == 0 && this.getWorld() instanceof ServerWorld w) {
                w.spawnParticles(ParticleTypes.SNOWFLAKE, head.x, head.y + 0.2, head.z, 2, 0.25, 0.25, 0.25, 0.005);
            }
        } else if (this.age % 20 == this.getId() % 20) {
            this.looks();
        }
        this.shivers();
    }

    @Override
    protected void kept(Duty duty) {
        if (this.rug() >= 0) {
            this.leaves(duty);
            return;
        }
        // by a fire he sits down, and holds out his hands to it
        boolean by = this.mind.way() == Mind.Way.CALLED && !this.sat.isEmpty() && this.sat.get(this.sat.size() - 1).getSquaredDistance(this.getPos()) < 3.4 * 3.4;
        this.state(by ? BASKS : GOES);
        if (by) {
            this.faces(Vec3d.ofCenter(this.sat.get(this.sat.size() - 1)), 14.0F);
        }
        this.shivers();
    }

    /** His teeth; and where he has stood the floor is white. */
    private void shivers() {
        if (this.age % 34 == this.getId() % 34) {
            this.playSound(this.random.nextInt(4) == 0 ? QuietThings.SHIVERS : QuietThings.TEETH, 0.7F, 0.93F + this.random.nextFloat() * 0.14F);
        }
        if (this.age % 7 == 0 && this.isOnGround() && this.getWorld() instanceof ServerWorld w) {
            w.spawnParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 0.05, this.getZ(), 1, 0.2, 0.0, 0.2, 0.0);
        }
    }

    /** Whether there is a fire near by that he has not sat at yet. */
    private void looks() {
        BlockPos best = null, at = this.getBlockPos();
        double least = SEES * SEES;
        for (BlockPos p : BlockPos.iterate(at.add(-SEES, -2, -SEES), at.add(SEES, 2, SEES))) {
            double far = p.getSquaredDistance(this.getPos());
            if (far < least && warms(this.getWorld().getBlockState(p)) && !this.sat.contains(p)) {
                least = far;
                best = p.toImmutable();
            }
        }
        if (best != null) {
            this.sat.add(best);
            Vec3d off = this.getPos().subtract(Vec3d.ofBottomCenter(best)), flat = new Vec3d(off.x, 0.0, off.z);
            this.mind.call(Vec3d.ofBottomCenter(best).add((flat.lengthSquared() < 0.01 ? new Vec3d(1.0, 0.0, 0.0) : flat.normalize()).multiply(1.4)), SITS);
        }
    }

    /** What gives warmth, and not only light. */
    private static boolean warms(BlockState s) {
        return s.isIn(BlockTags.CAMPFIRES) && s.contains(Properties.LIT) && s.get(Properties.LIT) || s.isIn(BlockTags.FIRE) || s.getBlock() instanceof net.minecraft.block.AbstractFurnaceBlock && s.get(Properties.LIT)
            || s.isOf(net.minecraft.block.Blocks.LAVA) || s.isOf(net.minecraft.block.Blocks.LAVA_CAULDRON) || s.isOf(net.minecraft.block.Blocks.MAGMA_BLOCK);
    }

    /** Somebody has put a rug about his shoulders: he stands up straight for the first time in ages, thaws, and is gone. */
    private void leaves(Duty duty) {
        this.stays();
        this.there(false);
        this.state(WARM);
        PlayerEntity near = this.getWorld().getClosestPlayer(this, 9.0);
        if (near != null) {
            this.faces(near.getPos(), 10.0F);
        }
        if (++this.content >= CONTENT) {
            duty.fell(this);
            if (this.getWorld() instanceof ServerWorld w) {
                w.spawnParticles(QuietThings.MOON, this.getX(), this.getBodyY(0.5), this.getZ(), 16, 0.3, 0.6, 0.3, 0.02);
            }
            this.playSound(QuietThings.THAWS, 0.9F, 1.0F);
            this.discard();
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        if (this.rug() >= 0 || !this.isAlive() || !held.isIn(COVERS) && !held.isIn(ItemTags.WOOL_CARPETS)) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity) {
            this.dataTracker.set(RUG, (byte)(held.getItem() instanceof BlockItem b && b.getBlock() instanceof CarpetBlock ? b.getBlock() instanceof DyedCarpetBlock d ? d.getDyeColor().getId() : 0 : 0));
            if (!player.getAbilities().creativeMode) {
                held.decrement(1);
            }
            this.mind.release();
            com.windykindy49.dreamrift.quiet.QuietLearn.by(player, "chill");
            this.playSound(QuietThings.TUCK, 0.9F, 0.9F);
            this.playSound(QuietThings.SIGHS, 0.9F, 1.0F);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.rug() >= 0 && source.getAttacker() instanceof PlayerEntity) {
            // (one does not strike him now)
            return false;
        }
        boolean torch = source.getAttacker() instanceof PlayerEntity p && source.getSource() == p && ShadowEntity.lamp(p.getMainHandStack());
        boolean hurt = super.damage(source, source.isIn(DamageTypeTags.IS_FIRE) ? amount * (float)MELTS : torch ? amount + 5.0F : amount);
        if (hurt && !torch && source.getAttacker() instanceof ServerPlayerEntity p && source.getSource() == p && !PillowItem.soft(source)) {
            p.setFrozenTicks(Math.min(p.getMinFreezeDamageTicks() + 40, p.getFrozenTicks() + FREEZES));
        }
        return hurt;
    }

    /** By a fire he would sit for ever, if he were let; and he is too cold to sleep. */
    @Override
    public float yields(Mind.Way way) {
        return way == Mind.Way.ASLEEP ? 0.4F : way == Mind.Way.CALLED ? 1.3F : 1.0F;
    }

    /** Whoever has given him something has more of the moonlight. */
    @Override
    public int light() {
        return this.rug() >= 0 ? 5 : 3;
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.kneelsBefore = this.kneels;
            this.basksBefore = this.basks;
            this.warmBefore = this.warm;
            byte s = this.state();
            this.kneels += ((s == HOLDS || s == BASKS ? 1.0F : 0.0F) - this.kneels) * 0.12F;
            this.basks += ((s == BASKS ? 1.0F : 0.0F) - this.basks) * 0.12F;
            this.warm += ((s == WARM ? 1.0F : 0.0F) - this.warm) * 0.06F;
            if (s != WARM && this.age % 22 == this.getId() % 22) {
                // his breath stands in the air before him
                Vec3d f = this.getRotationVec(1.0F);
                this.getWorld().addParticle(ParticleTypes.SNOWFLAKE, this.getX() + f.x * 0.5, this.getEyeY() - 0.15, this.getZ() + f.z * 0.5, f.x * 0.04, 0.02, f.z * 0.04);
            }
        }
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (this.getWorld() instanceof ServerWorld w) {
            w.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.ICE.getDefaultState()), this.getX(), this.getBodyY(0.5), this.getZ(), 40, 0.25, 0.6, 0.25, 0.05);
        }
    }

    /** He falls to pieces, as ice does. */
    @Override
    protected void updatePostDeath() {
        if (++this.deathTime >= 4 && !this.getWorld().isClient()) {
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    protected float getActiveEyeHeight(net.minecraft.entity.EntityPose pose, net.minecraft.entity.EntityDimensions dimensions) {
        return 1.62F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(QuietThings.ICY_STEP, 0.25F, 0.9F + this.random.nextFloat() * 0.2F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietThings.CHILL_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietThings.SHATTERS;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.HOSTILE;
    }

    /** How he sways, for whoever looks: he cannot keep still. */
    public static float shake(float t, int id) {
        return MathHelper.sin(t * 2.9F + id) * 0.6F + MathHelper.sin(t * 4.7F + id * 1.7F) * 0.4F;
    }
}
