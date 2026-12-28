package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.vehicle.VehicleInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

/**
 * A luggage cart one may keep, without a lantern and without a will of its own. It holds as much as two chests. Taken by the handle it is pushed along in front of one; run into at full tilt it rolls off
 * by itself, takes along whatever creatures stand in its way, and throws them off where it stops.
 */
public class LuggageCartEntity extends Entity implements VehicleInventory {
    /** How fast it goes off when somebody has run into it, how many it takes along, and for how long they lie there when they have been thrown off. */
    public static double ROLLS = 1.05;
    public static int TAKES = 3, LIES = 50;
    public static float THROWS = 4.0F;
    private static final int SIZE = 54;
    private static final TrackedData<Integer> LOAD = DataTracker.registerData(LuggageCartEntity.class, TrackedDataHandlerRegistry.INTEGER), SHAKES = DataTracker.registerData(LuggageCartEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> ROLLING = DataTracker.registerData(LuggageCartEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private DefaultedList<ItemStack> inventory = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
    private Identifier lootTable;
    private long lootSeed;
    private UUID holder;
    private int rolls, worn;
    /** For the eyes: how far its wheels have turned; and where it is on its way to. */
    public float roll, rollBefore;
    private int steps;
    private double toX, toY, toZ;
    private float toYaw;

    public LuggageCartEntity(EntityType<? extends LuggageCartEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.0F);
        this.intersectionChecked = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(LOAD, 0);
        this.dataTracker.startTracking(SHAKES, 0);
        this.dataTracker.startTracking(ROLLING, false);
    }

    /** How full it is, for the eyes: 0 for empty, up to 4. */
    public int load() {
        return this.dataTracker.get(LOAD);
    }

    public int shakes() {
        return this.dataTracker.get(SHAKES);
    }

    public boolean rolling() {
        return this.dataTracker.get(ROLLING);
    }

    // ------------------------------------------------------------------------------------------------ the tick

    @Override
    public void tick() {
        this.rollBefore = this.roll;
        super.tick();
        if (this.getWorld().isClient()) {
            if (this.steps > 0) {
                double k = 1.0 / this.steps--;
                this.setPosition(this.getX() + (this.toX - this.getX()) * k, this.getY() + (this.toY - this.getY()) * k, this.getZ() + (this.toZ - this.getZ()) * k);
                this.setYaw(this.getYaw() + MathHelper.wrapDegrees(this.toYaw - this.getYaw()) * (float)k);
            }
            Vec3d d = new Vec3d(this.getX() - this.prevX, 0.0, this.getZ() - this.prevZ);
            this.roll += (float)(d.length() * Math.signum(d.dotProduct(Vec3d.fromPolar(0.0F, this.getYaw())) + 1.0E-6)) * 3.0F;
            return;
        }
        if (this.shakes() > 0) {
            this.dataTracker.set(SHAKES, this.shakes() - 1);
        }
        if (this.worn > 0) {
            this.worn--;
        }
        ServerPlayerEntity p = this.holder == null ? null : this.getServer().getPlayerManager().getPlayer(this.holder);
        Vec3d v = this.getVelocity();
        if (this.holder != null) {
            if (p == null || p.getWorld() != this.getWorld() || !p.isAlive() || p.hasVehicle() || p.squaredDistanceTo(this) > 14.0) {
                this.holder = null;
            } else {
                // it goes before whoever pushes it, and turns with them
                Vec3d to = p.getPos().add(Vec3d.fromPolar(0.0F, p.getYaw()).multiply(1.45)).subtract(this.getPos());
                double l = to.horizontalLength(), most = 0.44;
                v = new Vec3d(to.x, 0.0, to.z).multiply(l > most ? most / l : 0.85).add(0.0, v.y, 0.0);
                this.setYaw(this.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(p.getYaw() - this.getYaw()), -14.0F, 14.0F));
            }
        }
        v = v.add(0.0, this.isTouchingWater() ? -0.01 : -0.06, 0.0);
        this.setVelocity(v);
        Vec3d before = this.getPos();
        this.move(MovementType.SELF, v);
        Vec3d went = this.getPos().subtract(before);
        double pace = went.horizontalLength();
        if (this.rolling()) {
            this.rolls++;
            this.takes(went);
            if (this.horizontalCollision && pace < v.horizontalLength() * 0.6 || pace < 0.09 && this.rolls > 4 || this.rolls > 160) {
                this.unload(v);
            }
        } else if (this.hasPassengers()) {
            // (the world was shut while it rolled: nobody would ever get off by themselves)
            this.removeAllPassengers();
        } else if (this.holder == null && pace > 0.02) {
            float to = (float)(MathHelper.atan2(went.z, went.x) * 180.0 / Math.PI) - 90.0F, by = MathHelper.wrapDegrees(to - this.getYaw());
            // (pushed from before it goes backwards, and does not turn round for that)
            by = Math.abs(by) > 90.0F ? MathHelper.wrapDegrees(by + 180.0F) : by;
            this.setYaw(this.getYaw() + MathHelper.clamp(by, -6.0F, 6.0F));
        }
        double keeps = this.holder != null ? 0.5 : !this.isOnGround() ? 0.98 : this.rolling() ? 0.965 : 0.82;
        this.setVelocity(this.getVelocity().multiply(keeps, 0.98, keeps));
        if (pace > 0.05 && this.age % (this.rolling() ? 5 : 9) == 0) {
            this.playSound(HotelSounds.CART_ROLLS, this.rolling() ? 0.8F : 0.35F, 0.95F + this.random.nextFloat() * 0.1F);
        }
        this.checkBlockCollision();
        for (Entity e : this.getWorld().getOtherEntities(this, this.getBoundingBox().expand(0.15, -0.01, 0.15), e -> e.isPushable() && !this.hasPassenger(e))) {
            if (!e.getUuid().equals(this.holder) && !this.rolling()) {
                this.pushAwayFrom(e);
            }
        }
        if (this.age % 20 == 0) {
            this.weigh();
        }
    }

    private void weigh() {
        int n = 0;
        for (ItemStack s : this.inventory) {
            n += s.isEmpty() ? 0 : 1;
        }
        int load = n == 0 ? 0 : 1 + n * 3 / SIZE;
        if (load != this.load()) {
            this.dataTracker.set(LOAD, load);
        }
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int steps, boolean interpolate) {
        this.toX = x;
        this.toY = y;
        this.toZ = z;
        this.toYaw = yaw;
        this.steps = 3;
    }

    // ------------------------------------------------------------------------------------------------ at full tilt

    /** Somebody walks against it; or runs. */
    @Override
    public void pushAwayFrom(Entity e) {
        if (this.getWorld().isClient() || this.hasPassenger(e) || e.noClip || this.noClip) {
            return;
        }
        if (e instanceof PlayerEntity p && p.isSprinting() && !this.rolling() && this.holder == null) {
            Vec3d to = this.getPos().subtract(p.getPos()).multiply(1.0, 0.0, 1.0), look = Vec3d.fromPolar(0.0F, p.getYaw());
            if (to.normalize().dotProduct(look) > 0.4) {
                this.off(look, p);
                return;
            }
        }
        double dx = this.getX() - e.getX(), dz = this.getZ() - e.getZ(), d = Math.max(0.2, Math.hypot(dx, dz));
        if (d < 1.4) {
            this.addVelocity(dx / d * 0.05, 0.0, dz / d * 0.05);
            if (e.isPushable() && !(e instanceof PlayerEntity)) {
                e.addVelocity(-dx / d * 0.03, 0.0, -dz / d * 0.03);
            }
        }
    }

    /** Off it goes. */
    public void off(Vec3d way, PlayerEntity by) {
        this.holder = null;
        this.rolls = 0;
        this.dataTracker.set(ROLLING, true);
        this.setVelocity(way.multiply(ROLLS));
        this.velocityDirty = true;
        this.setYaw((float)(MathHelper.atan2(way.z, way.x) * 180.0 / Math.PI) - 90.0F);
        this.playSound(HotelSounds.CART_SQUEAKS, 0.9F, 1.2F);
        if (by != null) {
            by.setSprinting(false);
        }
    }

    private void takes(Vec3d went) {
        if (this.getPassengerList().size() >= TAKES) {
            return;
        }
        for (Entity e : this.getWorld().getOtherEntities(this, this.getBoundingBox().expand(0.35, 0.2, 0.35).stretch(went), e -> e instanceof LivingEntity && !(e instanceof PlayerEntity) && !e.hasVehicle() && e.isAlive() && e.getWidth() < 1.5F)) {
            if (this.getPassengerList().size() < TAKES && !(e instanceof MobEntity m && m.isAiDisabled()) && ((LivingEntity)e).getMaxHealth() <= 150.0F && e.startRiding(this, true)) {
                this.playSound(HotelSounds.CART_TAKES, 0.9F, 1.1F);
            }
        }
    }

    /** It stops, and nobody stays on it. */
    private void unload(Vec3d was) {
        this.dataTracker.set(ROLLING, false);
        List<Entity> all = new ArrayList<>(this.getPassengerList());
        this.removeAllPassengers();
        Vec3d way = Vec3d.fromPolar(0.0F, this.getYaw());
        for (Entity e : all) {
            e.setVelocity(way.x * 0.55 + (this.random.nextDouble() - 0.5) * 0.3, 0.42, way.z * 0.55 + (this.random.nextDouble() - 0.5) * 0.3);
            e.velocityModified = true;
            if (e instanceof LivingEntity l) {
                l.damage(this.getDamageSources().flyIntoWall(), THROWS);
                l.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, LIES, 5));
                l.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, LIES, 2));
            }
        }
        if (!all.isEmpty()) {
            this.playSound(HotelSounds.CART_TAKES, 1.2F, 0.8F);
        }
        this.setVelocity(Vec3d.ZERO);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengerList().size() < TAKES;
    }

    @Override
    public double getMountedHeightOffset() {
        return 0.42;
    }

    @Override
    protected void updatePassengerPosition(Entity passenger, Entity.PositionUpdater updater) {
        int i = this.getPassengerList().indexOf(passenger);
        Vec3d off = i <= 0 ? Vec3d.ZERO : Vec3d.fromPolar(0.0F, this.getYaw() + (i == 1 ? 90.0F : -90.0F)).multiply(0.45);
        updater.accept(passenger, this.getX() + off.x, this.getY() + this.getMountedHeightOffset() + passenger.getHeightOffset() + (i > 0 ? 0.35 : 0.0), this.getZ() + off.z);
    }

    // ------------------------------------------------------------------------------------------------ hands laid on it

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND || Hotel.is(this.getWorld()) && !player.isCreative()) {
            // (in the house it can be taken along, and nothing else: see the rooms after lights out)
            if (hand == Hand.MAIN_HAND && !this.getWorld().isClient()) {
                this.pocket(player);
            }
            return hand == Hand.MAIN_HAND ? ActionResult.success(this.getWorld().isClient()) : ActionResult.PASS;
        }
        if (player.shouldCancelInteraction()) {
            if (!this.getWorld().isClient()) {
                // taken by the handle, or let go
                this.holder = player.getUuid().equals(this.holder) ? null : player.getUuid();
                this.playSound(HotelSounds.KEYS, 0.4F, this.holder == null ? 0.8F : 1.1F);
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        return this.open(player);
    }

    /** Folds it up and puts it into somebody's pocket. */
    private void pocket(PlayerEntity player) {
        if (this.isRemoved()) {
            return;
        }
        ItemStack s = com.windykindy49.dreamrift.hotel.Found.keep(new ItemStack(HotelItems.LUGGAGE_CART));
        com.windykindy49.dreamrift.hotel.Lodger l = com.windykindy49.dreamrift.hotel.Stay.lodger(player);
        if (l != null) {
            com.windykindy49.dreamrift.hotel.Found.mark(s, l.stay);
        }
        player.getInventory().offerOrDrop(s);
        this.playSound(HotelSounds.FOUND, 0.7F, 1.0F);
        this.discard();
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld().isClient() || this.isRemoved()) {
            return true;
        }
        if (this.isInvulnerableTo(source) || source.getAttacker() != null && source.getAttacker().getUuid().equals(this.holder)) {
            if (source.getAttacker() instanceof PlayerEntity p && p.getUuid().equals(this.holder)) {
                // whoever has hold of it and strikes gives it a push
                this.off(Vec3d.fromPolar(0.0F, p.getYaw()), p);
            }
            return false;
        }
        if (Hotel.is(this.getWorld())) {
            return false;
        }
        this.dataTracker.set(SHAKES, 10);
        this.worn += (int)(amount * 10.0F);
        boolean creative = source.getAttacker() instanceof PlayerEntity p && p.getAbilities().creativeMode;
        this.playSound(HotelSounds.CART_TAKES, 0.5F, 1.4F);
        if (creative || this.worn > 40) {
            this.removeAllPassengers();
            this.kill();
            if (!creative && this.getWorld().getGameRules().getBoolean(GameRules.DO_ENTITY_DROPS)) {
                ItemStack s = new ItemStack(HotelItems.LUGGAGE_CART);
                if (this.hasCustomName()) {
                    s.setCustomName(this.getCustomName());
                }
                this.dropStack(s);
            }
            this.onBroken(source, this.getWorld(), this);
        }
        return true;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.getWorld().isClient() && reason.shouldDestroy()) {
            net.minecraft.util.ItemScatterer.spawn(this.getWorld(), this, this);
        }
        super.remove(reason);
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.block.BlockState state) {
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(HotelItems.LUGGAGE_CART);
    }

    /** Has one stand in a room of the house for whoever finds it. */
    public static LuggageCartEntity still(ServerWorld world, Vec3d at, float yaw) {
        LuggageCartEntity c = com.windykindy49.dreamrift.hotel.HotelEntities.LUGGAGE_CART.create(world);
        if (c != null) {
            c.refreshPositionAndAngles(at.x, at.y, at.z, yaw, 0.0F);
            world.spawnEntity(c);
        }
        return c;
    }

    // ------------------------------------------------------------------------------------------------ what is on it

    @Override
    public Identifier getLootTableId() {
        return this.lootTable;
    }

    @Override
    public void setLootTableId(Identifier id) {
        this.lootTable = id;
    }

    @Override
    public long getLootTableSeed() {
        return this.lootSeed;
    }

    @Override
    public void setLootTableSeed(long seed) {
        this.lootSeed = seed;
    }

    @Override
    public DefaultedList<ItemStack> getInventory() {
        return this.inventory;
    }

    @Override
    public void resetInventory() {
        this.inventory = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
    }

    @Override
    public int size() {
        return SIZE;
    }

    @Override
    public ItemStack getStack(int slot) {
        return this.getInventoryStack(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        return this.removeInventoryStack(slot, amount);
    }

    @Override
    public ItemStack removeStack(int slot) {
        return this.removeInventoryStack(slot);
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        this.setInventoryStack(slot, stack);
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return this.canPlayerAccess(player);
    }

    @Override
    public void clear() {
        this.clearInventory();
    }

    @Override
    public void onOpen(PlayerEntity player) {
        this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), HotelSounds.SUITCASE_OPENS, SoundCategory.BLOCKS, 0.7F, 1.0F);
    }

    @Override
    public void onClose(PlayerEntity player) {
        this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), HotelSounds.SUITCASE_CLOSES, SoundCategory.BLOCKS, 0.7F, 1.0F);
        this.weigh();
    }

    @Override
    public ScreenHandler createMenu(int id, PlayerInventory inv, PlayerEntity player) {
        return GenericContainerScreenHandler.createGeneric9x6(id, inv, this);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound n) {
        this.inventory = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
        Inventories.readNbt(n, this.inventory);
        this.weigh();
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound n) {
        Inventories.writeNbt(n, this.inventory);
    }
}
