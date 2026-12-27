package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.Uninvited;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The Uninvited: a dreamer from somewhere else, whom no one asked. He is one creature in three places. In the dream of the one he has
 * come to rob he walks, by a way he could really walk, to a shard of memory or to the bed, and back to where he came in. In the waking
 * world his body lies asleep at his camp while he is out. And in his own dream he sits over what he has carried off.
 *
 * He never fights. A blow from the host of the dream, or the bell of a rag guardian at his heels, and he drops everything and is gone.
 */
public class UninvitedEntity extends PathAwareEntity {
    /** Walking a dream he was not asked into; asleep at his camp in the waking world; sitting in his own dream. */
    public static final int WALKER = 0, BODY = 1, KEEPER = 2;
    /** What a walker is doing. */
    public static final int COMING = 0, REACHING = 1, LEAVING = 2, FLEEING = 3;
    public static int REACH_TICKS = 80, LINGER_TICKS = 40, FLEE_TICKS = 16, NERVE = 100;
    public static double WALK = 0.75, RUN = 1.5;

    private static final TrackedData<Integer> MODE = DataTracker.registerData(UninvitedEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> STATE = DataTracker.registerData(UninvitedEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private UUID host;
    /** The way he walks, from where he came in to where he is going. */
    private List<BlockPos> path = new ArrayList<>();
    private int step, stuck, timer, rung, rungAt = -1000;
    /** The shard he has come for, or null if he has come to leave a seed. */
    private MemoryShardEntity quarry;
    /** What he carries, and where it lay. */
    private NbtCompound carried;
    private Vec3d carriedFrom;
    private boolean planted, seed;
    /** For the pictures: he stands as he is. */
    public boolean paused;
    private int held;

    public UninvitedEntity(EntityType<? extends UninvitedEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.0F);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(MODE, WALKER);
        this.dataTracker.startTracking(STATE, COMING);
    }

    public int getMode() {
        return this.dataTracker.get(MODE);
    }

    public int getState() {
        return this.dataTracker.get(STATE);
    }

    public void setMode(int mode) {
        this.dataTracker.set(MODE, mode);
        if (mode != WALKER) {
            this.setAiDisabled(mode == KEEPER);
            this.setInvulnerable(mode == KEEPER);
            // the body lies where it was laid, on ground or on water
            this.setNoGravity(mode == BODY);
        }
    }

    public UUID getHost() {
        return this.host;
    }

    public void setHost(UUID host) {
        this.host = host;
    }

    public boolean isCarrying() {
        return this.carried != null;
    }

    public NbtCompound carried() {
        return this.carried;
    }

    public boolean hasPlanted() {
        return this.planted;
    }

    /** The kind of shard he is after or has in his hand; "" if he has come with a seed. */
    public String quarryKind() {
        return this.carried != null ? this.carried.getString("Kind") : this.quarry != null ? this.quarry.getKind() : "";
    }

    public boolean wantsSeed() {
        return this.seed;
    }

    /** Sets a walker on its way: the path leads from where he stands to his goal, the shard is what he is after (null for a seed). */
    public void walk(List<BlockPos> path, MemoryShardEntity quarry) {
        this.path = new ArrayList<>(path);
        this.quarry = quarry;
        this.seed = quarry == null;
        this.step = 0;
        this.dataTracker.set(STATE, COMING);
    }

    public List<BlockPos> path() {
        return this.path;
    }

    /** The bell of a rag guardian rings right beside him: so many ticks more of it. When it has rung long enough his nerve goes. */
    public void rung(int ticks) {
        if (this.getMode() != WALKER || this.getState() == FLEEING) {
            return;
        }
        this.rung += ticks;
        this.rungAt = this.age;
        if (this.rung >= NERVE) {
            this.flee();
            Uninvited.rungOut(this);
        }
    }

    /** He has torn a thread that held him, and so much of his nerve has gone with it. When none is left he makes off. */
    public void frayed(int nerve) {
        if (this.getMode() != WALKER || this.getState() == FLEEING) {
            return;
        }
        this.rung += nerve;
        this.rungAt = this.age;
        if (this.rung >= NERVE) {
            this.flee();
            Uninvited.rungOut(this, "uninvited_frayed");
        }
    }

    public int nerveLost() {
        return this.rung;
    }

    /** He drops what he has and makes off. */
    public void flee() {
        if (this.getState() == FLEEING) {
            return;
        }
        if (this.carried != null && this.getWorld() instanceof ServerWorld world) {
            // the memory goes back to where it lay
            MemoryShardEntity shard = com.windykindy49.dreamrift.registry.ModEntities.MEMORY_SHARD.create(world);
            shard.setup(this.carried);
            Vec3d at = this.carriedFrom == null ? this.getPos().add(0.0, 0.9, 0.0) : this.carriedFrom;
            shard.refreshPositionAndAngles(at.x, at.y, at.z, this.random.nextFloat() * 360.0F, 0.0F);
            world.spawnEntity(shard);
            world.spawnParticles(ModParticles.DREAM_DUST, at.x, at.y + 0.3, at.z, 16, 0.2, 0.3, 0.2, 0.02);
        }
        this.carried = null;
        this.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, net.minecraft.item.ItemStack.EMPTY);
        this.dataTracker.set(STATE, FLEEING);
        this.timer = 0;
        this.playSound(ModSounds.UNINVITED_FLEE, 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.getWorld() instanceof ServerWorld world)) {
            if (this.getMode() == WALKER && this.getState() == FLEEING) {
                for (int i = 0; i < 3; i++) {
                    world().addParticle(net.minecraft.particle.ParticleTypes.SMOKE, this.getParticleX(0.5), this.getRandomBodyY(), this.getParticleZ(0.5), 0.0, 0.02, 0.0);
                }
            }
            return;
        }
        switch (this.getMode()) {
            case WALKER -> this.walkerTick(world);
            case BODY -> {
                // the body sleeps; whoever rouses it finds that out here
                if (this.age > 5 && !this.hasStatusEffect(ModEffects.SLEEP)) {
                    Uninvited.woken(this, null);
                } else if (this.age % 40 == 0) {
                    world.spawnParticles(ModParticles.DREAM_DUST, this.getX(), this.getY() + 0.6, this.getZ(), 1, 0.3, 0.1, 0.3, 0.0);
                }
            }
            default -> {
                // in his own dream he watches whoever has come
                PlayerEntity near = world.getClosestPlayer(this, 12.0);
                if (near != null) {
                    this.getLookControl().lookAt(near, 30.0F, 30.0F);
                    double dx = near.getX() - this.getX(), dz = near.getZ() - this.getZ();
                    float yaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
                    this.headYaw = yaw;
                    this.bodyYaw = this.bodyYaw + net.minecraft.util.math.MathHelper.wrapDegrees(yaw - this.bodyYaw) * 0.1F;
                }
            }
        }
    }

    private World world() {
        return this.getWorld();
    }

    /** A snare has him: for so many ticks he does not get on. */
    public void hold(int ticks) {
        this.held = Math.max(this.held, ticks);
        this.getNavigation().stop();
    }

    public int heldFor() {
        return this.held;
    }

    private void walkerTick(ServerWorld world) {
        if (this.paused) {
            this.setVelocity(0.0, this.getVelocity().y, 0.0);
            return;
        }
        if (this.held > 0 && this.getState() != FLEEING) {
            this.held--;
            this.getNavigation().stop();
            this.setVelocity(0.0, this.getVelocity().y, 0.0);
            return;
        }
        int state = this.getState();
        this.timer++;
        if (state == FLEEING) {
            this.towards(Math.max(0, this.step - 1), RUN);
            if (this.timer >= FLEE_TICKS) {
                world.spawnParticles(net.minecraft.particle.ParticleTypes.LARGE_SMOKE, this.getX(), this.getBodyY(0.5), this.getZ(), 14, 0.3, 0.5, 0.3, 0.01);
                Uninvited.gone(this, false);
                this.discard();
            }
            return;
        }
        if (this.path.isEmpty()) {
            return;
        }
        if (state == COMING) {
            if (this.step >= this.path.size() - 1 && this.near(this.path.size() - 1)) {
                this.getMoveControl().moveTo(this.getX(), this.getY(), this.getZ(), 0.0);
                this.getNavigation().stop();
                this.dataTracker.set(STATE, REACHING);
                this.timer = 0;
                this.playSound(ModSounds.UNINVITED_REACH, 0.7F, 1.0F);
                return;
            }
            this.follow(1);
        } else if (state == REACHING) {
            this.setVelocity(0.0, this.getVelocity().y, 0.0);
            if (this.quarry != null) {
                if (this.quarry.isRemoved()) {
                    // someone else has it, or it is gone: there is nothing here for him
                    this.quarry = null;
                    this.dataTracker.set(STATE, LEAVING);
                    return;
                }
                this.getLookControl().lookAt(this.quarry, 30.0F, 30.0F);
                if (this.timer % 4 == 0) {
                    Vec3d from = this.quarry.getPos().add(0.0, 0.4, 0.0), to = this.getPos().add(0.0, 1.2, 0.0);
                    double k = (this.timer % 20) / 20.0;
                    world.spawnParticles(ModParticles.DREAM_DUST, from.x + (to.x - from.x) * k, from.y + (to.y - from.y) * k, from.z + (to.z - from.z) * k, 1, 0.03, 0.03, 0.03, 0.0);
                }
            } else if (this.seed && this.timer % 6 == 0) {
                world.spawnParticles(ModParticles.NIGHTMARE_DUST, this.getX(), this.getY() + 0.2, this.getZ(), 2, 0.3, 0.1, 0.3, 0.01);
            }
            if (this.timer >= REACH_TICKS) {
                if (this.quarry != null) {
                    this.carried = this.quarry.getData().copy();
                    this.carriedFrom = this.quarry.getPos();
                    world.spawnParticles(ModParticles.DREAM_DUST, this.quarry.getX(), this.quarry.getY() + 0.3, this.quarry.getZ(), 16, 0.2, 0.3, 0.2, 0.02);
                    this.playSound(ModSounds.SHARD_TAKE, 1.0F, 0.8F);
                    this.quarry.discard();
                    this.quarry = null;
                    this.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, com.windykindy49.dreamrift.item.DreamItems.Shard.of(this.carried));
                    Uninvited.took(this);
                } else if (this.seed) {
                    this.planted = true;
                    world.spawnParticles(ModParticles.NIGHTMARE_DUST, this.getX(), this.getY() + 0.2, this.getZ(), 30, 0.6, 0.2, 0.6, 0.02);
                    this.playSound(ModSounds.SEED_PLANT, 1.0F, 1.0F);
                }
                this.dataTracker.set(STATE, LEAVING);
                this.timer = 0;
            }
        } else {
            if (this.step <= 0 && this.near(0)) {
                this.setVelocity(0.0, this.getVelocity().y, 0.0);
                if (this.stuck++ >= LINGER_TICKS) {
                    world.spawnParticles(net.minecraft.particle.ParticleTypes.LARGE_SMOKE, this.getX(), this.getBodyY(0.5), this.getZ(), 10, 0.3, 0.5, 0.3, 0.01);
                    Uninvited.gone(this, true);
                    this.discard();
                }
                return;
            }
            this.follow(-1);
        }
    }

    private boolean near(int index) {
        BlockPos node = this.path.get(index);
        double dx = node.getX() + 0.5 - this.getX(), dz = node.getZ() + 0.5 - this.getZ();
        return dx * dx + dz * dz < 0.36 && Math.abs(node.getY() - this.getY()) < 1.3;
    }

    private void towards(int index, double speed) {
        if (this.path.isEmpty()) {
            return;
        }
        BlockPos node = this.path.get(Math.max(0, Math.min(this.path.size() - 1, index)));
        this.getMoveControl().moveTo(node.getX() + 0.5, node.getY(), node.getZ() + 0.5, speed);
    }

    /** One more tick along the way, forwards or back. Where the way is walkable he walks it; if something holds him he is simply at the next step of it. */
    private void follow(int dir) {
        int next = Math.max(0, Math.min(this.path.size() - 1, this.step + dir));
        if (this.near(next)) {
            this.step = next;
            this.stuck = 0;
            next = Math.max(0, Math.min(this.path.size() - 1, this.step + dir));
        }
        // with a bell at his heels he keeps looking round, and goes at half the pace
        boolean harried = this.age - this.rungAt < 25;
        this.towards(next, harried ? WALK * 0.5 : WALK);
        if (++this.stuck > (harried ? 100 : 50)) {
            // a dream is not always as firm as it looks: he is where the next step of his way is
            BlockPos node = this.path.get(next);
            this.refreshPositionAndAngles(node.getX() + 0.5, node.getY(), node.getZ() + 0.5, this.getYaw(), 0.0F);
            ((ServerWorld)this.getWorld()).spawnParticles(net.minecraft.particle.ParticleTypes.SMOKE, this.getX(), this.getBodyY(0.5), this.getZ(), 6, 0.2, 0.4, 0.2, 0.0);
            this.step = next;
            this.stuck = 0;
        }
    }

    /** For the pictures: he is at this step of his way, turned towards that one. */
    public void pose(int index, int toward) {
        BlockPos at = this.path.get(Math.max(0, Math.min(this.path.size() - 1, index))), to = this.path.get(Math.max(0, Math.min(this.path.size() - 1, toward)));
        float yaw = at.equals(to) ? this.getYaw() : (float)(Math.atan2(to.getZ() - at.getZ(), to.getX() - at.getX()) * 180.0 / Math.PI) - 90.0F;
        this.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0.0F);
        this.setBodyYaw(yaw);
        this.setHeadYaw(yaw);
        this.step = Math.max(0, Math.min(this.path.size() - 1, index));
        this.stuck = 0;
    }

    public int stepIndex() {
        return this.step;
    }

    /** Moves a walker straight on in what he is doing: for the tests, which cannot wait a minute for him to walk. */
    public void hurry() {
        if (this.getMode() != WALKER || this.path.isEmpty()) {
            return;
        }
        int state = this.getState();
        BlockPos node = this.path.get(state == COMING ? this.path.size() - 1 : 0);
        this.refreshPositionAndAngles(node.getX() + 0.5, node.getY(), node.getZ() + 0.5, this.getYaw(), 0.0F);
        this.step = state == COMING ? this.path.size() - 1 : 0;
        if (state == REACHING) {
            this.timer = REACH_TICKS;
        } else if (state == LEAVING) {
            this.stuck = LINGER_TICKS;
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld().isClient()) {
            return false;
        }
        if (source.isOf(DamageTypes.OUT_OF_WORLD) || source.isOf(DamageTypes.GENERIC_KILL)) {
            return super.damage(source, amount);
        }
        ServerPlayerEntity by = source.getAttacker() instanceof ServerPlayerEntity p ? p : null;
        switch (this.getMode()) {
            case WALKER -> {
                if (by != null && this.getState() != FLEEING) {
                    Uninvited.caught(this, by);
                    this.flee();
                }
            }
            case BODY -> {
                if (by != null) {
                    Uninvited.woken(this, by);
                }
            }
            default -> {
            }
        }
        return false;
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (this.getMode() == KEEPER && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
            Uninvited.speak(sp, this, "idle");
            return ActionResult.SUCCESS;
        }
        return super.interactMob(player, hand);
    }

    /** Keeps the body asleep: the sleep of the Uninvited lasts as long as he is out. */
    public void keepAsleep() {
        com.windykindy49.dreamrift.core.Slumber.sleep(this, 1200);
    }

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
        return false;
    }

    @Override
    protected void pushAway(net.minecraft.entity.Entity entity) {
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean canTarget(net.minecraft.entity.LivingEntity target) {
        return false;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        // he goes softly; but not without any sound at all
        if (this.getMode() == WALKER && this.age % 3 == 0) {
            this.playSound(ModSounds.SLEEPLESS_STEP, 0.12F, 0.8F);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.UNINVITED_HURT;
    }
}
