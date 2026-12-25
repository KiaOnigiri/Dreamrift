package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.waking.Beast;
import com.windykindy49.dreamrift.waking.WakingNet;
import com.windykindy49.dreamrift.waking.WakingThings;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/**
 * How it looks to be a cat: others see a cat where one is, with its own coat and its own collar; one sees one's own paws, and a key between one's teeth; and nothing of what a man
 * has before his eyes, neither pockets nor hunger. What one does is told to the server in two words: one has called, or struck out with a paw.
 */
public final class BeastView {
    private static final Map<UUID, LivingEntity> STAND_INS = new HashMap<>();
    private static ModelPart mouse, cat, wolf;

    private BeastView() {
    }

    static void init() {
        EntityModelLayerRegistry.registerModelLayer(MouseModel.LAYER, MouseModel::texturedModelData);
        EntityRendererRegistry.register(WakingThings.MOUSE, MouseRenderer::new);
        Teeth.init();
        ClientPlayNetworking.registerGlobalReceiver(WakingNet.BEAST, (client, handler, buf, sender) -> {
            UUID who = buf.readUuid();
            Beast.Shape shape = null;
            if (buf.readBoolean()) {
                Beast.Kind kind = buf.readEnumConstant(Beast.Kind.class);
                NbtCompound looks = buf.readNbt();
                shape = new Beast.Shape(kind, looks == null ? new NbtCompound() : looks, buf.readBoolean());
            }
            Beast.Shape now = shape;
            client.execute(() -> turned(client, who, now));
        });
    }

    private static void turned(MinecraftClient client, UUID who, Beast.Shape now) {
        Beast.Shape was = now == null ? Beast.SEEN.remove(who) : Beast.SEEN.put(who, now);
        if (was == null || now == null || was.kind() != now.kind()) {
            STAND_INS.remove(who);
            PlayerEntity p = client.world == null ? null : client.world.getPlayerByUuid(who);
            if (p != null) {
                p.calculateDimensions();
            }
        }
    }

    static void drop() {
        Beast.SEEN.clear();
        STAND_INS.clear();
    }

    /** The shape of the one who plays here, or null. */
    public static Beast.Shape own() {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        return p == null || Beast.SEEN.isEmpty() ? null : Beast.SEEN.get(p.getUuid());
    }

    // ------------------------------------------------------------------------------------------------ as others see it

    /** Who is to be drawn in the place of this one: they themselves, or the beast they are. */
    public static Entity standIn(Entity e) {
        if (Beast.SEEN.isEmpty() || !(e instanceof PlayerEntity p) || !(e.getWorld() instanceof ClientWorld world)) {
            return e;
        }
        Beast.Shape shape = Beast.SEEN.get(e.getUuid());
        if (shape == null) {
            return e;
        }
        LivingEntity s = STAND_INS.get(e.getUuid());
        if (s == null || s.getWorld() != world) {
            s = make(shape, world);
            STAND_INS.put(e.getUuid(), s);
        }
        s.prevX = p.prevX;
        s.prevY = p.prevY;
        s.prevZ = p.prevZ;
        s.lastRenderX = p.lastRenderX;
        s.lastRenderY = p.lastRenderY;
        s.lastRenderZ = p.lastRenderZ;
        s.setPos(p.getX(), p.getY(), p.getZ());
        s.prevYaw = p.prevYaw;
        s.setYaw(p.getYaw());
        s.prevPitch = p.prevPitch;
        s.setPitch(p.getPitch());
        s.prevBodyYaw = p.prevBodyYaw;
        s.bodyYaw = p.bodyYaw;
        s.prevHeadYaw = p.prevHeadYaw;
        s.headYaw = p.headYaw;
        s.age = p.age;
        s.setOnGround(p.isOnGround());
        s.setVelocity(p.getVelocity());
        s.setSprinting(p.isSprinting());
        s.hurtTime = p.hurtTime;
        if (s instanceof net.minecraft.entity.passive.TameableEntity t) {
            t.setInSittingPose(p.isSneaking());
        } else {
            s.setSneaking(p.isSneaking());
        }
        return s;
    }

    /** Whose place this beast is drawn in, and so what is true of it; null for one that is nobody but itself. */
    static Beast.Shape shape(LivingEntity drawn) {
        if (!STAND_INS.isEmpty()) {
            for (Map.Entry<UUID, LivingEntity> s : STAND_INS.entrySet()) {
                if (s.getValue() == drawn) {
                    return Beast.SEEN.get(s.getKey());
                }
            }
        }
        return null;
    }

    private static LivingEntity make(Beast.Shape shape, ClientWorld world) {
        NbtCompound looks = shape.looks();
        LivingEntity e = switch (shape.kind()) {
            case CAT -> {
                CatEntity c = EntityType.CAT.create(world);
                Identifier v = Identifier.tryParse(looks.getString("variant"));
                if (v != null && Registries.CAT_VARIANT.containsId(v)) {
                    c.setVariant(Registries.CAT_VARIANT.get(v));
                }
                c.setTamed(true);
                c.setCollarColor(DyeColor.byId(looks.contains("CollarColor", NbtElement.NUMBER_TYPE) ? looks.getInt("CollarColor") : DyeColor.RED.getId()));
                yield c;
            }
            case DOG -> {
                WolfEntity w = EntityType.WOLF.create(world);
                w.setTamed(true);
                w.setCollarColor(DyeColor.byId(looks.contains("CollarColor", NbtElement.NUMBER_TYPE) ? looks.getInt("CollarColor") : DyeColor.RED.getId()));
                yield w;
            }
            case PARROT -> {
                ParrotEntity b = EntityType.PARROT.create(world);
                b.setVariant(ParrotEntity.Variant.byIndex(looks.getInt("Variant")));
                yield b;
            }
            case MOUSE -> WakingThings.MOUSE.create(world);
        };
        e.setAttacker(null);
        return e;
    }

    /** What moves on the beast by itself: its legs as it goes, the wings of a parrot in the air. */
    static void tick(MinecraftClient client) {
        if (Beast.SEEN.isEmpty() || client.world == null) {
            STAND_INS.clear();
            return;
        }
        for (Map.Entry<UUID, LivingEntity> s : STAND_INS.entrySet()) {
            PlayerEntity p = client.world.getPlayerByUuid(s.getKey());
            if (p == null) {
                continue;
            }
            float far = (float)MathHelper.magnitude(p.getX() - p.prevX, 0.0, p.getZ() - p.prevZ);
            s.getValue().limbAnimator.updateLimbs(Math.min(far * 4.0F, 1.0F), 0.4F);
            if (s.getValue() instanceof ParrotEntity b) {
                b.prevFlapProgress = b.flapProgress;
                b.prevMaxWingDeviation = b.maxWingDeviation;
                b.maxWingDeviation = MathHelper.clamp(b.maxWingDeviation + (p.isOnGround() ? -0.3F : 1.2F), 0.0F, 1.0F);
                b.flapProgress += p.isOnGround() ? 0.6F : 1.8F;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ as one sees it oneself

    /** The two fore paws under one's chin when one looks down, the one that strikes, and the key between one's teeth. */
    public static void paws(MatrixStack matrices, VertexConsumerProvider consumers, ClientPlayerEntity p, Beast.Shape shape, int light, float delta) {
        float pitch = MathHelper.lerp(delta, p.prevPitch, p.getPitch()), swing = p.getHandSwingProgress(delta), down = MathHelper.clamp((pitch - 24.0F) / 26.0F, 0.0F, 1.0F);
        float walk = p.horizontalSpeed + (p.horizontalSpeed - p.prevHorizontalSpeed) * delta, go = MathHelper.lerp(delta, p.prevStrideDistance, p.strideDistance) * 9.0F;
        Identifier fur = fur(shape, p);
        if (shape.kind() != Beast.Kind.PARROT) {
            for (int side = -1; side <= 1; side += 2) {
                float hit = side > 0 && swing > 0.0F ? MathHelper.sin(swing * (float)Math.PI) : 0.0F;
                if (down <= 0.0F && hit <= 0.0F) {
                    continue;
                }
                ModelPart leg = leg(shape.kind(), side > 0);
                if (leg == null) {
                    continue;
                }
                float up = Math.max(down, hit), step = MathHelper.sin(walk * (float)Math.PI + (side > 0 ? 0.0F : (float)Math.PI)) * go;
                matrices.push();
                // from under one's chin; the one that strikes goes out, and down on whatever it is
                matrices.translate(side * (0.17F - 0.09F * hit), -0.30F - 0.42F * (1.0F - up) + 0.16F * hit, -0.52F - 0.16F * hit + step * 0.10F * (1.0F - hit));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(38.0F - 62.0F * hit + swing * 34.0F * hit + step * 14.0F));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (4.0F + 10.0F * hit)));
                float size = shape.kind() == Beast.Kind.MOUSE ? 1.3F : shape.kind() == Beast.Kind.DOG ? 0.95F : 1.0F;
                matrices.scale(size, -size, -size);
                leg.setPivot(0.0F, -5.0F, 0.0F);
                leg.setAngles(0.0F, 0.0F, 0.0F);
                leg.visible = true;
                leg.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(fur)), light, OverlayTexture.DEFAULT_UV);
                matrices.pop();
            }
        }
        if (shape.key()) {
            matrices.push();
            float sway = MathHelper.sin((p.age + delta) * 0.11F) * 3.0F + MathHelper.sin(walk * (float)Math.PI) * go * 9.0F;
            matrices.translate(0.02F, -0.235F - down * 0.05F, -0.42F);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-86.0F + sway));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(14.0F));
            matrices.scale(0.30F, 0.30F, 0.30F);
            MinecraftClient.getInstance().getItemRenderer().renderItem(new ItemStack(WakingThings.KEY), ModelTransformationMode.FIXED, light, OverlayTexture.DEFAULT_UV, matrices, consumers, p.getWorld(), 0);
            matrices.pop();
        }
    }

    private static Identifier fur(Beast.Shape shape, ClientPlayerEntity p) {
        Entity s = standIn(p);
        return s instanceof CatEntity c ? c.getTexture() : shape.kind() == Beast.Kind.DOG ? new Identifier("textures/entity/wolf/wolf_tame.png") : MouseRenderer.FUR;
    }

    private static ModelPart leg(Beast.Kind kind, boolean right) {
        var loader = MinecraftClient.getInstance().getEntityModelLoader();
        String name = right ? "right_front_leg" : "left_front_leg";
        return switch (kind) {
            case CAT -> (cat == null ? cat = loader.getModelPart(EntityModelLayers.CAT) : cat).getChild(name);
            case DOG -> (wolf == null ? wolf = loader.getModelPart(EntityModelLayers.WOLF) : wolf).getChild(name);
            case MOUSE -> MouseModel.paw(mouse == null ? mouse = loader.getModelPart(MouseModel.LAYER) : mouse, right);
            case PARROT -> null;
        };
    }

    // ------------------------------------------------------------------------------------------------ what one does

    /** One has struck out with a paw, or called. */
    public static void does(boolean paw) {
        if (ClientPlayNetworking.canSend(WakingNet.BEAST_DOES)) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeBoolean(paw);
            ClientPlayNetworking.send(WakingNet.BEAST_DOES, buf);
        }
    }
}
