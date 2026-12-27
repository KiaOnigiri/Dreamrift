package com.windykindy49.dreamrift.deep.item;

import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Sounding;
import com.windykindy49.dreamrift.deep.entity.GoldfishEntity;
import com.windykindy49.dreamrift.deep.entity.HarpoonEntity;
import com.windykindy49.dreamrift.deep.entity.SilenceEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** What one brings up from the fourth and the fifth layer, and uses on both sides of sleep. */
public final class DeepTools {
    private DeepTools() {
    }

    /** A harpoon on a line: what is light comes to one's hand, and one's hand goes to what is heavy, or to a wall. Used again while it is out, it lets go. */
    public static class Harpoon extends Item {
        public Harpoon(Settings settings) {
            super(settings);
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.NONE;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient()) {
                HarpoonEntity out = HarpoonEntity.of(user);
                if (out != null) {
                    out.letGo();
                } else {
                    Vec3d look = user.getRotationVec(1.0F);
                    HarpoonEntity h = DeepThings.HARPOON.create(world);
                    h.by(user);
                    h.fling(user, user.getEyePos().add(look.multiply(0.5)).add(0.0, -0.12, 0.0), look);
                    world.spawnEntity(h);
                    world.playSound(null, user.getBlockPos(), DeepSounds.HARPOON_THROW, SoundCategory.PLAYERS, 1.0F, 0.96F + world.getRandom().nextFloat() * 0.08F);
                    stack.damage(1, user, p -> p.sendToolBreakStatus(hand));
                    user.getItemCooldownManager().set(this, 10);
                }
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        @Override
        public int getEnchantability() {
            return 1;
        }
    }

    /** A bottle of silence. Thrown, it breaks, and that is the last one hears for half a minute. */
    public static class Silence extends Item {
        public Silence(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient()) {
                SilenceEntity thrown = new SilenceEntity(world, user);
                thrown.setItem(stack);
                thrown.setVelocity(user, user.getPitch(), user.getYaw(), -12.0F, 0.75F, 1.0F);
                world.spawnEntity(thrown);
                user.getItemCooldownManager().set(this, 10);
            }
            if (!user.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            return TypedActionResult.success(stack, world.isClient());
        }
    }

    /** One holds it to the wall, and sees for a while who is behind it. */
    public static class Sounder extends Item {
        public Sounder(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (user instanceof ServerPlayerEntity caller) {
                Sounding.call(caller, caller.getEyePos(), Sounding.HAND, Sounding.LASTS, false);
                world.playSound(null, user.getBlockPos(), DeepSounds.SOUNDER, SoundCategory.PLAYERS, 0.8F, 1.0F);
                stack.damage(1, user, p -> p.sendToolBreakStatus(hand));
                user.getItemCooldownManager().set(this, Sounding.RESTS);
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        @Override
        public int getEnchantability() {
            return 1;
        }
    }

    /** A tin on a thread, and the thread goes down through the floor. One says something into it, and somebody hears it in their sleep. */
    public static class Tin extends Item {
        public Tin(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            if (user instanceof ServerPlayerEntity player) {
                com.windykindy49.dreamrift.deep.vigil.Murmur.lifts(player);
                user.getItemCooldownManager().set(this, 20);
            }
            return TypedActionResult.success(user.getStackInHand(hand), world.isClient());
        }
    }

    /** The bowl with its goldfish, on its stool: it is put down where there is room for it. */
    public static class Bowl extends Item {
        public Bowl(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext context) {
            ItemPlacementContext place = new ItemPlacementContext(context);
            World world = context.getWorld();
            if (context.getSide() == Direction.DOWN || !place.canPlace()) {
                return ActionResult.FAIL;
            }
            Vec3d at = Vec3d.ofBottomCenter(place.getBlockPos());
            Box room = DeepThings.GOLDFISH.getDimensions().getBoxAt(at.x, at.y, at.z);
            if (!world.isSpaceEmpty(null, room) || !world.getOtherEntities(null, room).isEmpty()) {
                return ActionResult.FAIL;
            }
            if (world instanceof ServerWorld server) {
                GoldfishEntity fish = DeepThings.GOLDFISH.create(server);
                fish.home(true);
                fish.refreshPositionAndAngles(at.x, at.y, at.z, MathHelper.floor((MathHelper.wrapDegrees(context.getPlayerYaw() - 180.0F) + 22.5F) / 45.0F) * 45.0F, 0.0F);
                server.spawnEntity(fish);
                world.playSound(null, place.getBlockPos(), DeepSounds.BOWL_PUT, SoundCategory.BLOCKS, 0.8F, 1.0F);
            }
            if (context.getPlayer() == null || !context.getPlayer().getAbilities().creativeMode) {
                context.getStack().decrement(1);
            }
            return ActionResult.success(world.isClient());
        }
    }
}
