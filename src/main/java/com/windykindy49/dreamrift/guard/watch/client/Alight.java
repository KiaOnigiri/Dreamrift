package com.windykindy49.dreamrift.guard.watch.client;

import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * What shines of itself has no side that lies in the shade. The game darkens even that by the way it is turned, in the world by one rule and on a page of a book by another; so whatever is drawn through this
 * is taken to face straight up.
 */
public record Alight(VertexConsumer to, float x, float y, float z) implements VertexConsumer {
    /** For things drawn where {@code matrices} is now, with their feet down. */
    public static Alight upright(VertexConsumer to, MatrixStack matrices) {
        Vector3f up = up(matrices);
        return new Alight(to, up.x, up.y, up.z);
    }

    /** Which way is up for whoever looks, where a model hangs head down as all of them do. */
    public static Vector3f up(MatrixStack matrices) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        return new Vector3f(-m.m10(), -m.m11(), -m.m12()).normalize();
    }

    @Override
    public void vertex(float x, float y, float z, float red, float green, float blue, float alpha, float u, float v, int overlay, int light, float normalX, float normalY, float normalZ) {
        this.to.vertex(x, y, z, red, green, blue, alpha, u, v, OverlayTexture.DEFAULT_UV, LightmapTextureManager.MAX_LIGHT_COORDINATE, this.x, this.y, this.z);
    }

    @Override
    public VertexConsumer vertex(double x, double y, double z) {
        this.to.vertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        this.to.color(red, green, blue, alpha);
        return this;
    }

    @Override
    public VertexConsumer texture(float u, float v) {
        this.to.texture(u, v);
        return this;
    }

    @Override
    public VertexConsumer overlay(int u, int v) {
        this.to.overlay(u, v);
        return this;
    }

    @Override
    public VertexConsumer light(int u, int v) {
        this.to.light(u, v);
        return this;
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        this.to.normal(this.x, this.y, this.z);
        return this;
    }

    @Override
    public void next() {
        this.to.next();
    }

    @Override
    public void fixedColor(int red, int green, int blue, int alpha) {
        this.to.fixedColor(red, green, blue, alpha);
    }

    @Override
    public void unfixColor() {
        this.to.unfixColor();
    }
}
