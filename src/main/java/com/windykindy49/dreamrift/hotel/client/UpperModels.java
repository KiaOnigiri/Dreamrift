package com.windykindy49.dreamrift.hotel.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.entity.MatronEntity;
import com.windykindy49.dreamrift.hotel.entity.OversleeperEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

/** Those one meets above the twentieth number: how they are built, and how each of them moves. */
public final class UpperModels {
    private static final float DEG = 0.017453292F, PI = 3.1415927F;
    private static final String[] SIDES = {"left", "right"};

    private UpperModels() {
    }

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(Dreamrift.id(name), "main");
    }

    static float soft(float f) {
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    /** Up within so many ticks, held, and down again within so many before the end. */
    static float rise(float t, float up, float end, float down) {
        return soft(t / up) * (1.0F - soft((t - end + down) / down));
    }

    private static void turn(ModelPart p, float pitch, float yaw, float roll) {
        p.pitch = pitch;
        p.yaw = yaw;
        p.roll = roll;
    }

    /** Moves a part so much of the way to another posture. */
    private static void to(ModelPart p, float how, float pitch, float yaw, float roll) {
        p.pitch = MathHelper.lerp(how, p.pitch, pitch);
        p.yaw = MathHelper.lerp(how, p.yaw, yaw);
        p.roll = MathHelper.lerp(how, p.roll, roll);
    }

    // ------------------------------------------------------------------------------------------------ the Matron

    /** Nearly three blocks of wet linen on nothing in particular: a pillowcase tied at the neck, a bent back, arms to the floor, the keys. She has no feet; the sheets about her come after her. */
    public static final class Matron extends SinglePartEntityModel<MatronEntity> {
        public static final EntityModelLayer LAYER = layer("hotel_matron");
        private final ModelPart root, skirt, train, apron, keys, torso, neck, head, gasp, stack;
        private final ModelPart[] corner = new ModelPart[2], arm = new ModelPart[2], fore = new ModelPart[2], hand = new ModelPart[2];
        private final ModelPart[][] finger = new ModelPart[2][3];

        public Matron(ModelPart part) {
            this.root = part.getChild("root");
            this.skirt = this.root.getChild("skirt");
            this.train = this.skirt.getChild("train");
            this.apron = this.skirt.getChild("apron");
            this.keys = this.skirt.getChild("keys");
            this.torso = this.root.getChild("torso");
            this.neck = this.torso.getChild("neck");
            this.head = this.neck.getChild("head");
            this.gasp = this.head.getChild("gasp");
            for (int s = 0; s < 2; s++) {
                this.corner[s] = this.head.getChild(SIDES[s] + "_corner");
                this.arm[s] = this.torso.getChild(SIDES[s] + "_arm");
                this.fore[s] = this.arm[s].getChild(SIDES[s] + "_fore");
                this.hand[s] = this.fore[s].getChild(SIDES[s] + "_hand");
                for (int i = 0; i < 3; i++) {
                    this.finger[s][i] = this.hand[s].getChild(SIDES[s] + "_finger" + i);
                }
            }
            this.stack = this.fore[0].getChild("stack");
        }

        public static TexturedModelData texturedModelData() {
            return HotelForms.matron();
        }

        @Override
        public ModelPart getPart() {
            return this.root;
        }

        @Override
        public void setAngles(MatronEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            int state = e == null ? MatronEntity.WALKS : e.state();
            float t = e == null ? 0.0F : e.stateAge + (age - MathHelper.floor(age));
            float go = MathHelper.clamp(limbDistance * 1.6F, 0.0F, 1.0F), breath = MathHelper.sin(age * 0.045F);
            // she glides; what she wears comes after
            this.root.pivotY += MathHelper.sin(age * 0.09F) * 0.25F;
            this.skirt.pitch = go * 0.16F;
            this.skirt.roll = MathHelper.sin(age * 0.05F) * 0.02F;
            this.train.pitch += MathHelper.sin(age * 0.11F + 1.3F) * 0.04F + go * (0.40F + MathHelper.sin(limbAngle * 0.7F + 1.0F) * 0.09F);
            for (int s = 0; s < 2; s++) {
                float w = s == 0 ? 1.0F : -1.0F;
                this.corner[s].roll += w * (MathHelper.sin(age * 0.07F + s * 2.0F) * 0.07F + 0.02F);
                this.corner[s].pitch += go * 0.12F;
                this.arm[s].pitch += breath * 0.03F + go * 0.10F;
                this.fore[s].pitch += MathHelper.sin(age * 0.05F + s) * 0.04F;
                for (int i = 0; i < 3; i++) {
                    // fingers that are never quite still
                    this.finger[s][i].pitch += MathHelper.sin(age * 0.13F + i * 0.8F + s * 2.2F) * 0.14F;
                }
            }
            this.apron.pitch += go * 0.14F + MathHelper.sin(age * 0.10F + 0.5F) * 0.02F;
            this.torso.pitch += breath * 0.02F;
            this.keys.pitch += MathHelper.sin(age * 0.21F) * (0.06F + go * 0.16F);
            this.keys.roll += MathHelper.sin(age * 0.17F + 1.0F) * (0.05F + go * 0.12F);
            // the cloth is drawn in and let go: a mouth that opens and shuts under it
            this.gasp.visible = MathHelper.sin(age * 0.045F + 0.6F) > 0.2F;
            // the pillowcase turns to whoever breathes
            this.head.yaw += headYaw * DEG * 0.7F;
            this.head.roll += MathHelper.sin(age * 0.031F) * 0.10F;
            this.head.pitch += headPitch * DEG * 0.4F;
            this.stack.visible = state == MatronEntity.WALKS || state == MatronEntity.GOES;
            if (this.stack.visible) {
                // over the left arm there is always something folded
                to(this.arm[0], 1.0F, -0.55F, 0.10F, -0.10F);
                to(this.fore[0], 1.0F, -1.05F, 0.0F, 0.22F);
            }
            switch (state) {
                case MatronEntity.BENDS -> {
                    // over the bed, till the pillowcase is a hand's breadth from another face, wherever that lies
                    float k = soft(t / 14.0F), far = 1.75F, high = 0.89F;
                    net.minecraft.entity.Entity who = e.whom();
                    if (who != null) {
                        net.minecraft.util.math.Vec3d d = who.getEyePos().subtract(e.getPos());
                        far = (float)(-d.x * MathHelper.sin(e.bodyYaw * DEG) + d.z * MathHelper.cos(e.bodyYaw * DEG));
                        high = (float)d.y;
                    }
                    // (her back is 0.79 of a block long and begins 1.25 over the floor; from its end to the middle of the face it is 0.7 on, as the head is held)
                    float lean = (float)Math.acos(MathHelper.clamp((high + 0.36F - 1.25F) / 0.79F, -0.45F, 0.85F)), on = MathHelper.clamp(far - 1.10F - 0.79F * MathHelper.sin(lean), -0.8F, 0.5F);
                    this.root.pivotZ -= on * 16.0F * k;
                    this.torso.pitch = MathHelper.lerp(k, this.torso.pitch, lean);
                    this.neck.pitch = MathHelper.lerp(k, this.neck.pitch, (1.05F - lean) * 0.6F);
                    this.head.pitch = MathHelper.lerp(k, this.head.pitch, (1.05F - lean) * 0.4F);
                    this.head.roll += k * MathHelper.sin(t * 0.10F) * 0.22F;
                    for (int s = 0; s < 2; s++) {
                        float w = s == 0 ? 1.0F : -1.0F, pat = MathHelper.sin(t * 0.22F + s * PI) * 0.10F * k;
                        // her elbows stand up behind her back, like those of a mantis, and her hands feel for the pillow on either side
                        to(this.arm[s], k, 3.85F - lean, 0.0F, 0.34F * w);
                        to(this.fore[s], k, -3.55F + pat, 0.0F, -0.20F * w);
                    }
                }
                case MatronEntity.LISTENS -> {
                    float k = soft(t / 5.0F);
                    this.torso.pitch += k * 0.70F;
                    this.head.pitch -= k * 0.25F;
                    // it is turned on its side, as a bird does
                    this.head.roll += k * (0.62F + MathHelper.sin(t * 0.9F) * 0.02F);
                    this.head.yaw += k * 0.25F;
                    for (int s = 0; s < 2; s++) {
                        float w = s == 0 ? 1.0F : -1.0F;
                        to(this.arm[s], k, -0.60F, 0.0F, -0.42F * w);
                        to(this.fore[s], k, -0.90F, 0.0F, 0.10F * w);
                        this.fingers(s, k * -0.25F);
                    }
                }
                case MatronEntity.FINDS -> {
                    // up to her full height, arms and sheets spread wide
                    float k = soft(t / 7.0F), shake = MathHelper.sin(t * 1.7F) * 0.03F;
                    this.torso.pitch = MathHelper.lerp(k, this.torso.pitch, -0.12F);
                    this.neck.pitch = MathHelper.lerp(k, this.neck.pitch, 0.10F);
                    this.head.pitch = MathHelper.lerp(k, this.head.pitch, 0.16F);
                    this.head.roll += shake;
                    this.root.pivotY -= k * 1.6F;
                    for (int s = 0; s < 2; s++) {
                        float w = s == 0 ? 1.0F : -1.0F;
                        to(this.arm[s], k, -1.10F + shake, 0.0F, -1.15F * w);
                        to(this.fore[s], k, -0.55F, 0.0F, 0.35F * w);
                        this.fingers(s, k * -0.45F);
                        // even the corners of the pillowcase stand up
                        this.corner[s].roll -= w * k * 1.35F;
                    }
                    this.train.pitch += k * 0.18F;
                    this.gasp.visible = true;
                }
                case MatronEntity.TUCKS -> {
                    // round and round
                    float k = soft(t / 5.0F), round = t * 0.55F;
                    this.torso.pitch += k * 0.42F;
                    this.torso.yaw += MathHelper.sin(round) * 0.26F * k;
                    for (int s = 0; s < 2; s++) {
                        float w = s == 0 ? 1.0F : -1.0F;
                        to(this.arm[s], k, -1.22F + MathHelper.sin(round + s * PI) * 0.34F, 0.0F, -0.42F * w + MathHelper.cos(round + s * PI) * 0.20F);
                        to(this.fore[s], k, -0.62F, 0.0F, 0.50F * w);
                        this.fingers(s, k * 0.45F);
                    }
                }
                case MatronEntity.SCOLDS -> {
                    float k = rise(t, 6.0F, 46.0F, 8.0F), wag = MathHelper.sin(t * 0.55F) * 0.22F;
                    this.gasp.visible = k > 0.1F ? MathHelper.sin(t * 0.8F) > 0.0F : this.gasp.visible;
                    this.torso.pitch += k * 0.20F;
                    this.head.pitch -= k * 0.05F;
                    this.head.yaw += k * wag * 0.6F;
                    to(this.arm[1], k, -1.35F, 0.0F, 0.12F);
                    to(this.fore[1], k, -1.10F, 0.0F, wag);
                    // one finger is up, the others are bent
                    for (int i = 0; i < 3; i++) {
                        this.finger[1][i].pitch += k * (i == 1 ? 0.0F : 1.60F);
                    }
                }
                default -> {
                }
            }
        }

        /** Closes or spreads a hand. */
        private void fingers(int s, float by) {
            for (int i = 0; i < 3; i++) {
                this.finger[s][i].pitch += by;
                this.finger[s][i].roll += by < 0.0F ? (i - 1) * by * (s == 0 ? 0.8F : -0.8F) : 0.0F;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ one who has overslept

    /** A guest in a night shirt, with a beard that has gone on growing, and on his back the back of the armchair he has grown into. */
    public static final class Oversleeper extends SinglePartEntityModel<OversleeperEntity> {
        public static final EntityModelLayer LAYER = layer("hotel_oversleeper");
        final ModelPart root, body, neck, head, jaw, beard, cap, capB, capC, tassel, chair;
        private final ModelPart[] leg = new ModelPart[2], shin = new ModelPart[2], arm = new ModelPart[2], fore = new ModelPart[2], hand = new ModelPart[2];

        public Oversleeper(ModelPart part) {
            this.root = part.getChild("root");
            this.body = this.root.getChild("body");
            this.neck = this.body.getChild("neck");
            this.head = this.neck.getChild("head");
            this.jaw = this.head.getChild("jaw");
            this.beard = this.jaw.getChild("beard");
            this.cap = this.head.getChild("cap");
            this.capB = this.cap.getChild("cap_b");
            this.capC = this.capB.getChild("cap_c");
            this.tassel = this.capC.getChild("tassel");
            this.chair = this.body.getChild("chair");
            for (int s = 0; s < 2; s++) {
                this.leg[s] = this.root.getChild(SIDES[s] + "_leg");
                this.shin[s] = this.leg[s].getChild(SIDES[s] + "_shin");
                this.arm[s] = this.body.getChild(SIDES[s] + "_arm");
                this.fore[s] = this.arm[s].getChild(SIDES[s] + "_fore");
                this.hand[s] = this.fore[s].getChild(SIDES[s] + "_hand");
            }
        }

        public static TexturedModelData texturedModelData() {
            return HotelForms.oversleeper();
        }

        @Override
        public ModelPart getPart() {
            return this.root;
        }

        @Override
        public void setAngles(OversleeperEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            int state = e == null ? OversleeperEntity.WALKS : e.state(), place = e == null ? OversleeperEntity.GROUND : e.place();
            float t = e == null ? 0.0F : e.stateAge + (age - MathHelper.floor(age));
            this.pose(state, place, t, limbAngle, limbDistance, age, e == null ? 0.0F : (e.getId() % 7) * 1.7F);
        }

        /** The posture for a state. */
        void pose(int state, int place, float t, float limbAngle, float limbDistance, float age, float own) {
            this.stand(state, place, t, limbAngle, limbDistance, age, own);
            if (place == OversleeperEntity.CHAIR || place == OversleeperEntity.GROUND) {
                // whatever the head does, a beard as long as that points to the floor
                float hung = MathHelper.wrapDegrees((this.root.pitch + this.body.pitch + this.neck.pitch + this.head.pitch + this.jaw.pitch) / DEG) * DEG;
                this.beard.pitch = MathHelper.clamp(-hung - 0.10F + this.beard.pitch * 0.4F, -1.3F, 0.5F);
            }
        }

        private void stand(int state, int place, float t, float limbAngle, float limbDistance, float age, float own) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            float breath = MathHelper.sin(age * 0.055F + own), walk = MathHelper.clamp(limbDistance * 1.5F, 0.0F, 1.0F);
            boolean abed = place == OversleeperEntity.BED || place == OversleeperEntity.AFLOAT, down = state <= OversleeperEntity.STIRS || abed;
            this.chair.visible = !(down && place != OversleeperEntity.GROUND);
            // the breath of one who sleeps: in slowly, out through the mouth, and the cap goes up and down with it
            float in = 0.5F + 0.5F * breath;
            this.jaw.pitch += 0.10F + (1.0F - in) * 0.16F;
            this.beard.pitch += -0.02F + in * 0.05F;
            this.capB.pitch += MathHelper.sin(age * 0.055F + own - 0.5F) * 0.05F;
            this.capC.pitch += MathHelper.sin(age * 0.055F + own - 1.0F) * 0.07F;
            this.tassel.roll += MathHelper.sin(age * 0.055F + own - 1.5F) * 0.09F;
            if (down) {
                if (place == OversleeperEntity.CHAIR || place == OversleeperEntity.GROUND) {
                    this.sits(place, breath);
                } else {
                    this.lies(breath, place == OversleeperEntity.AFLOAT);
                }
                if (state == OversleeperEntity.STIRS) {
                    // he turns his head, smacks his lips, and does not wake yet
                    float k = MathHelper.sin(t * 0.22F);
                    this.head.yaw += k * 0.45F;
                    this.head.roll += k * 0.12F;
                    this.jaw.pitch += Math.max(0.0F, MathHelper.sin(t * 0.8F)) * 0.14F;
                    this.arm[0].pitch += k * 0.10F;
                } else if (state > OversleeperEntity.STIRS) {
                    // he has woken under his blanket, and works his way out of it
                    float k = soft(t / 6.0F);
                    this.jaw.pitch += k * 0.40F;
                    this.head.roll += MathHelper.sin(t * 0.8F) * 0.22F * k;
                    for (int s = 0; s < 2; s++) {
                        this.arm[s].pitch += (0.5F + MathHelper.sin(t * 0.9F + s * PI) * 0.6F) * k * (s == 0 ? -1.0F : 1.0F);
                        this.leg[s].pitch += MathHelper.sin(t * 0.9F + s * PI) * 0.35F * k;
                    }
                }
                return;
            }
            // on his feet: he walks with his eyes shut, both arms before him, and his head goes from one shoulder to the other
            float step = limbAngle * 0.62F;
            this.body.pitch += 0.06F + MathHelper.sin(step * 2.0F) * 0.03F * walk;
            this.body.roll = MathHelper.sin(step) * 0.09F * walk + MathHelper.sin(age * 0.04F) * 0.03F;
            this.root.pivotY += Math.abs(MathHelper.sin(step)) * -0.5F * walk;
            this.head.roll += MathHelper.sin(step - 0.6F) * 0.16F * walk + MathHelper.sin(age * 0.045F) * 0.10F;
            this.head.pitch += 0.10F + MathHelper.sin(age * 0.06F) * 0.05F;
            for (int s = 0; s < 2; s++) {
                float w = s == 0 ? 1.0F : -1.0F, a = MathHelper.cos(step + s * PI) * walk;
                this.leg[s].pitch = a * 0.62F;
                this.shin[s].pitch = Math.max(0.0F, -MathHelper.sin(step + s * PI)) * 0.75F * walk + 0.04F;
                turn(this.arm[s], -1.28F + MathHelper.sin(age * 0.07F + s * 1.3F) * 0.08F + a * 0.10F, -0.10F * w, 0.0F);
                turn(this.fore[s], -0.12F, 0.0F, 0.0F);
                turn(this.hand[s], 0.62F + MathHelper.sin(age * 0.11F + s) * 0.16F, 0.0F, 0.0F);
            }
            switch (state) {
                case OversleeperEntity.RISES -> {
                    float k = 1.0F - soft((t - 6.0F) / 20.0F);
                    this.root.pivotY += k * 6.0F;
                    this.body.pitch += k * 0.70F;
                    this.head.pitch += k * 0.40F;
                    for (int s = 0; s < 2; s++) {
                        this.leg[s].pitch -= k * 1.10F;
                        this.shin[s].pitch += k * 1.50F;
                        this.arm[s].pitch += k * 0.95F;
                    }
                    this.jaw.pitch += rise(t, 6.0F, 26.0F, 8.0F) * 0.52F;
                }
                case OversleeperEntity.TOUCHES -> {
                    float k = rise(t, 8.0F, 20.0F, 7.0F);
                    this.body.pitch += k * 0.24F;
                    this.jaw.pitch += k * 0.40F;
                    for (int s = 0; s < 2; s++) {
                        float w = s == 0 ? 1.0F : -1.0F;
                        this.arm[s].pitch += k * 0.10F;
                        this.arm[s].yaw += k * 0.30F * w;
                        this.fore[s].yaw += k * 0.40F * w;
                        this.hand[s].pitch -= k * 0.45F;
                    }
                }
                case OversleeperEntity.NODS -> {
                    // a yawn, and down he goes where he stands
                    float yawn = rise(t, 6.0F, 22.0F, 8.0F), k = soft((t - 14.0F) / 18.0F);
                    this.jaw.pitch += yawn * 0.70F;
                    this.head.pitch += -yawn * 0.36F + k * 0.45F;
                    this.root.pivotY += k * 7.0F;
                    this.body.pitch += k * 0.30F;
                    for (int s = 0; s < 2; s++) {
                        this.leg[s].pitch = MathHelper.lerp(k, this.leg[s].pitch, -1.45F);
                        this.shin[s].pitch = MathHelper.lerp(k, this.shin[s].pitch, 0.25F);
                        to(this.arm[s], k, -0.30F, 0.0F, 0.0F);
                        to(this.hand[s], k, 0.2F, 0.0F, 0.0F);
                    }
                }
                default -> {
                }
            }
        }

        /** In his armchair, or on the ground where sleep has overtaken him. */
        private void sits(int place, float breath) {
            boolean chair = place == OversleeperEntity.CHAIR;
            this.root.pivotY += chair ? 5.4F : 10.0F;
            this.body.pitch = -0.10F + breath * 0.015F;
            this.neck.pitch += 0.20F;
            this.head.pitch += 0.36F + breath * 0.03F;
            this.head.roll = 0.20F;
            this.beard.pitch -= 0.46F;
            for (int s = 0; s < 2; s++) {
                float w = s == 0 ? 1.0F : -1.0F;
                turn(this.leg[s], -1.42F, -0.12F * w, 0.0F);
                turn(this.shin[s], chair ? 1.36F : 0.15F, 0.0F, 0.0F);
                turn(this.arm[s], -0.52F, 0.0F, -0.30F * w);
                turn(this.fore[s], -0.62F, 0.0F, 0.34F * w);
                turn(this.hand[s], 0.55F, 0.0F, 0.0F);
            }
        }

        /** In a bed. Afloat it hangs over him, and he out of it with his head down: whoever draws him turns him over. */
        private void lies(float breath, boolean afloat) {
            this.root.pivotY = 24.0F;
            this.body.pitch = breath * 0.012F;
            this.neck.pitch = 0.0F;
            this.head.pitch = 0.05F + breath * 0.02F;
            this.head.yaw = 0.26F;
            this.beard.pitch -= 0.10F;
            for (int s = 0; s < 2; s++) {
                float w = s == 0 ? 1.0F : -1.0F;
                turn(this.leg[s], 0.0F, 0.0F, -0.04F * w);
                if (afloat && s == 1) {
                    // one arm has slipped out of the blanket and hangs
                    turn(this.arm[s], 1.45F + breath * 0.03F, 0.0F, 0.30F);
                    turn(this.fore[s], 0.15F + breath * 0.04F, 0.0F, 0.0F);
                } else {
                    turn(this.arm[s], -0.46F - breath * 0.02F, 0.0F, 0.34F * -w);
                    turn(this.fore[s], -0.40F, 0.0F, 0.55F * w);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the Neighbour's arm

    /** All there is to be seen of the Neighbour: an arm in a striped sleeve, as long as a wall is thick, and a hand. It is built pointing north, out of the wall. */
    public static final class Arm {
        public static final EntityModelLayer LAYER = layer("hotel_neighbour");
        public final ModelPart upper, fore, hand, thumb;
        private final ModelPart[] finger = new ModelPart[3];

        public Arm(ModelPart part) {
            this.upper = part.getChild("upper");
            this.fore = this.upper.getChild("fore");
            this.hand = this.fore.getChild("hand");
            this.thumb = this.hand.getChild("thumb");
            for (int i = 0; i < 3; i++) {
                this.finger[i] = this.hand.getChild("finger" + i);
            }
        }

        public static TexturedModelData texturedModelData() {
            return HotelForms.neighbour();
        }

        /** open: 0 a fist, 1 a palm held out flat; feel: how the fingers feel about. */
        void pose(float open, float feel, float age) {
            this.upper.traverse().forEach(ModelPart::resetTransform);
            for (int i = 0; i < 3; i++) {
                this.finger[i].pitch += (1.0F - open) * 2.10F + MathHelper.sin(age * 0.4F + i * 0.9F) * feel * 0.45F;
            }
            this.thumb.yaw += (1.0F - open) * 0.90F;
        }
    }

    // ------------------------------------------------------------------------------------------------ the giant

    /** How much larger the giant is drawn than he is told: a giant has large texels. */
    public static final float GIANT = 4.0F;

    /** The head of somebody who sleeps in a bed as high as a house: the crown is four blocks from the chin, and the beard goes on from there. */
    public static final class GiantHead {
        public static final EntityModelLayer LAYER = layer("hotel_giant");
        final ModelPart head;
        private final ModelPart jaw, beard, beardB, beardC, cap, capB, capC, capD, pompon;
        private final ModelPart[] lid = new ModelPart[2], eye = new ModelPart[2], brow = new ModelPart[2], moustache = new ModelPart[2], moustacheB = new ModelPart[2];

        public GiantHead(ModelPart part) {
            this.head = part.getChild("head");
            this.jaw = this.head.getChild("jaw");
            this.beard = this.jaw.getChild("beard");
            this.beardB = this.beard.getChild("beard_b");
            this.beardC = this.beardB.getChild("beard_c");
            this.cap = this.head.getChild("cap");
            this.capB = this.cap.getChild("cap_b");
            this.capC = this.capB.getChild("cap_c");
            this.capD = this.capC.getChild("cap_d");
            this.pompon = this.capD.getChild("pompon");
            for (int s = 0; s < 2; s++) {
                this.lid[s] = this.head.getChild(SIDES[s] + "_lid");
                this.eye[s] = this.head.getChild(SIDES[s] + "_eye");
                this.brow[s] = this.head.getChild(SIDES[s] + "_brow");
                this.moustache[s] = this.head.getChild(SIDES[s] + "_moustache");
                this.moustacheB[s] = this.moustache[s].getChild(SIDES[s] + "_moustache_b");
            }
        }

        public static TexturedModelData texturedModelData() {
            return HotelForms.giant();
        }

        /** t: how long he has been breathing. stirs, awake: how far he has got with either. */
        void pose(float t, float stirs, float awake) {
            this.head.traverse().forEach(ModelPart::resetTransform);
            float in = 0.5F + 0.5F * MathHelper.sin(t * 0.033F), out = 1.0F - in, shiver = MathHelper.sin(t * 0.6F);
            // in through the nose, out through the moustache
            this.jaw.pitch += 0.04F + out * 0.12F + awake * (0.34F + 0.05F * shiver) + stirs * 0.06F * MathHelper.sin(t * 0.22F);
            this.beard.pitch += -0.06F - out * 0.05F - awake * 0.22F;
            this.beardB.pitch += MathHelper.sin(t * 0.033F - 0.6F) * 0.03F;
            this.beardC.pitch += MathHelper.sin(t * 0.033F - 1.2F) * 0.05F;
            this.beardC.roll += MathHelper.sin(t * 0.021F) * 0.04F;
            this.capB.roll += MathHelper.sin(t * 0.033F - 0.5F) * 0.03F;
            this.capC.roll += MathHelper.sin(t * 0.033F - 1.0F) * 0.04F;
            this.capD.roll += MathHelper.sin(t * 0.033F - 1.5F) * 0.06F;
            this.pompon.roll += MathHelper.sin(t * 0.033F - 2.0F) * 0.08F;
            for (int s = 0; s < 2; s++) {
                float w = s == 0 ? 1.0F : -1.0F, blown = out * out;
                this.lid[s].pitch -= awake * 1.25F + stirs * 0.10F * Math.max(0.0F, MathHelper.sin(t * 0.7F + s));
                this.lid[s].pivotZ -= awake * 0.5F;
                // whom he looks for is down beside the bed
                this.eye[s].pivotX -= awake * (0.5F + 0.3F * MathHelper.sin(t * 0.23F));
                this.brow[s].pivotY += -awake + stirs * 0.5F;
                this.brow[s].roll += w * (stirs * 0.12F - awake * 0.16F);
                this.moustache[s].yaw -= w * blown * 0.05F;
                this.moustacheB[s].yaw -= w * blown * (0.22F + 0.12F * MathHelper.sin(t * 0.9F + s));
            }
        }
    }

    /** His arm, from the elbow of the sleeve to the nails. Built like the Neighbour's, pointing north. */
    public static final class GiantArm {
        public static final EntityModelLayer LAYER = layer("hotel_giant_arm");
        final ModelPart upper, fore, hand;
        private final ModelPart thumb;
        private final ModelPart[] finger = new ModelPart[3], tip = new ModelPart[3];

        public GiantArm(ModelPart part) {
            this.upper = part.getChild("upper");
            this.fore = this.upper.getChild("fore");
            this.hand = this.fore.getChild("hand");
            this.thumb = this.hand.getChild("thumb");
            for (int i = 0; i < 3; i++) {
                this.finger[i] = this.hand.getChild("finger" + i);
                this.tip[i] = this.finger[i].getChild("tip" + i);
            }
        }

        public static TexturedModelData texturedModelData() {
            return HotelForms.giant_arm();
        }

        /** open: 0 a fist, 1 a palm held out flat; feel: how the fingers feel about. */
        void pose(float open, float feel, float age) {
            this.upper.traverse().forEach(ModelPart::resetTransform);
            for (int i = 0; i < 3; i++) {
                float f = MathHelper.sin(age * 0.4F + i * 0.9F) * feel, shut = 1.0F - open;
                this.finger[i].pitch += shut * 1.45F + f * 0.34F;
                this.tip[i].pitch += shut * 1.45F + f * 0.34F;
            }
            this.thumb.yaw += (1.0F - open) * 0.85F;
        }
    }
}
