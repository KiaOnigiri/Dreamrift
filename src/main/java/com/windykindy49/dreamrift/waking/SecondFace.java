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
        if (WakingData.peek(d).getBoolean("teaDue")) {
            // the cup from that table: one has not finished it
            WakingData.of(d).remove("teaDue");
            Hindrance.lay(p, d, new ItemStack(com.windykindy49.dreamrift.registry.ModItems.DOUBLE_TROPHY));
        }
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

    /** This mask is out of the hand of whoever threw it, and is this now. What is only dreamt is not written down: in a false morning it comes back or it does not. */
    static void thrown(ServerPlayerEntity p, net.minecraft.entity.Entity as, ItemStack mask) {
        OUT.put(p.getUuid(), as);
        WakingBook.mark(com.windykindy49.dreamrift.core.DreamerState.of(p), "thrown");
        if (WakingWorld.is(p.getWorld())) {
            WakingData.of(p).remove("faceOut");
        } else {
            WakingData.of(p).put("faceOut", mask.writeNbt(new NbtCompound()));
        }
    }

    /** For checks. */
    static String out(ServerPlayerEntity p) {
        net.minecraft.entity.Entity e = OUT.get(p.getUuid());
        return (e == null ? "nothing" : e.getType().getUntranslatedName() + " at " + e.getPos() + " age " + e.age + (e.isRemoved() ? " removed " + e.getRemovalReason() : "")) + ", is said to be out " + WakingData.peek(com.windykindy49.dreamrift.core.DreamerState.of(p)).contains("faceOut");
    }

    static void init() {
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> OUT.clear());
    }

    /**
     * One that is out and stands for nobody any more is back in the hand: it went with a piece of the world, or with a server that was shut down, or whoever threw it
     * was asleep, dead or in another world when it came undone. Whoever cannot take it now takes it as soon as they can.
     */
    static void tick(net.minecraft.server.MinecraftServer server) {
        if (server.getTicks() % 20 != 13) {
            return;
        }
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            net.minecraft.entity.Entity e = OUT.get(p.getUuid());
            if ((e == null || e.isRemoved()) && WakingData.peek(com.windykindy49.dreamrift.core.DreamerState.peek(server, p.getUuid())).contains("faceOut")) {
                returned(p);
            }
        }
    }

    /** Puts the mask that is out into the hand it was thrown by. False if that hand cannot take it now: it sleeps, and what it holds is dreamt; or it is dead. */
    private static boolean returned(ServerPlayerEntity p) {
        NbtCompound n = WakingData.of(p);
        if (!p.isAlive() || com.windykindy49.dreamrift.core.SleepManager.isAsleep(p) || !n.contains("faceOut")) {
            return false;
        }
        ItemStack mask = ItemStack.fromNbt(n.getCompound("faceOut"));
        n.remove("faceOut");
        p.getInventory().offerOrDrop(mask.isEmpty() ? new ItemStack(WakingThings.FACE) : mask);
        p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sound.SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.3F, 1.2F);
        return true;
    }

    // ------------------------------------------------------------------------------------------------ what it does

    /** The mask has come down here. */
    static WakingDoubleEntity stand(ServerPlayerEntity p, ServerWorld world, Vec3d at, ItemStack mask) {
        WakingDoubleEntity he = WakingDoubleEntity.of(p, world, new SecondFace(p.getUuid(), mask, at, p.getYaw()));
        he.setInvulnerable(false);
        he.at(at, p.getYaw(), 0.0F);
        world.spawnEntity(he);
        thrown(p, he, mask);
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
        this.back(world);
        self.apart();
    }

    /** The mask goes back to whoever threw it, however far they have gone. If they cannot take it now it waits for them: {@link #tick}. */
    private void back(ServerWorld world) {
        ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(this.owner);
        if (p == null) {
            return;
        }
        if (!WakingWorld.is(world)) {
            returned(p);
        } else if (p.getWorld() == world) {
            // (dreamt, and so is the hand)
            p.getInventory().offerOrDrop(this.mask.copy());
        }
    }
}
