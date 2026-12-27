package com.windykindy49.dreamrift.guard.night.client;

import com.windykindy49.dreamrift.guard.night.FlowerMotion;
import com.windykindy49.dreamrift.guard.night.Moonflower;
import com.windykindy49.dreamrift.guard.night.MoonflowerEntity;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The head of a moonflower that flowers: it hangs, it opens, it turns after the moon and after whoever it aims at. */
final class FlowerRenderer implements BlockEntityRenderer<MoonflowerEntity> {
    static final Identifier SKIN = NightGuardsClient.skin("moonflower"), SHINE = NightGuardsClient.skin("shine");
    private final net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher dispatcher;

    FlowerRenderer(BlockEntityRendererFactory.Context context) {
        this.dispatcher = context.getRenderDispatcher();
    }

    @Override
    public boolean rendersOutsideBoundingBox(MoonflowerEntity e) {
        return true;
    }

    @Override
    public int getRenderDistance() {
        return 96;
    }

    @Override
    public void render(MoonflowerEntity e, float delta, MatrixStack matrices, VertexConsumerProvider to, int light, int overlay) {
        World world = e.getWorld();
        BlockState state = e.getCachedState();
        FlowerMotion f = e.motion;
        if (world == null || f == null || !(state.getBlock() instanceof Moonflower) || state.get(Moonflower.AGE) < Moonflower.GROWN) {
            return;
        }
        float open = MathHelper.lerp(delta, f.wasOpen, f.open), flare = MathHelper.lerp(delta, f.wasFlare, f.flare), charge = MathHelper.lerp(delta, f.wasCharge, f.charge), kick = MathHelper.lerp(delta, f.wasKick, f.kick);
        Vec3d look = f.wasLook.lerp(f.look, delta).normalize();
        float time = world.getTime() % 24000L + delta, own = e.getPos().getX() * 1.7F + e.getPos().getZ() * 2.3F;
        // the air moves it a little
        look = look.add(MathHelper.sin(time * 0.037F + own) * 0.030, 0.0, MathHelper.cos(time * 0.029F + own) * 0.030).normalize();
        Vec3d seat = FlowerMotion.seat(look).subtract(look.multiply(kick * 2.2));
        flare += MathHelper.sin(time * 0.05F + own) * 1.4F * open;
        matrices.push();
        matrices.translate(0.5, 0.0, 0.5);
        int here = WorldRenderer.getLightmapCoordinates(world, e.getPos().up());
        // open it shines by itself; shut it is as light as what is about it
        int lit = shining(here, open);
        VertexConsumer buf = to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN));
        FlowerShape.stalk(matrices, buf, look, seat, here, OverlayTexture.DEFAULT_UV);
        float[] mesh = FlowerShape.head(open, Math.abs(flare) < 0.05F ? 0.0F : flare, world.getMoonPhase(), e.bare());
        FlowerShape.draw(mesh, matrices, buf, look, seat, lit, open * 0.72F, OverlayTexture.DEFAULT_UV);
        if (open > 0.3F) {
            float strong = (open - 0.3F) / 0.7F * (e.watered() ? 0.42F : 0.26F) * (0.92F + 0.08F * MathHelper.sin(time * 0.06F + own)) + charge * 0.75F;
            Vec3d heart = seat.add(look.multiply(2.6)).multiply(1.0 / 16.0);
            this.shine(matrices, to, heart, 0.75F + 0.35F * charge + (e.watered() ? 0.15F : 0.0F), strong, 0.62F, 0.78F, 1.0F);
            if (charge > 0.05F) {
                this.shine(matrices, to, heart.add(look.multiply(0.12)), 0.18F + 0.16F * charge, charge, 1.0F, 0.95F, 0.78F);
            }
        }
        matrices.pop();
    }

    /** So much of the way from the light of the place to one's own. */
    static int shining(int light, float own) {
        int block = light & 0xFFFF, sky = light >> 16 & 0xFFFF;
        return (int)MathHelper.lerp(own, block, 240.0F) | (int)MathHelper.lerp(own, sky, 240.0F) << 16;
    }

    /** A soft light about a spot, that is laid over what lies behind it. */
    private void shine(MatrixStack matrices, VertexConsumerProvider to, Vec3d at, float half, float strong, float r, float g, float b) {
        shine(matrices, to, at, half, strong, r, g, b, this.dispatcher.camera.getRotation());
    }

    static void shine(MatrixStack matrices, VertexConsumerProvider to, Vec3d at, float half, float strong, float r, float g, float b, Quaternionf eye) {
        VertexConsumer buf = to.getBuffer(RenderLayer.getEyes(SHINE));
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f k = matrices.peek().getNormalMatrix();
        strong = MathHelper.clamp(strong, 0.0F, 1.0F);
        // (in the order in which the game draws its particles: seen from the other side they would not be there)
        for (int i = 0; i < 4; i++) {
            float u = i < 2 ? 0.0F : 1.0F, v = i == 0 || i == 3 ? 1.0F : 0.0F;
            Vector3f p = new Vector3f((u * 2.0F - 1.0F) * half, (1.0F - v * 2.0F) * half, 0.0F).rotate(eye).add((float)at.x, (float)at.y, (float)at.z);
            buf.vertex(m, p.x, p.y, p.z).color(r * strong, g * strong, b * strong, 1.0F).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(k, 0.0F, 1.0F, 0.0F).next();
        }
    }
}
