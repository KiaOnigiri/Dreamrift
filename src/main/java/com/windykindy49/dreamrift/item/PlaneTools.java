package com.windykindy49.dreamrift.item;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.ChalkMarkEntity;
import com.windykindy49.dreamrift.entity.DreamBobberEntity;
import com.windykindy49.dreamrift.entity.RaftEntity;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.plane.Hidden;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/** The things made on the dreamer's workbench, for the plane. They are made in a dream and stay in the dream's own inventory. */
public final class PlaneTools {
    private PlaneTools() {
    }

    private static boolean dreaming(World world) {
        return DreamWorld.isDreamWorld(world) || Plane.is(world);
    }

    /** What a pickaxe of dreamstone is made of: it cuts like iron and wears like stone. */
    public static final ToolMaterial DREAMSTONE = new ToolMaterial() {
        @Override
        public int getDurability() {
            return 120;
        }

        @Override
        public float getMiningSpeedMultiplier() {
            return 5.5F;
        }

        @Override
        public float getAttackDamage() {
            return 1.0F;
        }

        @Override
        public int getMiningLevel() {
            return 2;
        }

        @Override
        public int getEnchantability() {
            return 12;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.ofItems(ModItems.DREAMSTONE);
        }
    };

    public static class Pickaxe extends PickaxeItem {
        public Pickaxe(Settings settings) {
            super(DREAMSTONE, 1, -2.8F, settings);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, net.minecraft.client.item.TooltipContext context) {
            tooltip.add(Text.translatable(this.getTranslationKey() + ".hint").formatted(Formatting.GRAY));
        }
    }

    /** Boots of cloud wool: the streams do not carry their wearer off, and cloud wool bears them up. */
    public static final ArmorMaterial CLOUD = new ArmorMaterial() {
        @Override
        public int getDurability(ArmorItem.Type type) {
            return 90;
        }

        @Override
        public int getProtection(ArmorItem.Type type) {
            return 1;
        }

        @Override
        public int getEnchantability() {
            return 12;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ITEM_ARMOR_EQUIP_LEATHER;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.ofItems(ModItems.CLOUD_WOOL);
        }

        @Override
        public String getName() {
            return "cloud";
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

    public static class CloudBoots extends ArmorItem {
        public CloudBoots(Settings settings) {
            super(CLOUD, Type.BOOTS, settings);
        }

        public static boolean worn(Entity entity) {
            return entity instanceof LivingEntity living && living.getEquippedStack(EquipmentSlot.FEET).isOf(ModItems.CLOUD_BOOTS);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, net.minecraft.client.item.TooltipContext context) {
            tooltip.add(Text.translatable(this.getTranslationKey() + ".hint").formatted(Formatting.GRAY));
        }
    }

    /** The dreamer's chalk: draws an arrow of light on the ground, seen by its maker and the maker's companions. */
    public static class Chalk extends SimpleItems.Described {
        public Chalk(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext context) {
            World world = context.getWorld();
            PlayerEntity player = context.getPlayer();
            if (player == null || !dreaming(world)) {
                if (player != null && !world.isClient()) {
                    player.sendMessage(Text.translatable("message.dreamrift.only_in_dream").formatted(Formatting.GRAY), true);
                }
                return ActionResult.FAIL;
            }
            if (context.getSide() != Direction.UP) {
                return ActionResult.PASS;
            }
            if (world instanceof ServerWorld sw && player instanceof ServerPlayerEntity sp && player.isSneaking()
                && com.windykindy49.dreamrift.plane.Ruins.at(sw, context.getBlockPos()) != null
                && sw.getEntitiesByClass(ChalkMarkEntity.class, new Box(context.getHitPos().add(-0.6, -0.5, -0.6), context.getHitPos().add(0.6, 0.5, 0.6)), m -> sp.getUuid().equals(m.getOwner())).isEmpty()) {
                // in a ruin of a forgotten dream, chalk put to the floor with care writes a note for whoever comes after
                com.windykindy49.dreamrift.net.Net.note(sp, context.getBlockPos());
                return ActionResult.SUCCESS;
            }
            if (world instanceof ServerWorld sw && player instanceof ServerPlayerEntity sp) {
                Vec3d at = context.getHitPos();
                // a mark drawn over a mark rubs the old one out
                List<ChalkMarkEntity> old = sw.getEntitiesByClass(ChalkMarkEntity.class, new Box(at.x - 0.6, at.y - 0.5, at.z - 0.6, at.x + 0.6, at.y + 0.5, at.z + 0.6),
                    m -> sp.getUuid().equals(m.getOwner()));
                for (ChalkMarkEntity m : old) {
                    m.discard();
                }
                if (old.isEmpty() || !player.isSneaking()) {
                    ChalkMarkEntity mark = new ChalkMarkEntity(ModEntities.CHALK_MARK, sw);
                    mark.setOwner(sp.getUuid());
                    mark.refreshPositionAndAngles(at.x, at.y + 0.02, at.z, player.getYaw(), 0.0F);
                    sw.spawnEntity(mark);
                    context.getStack().damage(1, sp, p -> p.sendToolBreakStatus(context.getHand()));
                    DreamerState.of(sp).bump("marks_drawn", 1);
                }
                sw.playSound(null, BlockPos.ofFloored(at), ModSounds.CHALK_DRAW, SoundCategory.PLAYERS, 0.8F, 0.9F + sw.random.nextFloat() * 0.2F);
                Sonnik.learn(sp, "chalk");
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** The interpreter's monocle: looked through on the plane, it tells of a rift far off whose it is, whether it is sealed, and whether the dream behind it is quiet. */
    public static class Monocle extends SimpleItems.Described {
        public static final double REACH = 192.0;

        public Monocle(Settings settings) {
            super(settings);
        }

        /** The rift the player looks towards: the one nearest their line of sight, within a few degrees of it. */
        public static UUID sighted(ServerPlayerEntity player) {
            Vec3d eye = player.getEyePos(), look = player.getRotationVec(1.0F);
            UUID best = null;
            double bestDot = Math.cos(Math.toRadians(7.0));
            for (var map : List.of(Plane.sleepers(), Plane.own())) {
                for (var e : map.entrySet()) {
                    Vec3d to = Vec3d.ofCenter(e.getValue()).add(0.0, 1.0, 0.0).subtract(eye);
                    double far = to.length();
                    if (far < 2.0 || far > REACH) {
                        continue;
                    }
                    double dot = to.multiply(1.0 / far).dotProduct(look);
                    if (dot > bestDot) {
                        bestDot = dot;
                        best = e.getKey();
                    }
                }
            }
            return best;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!(user instanceof ServerPlayerEntity player)) {
                return TypedActionResult.success(stack, true);
            }
            if (!Plane.is(world)) {
                player.sendMessage(Text.translatable("message.dreamrift.monocle.not_plane").formatted(Formatting.GRAY), true);
                return TypedActionResult.fail(stack);
            }
            UUID owner = sighted(player);
            world.playSound(null, player.getBlockPos(), ModSounds.MONOCLE_LOOK, SoundCategory.PLAYERS, 0.7F, 1.0F);
            if (owner == null) {
                player.sendMessage(Text.translatable("message.dreamrift.monocle.nothing").formatted(Formatting.GRAY), true);
                return TypedActionResult.success(stack, false);
            }
            int look = Plane.lookOf(player.getServer(), owner);
            Text whose = Plane.nameOf(player.getServer(), owner);
            BlockPos at = Plane.sleepers().containsKey(owner) ? Plane.sleepers().get(owner) : Plane.own().get(owner);
            int far = (int)Math.sqrt(at.getSquaredDistance(player.getBlockPos()));
            player.sendMessage(Text.translatable("message.dreamrift.monocle.rift", whose, far).formatted(Formatting.GOLD), false);
            player.sendMessage(Text.translatable("message.dreamrift.monocle.look." + (look == RiftEntity.SEALED ? "sealed" : look == RiftEntity.RAGGED ? "ragged" : look == RiftEntity.QUIET ? "quiet" : "fading"))
                .formatted(look == RiftEntity.RAGGED ? Formatting.RED : look == RiftEntity.SEALED ? Formatting.YELLOW : Formatting.GRAY), false);
            player.getItemCooldownManager().set(this, 20);
            Sonnik.learn(player, "monocle");
            return TypedActionResult.success(stack, false);
        }
    }

    /** The moon lantern: while it is held on the plane, its light shows what the plane hides. */
    public static class MoonLantern extends SimpleItems.Described {
        public MoonLantern(Settings settings) {
            super(settings);
        }

        @Override
        public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
            if (!(entity instanceof ServerPlayerEntity player) || player.age % 10 != 0 || !Plane.is(world)) {
                return;
            }
            if (player.getMainHandStack() == stack || player.getOffHandStack() == stack) {
                Hidden.light(player);
                ((ServerWorld)world).spawnParticles(ModParticles.DREAM_DUST, player.getX(), player.getY() + 1.0, player.getZ(), 2, 2.5, 0.6, 2.5, 0.0);
            }
        }
    }

    /** A spool of moon thread: weaves a bridge a block wide straight out over the void, sixteen blocks at most, that melts in five minutes. */
    public static class Spool extends SimpleItems.Described {
        public static final int LONGEST = 16;

        public Spool(Settings settings) {
            super(settings);
        }

        /** Weaves from where the player stands, the way they face. Returns how many blocks of bridge were laid. */
        public static int weave(ServerPlayerEntity player) {
            ServerWorld world = player.getServerWorld();
            Direction dir = player.getHorizontalFacing();
            BlockPos under = BlockPos.ofFloored(player.getX(), player.getY() - 0.2, player.getZ());
            if (world.getBlockState(under).isAir()) {
                return 0;
            }
            // over what is already there to walk on, as far as the edge
            BlockPos at = under;
            int walked = 0;
            while (walked < 4 && !world.getBlockState(at.offset(dir)).isAir()) {
                at = at.offset(dir);
                walked++;
            }
            if (!world.getBlockState(at.offset(dir)).isAir()) {
                return 0;
            }
            int laid = 0;
            // twice as far for one who has the third star of the Wanderer
            int longest = com.windykindy49.dreamrift.core.Stars.has(player, "wanderer", 3) ? LONGEST * 2 : LONGEST;
            for (int i = 0; i < longest; i++) {
                at = at.offset(dir);
                if (!world.getBlockState(at).isAir() || !world.getBlockState(at.up()).isAir() || !world.getBlockState(at.up(2)).isAir()) {
                    break;
                }
                world.setBlockState(at, ModBlocks.MOON_BRIDGE.getDefaultState(), 3);
                world.spawnParticles(ModParticles.DREAM_DUST, at.getX() + 0.5, at.getY() + 1.1, at.getZ() + 0.5, 3, 0.3, 0.1, 0.3, 0.01);
                laid++;
            }
            return laid;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!(user instanceof ServerPlayerEntity player)) {
                return TypedActionResult.success(stack, true);
            }
            if (!dreaming(world)) {
                player.sendMessage(Text.translatable("message.dreamrift.only_in_dream").formatted(Formatting.GRAY), true);
                return TypedActionResult.fail(stack);
            }
            if (!player.isOnGround()) {
                return TypedActionResult.fail(stack);
            }
            int laid = weave(player);
            if (laid == 0) {
                player.sendMessage(Text.translatable("message.dreamrift.spool.no_edge").formatted(Formatting.GRAY), true);
                return TypedActionResult.fail(stack);
            }
            world.playSound(null, player.getBlockPos(), ModSounds.SPOOL_WEAVE, SoundCategory.PLAYERS, 1.0F, 1.0F);
            stack.damage(1, player, p -> p.sendToolBreakStatus(hand));
            player.getItemCooldownManager().set(this, 20);
            DreamerState.of(player).bump("bridges_woven", 1);
            Sonnik.learn(player, "spool");
            return TypedActionResult.success(stack, false);
        }
    }

    /** A waypost as an item: it is set up on the plane and nowhere else. */
    public static class WaypostItem extends SimpleItems.DescribedBlock {
        public WaypostItem(net.minecraft.block.Block block, Settings settings) {
            super(block, settings);
        }

        @Override
        public ActionResult place(net.minecraft.item.ItemPlacementContext context) {
            if (!Plane.is(context.getWorld())) {
                if (context.getPlayer() instanceof ServerPlayerEntity player) {
                    player.sendMessage(Text.translatable("message.dreamrift.waypost.not_plane").formatted(Formatting.GRAY), true);
                    player.currentScreenHandler.syncState();
                }
                return ActionResult.FAIL;
            }
            return super.place(context);
        }
    }

    /** The anchor of a dream as an item: it is set down on the plane, by one who is dreaming, and nowhere a nest holds the ground. */
    public static class AnchorItem extends SimpleItems.DescribedBlock {
        public AnchorItem(net.minecraft.block.Block block, Settings settings) {
            super(block, settings);
        }

        @Override
        public ActionResult place(net.minecraft.item.ItemPlacementContext context) {
            if (context.getPlayer() instanceof ServerPlayerEntity player) {
                String why = com.windykindy49.dreamrift.plane.Anchor.cannotSet(player, context.getBlockPos());
                if (why != null) {
                    player.sendMessage(Text.translatable("message.dreamrift.anchor." + why).formatted(Formatting.GRAY), true);
                    player.currentScreenHandler.syncState();
                    return ActionResult.FAIL;
                }
            } else if (!Plane.is(context.getWorld())) {
                return ActionResult.FAIL;
            }
            return super.place(context);
        }
    }

    /** A raft of sleep wood, to be set on a stream. */
    public static class Raft extends SimpleItems.Described {
        public Raft(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext context) {
            World world = context.getWorld();
            PlayerEntity player = context.getPlayer();
            if (!dreaming(world)) {
                if (player != null && !world.isClient()) {
                    player.sendMessage(Text.translatable("message.dreamrift.only_in_dream").formatted(Formatting.GRAY), true);
                }
                return ActionResult.FAIL;
            }
            BlockPos on = context.getBlockPos();
            if (context.getSide() != Direction.UP || !world.getBlockState(on.up()).isAir()) {
                return ActionResult.PASS;
            }
            if (world instanceof ServerWorld sw) {
                RaftEntity raft = new RaftEntity(ModEntities.RAFT, sw);
                Vec3d at = context.getHitPos();
                raft.refreshPositionAndAngles(at.x, on.getY() + 1.0, at.z, player == null ? 0.0F : player.getYaw(), 0.0F);
                if (!sw.isSpaceEmpty(raft, raft.getBoundingBox())) {
                    return ActionResult.FAIL;
                }
                sw.spawnEntity(raft);
                sw.playSound(null, on, SoundEvents.BLOCK_CHERRY_WOOD_PLACE, SoundCategory.BLOCKS, 1.0F, 0.8F);
                if (player == null || !player.getAbilities().creativeMode) {
                    context.getStack().decrement(1);
                }
                if (player instanceof ServerPlayerEntity sp) {
                    Sonnik.learn(sp, "raft");
                }
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** The dreamer's rod: cast onto a stream of the plane, and reeled in when something takes the float. */
    public static class Rod extends SimpleItems.Described {
        public Rod(Settings settings) {
            super(settings);
        }

        public static DreamBobberEntity floatOf(ServerPlayerEntity player) {
            List<DreamBobberEntity> out = player.getServerWorld().getEntitiesByClass(DreamBobberEntity.class, player.getBoundingBox().expand(32.0), b -> !b.isRemoved() && player.getUuid().equals(b.getOwner()));
            return out.isEmpty() ? null : out.get(0);
        }

        /** Casts onto the stream block at {@code on}. */
        public static DreamBobberEntity cast(ServerPlayerEntity player, BlockPos on) {
            ServerWorld world = player.getServerWorld();
            DreamBobberEntity bobber = new DreamBobberEntity(ModEntities.DREAM_BOBBER, world);
            bobber.setOwner(player.getUuid());
            bobber.refreshPositionAndAngles(on.getX() + 0.5, on.getY() + 1.0, on.getZ() + 0.5, 0.0F, 0.0F);
            world.spawnEntity(bobber);
            world.playSound(null, player.getBlockPos(), ModSounds.ROD_CAST, SoundCategory.PLAYERS, 0.8F, 1.0F);
            return bobber;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!(user instanceof ServerPlayerEntity player)) {
                return TypedActionResult.success(stack, true);
            }
            DreamBobberEntity out = floatOf(player);
            if (out != null) {
                List<ItemStack> got = out.reel(player);
                if (got.isEmpty()) {
                    player.sendMessage(Text.translatable("message.dreamrift.rod.nothing").formatted(Formatting.GRAY), true);
                } else {
                    stack.damage(1, player, p -> p.sendToolBreakStatus(hand));
                }
                return TypedActionResult.success(stack, false);
            }
            if (!Plane.is(world)) {
                player.sendMessage(Text.translatable("message.dreamrift.rod.not_plane").formatted(Formatting.GRAY), true);
                return TypedActionResult.fail(stack);
            }
            Vec3d eye = player.getEyePos();
            BlockHitResult hit = world.raycast(new RaycastContext(eye, eye.add(player.getRotationVec(1.0F).multiply(14.0)), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, player));
            BlockState state = world.getBlockState(hit.getBlockPos());
            if (hit.getType() != HitResult.Type.BLOCK || !state.isOf(ModBlocks.DREAM_GLAZE) || !world.getBlockState(hit.getBlockPos().up()).isAir()
                || hit.getBlockPos().getSquaredDistance(player.getBlockPos()) < 6.0) {
                player.sendMessage(Text.translatable("message.dreamrift.rod.no_stream").formatted(Formatting.GRAY), true);
                return TypedActionResult.fail(stack);
            }
            cast(player, hit.getBlockPos());
            Sonnik.learn(player, "fishing");
            return TypedActionResult.success(stack, false);
        }
    }

    /** A sleep fish. Eaten, it is only a fish; the still makes the essence of a fish's dream of it, and the Sandman asks for one now and then. */
    public static class SleepFish extends Item {
        public SleepFish(Settings settings) {
            super(settings);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, net.minecraft.client.item.TooltipContext context) {
            tooltip.add(Text.translatable(this.getTranslationKey() + ".hint").formatted(Formatting.GRAY));
        }
    }

    /**
     * Fire out of the hearth of a lit lighthouse, carried to light another. It burns only while the one who stayed behind keeps the
     * lighthouse it came from: if they leave it, or it goes out, or the carrier leaves the plane, the fire is gone.
     */
    public static class Fire extends SimpleItems.Described {
        public Fire(Settings settings) {
            super(settings);
        }

        @Override
        public boolean hasGlint(ItemStack stack) {
            return true;
        }

        @Override
        public void inventoryTick(ItemStack stack, World world, net.minecraft.entity.Entity entity, int slot, boolean selected) {
            if (world.isClient() || !(entity instanceof ServerPlayerEntity holder) || (holder.age + slot) % 20 != 0) {
                return;
            }
            String why = com.windykindy49.dreamrift.plane.PlanePlaces.fireFails(holder, stack);
            if (why != null) {
                stack.decrement(1);
                holder.sendMessage(Text.translatable("message.dreamrift.fire.gone." + why).formatted(Formatting.GRAY), false);
                holder.playSound(net.minecraft.sound.SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.PLAYERS, 0.6F, 1.2F);
            } else if (world instanceof ServerWorld sw) {
                sw.spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, holder.getX(), holder.getY() + 1.2, holder.getZ(), 2, 0.3, 0.3, 0.3, 0.01);
            }
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, net.minecraft.client.item.TooltipContext context) {
            super.appendTooltip(stack, world, tooltip, context);
            if (stack.hasNbt()) {
                tooltip.add(Text.translatable("item.dreamrift.lighthouse_fire.keeper", stack.getNbt().getString("KeeperName")).formatted(Formatting.GOLD));
            }
        }
    }
}
