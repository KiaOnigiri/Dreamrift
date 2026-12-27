package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.entity.PassingEntity;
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
    /** It is told in quarters of a block: so many times it is enlarged where it is drawn. */
    public static final float LARGE = 4.0F;
    // ---- made by tools/deep_passing.py
    /** Where the eye is on the head: how far to the side, how high and how far back. */
    public static final float EYE_X = 11.0F, EYE_Y = -3.0F, EYE_Z = 22.0F;
    /** The links of its long back, one after another. */
    public static final String[] BACK = {"trunk", "waist", "loin", "stem", "stalk", "whip"};
    /** The windows in the side of each link: how wide and how high a pane is, in which row of the picture of the rooms it has its own, how high it begins, how far out the side of the link is, and then where along the link each begins. */
    public static final int[][] PANES = {{4, 5, 0, -2, 12, 3, 10, 17, 24}, {3, 4, 10, -2, 11, 3, 9, 15, 21}, {2, 3, 18, -1, 9, 3, 8, 13, 18},
        {2, 2, 24, -1, 7, 3, 8, 13, 17}, {1, 2, 28, -1, 4, 3, 7, 11, 15}, {1, 1, 28, -1, 2, 3, 6, 9}};
    // ---- end of what is made
    private static final String[] SIDES = {"_left", "_right"}, FEELERS = {"feeler", "feelerb", "bud"};
    private static final int[] CHAINS = {8, 5};
    private final ModelPart root, head, jaw, lobe, dewlap, fanTop, fanLow, thread, threadb;
    private final ModelPart[] back = new ModelPart[BACK.length], sails = new ModelPart[BACK.length], lids = new ModelPart[2], underlids = new ModelPart[2], covers = new ModelPart[2], arms = new ModelPart[2], palms = new ModelPart[2],
        legs = new ModelPart[2];
    private final ModelPart[][] chains = new ModelPart[2][];
    private final ModelPart[][][] feelers = new ModelPart[2][2][FEELERS.length];

    public PassingModel(ModelPart part) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.root = part;
        this.head = part.getChild("head");
        this.jaw = this.head.getChild("jaw");
        ModelPart on = part;
        for (int i = 0; i < BACK.length; i++) {
            on = this.back[i] = on.getChild(BACK[i]);
            this.sails[i] = on.getChild("sail_" + i);
        }
        this.lobe = this.back[3].getChild("lobe");
        this.dewlap = this.back[3].getChild("dewlap");
        this.fanTop = this.back[5].getChild("fan_top");
        this.fanLow = this.back[5].getChild("fan_low");
        this.thread = this.back[5].getChild("thread");
        this.threadb = this.thread.getChild("threadb");
        for (int s = 0; s < 2; s++) {
            String side = SIDES[s];
            this.lids[s] = this.head.getChild("lid" + side);
            this.underlids[s] = this.head.getChild("underlid" + side);
            this.covers[s] = this.head.getChild("cover" + side);
            this.arms[s] = this.back[0].getChild("arm" + side);
            this.palms[s] = this.arms[s].getChild("palm" + side);
            this.legs[s] = this.back[2].getChild("leg" + side);
            for (int i = 0; i < 2; i++) {
                on = this.jaw;
                for (int k = 0; k < FEELERS.length; k++) {
                    on = this.feelers[s][i][k] = on.getChild(FEELERS[k] + i + side);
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
        // the head: broad at the back and running out into a beak
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-11.0F, -8.0F, 16.0F, 22.0F, 10.0F, 22.0F).uv(88, 0).cuboid(-8.0F, -11.0F, 20.0F, 16.0F, 3.0F, 18.0F).uv(156, 0).cuboid(-7.0F, -6.0F, 0.0F, 14.0F, 7.0F, 17.0F), ModelTransform.pivot(0.0F, -7.0F, 0.0F));
        // scutes of bone along the middle of it
        head.addChild("scute0", ModelPartBuilder.create().uv(218, 0).cuboid(-2.0F, 0.0F, 0.0F, 4.0F, 2.0F, 7.0F), ModelTransform.of(0.0F, -7.0F, 2.0F, 0.1745F, 0.0F, 0.0F));
        head.addChild("scute1", ModelPartBuilder.create().uv(218, 0).cuboid(-2.0F, 0.0F, 0.0F, 4.0F, 2.0F, 7.0F), ModelTransform.of(0.0F, -7.0F, 9.0F, 0.1745F, 0.0F, 0.0F));
        head.addChild("scute2", ModelPartBuilder.create().uv(218, 0).cuboid(-2.0F, 0.0F, 0.0F, 4.0F, 2.0F, 7.0F), ModelTransform.of(0.0F, -12.0F, 20.0F, 0.1745F, 0.0F, 0.0F));
        head.addChild("scute3", ModelPartBuilder.create().uv(218, 0).cuboid(-2.0F, 0.0F, 0.0F, 4.0F, 2.0F, 7.0F), ModelTransform.of(0.0F, -12.0F, 28.0F, 0.1745F, 0.0F, 0.0F));
        // the eyes, as large as a man, and the lids that go over them; a brow of bone
        head.addChild("lid_left", ModelPartBuilder.create().uv(218, 9).cuboid(0.0F, 0.0F, -4.0F, 2.0F, 2.0F, 8.0F), ModelTransform.pivot(10.0F, -7.0F, 22.0F));
        head.addChild("lid_right", ModelPartBuilder.create().uv(218, 9).mirrored().cuboid(-2.0F, 0.0F, -4.0F, 2.0F, 2.0F, 8.0F).mirrored(false), ModelTransform.pivot(-10.0F, -7.0F, 22.0F));
        head.addChild("underlid_left", ModelPartBuilder.create().uv(218, 19).cuboid(0.0F, -2.0F, -4.0F, 2.0F, 2.0F, 8.0F), ModelTransform.pivot(10.0F, 1.0F, 22.0F));
        head.addChild("underlid_right", ModelPartBuilder.create().uv(218, 19).mirrored().cuboid(-2.0F, -2.0F, -4.0F, 2.0F, 2.0F, 8.0F).mirrored(false), ModelTransform.pivot(-10.0F, 1.0F, 22.0F));
        head.addChild("brow_left", ModelPartBuilder.create().uv(88, 21).cuboid(-1.0F, -1.0F, 0.0F, 4.0F, 2.0F, 12.0F), ModelTransform.of(9.0F, -8.0F, 16.0F, 0.1396F, 0.0698F, 0.1745F));
        head.addChild("brow_right", ModelPartBuilder.create().uv(88, 21).mirrored().cuboid(-3.0F, -1.0F, 0.0F, 4.0F, 2.0F, 12.0F).mirrored(false), ModelTransform.of(-9.0F, -8.0F, 16.0F, 0.1396F, -0.0698F, -0.1745F));
        // behind them the gills, and on each side a plate that opens and shuts over them
        head.addChild("cover_left", ModelPartBuilder.create().uv(120, 21).cuboid(0.0F, -4.0F, 0.0F, 1.0F, 8.0F, 9.0F), ModelTransform.of(11.0F, -3.0F, 28.0F, 0.0F, 0.0524F, 0.0F));
        head.addChild("cover_right", ModelPartBuilder.create().uv(120, 21).mirrored().cuboid(-1.0F, -4.0F, 0.0F, 1.0F, 8.0F, 9.0F).mirrored(false), ModelTransform.of(-11.0F, -3.0F, 28.0F, 0.0F, -0.0524F, 0.0F));
        // the lower jaw stands out beyond the upper one all round, and its teeth stand outside the lip
        ModelPartData jaw = head.addChild("jaw", ModelPartBuilder.create().uv(140, 24).cuboid(-11.0F, 0.0F, -14.0F, 22.0F, 6.0F, 17.0F).uv(0, 32).cuboid(-9.0F, -1.0F, -34.0F, 18.0F, 6.0F, 20.0F), ModelTransform.pivot(0.0F, 2.0F, 30.0F));
        jaw.addChild("fang0_left", ModelPartBuilder.create().uv(240, 0).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 7.0F, 1.0F), ModelTransform.of(8.5F, -1.0F, -32.0F, 0.0F, 0.0F, 0.1047F));
        jaw.addChild("fang0_right", ModelPartBuilder.create().uv(240, 0).mirrored().cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 7.0F, 1.0F).mirrored(false), ModelTransform.of(-8.5F, -1.0F, -32.0F, 0.0F, 0.0F, -0.1047F));
        jaw.addChild("fang1_left", ModelPartBuilder.create().uv(244, 0).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(8.5F, -1.0F, -28.0F, 0.0F, 0.0F, 0.1047F));
        jaw.addChild("fang1_right", ModelPartBuilder.create().uv(244, 0).mirrored().cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 4.0F, 1.0F).mirrored(false), ModelTransform.of(-8.5F, -1.0F, -28.0F, 0.0F, 0.0F, -0.1047F));
        jaw.addChild("fang2_left", ModelPartBuilder.create().uv(248, 0).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 6.0F, 1.0F), ModelTransform.of(8.5F, -1.0F, -24.0F, 0.0F, 0.0F, 0.1047F));
        jaw.addChild("fang2_right", ModelPartBuilder.create().uv(248, 0).mirrored().cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 6.0F, 1.0F).mirrored(false), ModelTransform.of(-8.5F, -1.0F, -24.0F, 0.0F, 0.0F, -0.1047F));
        jaw.addChild("fang3_left", ModelPartBuilder.create().uv(244, 0).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(8.5F, -1.0F, -20.0F, 0.0F, 0.0F, 0.1047F));
        jaw.addChild("fang3_right", ModelPartBuilder.create().uv(244, 0).mirrored().cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 4.0F, 1.0F).mirrored(false), ModelTransform.of(-8.5F, -1.0F, -20.0F, 0.0F, 0.0F, -0.1047F));
        jaw.addChild("fang4_left", ModelPartBuilder.create().uv(252, 0).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(8.5F, -1.0F, -16.0F, 0.0F, 0.0F, 0.1047F));
        jaw.addChild("fang4_right", ModelPartBuilder.create().uv(252, 0).mirrored().cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 5.0F, 1.0F).mirrored(false), ModelTransform.of(-8.5F, -1.0F, -16.0F, 0.0F, 0.0F, -0.1047F));
        jaw.addChild("fore0", ModelPartBuilder.create().uv(252, 0).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(-4.5F, -1.0F, -33.5F, 0.1047F, 0.0F, 0.0F));
        jaw.addChild("fore1", ModelPartBuilder.create().uv(240, 0).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 7.0F, 1.0F), ModelTransform.of(-1.5F, -1.0F, -33.5F, 0.1047F, 0.0F, 0.0F));
        jaw.addChild("fore2", ModelPartBuilder.create().uv(244, 0).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(1.5F, -1.0F, -33.5F, 0.1047F, 0.0F, 0.0F));
        jaw.addChild("fore3", ModelPartBuilder.create().uv(248, 0).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 6.0F, 1.0F), ModelTransform.of(4.5F, -1.0F, -33.5F, 0.1047F, 0.0F, 0.0F));
        // feelers at its chin, out to the sides and back along the jaw, with a light at the end of each
        ModelPartData feeler0Left = jaw.addChild("feeler0_left", ModelPartBuilder.create().uv(244, 5).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 11.0F, 1.0F), ModelTransform.of(6.0F, 5.0F, -32.0F, 0.925F, 0.0F, -0.9425F));
        ModelPartData feeler0Right = jaw.addChild("feeler0_right", ModelPartBuilder.create().uv(244, 5).mirrored().cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 11.0F, 1.0F).mirrored(false), ModelTransform.of(-6.0F, 5.0F, -32.0F, 0.925F, 0.0F, 0.9425F));
        ModelPartData feelerb0Left = feeler0Left.addChild("feelerb0_left", ModelPartBuilder.create().uv(252, 6).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 11.0F, 1.0F), ModelTransform.of(0.0F, 11.0F, 0.0F, 0.4189F, 0.0F, 0.0F));
        ModelPartData feelerb0Right = feeler0Right.addChild("feelerb0_right", ModelPartBuilder.create().uv(252, 6).mirrored().cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 11.0F, 1.0F).mirrored(false), ModelTransform.of(0.0F, 11.0F, 0.0F, 0.4189F, 0.0F, 0.0F));
        feelerb0Left.addChild("bud0_left", ModelPartBuilder.create().uv(238, 17).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        feelerb0Right.addChild("bud0_right", ModelPartBuilder.create().uv(238, 17).mirrored().cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        ModelPartData feeler1Left = jaw.addChild("feeler1_left", ModelPartBuilder.create().uv(248, 7).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 9.0F, 1.0F), ModelTransform.of(9.0F, 5.0F, -23.0F, 0.925F, 0.0F, -0.8029F));
        ModelPartData feeler1Right = jaw.addChild("feeler1_right", ModelPartBuilder.create().uv(248, 7).mirrored().cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 9.0F, 1.0F).mirrored(false), ModelTransform.of(-9.0F, 5.0F, -23.0F, 0.925F, 0.0F, 0.8029F));
        ModelPartData feelerb1Left = feeler1Left.addChild("feelerb1_left", ModelPartBuilder.create().uv(246, 17).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 9.0F, 1.0F), ModelTransform.of(0.0F, 9.0F, 0.0F, 0.4189F, 0.0F, 0.0F));
        ModelPartData feelerb1Right = feeler1Right.addChild("feelerb1_right", ModelPartBuilder.create().uv(246, 17).mirrored().cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 9.0F, 1.0F).mirrored(false), ModelTransform.of(0.0F, 9.0F, 0.0F, 0.4189F, 0.0F, 0.0F));
        feelerb1Left.addChild("bud1_left", ModelPartBuilder.create().uv(238, 17).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.pivot(0.0F, 9.0F, 0.0F));
        feelerb1Right.addChild("bud1_right", ModelPartBuilder.create().uv(238, 17).mirrored().cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.pivot(0.0F, 9.0F, 0.0F));
        // its long back, link after link: a broad box, a narrower one on it, and the belly under it; and along the middle a sail, a sheet to a link
        ModelPartData trunk = root.addChild("trunk", ModelPartBuilder.create().uv(76, 47).cuboid(-12.0F, -6.0F, 0.0F, 24.0F, 13.0F, 31.0F).uv(0, 91).cuboid(-9.0F, -11.0F, 0.0F, 18.0F, 5.0F, 31.0F).uv(98, 91).cuboid(-9.0F, 7.0F, 0.0F, 18.0F, 4.0F, 31.0F), ModelTransform.pivot(0.0F, -7.0F, 37.0F));
        trunk.addChild("sail_0", ModelPartBuilder.create().uv(186, 47).cuboid(0.0F, -13.0F, 0.0F, 0.0F, 14.0F, 30.0F, Flat.X), ModelTransform.pivot(0.0F, -11.0F, 1.0F));
        ModelPartData waist = trunk.addChild("waist", ModelPartBuilder.create().uv(98, 126).cuboid(-11.0F, -5.0F, 0.0F, 22.0F, 11.0F, 27.0F).uv(0, 127).cuboid(-8.0F, -10.0F, 0.0F, 16.0F, 5.0F, 27.0F).uv(0, 159).cuboid(-8.0F, 6.0F, 0.0F, 16.0F, 3.0F, 27.0F), ModelTransform.pivot(0.0F, 0.0F, 30.0F));
        waist.addChild("sail_1", ModelPartBuilder.create().uv(196, 91).cuboid(0.0F, -10.0F, 0.0F, 0.0F, 11.0F, 26.0F, Flat.X), ModelTransform.pivot(0.0F, -10.0F, 1.0F));
        ModelPartData loin = waist.addChild("loin", ModelPartBuilder.create().uv(86, 164).cuboid(-9.0F, -4.0F, 0.0F, 18.0F, 9.0F, 24.0F).uv(0, 58).cuboid(-6.0F, -8.0F, 0.0F, 12.0F, 4.0F, 24.0F).uv(170, 164).cuboid(-6.0F, 5.0F, 0.0F, 12.0F, 2.0F, 24.0F), ModelTransform.pivot(0.0F, 0.0F, 26.0F));
        loin.addChild("sail_2", ModelPartBuilder.create().uv(196, 128).cuboid(0.0F, -8.0F, 0.0F, 0.0F, 9.0F, 23.0F, Flat.X), ModelTransform.pivot(0.0F, -8.0F, 1.0F));
        ModelPartData stem = loin.addChild("stem", ModelPartBuilder.create().uv(0, 189).cuboid(-7.0F, -3.0F, 0.0F, 14.0F, 7.0F, 21.0F).uv(170, 190).cuboid(-4.0F, -6.0F, 0.0F, 8.0F, 3.0F, 21.0F), ModelTransform.pivot(0.0F, 0.0F, 23.0F));
        stem.addChild("sail_3", ModelPartBuilder.create().uv(70, 197).cuboid(0.0F, -6.0F, 0.0F, 0.0F, 7.0F, 20.0F, Flat.X), ModelTransform.pivot(0.0F, -6.0F, 1.0F));
        ModelPartData stalk = stem.addChild("stalk", ModelPartBuilder.create().uv(110, 197).cuboid(-4.0F, -2.0F, 0.0F, 8.0F, 5.0F, 18.0F), ModelTransform.pivot(0.0F, 0.0F, 20.0F));
        stalk.addChild("sail_4", ModelPartBuilder.create().uv(162, 214).cuboid(0.0F, -4.0F, 0.0F, 0.0F, 5.0F, 17.0F, Flat.X), ModelTransform.pivot(0.0F, -2.0F, 1.0F));
        ModelPartData whip = stalk.addChild("whip", ModelPartBuilder.create().uv(218, 29).cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 13.0F), ModelTransform.pivot(0.0F, 0.0F, 17.0F));
        whip.addChild("sail_5", ModelPartBuilder.create().uv(228, 190).cuboid(0.0F, -3.0F, 0.0F, 0.0F, 4.0F, 12.0F, Flat.X), ModelTransform.pivot(0.0F, -2.0F, 1.0F));
        // a girdle of bone behind the head, which carries the great fins
        trunk.addChild("girdle", ModelPartBuilder.create().uv(196, 214).cuboid(-13.0F, -7.0F, 0.0F, 26.0F, 15.0F, 3.0F).uv(76, 38).cuboid(-10.0F, -12.0F, 0.0F, 20.0F, 5.0F, 3.0F), ModelTransform.NONE);
        // the great fins: a bone and a sheet behind it, and at the end of that another, with the fingers in it
        ModelPartData armLeft = trunk.addChild("arm_left", ModelPartBuilder.create().uv(0, 217).cuboid(-1.0F, -2.0F, -2.0F, 13.0F, 3.0F, 4.0F).uv(110, 220).cuboid(0.0F, 0.0F, 2.0F, 12.0F, 0.0F, 9.0F, Flat.Y), ModelTransform.of(12.0F, -3.0F, 8.0F, 0.0F, -0.4189F, 0.0698F));
        ModelPartData armRight = trunk.addChild("arm_right", ModelPartBuilder.create().uv(0, 217).mirrored().cuboid(-12.0F, -2.0F, -2.0F, 13.0F, 3.0F, 4.0F).mirrored(false).uv(110, 220).mirrored().cuboid(-12.0F, 0.0F, 2.0F, 12.0F, 0.0F, 9.0F, Flat.Y).mirrored(false), ModelTransform.of(-12.0F, -3.0F, 8.0F, 0.0F, 0.4189F, -0.0698F));
        armLeft.addChild("palm_left", ModelPartBuilder.create().uv(0, 86).cuboid(0.0F, -1.0F, -2.0F, 18.0F, 2.0F, 2.0F).uv(0, 224).cuboid(0.0F, 0.0F, 0.0F, 18.0F, 0.0F, 16.0F, Flat.Y), ModelTransform.of(12.0F, 0.0F, 0.0F, 0.0F, -0.1047F, 0.0873F));
        armRight.addChild("palm_right", ModelPartBuilder.create().uv(0, 86).mirrored().cuboid(-18.0F, -1.0F, -2.0F, 18.0F, 2.0F, 2.0F).mirrored(false).uv(0, 224).mirrored().cuboid(-18.0F, 0.0F, 0.0F, 18.0F, 0.0F, 16.0F, Flat.Y).mirrored(false), ModelTransform.of(-12.0F, 0.0F, 0.0F, 0.0F, 0.1047F, -0.0873F));
        // the lesser ones, further back; two that stand up and hang down before the tail
        loin.addChild("leg_left", ModelPartBuilder.create().uv(40, 86).cuboid(0.0F, -1.0F, -2.0F, 12.0F, 2.0F, 2.0F).uv(68, 224).cuboid(0.0F, 0.0F, 0.0F, 12.0F, 0.0F, 9.0F, Flat.Y), ModelTransform.of(8.0F, 2.0F, 8.0F, 0.0F, -0.5585F, 0.4189F));
        loin.addChild("leg_right", ModelPartBuilder.create().uv(40, 86).mirrored().cuboid(-12.0F, -1.0F, -2.0F, 12.0F, 2.0F, 2.0F).mirrored(false).uv(68, 224).mirrored().cuboid(-12.0F, 0.0F, 0.0F, 12.0F, 0.0F, 9.0F, Flat.Y).mirrored(false), ModelTransform.of(-8.0F, 2.0F, 8.0F, 0.0F, 0.5585F, -0.4189F));
        stem.addChild("lobe", ModelPartBuilder.create().uv(110, 229).cuboid(0.0F, -12.0F, 0.0F, 0.0F, 13.0F, 11.0F, Flat.X), ModelTransform.of(0.0F, -5.0F, 7.0F, -0.3491F, 0.0F, 0.0F));
        stem.addChild("dewlap", ModelPartBuilder.create().uv(132, 229).cuboid(0.0F, -1.0F, 0.0F, 0.0F, 13.0F, 11.0F, Flat.X), ModelTransform.of(0.0F, 4.0F, 7.0F, 0.3491F, 0.0F, 0.0F));
        // and the tail: a fan above, a fan below, and between them a long thread with the last of its lights
        whip.addChild("fan_top", ModelPartBuilder.create().uv(196, 232).cuboid(0.0F, -19.0F, 0.0F, 0.0F, 20.0F, 16.0F, Flat.X), ModelTransform.of(0.0F, 0.0F, 11.0F, -0.3491F, 0.0F, 0.0F));
        whip.addChild("fan_low", ModelPartBuilder.create().uv(228, 232).cuboid(0.0F, -1.0F, 0.0F, 0.0F, 17.0F, 14.0F, Flat.X), ModelTransform.of(0.0F, 0.0F, 11.0F, 0.3491F, 0.0F, 0.0F));
        ModelPartData thread = whip.addChild("thread", ModelPartBuilder.create().uv(68, 233).cuboid(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 9.0F), ModelTransform.pivot(0.0F, 0.0F, 12.0F));
        ModelPartData threadb = thread.addChild("threadb", ModelPartBuilder.create().uv(68, 233).cuboid(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 9.0F), ModelTransform.pivot(0.0F, 0.0F, 9.0F));
        threadb.addChild("lamp", ModelPartBuilder.create().uv(76, 32).cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.0F), ModelTransform.pivot(0.0F, 0.0F, 9.0F));
        // it was moored once: a ring in the bone behind its cheek on either side, and what is left of the chains
        ModelPartData ringLeft = trunk.addChild("ring_left", ModelPartBuilder.create().uv(238, 21).cuboid(-0.5F, 0.0F, -1.5F, 1.0F, 3.0F, 3.0F), ModelTransform.of(13.0F, 4.0F, 1.5F, 0.0F, 0.0F, -0.1222F));
        ModelPartData chainLeft0 = ringLeft.addChild("chain_left_0", ModelPartBuilder.create().uv(238, 9).cuboid(-1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, 2.0F, 0.0F, 0.6981F, 0.0F, 0.0F));
        ModelPartData chainLeft1 = chainLeft0.addChild("chain_left_1", ModelPartBuilder.create().uv(250, 18).cuboid(0.0F, 0.0F, -1.5F, 0.0F, 4.0F, 3.0F, Flat.X), ModelTransform.of(0.0F, 3.0F, 0.0F, 0.4887F, 0.0F, 0.0F));
        ModelPartData chainLeft2 = chainLeft1.addChild("chain_left_2", ModelPartBuilder.create().uv(238, 9).cuboid(-1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, 3.0F, 0.0F, 0.2443F, 0.0F, 0.0F));
        ModelPartData chainLeft3 = chainLeft2.addChild("chain_left_3", ModelPartBuilder.create().uv(250, 18).cuboid(0.0F, 0.0F, -1.5F, 0.0F, 4.0F, 3.0F, Flat.X), ModelTransform.of(0.0F, 3.0F, 0.0F, 0.1047F, 0.0F, 0.0F));
        ModelPartData chainLeft4 = chainLeft3.addChild("chain_left_4", ModelPartBuilder.create().uv(238, 9).cuboid(-1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 0.0F, Flat.Z), ModelTransform.pivot(0.0F, 3.0F, 0.0F));
        ModelPartData chainLeft5 = chainLeft4.addChild("chain_left_5", ModelPartBuilder.create().uv(250, 18).cuboid(0.0F, 0.0F, -1.5F, 0.0F, 4.0F, 3.0F, Flat.X), ModelTransform.pivot(0.0F, 3.0F, 0.0F));
        ModelPartData chainLeft6 = chainLeft5.addChild("chain_left_6", ModelPartBuilder.create().uv(238, 9).cuboid(-1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 0.0F, Flat.Z), ModelTransform.pivot(0.0F, 3.0F, 0.0F));
        chainLeft6.addChild("chain_left_7", ModelPartBuilder.create().uv(250, 18).cuboid(0.0F, 0.0F, -1.5F, 0.0F, 4.0F, 3.0F, Flat.X), ModelTransform.pivot(0.0F, 3.0F, 0.0F));
        ModelPartData ringRight = trunk.addChild("ring_right", ModelPartBuilder.create().uv(238, 21).cuboid(-0.5F, 0.0F, -1.5F, 1.0F, 3.0F, 3.0F), ModelTransform.of(-13.0F, 4.0F, 1.5F, 0.0F, 0.0F, 0.1222F));
        ModelPartData chainRight0 = ringRight.addChild("chain_right_0", ModelPartBuilder.create().uv(238, 9).cuboid(-1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, 2.0F, 0.0F, 0.6981F, 0.0F, 0.0F));
        ModelPartData chainRight1 = chainRight0.addChild("chain_right_1", ModelPartBuilder.create().uv(250, 18).cuboid(0.0F, 0.0F, -1.5F, 0.0F, 4.0F, 3.0F, Flat.X), ModelTransform.of(0.0F, 3.0F, 0.0F, 0.4887F, 0.0F, 0.0F));
        ModelPartData chainRight2 = chainRight1.addChild("chain_right_2", ModelPartBuilder.create().uv(238, 9).cuboid(-1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, 3.0F, 0.0F, 0.2443F, 0.0F, 0.0F));
        ModelPartData chainRight3 = chainRight2.addChild("chain_right_3", ModelPartBuilder.create().uv(250, 18).cuboid(0.0F, 0.0F, -1.5F, 0.0F, 4.0F, 3.0F, Flat.X), ModelTransform.of(0.0F, 3.0F, 0.0F, 0.1047F, 0.0F, 0.0F));
        chainRight3.addChild("chain_right_4", ModelPartBuilder.create().uv(238, 9).cuboid(-1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 0.0F, Flat.Z), ModelTransform.pivot(0.0F, 3.0F, 0.0F));
        return TexturedModelData.of(data, 256, 288);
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
            this.sails[i].roll = (0.09F + 0.012F * i) * MathHelper.sin(t * 1.9F - i * 1.1F);
            this.sails[i].pitch = 0.03F * MathHelper.sin(t * 1.1F - i * 0.9F);
        }
        // every so often it shuts its eyes, slowly, as cattle do; not when it looks at somebody
        float open = Math.max(heeds, MathHelper.clamp(MathHelper.abs(MathHelper.sin(age * 0.013F)) * 26.0F, 0.0F, 1.0F));
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? 1.0F : -1.0F;
            this.lids[s].yScale = MathHelper.lerp(open, 2.6F, 1.0F - 0.5F * heeds);
            this.underlids[s].yScale = MathHelper.lerp(open, 1.5F, 1.0F - 0.5F * heeds);
            this.covers[s].yaw += side * (0.02F + 0.13F * (0.5F + 0.5F * MathHelper.sin(t * 1.3F)));
            // the great fins: up with the arm, the palm after it
            float beat = t * 0.8F;
            this.arms[s].roll += side * 0.13F * MathHelper.sin(beat);
            this.arms[s].yaw += side * 0.10F * MathHelper.cos(beat);
            this.palms[s].roll += side * 0.17F * MathHelper.sin(beat - 0.8F);
            this.palms[s].yaw += side * 0.05F * MathHelper.sin(beat - 1.5F);
            // and the lesser ones the other way about
            this.legs[s].roll += side * 0.15F * MathHelper.sin(beat + 2.4F);
            this.legs[s].yaw += side * 0.16F * MathHelper.cos(beat + 2.4F);
            for (int i = 0; i < 2; i++) {
                for (int k = 0; k < 2; k++) {
                    this.feelers[s][i][k].pitch += (0.06F + 0.08F * k) * MathHelper.sin(t * 1.5F - k * 0.9F + i * 1.3F + s * 0.7F);
                    this.feelers[s][i][k].roll += side * 0.06F * MathHelper.sin(t * 1.1F - k * 0.7F + i);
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
