package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Ferry;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Language;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The ferrywoman: an old woman in a raincoat who sits on a bench at the end of the world and knits a net out of other people's names. She tells what she has
 * to tell one line at a time, and does not like to be interrupted: whoever speaks to her while she speaks hears it all again from the beginning.
 */
public class FerrywomanEntity extends MobEntity {
    private static final TrackedData<String> TOPIC = DataTracker.registerData(FerrywomanEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Integer> LINE = DataTracker.registerData(FerrywomanEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> WORK = DataTracker.registerData(FerrywomanEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> DOZES = DataTracker.registerData(FerrywomanEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** How far one may go from her before she takes it that one is not listening. */
    private static final double HEARS = 9.0;
    private BlockPos home;
    private int lines, left, quiet = 200;
    private UUID to;
    /** What she was saying when somebody spoke. */
    private String lostThread = "";
    private int lostLines;
    // on the game of whoever looks: when the line she says now was begun; and how far she has nodded off
    public int since;
    public float nods, prevNods;
    /** How long she will sleep yet. */
    private int sleeps;

    public FerrywomanEntity(EntityType<? extends FerrywomanEntity> type, World world) {
        super(type, world);
        this.setPersistent();
        this.setNoGravity(true);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(TOPIC, "");
        this.dataTracker.startTracking(LINE, 0);
        this.dataTracker.startTracking(WORK, 0);
        this.dataTracker.startTracking(DOZES, false);
    }

    public void home(BlockPos home) {
        this.home = home;
    }

    // ---- speaking
    /** She is telling something she means one to hear; what she mumbles to herself does not count. */
    public boolean speaking() {
        return !this.topic().isEmpty() && !this.topic().startsWith("idle");
    }

    public String topic() {
        return this.dataTracker.get(TOPIC);
    }

    public int line() {
        return this.dataTracker.get(LINE);
    }

    /** Whether she is at the bell with a hammer just now. */
    public boolean works() {
        return this.dataTracker.get(WORK) > 0;
    }

    /** Whether she has dropped off over her net. She only does since her dream is back where it belongs. */
    public boolean dozes() {
        return this.dataTracker.get(DOZES);
    }

    public void doze(int ticks) {
        this.sleeps = ticks;
        this.dataTracker.set(DOZES, ticks > 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.prevNods = this.nods;
            this.nods += ((this.dozes() ? 1.0F : 0.0F) - this.nods) * (this.dozes() ? 0.03F : 0.25F);
        }
    }

    /** She begins to tell: so many lines, to this one. */
    public void say(String topic, int lines, ServerPlayerEntity player) {
        this.lines = lines;
        this.to = player == null ? null : player.getUuid();
        this.dataTracker.set(TOPIC, topic);
        this.begin(0);
    }

    private void begin(int line) {
        this.dataTracker.set(LINE, line);
        String said = Language.getInstance().get("ferry.dreamrift.deep." + this.topic() + "." + line);
        // read aloud without hurry: so long for a breath, and so long for each letter
        this.left = MathHelper.clamp(34 + (int)(said.length() * 1.25), 50, 190);
        this.getWorld().playSound(null, this.getX(), this.getEyeY(), this.getZ(), DeepSounds.FERRY_TALK, SoundCategory.NEUTRAL, 0.8F, 0.94F + this.random.nextFloat() * 0.12F);
        if (this.speaking() && this.getWorld() instanceof ServerWorld world) {
            // what she tells somebody can be read again in the chat; what she mumbles to herself is only over her head
            Text spoken = Text.translatable("chat.type.text", this.getDisplayName(), Ferry.line(this.topic(), line));
            world.getPlayers(p -> p.squaredDistanceTo(this) < HEARS * HEARS).forEach(p -> p.sendMessage(spoken, false));
        }
    }

    /** Somebody has spoken over her. She loses the thread, says so once, and begins again; false if she is cross already. */
    public boolean crossed() {
        if (this.topic().equals("cross")) {
            return false;
        }
        this.lostThread = this.topic();
        this.lostLines = this.lines;
        this.dataTracker.set(TOPIC, "cross");
        this.lines = 1;
        this.begin(this.random.nextInt(Ferry.lines("cross")));
        this.left = 60;
        return true;
    }

    /** She goes to the bell with rivets and a hammer; one hears it from the bench. */
    public void work() {
        this.dataTracker.set(WORK, 70);
    }

    @Override
    protected void mobTick() {
        if (this.home != null && this.squaredDistanceTo(this.home.getX() + 1.0, this.home.getY() + 0.5, this.home.getZ() + 0.55) > 0.01) {
            this.setPosition(this.home.getX() + 1.0, this.home.getY() + 0.5, this.home.getZ() + 0.55);
        }
        this.setVelocity(Vec3d.ZERO);
        if (this.works()) {
            this.dataTracker.set(WORK, this.dataTracker.get(WORK) - 1);
        }
        PlayerEntity near = this.getWorld().getClosestPlayer(this, 12.0);
        if (this.dozes()) {
            this.setPitch(24.0F);
            if (--this.sleeps <= 0) {
                this.doze(0);
            } else if (near != null && this.age % 64 == 0) {
                this.getWorld().playSound(null, this.getX(), this.getEyeY(), this.getZ(), DeepSounds.FERRY_DOZE, SoundCategory.NEUTRAL, 0.5F, 1.0F);
            }
            return;
        }
        if (near != null && !this.works() && this.age % 70 == 0 && this.random.nextInt(3) != 0) {
            this.getWorld().playSound(null, this.getX(), this.getY() + 0.6, this.getZ(), DeepSounds.NEEDLES, SoundCategory.NEUTRAL, 0.5F, 0.94F + this.random.nextFloat() * 0.12F);
        }
        this.look(near);
        if (this.topic().isEmpty()) {
            this.hum(near);
            return;
        }
        ServerPlayerEntity one = this.to != null && this.getServer() != null ? this.getServer().getPlayerManager().getPlayer(this.to) : null;
        if (this.to != null && (one == null || one.getWorld() != this.getWorld() || one.squaredDistanceTo(this) > HEARS * HEARS)) {
            this.dataTracker.set(TOPIC, "");                                     // they have gone: it will keep
            this.quiet = 300;
            return;
        }
        if (--this.left > 0) {
            return;
        }
        if (this.topic().equals("cross")) {
            this.dataTracker.set(TOPIC, this.lostThread);
            this.lines = this.lostLines;
            this.begin(0);
        } else if (this.line() + 1 < this.lines) {
            this.begin(this.line() + 1);
        } else {
            String said = this.topic();
            this.dataTracker.set(TOPIC, "");
            this.quiet = 400 + this.random.nextInt(400);
            if (one != null) {
                Ferry.said(one, said);
            }
        }
    }

    /** To herself, or to whoever sits by her and says nothing. */
    private void hum(PlayerEntity near) {
        if (near == null || --this.quiet > 0) {
            return;
        }
        this.quiet = 500 + this.random.nextInt(700);
        com.windykindy49.dreamrift.deep.Ocean ocean = com.windykindy49.dreamrift.deep.Ocean.at(this.getX());
        if (ocean != null && ocean.moored != null && this.random.nextInt(2) == 0) {
            this.doze(900 + this.random.nextInt(900));
            return;
        }
        boolean met = near instanceof ServerPlayerEntity sp && Diver.of(sp).met;
        if (met && this.random.nextInt(3) != 0) {
            int which = this.random.nextInt(5);
            this.say("idle" + which, Ferry.lines("idle" + which), null);
        } else {
            this.getWorld().playSound(null, this.getX(), this.getEyeY(), this.getZ(), DeepSounds.FERRY_HUM, SoundCategory.NEUTRAL, 0.7F, 1.0F);
        }
    }

    private void look(PlayerEntity at) {
        float yaw = this.home == null ? this.getYaw() : 0.0F, head = yaw, pitch = 24.0F;
        boolean speaks = this.speaking() && at != null;
        if (speaks || at != null && this.age % 300 < 60) {
            double dx = at.getX() - this.getX(), dz = at.getZ() - this.getZ(), dy = at.getEyeY() - this.getEyeY();
            float to = (float)(MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
            head = yaw + MathHelper.clamp(MathHelper.wrapDegrees(to - yaw), -72.0F, 72.0F);
            pitch = (float)(-MathHelper.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI);
        }
        this.setYaw(yaw);
        this.bodyYaw = yaw;
        this.headYaw += MathHelper.wrapDegrees(head - this.headYaw) * 0.12F;
        this.setPitch(this.getPitch() + (pitch - this.getPitch()) * 0.12F);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (TOPIC.equals(data) || LINE.equals(data)) {
            this.since = this.age;
        }
    }

    // ---- the rest
    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity sp) {
            Ferry.speak(sp, this);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isOf(net.minecraft.entity.damage.DamageTypes.OUT_OF_WORLD) || source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL) || source.isSourceCreativePlayer()) {
            return super.damage(source, amount);
        }
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(Entity entity) {
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.home != null) {
            nbt.put("Home", NbtHelper.fromBlockPos(this.home));
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Home")) {
            this.home = NbtHelper.toBlockPos(nbt.getCompound("Home"));
        }
    }
}
