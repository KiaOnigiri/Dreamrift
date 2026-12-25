package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.block.PearlTable;
import com.windykindy49.dreamrift.deep.wakeful.Wake;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** What lies in the shell: each sees their own there, whichever table it is. A woken thing breathes; it lifts a little, and sinks again. */
final class PearlOnTable implements BlockEntityRenderer<PearlTable.Shell> {
    PearlOnTable(BlockEntityRendererFactory.Context context) {
    }

    @Override
    public void render(PearlTable.Shell table, float delta, MatrixStack matrices, VertexConsumerProvider to, int light, int overlay) {
        ItemStack thing = PearlScreen.lies;
        if (thing.isEmpty() || table.getWorld() == null) {
            return;
        }
        BlockState state = table.getCachedState();
        float t = DeepClient.age + delta, turn = state.contains(Properties.HORIZONTAL_FACING) ? -state.get(Properties.HORIZONTAL_FACING).asRotation() : 0.0F;
        boolean awake = Wake.awake(thing);
        float breath = awake ? 0.5F + 0.5F * MathHelper.sin(t * 0.045F) : 0.0F;
        int l = WorldRenderer.getLightmapCoordinates(table.getWorld(), table.getPos().up());
        l = Math.max(l & 0xFFFF, awake ? 0xC0 : 0x60) | l & 0xFFFF0000;
        matrices.push();
        matrices.translate(0.5, 0.80 + 0.05 * breath, 0.5);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(turn));
        // it lies on the nacre with its back against the upper valve, as in the hollow of a hand
        matrices.translate(0.0, 0.0, 0.05);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-68.0F + 6.0F * breath));
        matrices.scale(0.62F, 0.62F, 0.62F);
        boolean flat = !thing.isOf(Items.SHIELD);
        MinecraftClient.getInstance().getItemRenderer().renderItem(thing, flat ? ModelTransformationMode.FIXED : ModelTransformationMode.GUI, l, OverlayTexture.DEFAULT_UV, matrices, to, table.getWorld(), (int)table.getPos().asLong());
        matrices.pop();
        if (awake && !MinecraftClient.getInstance().isPaused() && table.getWorld().random.nextInt(90) == 0) {
            table.getWorld().addParticle(DeepThings.MOTE, table.getPos().getX() + 0.3 + table.getWorld().random.nextDouble() * 0.4, table.getPos().getY() + 0.95, table.getPos().getZ() + 0.3 + table.getWorld().random.nextDouble() * 0.4, 0.0, 0.012, 0.0);
        }
    }
}
