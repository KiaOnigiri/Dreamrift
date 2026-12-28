package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.guard.Fitted;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Mind;
import java.util.List;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.block.BlockState;
import net.minecraft.block.Fertilizable;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Equipment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** What is paid for a watch, and what one can have for it: the things of whoever watches, those that better a guard, and the plans by which two more of them are made. */
public final class QuietGear {
    private static final String FELTED = "DreamriftFelt", IN = "DreamriftIn";
    /** The same on a guard that walks. */
    public static final String SOFT = "dreamrift.felt";
    /** How far a rattle is heard, and for how long whoever hears it goes there, in ticks; and how long till one may do it again. */
    public static double RATTLES = 14.0;
    public static int LURED = 90, AGAIN = 220;

    /** A coin with one hand on it: an hour that has been watched. */
    public static final Item HOUR = QuietThings.item("quiet_silver_hour", new Item(new FabricItemSettings().rarity(Rarity.UNCOMMON)));
    public static final Item FELT = QuietThings.item("quiet_felt_soles", new Felt(new FabricItemSettings().maxCount(16)));
    public static final Item LENS = QuietThings.item("quiet_owl_lens", new Fits(new FabricItemSettings().maxCount(16).rarity(Rarity.UNCOMMON)));
    public static final Item FEED = QuietThings.item("quiet_moon_feed", new Feed(new FabricItemSettings()));
    public static final Item PLAN_THROWER = QuietThings.item("quiet_plan_thrower", new Item(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item PLAN_BOX = QuietThings.item("quiet_plan_box", new Item(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item PLUGS = QuietThings.item("quiet_earplugs", new Plugs(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item MASK = QuietThings.item("quiet_sleep_mask", new Worn(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item CAP = QuietThings.item("quiet_nightcap", new Worn(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    /** The book of watches: everybody writes into one and the same, whoever's copy it is. */
    public static final Item LOGBOOK = QuietThings.item("quiet_logbook", new Reads(new FabricItemSettings().maxCount(1)));
    public static final Item RATTLE = QuietThings.item("quiet_rattle", new Rattle(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));

    private QuietGear() {
    }

    static void init() {
        // with a mask over the eyes it is night whenever one likes
        EntitySleepEvents.ALLOW_SLEEP_TIME.register((player, pos, vanilla) -> !vanilla && masked(player) ? ActionResult.SUCCESS : ActionResult.PASS);
    }

    private static ItemStack head(LivingEntity e) {
        return e.getEquippedStack(EquipmentSlot.HEAD);
    }

    public static boolean masked(LivingEntity e) {
        return head(e).isOf(MASK);
    }

    /** In a nightcap the Sleepless take one for one of their own. */
    public static boolean capped(LivingEntity e) {
        return head(e).isOf(CAP);
    }

    /** Whether somebody treads on felt: their steps are heard by nobody. */
    public static boolean felted(Entity e) {
        if (e instanceof LivingEntity l) {
            ItemStack feet = l.getEquippedStack(EquipmentSlot.FEET);
            if (feet.hasNbt() && feet.getNbt().getBoolean(FELTED)) {
                return true;
            }
        }
        return e.getCommandTags().contains(SOFT);
    }

    public static boolean felted(ItemStack boots) {
        return boots.hasNbt() && boots.getNbt().getBoolean(FELTED);
    }

    /** Whether somebody has plugs in their ears. */
    public static boolean plugged(PlayerEntity p) {
        for (int i = 0; i < p.getInventory().size(); i++) {
            ItemStack s = p.getInventory().getStack(i);
            if (s.isOf(PLUGS) && in(s)) {
                return true;
            }
        }
        return false;
    }

    public static boolean in(ItemStack plugs) {
        return plugs.hasNbt() && plugs.getNbt().getBoolean(IN);
    }

    private static void heard(World world, PlayerEntity by, SoundEvent what, float loud, float high) {
        world.playSound(null, by.getX(), by.getBodyY(0.5), by.getZ(), what, SoundCategory.PLAYERS, loud, high);
    }

    /** Something with one line under its name that says how it stands with it. */
    private static final class Plugs extends Item {
        Plugs(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack s = user.getStackInHand(hand);
            if (!world.isClient()) {
                s.getOrCreateNbt().putBoolean(IN, !in(s));
                heard(world, user, SoundEvents.BLOCK_HONEY_BLOCK_PLACE, 0.4F, in(s) ? 1.5F : 1.8F);
            }
            return TypedActionResult.success(s, world.isClient());
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            if (in(stack)) {
                tooltip.add(Text.translatable("item.dreamrift.quiet_earplugs.in").formatted(Formatting.GRAY));
            }
        }
    }

    /** On one's head. */
    private static final class Worn extends Item implements Equipment {
        Worn(Settings settings) {
            super(settings);
        }

        @Override
        public EquipmentSlot getSlotType() {
            return EquipmentSlot.HEAD;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ITEM_ARMOR_EQUIP_LEATHER;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            return this.equipAndSwap(this, world, user, hand);
        }
    }

    private static final class Reads extends Item {
        Reads(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            if (user instanceof ServerPlayerEntity p) {
                Logbook.shows(p);
            }
            return TypedActionResult.success(user.getStackInHand(hand), world.isClient());
        }
    }

    /** Glued under the boots one has on; or under the boots of a guard. */
    private static final class Felt extends Item {
        Felt(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack s = user.getStackInHand(hand), feet = user.getEquippedStack(EquipmentSlot.FEET);
            if (feet.isEmpty() || felted(feet)) {
                return TypedActionResult.pass(s);
            }
            if (!world.isClient()) {
                feet.getOrCreateNbt().putBoolean(FELTED, true);
                heard(world, user, QuietThings.TUCK, 0.7F, 1.3F);
                if (!user.getAbilities().creativeMode) {
                    s.decrement(1);
                }
            }
            return TypedActionResult.success(s, world.isClient());
        }

        @Override
        public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
            if (!Guards.is(entity) || entity.getCommandTags().contains(SOFT)) {
                return ActionResult.PASS;
            }
            if (!user.getWorld().isClient()) {
                entity.addCommandTag(SOFT);
                heard(user.getWorld(), user, QuietThings.TUCK, 0.7F, 1.1F);
                if (!user.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
            }
            return ActionResult.success(user.getWorld().isClient());
        }
    }

    /** For a guard that stands: it is put to it, and that is all there is to do. */
    private static class Fits extends Item {
        Fits(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext c) {
            BlockState at = c.getWorld().getBlockState(c.getBlockPos());
            boolean head = at.contains(Properties.DOUBLE_BLOCK_HALF) && at.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER;
            if (!(c.getWorld().getBlockEntity(head ? c.getBlockPos().down() : c.getBlockPos()) instanceof Fitted f)) {
                return ActionResult.PASS;
            }
            if (!(c.getWorld() instanceof ServerWorld) || !(c.getPlayer() instanceof ServerPlayerEntity by)) {
                return ActionResult.SUCCESS;
            }
            if (!f.fits(c.getStack(), by)) {
                return ActionResult.PASS;
            }
            if (!by.getAbilities().creativeMode) {
                c.getStack().decrement(1);
            }
            return ActionResult.CONSUME;
        }
    }

    /** What a moonflower lives on: dust off the moon. Whatever else grows likes it as well, and is grown up at once. */
    private static final class Feed extends Fits {
        Feed(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext c) {
            ActionResult r = super.useOnBlock(c);
            if (r != ActionResult.PASS) {
                return r;
            }
            World world = c.getWorld();
            BlockPos at = c.getBlockPos();
            BlockState s = world.getBlockState(at);
            if (!(s.getBlock() instanceof Fertilizable f) || !f.isFertilizable(world, at, s, world.isClient())) {
                return ActionResult.PASS;
            }
            if (world instanceof ServerWorld w) {
                for (int n = 0; n < 12; n++) {
                    BlockState now = w.getBlockState(at);
                    if (now.getBlock() != s.getBlock() || !f.isFertilizable(w, at, now, false)) {
                        break;
                    }
                    f.grow(w, w.random, at, now);
                }
                w.spawnParticles(QuietThings.MOON, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 14, 0.3, 0.3, 0.3, 0.02);
                w.playSound(null, at, QuietThings.LIGHT_TAKEN, SoundCategory.BLOCKS, 0.7F, 0.8F);
                if (c.getPlayer() == null || !c.getPlayer().getAbilities().creativeMode) {
                    c.getStack().decrement(1);
                }
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** What a child leaves whoever has sat by its cradle. Everybody who hears it has to see what that is. */
    private static final class Rattle extends Item {
        Rattle(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack s = user.getStackInHand(hand);
            user.getItemCooldownManager().set(this, AGAIN);
            if (world instanceof ServerWorld w) {
                heard(w, user, QuietThings.RATTLING, 1.0F, 0.96F + w.random.nextFloat() * 0.08F);
                Vec3d at = user.getPos();
                w.getEntitiesByClass(net.minecraft.entity.mob.WardenEntity.class, user.getBoundingBox().expand(RATTLES), m -> m.isAlive()).forEach(m -> Below.lured(m, user.getBlockPos()));
                for (MobEntity m : w.getEntitiesByClass(MobEntity.class, user.getBoundingBox().expand(RATTLES), m -> m.isAlive() && Foes.monster(m) && m.squaredDistanceTo(user) < RATTLES * RATTLES)) {
                    if (Mind.of(m).call(at, LURED)) {
                        m.setTarget(null);
                        w.spawnParticles(net.minecraft.particle.ParticleTypes.NOTE, m.getX(), m.getY() + m.getHeight() + 0.3, m.getZ(), 0, w.random.nextDouble(), 0.0, 0.0, 1.0);
                    }
                }
            }
            return TypedActionResult.success(s, world.isClient());
        }
    }

    /** What is under the name of boots with felt under them. */
    public static void tooltip(ItemStack stack, List<Text> lines) {
        if (felted(stack)) {
            lines.add(Math.min(1, lines.size()), Text.translatable("item.dreamrift.quiet_felt_soles.under").formatted(Formatting.GRAY));
        }
    }
}
