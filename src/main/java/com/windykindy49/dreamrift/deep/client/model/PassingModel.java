package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.entity.PassingEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

/**
 * The one who goes by. It is as long as a street, and in its side there are windows, as in a street, and in the windows somebody is still up. Nobody is meant to see it whole: it is made to be passed by, at
 * arm's length, in the dark. First the feelers with their lights and a jaw full of teeth, shut; an eye; then the side, for a very long time, window after window; a fin that comes over one like a roof; what
 * is left of the chains it was moored by; and the last of its lights, on a thread, taking its leave.
 */
public class PassingModel extends SinglePartEntityModel<PassingEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_passing"), "main");
    /** Where the eye is on the head, told from the nose: how far to the side, how high from the middle and how far back, in texels. */
    public static final float EYE_X = 48.0F, EYE_Y = -11.0F, EYE_Z = 85.0F;
    /** The links of its long back, one after another. */
    public static final String[] BACK = {"trunk", "waist", "loin", "stem", "stalk", "whip"};
    /** The windows in the side of each link: how wide and how high a pane is, how high its middle lies, how far out the side of the link, and then where along the link each of them is. */
    public static final float[][] PANES = {{11.0F, 15.0F, 4.5F, 53.0F, 22.5F, 46.5F, 70.5F, 94.5F}, {11.0F, 15.0F, 3.5F, 48.0F, 14.5F, 38.5F, 62.5F, 86.5F}, {7.0F, 10.0F, 3.0F, 39.0F, 17.5F, 37.5F, 57.5F, 77.5F},
        {5.0F, 6.0F, 2.0F, 29.0F, 14.5F, 30.5F, 46.5F, 62.5F}, {3.0F, 4.0F, 1.0F, 17.0F, 10.5F, 26.5F, 42.5F, 58.5F}, {2.0F, 2.0F, 0.0F, 9.0F, 8.0F, 22.0F, 36.0F}};
    private static final String[] SIDES = {"left", "right"};
    private static final int[] SAILS = {5, 4, 4, 3, 3, 2}, CHAINS = {10, 6};
    private final ModelPart root, head, jaw, lobe, dewlap, fanTop, fanLow, thread, threadb;
    private final ModelPart[] back = new ModelPart[BACK.length], sails = new ModelPart[21], lids = new ModelPart[2], underlids = new ModelPart[2], covers = new ModelPart[2], arms = new ModelPart[2], palms = new ModelPart[2],
        legs = new ModelPart[2];
    private final ModelPart[][] fingers = new ModelPart[2][5], webs = new ModelPart[2][4], toes = new ModelPart[2][3], spans = new ModelPart[2][2], chains = new ModelPart[2][];
    private final ModelPart[][][] feelers = new ModelPart[2][2][4];

    public PassingModel(ModelPart part) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.root = part;
        this.head = part.getChild("head");
        this.jaw = this.head.getChild("jaw");
        ModelPart on = part;
        int n = 0;
        for (int i = 0; i < BACK.length; i++) {
            on = this.back[i] = on.getChild(BACK[i]);
            for (int k = 0; k < SAILS[i]; k++) {
                this.sails[n] = on.getChild("sail_" + n);
                n++;
            }
        }
        this.lobe = this.back[3].getChild("lobe");
        this.dewlap = this.back[3].getChild("dewlap");
        this.fanTop = this.back[5].getChild("fan_top");
        this.fanLow = this.back[5].getChild("fan_low");
        this.thread = this.back[5].getChild("thread");
        this.threadb = this.thread.getChild("threadb");
        for (int s = 0; s < 2; s++) {
            String side = "_" + SIDES[s];
            this.lids[s] = this.head.getChild("lid" + side);
            this.underlids[s] = this.head.getChild("underlid" + side);
            this.covers[s] = this.head.getChild("cover" + side);
            this.arms[s] = this.back[0].getChild("arm" + side);
            this.palms[s] = this.arms[s].getChild("palm" + side);
            for (int i = 0; i < 5; i++) {
                this.fingers[s][i] = this.palms[s].getChild("finger" + i + side);
                if (i < 4) {
                    this.webs[s][i] = this.palms[s].getChild("web" + i + side);
                }
            }
            this.legs[s] = this.back[2].getChild("leg" + side);
            for (int i = 0; i < 3; i++) {
                this.toes[s][i] = this.legs[s].getChild("toe" + i + side);
                if (i < 2) {
                    this.spans[s][i] = this.legs[s].getChild("span" + i + side);
                }
            }
            for (int i = 0; i < 2; i++) {
                on = this.jaw;
                for (int k = 0; k < 4; k++) {
                    on = this.feelers[s][i][k] = on.getChild(new String[]{"feeler", "feelerb", "feelerc", "bud"}[k] + i + side);
                }
            }
            on = this.back[0].getChild("ring" + side);
            this.chains[s] = new ModelPart[CHAINS[s]];
            for (int i = 0; i < CHAINS[s]; i++) {
                on = this.chains[s][i] = on.getChild("chain" + side + "_" + i);
            }
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        // the head: broad at the back and running out into a beak, with a slope over the brow
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 809).cuboid(-46.0F, -30.0F, 92.0F, 92.0F, 37.0F, 58.0F).uv(201, 180).cuboid(-40.0F, -30.0F, 52.0F, 80.0F, 33.0F, 44.0F, new Dilation(0.2F)).uv(750, 750).cuboid(-26.0F, -25.2F, 16.0F, 52.0F, 28.0F, 40.0F).uv(458, 450).cuboid(-20.0F, -18.0F, -3.0F, 40.0F, 22.0F, 25.0F).uv(0, 904).cuboid(-31.0F, -43.0F, 88.0F, 62.0F, 14.0F, 62.0F), ModelTransform.pivot(0.0F, -28.0F, 0.0F));
        head.addChild("slope_0", ModelPartBuilder.create().uv(374, 863).cuboid(-27.0F, 0.0F, 0.0F, 54.0F, 12.0F, 54.0F), ModelTransform.of(0.0F, -28.0F, 39.0F, 0.3F, 0.0F, 0.0F));
        head.addChild("slope_1", ModelPartBuilder.create().uv(0, 0).cuboid(-19.0F, 0.0F, 0.0F, 38.0F, 10.0F, 44.0F), ModelTransform.of(0.0F, -18.6F, 0.0F, 0.235F, 0.0F, 0.0F));
        head.addChild("crest0", ModelPartBuilder.create().uv(0, 515).cuboid(-9.0F, -4.0F, 0.0F, 18.0F, 6.0F, 28.0F).uv(590, 333).cuboid(-4.0F, -7.0F, 6.8F, 8.0F, 4.0F, 21.0F).uv(910, 82).cuboid(-2.0F, -11.0F, 12.6F, 4.0F, 6.0F, 15.0F), ModelTransform.of(0.0F, -20.0F, 12.0F, 0.3F, 0.0F, 0.0F));
        head.addChild("crest1", ModelPartBuilder.create().uv(96, 425).cuboid(-12.0F, -4.0F, 0.0F, 24.0F, 6.0F, 28.0F).uv(936, 213).cuboid(-7.0F, -7.0F, 6.8F, 14.0F, 4.0F, 21.0F).uv(161, 332).cuboid(-2.0F, -12.0F, 12.6F, 4.0F, 7.0F, 15.0F), ModelTransform.of(0.0F, -31.0F, 42.0F, 0.36F, 0.0F, 0.0F));
        head.addChild("crest2", ModelPartBuilder.create().uv(281, 366).cuboid(-15.0F, -4.0F, 0.0F, 30.0F, 6.0F, 28.0F).uv(596, 299).cuboid(-10.0F, -7.0F, 6.8F, 20.0F, 4.0F, 21.0F).uv(415, 196).cuboid(-2.0F, -14.0F, 12.6F, 4.0F, 9.0F, 15.0F), ModelTransform.of(0.0F, -41.0F, 72.0F, 0.22F, 0.0F, 0.0F));
        head.addChild("crest3", ModelPartBuilder.create().uv(0, 419).cuboid(-17.0F, -4.0F, 0.0F, 34.0F, 6.0F, 28.0F).uv(910, 127).cuboid(-12.0F, -7.0F, 6.8F, 24.0F, 4.0F, 21.0F).uv(893, 0).cuboid(-2.0F, -15.0F, 12.6F, 4.0F, 10.0F, 15.0F), ModelTransform.of(0.0F, -44.0F, 98.0F, 0.08F, 0.0F, 0.0F));
        head.addChild("crest4", ModelPartBuilder.create().uv(281, 332).cuboid(-16.0F, -4.0F, 0.0F, 32.0F, 6.0F, 28.0F).uv(956, 0).cuboid(-11.0F, -7.0F, 6.8F, 22.0F, 4.0F, 21.0F).uv(201, 277).cuboid(-2.0F, -13.0F, 12.6F, 4.0F, 8.0F, 15.0F), ModelTransform.of(0.0F, -44.0F, 122.0F, 0.06F, 0.0F, 0.0F));
        head.addChild("socket_left", ModelPartBuilder.create().uv(751, 0).cuboid(-6.0F, -18.0F, -22.0F, 9.0F, 37.0F, 44.0F), ModelTransform.pivot(42.0F, -11.0F, 85.0F));
        head.addChild("socket_right", ModelPartBuilder.create().uv(751, 0).mirrored().cuboid(-3.0F, -18.0F, -22.0F, 9.0F, 37.0F, 44.0F), ModelTransform.pivot(-42.0F, -11.0F, 85.0F));
        head.addChild("brow_left", ModelPartBuilder.create().uv(466, 933).cuboid(-8.0F, -6.0F, -30.0F, 14.0F, 9.0F, 54.0F).uv(910, 82).cuboid(-6.0F, -10.0F, -20.0F, 10.0F, 5.0F, 40.0F), ModelTransform.of(41.0F, -26.0F, 86.0F, 0.16F, 0.1F, 0.18F));
        head.addChild("brow_right", ModelPartBuilder.create().uv(466, 933).mirrored().cuboid(-6.0F, -6.0F, -30.0F, 14.0F, 9.0F, 54.0F).uv(910, 82).mirrored().cuboid(-4.0F, -10.0F, -20.0F, 10.0F, 5.0F, 40.0F), ModelTransform.of(-41.0F, -26.0F, 86.0F, 0.16F, -0.1F, -0.18F));
        head.addChild("cheekbone_left", ModelPartBuilder.create().uv(2, 66).cuboid(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 52.0F), ModelTransform.of(36.0F, 3.0F, 52.0F, 0.0F, 0.16F, 0.0F));
        head.addChild("cheekbone_right", ModelPartBuilder.create().uv(2, 66).mirrored().cuboid(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 52.0F), ModelTransform.of(-36.0F, 3.0F, 52.0F, 0.0F, -0.16F, 0.0F));
        head.addChild("muzzle0_left", ModelPartBuilder.create().uv(10, 204).cuboid(-5.0F, 0.0F, -42.0F, 6.0F, 31.0F, 52.0F), ModelTransform.of(39.6F, -28.0F, 58.0F, 0.0F, 0.31F, 0.0F));
        head.addChild("muzzle0_right", ModelPartBuilder.create().uv(10, 204).mirrored().cuboid(-1.0F, 0.0F, -42.0F, 6.0F, 31.0F, 52.0F), ModelTransform.of(-39.6F, -28.0F, 58.0F, 0.0F, -0.31F, 0.0F));
        head.addChild("muzzle1_left", ModelPartBuilder.create().uv(846, 165).cuboid(-5.0F, 0.0F, -21.0F, 6.0F, 27.0F, 24.0F), ModelTransform.of(26.6F, -22.0F, 17.0F, 0.0F, 0.3F, 0.0F));
        head.addChild("muzzle1_right", ModelPartBuilder.create().uv(846, 165).mirrored().cuboid(-1.0F, 0.0F, -21.0F, 6.0F, 27.0F, 24.0F), ModelTransform.of(-26.6F, -22.0F, 17.0F, 0.0F, -0.3F, 0.0F));
        head.addChild("flew0_left", ModelPartBuilder.create().uv(670, 165).cuboid(-4.0F, -3.0F, -41.0F, 6.0F, 6.0F, 50.0F), ModelTransform.of(39.6F, 3.0F, 58.0F, 0.0F, 0.31F, 0.0F));
        head.addChild("flew0_right", ModelPartBuilder.create().uv(670, 165).mirrored().cuboid(-2.0F, -3.0F, -41.0F, 6.0F, 6.0F, 50.0F), ModelTransform.of(-39.6F, 3.0F, 58.0F, 0.0F, -0.31F, 0.0F));
        head.addChild("flew1_left", ModelPartBuilder.create().uv(717, 319).cuboid(-4.0F, -3.0F, -22.0F, 6.0F, 6.0F, 25.0F), ModelTransform.of(26.6F, 3.0F, 17.0F, -0.05F, 0.3F, 0.0F));
        head.addChild("flew1_right", ModelPartBuilder.create().uv(717, 319).mirrored().cuboid(-2.0F, -3.0F, -22.0F, 6.0F, 6.0F, 25.0F), ModelTransform.of(-26.6F, 3.0F, 17.0F, -0.05F, -0.3F, 0.0F));
        head.addChild("nostril_left", ModelPartBuilder.create().uv(910, 103).cuboid(-4.0F, -4.0F, -6.0F, 8.0F, 7.0F, 12.0F), ModelTransform.of(13.0F, -17.0F, 6.0F, 0.25F, -0.25F, 0.2F));
        head.addChild("nostril_right", ModelPartBuilder.create().uv(910, 103).mirrored().cuboid(-4.0F, -4.0F, -6.0F, 8.0F, 7.0F, 12.0F), ModelTransform.of(-13.0F, -17.0F, 6.0F, 0.25F, 0.25F, -0.2F));
        head.addChild("throat", ModelPartBuilder.create().uv(573, 667).cuboid(-42.0F, 5.7F, 104.0F, 84.0F, 28.0F, 50.0F).uv(364, 0).cuboid(-34.0F, 33.0F, 112.0F, 68.0F, 8.0F, 44.0F), ModelTransform.NONE);
        // the eyes, as large as a man, and the lids that go over them
        head.addChild("ball_left", ModelPartBuilder.create().uv(0, 332).cuboid(-6.0F, -14.0F, -14.0F, 9.0F, 28.0F, 28.0F), ModelTransform.pivot(45.0F, -11.0F, 85.0F));
        head.addChild("ball_right", ModelPartBuilder.create().uv(0, 332).mirrored().cuboid(-3.0F, -14.0F, -14.0F, 9.0F, 28.0F, 28.0F), ModelTransform.pivot(-45.0F, -11.0F, 85.0F));
        head.addChild("lid_left", ModelPartBuilder.create().uv(571, 113).cuboid(-6.0F, 0.0F, -17.0F, 11.0F, 9.0F, 34.0F), ModelTransform.pivot(46.0F, -28.0F, 85.0F));
        head.addChild("lid_right", ModelPartBuilder.create().uv(571, 113).mirrored().cuboid(-5.0F, 0.0F, -17.0F, 11.0F, 9.0F, 34.0F), ModelTransform.pivot(-46.0F, -28.0F, 85.0F));
        head.addChild("underlid_left", ModelPartBuilder.create().uv(0, 475).cuboid(-6.0F, -7.0F, -16.0F, 11.0F, 8.0F, 32.0F, new Dilation(0.2F)), ModelTransform.pivot(45.4F, 6.0F, 85.0F));
        head.addChild("underlid_right", ModelPartBuilder.create().uv(0, 475).mirrored().cuboid(-5.0F, -7.0F, -16.0F, 11.0F, 8.0F, 32.0F, new Dilation(0.2F)), ModelTransform.pivot(-45.4F, 6.0F, 85.0F));
        // behind them the gills: dark arches, and two plates that open and shut over them
        head.addChild("arches_left", ModelPartBuilder.create().uv(695, 162).cuboid(-3.0F, -16.0F, 0.0F, 6.0F, 36.0F, 3.0F).uv(226, 180).cuboid(-3.0F, -17.0F, 9.0F, 6.0F, 38.0F, 3.0F).uv(373, 332).cuboid(-3.0F, -16.0F, 18.0F, 6.0F, 36.0F, 3.0F).uv(526, 44).cuboid(-3.0F, -14.0F, 27.0F, 6.0F, 32.0F, 3.0F), ModelTransform.pivot(47.0F, -6.0F, 112.0F));
        head.addChild("arches_right", ModelPartBuilder.create().uv(695, 162).mirrored().cuboid(-3.0F, -16.0F, 0.0F, 6.0F, 36.0F, 3.0F).uv(226, 180).mirrored().cuboid(-3.0F, -17.0F, 9.0F, 6.0F, 38.0F, 3.0F).uv(373, 332).mirrored().cuboid(-3.0F, -16.0F, 18.0F, 6.0F, 36.0F, 3.0F).uv(526, 44).mirrored().cuboid(-3.0F, -14.0F, 27.0F, 6.0F, 32.0F, 3.0F), ModelTransform.pivot(-47.0F, -6.0F, 112.0F));
        ModelPartData coverLeft = head.addChild("cover_left", ModelPartBuilder.create().uv(910, 0).cuboid(-3.0F, -20.0F, 0.0F, 5.0F, 46.0F, 36.0F).uv(297, 257).cuboid(-3.0F, -13.0F, 36.0F, 5.0F, 34.0F, 9.0F), ModelTransform.of(49.5F, -6.0F, 106.0F, 0.0F, 0.05F, 0.0F));
        ModelPartData coverRight = head.addChild("cover_right", ModelPartBuilder.create().uv(910, 0).mirrored().cuboid(-2.0F, -20.0F, 0.0F, 5.0F, 46.0F, 36.0F).uv(297, 257).mirrored().cuboid(-2.0F, -13.0F, 36.0F, 5.0F, 34.0F, 9.0F), ModelTransform.of(-49.5F, -6.0F, 106.0F, 0.0F, -0.05F, 0.0F));
        coverLeft.addChild("coverkeel_left", ModelPartBuilder.create().uv(670, 221).cuboid(0.0F, -2.5F, 0.0F, 4.0F, 5.0F, 38.0F), ModelTransform.of(1.0F, -4.0F, 2.0F, 0.0F, 0.02F, 0.0F));
        coverRight.addChild("coverkeel_right", ModelPartBuilder.create().uv(670, 221).mirrored().cuboid(-4.0F, -2.5F, 0.0F, 4.0F, 5.0F, 38.0F), ModelTransform.of(-1.0F, -4.0F, 2.0F, 0.0F, -0.02F, 0.0F));
        coverLeft.addChild("coverrim_left", ModelPartBuilder.create().uv(992, 165).cuboid(0.0F, -20.2F, 0.0F, 3.0F, 46.0F, 4.0F), ModelTransform.pivot(0.6F, 0.0F, -1.0F));
        coverRight.addChild("coverrim_right", ModelPartBuilder.create().uv(992, 165).mirrored().cuboid(-3.0F, -20.2F, 0.0F, 3.0F, 46.0F, 4.0F), ModelTransform.pivot(-0.6F, 0.0F, -1.0F));
        // the lower jaw stands out beyond the upper one all round, and its teeth stand outside the lip
        ModelPartData jaw = head.addChild("jaw", ModelPartBuilder.create().uv(515, 567).cuboid(-43.0F, 0.0F, -62.0F, 86.0F, 26.0F, 68.0F, new Dilation(0.15F)).uv(528, 759).cuboid(-29.0F, -2.0F, -104.0F, 58.0F, 25.0F, 46.0F).uv(356, 929).cuboid(-22.0F, -7.0F, -130.0F, 44.0F, 20.0F, 38.0F).uv(0, 597).cuboid(-38.0F, 21.0F, -84.0F, 76.0F, 15.0F, 90.0F), ModelTransform.pivot(0.0F, 8.0F, 118.0F));
        jaw.addChild("board0_left", ModelPartBuilder.create().uv(870, 319).cuboid(-5.0F, -1.6F, -63.0F, 6.0F, 27.0F, 69.0F), ModelTransform.of(47.0F, 0.0F, 2.0F, 0.0F, 0.112F, 0.0F));
        jaw.addChild("board0_right", ModelPartBuilder.create().uv(870, 319).mirrored().cuboid(-1.0F, -1.6F, -63.0F, 6.0F, 27.0F, 69.0F), ModelTransform.of(-47.0F, 0.0F, 2.0F, 0.0F, -0.112F, 0.0F));
        jaw.addChild("board1_left", ModelPartBuilder.create().uv(846, 165).cuboid(-5.0F, -3.0F, -74.0F, 6.0F, 25.0F, 78.0F), ModelTransform.of(40.4F, 0.0F, -57.0F, -0.07F, 0.207F, 0.0F));
        jaw.addChild("board1_right", ModelPartBuilder.create().uv(846, 165).mirrored().cuboid(-1.0F, -3.0F, -74.0F, 6.0F, 25.0F, 78.0F), ModelTransform.of(-40.4F, 0.0F, -57.0F, -0.07F, -0.207F, 0.0F));
        jaw.addChild("jawbone0_left", ModelPartBuilder.create().uv(541, 830).cuboid(-3.0F, 19.0F, -62.0F, 7.0F, 9.0F, 66.0F), ModelTransform.of(47.0F, 0.0F, 2.0F, 0.0F, 0.112F, 0.0F));
        jaw.addChild("jawbone0_right", ModelPartBuilder.create().uv(541, 830).mirrored().cuboid(-4.0F, 19.0F, -62.0F, 7.0F, 9.0F, 66.0F), ModelTransform.of(-47.0F, 0.0F, 2.0F, 0.0F, -0.112F, 0.0F));
        jaw.addChild("jawbone1_left", ModelPartBuilder.create().uv(663, 757).cuboid(-3.0F, 15.0F, -70.0F, 7.0F, 8.0F, 73.0F), ModelTransform.of(40.4F, 0.0F, -57.0F, -0.07F, 0.207F, 0.0F));
        jaw.addChild("jawbone1_right", ModelPartBuilder.create().uv(663, 757).mirrored().cuboid(-4.0F, 15.0F, -70.0F, 7.0F, 8.0F, 73.0F), ModelTransform.of(-40.4F, 0.0F, -57.0F, -0.07F, -0.207F, 0.0F));
        jaw.addChild("chin", ModelPartBuilder.create().uv(833, 823).cuboid(-27.0F, -3.0F, 0.0F, 54.0F, 24.0F, 28.0F), ModelTransform.of(0.0F, -1.0F, -133.6F, 0.4F, 0.0F, 0.0F));
        jaw.addChild("underjaw", ModelPartBuilder.create().uv(857, 560).cuboid(-26.0F, 0.0F, 0.0F, 52.0F, 11.0F, 52.0F), ModelTransform.of(0.0F, 9.0F, -118.0F, -0.23F, 0.0F, 0.0F));
        jaw.addChild("lipb_left", ModelPartBuilder.create().uv(277, 927).cuboid(-4.0F, -6.0F, -60.0F, 8.0F, 8.0F, 63.0F), ModelTransform.of(47.0F, 0.0F, 0.0F, 0.0F, 0.112F, 0.0F));
        jaw.addChild("lipb_right", ModelPartBuilder.create().uv(277, 927).mirrored().cuboid(-4.0F, -6.0F, -60.0F, 8.0F, 8.0F, 63.0F), ModelTransform.of(-47.0F, 0.0F, 0.0F, 0.0F, -0.112F, 0.0F));
        jaw.addChild("lipf_left", ModelPartBuilder.create().uv(142, 718).cuboid(-4.0F, -7.0F, -72.0F, 8.0F, 8.0F, 75.0F), ModelTransform.of(40.4F, -1.0F, -57.0F, -0.07F, 0.207F, 0.0F));
        jaw.addChild("lipf_right", ModelPartBuilder.create().uv(142, 718).mirrored().cuboid(-4.0F, -7.0F, -72.0F, 8.0F, 8.0F, 75.0F), ModelTransform.of(-40.4F, -1.0F, -57.0F, -0.07F, -0.207F, 0.0F));
        jaw.addChild("chinlip", ModelPartBuilder.create().uv(0, 287).cuboid(-27.2F, -5.0F, -4.0F, 54.0F, 9.0F, 9.0F), ModelTransform.pivot(0.0F, -8.0F, -130.0F));
        jaw.addChild("fang0_left", ModelPartBuilder.create().uv(813, 32).cuboid(-2.5F, -6.0F, -2.5F, 5.0F, 7.0F, 5.0F).uv(645, 134).cuboid(-2.0F, -11.0F, -2.0F, 4.0F, 5.0F, 4.0F).uv(120, 124).cuboid(-1.0F, -14.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(26.95F, -9.55F, -122.0F, 0.06F, 0.0F, 0.07F));
        jaw.addChild("fang0_right", ModelPartBuilder.create().uv(813, 32).cuboid(-2.5F, -6.0F, -2.5F, 5.0F, 7.0F, 5.0F).uv(645, 134).cuboid(-2.0F, -11.0F, -2.0F, 4.0F, 5.0F, 4.0F).uv(120, 124).cuboid(-1.0F, -14.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(-26.95F, -9.55F, -120.0F, 0.06F, 0.0F, -0.07F));
        jaw.addChild("fang1_left", ModelPartBuilder.create().uv(999, 0).cuboid(-3.0F, -10.0F, -3.0F, 6.0F, 11.0F, 6.0F).uv(180, 332).cuboid(-2.5F, -18.0F, -2.5F, 5.0F, 8.0F, 5.0F).uv(862, 36).cuboid(-1.5F, -25.0F, -1.5F, 3.0F, 7.0F, 3.0F), ModelTransform.of(28.84F, -8.92F, -113.0F, 0.06F, 0.0F, 0.07F));
        jaw.addChild("fang1_right", ModelPartBuilder.create().uv(999, 0).cuboid(-3.0F, -10.0F, -3.0F, 6.0F, 11.0F, 6.0F).uv(180, 332).cuboid(-2.5F, -18.0F, -2.5F, 5.0F, 8.0F, 5.0F).uv(862, 36).cuboid(-1.5F, -25.0F, -1.5F, 3.0F, 7.0F, 3.0F), ModelTransform.of(-28.84F, -8.92F, -111.0F, 0.06F, 0.0F, -0.07F));
        jaw.addChild("fang2_left", ModelPartBuilder.create().uv(529, 98).cuboid(-2.5F, -5.0F, -2.5F, 5.0F, 6.0F, 5.0F).uv(25, 36).cuboid(-2.0F, -9.0F, -2.0F, 4.0F, 4.0F, 4.0F).uv(35, 22).cuboid(-1.0F, -11.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(31.15F, -8.15F, -102.0F, 0.06F, 0.0F, 0.07F));
        jaw.addChild("fang2_right", ModelPartBuilder.create().uv(529, 98).cuboid(-2.5F, -5.0F, -2.5F, 5.0F, 6.0F, 5.0F).uv(25, 36).cuboid(-2.0F, -9.0F, -2.0F, 4.0F, 4.0F, 4.0F).uv(35, 22).cuboid(-1.0F, -11.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(-31.15F, -8.15F, -100.0F, 0.06F, 0.0F, -0.07F));
        jaw.addChild("fang3_left", ModelPartBuilder.create().uv(956, 0).cuboid(-2.5F, -8.0F, -2.5F, 5.0F, 9.0F, 5.0F).uv(54, 54).cuboid(-2.0F, -14.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(354, 44).cuboid(-1.0F, -19.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(33.25F, -7.45F, -92.0F, 0.06F, 0.0F, 0.07F));
        jaw.addChild("fang3_right", ModelPartBuilder.create().uv(956, 0).cuboid(-2.5F, -8.0F, -2.5F, 5.0F, 9.0F, 5.0F).uv(54, 54).cuboid(-2.0F, -14.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(354, 44).cuboid(-1.0F, -19.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(-33.25F, -7.45F, -90.0F, 0.06F, 0.0F, -0.07F));
        jaw.addChild("fang4_left", ModelPartBuilder.create().uv(976, 25).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 5.0F, 4.0F).uv(114, 82).cuboid(-1.5F, -7.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(0, 0).cuboid(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(35.35F, -6.75F, -82.0F, 0.06F, 0.0F, 0.07F));
        jaw.addChild("fang4_right", ModelPartBuilder.create().uv(976, 25).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 5.0F, 4.0F).uv(114, 82).cuboid(-1.5F, -7.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(0, 0).cuboid(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-35.35F, -6.75F, -80.0F, 0.06F, 0.0F, -0.07F));
        jaw.addChild("fang5_left", ModelPartBuilder.create().uv(0, 419).cuboid(-3.0F, -9.0F, -3.0F, 6.0F, 10.0F, 6.0F).uv(46, 348).cuboid(-2.5F, -16.0F, -2.5F, 5.0F, 7.0F, 5.0F).uv(201, 277).cuboid(-1.5F, -22.0F, -1.5F, 3.0F, 6.0F, 3.0F), ModelTransform.of(37.24F, -6.12F, -73.0F, 0.06F, 0.0F, 0.07F));
        jaw.addChild("fang5_right", ModelPartBuilder.create().uv(0, 419).cuboid(-3.0F, -9.0F, -3.0F, 6.0F, 10.0F, 6.0F).uv(46, 348).cuboid(-2.5F, -16.0F, -2.5F, 5.0F, 7.0F, 5.0F).uv(201, 277).cuboid(-1.5F, -22.0F, -1.5F, 3.0F, 6.0F, 3.0F), ModelTransform.of(-37.24F, -6.12F, -71.0F, 0.06F, 0.0F, -0.07F));
        jaw.addChild("fang6_left", ModelPartBuilder.create().uv(354, 34).cuboid(-2.5F, -4.0F, -2.5F, 5.0F, 5.0F, 5.0F).uv(544, 18).cuboid(-2.0F, -7.0F, -2.0F, 4.0F, 3.0F, 4.0F).uv(433, 91).cuboid(-1.0F, -10.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(39.34F, -5.42F, -63.0F, 0.06F, 0.0F, 0.07F));
        jaw.addChild("fang6_right", ModelPartBuilder.create().uv(354, 34).cuboid(-2.5F, -4.0F, -2.5F, 5.0F, 5.0F, 5.0F).uv(544, 18).cuboid(-2.0F, -7.0F, -2.0F, 4.0F, 3.0F, 4.0F).uv(433, 91).cuboid(-1.0F, -10.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(-39.34F, -5.42F, -61.0F, 0.06F, 0.0F, -0.07F));
        jaw.addChild("fang7_left", ModelPartBuilder.create().uv(956, 25).cuboid(-2.5F, -5.0F, -2.5F, 5.0F, 6.0F, 5.0F).uv(181, 354).cuboid(-2.0F, -9.0F, -2.0F, 4.0F, 4.0F, 4.0F).uv(499, 74).cuboid(-1.0F, -12.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(44.725F, -3.0F, -22.0F, 0.06F, 0.0F, 0.07F));
        jaw.addChild("fang7_right", ModelPartBuilder.create().uv(956, 25).cuboid(-2.5F, -5.0F, -2.5F, 5.0F, 6.0F, 5.0F).uv(181, 354).cuboid(-2.0F, -9.0F, -2.0F, 4.0F, 4.0F, 4.0F).uv(499, 74).cuboid(-1.0F, -12.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(-44.725F, -3.0F, -20.0F, 0.06F, 0.0F, -0.07F));
        jaw.addChild("fang8_left", ModelPartBuilder.create().uv(79, 411).cuboid(-2.0F, -3.0F, -2.0F, 4.0F, 4.0F, 4.0F).uv(96, 250).cuboid(-1.5F, -6.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(10, 0).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(45.7375F, -3.0F, -13.0F, 0.06F, 0.0F, 0.07F));
        jaw.addChild("fang8_right", ModelPartBuilder.create().uv(79, 411).cuboid(-2.0F, -3.0F, -2.0F, 4.0F, 4.0F, 4.0F).uv(96, 250).cuboid(-1.5F, -6.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(10, 0).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-45.7375F, -3.0F, -11.0F, 0.06F, 0.0F, -0.07F));
        jaw.addChild("fore0", ModelPartBuilder.create().uv(544, 0).cuboid(-3.0F, -11.0F, -3.0F, 6.0F, 12.0F, 6.0F).uv(434, 196).cuboid(-2.5F, -20.0F, -2.5F, 5.0F, 9.0F, 5.0F).uv(803, 81).cuboid(-1.5F, -26.0F, -1.5F, 3.0F, 6.0F, 3.0F), ModelTransform.of(-23.5F, -12.0F, -130.6F, 0.12F, 0.0F, 0.0F));
        jaw.addChild("fore1", ModelPartBuilder.create().uv(960, 82).cuboid(-2.5F, -5.0F, -2.5F, 5.0F, 6.0F, 5.0F).uv(181, 400).cuboid(-2.0F, -9.0F, -2.0F, 4.0F, 4.0F, 4.0F).uv(369, 34).cuboid(-1.0F, -11.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(-14.1F, -12.0F, -130.6F, 0.12F, 0.0F, 0.0F));
        jaw.addChild("fore2", ModelPartBuilder.create().uv(930, 103).cuboid(-2.5F, -6.0F, -2.5F, 5.0F, 7.0F, 5.0F).uv(63, 388).cuboid(-2.0F, -11.0F, -2.0F, 4.0F, 5.0F, 4.0F).uv(562, 0).cuboid(-1.0F, -15.0F, -1.0F, 2.0F, 4.0F, 2.0F), ModelTransform.of(-4.7F, -12.0F, -130.6F, 0.12F, 0.0F, 0.0F));
        jaw.addChild("fore3", ModelPartBuilder.create().uv(670, 205).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 5.0F, 4.0F).uv(108, 250).cuboid(-1.5F, -7.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(22, 0).cuboid(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(5.64F, -12.0F, -130.6F, 0.12F, 0.0F, 0.0F));
        jaw.addChild("fore4", ModelPartBuilder.create().uv(0, 435).cuboid(-2.5F, -6.0F, -2.5F, 5.0F, 7.0F, 5.0F).uv(910, 139).cuboid(-2.0F, -11.0F, -2.0F, 4.0F, 5.0F, 4.0F).uv(507, 74).cuboid(-1.0F, -14.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(15.04F, -12.0F, -130.6F, 0.12F, 0.0F, 0.0F));
        jaw.addChild("fore5", ModelPartBuilder.create().uv(101, 380).cuboid(-3.0F, -10.0F, -3.0F, 6.0F, 11.0F, 6.0F).uv(929, 82).cuboid(-2.5F, -18.0F, -2.5F, 5.0F, 8.0F, 5.0F).uv(66, 348).cuboid(-1.5F, -23.0F, -1.5F, 3.0F, 5.0F, 3.0F), ModelTransform.of(24.44F, -12.0F, -130.6F, 0.12F, 0.0F, 0.0F));
        head.addChild("hang0_left", ModelPartBuilder.create().uv(773, 0).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 10.0F, 5.0F).uv(374, 34).cuboid(-2.0F, 7.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(560, 18).cuboid(-1.0F, 13.0F, -1.0F, 2.0F, 4.0F, 2.0F), ModelTransform.of(20.0F, 3.0F, 8.0F, 0.0F, 0.0F, 0.05F));
        head.addChild("hang0_right", ModelPartBuilder.create().uv(773, 0).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 10.0F, 5.0F).uv(374, 34).cuboid(-2.0F, 7.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(560, 18).cuboid(-1.0F, 13.0F, -1.0F, 2.0F, 4.0F, 2.0F), ModelTransform.of(-20.0F, 3.0F, 8.0F, 0.0F, 0.0F, -0.05F));
        head.addChild("hang1_left", ModelPartBuilder.create().uv(910, 127).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 7.0F, 5.0F).uv(893, 25).cuboid(-2.0F, 4.0F, -2.0F, 4.0F, 3.0F, 4.0F).uv(515, 74).cuboid(-1.0F, 7.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(24.0F, 3.0F, 20.0F, 0.0F, 0.0F, 0.05F));
        head.addChild("hang1_right", ModelPartBuilder.create().uv(910, 127).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 7.0F, 5.0F).uv(893, 25).cuboid(-2.0F, 4.0F, -2.0F, 4.0F, 3.0F, 4.0F).uv(515, 74).cuboid(-1.0F, 7.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(-24.0F, 3.0F, 20.0F, 0.0F, 0.0F, -0.05F));
        head.addChild("hang2_left", ModelPartBuilder.create().uv(325, 267).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 9.0F, 5.0F).uv(732, 203).cuboid(-2.0F, 6.0F, -2.0F, 4.0F, 5.0F, 4.0F).uv(508, 98).cuboid(-1.0F, 11.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(28.0F, 3.0F, 32.0F, 0.0F, 0.0F, 0.05F));
        head.addChild("hang2_right", ModelPartBuilder.create().uv(325, 267).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 9.0F, 5.0F).uv(732, 203).cuboid(-2.0F, 6.0F, -2.0F, 4.0F, 5.0F, 4.0F).uv(508, 98).cuboid(-1.0F, 11.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(-28.0F, 3.0F, 32.0F, 0.0F, 0.0F, -0.05F));
        head.addChild("hang3_left", ModelPartBuilder.create().uv(755, 184).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 7.0F, 5.0F).uv(889, 36).cuboid(-2.0F, 4.0F, -2.0F, 4.0F, 3.0F, 4.0F).uv(386, 34).cuboid(-1.0F, 7.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(32.0F, 3.0F, 46.0F, 0.0F, 0.0F, 0.05F));
        head.addChild("hang3_right", ModelPartBuilder.create().uv(755, 184).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 7.0F, 5.0F).uv(889, 36).cuboid(-2.0F, 4.0F, -2.0F, 4.0F, 3.0F, 4.0F).uv(386, 34).cuboid(-1.0F, 7.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(-32.0F, 3.0F, 46.0F, 0.0F, 0.0F, -0.05F));
        head.addChild("hang4_left", ModelPartBuilder.create().uv(1000, 73).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 8.0F, 5.0F).uv(748, 203).cuboid(-2.0F, 5.0F, -2.0F, 4.0F, 4.0F, 4.0F).uv(508, 103).cuboid(-1.0F, 9.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(35.0F, 3.0F, 60.0F, 0.0F, 0.0F, 0.05F));
        head.addChild("hang4_right", ModelPartBuilder.create().uv(1000, 73).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 8.0F, 5.0F).uv(748, 203).cuboid(-2.0F, 5.0F, -2.0F, 4.0F, 4.0F, 4.0F).uv(508, 103).cuboid(-1.0F, 9.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(-35.0F, 3.0F, 60.0F, 0.0F, 0.0F, -0.05F));
        head.addChild("hang5_left", ModelPartBuilder.create().uv(96, 425).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 7.0F, 5.0F).uv(956, 14).cuboid(-2.0F, 4.0F, -2.0F, 4.0F, 3.0F, 4.0F).uv(74, 252).cuboid(-1.0F, 7.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(38.0F, 3.0F, 104.0F, 0.0F, 0.0F, 0.05F));
        head.addChild("hang5_right", ModelPartBuilder.create().uv(96, 425).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 7.0F, 5.0F).uv(956, 14).cuboid(-2.0F, 4.0F, -2.0F, 4.0F, 3.0F, 4.0F).uv(74, 252).cuboid(-1.0F, 7.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(-38.0F, 3.0F, 104.0F, 0.0F, 0.0F, -0.05F));
        head.addChild("hang6_left", ModelPartBuilder.create().uv(281, 332).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 8.0F, 5.0F).uv(977, 127).cuboid(-2.0F, 5.0F, -2.0F, 4.0F, 4.0F, 4.0F).uv(544, 98).cuboid(-1.0F, 9.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(39.0F, 3.0F, 112.0F, 0.0F, 0.0F, 0.05F));
        head.addChild("hang6_right", ModelPartBuilder.create().uv(281, 332).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 8.0F, 5.0F).uv(977, 127).cuboid(-2.0F, 5.0F, -2.0F, 4.0F, 4.0F, 4.0F).uv(544, 98).cuboid(-1.0F, 9.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(-39.0F, 3.0F, 112.0F, 0.0F, 0.0F, -0.05F));
        head.addChild("upper0", ModelPartBuilder.create().uv(690, 201).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 8.0F, 5.0F).uv(840, 175).cuboid(-2.0F, 5.0F, -2.0F, 4.0F, 4.0F, 4.0F).uv(547, 107).cuboid(-1.0F, 9.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(-14.0F, 4.0F, 2.0F, 0.0F, 0.0F, 0.0F));
        head.addChild("upper1", ModelPartBuilder.create().uv(325, 281).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 9.0F, 5.0F).uv(692, 221).cuboid(-2.0F, 6.0F, -2.0F, 4.0F, 5.0F, 4.0F).uv(433, 79).cuboid(-1.0F, 11.0F, -1.0F, 2.0F, 4.0F, 2.0F), ModelTransform.of(-5.0F, 4.0F, 2.0F, 0.0F, 0.0F, 0.0F));
        head.addChild("upper2", ModelPartBuilder.create().uv(281, 345).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 8.0F, 5.0F).uv(852, 171).cuboid(-2.0F, 5.0F, -2.0F, 4.0F, 4.0F, 4.0F).uv(82, 252).cuboid(-1.0F, 9.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(5.0F, 4.0F, 2.0F, 0.0F, 0.0F, 0.0F));
        head.addChild("upper3", ModelPartBuilder.create().uv(22, 0).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 11.0F, 5.0F).uv(928, 0).cuboid(-2.0F, 8.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(433, 85).cuboid(-1.0F, 14.0F, -1.0F, 2.0F, 4.0F, 2.0F), ModelTransform.of(14.0F, 4.0F, 2.0F, 0.0F, 0.0F, 0.0F));
        // feelers at its chin, out to the sides and back along the jaw, with a light at the end of each
        ModelPartData feeler0Left = jaw.addChild("feeler0_left", ModelPartBuilder.create().uv(555, 77).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 30.0F, 4.0F), ModelTransform.of(26.0F, 15.0F, -124.0F, 0.92F, 0.0F, -0.95F));
        ModelPartData feeler0Right = jaw.addChild("feeler0_right", ModelPartBuilder.create().uv(555, 77).mirrored().cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 30.0F, 4.0F), ModelTransform.of(-26.0F, 15.0F, -124.0F, 0.92F, 0.0F, 0.95F));
        ModelPartData feelerb0Left = feeler0Left.addChild("feelerb0_left", ModelPartBuilder.create().uv(226, 257).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 32.0F, 3.0F), ModelTransform.of(0.0F, 29.0F, 0.0F, 0.36F, 0.0F, 0.0F));
        ModelPartData feelerb0Right = feeler0Right.addChild("feelerb0_right", ModelPartBuilder.create().uv(226, 257).mirrored().cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 32.0F, 3.0F), ModelTransform.of(0.0F, 29.0F, 0.0F, 0.36F, 0.0F, 0.0F));
        ModelPartData feelerc0Left = feelerb0Left.addChild("feelerc0_left", ModelPartBuilder.create().uv(596, 113).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 30.0F, 2.0F), ModelTransform.of(0.0F, 31.0F, 0.0F, 0.2F, 0.0F, 0.0F));
        ModelPartData feelerc0Right = feelerb0Right.addChild("feelerc0_right", ModelPartBuilder.create().uv(596, 113).mirrored().cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 30.0F, 2.0F), ModelTransform.of(0.0F, 31.0F, 0.0F, 0.2F, 0.0F, 0.0F));
        feelerc0Left.addChild("bud0_left", ModelPartBuilder.create().uv(776, 35).cuboid(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F), ModelTransform.pivot(0.0F, 30.0F, 0.0F));
        feelerc0Right.addChild("bud0_right", ModelPartBuilder.create().uv(776, 35).mirrored().cuboid(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F), ModelTransform.pivot(0.0F, 30.0F, 0.0F));
        ModelPartData feeler1Left = jaw.addChild("feeler1_left", ModelPartBuilder.create().uv(0, 332).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 24.0F, 4.0F), ModelTransform.of(37.0F, 19.0F, -92.0F, 0.92F, 0.0F, -0.8F));
        ModelPartData feeler1Right = jaw.addChild("feeler1_right", ModelPartBuilder.create().uv(0, 332).mirrored().cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 24.0F, 4.0F), ModelTransform.of(-37.0F, 19.0F, -92.0F, 0.92F, 0.0F, 0.8F));
        ModelPartData feelerb1Left = feeler1Left.addChild("feelerb1_left", ModelPartBuilder.create().uv(114, 54).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 25.0F, 3.0F), ModelTransform.of(0.0F, 23.0F, 0.0F, 0.36F, 0.0F, 0.0F));
        ModelPartData feelerb1Right = feeler1Right.addChild("feelerb1_right", ModelPartBuilder.create().uv(114, 54).mirrored().cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 25.0F, 3.0F), ModelTransform.of(0.0F, 23.0F, 0.0F, 0.36F, 0.0F, 0.0F));
        ModelPartData feelerc1Left = feelerb1Left.addChild("feelerc1_left", ModelPartBuilder.create().uv(301, 332).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 24.0F, 2.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.2F, 0.0F, 0.0F));
        ModelPartData feelerc1Right = feelerb1Right.addChild("feelerc1_right", ModelPartBuilder.create().uv(301, 332).mirrored().cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 24.0F, 2.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.2F, 0.0F, 0.0F));
        feelerc1Left.addChild("bud1_left", ModelPartBuilder.create().uv(61, 332).cuboid(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        feelerc1Right.addChild("bud1_right", ModelPartBuilder.create().uv(61, 332).mirrored().cuboid(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        // its long back, link after link: each a broad box, a narrower one on it, and the belly under it
        ModelPartData trunk = root.addChild("trunk", ModelPartBuilder.create().uv(0, 0).cuboid(-50.0F, -22.0F, 0.0F, 100.0F, 51.0F, 129.0F).uv(0, 180).cuboid(-36.0F, -44.0F, -0.2F, 72.0F, 23.0F, 129.0F).uv(0, 332).cuboid(-38.0F, 28.0F, -0.4F, 76.0F, 14.0F, 129.0F), ModelTransform.pivot(0.0F, -28.0F, 146.0F));
        trunk.addChild("side0", ModelPartBuilder.create().uv(346, 159).cuboid(-53.0F, -11.0F, 6.0F, 106.0F, 28.0F, 112.0F), ModelTransform.NONE);
        trunk.addChild("hump0", ModelPartBuilder.create().uv(302, 400).cuboid(-24.0F, -51.0F, 12.0F, 48.0F, 8.0F, 108.0F), ModelTransform.NONE);
        trunk.addChild("under0", ModelPartBuilder.create().uv(710, 51).cuboid(-23.0F, 41.0F, 8.0F, 46.0F, 6.0F, 108.0F), ModelTransform.NONE);
        ModelPartData waist = trunk.addChild("waist", ModelPartBuilder.create().uv(458, 0).cuboid(-45.0F, -20.0F, 0.0F, 90.0F, 46.0F, 113.0F).uv(669, 186).cuboid(-32.0F, -39.0F, -0.2F, 64.0F, 20.0F, 113.0F).uv(472, 325).cuboid(-33.0F, 25.0F, -0.4F, 66.0F, 12.0F, 113.0F), ModelTransform.pivot(0.0F, 0.0F, 120.0F));
        waist.addChild("side1", ModelPartBuilder.create().uv(0, 475).cuboid(-48.0F, -10.0F, 6.0F, 96.0F, 26.0F, 96.0F), ModelTransform.NONE);
        waist.addChild("hump1", ModelPartBuilder.create().uv(0, 702).cuboid(-21.0F, -45.0F, 4.0F, 42.0F, 7.0F, 100.0F), ModelTransform.NONE);
        waist.addChild("under1", ModelPartBuilder.create().uv(722, 463).cuboid(-20.0F, 36.0F, 8.0F, 40.0F, 5.0F, 92.0F), ModelTransform.NONE);
        ModelPartData loin = waist.addChild("loin", ModelPartBuilder.create().uv(301, 299).cuboid(-37.0F, -17.0F, 0.0F, 74.0F, 38.0F, 101.0F).uv(717, 319).cuboid(-26.0F, -32.0F, -0.2F, 52.0F, 16.0F, 101.0F).uv(231, 607).cuboid(-26.0F, 20.0F, -0.4F, 52.0F, 10.0F, 101.0F), ModelTransform.pivot(0.0F, 0.0F, 104.0F));
        loin.addChild("side2", ModelPartBuilder.create().uv(530, 450).cuboid(-39.0F, -8.0F, 6.0F, 78.0F, 21.0F, 84.0F), ModelTransform.NONE);
        loin.addChild("hump2", ModelPartBuilder.create().uv(735, 573).cuboid(-17.0F, -37.0F, 4.0F, 34.0F, 6.0F, 88.0F), ModelTransform.NONE);
        loin.addChild("under2", ModelPartBuilder.create().uv(204, 833).cuboid(-16.0F, 29.0F, 8.0F, 32.0F, 4.0F, 80.0F), ModelTransform.NONE);
        ModelPartData stem = loin.addChild("stem", ModelPartBuilder.create().uv(293, 516).cuboid(-27.0F, -13.0F, 0.0F, 54.0F, 28.0F, 91.0F).uv(241, 635).cuboid(-18.0F, -24.0F, -0.2F, 36.0F, 12.0F, 91.0F).uv(410, 661).cuboid(-18.0F, 14.0F, -0.4F, 36.0F, 7.0F, 91.0F, new Dilation(-0.15F)), ModelTransform.pivot(0.0F, 0.0F, 92.0F));
        stem.addChild("side3", ModelPartBuilder.create().uv(242, 759).cuboid(-29.0F, -6.0F, 6.0F, 58.0F, 15.0F, 74.0F), ModelTransform.NONE);
        stem.addChild("hump3", ModelPartBuilder.create().uv(763, 667).cuboid(-12.0F, -28.0F, 4.0F, 24.0F, 5.0F, 78.0F), ModelTransform.NONE);
        stem.addChild("under3", ModelPartBuilder.create().uv(156, 917).cuboid(-11.0F, 20.0F, 8.0F, 22.0F, 3.0F, 70.0F), ModelTransform.NONE);
        ModelPartData stalk = stem.addChild("stalk", ModelPartBuilder.create().uv(329, 0).cuboid(-17.0F, -9.0F, 0.0F, 34.0F, 19.0F, 79.0F).uv(0, 332).cuboid(-11.0F, -16.0F, -0.2F, 22.0F, 8.0F, 79.0F).uv(405, 769).cuboid(-11.0F, 9.0F, -0.4F, 22.0F, 5.0F, 79.0F), ModelTransform.pivot(0.0F, 0.0F, 82.0F));
        ModelPartData whip = stalk.addChild("whip", ModelPartBuilder.create().uv(865, 667).cuboid(-9.0F, -6.0F, 0.0F, 18.0F, 12.0F, 61.0F).uv(873, 757).cuboid(-5.0F, -10.0F, -0.2F, 10.0F, 5.0F, 61.0F).uv(752, 818).cuboid(-5.0F, 5.0F, -0.4F, 10.0F, 3.0F, 61.0F), ModelTransform.pivot(0.0F, 0.0F, 70.0F));
        // a girdle of bone behind the head, which carries the great fins
        trunk.addChild("girdle_left", ModelPartBuilder.create().uv(550, 333).cuboid(-4.0F, -26.0F, -4.0F, 7.0F, 54.0F, 13.0F).uv(834, 32).cuboid(-3.0F, -20.0F, 7.0F, 5.0F, 40.0F, 9.0F), ModelTransform.of(50.0F, 2.0F, 6.0F, 0.0F, 0.06F, 0.03F));
        trunk.addChild("girdle_right", ModelPartBuilder.create().uv(550, 333).mirrored().cuboid(-3.0F, -26.0F, -4.0F, 7.0F, 54.0F, 13.0F).uv(834, 32).mirrored().cuboid(-2.0F, -20.0F, 7.0F, 5.0F, 40.0F, 9.0F), ModelTransform.of(-50.0F, 2.0F, 6.0F, 0.0F, -0.06F, -0.03F));
        trunk.addChild("collar0", ModelPartBuilder.create().uv(846, 268).cuboid(-29.0F, -5.0F, -8.0F, 58.0F, 8.0F, 18.0F).uv(732, 165).cuboid(-20.0F, -8.0F, -4.4F, 40.0F, 5.0F, 14.0F), ModelTransform.of(0.0F, -47.0F, 8.0F, 0.12F, 0.0F, 0.0F));
        trunk.addChild("collar1_left", ModelPartBuilder.create().uv(0, 388).cuboid(-12.0F, -4.0F, -6.0F, 24.0F, 8.0F, 15.0F), ModelTransform.of(39.0F, -34.0F, 7.0F, 0.05F, 0.0F, 0.78F));
        trunk.addChild("collar1_right", ModelPartBuilder.create().uv(0, 388).mirrored().cuboid(-12.0F, -4.0F, -6.0F, 24.0F, 8.0F, 15.0F), ModelTransform.of(-39.0F, -34.0F, 7.0F, 0.05F, 0.0F, -0.78F));
        // plates of bone along its shoulders
        trunk.addChild("platel_left_0", ModelPartBuilder.create().uv(101, 380).cuboid(-8.0F, -4.0F, 0.0F, 16.0F, 7.0F, 24.0F).uv(590, 358).cuboid(-4.0F, -9.0F, 4.8F, 8.0F, 6.0F, 19.0F).uv(627, 113).cuboid(-1.5F, -15.0F, 12.0F, 3.0F, 7.0F, 14.0F), ModelTransform.of(43.0F, -21.0F, 18.0F, 0.1F, 0.03F, 0.62F));
        trunk.addChild("platel_right_0", ModelPartBuilder.create().uv(101, 380).mirrored().cuboid(-8.0F, -4.0F, 0.0F, 16.0F, 7.0F, 24.0F).uv(590, 358).mirrored().cuboid(-4.0F, -9.0F, 4.8F, 8.0F, 6.0F, 19.0F).uv(627, 113).mirrored().cuboid(-1.5F, -15.0F, 12.0F, 3.0F, 7.0F, 14.0F), ModelTransform.of(-43.0F, -21.0F, 18.0F, 0.1F, -0.03F, -0.62F));
        trunk.addChild("platel_left_1", ModelPartBuilder.create().uv(101, 380).cuboid(-8.0F, -4.0F, 0.0F, 16.0F, 7.0F, 24.0F).uv(590, 358).cuboid(-4.0F, -9.0F, 4.8F, 8.0F, 6.0F, 19.0F).uv(627, 113).cuboid(-1.5F, -15.0F, 12.0F, 3.0F, 7.0F, 14.0F), ModelTransform.of(43.0F, -21.0F, 44.0F, 0.1F, 0.03F, 0.62F));
        trunk.addChild("platel_right_1", ModelPartBuilder.create().uv(101, 380).mirrored().cuboid(-8.0F, -4.0F, 0.0F, 16.0F, 7.0F, 24.0F).uv(590, 358).mirrored().cuboid(-4.0F, -9.0F, 4.8F, 8.0F, 6.0F, 19.0F).uv(627, 113).mirrored().cuboid(-1.5F, -15.0F, 12.0F, 3.0F, 7.0F, 14.0F), ModelTransform.of(-43.0F, -21.0F, 44.0F, 0.1F, -0.03F, -0.62F));
        trunk.addChild("platel_left_2", ModelPartBuilder.create().uv(101, 380).cuboid(-8.0F, -4.0F, 0.0F, 16.0F, 7.0F, 24.0F).uv(590, 358).cuboid(-4.0F, -9.0F, 4.8F, 8.0F, 6.0F, 19.0F).uv(627, 113).cuboid(-1.5F, -15.0F, 12.0F, 3.0F, 7.0F, 14.0F), ModelTransform.of(43.0F, -21.0F, 70.0F, 0.1F, 0.03F, 0.62F));
        trunk.addChild("platel_right_2", ModelPartBuilder.create().uv(101, 380).mirrored().cuboid(-8.0F, -4.0F, 0.0F, 16.0F, 7.0F, 24.0F).uv(590, 358).mirrored().cuboid(-4.0F, -9.0F, 4.8F, 8.0F, 6.0F, 19.0F).uv(627, 113).mirrored().cuboid(-1.5F, -15.0F, 12.0F, 3.0F, 7.0F, 14.0F), ModelTransform.of(-43.0F, -21.0F, 70.0F, 0.1F, -0.03F, -0.62F));
        trunk.addChild("platel_left_3", ModelPartBuilder.create().uv(101, 380).cuboid(-8.0F, -4.0F, 0.0F, 16.0F, 7.0F, 24.0F).uv(590, 358).cuboid(-4.0F, -9.0F, 4.8F, 8.0F, 6.0F, 19.0F).uv(627, 113).cuboid(-1.5F, -15.0F, 12.0F, 3.0F, 7.0F, 14.0F), ModelTransform.of(43.0F, -21.0F, 96.0F, 0.1F, 0.03F, 0.62F));
        trunk.addChild("platel_right_3", ModelPartBuilder.create().uv(101, 380).mirrored().cuboid(-8.0F, -4.0F, 0.0F, 16.0F, 7.0F, 24.0F).uv(590, 358).mirrored().cuboid(-4.0F, -9.0F, 4.8F, 8.0F, 6.0F, 19.0F).uv(627, 113).mirrored().cuboid(-1.5F, -15.0F, 12.0F, 3.0F, 7.0F, 14.0F), ModelTransform.of(-43.0F, -21.0F, 96.0F, 0.1F, -0.03F, -0.62F));
        trunk.addChild("keelm_left_0", ModelPartBuilder.create().uv(288, 475).cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(46.0F, 27.0F, 18.0F, 0.08F, 0.02F, 1.95F));
        trunk.addChild("keelm_right_0", ModelPartBuilder.create().uv(288, 475).mirrored().cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).mirrored().cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).mirrored().cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(-46.0F, 27.0F, 18.0F, 0.08F, -0.02F, -1.95F));
        trunk.addChild("keelm_left_1", ModelPartBuilder.create().uv(288, 475).cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(46.0F, 27.0F, 44.0F, 0.08F, 0.02F, 1.95F));
        trunk.addChild("keelm_right_1", ModelPartBuilder.create().uv(288, 475).mirrored().cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).mirrored().cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).mirrored().cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(-46.0F, 27.0F, 44.0F, 0.08F, -0.02F, -1.95F));
        trunk.addChild("keelm_left_2", ModelPartBuilder.create().uv(288, 475).cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(46.0F, 27.0F, 70.0F, 0.08F, 0.02F, 1.95F));
        trunk.addChild("keelm_right_2", ModelPartBuilder.create().uv(288, 475).mirrored().cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).mirrored().cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).mirrored().cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(-46.0F, 27.0F, 70.0F, 0.08F, -0.02F, -1.95F));
        trunk.addChild("keelm_left_3", ModelPartBuilder.create().uv(288, 475).cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(46.0F, 27.0F, 96.0F, 0.08F, 0.02F, 1.95F));
        trunk.addChild("keelm_right_3", ModelPartBuilder.create().uv(288, 475).mirrored().cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).mirrored().cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).mirrored().cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(-46.0F, 27.0F, 96.0F, 0.08F, -0.02F, -1.95F));
        waist.addChild("platel_left_4", ModelPartBuilder.create().uv(101, 380).cuboid(-8.0F, -4.0F, 0.0F, 16.0F, 7.0F, 24.0F).uv(590, 358).cuboid(-4.0F, -9.0F, 4.8F, 8.0F, 6.0F, 19.0F).uv(627, 113).cuboid(-1.5F, -15.0F, 12.0F, 3.0F, 7.0F, 14.0F), ModelTransform.of(38.0F, -19.0F, 4.0F, 0.1F, 0.03F, 0.62F));
        waist.addChild("platel_right_4", ModelPartBuilder.create().uv(101, 380).mirrored().cuboid(-8.0F, -4.0F, 0.0F, 16.0F, 7.0F, 24.0F).uv(590, 358).mirrored().cuboid(-4.0F, -9.0F, 4.8F, 8.0F, 6.0F, 19.0F).uv(627, 113).mirrored().cuboid(-1.5F, -15.0F, 12.0F, 3.0F, 7.0F, 14.0F), ModelTransform.of(-38.0F, -19.0F, 4.0F, 0.1F, -0.03F, -0.62F));
        waist.addChild("platel_left_5", ModelPartBuilder.create().uv(101, 380).cuboid(-8.0F, -4.0F, 0.0F, 16.0F, 7.0F, 24.0F).uv(590, 358).cuboid(-4.0F, -9.0F, 4.8F, 8.0F, 6.0F, 19.0F).uv(627, 113).cuboid(-1.5F, -15.0F, 12.0F, 3.0F, 7.0F, 14.0F), ModelTransform.of(38.0F, -19.0F, 34.0F, 0.1F, 0.03F, 0.62F));
        waist.addChild("platel_right_5", ModelPartBuilder.create().uv(101, 380).mirrored().cuboid(-8.0F, -4.0F, 0.0F, 16.0F, 7.0F, 24.0F).uv(590, 358).mirrored().cuboid(-4.0F, -9.0F, 4.8F, 8.0F, 6.0F, 19.0F).uv(627, 113).mirrored().cuboid(-1.5F, -15.0F, 12.0F, 3.0F, 7.0F, 14.0F), ModelTransform.of(-38.0F, -19.0F, 34.0F, 0.1F, -0.03F, -0.62F));
        waist.addChild("platel_left_6", ModelPartBuilder.create().uv(101, 380).cuboid(-8.0F, -4.0F, 0.0F, 16.0F, 7.0F, 24.0F).uv(590, 358).cuboid(-4.0F, -9.0F, 4.8F, 8.0F, 6.0F, 19.0F).uv(627, 113).cuboid(-1.5F, -15.0F, 12.0F, 3.0F, 7.0F, 14.0F), ModelTransform.of(38.0F, -19.0F, 64.0F, 0.1F, 0.03F, 0.62F));
        waist.addChild("platel_right_6", ModelPartBuilder.create().uv(101, 380).mirrored().cuboid(-8.0F, -4.0F, 0.0F, 16.0F, 7.0F, 24.0F).uv(590, 358).mirrored().cuboid(-4.0F, -9.0F, 4.8F, 8.0F, 6.0F, 19.0F).uv(627, 113).mirrored().cuboid(-1.5F, -15.0F, 12.0F, 3.0F, 7.0F, 14.0F), ModelTransform.of(-38.0F, -19.0F, 64.0F, 0.1F, -0.03F, -0.62F));
        waist.addChild("keelm_left_4", ModelPartBuilder.create().uv(288, 475).cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(41.0F, 24.0F, 4.0F, 0.08F, 0.02F, 1.95F));
        waist.addChild("keelm_right_4", ModelPartBuilder.create().uv(288, 475).mirrored().cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).mirrored().cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).mirrored().cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(-41.0F, 24.0F, 4.0F, 0.08F, -0.02F, -1.95F));
        waist.addChild("keelm_left_5", ModelPartBuilder.create().uv(288, 475).cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(41.0F, 24.0F, 30.0F, 0.08F, 0.02F, 1.95F));
        waist.addChild("keelm_right_5", ModelPartBuilder.create().uv(288, 475).mirrored().cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).mirrored().cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).mirrored().cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(-41.0F, 24.0F, 30.0F, 0.08F, -0.02F, -1.95F));
        waist.addChild("keelm_left_6", ModelPartBuilder.create().uv(288, 475).cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(41.0F, 24.0F, 56.0F, 0.08F, 0.02F, 1.95F));
        waist.addChild("keelm_right_6", ModelPartBuilder.create().uv(288, 475).mirrored().cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).mirrored().cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).mirrored().cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(-41.0F, 24.0F, 56.0F, 0.08F, -0.02F, -1.95F));
        waist.addChild("keelm_left_7", ModelPartBuilder.create().uv(288, 475).cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(41.0F, 24.0F, 82.0F, 0.08F, 0.02F, 1.95F));
        waist.addChild("keelm_right_7", ModelPartBuilder.create().uv(288, 475).mirrored().cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(0, 0).mirrored().cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(920, 15).mirrored().cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(-41.0F, 24.0F, 82.0F, 0.08F, -0.02F, -1.95F));
        loin.addChild("platem_left_0", ModelPartBuilder.create().uv(0, 597).cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(751, 0).cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(838, 90).cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(32.0F, -16.0F, 2.0F, 0.1F, 0.03F, 0.62F));
        loin.addChild("platem_right_0", ModelPartBuilder.create().uv(0, 597).mirrored().cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(751, 0).mirrored().cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(838, 90).mirrored().cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(-32.0F, -16.0F, 2.0F, 0.1F, -0.03F, -0.62F));
        loin.addChild("platem_left_1", ModelPartBuilder.create().uv(0, 597).cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(751, 0).cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(838, 90).cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(32.0F, -16.0F, 27.0F, 0.1F, 0.03F, 0.62F));
        loin.addChild("platem_right_1", ModelPartBuilder.create().uv(0, 597).mirrored().cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(751, 0).mirrored().cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(838, 90).mirrored().cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(-32.0F, -16.0F, 27.0F, 0.1F, -0.03F, -0.62F));
        loin.addChild("platem_left_2", ModelPartBuilder.create().uv(0, 597).cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(751, 0).cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(838, 90).cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(32.0F, -16.0F, 52.0F, 0.1F, 0.03F, 0.62F));
        loin.addChild("platem_right_2", ModelPartBuilder.create().uv(0, 597).mirrored().cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(751, 0).mirrored().cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(838, 90).mirrored().cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(-32.0F, -16.0F, 52.0F, 0.1F, -0.03F, -0.62F));
        loin.addChild("platem_left_3", ModelPartBuilder.create().uv(0, 597).cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(751, 0).cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(838, 90).cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(32.0F, -16.0F, 77.0F, 0.1F, 0.03F, 0.62F));
        loin.addChild("platem_right_3", ModelPartBuilder.create().uv(0, 597).mirrored().cuboid(-6.0F, -3.0F, 0.0F, 12.0F, 6.0F, 20.0F).uv(751, 0).mirrored().cuboid(-3.0F, -8.0F, 3.8F, 6.0F, 6.0F, 16.0F).uv(838, 90).mirrored().cuboid(-1.0F, -12.0F, 10.0F, 2.0F, 5.0F, 11.0F), ModelTransform.of(-32.0F, -16.0F, 77.0F, 0.1F, -0.03F, -0.62F));
        loin.addChild("keels_left_0", ModelPartBuilder.create().uv(803, 81).cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(874, 32).cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(34.4F, 19.0F, 4.0F, 0.08F, 0.02F, 1.95F));
        loin.addChild("keels_right_0", ModelPartBuilder.create().uv(803, 81).mirrored().cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(874, 32).mirrored().cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(-34.4F, 19.0F, 4.0F, 0.08F, -0.02F, -1.95F));
        loin.addChild("keels_left_1", ModelPartBuilder.create().uv(803, 81).cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(874, 32).cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(34.4F, 19.0F, 24.0F, 0.08F, 0.02F, 1.95F));
        loin.addChild("keels_right_1", ModelPartBuilder.create().uv(803, 81).mirrored().cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(874, 32).mirrored().cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(-34.4F, 19.0F, 24.0F, 0.08F, -0.02F, -1.95F));
        loin.addChild("keels_left_2", ModelPartBuilder.create().uv(803, 81).cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(874, 32).cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(34.4F, 19.0F, 44.0F, 0.08F, 0.02F, 1.95F));
        loin.addChild("keels_right_2", ModelPartBuilder.create().uv(803, 81).mirrored().cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(874, 32).mirrored().cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(-34.4F, 19.0F, 44.0F, 0.08F, -0.02F, -1.95F));
        loin.addChild("keels_left_3", ModelPartBuilder.create().uv(803, 81).cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(874, 32).cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(34.4F, 19.0F, 64.0F, 0.08F, 0.02F, 1.95F));
        loin.addChild("keels_right_3", ModelPartBuilder.create().uv(803, 81).mirrored().cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(874, 32).mirrored().cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(-34.4F, 19.0F, 64.0F, 0.08F, -0.02F, -1.95F));
        stem.addChild("plates_left_0", ModelPartBuilder.create().uv(157, 380).cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(46, 332).cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(23.6F, -12.0F, 4.0F, 0.1F, 0.03F, 0.62F));
        stem.addChild("plates_right_0", ModelPartBuilder.create().uv(157, 380).mirrored().cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(46, 332).mirrored().cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(-23.6F, -12.0F, 4.0F, 0.1F, -0.03F, -0.62F));
        stem.addChild("plates_left_1", ModelPartBuilder.create().uv(157, 380).cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(46, 332).cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(23.6F, -12.0F, 23.0F, 0.1F, 0.03F, 0.62F));
        stem.addChild("plates_right_1", ModelPartBuilder.create().uv(157, 380).mirrored().cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(46, 332).mirrored().cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(-23.6F, -12.0F, 23.0F, 0.1F, -0.03F, -0.62F));
        stem.addChild("plates_left_2", ModelPartBuilder.create().uv(157, 380).cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(46, 332).cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(23.6F, -12.0F, 42.0F, 0.1F, 0.03F, 0.62F));
        stem.addChild("plates_right_2", ModelPartBuilder.create().uv(157, 380).mirrored().cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(46, 332).mirrored().cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(-23.6F, -12.0F, 42.0F, 0.1F, -0.03F, -0.62F));
        stem.addChild("plates_left_3", ModelPartBuilder.create().uv(157, 380).cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(46, 332).cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(23.6F, -12.0F, 61.0F, 0.1F, 0.03F, 0.62F));
        stem.addChild("plates_right_3", ModelPartBuilder.create().uv(157, 380).mirrored().cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 5.0F, 15.0F).uv(46, 332).mirrored().cuboid(-2.0F, -7.0F, 3.8F, 4.0F, 5.0F, 11.0F), ModelTransform.of(-23.6F, -12.0F, 61.0F, 0.1F, -0.03F, -0.62F));
        stem.addChild("keelt_left_0", ModelPartBuilder.create().uv(508, 98).cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(825, 101).cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(24.4F, 13.0F, 6.0F, 0.08F, 0.02F, 1.95F));
        stem.addChild("keelt_right_0", ModelPartBuilder.create().uv(508, 98).mirrored().cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(825, 101).mirrored().cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(-24.4F, 13.0F, 6.0F, 0.08F, -0.02F, -1.95F));
        stem.addChild("keelt_left_1", ModelPartBuilder.create().uv(508, 98).cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(825, 101).cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(24.4F, 13.0F, 24.0F, 0.08F, 0.02F, 1.95F));
        stem.addChild("keelt_right_1", ModelPartBuilder.create().uv(508, 98).mirrored().cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(825, 101).mirrored().cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(-24.4F, 13.0F, 24.0F, 0.08F, -0.02F, -1.95F));
        stem.addChild("keelt_left_2", ModelPartBuilder.create().uv(508, 98).cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(825, 101).cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(24.4F, 13.0F, 42.0F, 0.08F, 0.02F, 1.95F));
        stem.addChild("keelt_right_2", ModelPartBuilder.create().uv(508, 98).mirrored().cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(825, 101).mirrored().cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(-24.4F, 13.0F, 42.0F, 0.08F, -0.02F, -1.95F));
        stem.addChild("keelt_left_3", ModelPartBuilder.create().uv(508, 98).cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(825, 101).cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(24.4F, 13.0F, 60.0F, 0.08F, 0.02F, 1.95F));
        stem.addChild("keelt_right_3", ModelPartBuilder.create().uv(508, 98).mirrored().cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(825, 101).mirrored().cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(-24.4F, 13.0F, 60.0F, 0.08F, -0.02F, -1.95F));
        stalk.addChild("platet_left_0", ModelPartBuilder.create().uv(912, 0).cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(405, 212).cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(13.6F, -8.0F, 6.0F, 0.1F, 0.03F, 0.62F));
        stalk.addChild("platet_right_0", ModelPartBuilder.create().uv(912, 0).mirrored().cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(405, 212).mirrored().cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(-13.6F, -8.0F, 6.0F, 0.1F, -0.03F, -0.62F));
        stalk.addChild("platet_left_1", ModelPartBuilder.create().uv(912, 0).cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(405, 212).cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(13.6F, -8.0F, 21.0F, 0.1F, 0.03F, 0.62F));
        stalk.addChild("platet_right_1", ModelPartBuilder.create().uv(912, 0).mirrored().cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(405, 212).mirrored().cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(-13.6F, -8.0F, 21.0F, 0.1F, -0.03F, -0.62F));
        stalk.addChild("platet_left_2", ModelPartBuilder.create().uv(912, 0).cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(405, 212).cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(13.6F, -8.0F, 36.0F, 0.1F, 0.03F, 0.62F));
        stalk.addChild("platet_right_2", ModelPartBuilder.create().uv(912, 0).mirrored().cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(405, 212).mirrored().cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(-13.6F, -8.0F, 36.0F, 0.1F, -0.03F, -0.62F));
        stalk.addChild("platet_left_3", ModelPartBuilder.create().uv(912, 0).cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(405, 212).cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(13.6F, -8.0F, 51.0F, 0.1F, 0.03F, 0.62F));
        stalk.addChild("platet_right_3", ModelPartBuilder.create().uv(912, 0).mirrored().cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(405, 212).mirrored().cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(-13.6F, -8.0F, 51.0F, 0.1F, -0.03F, -0.62F));
        whip.addChild("platet_left_4", ModelPartBuilder.create().uv(912, 0).cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(405, 212).cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(5.6F, -5.0F, 2.0F, 0.1F, 0.03F, 0.62F));
        whip.addChild("platet_right_4", ModelPartBuilder.create().uv(912, 0).mirrored().cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(405, 212).mirrored().cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(-5.6F, -5.0F, 2.0F, 0.1F, -0.03F, -0.62F));
        whip.addChild("platet_left_5", ModelPartBuilder.create().uv(912, 0).cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(405, 212).cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(5.6F, -5.0F, 18.0F, 0.1F, 0.03F, 0.62F));
        whip.addChild("platet_right_5", ModelPartBuilder.create().uv(912, 0).mirrored().cuboid(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 11.0F).uv(405, 212).mirrored().cuboid(-1.0F, -5.0F, 2.8F, 2.0F, 4.0F, 8.0F), ModelTransform.of(-5.6F, -5.0F, 18.0F, 0.1F, -0.03F, -0.62F));
        // a sail along the middle of its back: a ray and a web, a ray and a web
        trunk.addChild("sail_0", ModelPartBuilder.create().uv(992, 0).cuboid(0.12F, -46.0F, 0.0F, 0.0F, 48.0F, 25.0F, Flat.X).uv(402, 400).cuboid(-1.0F, -53.0F, -2.0F, 2.0F, 55.0F, 2.0F), ModelTransform.of(0.0F, -47.0F, 8.0F, -0.42F, 0.0F, 0.0F));
        trunk.addChild("sail_1", ModelPartBuilder.create().uv(544, 0).cuboid(-0.12F, -50.0F, 0.0F, 0.0F, 52.0F, 25.0F, Flat.X).uv(391, 332).cuboid(-1.0F, -57.0F, -2.0F, 2.0F, 59.0F, 2.0F), ModelTransform.of(0.0F, -47.0F, 31.0F, -0.42F, 0.0F, 0.0F));
        trunk.addChild("sail_2", ModelPartBuilder.create().uv(408, 54).cuboid(0.12F, -48.0F, 0.0F, 0.0F, 50.0F, 25.0F, Flat.X).uv(86, 475).cuboid(-1.0F, -55.0F, -2.0F, 2.0F, 57.0F, 2.0F), ModelTransform.of(0.0F, -47.0F, 54.0F, -0.42F, 0.0F, 0.0F));
        trunk.addChild("sail_3", ModelPartBuilder.create().uv(670, 134).cuboid(-0.12F, -44.0F, 0.0F, 0.0F, 46.0F, 25.0F, Flat.X).uv(458, 400).cuboid(-1.0F, -51.0F, -2.0F, 2.0F, 53.0F, 2.0F), ModelTransform.of(0.0F, -47.0F, 77.0F, -0.42F, 0.0F, 0.0F));
        trunk.addChild("sail_4", ModelPartBuilder.create().uv(329, 9).cuboid(0.12F, -40.0F, 0.0F, 0.0F, 42.0F, 25.0F, Flat.X).uv(449, 220).cuboid(-1.0F, -47.0F, -2.0F, 2.0F, 49.0F, 2.0F), ModelTransform.of(0.0F, -47.0F, 100.0F, -0.42F, 0.0F, 0.0F));
        waist.addChild("sail_5", ModelPartBuilder.create().uv(74, 189).cuboid(-0.12F, -36.0F, 0.0F, 0.0F, 38.0F, 25.0F, Flat.X).uv(1008, 248).cuboid(-1.0F, -43.0F, -2.0F, 2.0F, 45.0F, 2.0F), ModelTransform.of(0.0F, -42.0F, 4.0F, -0.42F, 0.0F, 0.0F));
        waist.addChild("sail_6", ModelPartBuilder.create().uv(99, 189).cuboid(0.12F, -34.0F, 0.0F, 0.0F, 36.0F, 25.0F, Flat.X).uv(120, 250).cuboid(-1.0F, -41.0F, -2.0F, 2.0F, 43.0F, 2.0F), ModelTransform.of(0.0F, -42.0F, 27.0F, -0.42F, 0.0F, 0.0F));
        waist.addChild("sail_7", ModelPartBuilder.create().uv(201, 155).cuboid(-0.12F, -32.0F, 0.0F, 0.0F, 34.0F, 25.0F, Flat.X).uv(397, 0).cuboid(-1.0F, -39.0F, -2.0F, 2.0F, 41.0F, 2.0F), ModelTransform.of(0.0F, -42.0F, 50.0F, -0.42F, 0.0F, 0.0F));
        waist.addChild("sail_8", ModelPartBuilder.create().uv(571, 88).cuboid(0.12F, -30.0F, 0.0F, 0.0F, 32.0F, 25.0F, Flat.X).uv(197, 352).cuboid(-1.0F, -37.0F, -2.0F, 2.0F, 39.0F, 2.0F), ModelTransform.of(0.0F, -42.0F, 73.0F, -0.42F, 0.0F, 0.0F));
        loin.addChild("sail_9", ModelPartBuilder.create().uv(433, 73).cuboid(-0.12F, -28.0F, 0.0F, 0.0F, 30.0F, 25.0F, Flat.X).uv(0, 256).cuboid(-1.0F, -35.0F, -2.0F, 2.0F, 37.0F, 2.0F), ModelTransform.of(0.0F, -35.0F, -4.0F, -0.42F, 0.0F, 0.0F));
        loin.addChild("sail_10", ModelPartBuilder.create().uv(405, 155).cuboid(0.12F, -26.0F, 0.0F, 0.0F, 28.0F, 25.0F, Flat.X).uv(289, 400).cuboid(-1.0F, -33.0F, -2.0F, 2.0F, 35.0F, 2.0F), ModelTransform.of(0.0F, -35.0F, 19.0F, -0.42F, 0.0F, 0.0F));
        loin.addChild("sail_11", ModelPartBuilder.create().uv(354, 27).cuboid(-0.12F, -25.0F, 0.0F, 0.0F, 27.0F, 25.0F, Flat.X).uv(466, 400).cuboid(-1.0F, -32.0F, -2.0F, 2.0F, 34.0F, 2.0F), ModelTransform.of(0.0F, -35.0F, 42.0F, -0.42F, 0.0F, 0.0F));
        loin.addChild("sail_12", ModelPartBuilder.create().uv(379, 27).cuboid(0.12F, -24.0F, 0.0F, 0.0F, 26.0F, 25.0F, Flat.X).uv(785, 299).cuboid(-1.0F, -31.0F, -2.0F, 2.0F, 33.0F, 2.0F), ModelTransform.of(0.0F, -35.0F, 65.0F, -0.42F, 0.0F, 0.0F));
        stem.addChild("sail_13", ModelPartBuilder.create().uv(476, 27).cuboid(-0.12F, -22.0F, 0.0F, 0.0F, 24.0F, 25.0F, Flat.X).uv(118, 180).cuboid(-1.0F, -29.0F, -2.0F, 2.0F, 31.0F, 2.0F), ModelTransform.of(0.0F, -27.0F, -2.0F, -0.42F, 0.0F, 0.0F));
        stem.addChild("sail_14", ModelPartBuilder.create().uv(501, 27).cuboid(0.12F, -20.0F, 0.0F, 0.0F, 22.0F, 25.0F, Flat.X).uv(395, 98).cuboid(-1.0F, -27.0F, -2.0F, 2.0F, 29.0F, 2.0F), ModelTransform.of(0.0F, -27.0F, 21.0F, -0.42F, 0.0F, 0.0F));
        stem.addChild("sail_15", ModelPartBuilder.create().uv(201, 232).cuboid(-0.12F, -18.0F, 0.0F, 0.0F, 20.0F, 25.0F, Flat.X).uv(716, 221).cuboid(-1.0F, -25.0F, -2.0F, 2.0F, 27.0F, 2.0F), ModelTransform.of(0.0F, -27.0F, 44.0F, -0.42F, 0.0F, 0.0F));
        stalk.addChild("sail_16", ModelPartBuilder.create().uv(0, 0).cuboid(0.12F, -17.0F, 0.0F, 0.0F, 19.0F, 25.0F, Flat.X).uv(16, 332).cuboid(-1.0F, -24.0F, -2.0F, 2.0F, 26.0F, 2.0F), ModelTransform.of(0.0F, -19.0F, -10.0F, -0.42F, 0.0F, 0.0F));
        stalk.addChild("sail_17", ModelPartBuilder.create().uv(751, 0).cuboid(-0.12F, -15.0F, 0.0F, 0.0F, 17.0F, 25.0F, Flat.X).uv(281, 366).cuboid(-1.0F, -22.0F, -2.0F, 2.0F, 24.0F, 2.0F), ModelTransform.of(0.0F, -19.0F, 13.0F, -0.42F, 0.0F, 0.0F));
        stalk.addChild("sail_18", ModelPartBuilder.create().uv(430, 155).cuboid(0.12F, -14.0F, 0.0F, 0.0F, 16.0F, 25.0F, Flat.X).uv(289, 366).cuboid(-1.0F, -21.0F, -2.0F, 2.0F, 23.0F, 2.0F), ModelTransform.of(0.0F, -19.0F, 36.0F, -0.42F, 0.0F, 0.0F));
        whip.addChild("sail_19", ModelPartBuilder.create().uv(458, 73).cuboid(-0.12F, -12.0F, 0.0F, 0.0F, 14.0F, 25.0F, Flat.X).uv(120, 20).cuboid(-1.0F, -19.0F, -2.0F, 2.0F, 21.0F, 2.0F), ModelTransform.of(0.0F, -13.0F, -8.0F, -0.42F, 0.0F, 0.0F));
        whip.addChild("sail_20", ModelPartBuilder.create().uv(483, 73).cuboid(0.12F, -10.0F, 0.0F, 0.0F, 12.0F, 25.0F, Flat.X).uv(62, 180).cuboid(-1.0F, -17.0F, -2.0F, 2.0F, 19.0F, 2.0F), ModelTransform.of(0.0F, -13.0F, 15.0F, -0.42F, 0.0F, 0.0F));
        // the great fins, limbs rather than fins: an arm, a palm, five fingers with a web between them
        ModelPartData armLeft = trunk.addChild("arm_left", ModelPartBuilder.create().uv(552, 905).cuboid(-6.0F, -9.0F, -19.0F, 42.0F, 18.0F, 38.0F).uv(621, 838).cuboid(0.0F, -6.0F, -23.0F, 34.0F, 12.0F, 46.0F), ModelTransform.of(46.0F, -13.0F, 40.0F, 0.0F, -0.42F, 0.06F));
        ModelPartData armRight = trunk.addChild("arm_right", ModelPartBuilder.create().uv(552, 905).mirrored().cuboid(-36.0F, -9.0F, -19.0F, 42.0F, 18.0F, 38.0F).uv(621, 838).mirrored().cuboid(-34.0F, -6.0F, -23.0F, 34.0F, 12.0F, 46.0F), ModelTransform.of(-46.0F, -13.0F, 40.0F, 0.0F, 0.42F, -0.06F));
        armLeft.addChild("armplate0_left", ModelPartBuilder.create().uv(550, 299).cuboid(-8.0F, -5.0F, -14.0F, 18.0F, 6.0F, 28.0F).uv(754, 319).cuboid(-4.0F, -8.0F, -9.0F, 11.0F, 4.0F, 20.0F), ModelTransform.of(4.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.1F));
        armRight.addChild("armplate0_right", ModelPartBuilder.create().uv(550, 299).mirrored().cuboid(-10.0F, -5.0F, -14.0F, 18.0F, 6.0F, 28.0F).uv(754, 319).mirrored().cuboid(-7.0F, -8.0F, -9.0F, 11.0F, 4.0F, 20.0F), ModelTransform.of(-4.0F, -8.0F, 0.0F, 0.0F, 0.0F, -0.1F));
        armLeft.addChild("armplate1_left", ModelPartBuilder.create().uv(846, 216).cuboid(-7.0F, -4.0F, -11.0F, 14.0F, 5.0F, 22.0F).uv(732, 184).cuboid(-3.0F, -7.0F, -7.0F, 8.0F, 4.0F, 15.0F), ModelTransform.of(22.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.1F));
        armRight.addChild("armplate1_right", ModelPartBuilder.create().uv(846, 216).mirrored().cuboid(-7.0F, -4.0F, -11.0F, 14.0F, 5.0F, 22.0F).uv(732, 184).mirrored().cuboid(-5.0F, -7.0F, -7.0F, 8.0F, 4.0F, 15.0F), ModelTransform.of(-22.0F, -8.0F, 0.0F, 0.0F, 0.0F, -0.1F));
        ModelPartData palmLeft = armLeft.addChild("palm_left", ModelPartBuilder.create().uv(65, 332).cuboid(-3.0F, -6.0F, -17.0F, 30.0F, 12.0F, 36.0F).uv(201, 257).cuboid(4.0F, -4.0F, -21.0F, 26.0F, 8.0F, 44.0F), ModelTransform.of(36.0F, 0.0F, 0.0F, 0.0F, -0.1F, 0.08F));
        ModelPartData palmRight = armRight.addChild("palm_right", ModelPartBuilder.create().uv(65, 332).mirrored().cuboid(-27.0F, -6.0F, -17.0F, 30.0F, 12.0F, 36.0F).uv(201, 257).mirrored().cuboid(-30.0F, -4.0F, -21.0F, 26.0F, 8.0F, 44.0F), ModelTransform.of(-36.0F, 0.0F, 0.0F, 0.0F, 0.1F, -0.08F));
        palmLeft.addChild("finger0_left", ModelPartBuilder.create().uv(281, 438).cuboid(-3.0F, -2.5F, -2.5F, 44.0F, 5.0F, 5.0F).uv(0, 559).cuboid(41.0F, -1.5F, -1.5F, 34.0F, 3.0F, 3.0F), ModelTransform.of(26.0F, -0.4F, -16.0F, 0.0F, 0.3844F, 0.02F));
        palmRight.addChild("finger0_right", ModelPartBuilder.create().uv(281, 438).mirrored().cuboid(-41.0F, -2.5F, -2.5F, 44.0F, 5.0F, 5.0F).uv(0, 559).mirrored().cuboid(-75.0F, -1.5F, -1.5F, 34.0F, 3.0F, 3.0F), ModelTransform.of(-26.0F, -0.4F, -16.0F, 0.0F, -0.3844F, -0.02F));
        palmLeft.addChild("web0_left", ModelPartBuilder.create().uv(295, 0).cuboid(0.0F, 0.0F, 0.0F, 68.0F, 0.0F, 34.0F, Flat.Y), ModelTransform.of(28.0F, 0.5F, -16.0F, 0.0F, 0.3244F, 0.02F));
        palmRight.addChild("web0_right", ModelPartBuilder.create().uv(295, 0).mirrored().cuboid(-68.0F, 0.0F, 0.0F, 68.0F, 0.0F, 34.0F, Flat.Y), ModelTransform.of(-28.0F, 0.5F, -16.0F, 0.0F, -0.3244F, -0.02F));
        palmLeft.addChild("finger1_left", ModelPartBuilder.create().uv(325, 257).cuboid(-3.0F, -2.5F, -2.5F, 47.0F, 5.0F, 5.0F).uv(670, 264).cuboid(44.0F, -1.5F, -1.5F, 36.0F, 3.0F, 3.0F), ModelTransform.of(26.0F, -0.1F, -7.0F, 0.0F, 0.1984F, 0.02F));
        palmRight.addChild("finger1_right", ModelPartBuilder.create().uv(325, 257).mirrored().cuboid(-44.0F, -2.5F, -2.5F, 47.0F, 5.0F, 5.0F).uv(670, 264).mirrored().cuboid(-80.0F, -1.5F, -1.5F, 36.0F, 3.0F, 3.0F), ModelTransform.of(-26.0F, -0.1F, -7.0F, 0.0F, -0.1984F, -0.02F));
        palmLeft.addChild("web1_left", ModelPartBuilder.create().uv(781, 0).cuboid(0.0F, 0.0F, 0.0F, 72.0F, 0.0F, 32.0F, Flat.Y), ModelTransform.of(28.0F, 0.85F, -7.0F, 0.0F, 0.1384F, 0.02F));
        palmRight.addChild("web1_right", ModelPartBuilder.create().uv(781, 0).mirrored().cuboid(-72.0F, 0.0F, 0.0F, 72.0F, 0.0F, 32.0F, Flat.Y), ModelTransform.of(-28.0F, 0.85F, -7.0F, 0.0F, -0.1384F, -0.02F));
        palmLeft.addChild("finger2_left", ModelPartBuilder.create().uv(281, 448).cuboid(-3.0F, -2.5F, -2.5F, 43.0F, 5.0F, 5.0F).uv(0, 565).cuboid(40.0F, -1.5F, -1.5F, 33.0F, 3.0F, 3.0F), ModelTransform.of(26.0F, 0.2F, 2.0F, 0.0F, 0.0124F, 0.02F));
        palmRight.addChild("finger2_right", ModelPartBuilder.create().uv(281, 448).mirrored().cuboid(-40.0F, -2.5F, -2.5F, 43.0F, 5.0F, 5.0F).uv(0, 565).mirrored().cuboid(-73.0F, -1.5F, -1.5F, 33.0F, 3.0F, 3.0F), ModelTransform.of(-26.0F, 0.2F, 2.0F, 0.0F, -0.0124F, -0.02F));
        palmLeft.addChild("web2_left", ModelPartBuilder.create().uv(299, 98).cuboid(0.0F, 0.0F, 0.0F, 66.0F, 0.0F, 30.0F, Flat.Y), ModelTransform.of(28.0F, 1.2F, 2.0F, 0.0F, -0.0476F, 0.02F));
        palmRight.addChild("web2_right", ModelPartBuilder.create().uv(299, 98).mirrored().cuboid(-66.0F, 0.0F, 0.0F, 66.0F, 0.0F, 30.0F, Flat.Y), ModelTransform.of(-28.0F, 1.2F, 2.0F, 0.0F, 0.0476F, -0.02F));
        palmLeft.addChild("finger3_left", ModelPartBuilder.create().uv(0, 549).cuboid(-3.0F, -2.5F, -2.5F, 38.0F, 5.0F, 5.0F).uv(678, 319).cuboid(35.0F, -1.5F, -1.5F, 28.0F, 3.0F, 3.0F), ModelTransform.of(26.0F, 0.5F, 11.0F, 0.0F, -0.1736F, 0.02F));
        palmRight.addChild("finger3_right", ModelPartBuilder.create().uv(0, 549).mirrored().cuboid(-35.0F, -2.5F, -2.5F, 38.0F, 5.0F, 5.0F).uv(678, 319).mirrored().cuboid(-63.0F, -1.5F, -1.5F, 28.0F, 3.0F, 3.0F), ModelTransform.of(-26.0F, 0.5F, 11.0F, 0.0F, 0.1736F, -0.02F));
        palmLeft.addChild("web3_left", ModelPartBuilder.create().uv(42, 88).cuboid(0.0F, 0.0F, 0.0F, 56.0F, 0.0F, 28.0F, Flat.Y), ModelTransform.of(28.0F, 1.55F, 11.0F, 0.0F, -0.2336F, 0.02F));
        palmRight.addChild("web3_right", ModelPartBuilder.create().uv(42, 88).mirrored().cuboid(-56.0F, 0.0F, 0.0F, 56.0F, 0.0F, 28.0F, Flat.Y), ModelTransform.of(-28.0F, 1.55F, 11.0F, 0.0F, 0.2336F, -0.02F));
        palmLeft.addChild("finger4_left", ModelPartBuilder.create().uv(786, 165).cuboid(-3.0F, -2.5F, -2.5F, 30.0F, 5.0F, 5.0F).uv(341, 299).cuboid(27.0F, -1.5F, -1.5F, 22.0F, 3.0F, 3.0F), ModelTransform.of(26.0F, 0.8F, 20.0F, 0.0F, -0.372F, 0.02F));
        palmRight.addChild("finger4_right", ModelPartBuilder.create().uv(786, 165).mirrored().cuboid(-27.0F, -2.5F, -2.5F, 30.0F, 5.0F, 5.0F).uv(341, 299).mirrored().cuboid(-49.0F, -1.5F, -1.5F, 22.0F, 3.0F, 3.0F), ModelTransform.of(-26.0F, 0.8F, 20.0F, 0.0F, 0.372F, -0.02F));
        // the lesser ones, further back
        ModelPartData legLeft = loin.addChild("leg_left", ModelPartBuilder.create().uv(729, 81).cuboid(-5.0F, -5.0F, -11.0F, 26.0F, 10.0F, 22.0F), ModelTransform.of(33.0F, 9.0F, 34.0F, 0.0F, -0.55F, 0.42F));
        ModelPartData legRight = loin.addChild("leg_right", ModelPartBuilder.create().uv(729, 81).mirrored().cuboid(-21.0F, -5.0F, -11.0F, 26.0F, 10.0F, 22.0F), ModelTransform.of(-33.0F, 9.0F, 34.0F, 0.0F, 0.55F, -0.42F));
        legLeft.addChild("toe0_left", ModelPartBuilder.create().uv(0, 453).cuboid(-3.0F, -1.5F, -1.5F, 43.0F, 3.0F, 3.0F), ModelTransform.of(20.0F, 0.0F, -8.0F, 0.0F, 0.28F, 0.0F));
        legRight.addChild("toe0_right", ModelPartBuilder.create().uv(0, 453).mirrored().cuboid(-40.0F, -1.5F, -1.5F, 43.0F, 3.0F, 3.0F), ModelTransform.of(-20.0F, 0.0F, -8.0F, 0.0F, -0.28F, 0.0F));
        legLeft.addChild("span0_left", ModelPartBuilder.create().uv(60, 22).cuboid(0.0F, 0.0F, 0.0F, 36.0F, 0.0F, 22.0F, Flat.Y), ModelTransform.of(20.0F, 0.4F, -8.0F, 0.0F, 0.2F, 0.0F));
        legRight.addChild("span0_right", ModelPartBuilder.create().uv(60, 22).mirrored().cuboid(-36.0F, 0.0F, 0.0F, 36.0F, 0.0F, 22.0F, Flat.Y), ModelTransform.of(-20.0F, 0.4F, -8.0F, 0.0F, -0.2F, 0.0F));
        legLeft.addChild("toe1_left", ModelPartBuilder.create().uv(96, 419).cuboid(-3.0F, -1.5F, -1.5F, 47.0F, 3.0F, 3.0F), ModelTransform.of(20.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        legRight.addChild("toe1_right", ModelPartBuilder.create().uv(96, 419).mirrored().cuboid(-44.0F, -1.5F, -1.5F, 47.0F, 3.0F, 3.0F), ModelTransform.of(-20.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        legLeft.addChild("span1_left", ModelPartBuilder.create().uv(60, 0).cuboid(0.0F, 0.0F, 0.0F, 40.0F, 0.0F, 22.0F, Flat.Y), ModelTransform.of(20.0F, 0.7F, 0.0F, 0.0F, -0.08F, 0.0F));
        legRight.addChild("span1_right", ModelPartBuilder.create().uv(60, 0).mirrored().cuboid(-40.0F, 0.0F, 0.0F, 40.0F, 0.0F, 22.0F, Flat.Y), ModelTransform.of(-20.0F, 0.7F, 0.0F, 0.0F, 0.08F, 0.0F));
        legLeft.addChild("toe2_left", ModelPartBuilder.create().uv(910, 152).cuboid(-3.0F, -1.5F, -1.5F, 39.0F, 3.0F, 3.0F), ModelTransform.of(20.0F, 0.0F, 8.0F, 0.0F, -0.28F, 0.0F));
        legRight.addChild("toe2_right", ModelPartBuilder.create().uv(910, 152).mirrored().cuboid(-36.0F, -1.5F, -1.5F, 39.0F, 3.0F, 3.0F), ModelTransform.of(-20.0F, 0.0F, 8.0F, 0.0F, 0.28F, 0.0F));
        // two that stand up and hang down before the tail
        ModelPartData lobe = stem.addChild("lobe", ModelPartBuilder.create().uv(936, 165).cuboid(-4.0F, -26.0F, -9.0F, 8.0F, 28.0F, 20.0F), ModelTransform.of(0.0F, -22.0F, 34.0F, -0.62F, 0.0F, 0.0F));
        lobe.addChild("lobefan", ModelPartBuilder.create().uv(74, 136).cuboid(0.5F, -34.0F, -10.0F, 0.0F, 34.0F, 44.0F, Flat.X).uv(281, 400).cuboid(-1.0F, -36.0F, -12.0F, 2.0F, 36.0F, 2.0F), ModelTransform.of(0.0F, -22.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ModelPartData dewlap = stem.addChild("dewlap", ModelPartBuilder.create().uv(964, 73).cuboid(-4.0F, -2.0F, -9.0F, 8.0F, 28.0F, 20.0F), ModelTransform.of(0.0F, 19.0F, 34.0F, 0.62F, 0.0F, 0.0F));
        dewlap.addChild("dewlapfan", ModelPartBuilder.create().uv(70, 10).cuboid(0.5F, 0.0F, -10.0F, 0.0F, 34.0F, 44.0F, Flat.X).uv(1010, 121).cuboid(-1.0F, 0.0F, -12.0F, 2.0F, 36.0F, 2.0F), ModelTransform.of(0.0F, 22.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        // and the tail: a fan above, a fan below, and between them a long thread with the last of its lights
        whip.addChild("fan_top", ModelPartBuilder.create().uv(0, 118).cuboid(0.3F, -74.0F, 0.0F, 0.0F, 76.0F, 62.0F, Flat.X).uv(1008, 165).cuboid(-1.5F, -78.0F, -3.0F, 3.0F, 80.0F, 3.0F), ModelTransform.of(0.0F, 0.0F, 46.0F, -0.62F, 0.0F, 0.0F));
        whip.addChild("fan_low", ModelPartBuilder.create().uv(0, 0).cuboid(-0.3F, -2.0F, 0.0F, 0.0F, 64.0F, 54.0F, Flat.X).uv(906, 165).cuboid(-1.5F, -2.0F, -3.0F, 3.0F, 66.0F, 3.0F), ModelTransform.of(0.0F, 0.0F, 46.0F, 0.62F, 0.0F, 0.0F));
        ModelPartData thread = whip.addChild("thread", ModelPartBuilder.create().uv(855, 2).cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 30.0F), ModelTransform.pivot(0.0F, 0.0F, 50.0F));
        ModelPartData threadb = thread.addChild("threadb", ModelPartBuilder.create().uv(716, 221).cuboid(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 30.0F), ModelTransform.pivot(0.0F, 0.0F, 29.0F));
        threadb.addChild("lamp", ModelPartBuilder.create().uv(161, 354).cuboid(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 8.0F).uv(834, 88).cuboid(-2.0F, -2.0F, 8.0F, 4.0F, 4.0F, 3.0F), ModelTransform.pivot(0.0F, 0.0F, 29.0F));
        // it was moored once: a ring in the bone behind its cheek on either side, and what is left of the chains
        ModelPartData ringLeft = trunk.addChild("ring_left", ModelPartBuilder.create().uv(670, 221).cuboid(-2.0F, -3.0F, -7.0F, 4.0F, 3.0F, 14.0F).uv(955, 127).cuboid(-2.0F, 8.0F, -7.0F, 4.0F, 3.0F, 14.0F).uv(627, 113).cuboid(-2.0F, 0.0F, -7.0F, 4.0F, 8.0F, 3.0F).uv(647, 113).cuboid(-2.0F, 0.0F, 4.0F, 4.0F, 8.0F, 3.0F), ModelTransform.of(57.0F, 20.0F, 8.0F, 0.0F, 0.0F, -0.12F));
        ModelPartData chainLeft0 = ringLeft.addChild("chain_left_0", ModelPartBuilder.create().uv(201, 217).cuboid(-5.0F, 0.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(834, 81).cuboid(-5.0F, 13.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(0, 0).cuboid(-5.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F).uv(25, 22).cuboid(2.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F), ModelTransform.of(0.0F, 7.0F, 0.0F, 0.8F, 0.0F, 0.0F));
        ModelPartData chainLeft1 = chainLeft0.addChild("chain_left_1", ModelPartBuilder.create().uv(627, 134).cuboid(-2.0F, 0.0F, -5.0F, 4.0F, 3.0F, 10.0F).uv(419, 257).cuboid(-2.0F, 13.0F, -5.0F, 4.0F, 3.0F, 10.0F).uv(776, 22).cuboid(-2.0F, 3.0F, -5.0F, 4.0F, 10.0F, 3.0F).uv(893, 0).cuboid(-2.0F, 3.0F, 2.0F, 4.0F, 10.0F, 3.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.44F, 0.0F, 0.0F));
        ModelPartData chainLeft2 = chainLeft1.addChild("chain_left_2", ModelPartBuilder.create().uv(201, 217).cuboid(-5.0F, 0.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(834, 81).cuboid(-5.0F, 13.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(0, 0).cuboid(-5.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F).uv(25, 22).cuboid(2.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.2F, 0.0F, 0.0F));
        ModelPartData chainLeft3 = chainLeft2.addChild("chain_left_3", ModelPartBuilder.create().uv(627, 134).cuboid(-2.0F, 0.0F, -5.0F, 4.0F, 3.0F, 10.0F).uv(419, 257).cuboid(-2.0F, 13.0F, -5.0F, 4.0F, 3.0F, 10.0F).uv(776, 22).cuboid(-2.0F, 3.0F, -5.0F, 4.0F, 10.0F, 3.0F).uv(893, 0).cuboid(-2.0F, 3.0F, 2.0F, 4.0F, 10.0F, 3.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.08F, 0.0F, 0.0F));
        ModelPartData chainLeft4 = chainLeft3.addChild("chain_left_4", ModelPartBuilder.create().uv(201, 217).cuboid(-5.0F, 0.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(834, 81).cuboid(-5.0F, 13.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(0, 0).cuboid(-5.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F).uv(25, 22).cuboid(2.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.03F, 0.0F, 0.0F));
        ModelPartData chainLeft5 = chainLeft4.addChild("chain_left_5", ModelPartBuilder.create().uv(627, 134).cuboid(-2.0F, 0.0F, -5.0F, 4.0F, 3.0F, 10.0F).uv(419, 257).cuboid(-2.0F, 13.0F, -5.0F, 4.0F, 3.0F, 10.0F).uv(776, 22).cuboid(-2.0F, 3.0F, -5.0F, 4.0F, 10.0F, 3.0F).uv(893, 0).cuboid(-2.0F, 3.0F, 2.0F, 4.0F, 10.0F, 3.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.01F, 0.0F, 0.0F));
        ModelPartData chainLeft6 = chainLeft5.addChild("chain_left_6", ModelPartBuilder.create().uv(201, 217).cuboid(-5.0F, 0.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(834, 81).cuboid(-5.0F, 13.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(0, 0).cuboid(-5.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F).uv(25, 22).cuboid(2.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ModelPartData chainLeft7 = chainLeft6.addChild("chain_left_7", ModelPartBuilder.create().uv(627, 134).cuboid(-2.0F, 0.0F, -5.0F, 4.0F, 3.0F, 10.0F).uv(419, 257).cuboid(-2.0F, 13.0F, -5.0F, 4.0F, 3.0F, 10.0F).uv(776, 22).cuboid(-2.0F, 3.0F, -5.0F, 4.0F, 10.0F, 3.0F).uv(893, 0).cuboid(-2.0F, 3.0F, 2.0F, 4.0F, 10.0F, 3.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ModelPartData chainLeft8 = chainLeft7.addChild("chain_left_8", ModelPartBuilder.create().uv(201, 217).cuboid(-5.0F, 0.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(834, 81).cuboid(-5.0F, 13.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(0, 0).cuboid(-5.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F).uv(25, 22).cuboid(2.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        chainLeft8.addChild("chain_left_9", ModelPartBuilder.create().uv(627, 134).cuboid(-2.0F, 0.0F, -5.0F, 4.0F, 3.0F, 10.0F).uv(751, 0).cuboid(-2.0F, 3.0F, -5.0F, 4.0F, 10.0F, 3.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ModelPartData ringRight = trunk.addChild("ring_right", ModelPartBuilder.create().uv(670, 221).mirrored().cuboid(-2.0F, -3.0F, -7.0F, 4.0F, 3.0F, 14.0F).uv(955, 127).mirrored().cuboid(-2.0F, 8.0F, -7.0F, 4.0F, 3.0F, 14.0F).uv(627, 113).mirrored().cuboid(-2.0F, 0.0F, -7.0F, 4.0F, 8.0F, 3.0F).uv(647, 113).mirrored().cuboid(-2.0F, 0.0F, 4.0F, 4.0F, 8.0F, 3.0F), ModelTransform.of(-57.0F, 20.0F, 8.0F, 0.0F, 0.0F, 0.12F));
        ModelPartData chainRight0 = ringRight.addChild("chain_right_0", ModelPartBuilder.create().uv(201, 217).mirrored().cuboid(-5.0F, 0.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(834, 81).mirrored().cuboid(-5.0F, 13.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(0, 0).mirrored().cuboid(-5.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F).uv(25, 22).mirrored().cuboid(2.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F), ModelTransform.of(0.0F, 7.0F, 0.0F, 0.8F, 0.0F, 0.0F));
        ModelPartData chainRight1 = chainRight0.addChild("chain_right_1", ModelPartBuilder.create().uv(627, 134).mirrored().cuboid(-2.0F, 0.0F, -5.0F, 4.0F, 3.0F, 10.0F).uv(419, 257).mirrored().cuboid(-2.0F, 13.0F, -5.0F, 4.0F, 3.0F, 10.0F).uv(776, 22).mirrored().cuboid(-2.0F, 3.0F, -5.0F, 4.0F, 10.0F, 3.0F).uv(893, 0).mirrored().cuboid(-2.0F, 3.0F, 2.0F, 4.0F, 10.0F, 3.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.44F, 0.0F, 0.0F));
        ModelPartData chainRight2 = chainRight1.addChild("chain_right_2", ModelPartBuilder.create().uv(201, 217).mirrored().cuboid(-5.0F, 0.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(834, 81).mirrored().cuboid(-5.0F, 13.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(0, 0).mirrored().cuboid(-5.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F).uv(25, 22).mirrored().cuboid(2.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.2F, 0.0F, 0.0F));
        ModelPartData chainRight3 = chainRight2.addChild("chain_right_3", ModelPartBuilder.create().uv(627, 134).mirrored().cuboid(-2.0F, 0.0F, -5.0F, 4.0F, 3.0F, 10.0F).uv(419, 257).mirrored().cuboid(-2.0F, 13.0F, -5.0F, 4.0F, 3.0F, 10.0F).uv(776, 22).mirrored().cuboid(-2.0F, 3.0F, -5.0F, 4.0F, 10.0F, 3.0F).uv(893, 0).mirrored().cuboid(-2.0F, 3.0F, 2.0F, 4.0F, 10.0F, 3.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.08F, 0.0F, 0.0F));
        ModelPartData chainRight4 = chainRight3.addChild("chain_right_4", ModelPartBuilder.create().uv(201, 217).mirrored().cuboid(-5.0F, 0.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(834, 81).mirrored().cuboid(-5.0F, 13.0F, -2.0F, 10.0F, 3.0F, 4.0F).uv(0, 0).mirrored().cuboid(-5.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F).uv(25, 22).mirrored().cuboid(2.0F, 3.0F, -2.0F, 3.0F, 10.0F, 4.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.03F, 0.0F, 0.0F));
        chainRight4.addChild("chain_right_5", ModelPartBuilder.create().uv(627, 134).mirrored().cuboid(-2.0F, 0.0F, -5.0F, 4.0F, 3.0F, 10.0F).uv(751, 0).mirrored().cuboid(-2.0F, 3.0F, -5.0F, 4.0F, 10.0F, 3.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.01F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 1024, 1024);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    public ModelPart head() {
        return this.head;
    }

    /** The links of the back from the head on. */
    public ModelPart[] back() {
        return this.back;
    }

    /** The feelers of one side at its chin, each link after link down to the light at its end; they hang from the jaw, and that from the head. */
    public ModelPart[][] feelers(int side) {
        return this.feelers[side];
    }

    public ModelPart jaw() {
        return this.jaw;
    }

    /** What hangs behind the last link: a thread, and a thread on that, and at the end of it the last of its lights. */
    public ModelPart[] thread() {
        return new ModelPart[]{this.thread, this.threadb};
    }

    @Override
    public void setAngles(PassingEntity one, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        this.pose(age, MathHelper.lerp(age - one.age, one.prevHeeds, one.heeds));
    }

    /** It hardly stirs: one long wave goes through it from the head to the tail, the sail on its back ripples, its fins go one before the other as if it walked, and its gills open and shut. */
    public void pose(float age, float heeds) {
        this.getPart().traverse().forEach(ModelPart::resetTransform);
        float t = age * 0.045F;
        this.head.yaw = 0.022F * MathHelper.sin(t);
        this.head.pitch = 0.010F * MathHelper.sin(t * 0.5F);
        this.jaw.pitch = 0.030F + 0.018F * MathHelper.sin(t * 0.9F) + 0.20F * heeds;
        for (int i = 0; i < this.back.length; i++) {
            this.back[i].yaw = (0.010F + i * 0.020F) * MathHelper.sin(t - 0.6F * (i + 1));
            this.back[i].pitch = (0.006F + i * 0.004F) * MathHelper.sin(t * 0.6F - i * 0.8F);
        }
        for (int i = 0; i < this.sails.length; i++) {
            this.sails[i].roll = (0.10F + 0.006F * i) * MathHelper.sin(t * 1.9F - i * 0.52F);
            this.sails[i].pitch += 0.05F * MathHelper.sin(t * 1.1F - i * 0.40F);
        }
        // every so often it shuts its eyes, slowly, as cattle do; not when it looks at somebody
        float open = Math.max(heeds, MathHelper.clamp(MathHelper.abs(MathHelper.sin(age * 0.013F)) * 26.0F, 0.0F, 1.0F));
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? 1.0F : -1.0F;
            this.lids[s].yScale = MathHelper.lerp(open, 2.6F, 1.0F - 0.45F * heeds);
            this.underlids[s].yScale = MathHelper.lerp(open, 1.5F, 1.0F - 0.3F * heeds);
            this.covers[s].yaw += side * (0.02F + 0.13F * (0.5F + 0.5F * MathHelper.sin(t * 1.3F)));
            // the great fins: up with the arm, the palm after it, the fingers after that
            float beat = t * 0.8F, spread = 1.0F + 0.16F * MathHelper.sin(beat - 1.5F);
            this.arms[s].roll += side * 0.13F * MathHelper.sin(beat);
            this.arms[s].yaw += side * 0.10F * MathHelper.cos(beat);
            this.palms[s].roll += side * 0.13F * MathHelper.sin(beat - 0.8F);
            for (int i = 0; i < 5; i++) {
                this.fingers[s][i].yaw *= spread;
                this.fingers[s][i].roll += side * 0.07F * MathHelper.sin(beat - 1.4F - i * 0.25F);
                if (i < 4) {
                    this.webs[s][i].yaw = this.fingers[s][i].yaw - side * 0.05F;
                    this.webs[s][i].roll = this.fingers[s][i].roll;
                }
            }
            // and the lesser ones the other way about
            this.legs[s].roll += side * 0.15F * MathHelper.sin(beat + 2.4F);
            this.legs[s].yaw += side * 0.16F * MathHelper.cos(beat + 2.4F);
            for (int i = 0; i < 3; i++) {
                this.toes[s][i].yaw *= spread;
                if (i < 2) {
                    this.spans[s][i].yaw = this.toes[s][i].yaw - side * 0.05F;
                }
            }
            for (int i = 0; i < 2; i++) {
                for (int k = 0; k < 3; k++) {
                    this.feelers[s][i][k].pitch += (0.05F + 0.05F * k) * MathHelper.sin(t * 1.5F - k * 0.9F + i * 1.3F + s * 0.7F);
                    this.feelers[s][i][k].roll += side * 0.05F * MathHelper.sin(t * 1.1F - k * 0.7F + i);
                }
            }
            for (int i = 0; i < this.chains[s].length; i++) {
                this.chains[s][i].pitch += (i == 0 ? 0.07F : 0.03F) * MathHelper.sin(t * 1.2F - i * 0.5F + s);
                this.chains[s][i].yaw = 0.035F * MathHelper.sin(t * 0.9F - i * 0.6F + s * 2.0F);
            }
        }
        this.lobe.yaw = 0.16F * MathHelper.sin(t - 2.6F);
        this.lobe.roll = 0.10F * MathHelper.sin(t * 0.8F - 1.0F);
        this.dewlap.yaw = 0.16F * MathHelper.sin(t - 2.9F);
        this.dewlap.roll = -0.10F * MathHelper.sin(t * 0.8F - 1.0F);
        this.fanTop.yaw = this.fanLow.yaw = 0.24F * MathHelper.sin(t - 4.4F);
        this.fanTop.roll = 0.07F * MathHelper.sin(t * 1.3F - 3.0F);
        this.fanLow.roll = -this.fanTop.roll;
        this.thread.yaw = 0.18F * MathHelper.sin(t - 5.0F);
        this.threadb.yaw = 0.26F * MathHelper.sin(t - 5.8F);
        this.threadb.pitch = 0.10F * MathHelper.sin(t * 0.7F);
    }
}
