package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.block.Bricks;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.Rooms;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/**
 * The captain of the tin soldiers. There was not tin enough for his other leg, and he stands the firmer for it. His camp lies where the
 * light of the door falls. He speaks as captains do, and has an order for every night; whoever carries it out does not go away with nothing.
 */
public class CaptainEntity extends PathAwareEntity implements Friendly, Speech.Speaks {
    /** What he may ask for: a thing and how many, or a deed (then the thing is null). */
    public enum Order {
        BUTTONS(4, 2), COGS(3, 2), SPRINGS(3, 2), COINS(3, 2), COTTON(5, 2), UNSPRUNG(2, 2), DUST(6, 2), CALM(1, 2), CUPS(3, 4), FUR(3, 5), MOTHS(3, 5), BASKET(3, 6);

        /** How many, and from which night on he asks for it. */
        public final int many, from;

        Order(int many, int from) {
            this.many = many;
            this.from = from;
        }

        public Item thing() {
            return switch (this) {
                case BUTTONS -> BedItems.BUTTON;
                case COGS -> BedItems.COG;
                case SPRINGS -> BedItems.SPRING;
                case COINS -> BedItems.COIN;
                case COTTON -> BedItems.COTTON;
                case CUPS -> BedItems.CUP;
                case FUR -> BedItems.FUR;
                default -> null;
            };
        }

        public String key() {
            return "message.dreamrift.bed.captain." + this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** How afraid the child may be at the most in a night when the captain asks for calm. */
    public static float CALM = 45.0F;
    private static final TrackedData<java.util.Optional<Text>> SAYS = DataTracker.registerData(CaptainEntity.class, TrackedDataHandlerRegistry.OPTIONAL_TEXT_COMPONENT);
    private final Speech speech = new Speech(this, SAYS);
    /** For the client: how his hand goes to his hat. */
    public float salute, saluteWas;

    public CaptainEntity(EntityType<? extends CaptainEntity> type, World world) {
        super(type, world);
        this.setInvulnerable(true);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 100.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(SAYS, java.util.Optional.empty());
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        // (the first of these come before he is quite there)
        if (this.speech != null) {
            this.speech.heard(data);
        }
    }

    @Override
    public Speech speech() {
        return this.speech;
    }

    @Override
    public boolean friendOf(Entity who) {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        this.saluteWas = this.salute;
        this.salute = Math.max(0.0F, this.salute - 0.025F);
        this.setVelocity(this.getVelocity().multiply(0.0, 1.0, 0.0));
        if (!this.getWorld().isClient()) {
            this.speech.tick();
            PlayerEntity near = this.getWorld().getClosestPlayer(this, 12.0);
            if (near != null) {
                float yaw = (float)(MathHelper.atan2(near.getZ() - this.getZ(), near.getX() - this.getX()) * 57.2957763671875) - 90.0F;
                this.setHeadYaw(MathHelper.stepUnwrappedAngleTowards(this.headYaw, MathHelper.clamp(MathHelper.wrapDegrees(yaw - this.getYaw()), -70.0F, 70.0F) + this.getYaw(), 8.0F));
            }
        }
    }

    @Override
    public void handleStatus(byte status) {
        if (status == Signs.SALUTE) {
            this.salute = 1.0F;
        } else {
            super.handleStatus(status);
        }
    }

    private void say(Text what) {
        this.speech.say(what);
        this.salutes(null);
    }

    /** His hand goes to his hat. {@code with}: what is to be heard beside that, or null. */
    private void salutes(net.minecraft.sound.SoundEvent with) {
        this.playSound(BedSounds.CAPTAIN, 0.8F, 1.0F);
        if (with != null) {
            this.playSound(with, 0.6F, 1.1F);
        }
        this.getWorld().sendEntityStatus(this, Signs.SALUTE);
    }

    /** The order of this night: the room keeps which it is and how far it has got. */
    public static Order order(NightRun run) {
        NbtCompound r = run.record();
        if (r.getInt("order_night") != run.count()) {
            r.putInt("order_night", run.count());
            // (of what lies behind a door that is still shut he does not speak)
            Order[] all = java.util.Arrays.stream(Order.values()).filter(o -> o.from <= Math.max(2, run.night())).toArray(Order[]::new);
            // the very first is for buttons, which lie about everywhere; and none is given twice in a row
            boolean before = r.getBoolean("order_first");
            int last = before ? r.getInt("order") : -1, n = !before ? Order.BUTTONS.ordinal() : run.world().random.nextInt(all.length);
            r.putInt("order", n == last ? (n + 1) % all.length : n);
            r.putBoolean("order_first", true);
            r.putInt("order_state", 0);
            r.putInt("order_done", 0);
        }
        return Order.values()[Math.floorMod(r.getInt("order"), Order.values().length)];
    }

    /** One of the deeds he asks for has been done. */
    public static void did(NightRun run, Order what) {
        if (run != null && run.night() >= 2 && run.record().getInt("order_state") == 1 && order(run) == what) {
            run.record().putInt("order_done", run.record().getInt("order_done") + 1);
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand == Hand.OFF_HAND) {
            return ActionResult.PASS;
        }
        NightRun run = Rooms.run(this);
        if (this.getWorld().isClient() || run == null || !(player instanceof ServerPlayerEntity sp)) {
            return ActionResult.success(this.getWorld().isClient());
        }
        NbtCompound r = run.record();
        Order order = order(run);
        BedLearn.learn(sp, "bed_captain");
        if (!r.getBoolean("train_key")) {
            r.putBoolean("train_key", true);
            BedThings.give(player, new ItemStack(BedItems.KEY));
            this.salutes(BedSounds.PICK);
            return ActionResult.CONSUME;
        }
        switch (r.getInt("order_state")) {
            case 0 -> {
                r.putInt("order_state", 1);
                this.say(Text.translatable(order.key(), order.many));
            }
            case 1 -> {
                int has = r.getInt("order_done");
                Item thing = order.thing();
                if (thing != null && player.getInventory().count(thing) >= order.many - has) {
                    // (he takes all of it at once, or none)
                    for (int i = 0; i < player.getInventory().size() && has < order.many; i++) {
                        ItemStack s = player.getInventory().getStack(i);
                        if (s.isOf(thing)) {
                            int n = Math.min(order.many - has, s.getCount());
                            s.decrement(n);
                            has += n;
                        }
                    }
                    r.putInt("order_done", has);
                }
                if (has >= order.many) {
                    r.putInt("order_state", 2);
                    this.reward(sp, r);
                } else {
                    this.say(Text.translatable(order.key(), order.many));
                }
            }
            // he has said what he had to say
            default -> this.salutes(null);
        }
        return ActionResult.CONSUME;
    }

    private void reward(ServerPlayerEntity player, NbtCompound r) {
        int n = r.getInt("orders") + 1;
        r.putInt("orders", n);
        BedThings.give(player, new ItemStack(BedItems.SOLDIER, n == 1 ? 2 : 1));
        BedThings.give(player, new ItemStack(BedItems.MARBLE, 6));
        BedThings.give(player, Bricks.handful(this.random));
        this.salutes(BedSounds.BADGE);
        BedLearn.ordered(player);
    }

    /** The night has come to its end and the child was never much afraid. */
    public static void calm(NightRun run, ServerPlayerEntity player) {
        if (run.night() >= 2 && order(run) == Order.CALM && run.record().getInt("order_state") == 1 && run.record().getFloat("worst") <= CALM) {
            run.record().putInt("order_state", 2);
            BedThings.give(player, new ItemStack(BedItems.SOLDIER, 1));
            BedThings.give(player, new ItemStack(BedItems.MARBLE, 6));
            BedLearn.ordered(player);
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL) && super.damage(source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    public boolean canBeLeashedBy(PlayerEntity player) {
        return false;
    }
}
