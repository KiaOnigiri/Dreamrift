package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.Sonnik;
import java.util.List;
import net.minecraft.entity.ai.brain.MemoryModuleState;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The second face: a mask of oneself. Thrown, it is not there where it falls; there stands somebody who looks as one does, turns his head, takes a step
 * and has no fear of anything, and for ten seconds whoever hunts one hunts him. Then he comes undone, and the mask is in one's hand again. It is found
 * on the bed on the morning after one has followed one's double behind the house; and again, if it is lost, after any false morning seen through.
 */
public final class SecondFace implements WakingDoubleEntity.Mind {
    /** How long he stands there, in ticks; how far about him his foes are his; how long the mask rests after a throw. */
    public static int LASTS = 200, REST = 600;
    public static double REACH = 18.0;

    private final java.util.UUID owner;
    private final ItemStack mask;
    private final Vec3d stood;
    private int left = LASTS;
    private float yaw;
    private float turns;

    SecondFace(java.util.UUID owner, ItemStack mask, Vec3d stood, float yaw) {
        this.owner = owner;
        this.mask = mask;
        this.stood = stood;
        this.yaw = this.turns = yaw;
    }

    // ------------------------------------------------------------------------------------------------ where it comes from

    static boolean has(ServerPlayerEntity p) {
        for (net.minecraft.inventory.Inventory inv : new net.minecraft.inventory.Inventory[]{p.getInventory(), p.getEnderChestInventory()}) {
            for (int i = 0; i < inv.size(); i++) {
                if (inv.getStack(i).isOf(WakingThings.FACE)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** A false morning has been seen through: what comes of it by day. */
    static void won(Dreamer d, int kind) {
        if (kind == 2 || WakingData.has(d, "gifts", "face")) {
            WakingData.of(d).putBoolean("faceDue", true);
        }
    }

    static void onWake(ServerPlayerEntity p, Dreamer d) {
        if (!WakingData.peek(d).getBoolean("faceDue") || !Waking.open(d)) {
            return;
        }
        WakingData.of(d).remove("faceDue");
        if (!has(p)) {
            WakingData.add(d, "gifts", "face");
            Hindrance.lay(p, d, new ItemStack(WakingThings.FACE));
            Sonnik.learn(p, "waking_face");
        }
    }

    /** What flies or stands for whom at this moment. */
    private static final java.util.Map<java.util.UUID, net.minecraft.entity.Entity> OUT = new java.util.HashMap<>();

    static void thrown(ServerPlayerEntity p, net.minecraft.entity.Entity as) {
        OUT.put(p.getUuid(), as);
        WakingBook.mark(com.windykindy49.dreamrift.core.DreamerState.of(p), "thrown");
        WakingData.of(p).putBoolean("faceOut", !WakingWorld.is(p.getWorld()));
    }

    /** For checks. */
    static String out(ServerPlayerEntity p) {
        net.minecraft.entity.Entity e = OUT.get(p.getUuid());
        return (e == null ? "nothing" : e.getType().getUntranslatedName() + " at " + e.getPos() + " age " + e.age + (e.isRemoved() ? " removed " + e.getRemovalReason() : "")) + ", is said to be out " + WakingData.peek(com.windykindy49.dreamrift.core.DreamerState.of(p)).getBoolean("faceOut");
    }

    static void init() {
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> OUT.clear());
    }

    /** One that went with a piece of the world, or with a server that was shut down, is back in the hand. */
    static void tick(net.minecraft.server.MinecraftServer server) {
        if (server.getTicks() % 20 != 13) {
            return;
        }
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            NbtCompound n = WakingData.peek(com.windykindy49.dreamrift.core.DreamerState.peek(server, p.getUuid()));
            net.minecraft.entity.Entity e = OUT.get(p.getUuid());
            if (n.getBoolean("faceOut") && (e == null || e.isRemoved()) && !WakingWorld.is(p.getWorld())) {
                n.remove("faceOut");
                p.getInventory().offerOrDrop(new ItemStack(WakingThings.FACE));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ what it does

    /** The mask has come down here. */
    static WakingDoubleEntity stand(ServerPlayerEntity p, ServerWorld world, Vec3d at, ItemStack mask) {
        WakingDoubleEntity he = WakingDoubleEntity.of(p, world, new SecondFace(p.getUuid(), mask, at, p.getYaw()));
        he.setInvulnerable(false);
        he.at(at, p.getYaw(), 0.0F);
        world.spawnEntity(he);
        thrown(p, he);
        world.spawnParticles(WakingThings.STITCH_PARTICLE, at.x, at.y + 1.0, at.z, 18, 0.28, 0.55, 0.28, 0.0);
        world.playSound(null, at.x, at.y + 1.0, at.z, WakingThings.FACE_STANDS, SoundCategory.PLAYERS, 0.9F, 1.0F);
        return he;
    }

    @Override
    public void tick(WakingDoubleEntity self, ServerWorld world) {
        if (this.left % 10 == 0) {
            this.call(self, world);
        }
        // he looks about him as one does who has heard something, and shifts from foot to foot
        if (this.left % 34 == 0) {
            this.turns = this.yaw + (self.getRandom().nextFloat() - 0.5F) * 150.0F;
        }
        float t = (LASTS - this.left) * 0.13F;
        Vec3d at = this.stood.add(MathHelper.sin(t) * 0.12, 0.0, MathHelper.cos(t * 0.7F) * 0.12);
        if (!world.getBlockState(net.minecraft.util.math.BlockPos.ofFloored(at)).getCollisionShape(world, net.minecraft.util.math.BlockPos.ofFloored(at)).isEmpty()) {
            at = this.stood;
        }
        float y = Way.turn(self.getYaw(), this.turns, 7.0F);
        self.at(at, y, MathHelper.sin(t * 0.8F) * 9.0F);
        self.setHeadYaw(Way.turn(y, y + MathHelper.sin(t * 1.3F) * 30.0F, 30.0F));
        if (--this.left <= 0) {
            this.home(self, world);
        }
    }

    /** Whoever is out for anybody is out for him. */
    private void call(WakingDoubleEntity self, ServerWorld world) {
        for (MobEntity mob : foes(self, world)) {
            if (mob.getTarget() != self) {
                mob.setTarget(self);
            }
            if (mob.getBrain().isMemoryInState(MemoryModuleType.ATTACK_TARGET, MemoryModuleState.REGISTERED)) {
                mob.getBrain().remember(MemoryModuleType.ATTACK_TARGET, self);
            }
            if (mob instanceof WardenEntity warden) {
                warden.increaseAngerAt(self, 60, false);
            }
        }
    }

    static List<MobEntity> foes(WakingDoubleEntity self, ServerWorld world) {
        return world.getEntitiesByClass(MobEntity.class, self.getBoundingBox().expand(REACH, 8.0, REACH), mob -> mob.isAlive() && !(mob instanceof WakingDoubleEntity) && !mob.getType().isIn(Lucid.NOT_HELD)
            && (mob.getTarget() instanceof PlayerEntity || mob.getTarget() == self || mob instanceof Monster && !(mob instanceof Angerable) || mob instanceof Angerable a && a.getAngryAt() != null) && mob.canTarget(self));
    }

    @Override
    public boolean strikes(WakingDoubleEntity self, DamageSource source, float amount) {
        // nothing hurts a face; but it is seen to have been struck
        self.getWorld().sendEntityDamage(self, source);
        self.playSound(net.minecraft.sound.SoundEvents.BLOCK_WOOL_HIT, 0.8F, 1.0F);
        return false;
    }

    private void home(WakingDoubleEntity self, ServerWorld world) {
        for (MobEntity mob : foes(self, world)) {
            if (mob.getTarget() == self) {
                mob.setTarget(null);
                if (mob.getBrain().hasMemoryModule(MemoryModuleType.ATTACK_TARGET)) {
                    mob.getBrain().forget(MemoryModuleType.ATTACK_TARGET);
                }
            }
        }
        this.back(self, world);
        self.apart();
    }

    /** The mask goes back to whoever threw it; if they are not to be found, it stays lying there. */
    private void back(WakingDoubleEntity self, ServerWorld world) {
        if (this.mask.isEmpty()) {
            return;
        }
        ItemStack stack = this.mask.copy();
        this.mask.setCount(0);
        ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(this.owner);
        WakingData.peek(com.windykindy49.dreamrift.core.DreamerState.peek(world.getServer(), this.owner)).remove("faceOut");
        if (p != null && p.isAlive() && p.getWorld() == world && p.squaredDistanceTo(self) < 64.0 * 64.0 && p.getInventory().insertStack(stack)) {
            world.playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sound.SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.3F, 1.2F);
        } else if (!stack.isEmpty()) {
            self.dropStack(stack);
        }
    }

    /** He is gone before his time: with the world, or with a chunk of it. What he stood for is not lost with him. */
    @Override
    public void gone(WakingDoubleEntity self) {
        if (!this.mask.isEmpty() && self.getWorld() instanceof ServerWorld world && !WakingWorld.is(world)) {
            this.back(self, world);
        }
    }
}
