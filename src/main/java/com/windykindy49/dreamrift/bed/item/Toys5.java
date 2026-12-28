package com.windykindy49.dreamrift.bed.item;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.draw.FriendEntity;
import com.windykindy49.dreamrift.bed.draw.PictureEntity;
import com.windykindy49.dreamrift.bed.entity.BearEntity;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.CarEntity;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.entity.GadgetEntity;
import com.windykindy49.dreamrift.bed.entity.PlaneEntity;
import com.windykindy49.dreamrift.bed.entity.PloughEntity;
import com.windykindy49.dreamrift.bed.entity.ShipEntity;
import com.windykindy49.dreamrift.bed.entity.SoldierEntity;
import com.windykindy49.dreamrift.bed.entity.StickerEntity;
import com.windykindy49.dreamrift.bed.entity.TopEntity;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.Child;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.other.Away;
import com.windykindy49.dreamrift.bed.other.Elsewhere;
import com.windykindy49.dreamrift.bed.other.Visit;
import com.windykindy49.dreamrift.bed.room.Theme;
import java.util.List;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.item.ShieldItem;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/** What one brings home from the rooms of other children and out of the books, and what one is lent there. */
public final class Toys5 {
    /** How much of the fear a page takes when it is read aloud, and how near the bed one has to be for that; and from how far of what it would be otherwise one is noticed behind the shield. */
    public static float TAKES = 14.0F;
    public static double NEAR = 16.0, NOTICED = 0.12;

    private Toys5() {
    }

    // ------------------------------------------------------------------ what is lent
    /** A pillow. One throws it before one's feet, or down where there is no floor. */
    public static final class Pillow extends Item {
        public Pillow(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (world instanceof ServerWorld) {
                GadgetEntity g = new GadgetEntity(BedEntities.GADGET, world);
                Visit v = Elsewhere.visit(user);
                g.of(GadgetEntity.Kind.PILLOW, v == null ? Theme.DACHA : v.theme);
                Vec3d look = user.getRotationVec(1.0F);
                g.refreshPositionAndAngles(user.getX() + look.x, user.getEyeY() - 0.6, user.getZ() + look.z, user.getYaw(), 0.0F);
                g.setVelocity(look.multiply(0.62).add(0.0, 0.12, 0.0));
                world.spawnEntity(g);
                if (v != null) {
                    v.adopt(g);
                }
                world.playSound(null, user.getBlockPos(), BedSounds.CLOTH, SoundCategory.PLAYERS, 0.7F, 0.9F);
                stack.decrement(1);
            }
            return TypedActionResult.success(stack, world.isClient());
        }
    }

    /** The wax that lies at the beginning of the colouring book. It takes whatever colour is wanted. */
    public static final class BookWax extends Item {
        static final double REACH = 7.0;

        public BookWax(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            Vec3d from = user.getEyePos();
            BlockHitResult hit = world.raycast(new RaycastContext(from, from.add(user.getRotationVec(1.0F).multiply(REACH)), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, user));
            if (hit.getType() != HitResult.Type.BLOCK) {
                return TypedActionResult.pass(stack);
            }
            if (user instanceof ServerPlayerEntity p) {
                Elsewhere.colours(p, hit.getBlockPos());
            }
            return TypedActionResult.success(stack, world.isClient());
        }
    }

    // ------------------------------------------------------------------ out of the books
    /** A leaf out of a book. Read aloud by a bed where somebody sleeps badly, it takes some of the fear away; then it is worn out. */
    public static final class Page extends Item {
        public Page(Settings settings) {
            super(settings);
        }

        @Override
        public int getMaxUseTime(ItemStack stack) {
            return 50;
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.BLOCK;
        }

        private static boolean by(PlayerEntity who) {
            Vec3d l = Rooms.local(who.getPos());
            return Rooms.is(who.getWorld()) && Rooms.strip(who.getZ()) < Elsewhere.BOOK && Child.fromBed(l) < NEAR;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!by(user)) {
                return TypedActionResult.pass(stack);
            }
            user.setCurrentHand(hand);
            return TypedActionResult.consume(stack);
        }

        @Override
        public void usageTick(World world, LivingEntity user, ItemStack stack, int left) {
            if (!world.isClient() && left % 11 == 0) {
                world.playSound(null, user.getBlockPos(), BedSounds.READS, SoundCategory.PLAYERS, 0.8F, 0.95F + world.random.nextFloat() * 0.12F);
            }
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (user instanceof ServerPlayerEntity p && by(p)) {
                NightRun run = Rooms.run(p);
                Away away = Elsewhere.at(p);
                if (run != null) {
                    run.frighten(-TAKES);
                } else if (away != null) {
                    away.frighten(-TAKES);
                }
                BedLearn.grant(p, "bed_read_aloud");
                if (!p.isCreative()) {
                    stack.decrement(1);
                }
            }
            return stack;
        }
    }

    /** A mark out of a book. Laid down somewhere in one's own room it keeps the place: the next time one comes in, one comes in there. */
    public static final class Mark extends Item {
        public Mark(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext c) {
            BlockPos at = c.getBlockPos().up();
            PlayerEntity p = c.getPlayer();
            if (c.getSide() != Direction.UP || p == null || !Rooms.own(p) || !c.getWorld().getBlockState(at).isAir() || !c.getWorld().getBlockState(c.getBlockPos()).isSideSolidFullSquare(c.getWorld(), c.getBlockPos(), Direction.UP)) {
                return ActionResult.PASS;
            }
            if (p instanceof ServerPlayerEntity sp) {
                com.windykindy49.dreamrift.bed.block.Marks.lays(sp, at);
                c.getStack().decrement(1);
            }
            return ActionResult.success(c.getWorld().isClient());
        }
    }

    // ------------------------------------------------------------------ what each of the rooms is known for
    /** A ship in a bottle. On water she comes out. */
    public static final class Ship extends Item {
        public Ship(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            Vec3d from = user.getEyePos();
            BlockHitResult hit = world.raycast(new RaycastContext(from, from.add(user.getRotationVec(1.0F).multiply(5.0)), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.ANY, user));
            if (hit.getType() != HitResult.Type.BLOCK || !world.getFluidState(hit.getBlockPos()).isIn(net.minecraft.registry.tag.FluidTags.WATER)) {
                return TypedActionResult.pass(stack);
            }
            if (!world.isClient()) {
                ShipEntity s = new ShipEntity(BedEntities.SHIP, world);
                s.refreshPositionAndAngles(hit.getPos().x, hit.getPos().y, hit.getPos().z, user.getYaw(), 0.0F);
                if (!world.isSpaceEmpty(s, s.getBoundingBox())) {
                    return TypedActionResult.fail(stack);
                }
                s.of(stack);
                world.spawnEntity(s);
                world.playSound(null, s.getX(), s.getY(), s.getZ(), BedSounds.CORK, SoundCategory.PLAYERS, 0.9F, 1.1F);
                stack.decrement(1);
                user.incrementStat(net.minecraft.stat.Stats.USED.getOrCreateStat(this));
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        /** (one does not lay a full hold into a chest within a chest) */
        @Override
        public boolean canBeNested() {
            return false;
        }
    }

    /** A shield of cardboard, with a wall painted on it. Whoever crouches behind it is a wall, and nobody looks twice at a wall. */
    public static final class Shield extends ShieldItem {
        public Shield(Settings settings) {
            super(settings);
        }

        @Override
        public boolean canRepair(ItemStack stack, ItemStack with) {
            return with.isOf(Items.PAPER);
        }

        @Override
        public String getTranslationKey(ItemStack stack) {
            return this.getTranslationKey();
        }

        public static boolean wall(LivingEntity who) {
            return who.isSneaking() && who.isUsingItem() && who.getActiveItem().getItem() instanceof Shield;
        }
    }

    /** Raspberry jam of somebody's grandmother: eight spoons to a jar. Each is a meal, warms one, and helps against whatever one has caught. */
    public static final class Jam extends Item {
        public static final int SPOONS = 8;

        public Jam(Settings settings) {
            super(settings);
        }

        @Override
        public int getMaxUseTime(ItemStack stack) {
            return 28;
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.EAT;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            user.setCurrentHand(hand);
            return TypedActionResult.consume(user.getStackInHand(hand));
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (world.isClient()) {
                return stack;
            }
            if (user instanceof PlayerEntity p) {
                p.getHungerManager().add(5, 0.8F);
            }
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 1));
            user.setFrozenTicks(0);
            user.getStatusEffects().stream().filter(e -> e.getEffectType().getCategory() == StatusEffectCategory.HARMFUL).findFirst().ifPresent(e -> user.removeStatusEffect(e.getEffectType()));
            if (user instanceof ServerPlayerEntity sp) {
                Criteria.CONSUME_ITEM.trigger(sp, stack);
                if (sp.isCreative()) {
                    return stack;
                }
            }
            stack.setDamage(stack.getDamage() + 1);
            return stack.getDamage() >= stack.getMaxDamage() ? new ItemStack(Items.GLASS_BOTTLE) : stack;
        }

        @Override
        public boolean isEnchantable(ItemStack stack) {
            return false;
        }
    }

    /** The dinosaur that ploughs, not wound. */
    public static final class Plough extends Item {
        public Plough(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext c) {
            if (c.getSide() != Direction.UP) {
                return ActionResult.PASS;
            }
            if (!c.getWorld().isClient()) {
                PloughEntity e = new PloughEntity(BedEntities.PLOUGH, c.getWorld());
                Vec3d at = c.getHitPos();
                e.refreshPositionAndAngles(at.x, at.y, at.z, c.getPlayer() == null ? 0.0F : c.getPlayer().getHorizontalFacing().asRotation(), 0.0F);
                if (!c.getWorld().isSpaceEmpty(e, e.getBoundingBox())) {
                    return ActionResult.FAIL;
                }
                c.getWorld().spawnEntity(e);
                c.getWorld().playSound(null, at.x, at.y, at.z, BedSounds.PUT, SoundCategory.PLAYERS, 0.8F, 1.0F);
                c.getStack().decrement(1);
            }
            return ActionResult.success(c.getWorld().isClient());
        }
    }

    /** What somebody has set up or let fall, as it was in their pocket; nothing if it was in nobody's. */
    public static List<ItemStack> up(Entity e) {
        if (e instanceof ItemEntity i) {
            return List.of(i.getStack());
        } else if (e instanceof SoldierEntity s) {
            return s.lent() ? List.of() : List.of(new ItemStack(BedItems.SOLDIER));
        } else if (e instanceof BearEntity b) {
            return List.of(b.up());
        } else if (e instanceof FriendEntity f) {
            return List.of(f.leaf(), f.getMainHandStack());
        } else if (e instanceof PlaneEntity) {
            return List.of(new ItemStack(BedItems.PLANE));
        } else if (e instanceof CarEntity || e instanceof TopEntity || e instanceof PloughEntity || e instanceof StickerEntity || e instanceof FoundEntity || e instanceof PictureEntity) {
            return List.of(e.getPickBlockStack());
        }
        return List.of();
    }

    /** Whether something is only lent where one is: it stays there when one goes. */
    public static boolean lent(ItemStack s) {
        if (s.isOf(BedItems.PILLOW) || s.isOf(BedItems.BOOK_WAX)) {
            return true;
        }
        for (Item i : BedItems.ERRANDS) {
            if (s.isOf(i)) {
                return true;
            }
        }
        return false;
    }
}
