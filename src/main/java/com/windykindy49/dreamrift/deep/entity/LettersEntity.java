package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepBuild;
import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepField;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Memory;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Letter fish: a school of small fish each in the shape of a letter. They come together into words: now a hint, and then they swim a way towards what the word
 * is for; now a threat, and then one of them eats the name of a thing. Caught in a net, the letter gives the name back.
 */
public class LettersEntity extends Drifter {
    /** How long a stolen name is gone unless it is caught, in ticks; how many letters there are to a school. */
    public static int NAME_GONE = 2400;
    public static final int MOST = 14, HINTS = 4, THREATS = 6;
    /** The word they make: -1 for none, up to a hundred a hint, from there on a threat. */
    private static final TrackedData<Integer> WORD = DataTracker.registerData(LettersEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> COUNT = DataTracker.registerData(LettersEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private Vec3d to;
    private int until, next = 160, sated;
    // on the game of whoever looks: when they began to come together or to part
    public int since;

    public LettersEntity(EntityType<? extends LettersEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 10.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(WORD, -1);
        this.dataTracker.startTracking(COUNT, MOST);
    }

    public int word() {
        return this.dataTracker.get(WORD);
    }

    public int count() {
        return this.dataTracker.get(COUNT);
    }

    /** What the word is called in the language file: everybody reads it in their own. */
    public static String key(int word) {
        return word >= 100 ? "word.dreamrift.deep.threat." + (word - 100) : "word.dreamrift.deep.hint." + word;
    }

    /** They come together into a word for so long. */
    public void form(int word, int ticks) {
        this.dataTracker.set(WORD, word);
        this.until = ticks;
        this.playSound(DeepSounds.LETTERS_WORD, 1.0F, word >= 100 ? 0.8F : 1.1F);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (WORD.equals(data)) {
            this.since = this.age;
        }
    }

    /** What there is to be found in this layer and where: the hint they would give, told from here; null if there is nothing left to say. */
    private Vec3d aim(Ocean ocean, Diver diver, int layer) {
        if (layer == 0 && !diver.gift(0)) {
            int[] u = DeepBuild.umbrella(ocean.seed);
            return new Vec3d(ocean.x() + u[0], u[2] + 3.0, ocean.z() + u[1]);
        }
        if (layer == 1) {
            int[][] all = DeepBuild.divers();
            Vec3d best = null;
            for (int i = 0; i < all.length; i++) {
                Vec3d at = new Vec3d(ocean.x() + all[i][0], DeepField.GROUND[1] + 4.0, ocean.z() + all[i][1]);
                if (ocean.named[i] == null && (best == null || at.squaredDistanceTo(this.getPos()) < best.squaredDistanceTo(this.getPos()))) {
                    best = at;
                }
            }
            return best;
        }
        return layer == 2 && !ocean.sings() ? new Vec3d(ocean.x() + DeepBuild.WHALE_X, DeepField.GROUND[2] + 9.0, ocean.z() + DeepBuild.WHALE_Z) : null;
    }

    @Override
    protected void mobTick() {
        ServerWorld world = (ServerWorld)this.getWorld();
        if (this.sated > 0) {
            this.sated--;
        }
        ServerPlayerEntity near = world.getClosestPlayer(this.getX(), this.getY(), this.getZ(), 28.0, p -> !p.isSpectator() && !(p.getVehicle() instanceof BellEntity)) instanceof ServerPlayerEntity p ? p : null;
        if (this.word() >= 0) {
            if (--this.until <= 0) {
                boolean threat = this.word() >= 100;
                this.dataTracker.set(WORD, -1);
                this.next = 260 + this.random.nextInt(300);
                this.to = threat ? null : this.to;
            } else if (this.word() >= 100 && near != null) {
                // a threat hangs before one's face, and comes nearer
                Vec3d before = near.getEyePos().add(near.getRotationVec(1.0F).multiply(this.until > 40 ? 5.0 : 1.2));
                this.push(before, 0.018);
                if (this.until < 34 && this.sated == 0 && this.squaredDistanceTo(near.getEyePos()) < 9.0) {
                    this.bite(near);
                }
            }
        } else if (near != null && --this.next <= 0 && Deep.is(world)) {
            Ocean ocean = Ocean.at(this.getX());
            int layer = Deep.layer(this.getY());
            Vec3d aim = ocean == null ? null : this.aim(ocean, Diver.of(near), layer);
            boolean bites = this.sated == 0 && !near.isCreative() && !Memory.sheltered(near) && Diver.of(near).stolenSlot < 0;
            if (aim != null && (!bites || this.random.nextInt(5) < 3)) {
                this.to = this.getPos().add(aim.subtract(this.getPos()).normalize().multiply(Math.min(26.0, aim.distanceTo(this.getPos()))));
                this.form(layer, 200);
            } else if (bites) {
                this.form(100 + this.random.nextInt(THREATS), 130);
            } else {
                this.form(3, 120);
            }
            Diver.log(near, "deep_twilight");
        }
        if (this.word() < 100) {
            if (this.to == null || this.squaredDistanceTo(this.to) < 3.0 || this.word() < 0 && this.random.nextInt(140) == 0) {
                this.to = near != null && this.random.nextInt(3) == 0 ? near.getEyePos().add(this.random.nextDouble() * 6.0 - 3.0, 1.0 + this.random.nextDouble() * 2.0, this.random.nextDouble() * 6.0 - 3.0) : this.wander(12.0, 4.0);
            }
            this.push(this.to, this.word() >= 0 ? 0.012 : 0.008);
        }
        this.heed(this.getVelocity(), 6.0F);
        if (this.age % 90 == this.getId() % 90) {
            this.playSound(DeepSounds.LETTERS_RUSTLE, 0.6F, 0.9F + this.random.nextFloat() * 0.2F);
        }
    }

    /** One of them eats the name of what one holds, or of something at one's belt. */
    public boolean bite(ServerPlayerEntity player) {
        int slot = player.getInventory().selectedSlot;
        for (int i = 0; i < 9 && player.getInventory().getStack(slot).isEmpty(); i++) {
            slot = (slot + 1) % 9;
        }
        Diver diver = Diver.of(player);
        if (player.getInventory().getStack(slot).isEmpty() || diver.stolenSlot >= 0) {
            return false;
        }
        diver.stolenSlot = slot;
        diver.stolenUntil = player.getServer().getTicks() + NAME_GONE;
        this.sated = 1200;
        this.until = Math.min(this.until, 20);
        this.playSound(DeepSounds.LETTERS_BITE, 1.0F, 1.0F);
        player.sendMessage(Text.translatable("message.dreamrift.deep.name_gone"), true);
        DeepNet.state(player, diver);
        return true;
    }

    /** Swept through with a net: a letter is caught. Whose name was in it, theirs it is again; and a letter with no name in it is a blank tag. */
    public boolean net(ServerPlayerEntity player) {
        this.playSound(DeepSounds.LETTERS_CAUGHT, 1.0F, 1.0F);
        this.dataTracker.set(COUNT, this.count() - 1);
        this.push(player.getEyePos(), -0.5);
        this.dataTracker.set(WORD, -1);
        this.next = 300;
        Diver diver = Diver.of(player);
        if (diver.stolenSlot >= 0) {
            ItemStack stack = player.getInventory().getStack(diver.stolenSlot);
            diver.stolenSlot = -1;
            DeepNet.state(player, diver);
            player.sendMessage(Text.translatable("message.dreamrift.deep.name_back", stack.getName()), true);
            DeepDeeds.give(player, "name_back");
        } else if (this.random.nextInt(2) == 0) {
            player.getInventory().offerOrDrop(new ItemStack(DeepThings.TAG));
        }
        if (this.count() <= 4) {
            this.discard();                                                  // too few of them left to say anything
        }
        return true;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (ends(source)) {
            return super.damage(source, amount);
        }
        if (!this.getWorld().isClient() && source.getPosition() != null) {
            // they part before a hand, and come together behind it
            this.push(source.getPosition(), -0.35);
            this.dataTracker.set(WORD, -1);
            this.playSound(DeepSounds.LETTERS_HURT, 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
        }
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return DeepSounds.LETTERS_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DeepSounds.LETTERS_HURT;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.NEUTRAL;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Letters", this.count());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(COUNT, nbt.contains("Letters") ? nbt.getInt("Letters") : MOST);
    }
}
