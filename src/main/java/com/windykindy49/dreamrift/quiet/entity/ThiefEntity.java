package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.QuietLearn;
import com.windykindy49.dreamrift.quiet.QuietMore;
import com.windykindy49.dreamrift.quiet.QuietThings;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * The thieves: they come on tiptoe, one after another, with a pair of tongs or with a spoon, and it would not matter if it were only one. What they have got hold of they run off with to where they came from, faster than they
 * came; and what is gone is gone. Whoever strikes one of them in time has it fall at their feet, and can bring it back.
 */
public class ThiefEntity extends NightEntity {
    /** How long he is at it till he has something, in ticks; how much faster he runs with it; and for how long it lies there when he has let it fall, in ticks. */
    public static int SCOOPS = 32, LIES = 360;
    public static double RUNS = 1.4;
    public static final byte SNEAKS = 0, AT_IT = 1, RUNS_OFF = 2;
    private static final TrackedData<Byte> STATE = DataTracker.registerData(ThiefEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Byte> KIND = DataTracker.registerData(ThiefEntity.class, TrackedDataHandlerRegistry.BYTE);
    private ItemStack load = ItemStack.EMPTY;
    private int at;
    /** On the side of whoever looks: how far his arms are out before him, and how far he stoops over what he takes from. */
    public float reaches, reachesBefore, stoops, stoopsBefore;

    public ThiefEntity(EntityType<? extends ThiefEntity> type, World world) {
        super(type, world);
        this.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return made(8.0, 0.2);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, SNEAKS);
        this.dataTracker.startTracking(KIND, (byte)0);
    }

    public byte state() {
        return this.dataTracker.get(STATE);
    }

    private void state(byte now) {
        if (this.state() != now) {
            this.dataTracker.set(STATE, now);
        }
    }

    /** Black with soot, or full of sand. */
    public int kind() {
        return this.dataTracker.get(KIND);
    }

    /** (There are others of the trade, and each is called by what they have with them.) */
    @Override
    protected net.minecraft.text.Text getDefaultName() {
        return net.minecraft.text.Text.translatable("entity.dreamrift.quiet_thief." + (this.kind() == 1 ? "spoon" : "tongs"));
    }

    /** Whether he has something that is not his. */
    public boolean laden() {
        return !this.load.isEmpty();
    }

    private void holds(Duty duty) {
        this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(duty.tool(this.laden())));
        this.dataTracker.set(KIND, (byte)(duty.sandy() ? 1 : 0));
    }

    @Override
    protected void comes(Duty duty) {
        if (this.getMainHandStack().isEmpty()) {
            this.holds(duty);
        }
        if (this.laden()) {
            this.state(RUNS_OFF);
            this.there(false);
            if (this.stride.tick(duty, RUNS)) {
                // that was that
                this.playSound(QuietMore.THIEF_LAUGHS, 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
                if (this.getWorld() instanceof ServerWorld w) {
                    w.spawnParticles(QuietThings.MIST, this.getX(), this.getBodyY(0.5), this.getZ(), 12, 0.2, 0.4, 0.2, 0.02);
                }
                duty.gone(this);
                this.discard();
            }
            return;
        }
        boolean there = this.stride.tick(duty, 1.0);
        this.there(there);
        this.state(there ? AT_IT : SNEAKS);
        if (!there) {
            this.at = 0;
            return;
        }
        this.faces(duty.head(), 20.0F);
        if (++this.at < SCOOPS) {
            return;
        }
        this.at = 0;
        this.load = duty.scoops();
        if (this.laden()) {
            this.holds(duty);
            this.stride.back(true);
            this.playSound(this.kind() == 1 ? QuietMore.SAND_SCOOPED : QuietMore.EMBER_TAKEN, 0.9F, 0.95F + this.random.nextFloat() * 0.1F);
            this.playSound(QuietMore.THIEF_LAUGHS, 0.6F, 1.1F + this.random.nextFloat() * 0.1F);
        }
    }

    /** Whatever holds him, he lets go of what he has. */
    @Override
    protected void kept(Duty duty) {
        this.state(SNEAKS);
        this.spills(duty);
    }

    /** (And whoever sends him off has that of him first.) */
    @Override
    public void leaves() {
        this.spills(Duty.of(this));
        super.leaves();
    }

    private void spills(Duty duty) {
        if (!this.laden() || !(this.getWorld() instanceof ServerWorld w)) {
            return;
        }
        ItemEntity e = new ItemEntity(w, this.getX(), this.getBodyY(0.6), this.getZ(), this.load, (this.random.nextDouble() - 0.5) * 0.12, 0.26, (this.random.nextDouble() - 0.5) * 0.12);
        // (it does not lie there for ever: it goes out, and it runs away between the boards)
        NbtCompound n = e.writeNbt(new NbtCompound());
        n.putShort("Age", (short)(6000 - LIES));
        n.putShort("PickupDelay", (short)8);
        e.readNbt(n);
        w.spawnEntity(e);
        this.load = ItemStack.EMPTY;
        this.stride.back(false);
        if (duty != null) {
            this.holds(duty);
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean had = this.laden(), hurt = super.damage(source, amount);
        if (hurt) {
            this.at = 0;
            this.spills(Duty.of(this));
            if (had) {
                QuietLearn.by(source.getAttacker(), "thief");
            }
        }
        return hurt;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.reachesBefore = this.reaches;
            this.stoopsBefore = this.stoops;
            this.reaches += ((this.state() == SNEAKS ? 0.0F : 1.0F) - this.reaches) * 0.2F;
            this.stoops += ((this.state() == AT_IT ? 1.0F : 0.0F) - this.stoops) * 0.2F;
        }
    }

    @Override
    protected float getActiveEyeHeight(net.minecraft.entity.EntityPose pose, net.minecraft.entity.EntityDimensions dimensions) {
        return 0.88F;
    }

    /** One hears next to nothing of him, unless he runs. */
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(QuietMore.THIEF_STEPS, this.state() == RUNS_OFF ? 0.45F : 0.16F, 0.95F + this.random.nextFloat() * 0.15F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietMore.THIEF_SQUEAKS;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietMore.THIEF_GONE;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.HOSTILE;
    }
}
