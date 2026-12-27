package com.windykindy49.dreamrift.bed.draw;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/** A stick of wax. One draws with it for as long as one holds it to the wall, and what is drawn is so: till morning in the room, for a while anywhere else. */
public final class CrayonItem extends Item {
    public enum Wax {
        YELLOW("yellow", 48), BROWN("brown", 160), BLUE("blue", 140), GREEN("green", 40), RED("red", 120), BLACK("black", 10), PINK("pink", 24), WHITE("white", 220);

        public final String id;
        /** How many blocks can be drawn on with one stick. */
        public final int lasts;

        Wax(String id, int lasts) {
            this.id = id;
            this.lasts = lasts;
        }
    }

    /** How far off one can draw, in blocks. */
    public static double REACH = 6.0;
    public final Wax wax;

    public CrayonItem(Wax wax, Settings settings) {
        super(settings);
        this.wax = wax;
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
        if (user instanceof ServerPlayerEntity sp && Rooms.is(world) && Rooms.strip(user.getZ()) > 1) {
            // (in the colouring book one's own wax does as well as that which lies there)
            BlockHitResult hit = look(world, user);
            if (hit != null && com.windykindy49.dreamrift.bed.other.Elsewhere.colours(sp, hit.getBlockPos())) {
                this.spent(sp.getServerWorld(), user, stack, hand);
                return TypedActionResult.success(stack);
            }
        }
        if (this.wax == Wax.BLACK || this.wax == Wax.PINK) {
            // a hole and a smile are drawn at one go
            if (world instanceof ServerWorld sw) {
                BlockHitResult hit = look(sw, user);
                boolean done = hit != null && (this.wax == Wax.BLACK ? Holes.open(sw, user, hit) : Scribbles.draw(sw, user, hit, this.wax));
                if (done) {
                    this.spent(sw, user, stack, hand);
                    user.getItemCooldownManager().set(this, 12);
                }
            }
            return TypedActionResult.success(stack, world.isClient());
        }
        user.setCurrentHand(hand);
        return TypedActionResult.consume(stack);
    }

    private static BlockHitResult look(World world, LivingEntity user) {
        Vec3d from = user.getEyePos(), to = from.add(user.getRotationVec(1.0F).multiply(REACH));
        BlockHitResult hit = world.raycast(new RaycastContext(from, to, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, user));
        // (what has been drawn does not stand in the way of drawing: one draws on what is behind it)
        for (int i = 0; i < 4 && hit.getType() == HitResult.Type.BLOCK && Scribbles.isDrawn(world.getBlockState(hit.getBlockPos())); i++) {
            Vec3d on = hit.getPos().add(user.getRotationVec(1.0F).multiply(0.12));
            hit = world.raycast(new RaycastContext(on, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, user));
        }
        return hit.getType() == HitResult.Type.BLOCK ? hit : null;
    }

    @Override
    public void usageTick(World world, LivingEntity user, ItemStack stack, int left) {
        if (!(world instanceof ServerWorld sw) || !(user instanceof PlayerEntity player)) {
            return;
        }
        BlockHitResult hit = look(world, user);
        boolean done = switch (this.wax) {
            case BROWN -> this.build(sw, player, hit);
            case WHITE -> hit != null && Scribbles.rub(sw, player);
            default -> hit != null && Scribbles.draw(sw, player, hit, this.wax);
        };
        if (done) {
            this.spent(sw, player, stack, player.getActiveHand());
        } else if (left % 7 == 0 && hit != null) {
            world.playSound(null, player.getBlockPos(), this.wax == Wax.WHITE ? BedSounds.RUB : BedSounds.CRAYON, SoundCategory.PLAYERS, 0.18F, 0.8F + world.random.nextFloat() * 0.3F);
        }
    }

    private void spent(ServerWorld world, PlayerEntity player, ItemStack stack, Hand hand) {
        world.playSound(null, player.getBlockPos(), this.wax == Wax.WHITE ? BedSounds.RUB : BedSounds.CRAYON, SoundCategory.PLAYERS, 0.5F, 0.85F + world.random.nextFloat() * 0.3F);
        stack.damage(1, player, p -> p.sendToolBreakStatus(hand));
        if (player instanceof ServerPlayerEntity sp) {
            BedLearn.learn(sp, "bed_crayons");
            BedLearn.grant(sp, "bed_drew");
            com.windykindy49.dreamrift.core.Dreamer d = com.windykindy49.dreamrift.core.DreamerState.of(sp);
            if (d.known.add("bed.wax." + this.wax.id) && d.bump("bed_waxes", 1) >= Wax.values().length) {
                BedLearn.grant(sp, "bed_all_waxes");
            }
        }
    }

    /** Brown: rungs on a wall one looks at, boards into the air one looks across; the next each time from where the last was. */
    private boolean build(ServerWorld world, PlayerEntity player, BlockHitResult hit) {
        if (hit != null && hit.getSide().getAxis().isHorizontal() && hit.getPos().squaredDistanceTo(player.getEyePos()) < 20.0) {
            return Scribbles.rung(world, player, hit);
        }
        if (player.getPitch() < -12.0F || player.getPitch() > 62.0F) {
            return false;
        }
        Vec3d way = Vec3d.fromPolar(0.0F, player.getYaw());
        int y = MathHelper.floor(player.getY() - 0.01);
        BlockPos before = null;
        for (double d = 0.0; d <= 5.0; d += 0.5) {
            BlockPos p = BlockPos.ofFloored(player.getX() + way.x * d, y, player.getZ() + way.z * d);
            if (p.equals(before)) {
                continue;
            }
            boolean firm = !world.getBlockState(p).getCollisionShape(world, p).isEmpty();
            if (!firm) {
                // (cornerwise the board before it would not touch it: one is laid beside)
                if (before != null && before.getX() != p.getX() && before.getZ() != p.getZ() && world.getBlockState(new BlockPos(p.getX(), y, before.getZ())).getCollisionShape(world, new BlockPos(p.getX(), y, before.getZ())).isEmpty()) {
                    p = new BlockPos(p.getX(), y, before.getZ());
                }
                return before != null && Scribbles.board(world, player, p, player.getHorizontalFacing());
            }
            before = p;
        }
        return false;
    }

    public static boolean inRoom(World world) {
        return Rooms.is(world);
    }

}
