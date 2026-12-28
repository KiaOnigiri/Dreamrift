package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.math.MathHelper;

/** The train on the rails that come from nowhere: an engine, a van for the mail, and a carriage with seven windows. */
public class TrainModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_train"), "main");
    /** The windows of the carriage: how wide and how high each is, how high its middle lies, how far out the side of the carriage; and where along the train the first is, and how far to the next. */
    public static final float WINDOW_W = 13.0F, WINDOW_H = 13.0F, WINDOW_Y = -14.5F, SIDE = 16.0F, FIRST = 69.0F, NEXT = 20.0F;
    public static final int WINDOWS = 7;
    private static final String[] SIDES = {"_left", "_right"};
    private final ModelPart root;
    private final ModelPart[][] drive = new ModelPart[2][3], idle = new ModelPart[2][8];
    private final ModelPart[] rods = new ModelPart[2], pistons = new ModelPart[2];

    public TrainModel(ModelPart part) {
        this.root = part;
        ModelPart engine = part.getChild("engine"), van = part.getChild("van"), coach = part.getChild("coach");
        for (int s = 0; s < 2; s++) {
            for (int i = 0; i < 3; i++) {
                this.drive[s][i] = engine.getChild("drive" + SIDES[s] + "_" + i);
            }
            for (int i = 0; i < 8; i++) {
                this.idle[s][i] = i < 2 ? engine.getChild("idle" + SIDES[s] + "_" + i) : i < 4 ? van.getChild("idle_v" + SIDES[s] + "_" + (i - 2)) : coach.getChild("idle_c" + SIDES[s] + "_" + (i - 4));
            }
            this.rods[s] = engine.getChild("rod" + SIDES[s]);
            this.pistons[s] = engine.getChild("piston" + SIDES[s]);
        }
    }

    public ModelPart root() {
        return this.root;
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        // the engine: a boiler with its chimney and its dome, a cab, a bunker for coal
        ModelPartData engine = root.addChild("engine", ModelPartBuilder.create().uv(658, 0).cuboid(-12.0F, 9.0F, -78.0F, 24.0F, 4.0F, 156.0F), ModelTransform.pivot(0.0F, 0.0F, -168.0F));
        engine.addChild("boiler", ModelPartBuilder.create().uv(807, 160).cuboid(-12.0F, -19.0F, -60.0F, 24.0F, 22.0F, 92.0F).uv(228, 464).cuboid(-9.0F, -22.0F, -60.2F, 18.0F, 28.0F, 92.0F).uv(776, 297).cuboid(-14.0F, -15.0F, -59.8F, 28.0F, 14.0F, 92.0F), ModelTransform.NONE);
        engine.addChild("smokebox", ModelPartBuilder.create().uv(80, 103).cuboid(-12.5F, -19.5F, -71.0F, 25.0F, 23.0F, 12.0F).uv(466, 40).cuboid(-9.5F, -22.5F, -71.2F, 19.0F, 29.0F, 12.0F).uv(234, 127).cuboid(-14.5F, -15.5F, -70.8F, 29.0F, 15.0F, 12.0F), ModelTransform.NONE);
        engine.addChild("face", ModelPartBuilder.create().uv(236, 36).cuboid(-9.0F, -14.0F, -73.0F, 18.0F, 12.0F, 3.0F, new Dilation(0.1F)).uv(362, 0).cuboid(-6.0F, -17.0F, -73.0F, 12.0F, 18.0F, 3.0F).uv(112, 7).cuboid(-1.0F, -9.0F, -75.0F, 2.0F, 2.0F, 3.0F), ModelTransform.NONE);
        engine.addChild("lamp", ModelPartBuilder.create().uv(30, 35).cuboid(-4.0F, -31.0F, -73.0F, 8.0F, 8.0F, 7.0F).uv(38, 125).cuboid(-3.0F, -33.0F, -72.0F, 6.0F, 2.0F, 5.0F).uv(112, 0).cuboid(-3.0F, -30.0F, -74.0F, 6.0F, 6.0F, 1.0F), ModelTransform.NONE);
        engine.addChild("chimney", ModelPartBuilder.create().uv(290, 0).cuboid(-5.0F, -39.0F, -70.0F, 10.0F, 18.0F, 10.0F).uv(110, 70).cuboid(-6.5F, -44.0F, -71.5F, 13.0F, 5.0F, 13.0F).uv(0, 125).cuboid(-5.5F, -24.0F, -70.5F, 11.0F, 3.0F, 11.0F), ModelTransform.NONE);
        engine.addChild("dome", ModelPartBuilder.create().uv(110, 48).cuboid(-6.0F, -29.0F, -30.0F, 12.0F, 8.0F, 14.0F).uv(86, 48).cuboid(-4.0F, -31.0F, -28.0F, 8.0F, 2.0F, 10.0F), ModelTransform.NONE);
        engine.addChild("dome_1", ModelPartBuilder.create().uv(26, 103).cuboid(-4.0F, -28.0F, 4.0F, 8.0F, 7.0F, 9.0F).uv(150, 0).cuboid(-1.0F, -34.0F, 6.0F, 2.0F, 6.0F, 2.0F), ModelTransform.NONE);
        engine.addChild("boards", ModelPartBuilder.create().uv(0, 530).cuboid(-17.0F, 5.0F, -66.0F, 34.0F, 2.0F, 98.0F), ModelTransform.NONE);
        engine.addChild("rail_left", ModelPartBuilder.create().uv(146, 0).cuboid(-0.5F, -0.5F, -58.0F, 1.0F, 1.0F, 88.0F), ModelTransform.pivot(12.45F, -17.0F, 0.0F));
        engine.addChild("rail_right", ModelPartBuilder.create().uv(146, 0).mirrored().cuboid(-0.5F, -0.5F, -58.0F, 1.0F, 1.0F, 88.0F), ModelTransform.pivot(-12.45F, -17.0F, 0.0F));
        engine.addChild("cab", ModelPartBuilder.create().uv(88, 203).cuboid(-16.0F, -30.0F, 32.0F, 32.0F, 14.0F, 2.0F).uv(528, 40).cuboid(-16.0F, -16.0F, 32.0F, 32.0F, 25.0F, 2.0F).uv(96, 0).cuboid(-16.0F, -8.0F, 34.0F, 2.0F, 17.0F, 30.0F).uv(324, 57).cuboid(14.0F, -8.0F, 34.0F, 2.0F, 17.0F, 30.0F).uv(563, 0).cuboid(-16.0F, -30.0F, 34.0F, 2.0F, 4.0F, 30.0F).uv(316, 104).cuboid(14.0F, -30.0F, 34.0F, 2.0F, 4.0F, 30.0F).uv(67, 1).cuboid(-16.0F, -26.0F, 34.0F, 2.0F, 18.0F, 4.0F).uv(330, 0).cuboid(14.0F, -26.0F, 34.0F, 2.0F, 18.0F, 4.0F).uv(385, 0).cuboid(-16.0F, -26.0F, 60.0F, 2.0F, 18.0F, 4.0F).uv(236, 55).cuboid(14.0F, -26.0F, 60.0F, 2.0F, 18.0F, 4.0F).uv(236, 55).cuboid(-14.0F, 7.0F, 34.0F, 28.0F, 2.0F, 30.0F).uv(0, 0).cuboid(-14.0F, -26.0F, 62.0F, 28.0F, 33.0F, 2.0F), ModelTransform.NONE);
        engine.addChild("fire", ModelPartBuilder.create().uv(260, 39).cuboid(-6.0F, -4.0F, 33.6F, 12.0F, 9.0F, 1.0F), ModelTransform.NONE);
        engine.addChild("cab_roof", ModelPartBuilder.create().uv(0, 62).cuboid(-18.0F, -33.0F, 29.0F, 36.0F, 3.0F, 38.0F).uv(466, 0).cuboid(-15.0F, -36.0F, 29.4F, 30.0F, 3.0F, 37.0F).uv(234, 89).cuboid(-10.0F, -38.0F, 29.8F, 20.0F, 2.0F, 36.0F), ModelTransform.NONE);
        engine.addChild("bunker", ModelPartBuilder.create().uv(0, 203).cuboid(-15.0F, -10.0F, 64.0F, 30.0F, 19.0F, 14.0F, new Dilation(0.2F)), ModelTransform.NONE);
        engine.addChild("coal", ModelPartBuilder.create().uv(658, 0).cuboid(-13.0F, -13.0F, 65.0F, 26.0F, 4.0F, 12.0F).uv(110, 88).cuboid(-9.0F, -15.0F, 67.0F, 17.0F, 3.0F, 8.0F), ModelTransform.NONE);
        engine.addChild("beam", ModelPartBuilder.create().uv(290, 39).cuboid(-15.0F, 6.0F, -80.0F, 30.0F, 6.0F, 4.0F).uv(0, 149).cuboid(-15.0F, 7.0F, 76.0F, 30.0F, 5.0F, 3.0F, new Dilation(0.1F)), ModelTransform.NONE);
        engine.addChild("buffer_left", ModelPartBuilder.create().uv(0, 35).cuboid(-1.5F, -1.5F, -6.0F, 3.0F, 3.0F, 6.0F).uv(0, 44).cuboid(-3.0F, -3.0F, -8.0F, 6.0F, 6.0F, 2.0F), ModelTransform.pivot(9.0F, 9.0F, -80.0F));
        engine.addChild("buffer_right", ModelPartBuilder.create().uv(0, 35).mirrored().cuboid(-1.5F, -1.5F, -6.0F, 3.0F, 3.0F, 6.0F).uv(0, 44).mirrored().cuboid(-3.0F, -3.0F, -8.0F, 6.0F, 6.0F, 2.0F), ModelTransform.pivot(-9.0F, 9.0F, -80.0F));
        engine.addChild("cylinder_left", ModelPartBuilder.create().uv(0, 35).cuboid(-3.0F, -4.0F, -10.0F, 6.0F, 8.0F, 18.0F), ModelTransform.pivot(15.0F, 13.0F, -52.0F));
        engine.addChild("cylinder_right", ModelPartBuilder.create().uv(0, 35).mirrored().cuboid(-3.0F, -4.0F, -10.0F, 6.0F, 8.0F, 18.0F), ModelTransform.pivot(-15.0F, 13.0F, -52.0F));
        engine.addChild("step_left", ModelPartBuilder.create().uv(254, 44).cuboid(0.0F, 0.0F, 0.0F, 5.0F, 1.0F, 7.0F).uv(135, 88).cuboid(0.0F, -6.0F, 0.0F, 5.0F, 1.0F, 7.0F).uv(158, 0).cuboid(1.0F, -10.0F, 1.0F, 1.0F, 10.0F, 1.0F).uv(0, 61).cuboid(1.0F, -10.0F, 5.0F, 1.0F, 10.0F, 1.0F), ModelTransform.pivot(13.0F, 19.0F, 40.0F));
        engine.addChild("step_right", ModelPartBuilder.create().uv(254, 44).mirrored().cuboid(-5.0F, 0.0F, 0.0F, 5.0F, 1.0F, 7.0F).uv(135, 88).mirrored().cuboid(-5.0F, -6.0F, 0.0F, 5.0F, 1.0F, 7.0F).uv(158, 0).mirrored().cuboid(-2.0F, -10.0F, 1.0F, 1.0F, 10.0F, 1.0F).uv(0, 61).mirrored().cuboid(-2.0F, -10.0F, 5.0F, 1.0F, 10.0F, 1.0F), ModelTransform.pivot(-13.0F, 19.0F, 40.0F));
        engine.addChild("drive_left_0", ModelPartBuilder.create().uv(236, 0).cuboid(-1.5F, -9.0F, -9.0F, 3.0F, 18.0F, 18.0F), ModelTransform.pivot(12.6F, 15.0F, -20.0F));
        engine.addChild("drive_right_0", ModelPartBuilder.create().uv(236, 0).mirrored().cuboid(-1.5F, -9.0F, -9.0F, 3.0F, 18.0F, 18.0F), ModelTransform.pivot(-12.6F, 15.0F, -20.0F));
        engine.addChild("drive_left_1", ModelPartBuilder.create().uv(236, 0).cuboid(-1.5F, -9.0F, -9.0F, 3.0F, 18.0F, 18.0F), ModelTransform.pivot(12.6F, 15.0F, 4.0F));
        engine.addChild("drive_right_1", ModelPartBuilder.create().uv(236, 0).mirrored().cuboid(-1.5F, -9.0F, -9.0F, 3.0F, 18.0F, 18.0F), ModelTransform.pivot(-12.6F, 15.0F, 4.0F));
        engine.addChild("drive_left_2", ModelPartBuilder.create().uv(236, 0).cuboid(-1.5F, -9.0F, -9.0F, 3.0F, 18.0F, 18.0F), ModelTransform.pivot(12.6F, 15.0F, 28.0F));
        engine.addChild("drive_right_2", ModelPartBuilder.create().uv(236, 0).mirrored().cuboid(-1.5F, -9.0F, -9.0F, 3.0F, 18.0F, 18.0F), ModelTransform.pivot(-12.6F, 15.0F, 28.0F));
        engine.addChild("idle_left_0", ModelPartBuilder.create().uv(94, 0).cuboid(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), ModelTransform.pivot(12.4F, 18.0F, -58.0F));
        engine.addChild("idle_right_0", ModelPartBuilder.create().uv(94, 0).mirrored().cuboid(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), ModelTransform.pivot(-12.4F, 18.0F, -58.0F));
        engine.addChild("idle_left_1", ModelPartBuilder.create().uv(94, 0).cuboid(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), ModelTransform.pivot(12.4F, 18.0F, 60.0F));
        engine.addChild("idle_right_1", ModelPartBuilder.create().uv(94, 0).mirrored().cuboid(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), ModelTransform.pivot(-12.4F, 18.0F, 60.0F));
        engine.addChild("rod_left", ModelPartBuilder.create().uv(236, 0).cuboid(-0.5F, -1.5F, -24.0F, 1.0F, 3.0F, 52.0F), ModelTransform.pivot(15.0F, 15.0F, 4.0F));
        engine.addChild("piston_left", ModelPartBuilder.create().uv(66, 0).cuboid(-0.5F, -1.0F, -24.0F, 1.0F, 2.0F, 26.0F), ModelTransform.pivot(15.0F, 14.0F, -22.0F));
        engine.addChild("rod_right", ModelPartBuilder.create().uv(236, 0).mirrored().cuboid(-0.5F, -1.5F, -24.0F, 1.0F, 3.0F, 52.0F), ModelTransform.pivot(-15.0F, 15.0F, 4.0F));
        engine.addChild("piston_right", ModelPartBuilder.create().uv(66, 0).mirrored().cuboid(-0.5F, -1.0F, -24.0F, 1.0F, 2.0F, 26.0F), ModelTransform.pivot(-15.0F, 14.0F, -22.0F));
        // the van: nothing but doors, and a horn with a letter on either side of it
        ModelPartData van = root.addChild("van", ModelPartBuilder.create().uv(424, 320).cuboid(-13.0F, 8.0F, -62.0F, 26.0F, 5.0F, 124.0F, new Dilation(0.1F)), ModelTransform.pivot(0.0F, 0.0F, -20.0F));
        van.addChild("van_body", ModelPartBuilder.create().uv(0, 244).cuboid(-16.0F, -26.0F, -62.0F, 32.0F, 33.0F, 124.0F).uv(0, 401).cuboid(-17.0F, 5.0F, -63.0F, 34.0F, 3.0F, 126.0F), ModelTransform.NONE);
        van.addChild("van_roof", ModelPartBuilder.create().uv(609, 166).cuboid(-17.5F, -29.0F, -64.0F, 35.0F, 3.0F, 128.0F).uv(245, 334).cuboid(-14.5F, -32.0F, -63.6F, 29.0F, 3.0F, 127.0F).uv(631, 297).cuboid(-9.5F, -34.0F, -63.2F, 19.0F, 2.0F, 126.0F), ModelTransform.NONE);
        van.addChild("van_door_left", ModelPartBuilder.create().uv(34, 0).cuboid(0.0F, -13.0F, -15.0F, 1.0F, 28.0F, 30.0F, new Dilation(0.1F)).uv(0, 0).cuboid(0.0F, -15.0F, -30.0F, 2.0F, 2.0F, 60.0F), ModelTransform.pivot(16.0F, -9.0F, 0.0F));
        van.addChild("van_door_right", ModelPartBuilder.create().uv(34, 0).mirrored().cuboid(-1.0F, -13.0F, -15.0F, 1.0F, 28.0F, 30.0F, new Dilation(0.1F)).uv(0, 0).mirrored().cuboid(-2.0F, -15.0F, -30.0F, 2.0F, 2.0F, 60.0F), ModelTransform.pivot(-16.0F, -9.0F, 0.0F));
        van.addChild("van_box", ModelPartBuilder.create().uv(290, 0).cuboid(-10.0F, 13.0F, -16.0F, 20.0F, 7.0F, 32.0F), ModelTransform.NONE);
        van.addChild("van_lamp_left", ModelPartBuilder.create().uv(90, 0).cuboid(-1.0F, 0.0F, -2.0F, 3.0F, 5.0F, 4.0F), ModelTransform.pivot(17.0F, -24.0F, -56.0F));
        van.addChild("van_lamp_right", ModelPartBuilder.create().uv(90, 0).mirrored().cuboid(-2.0F, 0.0F, -2.0F, 3.0F, 5.0F, 4.0F), ModelTransform.pivot(-17.0F, -24.0F, -56.0F));
        van.addChild("idle_v_left_0", ModelPartBuilder.create().uv(130, 0).cuboid(-1.5F, -7.0F, -7.0F, 3.0F, 14.0F, 14.0F), ModelTransform.pivot(12.4F, 17.0F, -46.0F));
        van.addChild("idle_v_right_0", ModelPartBuilder.create().uv(130, 0).mirrored().cuboid(-1.5F, -7.0F, -7.0F, 3.0F, 14.0F, 14.0F), ModelTransform.pivot(-12.4F, 17.0F, -46.0F));
        van.addChild("idle_v_left_1", ModelPartBuilder.create().uv(130, 0).cuboid(-1.5F, -7.0F, -7.0F, 3.0F, 14.0F, 14.0F), ModelTransform.pivot(12.4F, 17.0F, 46.0F));
        van.addChild("idle_v_right_1", ModelPartBuilder.create().uv(130, 0).mirrored().cuboid(-1.5F, -7.0F, -7.0F, 3.0F, 14.0F, 14.0F), ModelTransform.pivot(-12.4F, 17.0F, 46.0F));
        // the carriage, with a platform at its end, and seven windows on either side
        ModelPartData coach = root.addChild("coach", ModelPartBuilder.create().uv(0, 203).cuboid(-13.0F, 8.0F, -80.0F, 26.0F, 5.0F, 160.0F, new Dilation(0.1F)), ModelTransform.pivot(0.0F, 0.0F, 138.0F));
        coach.addChild("coach_body", ModelPartBuilder.create().uv(0, 24).cuboid(-16.0F, -26.0F, -80.0F, 32.0F, 33.0F, 146.0F).uv(236, 5).cuboid(-17.0F, 5.0F, -81.0F, 34.0F, 3.0F, 162.0F).uv(393, 170).cuboid(-17.0F, -7.0F, -81.0F, 34.0F, 2.0F, 148.0F), ModelTransform.NONE);
        coach.addChild("coach_roof", ModelPartBuilder.create().uv(0, 0).cuboid(-17.5F, -29.0F, -82.0F, 35.0F, 3.0F, 164.0F).uv(466, 0).cuboid(-14.5F, -32.0F, -81.6F, 29.0F, 3.0F, 163.0F).uv(212, 170).cuboid(-9.5F, -34.0F, -81.2F, 19.0F, 2.0F, 162.0F), ModelTransform.NONE);
        coach.addChild("coach_post_left", ModelPartBuilder.create().uv(30, 59).cuboid(-1.0F, -31.0F, -1.0F, 2.0F, 31.0F, 2.0F, new Dilation(0.1F)), ModelTransform.pivot(15.0F, 5.0F, 78.0F));
        coach.addChild("coach_post_right", ModelPartBuilder.create().uv(30, 59).mirrored().cuboid(-1.0F, -31.0F, -1.0F, 2.0F, 31.0F, 2.0F, new Dilation(0.1F)), ModelTransform.pivot(-15.0F, 5.0F, 78.0F));
        coach.addChild("coach_rail", ModelPartBuilder.create().uv(393, 0).cuboid(-15.0F, -8.0F, 78.0F, 30.0F, 1.0F, 1.0F).uv(393, 2).cuboid(-15.0F, -2.0F, 78.0F, 30.0F, 1.0F, 1.0F), ModelTransform.NONE);
        coach.addChild("coach_door", ModelPartBuilder.create().uv(66, 0).cuboid(-6.0F, -20.0F, 66.0F, 12.0F, 25.0F, 1.0F, new Dilation(0.1F)), ModelTransform.NONE);
        coach.addChild("coach_vent", ModelPartBuilder.create().uv(0, 85).cuboid(-4.0F, -37.0F, -50.0F, 8.0F, 3.0F, 8.0F).uv(22, 125).cuboid(-4.0F, -37.0F, 0.0F, 8.0F, 3.0F, 8.0F), ModelTransform.NONE);
        coach.addChild("coach_box", ModelPartBuilder.create().uv(0, 103).cuboid(-10.0F, 13.0F, -20.0F, 20.0F, 6.0F, 40.0F), ModelTransform.NONE);
        coach.addChild("tail_lamp_left", ModelPartBuilder.create().uv(130, 0).cuboid(-1.5F, 0.0F, -1.0F, 3.0F, 4.0F, 3.0F), ModelTransform.pivot(11.0F, 1.0F, 80.0F));
        coach.addChild("tail_lamp_right", ModelPartBuilder.create().uv(130, 0).mirrored().cuboid(-1.5F, 0.0F, -1.0F, 3.0F, 4.0F, 3.0F), ModelTransform.pivot(-11.0F, 1.0F, 80.0F));
        coach.addChild("idle_c_left_0", ModelPartBuilder.create().uv(0, 61).cuboid(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), ModelTransform.pivot(12.4F, 18.0F, -62.0F));
        coach.addChild("idle_c_right_0", ModelPartBuilder.create().uv(0, 61).mirrored().cuboid(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), ModelTransform.pivot(-12.4F, 18.0F, -62.0F));
        coach.addChild("idle_c_left_1", ModelPartBuilder.create().uv(0, 61).cuboid(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), ModelTransform.pivot(12.4F, 18.0F, -46.0F));
        coach.addChild("idle_c_right_1", ModelPartBuilder.create().uv(0, 61).mirrored().cuboid(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), ModelTransform.pivot(-12.4F, 18.0F, -46.0F));
        coach.addChild("idle_c_left_2", ModelPartBuilder.create().uv(0, 61).cuboid(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), ModelTransform.pivot(12.4F, 18.0F, 46.0F));
        coach.addChild("idle_c_right_2", ModelPartBuilder.create().uv(0, 61).mirrored().cuboid(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), ModelTransform.pivot(-12.4F, 18.0F, 46.0F));
        coach.addChild("idle_c_left_3", ModelPartBuilder.create().uv(0, 61).cuboid(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), ModelTransform.pivot(12.4F, 18.0F, 62.0F));
        coach.addChild("idle_c_right_3", ModelPartBuilder.create().uv(0, 61).mirrored().cuboid(-1.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F), ModelTransform.pivot(-12.4F, 18.0F, 62.0F));
        // and what holds them together
        root.addChild("link", ModelPartBuilder.create().uv(136, 47).cuboid(-1.5F, 9.0F, -90.0F, 3.0F, 3.0F, 9.0F).uv(102, 138).cuboid(-1.5F, 9.0F, 41.0F, 3.0F, 3.0F, 18.0F), ModelTransform.NONE);
        root.addChild("pad_left", ModelPartBuilder.create().uv(260, 0).cuboid(-2.0F, 8.0F, -90.0F, 4.0F, 4.0F, 9.0F).uv(0, 103).cuboid(-2.0F, 8.0F, 41.0F, 4.0F, 4.0F, 18.0F), ModelTransform.pivot(9.0F, 0.0F, 0.0F));
        root.addChild("pad_right", ModelPartBuilder.create().uv(260, 0).mirrored().cuboid(-2.0F, 8.0F, -90.0F, 4.0F, 4.0F, 9.0F).uv(0, 103).mirrored().cuboid(-2.0F, 8.0F, 41.0F, 4.0F, 4.0F, 18.0F), ModelTransform.pivot(-9.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 1024, 1024);
    }

    /** Its wheels have run so many blocks. */
    public void pose(float run) {
        this.root.traverse().forEach(ModelPart::resetTransform);
        float big = run * 16.0F / 9.0F, small = run * 16.0F / 6.5F;
        for (int s = 0; s < 2; s++) {
            // (the two sides a quarter of a turn apart, as it is with engines)
            float a = big + s * 1.5708F;
            for (ModelPart w : this.drive[s]) {
                w.pitch = a;
            }
            for (ModelPart w : this.idle[s]) {
                w.pitch = small;
            }
            this.rods[s].pivotY += 5.0F * MathHelper.sin(a);
            this.rods[s].pivotZ -= 5.0F * MathHelper.cos(a);
            this.pistons[s].pivotZ -= 5.0F * MathHelper.cos(a);
        }
    }
}
