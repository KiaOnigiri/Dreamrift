package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.item.BedItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.ChestBoatEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The ship out of the bottle, from the room of a child who was afraid of nothing at sea. She sails nearly twice as fast as a boat is rowed, and has a hold; and with what is in it she goes back into her bottle. */
public class ShipEntity extends ChestBoatEntity {
    public static double QUICK = 1.8;

    public ShipEntity(EntityType<? extends ChestBoatEntity> type, World world) {
        super(type, world);
    }

    @Override
    public void move(MovementType type, Vec3d by) {
        super.move(type, type == MovementType.SELF && this.hasPassengers() && this.isTouchingWater() ? by.multiply(QUICK, 1.0, QUICK) : by);
    }

    /** Into the bottle, with all that is in her. */
    private ItemStack bottled() {
        ItemStack s = new ItemStack(BedItems.SHIP);
        NbtCompound in = new NbtCompound();
        Inventories.writeNbt(in, this.getInventory());
        if (!in.getList("Items", 10).isEmpty()) {
            s.getOrCreateNbt().put("hold", in);
        }
        if (this.hasCustomName()) {
            s.setCustomName(this.getCustomName());
        }
        this.getInventory().clear();
        return s;
    }

    public void of(ItemStack bottle) {
        if (bottle.hasNbt() && bottle.getNbt().contains("hold")) {
            Inventories.readNbt(bottle.getNbt().getCompound("hold"), this.getInventory());
        }
        if (bottle.hasCustomName()) {
            this.setCustomName(bottle.getName());
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player.isSneaking() && player.getStackInHand(hand).isEmpty() && hand == Hand.MAIN_HAND && !this.hasPassengers()) {
            if (!this.getWorld().isClient() && !this.isRemoved()) {
                ItemStack s = this.bottled();
                this.discard();
                com.windykindy49.dreamrift.bed.block.BedThings.give(player, s);
                this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.CORK, SoundCategory.PLAYERS, 0.9F, 0.8F);
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        return super.interact(player, hand);
    }

    /** (A boat that comes down hard on land goes to pieces, and leaves planks and sticks. There is but one of these.) */
    @Override
    protected void fall(double by, boolean onGround, net.minecraft.block.BlockState state, net.minecraft.util.math.BlockPos on) {
        this.fallDistance = Math.min(this.fallDistance, 3.0F);
        super.fall(by, onGround, state, on);
    }

    @Override
    public void dropItems(DamageSource source) {
        this.dropStack(this.bottled());
    }

    @Override
    public Item asItem() {
        return BedItems.SHIP;
    }

    @Override
    protected Text getDefaultName() {
        return this.getType().getName();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengerList().size() < 2 && !this.isSubmergedIn(net.minecraft.registry.tag.FluidTags.WATER);
    }
}
