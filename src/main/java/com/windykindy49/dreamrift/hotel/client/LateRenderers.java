package com.windykindy49.dreamrift.hotel.client;

import com.mojang.authlib.GameProfile;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.render.Veil;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.Trace;
import com.windykindy49.dreamrift.hotel.entity.BillEntity;
import com.windykindy49.dreamrift.hotel.entity.ClockHandEntity;
import com.windykindy49.dreamrift.hotel.entity.EchoEntity;
import com.windykindy49.dreamrift.hotel.entity.LuggageCartEntity;
import com.windykindy49.dreamrift.hotel.entity.ManagerEntity;
import com.windykindy49.dreamrift.hotel.entity.ServiceDoorEntity;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** How those above the sixtieth number are drawn: oneself, once more; the manager and what he throws; the great hand; a cart of one's own; a door that stands where there is none. */
public final class LateRenderers {
    private static final int FULL = 15728880;

    private LateRenderers() {
    }

    private static Identifier skin(String name) {
        return Dreamrift.id("textures/entity/" + name + ".png");
    }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(LateModels.Manager.LAYER, LateModels.Manager::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(LateModels.Hand.LAYER, LateModels.Hand::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(LateModels.Trolley.LAYER, LateModels.Trolley::texturedModelData);
        EntityRendererRegistry.register(HotelEntities.ECHO, Echo::new);
        EntityRendererRegistry.register(HotelEntities.MANAGER, Manager::new);
        EntityRendererRegistry.register(HotelEntities.BILL, Bill::new);
        EntityRendererRegistry.register(HotelEntities.CLOCK_HAND, Hand::new);
        EntityRendererRegistry.register(HotelEntities.LUGGAGE_CART, Cart::new);
        EntityRendererRegistry.register(HotelEntities.SERVICE_DOOR, Door::new);
    }

    /** One corner of a flat picture. */
    private static void corner(VertexConsumer to, MatrixStack.Entry m, float x, float y, float z, float u, float v, int light, float r, float g, float b, float a) {
        to.vertex(m.getPositionMatrix(), x, y, z).color(r, g, b, a).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(m.getNormalMatrix(), 0.0F, 1.0F, 0.0F).next();
    }

    // ------------------------------------------------------------------------------------------------ somebody seen through a colour

    /** Whatever is drawn into it is drawn in another colour, and so that one can see through it: skin, clothes, armour and what is held alike. */
    static final class Tint implements VertexConsumerProvider {
        private static final Pattern PICTURE = Pattern.compile("texture\\[Optional\\[([a-z0-9_.-]+:[a-z0-9/._-]+)\\]");
        private static final Map<RenderLayer, RenderLayer> SEEN_THROUGH = new IdentityHashMap<>();
        private final VertexConsumerProvider to;
        private final float r, g, b, a;

        Tint(VertexConsumerProvider to, float r, float g, float b, float a) {
            this.to = to;
            this.r = r;
            this.g = g;
            this.b = b;
            this.a = a;
        }

        /** The layer with the same picture that lets through what is behind it; null for the shimmer of what is enchanted, which has no form of its own. */
        private static RenderLayer through(RenderLayer layer) {
            if (SEEN_THROUGH.size() > 400) {
                SEEN_THROUGH.clear();
            }
            return SEEN_THROUGH.computeIfAbsent(layer, l -> {
                String s = l.toString();
                if (s.contains("glint")) {
                    return null;
                }
                Matcher m = PICTURE.matcher(s);
                return m.find() ? RenderLayer.getEntityTranslucent(new Identifier(m.group(1))) : l;
            });
        }

        @Override
        public VertexConsumer getBuffer(RenderLayer layer) {
            RenderLayer through = through(layer);
            return through == null ? NOTHING : new Dyed(this.to.getBuffer(through), this.r, this.g, this.b, this.a);
        }
    }

    private static final VertexConsumer NOTHING = new Dyed(null, 0.0F, 0.0F, 0.0F, 0.0F);

    private record Dyed(VertexConsumer to, float r, float g, float b, float a) implements VertexConsumer {
        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            if (this.to != null) {
                this.to.vertex(x, y, z);
            }
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            if (this.to != null) {
                this.to.color((int)(red * this.r), (int)(green * this.g), (int)(blue * this.b), (int)(alpha * this.a));
            }
            return this;
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            if (this.to != null) {
                this.to.texture(u, v);
            }
            return this;
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            if (this.to != null) {
                this.to.overlay(u, v);
            }
            return this;
        }

        @Override
        public VertexConsumer light(int u, int v) {
            if (this.to != null) {
                this.to.light(u, v);
            }
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            if (this.to != null) {
                this.to.normal(x, y, z);
            }
            return this;
        }

        @Override
        public void next() {
            if (this.to != null) {
                this.to.next();
            }
        }

        @Override
        public void fixedColor(int red, int green, int blue, int alpha) {
        }

        @Override
        public void unfixColor() {
        }
    }

    // ------------------------------------------------------------------------------------------------ the echo

    /** Somebody drawn once more, as they were: with their face, in their clothes, with what they had in their hand. */
    public static final class Echo extends EntityRenderer<EchoEntity> {
        /** The colour of each of the four manners, how much of it there is to be seen, and how bright it is by itself, from 0 to 15. */
        private static final float[][] MANNER = {{0.74F, 0.62F, 1.0F, 0.66F, 9.0F}, {0.05F, 0.04F, 0.09F, 0.93F, 0.0F}, {1.0F, 0.86F, 0.74F, 0.44F, 7.0F}, {1.0F, 1.0F, 1.0F, 1.0F, 0.0F}};
        private final Map<EchoEntity, Likeness> all = new WeakHashMap<>();

        public Echo(EntityRendererFactory.Context context) {
            super(context);
            this.shadowRadius = 0.0F;
        }

        @Override
        public Identifier getTexture(EchoEntity e) {
            return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
        }

        /** A likeness of a player that is in no world, and over whose head no name is written. */
        private static final class Likeness extends OtherClientPlayerEntity {
            private static final Team NAMELESS = new Team(new Scoreboard(), "dreamrift_echo");
            boolean sits;

            static {
                NAMELESS.setNameTagVisibilityRule(AbstractTeam.VisibilityRule.NEVER);
            }

            Likeness(ClientWorld world, GameProfile profile) {
                super(world, profile);
            }

            @Override
            public AbstractTeam getScoreboardTeam() {
                return NAMELESS;
            }

            @Override
            public boolean hasVehicle() {
                return this.sits;
            }

            @Override
            public boolean isInvisibleTo(PlayerEntity player) {
                return false;
            }

            /** (of whoever only looks on by now nothing but the head is drawn; what they were ten seconds ago had a body) */
            @Override
            public boolean isSpectator() {
                return false;
            }

            void parts(PlayerEntity of) {
                this.dataTracker.set(PLAYER_MODEL_PARTS, of.getDataTracker().get(PLAYER_MODEL_PARTS));
            }
        }

        @Override
        public void render(EchoEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            this.shadowRadius = e.style() == EchoEntity.SELF && !e.bare() && !e.is(Trace.LIES) ? 0.5F : 0.0F;
            if (e.owner() == null || !(e.getWorld() instanceof ClientWorld world) || !(world.getPlayerByUuid(e.owner()) instanceof AbstractClientPlayerEntity o)) {
                return;
            }
            Likeness l = this.all.get(e);
            if (l == null || !l.getUuid().equals(o.getUuid()) || l.getWorld() != world) {
                l = new Likeness(world, o.getGameProfile());
                l.bodyYaw = l.prevBodyYaw = l.headYaw = l.prevHeadYaw = e.getYaw();
                this.all.put(e, l);
            }
            if (l.age != e.age) {
                l.age = e.age;
                for (EquipmentSlot s : EquipmentSlot.values()) {
                    l.equipStack(s, o.getEquippedStack(s));
                }
                l.setMainArm(o.getMainArm());
                l.parts(o);
                if (e.style() != EchoEntity.SELF) {
                    l.equipStack(EquipmentSlot.MAINHAND, e.held());
                }
                l.sits = e.is(Trace.SITS) && !e.is(Trace.LIES);
                l.setPose(e.is(Trace.LIES) ? EntityPose.SLEEPING : e.is(Trace.SNEAKS) ? EntityPose.CROUCHING : EntityPose.STANDING);
                double dx = e.getX() - e.prevX, dz = e.getZ() - e.prevZ;
                float pace = (float)Math.sqrt(dx * dx + dz * dz);
                l.limbAnimator.updateLimbs(l.sits ? 0.0F : Math.min(1.0F, pace * 4.0F), 0.4F);
                l.prevBodyYaw = l.bodyYaw;
                l.prevHeadYaw = l.headYaw;
                l.prevPitch = l.getPitch();
                l.headYaw = l.prevHeadYaw + MathHelper.wrapDegrees(e.getYaw() - l.prevHeadYaw);
                // the body follows the feet, and where they stand still the head, as with everybody
                float to = pace > 0.03F ? (float)(MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F : e.getYaw();
                to = Math.abs(MathHelper.wrapDegrees(to - e.getYaw())) > 100.0F ? to + 180.0F : to;
                l.bodyYaw = l.prevBodyYaw + (l.sits || l.isInPose(EntityPose.SLEEPING) ? MathHelper.wrapDegrees(e.getYaw() - l.prevBodyYaw) : MathHelper.wrapDegrees(to - l.prevBodyYaw) * 0.35F);
                float off = MathHelper.wrapDegrees(l.headYaw - l.bodyYaw);
                if (Math.abs(off) > 55.0F) {
                    l.bodyYaw += off - Math.signum(off) * 55.0F;
                }
                l.setPitch(e.getPitch());
                l.setYaw(l.headYaw);
                l.prevYaw = l.prevHeadYaw;
            }
            l.setPos(e.getX(), e.getY(), e.getZ());
            float swing = e.swing + delta;
            l.handSwinging = swing < 6.0F;
            l.handSwingProgress = l.lastHandSwingProgress = swing < 6.0F ? swing / 6.0F : 0.0F;
            l.preferredHand = net.minecraft.util.Hand.MAIN_HAND;
            float[] c = MANNER[MathHelper.clamp(e.style(), 0, 3)];
            float there = MathHelper.lerp(delta, e.shownBefore, e.shown);
            // an echo is never quite even: it thins and thickens as breath does on a pane
            float a = c[3] * there * (e.style() == EchoEntity.ECHO || e.style() == EchoEntity.PAST ? 0.88F + 0.12F * MathHelper.sin((e.age + delta) * 0.23F) : 1.0F)
                * (e.style() == EchoEntity.SELF ? 1.0F : this.apart(e, delta));
            if (a <= 0.01F) {
                return;
            }
            int lit = Math.max(light & 0xFFFF, (int)c[4] << 4) | light & 0xFFFF0000;
            m.push();
            if (l.isInSneakingPose()) {
                m.translate(0.0, -0.125, 0.0);
            }
            EntityRenderer<? super AbstractClientPlayerEntity> by = this.dispatcher.getRenderer((AbstractClientPlayerEntity)l);
            if (a > 0.995F) {
                by.render(l, l.headYaw, delta, m, consumers, lit);
            } else {
                Likeness who = l;
                Veil.draw(o.getSkinTexture(), consumers, to -> by.render(who, who.headYaw, delta, m, new Tint(to, c[0], c[1], c[2], a), lit));
            }
            if (e.style() == EchoEntity.SHADE && by instanceof PlayerEntityRenderer p) {
                eyes(p, l, delta, m, consumers, there);
            }
            m.pop();
        }

        /** Put back in time one stands in the very place where one's echo sets out: whose eyes are inside its head does not see it from within. 0 there, 1 a step away. */
        private float apart(EchoEntity e, float delta) {
            net.minecraft.util.math.Vec3d eye = this.dispatcher.camera.getPos(), at = e.getLerpedPos(delta);
            double up = eye.y - at.y;
            return up < -0.4 || up > 2.4 ? 1.0F : MathHelper.clamp((float)(Math.hypot(eye.x - at.x, eye.z - at.z) - 0.55) / 0.65F, 0.0F, 1.0F);
        }

        /** A shade has nothing but two eyes. */
        private static void eyes(PlayerEntityRenderer by, Likeness l, float delta, MatrixStack m, VertexConsumerProvider consumers, float there) {
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - MathHelper.lerpAngleDegrees(delta, l.prevBodyYaw, l.bodyYaw)));
            m.scale(-0.9375F, -0.9375F, 0.9375F);
            m.translate(0.0F, -1.501F, 0.0F);
            by.getModel().getHead().rotate(m);
            VertexConsumer to = consumers.getBuffer(RenderLayer.getEyes(new Identifier("textures/misc/white.png")));
            float z = -4.6F / 16.0F;
            for (int s = -1; s <= 1; s += 2) {
                float x0 = (s * 2.0F - 0.9F) / 16.0F, x1 = (s * 2.0F + 0.9F) / 16.0F, y0 = -4.4F / 16.0F, y1 = -3.5F / 16.0F;
                corner(to, m.peek(), x0, y1, z, 0.0F, 1.0F, FULL, there, there, there, 1.0F);
                corner(to, m.peek(), x1, y1, z, 1.0F, 1.0F, FULL, there, there, there, 1.0F);
                corner(to, m.peek(), x1, y0, z, 1.0F, 0.0F, FULL, there, there, there, 1.0F);
                corner(to, m.peek(), x0, y0, z, 0.0F, 0.0F, FULL, there, there, there, 1.0F);
            }
            m.pop();
        }
    }

    // ------------------------------------------------------------------------------------------------ Mr Thirteen

    public static final class Manager extends MobEntityRenderer<ManagerEntity, LateModels.Manager> {
        private static final Identifier SKIN = skin("hotel_manager"), DIAL = skin("hotel_ghost_dial"), DIGITS = Dreamrift.id("textures/gui/hotel_digits.png");
        private static final RenderLayer[] EYES = {RenderLayer.getEyes(skin("hotel_manager_eyes_0")), RenderLayer.getEyes(skin("hotel_manager_eyes_1")), RenderLayer.getEyes(skin("hotel_manager_eyes_2"))};
        private static final RenderLayer CHEST = RenderLayer.getEyes(skin("hotel_manager_chest")), CANE = RenderLayer.getEyes(skin("hotel_manager_cane"));

        public Manager(EntityRendererFactory.Context context) {
            super(context, new LateModels.Manager(context.getPart(LateModels.Manager.LAYER)), 1.15F);
            this.addFeature(new FeatureRenderer<>(this) {
                @Override
                public void render(MatrixStack m, VertexConsumerProvider consumers, int light, ManagerEntity e, float limbAngle, float limbDistance, float delta, float age, float headYaw, float headPitch) {
                    shines(this.getContextModel(), m, consumers, e, e.actAge + delta, age);
                }
            });
        }

        @Override
        public Identifier getTexture(ManagerEntity e) {
            return SKIN;
        }

        /** There is a small lamp in his case, as there is in every good clock; in the dark it is all there is of him. */
        @Override
        protected int getBlockLight(ManagerEntity e, net.minecraft.util.math.BlockPos pos) {
            int light = super.getBlockLight(e, pos);
            return Math.max(light, light > 3 ? 12 : 7);
        }

        /** In a clock's house nobody writes a name over a clock. */
        @Override
        protected boolean hasLabel(ManagerEntity e) {
            return false;
        }

        @Override
        protected float getLyingAngle(ManagerEntity e) {
            return 0.0F;
        }

        /** In the glass he is the other way round, dial and all; and there is a shimmer over him that he himself has not. */
        @Override
        protected void setupTransforms(ManagerEntity e, MatrixStack m, float age, float bodyYaw, float delta) {
            super.setupTransforms(e, m, age, bodyYaw, delta);
            if (e.glass()) {
                m.scale(-1.0F, 1.0F, 1.0F);
            }
        }

        @Override
        public void render(ManagerEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            this.shadowRadius = e.glass() ? 0.0F : 1.15F;
            super.render(e, yaw, delta, m, e.glass() ? new Tint(consumers, 0.80F, 0.88F, 1.0F, 0.84F) : consumers, light);
            int act = e.seen();
            float t = e.actAge + delta;
            if (act == ManagerEntity.WINDS) {
                back(e, t, LateModels.in(t, 2.0F, 12.0F), m, consumers);
            } else if (e.back()) {
                back(e, (e.age + delta) * 1.5F, 0.35F, m, consumers);
            }
        }

        /** When time is put back a dial stands behind him, as large as a room, and goes the wrong way. */
        private static void back(ManagerEntity e, float t, float how, MatrixStack m, VertexConsumerProvider consumers) {
            m.push();
            m.translate(0.0F, 3.0F, 0.0F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - e.bodyYaw));
            m.translate(0.0F, 0.0F, 1.1F);
            VertexConsumer to = consumers.getBuffer(RenderLayer.getEyes(DIAL));
            float size = 2.2F + 1.2F * how;
            for (int i = 0; i < 2; i++) {
                // two rings, one within the other
                m.push();
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((i == 0 ? 1.0F : -0.55F) * (t * 4.0F + t * t * 0.12F)));
                float s = size * (i == 0 ? 1.0F : 0.62F), l = how * (i == 0 ? 0.85F : 0.6F), z = i * 0.03F;
                corner(to, m.peek(), -s, -s, z, 0.0F, 1.0F, FULL, l * 0.86F, l * 0.62F, l, 1.0F);
                corner(to, m.peek(), s, -s, z, 1.0F, 1.0F, FULL, l * 0.86F, l * 0.62F, l, 1.0F);
                corner(to, m.peek(), s, s, z, 1.0F, 0.0F, FULL, l * 0.86F, l * 0.62F, l, 1.0F);
                corner(to, m.peek(), -s, s, z, 0.0F, 0.0F, FULL, l * 0.86F, l * 0.62F, l, 1.0F);
                m.pop();
            }
            m.pop();
        }

        private static void shines(LateModels.Manager model, MatrixStack m, VertexConsumerProvider consumers, ManagerEntity e, float t, float age) {
            int act = e.seen(), none = OverlayTexture.DEFAULT_UV;
            float eyes = act == ManagerEntity.CLOCK ? 0.0F : act == ManagerEntity.BOWS ? LateModels.in(t, 1.0F, 7.0F) : act == ManagerEntity.OPEN ? 0.45F : act == ManagerEntity.STOPS ? 1.0F - LateModels.in(t, 6.0F, 34.0F) : 1.0F;
            if (eyes > 0.01F) {
                model.render(m, consumers.getBuffer(EYES[MathHelper.clamp(act == ManagerEntity.STOPS ? 0 : e.stage(), 0, 2)]), FULL, none, eyes, eyes, eyes, 1.0F);
            }
            // what is behind the glass: a glimmer as long as the door is shut, and broad daylight when it is open. Whoever looks for where to strike has only to look for the light
            float chest = act == ManagerEntity.CLOCK ? 0.10F : act == ManagerEntity.OPEN ? 0.80F + 0.20F * MathHelper.sin(t * 0.63F) : act == ManagerEntity.RISES ? 0.8F * (1.0F - LateModels.in(t, 1.0F, 7.0F)) + 0.14F
                : act == ManagerEntity.STOPS ? 0.8F * (1.0F - LateModels.in(t, 0.0F, 40.0F)) : 0.14F + (e.knockAge < 8 ? 0.30F * e.knocks() * (1.0F - e.knockAge / 8.0F) : 0.0F);
            if (chest > 0.01F) {
                model.render(m, consumers.getBuffer(CHEST), FULL, none, chest, chest, chest, 1.0F);
            }
            // the long hand shines for as long as it is raised, and most of all before it comes down
            float cane = act == ManagerEntity.SWEEPS ? LateModels.over(t, 2.0F, 13.0F, 18.0F, 24.0F) : act == ManagerEntity.STAMPS ? LateModels.over(t, 2.0F, 14.0F, 20.0F, 27.0F) : e.stage() == 2 && act == ManagerEntity.COUNTS ? 0.35F : 0.0F;
            if (cane > 0.01F) {
                model.render(m, consumers.getBuffer(CANE), FULL, none, cane, cane, cane, 1.0F);
            }
            // how late it is, in the little window: thirteen, and in the last hour what is left of it
            if (act != ManagerEntity.CLOCK) {
                m.push();
                model.getPart().rotate(m);
                model.body().rotate(m);
                model.hood().rotate(m);
                m.translate(0.0F, -6.9F / 16.0F, -8.47F / 16.0F);
                m.scale(1.0F, -1.0F, 1.0F);
                int left = e.count() < 0 ? 13 : e.count();
                float shake = e.count() >= 0 && e.count() < 4 ? MathHelper.sin(age * 2.7F) * 0.006F : 0.0F;
                m.translate(shake, 0.0F, 0.0F);
                digits(Integer.toString(left), m, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(DIGITS)));
                m.pop();
            }
        }

        /** Red figures, half a texel to a pixel. Whoever looks at him has his left on their right. */
        private static void digits(String s, MatrixStack m, VertexConsumer to) {
            int n = s.length();
            float px = 0.30F / 16.0F, wide = (n * 6 - 1) * px;
            for (int i = 0; i < n; i++) {
                int d = s.charAt(i) - '0';
                float x0 = -wide / 2.0F + i * 6 * px, x1 = x0 + 5 * px, y0 = -4.5F * px, y1 = 4.5F * px, u0 = (d * 8 + 1) / 128.0F, u1 = (d * 8 + 6) / 128.0F, v0 = 10.0F / 32.0F, v1 = 19.0F / 32.0F;
                corner(to, m.peek(), x0, y0, 0.0F, u0, v1, FULL, 1.0F, 0.12F, 0.12F, 1.0F);
                corner(to, m.peek(), x1, y0, 0.0F, u1, v1, FULL, 1.0F, 0.12F, 0.12F, 1.0F);
                corner(to, m.peek(), x1, y1, 0.0F, u1, v0, FULL, 1.0F, 0.12F, 0.12F, 1.0F);
                corner(to, m.peek(), x0, y1, 0.0F, u0, v0, FULL, 1.0F, 0.12F, 0.12F, 1.0F);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ what he throws, and what goes round in the floor

    /** A sheet of paper with sums on it, spinning so fast that its edge is all one has to fear. */
    public static final class Bill extends EntityRenderer<BillEntity> {
        private static final Identifier SKIN = skin("hotel_bill");

        public Bill(EntityRendererFactory.Context context) {
            super(context);
            this.shadowRadius = 0.18F;
            this.shadowOpacity = 0.6F;
        }

        @Override
        public Identifier getTexture(BillEntity e) {
            return SKIN;
        }

        @Override
        public void render(BillEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            float t = e.age + delta;
            m.push();
            m.translate(0.0F, 0.2F, 0.0F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-e.getYaw()));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(14.0F * MathHelper.sin(t * 0.5F + e.getId())));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 47.0F));
            VertexConsumer to = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN));
            int lit = Math.max(light & 0xFFFF, 10 << 4) | light & 0xFFFF0000;
            float w = 0.30F, h = 0.42F;
            // (a little bent, as paper is)
            for (int i = 0; i < 2; i++) {
                float z0 = i == 0 ? -h : 0.0F, z1 = i == 0 ? 0.0F : h, y0 = i == 0 ? 0.05F : 0.0F, y1 = i == 0 ? 0.0F : 0.05F, v0 = i * 0.5F, v1 = v0 + 0.5F;
                corner(to, m.peek(), -w, y0, z0, 0.0F, v0, lit, 1.0F, 1.0F, 1.0F, 1.0F);
                corner(to, m.peek(), w, y0, z0, 1.0F, v0, lit, 1.0F, 1.0F, 1.0F, 1.0F);
                corner(to, m.peek(), w, y1, z1, 1.0F, v1, lit, 1.0F, 1.0F, 1.0F, 1.0F);
                corner(to, m.peek(), -w, y1, z1, 0.0F, v1, lit, 1.0F, 1.0F, 1.0F, 1.0F);
            }
            m.pop();
            super.render(e, yaw, delta, m, consumers, light);
        }
    }

    public static final class Hand extends EntityRenderer<ClockHandEntity> {
        private static final Identifier SKIN = skin("hotel_clock_hand");
        private static final RenderLayer LIGHT = RenderLayer.getEyes(skin("hotel_clock_hand_light"));
        private final LateModels.Hand model;

        public Hand(EntityRendererFactory.Context context) {
            super(context);
            this.shadowRadius = 0.0F;
            this.model = new LateModels.Hand(context.getPart(LateModels.Hand.LAYER));
        }

        @Override
        public Identifier getTexture(ClockHandEntity e) {
            return SKIN;
        }

        @Override
        public void render(ClockHandEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            float up = LateModels.soft(MathHelper.lerp(delta, e.upBefore, e.up)), at = MathHelper.lerpAngleDegrees(delta, e.angleBefore, e.angle);
            m.push();
            m.translate(0.0F, -0.35F + 0.72F * up, 0.0F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-at));
            m.scale(-1.0F, -1.0F, 1.0F);
            this.model.render(m, consumers.getBuffer(this.model.getLayer(SKIN)), Math.max(light & 0xFFFF, 9 << 4) | light & 0xFFFF0000, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
            float l = up * (0.75F + 0.25F * MathHelper.sin((e.age + delta) * 0.31F));
            this.model.render(m, consumers.getBuffer(LIGHT), FULL, OverlayTexture.DEFAULT_UV, l, l, l, 1.0F);
            m.pop();
        }
    }

    // ------------------------------------------------------------------------------------------------ a cart to keep

    public static final class Cart extends EntityRenderer<LuggageCartEntity> {
        static final Identifier SKIN = skin("hotel_luggage_cart");
        private final LateModels.Trolley model;

        public Cart(EntityRendererFactory.Context context) {
            super(context);
            this.shadowRadius = 0.75F;
            this.model = new LateModels.Trolley(context.getPart(LateModels.Trolley.LAYER));
        }

        @Override
        public Identifier getTexture(LuggageCartEntity e) {
            return SKIN;
        }

        @Override
        public void render(LuggageCartEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            float shake = Math.max(0.0F, e.shakes() - delta);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(shake * 1.7F) * shake * 0.5F));
            m.scale(-1.0F, -1.0F, 1.0F);
            m.translate(0.0F, -1.501F, 0.0F);
            // (whoever it takes along sits where the cases would stand)
            this.model.holds(e.hasPassengers() ? 0 : e.load(), MathHelper.lerp(delta, e.rollBefore, e.roll), shake);
            this.model.render(m, consumers.getBuffer(this.model.getLayer(SKIN)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
            m.pop();
            super.render(e, yaw, delta, m, consumers, light);
        }
    }

    // ------------------------------------------------------------------------------------------------ a door that is no block

    /** A door of the house with its frame, where there is no wall for it. It is there from the middle outwards, and goes the same way; behind it is the passage of the staff. */
    public static final class Door extends EntityRenderer<ServiceDoorEntity> {
        private static final Identifier FRAME = skin("hotel_service_frame"), BEHIND = skin("hotel_service_passage");
        private static final float P = 1.0F / 16.0F;

        public Door(EntityRendererFactory.Context context) {
            super(context);
            this.shadowRadius = 0.0F;
        }

        @Override
        public Identifier getTexture(ServiceDoorEntity e) {
            return FRAME;
        }

        @Override
        public void render(ServiceDoorEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
            float there = LateModels.soft(MathHelper.lerp(delta, e.thereBefore, e.there)), swung = MathHelper.lerp(delta, e.swungBefore, e.swung);
            if (there < 0.01F) {
                return;
            }
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
            m.scale(there, 0.2F + 0.8F * there, there);
            m.translate(-0.5F, 0.0F, -0.5F);
            int lit = Math.max(light & 0xFFFF, 7 << 4) | light & 0xFFFF0000;
            frame(m, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(FRAME)), lit);
            passage(m, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(BEHIND)), swung);
            leaf(e, swung, m, consumers, lit);
            m.pop();
        }

        /** Two posts, a lintel and a threshold of the wood of the house, two pixels deeper than the leaf. */
        private static void frame(MatrixStack m, VertexConsumer to, int light) {
            box(m, to, -2.0F * P, 0.0F, 5.0F * P, 0.0F, 34.0F * P, 11.0F * P, 0.0F, light);
            box(m, to, 1.0F, 0.0F, 5.0F * P, 1.0F + 2.0F * P, 34.0F * P, 11.0F * P, 0.0F, light);
            box(m, to, 0.0F, 2.0F, 5.0F * P, 1.0F, 34.0F * P, 11.0F * P, 0.5F, light);
        }

        private static void box(MatrixStack m, VertexConsumer to, float x0, float y0, float z0, float x1, float y1, float z1, float u, int light) {
            MatrixStack.Entry p = m.peek();
            float w = (x1 - x0) * 0.5F, h = (y1 - y0) * 0.5F * (32.0F / 34.0F), d = (z1 - z0) * 0.5F;
            for (float z : new float[]{z0, z1}) {
                float l = z == z0 ? 1.0F : 0.82F;
                corner(to, p, x0, y0, z, u, h, light, l, l, l, 1.0F);
                corner(to, p, x1, y0, z, u + w, h, light, l, l, l, 1.0F);
                corner(to, p, x1, y1, z, u + w, 0.0F, light, l, l, l, 1.0F);
                corner(to, p, x0, y1, z, u, 0.0F, light, l, l, l, 1.0F);
            }
            for (float x : new float[]{x0, x1}) {
                corner(to, p, x, y0, z0, u, h, light, 0.7F, 0.7F, 0.7F, 1.0F);
                corner(to, p, x, y0, z1, u + d, h, light, 0.7F, 0.7F, 0.7F, 1.0F);
                corner(to, p, x, y1, z1, u + d, 0.0F, light, 0.7F, 0.7F, 0.7F, 1.0F);
                corner(to, p, x, y1, z0, u, 0.0F, light, 0.7F, 0.7F, 0.7F, 1.0F);
            }
            for (float y : new float[]{y0, y1}) {
                float l = y == y1 ? 1.1F : 0.5F;
                corner(to, p, x0, y, z0, u, 0.0F, light, Math.min(1.0F, l), Math.min(1.0F, l), Math.min(1.0F, l), 1.0F);
                corner(to, p, x1, y, z0, u + w, 0.0F, light, Math.min(1.0F, l), Math.min(1.0F, l), Math.min(1.0F, l), 1.0F);
                corner(to, p, x1, y, z1, u + w, d, light, Math.min(1.0F, l), Math.min(1.0F, l), Math.min(1.0F, l), 1.0F);
                corner(to, p, x0, y, z1, u, d, light, Math.min(1.0F, l), Math.min(1.0F, l), Math.min(1.0F, l), 1.0F);
            }
        }

        /** What one sees through it: pipes, a lamp in a cage, a lift far off. A picture on the threshold; from behind there is only its back. */
        private static void passage(MatrixStack m, VertexConsumer to, float swung) {
            if (swung < 0.02F) {
                return;
            }
            MatrixStack.Entry p = m.peek();
            float z = 0.5F, l = Math.min(1.0F, swung * 1.4F);
            corner(to, p, 0.0F, 0.0F, z, 1.0F, 1.0F, FULL, l, l, l, 1.0F);
            corner(to, p, 1.0F, 0.0F, z, 0.0F, 1.0F, FULL, l, l, l, 1.0F);
            corner(to, p, 1.0F, 2.0F, z, 0.0F, 0.0F, FULL, l, l, l, 1.0F);
            corner(to, p, 0.0F, 2.0F, z, 1.0F, 0.0F, FULL, l, l, l, 1.0F);
        }

        private static void leaf(ServiceDoorEntity e, float swung, MatrixStack m, VertexConsumerProvider consumers, int light) {
            MinecraftClient client = MinecraftClient.getInstance();
            BlockState st = HotelBlocks.DOOR_NAVY.getDefaultState().with(DoorBlock.FACING, Direction.EAST).with(DoorBlock.HINGE, DoorHinge.LEFT).with(DoorBlock.OPEN, false).with(DoorBlock.POWERED, false);
            m.push();
            // the leaf of a door that looks east, turned to where one stands before it
            m.translate(0.5F, 0.0F, 0.5F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
            m.translate(-0.5F + 6.0F * P, 0.0F, -0.5F);
            m.translate(1.5F * P, 0.0F, 1.5F * P);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(100.0F * swung));
            m.translate(-1.5F * P, 0.0F, -1.5F * P);
            for (DoubleBlockHalf half : DoubleBlockHalf.values()) {
                BlockState s = st.with(DoorBlock.HALF, half);
                m.push();
                m.translate(0.0F, half == DoubleBlockHalf.UPPER ? 1.0F : 0.0F, 0.0F);
                client.getBlockRenderManager().getModelRenderer().render(m.peek(), consumers.getBuffer(RenderLayer.getEntityCutout(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE)), s, client.getBlockRenderManager().getModel(s), 1.0F, 1.0F, 1.0F, light, OverlayTexture.DEFAULT_UV);
                m.pop();
            }
            if (!e.number().isEmpty()) {
                m.push();
                HotelBlockRenderers.face(m, Direction.WEST);
                HotelBlockRenderers.plate(e.number(), m, consumers, light, OverlayTexture.DEFAULT_UV);
                m.pop();
            }
            m.pop();
        }
    }
}
