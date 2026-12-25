package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Ferry;
import com.windykindy49.dreamrift.deep.Stillness;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * The goldfish, which keeps a shop in a bowl on a stool in the middle of nothing. Greeted, it sells; and three seconds later it does not know that anybody has been there. It greets everybody for the
 * first time. One of the same kind can be taken home: that one sells nothing, but it is always glad to meet one.
 */
public class GoldfishEntity extends Entity {
    /** How long it remembers whoever it has met, in ticks; and one time in so many it has forgotten by the end of a bargain that there was a price. */
    public static int REMEMBERS = 60, FORGIVES = 6;
    public static final Ferry.Trade[] SELLS = {
        new Ferry.Trade(new ItemStack[]{new ItemStack(DeepThings.PEARL, 4), new ItemStack(DeepThings.LURE, 1)}, new ItemStack(DeepThings.SOUNDER)),
        new Ferry.Trade(new ItemStack[]{new ItemStack(DeepThings.PEARL, 1)}, new ItemStack(net.minecraft.item.Items.GLASS_BOTTLE, 3)),
        new Ferry.Trade(new ItemStack[]{new ItemStack(DeepThings.PEARL, 8)}, new ItemStack(DeepThings.BOWL))};
    /** What it says; which it says is told to those who look, and since when. */
    public static final String[] LINES = {"", "hello", "called", "sold", "free"};
    private static final TrackedData<Integer> LINE = DataTracker.registerData(GoldfishEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> HOME = DataTracker.registerData(GoldfishEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private final Map<UUID, Integer> knows = new HashMap<>();
    private final Set<UUID> near = new HashSet<>();
    private int says, then;
    private UUID to;
    public int since;

    public GoldfishEntity(EntityType<? extends GoldfishEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(LINE, 0);
        this.dataTracker.startTracking(HOME, false);
    }

    /** One that somebody has taken home. */
    public boolean home() {
        return this.dataTracker.get(HOME);
    }

    public void home(boolean home) {
        this.dataTracker.set(HOME, home);
    }

    /** What it says just now: the name of a line, or nothing. */
    public String line() {
        return LINES[Math.floorMod(this.dataTracker.get(LINE), LINES.length)];
    }

    public static Text words(String line) {
        return Text.translatable("goldfish.dreamrift.deep." + line);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (LINE.equals(data)) {
            this.since = this.age;
        }
    }

    /** Says this; and after it, if there is one, that. */
    private void say(int line, int then, ServerPlayerEntity to) {
        this.dataTracker.set(LINE, line);
        this.says = 50;
        this.then = then;
        this.to = to == null ? null : to.getUuid();
        this.getWorld().playSound(null, this.getX(), this.getY() + 1.0, this.getZ(), DeepSounds.GOLDFISH, SoundCategory.NEUTRAL, 0.7F, 0.94F + this.random.nextFloat() * 0.12F);
        if (to != null && !this.home()) {
            to.sendMessage(Text.translatable("chat.type.text", this.getDisplayName(), words(LINES[line])), false);
        }
    }

    /** Whether it still knows this one. */
    public boolean knows(PlayerEntity p) {
        return this.left(p) > 0;
    }

    /** For how many ticks more it will know them. */
    public int left(PlayerEntity p) {
        return Math.max(0, this.knows.getOrDefault(p.getUuid(), this.age) - this.age);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            return;
        }
        if (this.home() && this.age % 20 == 0 && !this.stands()) {
            this.dropStack(new ItemStack(DeepThings.BOWL));
            this.discard();
            return;
        }
        if (this.says > 0 && --this.says == 0) {
            ServerPlayerEntity to = this.to == null ? null : this.getServer().getPlayerManager().getPlayer(this.to);
            int next = this.then;
            this.then = 0;
            if (next != 0 && to != null && to.squaredDistanceTo(this) < 64.0) {
                this.say(next, 0, to);
            } else {
                this.dataTracker.set(LINE, 0);
            }
        }
        if (this.age % 5 != 0) {
            return;
        }
        for (PlayerEntity p : this.getWorld().getPlayers()) {
            double far = p.squaredDistanceTo(this);
            if (p.isSpectator() || !(p instanceof ServerPlayerEntity player)) {
                continue;
            }
            if (far < 5.0 * 5.0 && this.near.add(p.getUuid()) && !this.knows(p)) {
                this.greet(player);
            } else if (far > 7.0 * 7.0) {
                this.near.remove(p.getUuid());
            }
        }
    }

    /** It has never seen anybody. */
    private void greet(ServerPlayerEntity player) {
        this.knows.put(player.getUuid(), this.age + REMEMBERS);
        boolean rang = !this.home() && Deep.is(this.getWorld()) && !Diver.of(player).gift(Stillness.LAYER);
        this.say(1, rang ? 2 : 0, player);
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity sp) {
            if (!this.knows(player)) {
                this.greet(sp);
            }
            if (!this.home()) {
                Diver.log(sp, "deep_silence");
                DeepNet.goldfish(sp, this);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    /** One bargain. Only with somebody it still remembers. */
    public static boolean deal(ServerPlayerEntity player, int id, int index) {
        if (!(player.getWorld().getEntityById(id) instanceof GoldfishEntity fish) || fish.home() || fish.squaredDistanceTo(player) > 64.0 || !fish.knows(player) || index < 0 || index >= SELLS.length) {
            return false;
        }
        Ferry.Trade t = SELLS[index];
        boolean free = fish.random.nextInt(FORGIVES) == 0;
        if (free ? !Ferry.pays(player, t.in()) : !Ferry.pay(player, t.in())) {
            return false;
        }
        player.getInventory().offerOrDrop(t.out().copy());
        fish.say(free ? 4 : 3, 0, player);
        DeepDeeds.give(player, "goldfish");
        return true;
    }

    // ---- at home
    /** Whether there is something under it to stand on. */
    private boolean stands() {
        return !this.getWorld().isSpaceEmpty(this, this.getBoundingBox().offset(0.0, -0.1, 0.0));
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld().isClient() || this.isRemoved()) {
            return false;
        }
        if (!this.home()) {
            if (source.isSourceCreativePlayer()) {
                this.discard();
                return true;
            }
            return false;
        }
        if (source.getAttacker() instanceof PlayerEntity p) {
            this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.BOWL_TAKE, SoundCategory.BLOCKS, 0.8F, 1.0F);
            if (!p.isCreative()) {
                this.dropStack(new ItemStack(DeepThings.BOWL));
            }
            this.discard();
            return true;
        }
        return false;
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(DeepThings.BOWL);
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean isCollidable() {
        return !this.isRemoved();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.home(nbt.getBoolean("Home"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putBoolean("Home", this.home());
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }
}
