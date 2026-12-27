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
import net.minecraft.server.world.ServerWorld;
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
import net.minecraft.util.math.Vec3d;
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

        /** Writes on the golden card in somebody's pocket who is at their bed; null: nobody is. */
        public static void visitor(ServerPlayerEntity p, Text name) {
            for (int i = 0; i < p.getInventory().size(); i++) {
                ItemStack s = p.getInventory().getStack(i);
                if (s.isOf(HotelItems.GUEST_CARD)) {
                    if (name == null) {
                        s.removeSubNbt("Visitor");
                    } else {
                        s.getOrCreateNbt().putString("Visitor", Text.Serializer.toJson(name));
                    }
                }
            }
        }

        @Override
        public Text getName(ItemStack stack) {
            return Text.translatable("item.dreamrift.hotel_guest_card." + step(stack));
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> lines, TooltipContext context) {
            Text name = stack.hasNbt() && stack.getNbt().contains("Visitor") ? Text.Serializer.fromJson(stack.getNbt().getString("Visitor")) : null;
            if (name != null) {
                lines.add(Text.translatable("tooltip.dreamrift.hotel_guest_card", name).formatted(Formatting.GRAY));
            }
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
                lines.add(Text.translatable("tooltip.dreamrift.hotel_key", stack.getNbt().getString("Number")).formatted(Formatting.GRAY));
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
                lines.add(Text.translatable("tooltip.dreamrift.hotel_key", n.getString("Number")).formatted(Formatting.GRAY));
            }
        }
    }

    /** One of the two doors with one room behind them. The first that is hung tells the other which it belongs to. */
    public static class PairedDoor extends TallBlockItem {
        public PairedDoor(Block block, Settings settings) {
            super(block, settings);
        }

        /** Both of them, new. */
        public static ItemStack both() {
            ItemStack s = new ItemStack(HotelBlocks.THROUGH_DOOR, 2);
            s.getOrCreateNbt().putUuid("Pair", java.util.UUID.randomUUID());
            return s;
        }

        @Override
        public ActionResult place(net.minecraft.item.ItemPlacementContext ctx) {
            ItemStack s = ctx.getStack();
            if (!ctx.getWorld().isClient() && !(s.hasNbt() && s.getNbt().containsUuid("Pair"))) {
                s.getOrCreateNbt().putUuid("Pair", java.util.UUID.randomUUID());
            }
            return super.place(ctx);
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

        /** Whether this one walks in slippers; or in the livery from head to foot, for whom the boards of the house do not creak. */
        public static boolean quiet(Entity e) {
            return e instanceof LivingEntity l && (l.getEquippedStack(EquipmentSlot.FEET).isOf(HotelItems.SLIPPERS) || com.windykindy49.dreamrift.hotel.waking.Livery.whole(l));
        }

        public static boolean robed(LivingEntity e) {
            return e.getEquippedStack(EquipmentSlot.CHEST).isOf(HotelItems.ROBE);
        }
    }

    /** A sweet off a pillow: it calms, a little and at once. */
    public static class Sweet extends Item {
        private final float soothes;

        public Sweet(Settings settings, float soothes) {
            super(settings);
            this.soothes = soothes;
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (!world.isClient() && user instanceof PlayerEntity p) {
                Tremble.soothe(p, this.soothes);
                if (!Hotel.is(world)) {
                    p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.REGENERATION, 60, 0, true, false, true));
                }
            }
            return super.finishUsing(stack, world, user);
        }
    }

    /** A watering can. Three doors can be watered out of it, or, in the waking world, three beds of whatever grows there. */
    public static class Can extends Item {
        public static final int HOLDS = 3;

        public Can(Settings settings) {
            super(settings);
        }

        public static int water(ItemStack stack) {
            return stack.hasNbt() ? stack.getNbt().getInt("Water") : 0;
        }

        /** Takes one watering out of it. Returns false if there is none left. */
        public static boolean pour(ItemStack stack) {
            int w = water(stack);
            if (w <= 0) {
                return false;
            }
            stack.getOrCreateNbt().putInt("Water", w - 1);
            return true;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            net.minecraft.util.hit.BlockHitResult hit = raycast(world, user, net.minecraft.world.RaycastContext.FluidHandling.ANY);
            if (hit.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK || !world.getFluidState(hit.getBlockPos()).isIn(net.minecraft.registry.tag.FluidTags.WATER) || water(stack) >= HOLDS) {
                return TypedActionResult.pass(stack);
            }
            if (!world.isClient()) {
                stack.getOrCreateNbt().putInt("Water", HOLDS);
                world.playSound(null, user.getBlockPos(), SoundEvents.ITEM_BUCKET_FILL, SoundCategory.PLAYERS, 0.7F, 1.3F);
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        /** What grows there gets on a little: as if it had stood in the rain for a day. */
        @Override
        public ActionResult useOnBlock(net.minecraft.item.ItemUsageContext ctx) {
            World world = ctx.getWorld();
            ItemStack stack = ctx.getStack();
            if (Hotel.is(world) || water(stack) <= 0 || ctx.getPlayer() == null || ctx.getPlayer().getItemCooldownManager().isCoolingDown(this)) {
                return ActionResult.PASS;
            }
            boolean any = false;
            for (BlockPos p : BlockPos.iterate(ctx.getBlockPos().add(-1, 0, -1), ctx.getBlockPos().add(1, 1, 1))) {
                net.minecraft.block.BlockState st = world.getBlockState(p);
                if (st.getBlock() instanceof net.minecraft.block.FarmlandBlock && st.get(net.minecraft.block.FarmlandBlock.MOISTURE) < 7) {
                    any = true;
                    if (!world.isClient()) {
                        world.setBlockState(p, st.with(net.minecraft.block.FarmlandBlock.MOISTURE, 7), net.minecraft.block.Block.NOTIFY_LISTENERS);
                    }
                } else if (st.getBlock() instanceof net.minecraft.block.PlantBlock && st.hasRandomTicks()) {
                    any = true;
                    if (world instanceof ServerWorld w) {
                        for (int i = 0; i < 3; i++) {
                            net.minecraft.block.BlockState now = w.getBlockState(p);
                            if (now.hasRandomTicks()) {
                                now.randomTick(w, p.toImmutable(), w.random);
                            }
                        }
                    }
                }
            }
            if (!any) {
                return ActionResult.PASS;
            }
            if (world instanceof ServerWorld w) {
                pour(stack);
                Vec3d at = ctx.getHitPos();
                w.spawnParticles(net.minecraft.particle.ParticleTypes.SPLASH, at.x, at.y + 0.3, at.z, 30, 0.7, 0.1, 0.7, 0.05);
                w.playSound(null, ctx.getBlockPos(), HotelSounds.WATERS, SoundCategory.PLAYERS, 0.8F, 1.0F);
                ctx.getPlayer().getItemCooldownManager().set(this, 20);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public boolean isItemBarVisible(ItemStack stack) {
            return water(stack) > 0;
        }

        @Override
        public int getItemBarStep(ItemStack stack) {
            return Math.round(13.0F * water(stack) / HOLDS);
        }

        @Override
        public int getItemBarColor(ItemStack stack) {
            return 0x5A9BD8;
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

    // ------------------------------------------------------------------------------------------------ from the floors above the sixtieth number

    /** The key to another's number. Whoever is struck with it is checked in for a while. */
    public static class StrangeKey extends Item {
        public StrangeKey(Settings settings) {
            super(settings);
        }

        public static String number(ItemStack stack) {
            return stack.hasNbt() ? stack.getNbt().getString("Number") : "";
        }

        @Override
        public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            if (attacker instanceof ServerPlayerEntity p && !p.getItemCooldownManager().isCoolingDown(this)) {
                if (number(stack).isEmpty()) {
                    stack.getOrCreateNbt().putString("Number", Integer.toString(1 + p.getRandom().nextInt(13)));
                }
                if (com.windykindy49.dreamrift.hotel.waking.Lodging.lodge(target, number(stack))) {
                    p.getItemCooldownManager().set(this, com.windykindy49.dreamrift.hotel.waking.Lodging.RESTS);
                    stack.damage(1, p, e -> e.sendToolBreakStatus(Hand.MAIN_HAND));
                    Hotel.grant(p, "checked_in");
                }
            }
            return true;
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> lines, TooltipContext context) {
            if (!number(stack).isEmpty()) {
                lines.add(Text.translatable("tooltip.dreamrift.hotel_key", number(stack)).formatted(Formatting.GRAY));
            }
        }
    }

    /** The watch of the master: it is put back, and its owner with it. */
    public static class PocketWatch extends Item {
        private static final String USED = "Used";

        public PocketWatch(Settings settings) {
            super(settings);
        }

        /** Ticks till it can be wound again. */
        public static long rests(ItemStack stack, World world) {
            return !stack.hasNbt() || !stack.getNbt().contains(USED) ? 0L : Math.max(0L, Math.min(com.windykindy49.dreamrift.hotel.waking.PutBack.RESTS, stack.getNbt().getLong(USED) + com.windykindy49.dreamrift.hotel.waking.PutBack.RESTS - world.getTime()));
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (user instanceof ServerPlayerEntity p) {
                if (rests(stack, world) > 0L || !com.windykindy49.dreamrift.hotel.waking.PutBack.use(p)) {
                    p.playSound(HotelSounds.CLOCK_TICKS, SoundCategory.PLAYERS, 0.8F, 0.7F);
                    return TypedActionResult.fail(stack);
                }
                stack.getOrCreateNbt().putLong(USED, world.getTime());
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        @Override
        public boolean isItemBarVisible(ItemStack stack) {
            World world = CLOCK == null ? null : CLOCK.get();
            return world != null && rests(stack, world) > 0L;
        }

        @Override
        public int getItemBarStep(ItemStack stack) {
            World world = CLOCK == null ? null : CLOCK.get();
            return world == null ? 13 : Math.round(13.0F - 13.0F * rests(stack, world) / com.windykindy49.dreamrift.hotel.waking.PutBack.RESTS);
        }

        @Override
        public int getItemBarColor(ItemStack stack) {
            return 0xD9A441;
        }

        /** The world whose time a bar is drawn by; the eyes set it. */
        public static java.util.function.Supplier<World> CLOCK;

        @Override
        public boolean allowNbtUpdateAnimation(PlayerEntity player, Hand hand, ItemStack oldStack, ItemStack newStack) {
            return false;
        }
    }

    /** A luggage cart, folded up. */
    public static class LuggageCart extends Item {
        public LuggageCart(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            World world = ctx.getWorld();
            BlockPos at = ctx.getBlockPos().offset(ctx.getSide());
            if (Hotel.is(world) || !world.isSpaceEmpty(HotelEntities.LUGGAGE_CART.createSimpleBoundingBox(at.getX() + 0.5, at.getY(), at.getZ() + 0.5))) {
                return ActionResult.FAIL;
            }
            if (world instanceof ServerWorld w) {
                com.windykindy49.dreamrift.hotel.entity.LuggageCartEntity c = com.windykindy49.dreamrift.hotel.entity.LuggageCartEntity.still(w, Vec3d.ofBottomCenter(at), ctx.getPlayerYaw());
                if (c != null && ctx.getStack().hasCustomName()) {
                    c.setCustomName(ctx.getStack().getName());
                }
                world.playSound(null, at, HotelSounds.CART_ROLLS, SoundCategory.BLOCKS, 0.8F, 1.0F);
                world.emitGameEvent(ctx.getPlayer(), net.minecraft.world.event.GameEvent.ENTITY_PLACE, at);
                ctx.getStack().decrement(1);
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** A walking cane somebody has left in the stand of the ballroom. */
    public static class Cane extends Item {
        private final com.google.common.collect.Multimap<net.minecraft.entity.attribute.EntityAttribute, net.minecraft.entity.attribute.EntityAttributeModifier> held;

        public Cane(Settings settings) {
            super(settings);
            this.held = com.google.common.collect.ImmutableMultimap.of(
                net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE, new net.minecraft.entity.attribute.EntityAttributeModifier(ATTACK_DAMAGE_MODIFIER_ID, "Weapon modifier", 5.0, net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADDITION),
                net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_SPEED, new net.minecraft.entity.attribute.EntityAttributeModifier(ATTACK_SPEED_MODIFIER_ID, "Weapon modifier", -2.2, net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADDITION));
        }

        @Override
        public com.google.common.collect.Multimap<net.minecraft.entity.attribute.EntityAttribute, net.minecraft.entity.attribute.EntityAttributeModifier> getAttributeModifiers(EquipmentSlot slot) {
            return slot == EquipmentSlot.MAINHAND ? this.held : super.getAttributeModifiers(slot);
        }

        @Override
        public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            stack.damage(1, attacker, e -> e.sendEquipmentBreakStatus(EquipmentSlot.MAINHAND));
            return true;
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
