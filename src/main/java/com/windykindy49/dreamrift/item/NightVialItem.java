package com.windykindy49.dreamrift.item;

import com.windykindy49.dreamrift.core.BorrowedNight;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Stay;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** A minute of some night, in a bottle. Awake its cork does not give; in the hotel, where every night is reckoned, it can be let out, and that night has a minute more. */
public class NightVialItem extends Item {
    public NightVialItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack held = user.getStackInHand(hand);
        if (!Hotel.is(world)) {
            return TypedActionResult.pass(held);
        }
        if (!(user instanceof ServerPlayerEntity p)) {
            return TypedActionResult.consume(held);
        }
        Lodger l = Stay.lodger(p);
        if (l == null) {
            return TypedActionResult.pass(held);
        }
        if (!l.stay.pour(BorrowedNight.SCOOP)) {
            p.sendMessage(Text.translatable("message.dreamrift.night_vial.full"), true);
            return TypedActionResult.fail(held);
        }
        if (!p.getAbilities().creativeMode) {
            held.decrement(1);
            ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
            if (held.isEmpty()) {
                held = bottle;
            } else if (!p.getInventory().insertStack(bottle)) {
                p.dropItem(bottle, false);
            }
        }
        p.getServerWorld().spawnParticles(ModParticles.NIGHT_DUST, p.getX(), p.getBodyY(0.7), p.getZ(), 60, 1.4, 0.8, 1.4, 0.02);
        world.playSound(null, p.getBlockPos(), ModSounds.NIGHT_POUR, SoundCategory.PLAYERS, 1.0F, 0.96F + world.random.nextFloat() * 0.08F);
        return TypedActionResult.success(held);
    }
}
