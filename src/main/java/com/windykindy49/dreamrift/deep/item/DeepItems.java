package com.windykindy49.dreamrift.deep.item;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Domes;
import com.windykindy49.dreamrift.deep.Memory;
import com.windykindy49.dreamrift.deep.Photos;
import com.windykindy49.dreamrift.deep.entity.LettersEntity;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.recipe.Ingredient;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.stat.Stats;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ClickType;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/** The things of the deep that do something. */
public final class DeepItems {
    /** What a screen is opened for on the game of whoever used a thing. */
    public static final int OPEN_PHOTO = 0, OPEN_ALBUM = 1, OPEN_LETTER = 2, OPEN_TAG = 3, OPEN_ADDRESSED = 4;

    private DeepItems() {
    }

    /** The camera. Held up, one looks through it; let go of, it takes what one sees. */
    public static class Camera extends Item {
        /** For so long it must have been at one's eye. */
        public static final int LEAST = 5;

        public Camera(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            user.setCurrentHand(hand);
            return TypedActionResult.consume(user.getStackInHand(hand));
        }

        @Override
        public int getMaxUseTime(ItemStack stack) {
            return 72000;
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.SPYGLASS;
        }

        @Override
        public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int left) {
            if (user instanceof ServerPlayerEntity player && this.getMaxUseTime(stack) - left >= LEAST) {
                Photos.shoot(player);
            }
        }
    }

    /** What there is to say of a photograph: who took it and where, who is on it, and what it keeps. */
    static void about(ItemStack stack, List<Text> tooltip) {
        NbtCompound n = stack.getNbt();
        if (n == null || !n.contains("Photo")) {
            return;
        }
        tooltip.add(Text.translatable("item.dreamrift.deep_photo.by", n.getString("By"), n.getInt("Day")).formatted(Formatting.GRAY));
        if (n.contains("Where")) {
            tooltip.add(Text.translatable("item.dreamrift.deep_photo.where." + n.getString("Where")).formatted(Formatting.GRAY));
        }
        NbtList on = n.getList("On", NbtElement.STRING_TYPE);
        if (!on.isEmpty()) {
            MutableText who = Text.empty();
            for (int i = 0; i < on.size(); i++) {
                String s = on.getString(i);
                who.append(i > 0 ? ", " : "").append(s.startsWith("=") ? Text.literal(s.substring(1)) : Text.translatable(s));
            }
            tooltip.add(Text.translatable("item.dreamrift.deep_photo.on", who).formatted(Formatting.GRAY));
        }
        Text keeps = keeps(n.getInt("Holds"));
        if (keeps != null) {
            tooltip.add(Text.translatable("item.dreamrift.deep_photo.keeps", keeps).formatted(Formatting.GRAY));
        }
        if (n.getInt("Faded") > 0) {
            int percent = Math.min(100, Math.round(n.getInt("Faded") * 100.0F / Diver.PHOTO_HOLDS));
            tooltip.add(Text.translatable(percent >= 100 ? "item.dreamrift.deep_photo.white" : "item.dreamrift.deep_photo.faded", percent).formatted(Formatting.GRAY));
        }
    }

    /** The words for what a photograph keeps; null for nothing. */
    public static Text keeps(int holds) {
        MutableText keeps = Text.empty();
        int said = 0;
        for (int i = 0; i < 6; i++) {
            if ((holds >> i & 1) != 0 && 1 << i != Memory.SELF) {
                keeps.append(said++ > 0 ? ", " : "").append(Text.translatable("memory.dreamrift.deep." + i));
            }
        }
        return said == 0 ? null : keeps;
    }

    /** A photograph. Looked at in the open water, it brings some memory back, and fades for it. */
    public static class Photo extends Item {
        public Photo(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (user instanceof ServerPlayerEntity player && com.windykindy49.dreamrift.deep.vigil.Vigil.photo(player, stack)) {
                // it was held out to somebody who would not sleep
                user.getItemCooldownManager().set(this, 20);
                return TypedActionResult.success(stack, world.isClient());
            }
            if (user instanceof ServerPlayerEntity player) {
                DeepNet.open(player, OPEN_PHOTO, hand);
                Photos.gaze(player, stack);
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            about(stack, tooltip);
        }
    }

    /** An album: photographs are laid in and taken out in the pockets, as with a bundle; opened, it shows them two to a spread. */
    public static class Album extends Item {
        public static final int HOLDS = 32;

        public Album(Settings settings) {
            super(settings);
        }

        public static List<ItemStack> photos(ItemStack album) {
            List<ItemStack> all = new ArrayList<>();
            if (album.hasNbt()) {
                for (NbtElement e : album.getNbt().getList("Photos", NbtElement.COMPOUND_TYPE)) {
                    ItemStack photo = new ItemStack(DeepThings.PHOTO);
                    photo.setNbt((NbtCompound)e.copy());
                    all.add(photo);
                }
            }
            return all;
        }

        public static boolean add(ItemStack album, ItemStack photo, PlayerEntity player) {
            NbtCompound n = album.getOrCreateNbt();
            NbtList all = n.getList("Photos", NbtElement.COMPOUND_TYPE);
            if (!photo.isOf(DeepThings.PHOTO) || !photo.hasNbt() || all.size() >= HOLDS) {
                return false;
            }
            all.add(photo.getNbt().copy());
            n.put("Photos", all);
            Photos.keep(player.getServer(), photo);
            photo.decrement(1);
            player.playSound(DeepSounds.TRAY, 0.6F, 1.2F);
            return true;
        }

        public static ItemStack take(ItemStack album, int index) {
            NbtList all = album.hasNbt() ? album.getNbt().getList("Photos", NbtElement.COMPOUND_TYPE) : new NbtList();
            if (index < 0 || index >= all.size()) {
                return ItemStack.EMPTY;
            }
            ItemStack photo = new ItemStack(DeepThings.PHOTO);
            photo.setNbt((NbtCompound)all.remove(index));
            album.getNbt().put("Photos", all);
            return photo;
        }

        /** From the album in one's hand into one's pockets. */
        public static void takeOut(ServerPlayerEntity player, Hand hand, int index) {
            ItemStack album = player.getStackInHand(hand);
            if (album.isOf(DeepThings.ALBUM)) {
                ItemStack photo = take(album, index);
                if (!photo.isEmpty()) {
                    player.getInventory().offerOrDrop(photo);
                    player.playSound(DeepSounds.TRAY, SoundCategory.PLAYERS, 0.6F, 1.0F);
                }
            }
        }

        @Override
        public boolean onStackClicked(ItemStack stack, Slot slot, ClickType click, PlayerEntity player) {
            return click == ClickType.RIGHT && slot.getStack().isOf(DeepThings.PHOTO) && slot.canTakeItems(player) && add(stack, slot.getStack(), player);
        }

        @Override
        public boolean onClicked(ItemStack stack, ItemStack other, Slot slot, ClickType click, PlayerEntity player, StackReference cursor) {
            if (click != ClickType.RIGHT || !slot.canTakePartial(player)) {
                return false;
            }
            if (other.isOf(DeepThings.PHOTO)) {
                return add(stack, other, player);
            }
            if (other.isEmpty()) {
                ItemStack photo = take(stack, photos(stack).size() - 1);
                if (!photo.isEmpty()) {
                    cursor.set(photo);
                    player.playSound(DeepSounds.TRAY, 0.6F, 1.0F);
                    return true;
                }
            }
            return false;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (user instanceof ServerPlayerEntity player) {
                // with a photograph in the other hand it is laid in
                ItemStack other = player.getStackInHand(hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND);
                if (!add(stack, other, player)) {
                    DeepNet.open(player, OPEN_ALBUM, hand);
                }
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            tooltip.add(Text.translatable("item.dreamrift.deep_album.count", stack.hasNbt() ? stack.getNbt().getList("Photos", NbtElement.COMPOUND_TYPE).size() : 0, HOLDS).formatted(Formatting.GRAY));
        }
    }

    /** A pearl of memory: crushed in the hand under water, it brings a quarter of it back. */
    public static class Pearl extends Item {
        public Pearl(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!Deep.is(world)) {
                return TypedActionResult.pass(stack);
            }
            if (user instanceof ServerPlayerEntity player) {
                Diver diver = Diver.of(player);
                if (diver.memory >= diver.most()) {
                    return TypedActionResult.fail(stack);
                }
                Memory.give(player, Memory.PEARL_GIVES);
                player.getServerWorld().spawnParticles(DeepThings.MOTE, player.getX(), player.getEyeY() - 0.2, player.getZ(), 14, 0.4, 0.4, 0.4, 0.01);
                player.getItemCooldownManager().set(this, 20);
                if (!player.isCreative()) {
                    stack.decrement(1);
                }
                Diver.log(player, "deep_memory");
            }
            return TypedActionResult.success(stack, world.isClient());
        }
    }

    private static ActionResult told(ServerPlayerEntity player, String no, ItemStack stack) {
        if (no != null) {
            player.sendMessage(Text.translatable(no), true);
            return ActionResult.FAIL;
        }
        if (!player.isCreative()) {
            stack.decrement(1);
        }
        return ActionResult.SUCCESS;
    }

    /** A folded dome: set on the bottom, it opens. */
    public static class DomeItem extends Item {
        public DomeItem(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            if (!(ctx.getPlayer() instanceof ServerPlayerEntity player)) {
                return ActionResult.SUCCESS;
            }
            if (ctx.getSide() != Direction.UP) {
                return told(player, "message.dreamrift.deep.dome.where", ctx.getStack());
            }
            BlockPos on = ctx.getBlockPos();
            // what grows on the ground is not the ground
            while (!ctx.getWorld().getBlockState(on).isSideSolidFullSquare(ctx.getWorld(), on, Direction.UP) && on.getY() > ctx.getBlockPos().getY() - 3) {
                on = on.down();
            }
            return told(player, Domes.raise(player, on.up()), ctx.getStack());
        }
    }

    /** A folded passage: set against the glass of a dome, it runs to the next one in front of one. */
    public static class PassageItem extends Item {
        public PassageItem(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            return ctx.getPlayer() instanceof ServerPlayerEntity player ? told(player, Domes.lead(player, ctx.getBlockPos()), ctx.getStack()) : ActionResult.SUCCESS;
        }
    }

    /** A net on a long handle, for letters. */
    public static class Net extends Item {
        public static double REACH = 4.0;

        public Net(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (user instanceof ServerPlayerEntity player) {
                Vec3d at = player.getEyePos().add(player.getRotationVec(1.0F).multiply(REACH * 0.6));
                boolean caught = false;
                for (LettersEntity school : world.getEntitiesByClass(LettersEntity.class, new Box(at, at).expand(REACH * 0.7), e -> e.isAlive())) {
                    caught |= school.net(player);
                }
                for (ItemEntity item : world.getEntitiesByClass(ItemEntity.class, new Box(at, at).expand(1.6), e -> e.isAlive() && !e.cannotPickup())) {
                    item.onPlayerCollision(player);
                    caught = true;
                }
                player.getServerWorld().spawnParticles(ParticleTypes.BUBBLE, at.x, at.y, at.z, 8, 0.5, 0.5, 0.5, 0.02);
                world.playSound(null, player.getBlockPos(), caught ? DeepSounds.NET_CATCH : DeepSounds.NET_SWING, SoundCategory.PLAYERS, 0.8F, 0.95F + world.getRandom().nextFloat() * 0.1F);
                player.getItemCooldownManager().set(this, 16);
                if (caught) {
                    stack.damage(1, player, p -> p.sendToolBreakStatus(hand));
                }
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        @Override
        public boolean canRepair(ItemStack stack, ItemStack with) {
            return with.isOf(DeepThings.BRASS);
        }
    }

    /** A tag of brass for a name. */
    public static class Tag extends Item {
        public static final int LONG = 24;

        public Tag(Settings settings) {
            super(settings);
        }

        public static String name(ItemStack stack) {
            return stack.hasNbt() ? stack.getNbt().getString("Name") : "";
        }

        /** Scratches a name into the tag in this hand, or into one of the tags. */
        public static void write(ServerPlayerEntity player, Hand hand, String name) {
            ItemStack stack = player.getStackInHand(hand);
            String clean = net.minecraft.SharedConstants.stripInvalidChars(name).strip();
            if (!stack.isOf(DeepThings.TAG) || clean.isEmpty() || clean.length() > LONG || clean.equals(name(stack))) {
                return;
            }
            ItemStack one = stack.split(1);
            one.getOrCreateNbt().putString("Name", clean);
            if (stack.isEmpty()) {
                player.setStackInHand(hand, one);
            } else {
                player.getInventory().offerOrDrop(one);
            }
            player.getWorld().playSound(null, player.getBlockPos(), DeepSounds.SCRATCH, SoundCategory.PLAYERS, 0.8F, 1.0F);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            if (user instanceof ServerPlayerEntity player) {
                DeepNet.open(player, OPEN_TAG, hand);
            }
            return TypedActionResult.success(user.getStackInHand(hand), world.isClient());
        }

        @Override
        public Text getName(ItemStack stack) {
            String name = name(stack);
            return name.isEmpty() ? super.getName(stack) : Text.translatable("item.dreamrift.deep_tag.of", name);
        }

        @Override
        public boolean hasGlint(ItemStack stack) {
            return !name(stack).isEmpty();
        }
    }

    private static final ArmorMaterial COPPER = new ArmorMaterial() {
        @Override
        public int getDurability(ArmorItem.Type type) {
            return 0;
        }

        @Override
        public int getProtection(ArmorItem.Type type) {
            return switch (type) {
                case HELMET -> 2;
                case CHESTPLATE -> 5;
                case LEGGINGS -> 4;
                default -> 2;
            };
        }

        @Override
        public int getEnchantability() {
            return 9;
        }

        @Override
        public SoundEvent getEquipSound() {
            return DeepSounds.SUIT;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.EMPTY;
        }

        @Override
        public String getName() {
            return "dreamrift_deep_suit";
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

    /**
     * The diving suit. The helmet breathes and sees in water, the jacket works in it as on land, trousers and boots let one walk on the bottom; the water of
     * the deep takes an eighth less for each piece.
     */
    public static class Suit extends ArmorItem {
        public Suit(ArmorItem.Type type, Settings settings) {
            super(COPPER, type, settings);
        }

        /** Worn in one layer of sleep, it is worn in the next: a piece that has passed from waking into a dream or back lies in the pockets, and is put on again from there. */
        private void keepOn(ItemStack stack, ServerPlayerEntity player) {
            String here = player.getWorld().getRegistryKey().getValue().toString(), on = stack.hasNbt() ? stack.getNbt().getString("On") : "";
            if (player.getEquippedStack(this.getSlotType()) == stack) {
                if (!here.equals(on)) {
                    stack.getOrCreateNbt().putString("On", here);
                }
            } else if (!on.isEmpty()) {
                if (!on.equals(here) && player.getEquippedStack(this.getSlotType()).isEmpty() && player.getInventory().main.contains(stack)) {
                    ItemStack piece = stack.copy();
                    stack.setCount(0);
                    piece.getNbt().putString("On", here);
                    player.equipStack(this.getSlotType(), piece);
                } else {
                    stack.removeSubNbt("On");
                }
            }
        }

        /** How many pieces of a suit are on this one. */
        public static int worn(LivingEntity who) {
            int n = 0;
            for (ItemStack piece : who.getArmorItems()) {
                n += piece.getItem() instanceof Suit ? 1 : 0;
            }
            return n;
        }

        public static boolean has(LivingEntity who, ArmorItem.Type type) {
            return who.getEquippedStack(type.getEquipmentSlot()).getItem() instanceof Suit;
        }

        @Override
        public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
            // boots of lead: one sinks, and stands on the bottom, unless one swims up or lies in the water swimming
            if (this.getType() == ArmorItem.Type.BOOTS && entity instanceof PlayerEntity player && player.getEquippedStack(this.getSlotType()) == stack && player.isTouchingWater() && !player.isSwimming()
                && !player.isOnGround() && !player.getAbilities().flying && player.getVelocity().y < 0.02 && player.getVelocity().y > -0.28) {
                player.addVelocity(0.0, -0.022, 0.0);
            }
            if (entity instanceof ServerPlayerEntity player) {
                // lead on the bottom is heard
                if (this.getType() == ArmorItem.Type.BOOTS && player.getEquippedStack(this.getSlotType()) == stack && player.isTouchingWater() && player.isOnGround() && player.age % 11 == 0 && !player.isSneaking()
                    && Math.hypot(player.getX() - player.prevX, player.getZ() - player.prevZ) > 0.04) {
                    world.playSound(null, player.getBlockPos(), DeepSounds.DIVER_STEP, SoundCategory.PLAYERS, 0.35F, 0.9F + world.getRandom().nextFloat() * 0.2F);
                }
                this.keepOn(stack, player);
                if (player.age % 40 == 0 && worn(player) == 4) {
                    DeepDeeds.give(player, "suit");
                }
            }
        }
    }

    /**
     * A shell in which the whale's song has stayed. Once a day it can be blown: weariness leaves all around, and wounds close. It is the server that raises it and sounds it
     * (the client's hand follows): only there it is known whether the shell has been blown today.
     */
    public static class Shell extends Item {
        public static double REACHES = 12.0;
        public static int HEALS = 8;

        public Shell(Settings settings) {
            super(settings);
        }

        @Override
        public int getMaxUseTime(ItemStack stack) {
            return 40;
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.TOOT_HORN;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!(user instanceof ServerPlayerEntity player) || player.isUsingItem()) {
                return TypedActionResult.consume(stack);
            }
            if (!player.isCreative() && Diver.of(player).shellDay == day(player)) {
                player.getItemCooldownManager().set(this, 20);
                player.sendMessage(Text.translatable("message.dreamrift.deep.shell.silent"), true);
                return TypedActionResult.fail(stack);
            }
            player.setCurrentHand(hand);
            world.playSoundFromEntity(null, player, DeepSounds.SHELL, SoundCategory.PLAYERS, 2.0F, 1.0F);
            return TypedActionResult.consume(stack);
        }

        private static long day(ServerPlayerEntity player) {
            return player.getServer().getOverworld().getTimeOfDay() / 24000L;
        }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (user instanceof ServerPlayerEntity player) {
                Diver diver = Diver.of(player);
                if (player.isCreative() || diver.shellDay != day(player)) {
                    diver.shellDay = day(player);
                    diver.save();
                    player.getItemCooldownManager().set(this, 40);
                    sound(player);
                }
            }
            return stack;
        }

        /** What the song does to all who hear it. */
        public static void sound(ServerPlayerEntity player) {
            ServerWorld world = player.getServerWorld();
            DeepDeeds.give(player, "song");
            for (PlayerEntity near : world.getEntitiesByClass(PlayerEntity.class, player.getBoundingBox().expand(REACHES), p -> p.isAlive())) {
                near.heal(HEALS);
                near.removeStatusEffect(ModEffects.WEARINESS);
                near.removeStatusEffect(StatusEffects.SLOWNESS);
                near.removeStatusEffect(StatusEffects.WEAKNESS);
                near.removeStatusEffect(StatusEffects.MINING_FATIGUE);
                near.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 0, true, true, true));
                near.resetStat(Stats.CUSTOM.getOrCreateStat(Stats.TIME_SINCE_REST));
                if (near instanceof ServerPlayerEntity sp && Deep.is(world)) {
                    Memory.give(sp, Memory.SONG_GIVES);
                }
            }
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI / 12.0;
                world.spawnParticles(DeepThings.SONG, player.getX() + Math.cos(a) * 1.5, player.getY() + 1.0, player.getZ() + Math.sin(a) * 1.5, 0, Math.cos(a), 0.1, Math.sin(a), 0.22);
            }
        }
    }

    /** An umbrella somebody lost. Open in the hand of one who falls, it bears them. */
    public static class Umbrella extends Item {
        public static final double FALLS_AT = -0.16;

        public Umbrella(Settings settings) {
            super(settings);
        }

        /** Whether it is open just now: over one who falls, or in the rain. */
        public static boolean open(LivingEntity who) {
            return who != null && (!who.isOnGround() && who.getVelocity().y < -0.05 && !who.isTouchingWater() && !who.isFallFlying() || who.getWorld().hasRain(BlockPos.ofFloored(who.getX(), who.getY() + who.getHeight() + 1.0, who.getZ())));
        }

        @Override
        public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
            if (!(entity instanceof PlayerEntity player) || player.getMainHandStack() != stack && player.getOffHandStack() != stack || player.isSneaking() || player.getAbilities().flying || player.isOnGround() || player.isTouchingWater()
                || player.isFallFlying() || player.getVelocity().y > -0.24 && player.fallDistance < 0.8F) {
                return;
            }
            if (player.getVelocity().y < FALLS_AT) {
                player.setVelocity(player.getVelocity().x, MathHelper.lerp(0.35, player.getVelocity().y, FALLS_AT), player.getVelocity().z);
            }
            player.fallDistance = Math.min(player.fallDistance, 1.0F);
            if (player instanceof ServerPlayerEntity sp && player.age % 20 == 0) {
                if (player.age % 60 == 0) {
                    world.playSound(null, player.getBlockPos(), DeepSounds.UMBRELLA, SoundCategory.PLAYERS, 0.5F, 1.0F);
                }
                if (stack.isDamageable()) {
                    stack.damage(1, sp, p -> p.sendToolBreakStatus(p.getMainHandStack() == stack ? Hand.MAIN_HAND : Hand.OFF_HAND));
                }
            }
        }

        @Override
        public boolean canRepair(ItemStack stack, ItemStack with) {
            return with.isOf(DeepThings.BRASS);
        }
    }

    /** A letter that never got where it was going. */
    public static class Letter extends Item {
        /** How many different ones there are. */
        public static final int KINDS = 16;

        public Letter(Settings settings) {
            super(settings);
        }

        public static void write(ItemStack stack, Random random) {
            stack.getOrCreateNbt().putInt("Line", random.nextInt(KINDS));
        }

        public static int line(ItemStack stack) {
            return stack.hasNbt() ? MathHelper.clamp(stack.getNbt().getInt("Line"), 0, KINDS - 1) : 0;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            if (user instanceof ServerPlayerEntity player) {
                if (!player.getStackInHand(hand).hasNbt()) {
                    write(player.getStackInHand(hand), player.getRandom());
                }
                DeepNet.open(player, OPEN_LETTER, hand);
                world.playSound(null, player.getBlockPos(), DeepSounds.LETTER, SoundCategory.PLAYERS, 0.8F, 1.0F);
            }
            return TypedActionResult.success(user.getStackInHand(hand), world.isClient());
        }
    }

    /** A letter off the white plain. It has no name on it, only something about somebody; and inside is what somebody would have told them. */
    public static class Addressed extends Item {
        public Addressed(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            if (user instanceof ServerPlayerEntity player) {
                DeepNet.open(player, OPEN_ADDRESSED, hand);
                world.playSound(null, player.getBlockPos(), DeepSounds.LETTER, SoundCategory.PLAYERS, 0.8F, 1.0F);
                if (com.windykindy49.dreamrift.deep.Post.who(user.getStackInHand(hand)) == com.windykindy49.dreamrift.deep.Post.SELF) {
                    com.windykindy49.dreamrift.deep.Post.read(player);
                }
            }
            return TypedActionResult.success(user.getStackInHand(hand), world.isClient());
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            int who = com.windykindy49.dreamrift.deep.Post.who(stack);
            if (who >= 0) {
                tooltip.add(Text.translatable("item.dreamrift.deep_addressed.to." + who).formatted(net.minecraft.util.Formatting.GRAY));
            }
        }
    }

    /** A tin fish with a key in its side. Wound up, it hums and flaps. */
    public static class Toy extends Item {
        public Toy(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            if (user instanceof ServerPlayerEntity player) {
                world.playSound(null, player.getBlockPos(), DeepSounds.TOY, SoundCategory.PLAYERS, 0.8F, 0.95F + world.getRandom().nextFloat() * 0.1F);
                Vec3d at = player.getEyePos().add(player.getRotationVec(1.0F).multiply(0.9));
                player.getServerWorld().spawnParticles(ParticleTypes.NOTE, at.x, at.y, at.z, 0, world.getRandom().nextDouble(), 0.0, 0.0, 1.0);
                player.getItemCooldownManager().set(this, 50);
            }
            return TypedActionResult.success(user.getStackInHand(hand), world.isClient());
        }
    }
}
