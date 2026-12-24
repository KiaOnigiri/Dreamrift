package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.hotel.entity.HotelSignEntity;
import com.windykindy49.dreamrift.hotel.waking.Locks;
import java.util.List;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.CandleBlock;
import net.minecraft.block.CandleCakeBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.TntBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.TallBlockItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** What the things of the hotel do. */
public final class Things {
    private Things() {
    }

    /** The visiting card. Put under the pillow of a bed by a headboard, it checks the sleeper in. */
    public static class Card extends Item {
        public Card(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            BlockState st = ctx.getWorld().getBlockState(ctx.getBlockPos());
            if (!(st.getBlock() instanceof BedBlock) || Hotel.is(ctx.getWorld())) {
                return ActionResult.PASS;
            }
            if (ctx.getPlayer() instanceof ServerPlayerEntity p) {
                BlockPos head = st.get(BedBlock.PART) == BedPart.HEAD ? ctx.getBlockPos() : ctx.getBlockPos().offset(st.get(BedBlock.FACING));
                return Hotel.underPillow(p, head, ctx.getStack()) ? ActionResult.SUCCESS : ActionResult.CONSUME;
            }
            return ActionResult.SUCCESS;
        }
    }

    /** The guest card: shown in any dream, it calls a bellhop with something out of the cloakroom. */
    public static class GuestCard extends Item {
        public GuestCard(Settings settings) {
            super(settings);
        }

        public static int step(ItemStack stack) {
            return stack.hasNbt() ? Math.max(1, Math.min(5, stack.getNbt().getInt("Step"))) : 1;
        }

        public static ItemStack of(int step) {
            ItemStack s = new ItemStack(HotelItems.GUEST_CARD);
            s.getOrCreateNbt().putInt("Step", step);
            return s;
        }

        @Override
        public Text getName(ItemStack stack) {
            return Text.translatable("item.dreamrift.hotel_guest_card." + step(stack));
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (user instanceof ServerPlayerEntity p) {
                return GuestCards.show(p) ? TypedActionResult.success(stack) : TypedActionResult.pass(stack);
            }
            return TypedActionResult.success(stack);
        }
    }

    /** "House rules": a line of it appears when its rule has been met. */
    public static class Booklet extends Item {
        public Booklet(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            if (user instanceof ServerPlayerEntity p) {
                HotelNet.openRules(p);
            }
            return TypedActionResult.success(user.getStackInHand(hand), world.isClient());
        }
    }

    /** The key of a room: it fits the door with its number. */
    public static class Key extends Item {
        public Key(Settings settings) {
            super(settings);
        }

        public static ItemStack of(String number) {
            ItemStack s = new ItemStack(HotelItems.KEY);
            s.getOrCreateNbt().putString("Number", number);
            return s;
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> lines, TooltipContext context) {
            if (stack.hasNbt() && !stack.getNbt().getString("Number").isEmpty()) {
                lines.add(Text.translatable("tooltip.dreamrift.hotel_key", stack.getNbt().getString("Number")).formatted(Formatting.GOLD));
            }
        }
    }

    /** A drawing of a set of the hotel's things: it lies by the workbench and is not used up. */
    public static class Plan extends Item {
        public Plan(Settings settings) {
            super(settings);
        }

        @Override
        public boolean hasRecipeRemainder() {
            return true;
        }

        @Override
        public ItemStack getRecipeRemainder(ItemStack stack) {
            return Found.clean(stack.copyWithCount(1));
        }
    }

    /** A door that keeps its number in the pocket. */
    public static class NumberedDoor extends TallBlockItem {
        public NumberedDoor(Block block, Settings settings) {
            super(block, settings);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> lines, TooltipContext context) {
            NbtCompound n = getBlockEntityNbt(stack);
            if (n != null && !n.getString("Number").isEmpty()) {
                lines.add(Text.translatable("tooltip.dreamrift.hotel_key", n.getString("Number")).formatted(Formatting.GOLD));
            }
        }
    }

    /** Hung on a door: "Do not disturb" on one side, "Please make up the room" on the other. Used in the air, it is turned over. */
    public static class Sign extends Item {
        public Sign(Settings settings) {
            super(settings);
        }

        public static boolean tidy(ItemStack stack) {
            return stack.hasNbt() && stack.getNbt().getBoolean("Tidy");
        }

        @Override
        public Text getName(ItemStack stack) {
            return Text.translatable(tidy(stack) ? "item.dreamrift.hotel_sign.tidy" : "item.dreamrift.hotel_sign.quiet");
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient()) {
                if (tidy(stack)) {
                    stack.removeSubNbt("Tidy");
                } else {
                    stack.getOrCreateNbt().putBoolean("Tidy", true);
                }
                world.playSound(null, user.getBlockPos(), HotelSounds.SIGN, SoundCategory.PLAYERS, 0.5F, 1.2F);
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            BlockState st = ctx.getWorld().getBlockState(ctx.getBlockPos());
            if (!(st.getBlock() instanceof DoorBlock)) {
                return ActionResult.PASS;
            }
            if (!ctx.getWorld().isClient()) {
                BlockPos low = st.get(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? ctx.getBlockPos() : ctx.getBlockPos().down();
                if (HotelSignEntity.hang(ctx.getWorld(), low, ctx.getSide(), tidy(ctx.getStack()), ctx.getPlayer()) == null) {
                    return ActionResult.FAIL;
                }
                if (ctx.getPlayer() == null || !ctx.getPlayer().isCreative()) {
                    ctx.getStack().decrement(1);
                }
            }
            return ActionResult.success(ctx.getWorld().isClient());
        }
    }

    /** The robe and the slippers. They protect from nothing; steps in the slippers are not heard, and in the robe one does not grow hungry in a dream. */
    public static class Worn extends ArmorItem {
        private static final ArmorMaterial TERRY = new ArmorMaterial() {
            @Override
            public int getDurability(ArmorItem.Type type) {
                return 0;
            }

            @Override
            public int getProtection(ArmorItem.Type type) {
                return 0;
            }

            @Override
            public int getEnchantability() {
                return 9;
            }

            @Override
            public SoundEvent getEquipSound() {
                return SoundEvents.ITEM_ARMOR_EQUIP_LEATHER;
            }

            @Override
            public Ingredient getRepairIngredient() {
                return Ingredient.fromTag(ItemTags.WOOL);
            }

            @Override
            public String getName() {
                return "dreamrift_hotel";
            }

            @Override
            public float getToughness() {
                return 0.0F;
            }

            @Override
            public float getKnockbackResistance() {
                return 0.0F;
            }
        };

        public Worn(ArmorItem.Type type, Settings settings) {
            super(TERRY, type, settings);
        }

        /** Whether this one walks in slippers. */
        public static boolean quiet(Entity e) {
            return e instanceof LivingEntity l && l.getEquippedStack(EquipmentSlot.FEET).isOf(HotelItems.SLIPPERS);
        }

        public static boolean robed(LivingEntity e) {
            return e.getEquippedStack(EquipmentSlot.CHEST).isOf(HotelItems.ROBE);
        }
    }

    /** Tea and cocoa: something warm to hold on to. */
    public static class Drink extends Item {
        private final float soothes;
        private final boolean warms;

        public Drink(Settings settings, float soothes, boolean warms) {
            super(settings);
            this.soothes = soothes;
            this.warms = warms;
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.DRINK;
        }

        @Override
        public SoundEvent getEatSound() {
            return SoundEvents.ENTITY_GENERIC_DRINK;
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            ItemStack left = super.finishUsing(stack, world, user);
            if (user instanceof ServerPlayerEntity p) {
                Tremble.soothe(p, this.soothes);
                p.removeStatusEffect(StatusEffects.DARKNESS);
                p.removeStatusEffect(StatusEffects.NAUSEA);
                if (this.warms) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 0));
                }
            }
            return left;
        }
    }

    /** A supper under a silver cover, brought to the room. After it nothing trembles. */
    public static class Supper extends Drink {
        public Supper(Settings settings) {
            super(settings, 100.0F, true);
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.EAT;
        }

        @Override
        public SoundEvent getEatSound() {
            return SoundEvents.ENTITY_GENERIC_EAT;
        }
    }

    // ------------------------------------------------------------------------------------------------ the three things of the room that is not there

    /** An umbrella out of the room that is not there. Held, it lets one down gently; but nobody runs with an open umbrella. */
    public static class Umbrella extends Item {
        public Umbrella(Settings settings) {
            super(settings);
        }

        public static boolean open(Entity e) {
            return e instanceof LivingEntity l && (l.getMainHandStack().isOf(HotelItems.UMBRELLA) || l.getOffHandStack().isOf(HotelItems.UMBRELLA));
        }

        @Override
        public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
            if (entity instanceof LivingEntity l && open(l)) {
                if (l.isSprinting()) {
                    l.setSprinting(false);
                }
                if (!world.isClient() && l.age % 4 == 0 && !l.isOnGround() && !l.isSneaking() && l.getVelocity().y < -0.2) {
                    l.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 12, 0, true, false, false));
                }
            }
        }
    }

    /** The lighter some guest left behind: it never runs dry. But whoever carries it is seen from twice as far. */
    public static class Lighter extends Item {
        public Lighter(Settings settings) {
            super(settings);
        }

        public static boolean carried(LivingEntity e) {
            if (e instanceof PlayerEntity p) {
                for (int i = 0; i < p.getInventory().size(); i++) {
                    if (p.getInventory().getStack(i).isOf(HotelItems.LIGHTER)) {
                        return true;
                    }
                }
                return false;
            }
            return e.getMainHandStack().isOf(HotelItems.LIGHTER) || e.getOffHandStack().isOf(HotelItems.LIGHTER);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            World world = ctx.getWorld();
            BlockPos pos = ctx.getBlockPos();
            BlockState st = world.getBlockState(pos);
            PlayerEntity player = ctx.getPlayer();
            if (Hotel.is(world) && (player == null || !player.isCreative())) {
                return ActionResult.PASS;
            }
            if (st.getBlock() instanceof TntBlock) {
                if (!world.isClient()) {
                    TntBlock.primeTnt(world, pos);
                    world.removeBlock(pos, false);
                }
            } else if (CampfireBlock.canBeLit(st) || CandleBlock.canBeLit(st) || CandleCakeBlock.canBeLit(st)) {
                world.setBlockState(pos, st.with(Properties.LIT, true), Block.NOTIFY_ALL);
            } else {
                BlockPos at = pos.offset(ctx.getSide());
                if (!net.minecraft.block.AbstractFireBlock.canPlaceAt(world, at, ctx.getHorizontalPlayerFacing())) {
                    return ActionResult.PASS;
                }
                world.setBlockState(at, net.minecraft.block.AbstractFireBlock.getState(world, at), Block.NOTIFY_ALL | Block.REDRAW_ON_MAIN_THREAD);
            }
            world.playSound(player, pos, HotelSounds.LIGHTER, SoundCategory.BLOCKS, 1.0F, 0.95F + world.random.nextFloat() * 0.1F);
            return ActionResult.success(world.isClient());
        }
    }

    /** A hairpin: it opens a lock that is not one's own, a door of iron, a chest with a lock on it. But it is heard, and sleepers wake. */
    public static class Hairpin extends Item {
        public Hairpin(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            World world = ctx.getWorld();
            BlockPos pos = ctx.getBlockPos();
            BlockState st = world.getBlockState(pos);
            PlayerEntity player = ctx.getPlayer();
            if (player == null) {
                return ActionResult.PASS;
            }
            boolean iron = st.getBlock() instanceof DoorBlock d && !d.getBlockSetType().canOpenByHand() || st.getBlock() instanceof TrapdoorBlock && st.isOf(net.minecraft.block.Blocks.IRON_TRAPDOOR);
            boolean chest = world.getBlockEntity(pos) instanceof net.minecraft.block.entity.LockableContainerBlockEntity c && Locks.locked(c);
            if (!iron && !chest) {
                return ActionResult.PASS;
            }
            if (world instanceof net.minecraft.server.world.ServerWorld w) {
                if (st.getBlock() instanceof DoorBlock d) {
                    d.setOpen(player, w, st, pos, !st.get(DoorBlock.OPEN));
                } else if (iron) {
                    w.setBlockState(pos, st.cycle(TrapdoorBlock.OPEN), Block.NOTIFY_ALL);
                } else {
                    Locks.unlock((net.minecraft.block.entity.LockableContainerBlockEntity)world.getBlockEntity(pos));
                }
                loud(w, pos);
                player.getItemCooldownManager().set(this, 30);
            }
            return ActionResult.success(world.isClient());
        }

        /** How far off it wakes sleepers, in blocks. */
        public static double HEARD = 16.0;

        /** The price of it: everybody asleep within sixteen blocks wakes, and whatever listens hears. */
        public static void loud(net.minecraft.server.world.ServerWorld world, BlockPos pos) {
            world.playSound(null, pos, HotelSounds.HAIRPIN, SoundCategory.PLAYERS, 1.6F, 1.0F);
            for (Entity e : world.getOtherEntities(null, new Box(pos).expand(HEARD), e -> e.squaredDistanceTo(pos.toCenterPos()) <= HEARD * HEARD && com.windykindy49.dreamrift.core.Slumber.sleeps(e))) {
                com.windykindy49.dreamrift.core.Slumber.rouse(e);
            }
            world.emitGameEvent(null, net.minecraft.world.event.GameEvent.BLOCK_OPEN, pos);
        }
    }

    static boolean dreaming(PlayerEntity p) {
        return p instanceof ServerPlayerEntity s && SleepManager.isDreaming(s);
    }
}
