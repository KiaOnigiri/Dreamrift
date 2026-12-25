package com.windykindy49.dreamrift.bed.item;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Doors;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.BearEntity;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.CarEntity;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.entity.PlaneEntity;
import com.windykindy49.dreamrift.bed.entity.ShotEntity;
import com.windykindy49.dreamrift.bed.entity.SoldierEntity;
import com.windykindy49.dreamrift.bed.entity.TopEntity;
import com.windykindy49.dreamrift.bed.entity.YoyoEntity;
import com.windykindy49.dreamrift.bed.night.NightRun;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/** The toys, as things in one's hand. What they are once they have left it is told by their own classes. */
public final class Toys {
    private Toys() {
    }

    /** A thing as it is when it is new: a torch that is charged, a pistol that is full. */
    public static ItemStack fresh(Item item) {
        ItemStack s = new ItemStack(item);
        if (item instanceof Torch) {
            s.getOrCreateNbt().putInt("charge", Torch.CHARGE);
        } else if (item instanceof Pistol) {
            s.getOrCreateNbt().putInt("water", Pistol.HOLDS);
        }
        return s;
    }

    // ---------------------------------------------------------------- small things
    /** A button, a bead, a cog: it can be laid down where one likes, and lies there. */
    public static final class Part extends Item {
        Part(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            return lay(ctx, ctx.getStack());
        }
    }

    static ActionResult lay(ItemUsageContext ctx, ItemStack stack) {
        if (ctx.getSide() != Direction.UP || ctx.getPlayer() == null) {
            return ActionResult.PASS;
        }
        if (ctx.getWorld() instanceof ServerWorld world) {
            Vec3d at = ctx.getHitPos();
            FoundEntity e = new FoundEntity(BedEntities.FOUND, world);
            e.refreshPositionAndAngles(at.x, at.y, at.z, ctx.getPlayerYaw() + 180.0F, 0.0F);
            e.lie(stack.copyWithCount(1), true, 0);
            world.spawnEntity(e);
            world.playSound(null, at.x, at.y, at.z, BedSounds.PUT, SoundCategory.PLAYERS, 0.6F, 1.1F);
            if (!ctx.getPlayer().getAbilities().creativeMode) {
                stack.decrement(1);
            }
        }
        return ActionResult.success(ctx.getWorld().isClient());
    }

    /** One sock of a pair. Which pair is told by its pattern; the other one of it may be slithering about in the dark. */
    public static final class Sock extends Item {
        public static final int PATTERNS = 6;
        public static final String[] NAMES = {"stripes", "dots", "stars", "checks", "waves", "hearts"};

        Sock(Settings settings) {
            super(settings);
        }

        public static ItemStack of(int pattern) {
            ItemStack s = new ItemStack(BedItems.SOCK);
            s.getOrCreateNbt().putInt("pattern", Math.floorMod(pattern, PATTERNS));
            return s;
        }

        public static int pattern(ItemStack stack) {
            return stack.hasNbt() ? Math.floorMod(stack.getNbt().getInt("pattern"), PATTERNS) : 0;
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> lines, TooltipContext context) {
            lines.add(Text.translatable("item.dreamrift.bed_sock." + NAMES[pattern(stack)]).formatted(Formatting.GRAY));
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            return lay(ctx, ctx.getStack());
        }
    }

    // ---------------------------------------------------------------- the torch
    /** Shines sixteen blocks ahead; what its light falls on in the dark stands still and shrinks. It lasts two minutes and fills again wherever there is light. */
    public static final class Torch extends Item {
        /** How long a full torch shines, in ticks. */
        public static int CHARGE = 2400;
        /** How far it shines, in blocks. */
        public static double REACH = 16.0;
        /** How long a full charge takes to come back where there is light, in ticks. */
        public static int FILLS = 700;
        /** How wide the light is: the cosine of half its angle. */
        public static final double WIDE = 0.955;

        Torch(Settings settings) {
            super(settings);
        }

        public static boolean on(ItemStack stack) {
            return stack.getItem() instanceof Torch && stack.hasNbt() && stack.getNbt().getBoolean("on") && charge(stack) > 0;
        }

        public static int charge(ItemStack stack) {
            return stack.hasNbt() ? stack.getNbt().getInt("charge") : 0;
        }

        /** The torch this one holds and has on, or nothing. */
        public static boolean shines(LivingEntity who) {
            return on(who.getMainHandStack()) || on(who.getOffHandStack());
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient()) {
                boolean on = !on(stack);
                if (on && charge(stack) <= 0) {
                    world.playSound(null, user.getBlockPos(), BedSounds.TORCH_DYING, SoundCategory.PLAYERS, 0.6F, 1.0F);
                } else {
                    stack.getOrCreateNbt().putBoolean("on", on);
                    world.playSound(null, user.getBlockPos(), on ? BedSounds.TORCH_ON : BedSounds.TORCH_OFF, SoundCategory.PLAYERS, 0.7F, 1.0F);
                }
            }
            return TypedActionResult.consume(stack);
        }

        @Override
        public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
            if (!(world instanceof ServerWorld sw) || !(entity instanceof LivingEntity holder)) {
                return;
            }
            boolean held = holder.getMainHandStack() == stack || holder.getOffHandStack() == stack;
            int charge = charge(stack);
            if (stack.hasNbt() && stack.getNbt().getBoolean("on")) {
                if (!held) {
                    stack.getNbt().putBoolean("on", false);
                    return;
                }
                if (charge > 0 && !(entity instanceof PlayerEntity p && p.getAbilities().creativeMode)) {
                    // (counted by tens, so that the thing in one's hand is not told anew every tick)
                    if (world.getTime() % 10 == 0) {
                        charge = Math.max(0, charge - 10);
                        stack.getNbt().putInt("charge", charge);
                        if (charge == 200 || charge == 100) {
                            world.playSound(null, holder.getBlockPos(), BedSounds.TORCH_DYING, SoundCategory.PLAYERS, 0.4F, 1.2F);
                        }
                        if (charge == 0) {
                            stack.getNbt().putBoolean("on", false);
                            world.playSound(null, holder.getBlockPos(), BedSounds.TORCH_OFF, SoundCategory.PLAYERS, 0.7F, 0.8F);
                            return;
                        }
                    }
                }
                if (world.getTime() % 2 == 0) {
                    shine(sw, holder);
                }
            } else if (charge < CHARGE && world.getTime() % 20 == 0) {
                NightRun run = Rooms.run(entity);
                boolean light = run != null ? run.phase() == NightRun.Phase.EVENING || run.lit(entity.getPos()) : world.getLightLevel(LightType.BLOCK, entity.getBlockPos()) >= 10 || world.isDay() && world.isSkyVisible(entity.getBlockPos());
                if (light) {
                    stack.getOrCreateNbt().putInt("charge", Math.min(CHARGE, charge + CHARGE * 20 / FILLS));
                }
            }
        }

        /** Whether the light of the torch held by this one falls on a point. */
        public static boolean falls(LivingEntity holder, Vec3d point) {
            Vec3d from = holder.getEyePos(), to = point.subtract(from);
            double far = to.length();
            return far < REACH && (far < 0.8 || to.multiply(1.0 / far).dotProduct(holder.getRotationVec(1.0F)) > WIDE);
        }

        private static void shine(ServerWorld world, LivingEntity holder) {
            for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, holder.getBoundingBox().expand(REACH), e -> e != holder && e.isAlive() && (e instanceof Foe || e instanceof HostileEntity || e instanceof com.windykindy49.dreamrift.bed.entity.HamsterEntity))) {
                Vec3d middle = e.getBoundingBox().getCenter();
                if (!falls(holder, middle) && !falls(holder, e.getEyePos())) {
                    continue;
                }
                if (world.raycast(new RaycastContext(holder.getEyePos(), middle, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, holder)).getType() != net.minecraft.util.hit.HitResult.Type.MISS) {
                    continue;
                }
                if (e instanceof Foe foe) {
                    foe.shoneOn(holder);
                } else if (e instanceof com.windykindy49.dreamrift.bed.entity.HamsterEntity h) {
                    h.shoneOn();
                } else {
                    // outside the room it only dazzles
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 15, 1, true, false, false));
                }
            }
        }

        @Override
        public boolean isItemBarVisible(ItemStack stack) {
            return charge(stack) < CHARGE;
        }

        @Override
        public int getItemBarStep(ItemStack stack) {
            return Math.round(13.0F * charge(stack) / CHARGE);
        }

        @Override
        public int getItemBarColor(ItemStack stack) {
            return charge(stack) > CHARGE / 5 ? 0xFFD966 : 0xE8664A;
        }

        @Override
        public boolean allowNbtUpdateAnimation(PlayerEntity player, Hand hand, ItemStack old, ItemStack now) {
            return false;
        }

        @Override
        public ItemStack getDefaultStack() {
            return fresh(this);
        }
    }

    // ---------------------------------------------------------------- the yo-yo
    /** Goes six blocks out and comes back; it strikes whatever is on its way, both times. */
    public static final class Yoyo extends Item {
        Yoyo(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (world instanceof ServerWorld sw) {
                YoyoEntity yoyo = new YoyoEntity(sw, user, stack.copy());
                sw.spawnEntity(yoyo);
                world.playSound(null, user.getBlockPos(), BedSounds.YOYO, SoundCategory.PLAYERS, 0.7F, 0.9F + world.random.nextFloat() * 0.2F);
                stack.damage(1, user, p -> p.sendToolBreakStatus(hand));
                user.incrementStat(Stats.USED.getOrCreateStat(this));
            }
            user.getItemCooldownManager().set(this, YoyoEntity.OUT * 2 + 3);
            return TypedActionResult.success(stack, world.isClient());
        }

        @Override
        public int getEnchantability() {
            return 14;
        }
    }

    // ---------------------------------------------------------------- the slingshot
    /** Shoots beads and marbles; a marble bounces off what it does not break. */
    public static final class Slingshot extends RangedWeaponItem {
        Slingshot(Settings settings) {
            super(settings);
        }

        @Override
        public Predicate<ItemStack> getProjectiles() {
            return s -> s.isOf(BedItems.MARBLE) || s.isOf(BedItems.BEAD);
        }

        @Override
        public int getRange() {
            return 15;
        }

        @Override
        public int getMaxUseTime(ItemStack stack) {
            return 72000;
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.BOW;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (user.getProjectileType(stack).isEmpty() && !user.getAbilities().creativeMode) {
                return TypedActionResult.fail(stack);
            }
            user.setCurrentHand(hand);
            world.playSound(null, user.getBlockPos(), BedSounds.SLING_PULL, SoundCategory.PLAYERS, 0.6F, 1.0F);
            return TypedActionResult.consume(stack);
        }

        public static float pull(int used) {
            float f = used / 14.0F;
            return MathHelper.clamp((f * f + f * 2.0F) / 3.0F, 0.0F, 1.0F);
        }

        @Override
        public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int left) {
            if (!(user instanceof PlayerEntity player)) {
                return;
            }
            ItemStack shot = player.getProjectileType(stack);
            boolean free = player.getAbilities().creativeMode;
            if (shot.isEmpty() || !shot.isOf(BedItems.MARBLE) && !shot.isOf(BedItems.BEAD)) {
                if (!free) {
                    return;
                }
                shot = new ItemStack(BedItems.MARBLE);
            }
            float pull = pull(this.getMaxUseTime(stack) - left);
            if (pull < 0.15F) {
                return;
            }
            if (world instanceof ServerWorld sw) {
                ShotEntity e = ShotEntity.of(sw, player, shot.isOf(BedItems.MARBLE) ? ShotEntity.MARBLE : ShotEntity.BEAD);
                e.setVelocity(player, player.getPitch(), player.getYaw(), 0.0F, pull * 2.1F, 1.0F);
                sw.spawnEntity(e);
                stack.damage(1, player, p -> p.sendToolBreakStatus(player.getActiveHand()));
                world.playSound(null, player.getBlockPos(), BedSounds.SLING_SHOT, SoundCategory.PLAYERS, 0.8F, 0.9F + pull * 0.2F);
            }
            if (!free) {
                shot.decrement(1);
                if (shot.isEmpty()) {
                    player.getInventory().removeOne(shot);
                }
            }
            player.incrementStat(Stats.USED.getOrCreateStat(this));
        }
    }

    // ---------------------------------------------------------------- the water pistol
    /** A thin stream for as long as it is held; it washes off dust, drawings and cobwebs and puts out fire. Filled at any water. */
    public static final class Pistol extends Item {
        /** How many squirts a full pistol has in it. */
        public static int HOLDS = 60;

        Pistol(Settings settings) {
            super(settings);
        }

        public static int water(ItemStack stack) {
            return stack.hasNbt() ? stack.getNbt().getInt("water") : 0;
        }

        @Override
        public int getMaxUseTime(ItemStack stack) {
            return 72000;
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.NONE;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            BlockHitResult hit = raycast(world, user, RaycastContext.FluidHandling.SOURCE_ONLY);
            BlockState at = world.getBlockState(hit.getBlockPos());
            if (at.getFluidState().isOf(Fluids.WATER) || at.isOf(Blocks.WATER_CAULDRON)) {
                if (!world.isClient() && water(stack) < HOLDS) {
                    stack.getOrCreateNbt().putInt("water", HOLDS);
                    world.playSound(null, user.getBlockPos(), net.minecraft.sound.SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.PLAYERS, 0.8F, 1.0F);
                }
                return TypedActionResult.success(stack, world.isClient());
            }
            if (water(stack) <= 0 && !user.getAbilities().creativeMode) {
                if (!world.isClient()) {
                    world.playSound(null, user.getBlockPos(), BedSounds.TORCH_OFF, SoundCategory.PLAYERS, 0.5F, 1.6F);
                }
                return TypedActionResult.fail(stack);
            }
            user.setCurrentHand(hand);
            return TypedActionResult.consume(stack);
        }

        @Override
        public void usageTick(World world, LivingEntity user, ItemStack stack, int left) {
            int used = this.getMaxUseTime(stack) - left;
            if (used % 3 != 0 || !(world instanceof ServerWorld sw)) {
                return;
            }
            boolean free = user instanceof PlayerEntity p && p.getAbilities().creativeMode;
            if (water(stack) <= 0 && !free) {
                user.stopUsingItem();
                return;
            }
            if (!free) {
                stack.getOrCreateNbt().putInt("water", water(stack) - 1);
            }
            ShotEntity drop = ShotEntity.of(sw, user, ShotEntity.WATER);
            drop.setVelocity(user, user.getPitch(), user.getYaw(), 0.0F, 1.15F, 1.5F);
            sw.spawnEntity(drop);
            world.playSound(null, user.getBlockPos(), BedSounds.SQUIRT, SoundCategory.PLAYERS, 0.45F, 0.95F + world.random.nextFloat() * 0.15F);
        }

        @Override
        public boolean isItemBarVisible(ItemStack stack) {
            return water(stack) < HOLDS;
        }

        @Override
        public int getItemBarStep(ItemStack stack) {
            return Math.round(13.0F * water(stack) / HOLDS);
        }

        @Override
        public int getItemBarColor(ItemStack stack) {
            return 0x5FB4E8;
        }

        @Override
        public boolean allowNbtUpdateAnimation(PlayerEntity player, Hand hand, ItemStack old, ItemStack now) {
            return false;
        }

        @Override
        public ItemStack getDefaultStack() {
            return fresh(this);
        }
    }

    // ---------------------------------------------------------------- the top
    /** Spun off the hand it wanders about, humming, and knocks away whatever it touches. */
    public static final class Top extends Item {
        Top(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (world instanceof ServerWorld sw) {
                TopEntity top = new TopEntity(BedEntities.TOP, sw);
                Vec3d look = user.getRotationVector();
                top.refreshPositionAndAngles(user.getX() + look.x * 0.8, user.getEyeY() - 0.5, user.getZ() + look.z * 0.8, user.getYaw(), 0.0F);
                top.setVelocity(look.x * 0.5, 0.12 + look.y * 0.3, look.z * 0.5);
                ItemStack thrown = stack.copyWithCount(1);
                thrown.damage(1, world.random, null);
                top.spin(user, thrown);
                sw.spawnEntity(top);
                world.playSound(null, user.getBlockPos(), BedSounds.WIND_UP, SoundCategory.PLAYERS, 0.8F, 1.4F);
                if (!user.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
            }
            return TypedActionResult.success(stack, world.isClient());
        }
    }

    // ---------------------------------------------------------------- the paper plane
    /** One sits on it and lets go: it does not climb, but from high up it goes far. */
    public static final class Plane extends Item {
        Plane(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (user.hasVehicle()) {
                return TypedActionResult.pass(stack);
            }
            if (world instanceof ServerWorld sw) {
                PlaneEntity plane = new PlaneEntity(BedEntities.PLANE, sw);
                plane.refreshPositionAndAngles(user.getX(), user.getY() + 0.3, user.getZ(), user.getYaw(), MathHelper.clamp(user.getPitch(), -20.0F, 30.0F));
                plane.launch(user);
                sw.spawnEntity(plane);
                user.startRiding(plane, true);
                world.playSound(null, user.getBlockPos(), BedSounds.PLANE, SoundCategory.PLAYERS, 0.9F, 1.0F);
                if (!user.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
            }
            return TypedActionResult.success(stack, world.isClient());
        }
    }

    // ---------------------------------------------------------------- what is set down and then does something of itself
    /** The clockwork car, the plush bear, the tin soldier. What they have been through is kept with them. */
    public static final class Placed extends Item {
        private final String what;

        Placed(Settings settings, String what) {
            super(settings);
            this.what = what;
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            if (ctx.getSide() != Direction.UP || ctx.getPlayer() == null) {
                return ActionResult.PASS;
            }
            if (!(ctx.getWorld() instanceof ServerWorld world)) {
                return ActionResult.SUCCESS;
            }
            Entity made = switch (this.what) {
                case "car" -> new CarEntity(BedEntities.CAR, world);
                case "bear" -> new BearEntity(BedEntities.BEAR, world);
                default -> new SoldierEntity(BedEntities.SOLDIER, world);
            };
            ItemStack stack = ctx.getStack();
            if (made instanceof SoldierEntity s) {
                if (!SoldierEntity.room(ctx.getPlayer())) {
                    ctx.getPlayer().sendMessage(Text.translatable("message.dreamrift.bed.squad_full", SoldierEntity.most(world)), true);
                    return ActionResult.CONSUME;
                }
                s.of(ctx.getPlayer());
            } else if (made instanceof BearEntity b) {
                b.of(ctx.getPlayer(), stack);
            }
            Vec3d at = ctx.getHitPos();
            made.refreshPositionAndAngles(at.x, at.y, at.z, ctx.getPlayerYaw() + (made instanceof CarEntity ? 0.0F : 180.0F), 0.0F);
            if (made instanceof LivingEntity living) {
                living.setBodyYaw(made.getYaw());
                living.setHeadYaw(made.getYaw());
            }
            if (!world.isSpaceEmpty(made, made.getBoundingBox().contract(0.1))) {
                return ActionResult.FAIL;
            }
            world.spawnEntity(made);
            world.playSound(null, at.x, at.y, at.z, BedSounds.PUT, SoundCategory.PLAYERS, 0.8F, 0.9F);
            if (!ctx.getPlayer().getAbilities().creativeMode) {
                stack.decrement(1);
            }
            return ActionResult.CONSUME;
        }
    }

    // ---------------------------------------------------------------- a door out of a dream
    /** Whoever has watched three nights through finds this stub in their pocket each time they fall asleep. Drawn on a wall it is a door, once. */
    public static final class DoorWax extends Item {
        DoorWax(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            if (ctx.getWorld().isClient()) {
                return ActionResult.SUCCESS;
            }
            if (ctx.getPlayer() instanceof ServerPlayerEntity player && ctx.getSide().getAxis().isHorizontal() && Doors.draw(player, ctx.getBlockPos().offset(ctx.getSide()), ctx.getSide())) {
                ctx.getStack().decrement(1);
                return ActionResult.CONSUME;
            }
            return ActionResult.FAIL;
        }
    }
}
