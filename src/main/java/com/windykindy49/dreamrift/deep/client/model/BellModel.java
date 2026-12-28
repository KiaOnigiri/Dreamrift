package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.Diver;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;

/**
 * The diving bell: eight windows in brass, a stepped dome, a pipe through the middle for the chain, four seats with cushions. The lantern, the screw, the arm,
 * the shelf, the gun, the sounder and the bands, ribs and bars of a thicker hull are there when they have been made for it.
 */
public final class BellModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_bell"), "main");
    public final ModelPart root;
    private final ModelPart fork, lamp, hub, leftLever, rightLever, valve, tong, pin, claw, firstWheel, secondWheel, gun, dish;
    private final ModelPart[] sides = new ModelPart[8], posts = new ModelPart[8], fingers = new ModelPart[3];
    private final List<ModelPart> glass = new ArrayList<>(), hull = new ArrayList<>(), hull2 = new ArrayList<>(), hull3 = new ArrayList<>(), sonar = new ArrayList<>(), lantern = new ArrayList<>(), screw = new ArrayList<>(), arm = new ArrayList<>(), shelf = new ArrayList<>();

    public BellModel(ModelPart part) {
        this.root = part;
        for (int i = 0; i < 8; i++) {
            ModelPart side = this.sides[i] = part.getChild("limb" + i), post = this.posts[i] = side.getChild("limb" + i + "_post");
            this.glass.add(side.getChild("limb" + i + "_glass"));
            this.hull.add(side.getChild("limb" + i + "_band"));
            this.hull.add(side.getChild("limb" + i + "_strap"));
            this.hull2.add(post.getChild("limb" + i + "_rib"));
            this.hull2.add(post.getChild("limb" + i + "_ribbed"));
            this.hull3.add(side.getChild("limb" + i + "_guard"));
            this.hull3.add(post.getChild("limb" + i + "_shoe"));
            this.screw.add(part.getChild("limb" + i + "_ring"));
        }
        this.fork = part.getChild("fork");
        this.lamp = this.fork.getChild("lamp");
        this.hub = part.getChild("hub");
        this.leftLever = part.getChild("left_lever");
        this.rightLever = part.getChild("right_lever");
        this.valve = part.getChild("valve");
        this.tong = part.getChild("tong");
        this.pin = part.getChild("pin");
        this.claw = part.getChild("claw");
        this.gun = part.getChild("gun");
        this.dish = part.getChild("dish");
        this.sonar.add(part.getChild("sonar"));
        this.sonar.add(this.dish);
        this.firstWheel = part.getChild("limb0_wheel");
        this.secondWheel = part.getChild("limb1_wheel");
        for (int i = 0; i < 3; i++) {
            this.fingers[i] = this.claw.getChild("limb" + i + "_finger");
        }
        this.lantern.add(part.getChild("bracket"));
        this.lantern.add(this.fork);
        this.screw.add(part.getChild("stern"));
        this.screw.add(this.hub);
        this.arm.add(part.getChild("shoulder"));
        for (int i = 3; i < 6; i++) {
            this.shelf.add(part.getChild("limb" + i + "_shelf"));
        }
        this.loose(false);
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        // eight sides, all alike: the skirt, the wall, a window with its frame, the lintel, the cornice, three steps of the dome
        ModelPartData side0 = root.addChild("limb0", ModelPartBuilder.create(), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        side0.addChild("limb0_rim", ModelPartBuilder.create().uv(90, 134).cuboid(-12.5F, -2.0F, -31.0F, 25.0F, 2.0F, 5.0F), ModelTransform.NONE);
        side0.addChild("limb0_skirt", ModelPartBuilder.create().uv(122, 126).cuboid(-11.5F, -6.0F, -29.0F, 23.0F, 4.0F, 4.0F), ModelTransform.NONE);
        side0.addChild("limb0_wall", ModelPartBuilder.create().uv(40, 97).cuboid(-11.0F, -15.0F, -27.0F, 22.0F, 9.0F, 3.0F), ModelTransform.NONE);
        side0.addChild("limb0_sill", ModelPartBuilder.create().uv(62, 126).cuboid(-12.0F, -17.0F, -29.0F, 24.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side0.addChild("limb0_corner", ModelPartBuilder.create().uv(58, 70).cuboid(-10.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 55).cuboid(-10.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side0.addChild("limb0_cornes", ModelPartBuilder.create().uv(58, 74).mirrored().cuboid(7.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 60).mirrored().cuboid(7.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side0.addChild("limb0_head", ModelPartBuilder.create().uv(82, 115).cuboid(-12.0F, -52.0F, -29.0F, 24.0F, 6.0F, 5.0F), ModelTransform.NONE);
        side0.addChild("limb0_cornice", ModelPartBuilder.create().uv(0, 125).cuboid(-12.5F, -54.0F, -30.0F, 25.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side0.addChild("limb0_dome", ModelPartBuilder.create().uv(196, 94).cuboid(-11.0F, -58.0F, -26.0F, 22.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side0.addChild("limb0_domed", ModelPartBuilder.create().uv(196, 106).cuboid(-8.0F, -62.0F, -20.0F, 16.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side0.addChild("limb0_crown", ModelPartBuilder.create().uv(174, 81).cuboid(-6.0F, -65.0F, -14.0F, 12.0F, 3.0F, 10.0F), ModelTransform.NONE);
        ModelPartData post0 = side0.addChild("limb0_post", ModelPartBuilder.create().uv(204, 0).cuboid(-2.0F, -48.0F, -31.0F, 4.0F, 33.0F, 4.0F).uv(0, 114).cuboid(-3.0F, -6.0F, -33.0F, 6.0F, 6.0F, 5.0F).uv(174, 94).cuboid(-3.0F, -54.0F, -33.0F, 6.0F, 8.0F, 5.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.3927F, 0.0F));
        post0.addChild("limb0_weight", ModelPartBuilder.create().uv(144, 52).cuboid(-3.0F, 0.0F, -32.0F, 6.0F, 5.0F, 4.0F), ModelTransform.NONE);
        side0.addChild("limb0_glass", ModelPartBuilder.create().uv(204, 37).cuboid(-10.0F, -46.0F, -25.5F, 20.0F, 29.0F, 0.0F, Flat.Z), ModelTransform.NONE);
        ModelPartData side1 = root.addChild("limb1", ModelPartBuilder.create(), ModelTransform.of(0.0F, 24.04F, 0.0F, 0.0F, 0.7854F, 0.0F));
        side1.addChild("limb1_rim", ModelPartBuilder.create().uv(90, 134).cuboid(-12.5F, -2.0F, -31.0F, 25.0F, 2.0F, 5.0F), ModelTransform.NONE);
        side1.addChild("limb1_skirt", ModelPartBuilder.create().uv(122, 126).cuboid(-11.5F, -6.0F, -29.0F, 23.0F, 4.0F, 4.0F), ModelTransform.NONE);
        side1.addChild("limb1_wall", ModelPartBuilder.create().uv(40, 97).cuboid(-11.0F, -15.0F, -27.0F, 22.0F, 9.0F, 3.0F), ModelTransform.NONE);
        side1.addChild("limb1_sill", ModelPartBuilder.create().uv(62, 126).cuboid(-12.0F, -17.0F, -29.0F, 24.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side1.addChild("limb1_corner", ModelPartBuilder.create().uv(58, 70).cuboid(-10.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 55).cuboid(-10.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side1.addChild("limb1_cornes", ModelPartBuilder.create().uv(58, 74).mirrored().cuboid(7.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 60).mirrored().cuboid(7.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side1.addChild("limb1_head", ModelPartBuilder.create().uv(82, 115).cuboid(-12.0F, -52.0F, -29.0F, 24.0F, 6.0F, 5.0F), ModelTransform.NONE);
        side1.addChild("limb1_cornice", ModelPartBuilder.create().uv(0, 125).cuboid(-12.5F, -54.0F, -30.0F, 25.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side1.addChild("limb1_dome", ModelPartBuilder.create().uv(196, 94).cuboid(-11.0F, -58.0F, -26.0F, 22.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side1.addChild("limb1_domed", ModelPartBuilder.create().uv(196, 106).cuboid(-8.0F, -62.0F, -20.0F, 16.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side1.addChild("limb1_crown", ModelPartBuilder.create().uv(174, 81).cuboid(-6.0F, -65.0F, -14.0F, 12.0F, 3.0F, 10.0F), ModelTransform.NONE);
        ModelPartData post1 = side1.addChild("limb1_post", ModelPartBuilder.create().uv(204, 0).cuboid(-2.0F, -48.0F, -31.0F, 4.0F, 33.0F, 4.0F).uv(0, 114).cuboid(-3.0F, -6.0F, -33.0F, 6.0F, 6.0F, 5.0F).uv(174, 94).cuboid(-3.0F, -54.0F, -33.0F, 6.0F, 8.0F, 5.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.3927F, 0.0F));
        post1.addChild("limb1_weight", ModelPartBuilder.create().uv(144, 52).cuboid(-3.0F, 0.0F, -32.0F, 6.0F, 5.0F, 4.0F), ModelTransform.NONE);
        side1.addChild("limb1_glass", ModelPartBuilder.create().uv(204, 37).cuboid(-10.0F, -46.0F, -25.5F, 20.0F, 29.0F, 0.0F, Flat.Z), ModelTransform.NONE);
        ModelPartData side2 = root.addChild("limb2", ModelPartBuilder.create(), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        side2.addChild("limb2_rim", ModelPartBuilder.create().uv(90, 134).cuboid(-12.5F, -2.0F, -31.0F, 25.0F, 2.0F, 5.0F), ModelTransform.NONE);
        side2.addChild("limb2_skirt", ModelPartBuilder.create().uv(122, 126).cuboid(-11.5F, -6.0F, -29.0F, 23.0F, 4.0F, 4.0F), ModelTransform.NONE);
        side2.addChild("limb2_wall", ModelPartBuilder.create().uv(40, 97).cuboid(-11.0F, -15.0F, -27.0F, 22.0F, 9.0F, 3.0F), ModelTransform.NONE);
        side2.addChild("limb2_sill", ModelPartBuilder.create().uv(62, 126).cuboid(-12.0F, -17.0F, -29.0F, 24.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side2.addChild("limb2_corner", ModelPartBuilder.create().uv(58, 70).cuboid(-10.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 55).cuboid(-10.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side2.addChild("limb2_cornes", ModelPartBuilder.create().uv(58, 74).mirrored().cuboid(7.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 60).mirrored().cuboid(7.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side2.addChild("limb2_head", ModelPartBuilder.create().uv(82, 115).cuboid(-12.0F, -52.0F, -29.0F, 24.0F, 6.0F, 5.0F), ModelTransform.NONE);
        side2.addChild("limb2_cornice", ModelPartBuilder.create().uv(0, 125).cuboid(-12.5F, -54.0F, -30.0F, 25.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side2.addChild("limb2_dome", ModelPartBuilder.create().uv(196, 94).cuboid(-11.0F, -58.0F, -26.0F, 22.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side2.addChild("limb2_domed", ModelPartBuilder.create().uv(196, 106).cuboid(-8.0F, -62.0F, -20.0F, 16.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side2.addChild("limb2_crown", ModelPartBuilder.create().uv(174, 81).cuboid(-6.0F, -65.0F, -14.0F, 12.0F, 3.0F, 10.0F), ModelTransform.NONE);
        ModelPartData post2 = side2.addChild("limb2_post", ModelPartBuilder.create().uv(204, 0).cuboid(-2.0F, -48.0F, -31.0F, 4.0F, 33.0F, 4.0F).uv(0, 114).cuboid(-3.0F, -6.0F, -33.0F, 6.0F, 6.0F, 5.0F).uv(174, 94).cuboid(-3.0F, -54.0F, -33.0F, 6.0F, 8.0F, 5.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.3927F, 0.0F));
        post2.addChild("limb2_weight", ModelPartBuilder.create().uv(144, 52).cuboid(-3.0F, 0.0F, -32.0F, 6.0F, 5.0F, 4.0F), ModelTransform.NONE);
        side2.addChild("limb2_glass", ModelPartBuilder.create().uv(204, 37).cuboid(-10.0F, -46.0F, -25.5F, 20.0F, 29.0F, 0.0F, Flat.Z), ModelTransform.NONE);
        ModelPartData side3 = root.addChild("limb3", ModelPartBuilder.create(), ModelTransform.of(0.0F, 24.04F, 0.0F, 0.0F, 2.3562F, 0.0F));
        side3.addChild("limb3_rim", ModelPartBuilder.create().uv(90, 134).cuboid(-12.5F, -2.0F, -31.0F, 25.0F, 2.0F, 5.0F), ModelTransform.NONE);
        side3.addChild("limb3_skirt", ModelPartBuilder.create().uv(122, 126).cuboid(-11.5F, -6.0F, -29.0F, 23.0F, 4.0F, 4.0F), ModelTransform.NONE);
        side3.addChild("limb3_wall", ModelPartBuilder.create().uv(40, 97).cuboid(-11.0F, -15.0F, -27.0F, 22.0F, 9.0F, 3.0F), ModelTransform.NONE);
        side3.addChild("limb3_sill", ModelPartBuilder.create().uv(62, 126).cuboid(-12.0F, -17.0F, -29.0F, 24.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side3.addChild("limb3_corner", ModelPartBuilder.create().uv(58, 70).cuboid(-10.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 55).cuboid(-10.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side3.addChild("limb3_cornes", ModelPartBuilder.create().uv(58, 74).mirrored().cuboid(7.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 60).mirrored().cuboid(7.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side3.addChild("limb3_head", ModelPartBuilder.create().uv(82, 115).cuboid(-12.0F, -52.0F, -29.0F, 24.0F, 6.0F, 5.0F), ModelTransform.NONE);
        side3.addChild("limb3_cornice", ModelPartBuilder.create().uv(0, 125).cuboid(-12.5F, -54.0F, -30.0F, 25.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side3.addChild("limb3_dome", ModelPartBuilder.create().uv(196, 94).cuboid(-11.0F, -58.0F, -26.0F, 22.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side3.addChild("limb3_domed", ModelPartBuilder.create().uv(196, 106).cuboid(-8.0F, -62.0F, -20.0F, 16.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side3.addChild("limb3_crown", ModelPartBuilder.create().uv(174, 81).cuboid(-6.0F, -65.0F, -14.0F, 12.0F, 3.0F, 10.0F), ModelTransform.NONE);
        ModelPartData post3 = side3.addChild("limb3_post", ModelPartBuilder.create().uv(204, 0).cuboid(-2.0F, -48.0F, -31.0F, 4.0F, 33.0F, 4.0F).uv(0, 114).cuboid(-3.0F, -6.0F, -33.0F, 6.0F, 6.0F, 5.0F).uv(174, 94).cuboid(-3.0F, -54.0F, -33.0F, 6.0F, 8.0F, 5.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.3927F, 0.0F));
        post3.addChild("limb3_weight", ModelPartBuilder.create().uv(144, 52).cuboid(-3.0F, 0.0F, -32.0F, 6.0F, 5.0F, 4.0F), ModelTransform.NONE);
        side3.addChild("limb3_glass", ModelPartBuilder.create().uv(204, 37).cuboid(-10.0F, -46.0F, -25.5F, 20.0F, 29.0F, 0.0F, Flat.Z), ModelTransform.NONE);
        ModelPartData side4 = root.addChild("limb4", ModelPartBuilder.create(), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
        side4.addChild("limb4_rim", ModelPartBuilder.create().uv(90, 134).cuboid(-12.5F, -2.0F, -31.0F, 25.0F, 2.0F, 5.0F), ModelTransform.NONE);
        side4.addChild("limb4_skirt", ModelPartBuilder.create().uv(122, 126).cuboid(-11.5F, -6.0F, -29.0F, 23.0F, 4.0F, 4.0F), ModelTransform.NONE);
        side4.addChild("limb4_wall", ModelPartBuilder.create().uv(40, 97).cuboid(-11.0F, -15.0F, -27.0F, 22.0F, 9.0F, 3.0F), ModelTransform.NONE);
        side4.addChild("limb4_sill", ModelPartBuilder.create().uv(62, 126).cuboid(-12.0F, -17.0F, -29.0F, 24.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side4.addChild("limb4_corner", ModelPartBuilder.create().uv(58, 70).cuboid(-10.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 55).cuboid(-10.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side4.addChild("limb4_cornes", ModelPartBuilder.create().uv(58, 74).mirrored().cuboid(7.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 60).mirrored().cuboid(7.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side4.addChild("limb4_head", ModelPartBuilder.create().uv(82, 115).cuboid(-12.0F, -52.0F, -29.0F, 24.0F, 6.0F, 5.0F), ModelTransform.NONE);
        side4.addChild("limb4_cornice", ModelPartBuilder.create().uv(0, 125).cuboid(-12.5F, -54.0F, -30.0F, 25.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side4.addChild("limb4_dome", ModelPartBuilder.create().uv(196, 94).cuboid(-11.0F, -58.0F, -26.0F, 22.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side4.addChild("limb4_domed", ModelPartBuilder.create().uv(196, 106).cuboid(-8.0F, -62.0F, -20.0F, 16.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side4.addChild("limb4_crown", ModelPartBuilder.create().uv(174, 81).cuboid(-6.0F, -65.0F, -14.0F, 12.0F, 3.0F, 10.0F), ModelTransform.NONE);
        ModelPartData post4 = side4.addChild("limb4_post", ModelPartBuilder.create().uv(204, 0).cuboid(-2.0F, -48.0F, -31.0F, 4.0F, 33.0F, 4.0F).uv(0, 114).cuboid(-3.0F, -6.0F, -33.0F, 6.0F, 6.0F, 5.0F).uv(174, 94).cuboid(-3.0F, -54.0F, -33.0F, 6.0F, 8.0F, 5.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.3927F, 0.0F));
        post4.addChild("limb4_weight", ModelPartBuilder.create().uv(144, 52).cuboid(-3.0F, 0.0F, -32.0F, 6.0F, 5.0F, 4.0F), ModelTransform.NONE);
        side4.addChild("limb4_glass", ModelPartBuilder.create().uv(204, 37).cuboid(-10.0F, -46.0F, -25.5F, 20.0F, 29.0F, 0.0F, Flat.Z), ModelTransform.NONE);
        ModelPartData side5 = root.addChild("limb5", ModelPartBuilder.create(), ModelTransform.of(0.0F, 24.04F, 0.0F, 0.0F, 3.927F, 0.0F));
        side5.addChild("limb5_rim", ModelPartBuilder.create().uv(90, 134).cuboid(-12.5F, -2.0F, -31.0F, 25.0F, 2.0F, 5.0F), ModelTransform.NONE);
        side5.addChild("limb5_skirt", ModelPartBuilder.create().uv(122, 126).cuboid(-11.5F, -6.0F, -29.0F, 23.0F, 4.0F, 4.0F), ModelTransform.NONE);
        side5.addChild("limb5_wall", ModelPartBuilder.create().uv(40, 97).cuboid(-11.0F, -15.0F, -27.0F, 22.0F, 9.0F, 3.0F), ModelTransform.NONE);
        side5.addChild("limb5_sill", ModelPartBuilder.create().uv(62, 126).cuboid(-12.0F, -17.0F, -29.0F, 24.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side5.addChild("limb5_corner", ModelPartBuilder.create().uv(58, 70).cuboid(-10.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 55).cuboid(-10.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side5.addChild("limb5_cornes", ModelPartBuilder.create().uv(58, 74).mirrored().cuboid(7.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 60).mirrored().cuboid(7.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side5.addChild("limb5_head", ModelPartBuilder.create().uv(82, 115).cuboid(-12.0F, -52.0F, -29.0F, 24.0F, 6.0F, 5.0F), ModelTransform.NONE);
        side5.addChild("limb5_cornice", ModelPartBuilder.create().uv(0, 125).cuboid(-12.5F, -54.0F, -30.0F, 25.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side5.addChild("limb5_dome", ModelPartBuilder.create().uv(196, 94).cuboid(-11.0F, -58.0F, -26.0F, 22.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side5.addChild("limb5_domed", ModelPartBuilder.create().uv(196, 106).cuboid(-8.0F, -62.0F, -20.0F, 16.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side5.addChild("limb5_crown", ModelPartBuilder.create().uv(174, 81).cuboid(-6.0F, -65.0F, -14.0F, 12.0F, 3.0F, 10.0F), ModelTransform.NONE);
        ModelPartData post5 = side5.addChild("limb5_post", ModelPartBuilder.create().uv(204, 0).cuboid(-2.0F, -48.0F, -31.0F, 4.0F, 33.0F, 4.0F).uv(0, 114).cuboid(-3.0F, -6.0F, -33.0F, 6.0F, 6.0F, 5.0F).uv(174, 94).cuboid(-3.0F, -54.0F, -33.0F, 6.0F, 8.0F, 5.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.3927F, 0.0F));
        post5.addChild("limb5_weight", ModelPartBuilder.create().uv(144, 52).cuboid(-3.0F, 0.0F, -32.0F, 6.0F, 5.0F, 4.0F), ModelTransform.NONE);
        side5.addChild("limb5_glass", ModelPartBuilder.create().uv(204, 37).cuboid(-10.0F, -46.0F, -25.5F, 20.0F, 29.0F, 0.0F, Flat.Z), ModelTransform.NONE);
        ModelPartData side6 = root.addChild("limb6", ModelPartBuilder.create(), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 4.7124F, 0.0F));
        side6.addChild("limb6_rim", ModelPartBuilder.create().uv(90, 134).cuboid(-12.5F, -2.0F, -31.0F, 25.0F, 2.0F, 5.0F), ModelTransform.NONE);
        side6.addChild("limb6_skirt", ModelPartBuilder.create().uv(122, 126).cuboid(-11.5F, -6.0F, -29.0F, 23.0F, 4.0F, 4.0F), ModelTransform.NONE);
        side6.addChild("limb6_wall", ModelPartBuilder.create().uv(40, 97).cuboid(-11.0F, -15.0F, -27.0F, 22.0F, 9.0F, 3.0F), ModelTransform.NONE);
        side6.addChild("limb6_sill", ModelPartBuilder.create().uv(62, 126).cuboid(-12.0F, -17.0F, -29.0F, 24.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side6.addChild("limb6_corner", ModelPartBuilder.create().uv(58, 70).cuboid(-10.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 55).cuboid(-10.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side6.addChild("limb6_cornes", ModelPartBuilder.create().uv(58, 74).mirrored().cuboid(7.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 60).mirrored().cuboid(7.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side6.addChild("limb6_head", ModelPartBuilder.create().uv(82, 115).cuboid(-12.0F, -52.0F, -29.0F, 24.0F, 6.0F, 5.0F), ModelTransform.NONE);
        side6.addChild("limb6_cornice", ModelPartBuilder.create().uv(0, 125).cuboid(-12.5F, -54.0F, -30.0F, 25.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side6.addChild("limb6_dome", ModelPartBuilder.create().uv(196, 94).cuboid(-11.0F, -58.0F, -26.0F, 22.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side6.addChild("limb6_domed", ModelPartBuilder.create().uv(196, 106).cuboid(-8.0F, -62.0F, -20.0F, 16.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side6.addChild("limb6_crown", ModelPartBuilder.create().uv(174, 81).cuboid(-6.0F, -65.0F, -14.0F, 12.0F, 3.0F, 10.0F), ModelTransform.NONE);
        ModelPartData post6 = side6.addChild("limb6_post", ModelPartBuilder.create().uv(204, 0).cuboid(-2.0F, -48.0F, -31.0F, 4.0F, 33.0F, 4.0F).uv(0, 114).cuboid(-3.0F, -6.0F, -33.0F, 6.0F, 6.0F, 5.0F).uv(174, 94).cuboid(-3.0F, -54.0F, -33.0F, 6.0F, 8.0F, 5.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.3927F, 0.0F));
        post6.addChild("limb6_weight", ModelPartBuilder.create().uv(144, 52).cuboid(-3.0F, 0.0F, -32.0F, 6.0F, 5.0F, 4.0F), ModelTransform.NONE);
        side6.addChild("limb6_glass", ModelPartBuilder.create().uv(204, 37).cuboid(-10.0F, -46.0F, -25.5F, 20.0F, 29.0F, 0.0F, Flat.Z), ModelTransform.NONE);
        ModelPartData side7 = root.addChild("limb7", ModelPartBuilder.create(), ModelTransform.of(0.0F, 24.04F, 0.0F, 0.0F, 5.4978F, 0.0F));
        side7.addChild("limb7_rim", ModelPartBuilder.create().uv(90, 134).cuboid(-12.5F, -2.0F, -31.0F, 25.0F, 2.0F, 5.0F), ModelTransform.NONE);
        side7.addChild("limb7_skirt", ModelPartBuilder.create().uv(122, 126).cuboid(-11.5F, -6.0F, -29.0F, 23.0F, 4.0F, 4.0F), ModelTransform.NONE);
        side7.addChild("limb7_wall", ModelPartBuilder.create().uv(40, 97).cuboid(-11.0F, -15.0F, -27.0F, 22.0F, 9.0F, 3.0F), ModelTransform.NONE);
        side7.addChild("limb7_sill", ModelPartBuilder.create().uv(62, 126).cuboid(-12.0F, -17.0F, -29.0F, 24.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side7.addChild("limb7_corner", ModelPartBuilder.create().uv(58, 70).cuboid(-10.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 55).cuboid(-10.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side7.addChild("limb7_cornes", ModelPartBuilder.create().uv(58, 74).mirrored().cuboid(7.0F, -19.0F, -27.0F, 3.0F, 2.0F, 2.0F).uv(194, 60).mirrored().cuboid(7.0F, -46.0F, -27.0F, 3.0F, 3.0F, 2.0F), ModelTransform.NONE);
        side7.addChild("limb7_head", ModelPartBuilder.create().uv(82, 115).cuboid(-12.0F, -52.0F, -29.0F, 24.0F, 6.0F, 5.0F), ModelTransform.NONE);
        side7.addChild("limb7_cornice", ModelPartBuilder.create().uv(0, 125).cuboid(-12.5F, -54.0F, -30.0F, 25.0F, 2.0F, 6.0F), ModelTransform.NONE);
        side7.addChild("limb7_dome", ModelPartBuilder.create().uv(196, 94).cuboid(-11.0F, -58.0F, -26.0F, 22.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side7.addChild("limb7_domed", ModelPartBuilder.create().uv(196, 106).cuboid(-8.0F, -62.0F, -20.0F, 16.0F, 4.0F, 8.0F), ModelTransform.NONE);
        side7.addChild("limb7_crown", ModelPartBuilder.create().uv(174, 81).cuboid(-6.0F, -65.0F, -14.0F, 12.0F, 3.0F, 10.0F), ModelTransform.NONE);
        ModelPartData post7 = side7.addChild("limb7_post", ModelPartBuilder.create().uv(204, 0).cuboid(-2.0F, -48.0F, -31.0F, 4.0F, 33.0F, 4.0F).uv(0, 114).cuboid(-3.0F, -6.0F, -33.0F, 6.0F, 6.0F, 5.0F).uv(174, 94).cuboid(-3.0F, -54.0F, -33.0F, 6.0F, 8.0F, 5.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.3927F, 0.0F));
        post7.addChild("limb7_weight", ModelPartBuilder.create().uv(144, 52).cuboid(-3.0F, 0.0F, -32.0F, 6.0F, 5.0F, 4.0F), ModelTransform.NONE);
        side7.addChild("limb7_glass", ModelPartBuilder.create().uv(204, 37).cuboid(-10.0F, -46.0F, -25.5F, 20.0F, 29.0F, 0.0F, Flat.Z), ModelTransform.NONE);
        // what a thicker hull adds: bands about the skirt and the lintel; and the second time ribs down every corner and over the dome
        side0.addChild("limb0_band", ModelPartBuilder.create().uv(150, 136).cuboid(-12.5F, -12.0F, -30.0F, 25.0F, 3.0F, 4.0F).uv(0, 141).cuboid(-12.5F, -51.0F, -31.0F, 25.0F, 3.0F, 4.0F), ModelTransform.NONE);
        side0.addChild("limb0_strap", ModelPartBuilder.create().uv(150, 90).cuboid(-2.0F, -59.0F, -28.0F, 4.0F, 5.0F, 8.0F).uv(0, 75).cuboid(-2.0F, -63.0F, -22.0F, 4.0F, 5.0F, 9.0F).uv(40, 109).cuboid(-1.5F, -66.0F, -15.0F, 3.0F, 4.0F, 8.0F), ModelTransform.NONE);
        post0.addChild("limb0_rib", ModelPartBuilder.create().uv(174, 0).cuboid(-2.0F, -47.0F, -35.0F, 4.0F, 42.0F, 3.0F), ModelTransform.NONE);
        post0.addChild("limb0_ribbed", ModelPartBuilder.create().uv(230, 66).cuboid(-2.0F, -59.0F, -31.0F, 4.0F, 6.0F, 9.0F).uv(32, 70).cuboid(-2.0F, -64.0F, -24.0F, 4.0F, 6.0F, 9.0F), ModelTransform.NONE);
        side1.addChild("limb1_band", ModelPartBuilder.create().uv(150, 136).cuboid(-12.5F, -12.0F, -30.0F, 25.0F, 3.0F, 4.0F).uv(0, 141).cuboid(-12.5F, -51.0F, -31.0F, 25.0F, 3.0F, 4.0F), ModelTransform.NONE);
        side1.addChild("limb1_strap", ModelPartBuilder.create().uv(150, 90).cuboid(-2.0F, -59.0F, -28.0F, 4.0F, 5.0F, 8.0F).uv(0, 75).cuboid(-2.0F, -63.0F, -22.0F, 4.0F, 5.0F, 9.0F).uv(40, 109).cuboid(-1.5F, -66.0F, -15.0F, 3.0F, 4.0F, 8.0F), ModelTransform.NONE);
        post1.addChild("limb1_rib", ModelPartBuilder.create().uv(174, 0).cuboid(-2.0F, -47.0F, -35.0F, 4.0F, 42.0F, 3.0F), ModelTransform.NONE);
        post1.addChild("limb1_ribbed", ModelPartBuilder.create().uv(230, 66).cuboid(-2.0F, -59.0F, -31.0F, 4.0F, 6.0F, 9.0F).uv(32, 70).cuboid(-2.0F, -64.0F, -24.0F, 4.0F, 6.0F, 9.0F), ModelTransform.NONE);
        side2.addChild("limb2_band", ModelPartBuilder.create().uv(150, 136).cuboid(-12.5F, -12.0F, -30.0F, 25.0F, 3.0F, 4.0F).uv(0, 141).cuboid(-12.5F, -51.0F, -31.0F, 25.0F, 3.0F, 4.0F), ModelTransform.NONE);
        side2.addChild("limb2_strap", ModelPartBuilder.create().uv(150, 90).cuboid(-2.0F, -59.0F, -28.0F, 4.0F, 5.0F, 8.0F).uv(0, 75).cuboid(-2.0F, -63.0F, -22.0F, 4.0F, 5.0F, 9.0F).uv(40, 109).cuboid(-1.5F, -66.0F, -15.0F, 3.0F, 4.0F, 8.0F), ModelTransform.NONE);
        post2.addChild("limb2_rib", ModelPartBuilder.create().uv(174, 0).cuboid(-2.0F, -47.0F, -35.0F, 4.0F, 42.0F, 3.0F), ModelTransform.NONE);
        post2.addChild("limb2_ribbed", ModelPartBuilder.create().uv(230, 66).cuboid(-2.0F, -59.0F, -31.0F, 4.0F, 6.0F, 9.0F).uv(32, 70).cuboid(-2.0F, -64.0F, -24.0F, 4.0F, 6.0F, 9.0F), ModelTransform.NONE);
        side3.addChild("limb3_band", ModelPartBuilder.create().uv(150, 136).cuboid(-12.5F, -12.0F, -30.0F, 25.0F, 3.0F, 4.0F).uv(0, 141).cuboid(-12.5F, -51.0F, -31.0F, 25.0F, 3.0F, 4.0F), ModelTransform.NONE);
        side3.addChild("limb3_strap", ModelPartBuilder.create().uv(150, 90).cuboid(-2.0F, -59.0F, -28.0F, 4.0F, 5.0F, 8.0F).uv(0, 75).cuboid(-2.0F, -63.0F, -22.0F, 4.0F, 5.0F, 9.0F).uv(40, 109).cuboid(-1.5F, -66.0F, -15.0F, 3.0F, 4.0F, 8.0F), ModelTransform.NONE);
        post3.addChild("limb3_rib", ModelPartBuilder.create().uv(174, 0).cuboid(-2.0F, -47.0F, -35.0F, 4.0F, 42.0F, 3.0F), ModelTransform.NONE);
        post3.addChild("limb3_ribbed", ModelPartBuilder.create().uv(230, 66).cuboid(-2.0F, -59.0F, -31.0F, 4.0F, 6.0F, 9.0F).uv(32, 70).cuboid(-2.0F, -64.0F, -24.0F, 4.0F, 6.0F, 9.0F), ModelTransform.NONE);
        side4.addChild("limb4_band", ModelPartBuilder.create().uv(150, 136).cuboid(-12.5F, -12.0F, -30.0F, 25.0F, 3.0F, 4.0F).uv(0, 141).cuboid(-12.5F, -51.0F, -31.0F, 25.0F, 3.0F, 4.0F), ModelTransform.NONE);
        side4.addChild("limb4_strap", ModelPartBuilder.create().uv(150, 90).cuboid(-2.0F, -59.0F, -28.0F, 4.0F, 5.0F, 8.0F).uv(0, 75).cuboid(-2.0F, -63.0F, -22.0F, 4.0F, 5.0F, 9.0F).uv(40, 109).cuboid(-1.5F, -66.0F, -15.0F, 3.0F, 4.0F, 8.0F), ModelTransform.NONE);
        post4.addChild("limb4_rib", ModelPartBuilder.create().uv(174, 0).cuboid(-2.0F, -47.0F, -35.0F, 4.0F, 42.0F, 3.0F), ModelTransform.NONE);
        post4.addChild("limb4_ribbed", ModelPartBuilder.create().uv(230, 66).cuboid(-2.0F, -59.0F, -31.0F, 4.0F, 6.0F, 9.0F).uv(32, 70).cuboid(-2.0F, -64.0F, -24.0F, 4.0F, 6.0F, 9.0F), ModelTransform.NONE);
        side5.addChild("limb5_band", ModelPartBuilder.create().uv(150, 136).cuboid(-12.5F, -12.0F, -30.0F, 25.0F, 3.0F, 4.0F).uv(0, 141).cuboid(-12.5F, -51.0F, -31.0F, 25.0F, 3.0F, 4.0F), ModelTransform.NONE);
        side5.addChild("limb5_strap", ModelPartBuilder.create().uv(150, 90).cuboid(-2.0F, -59.0F, -28.0F, 4.0F, 5.0F, 8.0F).uv(0, 75).cuboid(-2.0F, -63.0F, -22.0F, 4.0F, 5.0F, 9.0F).uv(40, 109).cuboid(-1.5F, -66.0F, -15.0F, 3.0F, 4.0F, 8.0F), ModelTransform.NONE);
        post5.addChild("limb5_rib", ModelPartBuilder.create().uv(174, 0).cuboid(-2.0F, -47.0F, -35.0F, 4.0F, 42.0F, 3.0F), ModelTransform.NONE);
        post5.addChild("limb5_ribbed", ModelPartBuilder.create().uv(230, 66).cuboid(-2.0F, -59.0F, -31.0F, 4.0F, 6.0F, 9.0F).uv(32, 70).cuboid(-2.0F, -64.0F, -24.0F, 4.0F, 6.0F, 9.0F), ModelTransform.NONE);
        side6.addChild("limb6_band", ModelPartBuilder.create().uv(150, 136).cuboid(-12.5F, -12.0F, -30.0F, 25.0F, 3.0F, 4.0F).uv(0, 141).cuboid(-12.5F, -51.0F, -31.0F, 25.0F, 3.0F, 4.0F), ModelTransform.NONE);
        side6.addChild("limb6_strap", ModelPartBuilder.create().uv(150, 90).cuboid(-2.0F, -59.0F, -28.0F, 4.0F, 5.0F, 8.0F).uv(0, 75).cuboid(-2.0F, -63.0F, -22.0F, 4.0F, 5.0F, 9.0F).uv(40, 109).cuboid(-1.5F, -66.0F, -15.0F, 3.0F, 4.0F, 8.0F), ModelTransform.NONE);
        post6.addChild("limb6_rib", ModelPartBuilder.create().uv(174, 0).cuboid(-2.0F, -47.0F, -35.0F, 4.0F, 42.0F, 3.0F), ModelTransform.NONE);
        post6.addChild("limb6_ribbed", ModelPartBuilder.create().uv(230, 66).cuboid(-2.0F, -59.0F, -31.0F, 4.0F, 6.0F, 9.0F).uv(32, 70).cuboid(-2.0F, -64.0F, -24.0F, 4.0F, 6.0F, 9.0F), ModelTransform.NONE);
        side7.addChild("limb7_band", ModelPartBuilder.create().uv(150, 136).cuboid(-12.5F, -12.0F, -30.0F, 25.0F, 3.0F, 4.0F).uv(0, 141).cuboid(-12.5F, -51.0F, -31.0F, 25.0F, 3.0F, 4.0F), ModelTransform.NONE);
        side7.addChild("limb7_strap", ModelPartBuilder.create().uv(150, 90).cuboid(-2.0F, -59.0F, -28.0F, 4.0F, 5.0F, 8.0F).uv(0, 75).cuboid(-2.0F, -63.0F, -22.0F, 4.0F, 5.0F, 9.0F).uv(40, 109).cuboid(-1.5F, -66.0F, -15.0F, 3.0F, 4.0F, 8.0F), ModelTransform.NONE);
        post7.addChild("limb7_rib", ModelPartBuilder.create().uv(174, 0).cuboid(-2.0F, -47.0F, -35.0F, 4.0F, 42.0F, 3.0F), ModelTransform.NONE);
        post7.addChild("limb7_ribbed", ModelPartBuilder.create().uv(230, 66).cuboid(-2.0F, -59.0F, -31.0F, 4.0F, 6.0F, 9.0F).uv(32, 70).cuboid(-2.0F, -64.0F, -24.0F, 4.0F, 6.0F, 9.0F), ModelTransform.NONE);
        // and the third time bars before every window, and shoes of lead under the corners
        side0.addChild("limb0_guard", ModelPartBuilder.create().uv(188, 0).cuboid(-5.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(196, 0).cuboid(3.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(136, 143).cuboid(-11.5F, -32.0F, -31.0F, 23.0F, 2.0F, 2.0F), ModelTransform.NONE);
        post0.addChild("limb0_shoe", ModelPartBuilder.create().uv(98, 84).cuboid(-4.0F, -2.0F, -36.5F, 8.0F, 8.0F, 5.0F), ModelTransform.NONE);
        side1.addChild("limb1_guard", ModelPartBuilder.create().uv(188, 0).cuboid(-5.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(196, 0).cuboid(3.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(136, 143).cuboid(-11.5F, -32.0F, -31.0F, 23.0F, 2.0F, 2.0F), ModelTransform.NONE);
        post1.addChild("limb1_shoe", ModelPartBuilder.create().uv(98, 84).cuboid(-4.0F, -2.0F, -36.5F, 8.0F, 8.0F, 5.0F), ModelTransform.NONE);
        side2.addChild("limb2_guard", ModelPartBuilder.create().uv(188, 0).cuboid(-5.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(196, 0).cuboid(3.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(136, 143).cuboid(-11.5F, -32.0F, -31.0F, 23.0F, 2.0F, 2.0F), ModelTransform.NONE);
        post2.addChild("limb2_shoe", ModelPartBuilder.create().uv(98, 84).cuboid(-4.0F, -2.0F, -36.5F, 8.0F, 8.0F, 5.0F), ModelTransform.NONE);
        side3.addChild("limb3_guard", ModelPartBuilder.create().uv(188, 0).cuboid(-5.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(196, 0).cuboid(3.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(136, 143).cuboid(-11.5F, -32.0F, -31.0F, 23.0F, 2.0F, 2.0F), ModelTransform.NONE);
        post3.addChild("limb3_shoe", ModelPartBuilder.create().uv(98, 84).cuboid(-4.0F, -2.0F, -36.5F, 8.0F, 8.0F, 5.0F), ModelTransform.NONE);
        side4.addChild("limb4_guard", ModelPartBuilder.create().uv(188, 0).cuboid(-5.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(196, 0).cuboid(3.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(136, 143).cuboid(-11.5F, -32.0F, -31.0F, 23.0F, 2.0F, 2.0F), ModelTransform.NONE);
        post4.addChild("limb4_shoe", ModelPartBuilder.create().uv(98, 84).cuboid(-4.0F, -2.0F, -36.5F, 8.0F, 8.0F, 5.0F), ModelTransform.NONE);
        side5.addChild("limb5_guard", ModelPartBuilder.create().uv(188, 0).cuboid(-5.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(196, 0).cuboid(3.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(136, 143).cuboid(-11.5F, -32.0F, -31.0F, 23.0F, 2.0F, 2.0F), ModelTransform.NONE);
        post5.addChild("limb5_shoe", ModelPartBuilder.create().uv(98, 84).cuboid(-4.0F, -2.0F, -36.5F, 8.0F, 8.0F, 5.0F), ModelTransform.NONE);
        side6.addChild("limb6_guard", ModelPartBuilder.create().uv(188, 0).cuboid(-5.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(196, 0).cuboid(3.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(136, 143).cuboid(-11.5F, -32.0F, -31.0F, 23.0F, 2.0F, 2.0F), ModelTransform.NONE);
        post6.addChild("limb6_shoe", ModelPartBuilder.create().uv(98, 84).cuboid(-4.0F, -2.0F, -36.5F, 8.0F, 8.0F, 5.0F), ModelTransform.NONE);
        side7.addChild("limb7_guard", ModelPartBuilder.create().uv(188, 0).cuboid(-5.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(196, 0).cuboid(3.0F, -49.0F, -30.6F, 2.0F, 36.0F, 2.0F).uv(136, 143).cuboid(-11.5F, -32.0F, -31.0F, 23.0F, 2.0F, 2.0F), ModelTransform.NONE);
        post7.addChild("limb7_shoe", ModelPartBuilder.create().uv(98, 84).cuboid(-4.0F, -2.0F, -36.5F, 8.0F, 8.0F, 5.0F), ModelTransform.NONE);
        // the floor, four crossed lengths of grating; the pipe the chain runs through
        root.addChild("limb0_floor", ModelPartBuilder.create().uv(32, 0).cuboid(-10.5F, -1.0F, -25.0F, 21.0F, 2.0F, 50.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.addChild("limb1_floor", ModelPartBuilder.create().uv(32, 0).cuboid(-10.5F, -1.0F, -25.0F, 21.0F, 2.0F, 50.0F), ModelTransform.of(0.0F, 23.97F, 0.0F, 0.0F, 0.7854F, 0.0F));
        root.addChild("limb2_floor", ModelPartBuilder.create().uv(32, 0).cuboid(-10.5F, -1.0F, -25.0F, 21.0F, 2.0F, 50.0F), ModelTransform.of(0.0F, 23.94F, 0.0F, 0.0F, 1.5708F, 0.0F));
        root.addChild("limb3_floor", ModelPartBuilder.create().uv(32, 0).cuboid(-10.5F, -1.0F, -25.0F, 21.0F, 2.0F, 50.0F), ModelTransform.of(0.0F, 23.91F, 0.0F, 0.0F, 2.3562F, 0.0F));
        root.addChild("limb0_pipe", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -68.0F, -4.0F, 8.0F, 67.0F, 8.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.addChild("limb0_collar", ModelPartBuilder.create().uv(144, 61).cuboid(-6.0F, -4.0F, -6.0F, 12.0F, 3.0F, 12.0F).uv(58, 84).cuboid(-5.0F, -46.0F, -5.0F, 10.0F, 3.0F, 10.0F).uv(68, 52).cuboid(-7.0F, -68.0F, -7.0F, 14.0F, 3.0F, 14.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.addChild("limb1_pipe", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -68.0F, -4.0F, 8.0F, 67.0F, 8.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        root.addChild("limb1_collar", ModelPartBuilder.create().uv(144, 61).cuboid(-6.0F, -4.0F, -6.0F, 12.0F, 3.0F, 12.0F).uv(58, 84).cuboid(-5.0F, -46.0F, -5.0F, 10.0F, 3.0F, 10.0F).uv(68, 52).cuboid(-7.0F, -68.0F, -7.0F, 14.0F, 3.0F, 14.0F), ModelTransform.of(0.0F, 24.03F, 0.0F, 0.0F, 0.7854F, 0.0F));
        // over the dome: the gland, two cheeks and two wheels the chain goes between
        root.addChild("gland", ModelPartBuilder.create().uv(134, 76).cuboid(-5.0F, -72.0F, -5.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("cheek", ModelPartBuilder.create().uv(174, 45).cuboid(-5.0F, -80.0F, -4.0F, 2.0F, 8.0F, 8.0F).uv(124, 52).cuboid(3.0F, -80.0F, -4.0F, 2.0F, 8.0F, 8.0F), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("limb0_wheel", ModelPartBuilder.create().uv(140, 103).cuboid(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), ModelTransform.pivot(0.0F, -52.0F, -7.0F));
        root.addChild("limb1_wheel", ModelPartBuilder.create().uv(140, 103).cuboid(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), ModelTransform.pivot(0.0F, -52.0F, 7.0F));
        root.addChild("axle", ModelPartBuilder.create().uv(102, 97).cuboid(-4.0F, -77.0F, -8.0F, 8.0F, 2.0F, 2.0F).uv(38, 121).cuboid(-4.0F, -77.0F, 6.0F, 8.0F, 2.0F, 2.0F), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        // four seats with their cushions, a lamp ring about the pipe
        root.addChild("limb0_seat", ModelPartBuilder.create().uv(90, 103).cuboid(-8.0F, -13.0F, -20.0F, 16.0F, 3.0F, 9.0F).uv(68, 69).cuboid(-6.0F, -10.0F, -18.0F, 12.0F, 9.0F, 6.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.addChild("limb0_cushion", ModelPartBuilder.create().uv(208, 118).cuboid(-7.0F, -14.0F, -19.0F, 14.0F, 1.0F, 8.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.addChild("limb0_bulb", ModelPartBuilder.create().uv(244, 59).cuboid(-1.5F, -43.0F, -7.5F, 3.0F, 4.0F, 3.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 0.3927F, 0.0F));
        root.addChild("limb2_seat", ModelPartBuilder.create().uv(90, 103).cuboid(-8.0F, -13.0F, -20.0F, 16.0F, 3.0F, 9.0F).uv(68, 69).cuboid(-6.0F, -10.0F, -18.0F, 12.0F, 9.0F, 6.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        root.addChild("limb2_cushion", ModelPartBuilder.create().uv(208, 118).cuboid(-7.0F, -14.0F, -19.0F, 14.0F, 1.0F, 8.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        root.addChild("limb2_bulb", ModelPartBuilder.create().uv(244, 59).cuboid(-1.5F, -43.0F, -7.5F, 3.0F, 4.0F, 3.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 1.9635F, 0.0F));
        root.addChild("limb4_seat", ModelPartBuilder.create().uv(90, 103).cuboid(-8.0F, -13.0F, -20.0F, 16.0F, 3.0F, 9.0F).uv(68, 69).cuboid(-6.0F, -10.0F, -18.0F, 12.0F, 9.0F, 6.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
        root.addChild("limb4_cushion", ModelPartBuilder.create().uv(208, 118).cuboid(-7.0F, -14.0F, -19.0F, 14.0F, 1.0F, 8.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
        root.addChild("limb4_bulb", ModelPartBuilder.create().uv(244, 59).cuboid(-1.5F, -43.0F, -7.5F, 3.0F, 4.0F, 3.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 3.5343F, 0.0F));
        root.addChild("limb6_seat", ModelPartBuilder.create().uv(90, 103).cuboid(-8.0F, -13.0F, -20.0F, 16.0F, 3.0F, 9.0F).uv(68, 69).cuboid(-6.0F, -10.0F, -18.0F, 12.0F, 9.0F, 6.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 4.7124F, 0.0F));
        root.addChild("limb6_cushion", ModelPartBuilder.create().uv(208, 118).cuboid(-7.0F, -14.0F, -19.0F, 14.0F, 1.0F, 8.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 4.7124F, 0.0F));
        root.addChild("limb6_bulb", ModelPartBuilder.create().uv(244, 59).cuboid(-1.5F, -43.0F, -7.5F, 3.0F, 4.0F, 3.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 5.1051F, 0.0F));
        // on the wall between the seats: dials; before the first seat the board with its two levers and a wheel
        root.addChild("limb1_dial", ModelPartBuilder.create().uv(164, 107).cuboid(-5.0F, -15.0F, -24.5F, 10.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        root.addChild("limb7_dial", ModelPartBuilder.create().uv(164, 107).cuboid(-5.0F, -15.0F, -24.5F, 10.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 5.4978F, 0.0F));
        root.addChild("limb3_locker", ModelPartBuilder.create().uv(192, 66).cuboid(-7.0F, -11.0F, -24.0F, 14.0F, 10.0F, 5.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 2.3562F, 0.0F));
        root.addChild("limb5_locker", ModelPartBuilder.create().uv(192, 66).cuboid(-7.0F, -11.0F, -24.0F, 14.0F, 10.0F, 5.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 3.927F, 0.0F));
        root.addChild("board", ModelPartBuilder.create().uv(0, 89).cuboid(-8.0F, -17.0F, -24.5F, 16.0F, 9.0F, 4.0F).uv(208, 127).cuboid(-8.0F, -18.0F, -25.0F, 16.0F, 2.0F, 6.0F), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("left_lever", ModelPartBuilder.create().uv(252, 15).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F).uv(174, 76).cuboid(-1.0F, -7.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.pivot(-6.0F, 6.5F, -22.0F));
        root.addChild("right_lever", ModelPartBuilder.create().uv(252, 15).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F).uv(174, 76).cuboid(-1.0F, -7.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.pivot(6.0F, 6.5F, -22.0F));
        root.addChild("valve", ModelPartBuilder.create().uv(162, 119).cuboid(-3.0F, -1.0F, -3.0F, 6.0F, 1.0F, 6.0F).uv(252, 21).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.pivot(0.0F, 4.5F, -22.0F));
        // the lantern over the front window: a bracket, a fork, the lamp in it
        root.addChild("bracket", ModelPartBuilder.create().uv(218, 81).cuboid(-2.0F, -57.0F, -35.0F, 4.0F, 3.0F, 10.0F), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        ModelPartData fork = root.addChild("fork", ModelPartBuilder.create().uv(244, 48).cuboid(-7.0F, -9.0F, -1.0F, 1.0F, 9.0F, 2.0F).uv(250, 48).cuboid(6.0F, -9.0F, -1.0F, 1.0F, 9.0F, 2.0F).uv(224, 135).cuboid(-7.0F, -1.0F, -1.0F, 14.0F, 1.0F, 2.0F), ModelTransform.pivot(0.0F, -33.0F, -33.0F));
        ModelPartData lamp = fork.addChild("lamp", ModelPartBuilder.create().uv(32, 52).cuboid(-5.0F, -5.0F, -4.0F, 10.0F, 10.0F, 8.0F).uv(104, 69).cuboid(-6.0F, -6.0F, -7.0F, 12.0F, 12.0F, 3.0F).uv(40, 85).cuboid(-3.0F, -3.0F, 4.0F, 6.0F, 6.0F, 3.0F), ModelTransform.pivot(0.0F, -8.0F, 0.0F));
        lamp.addChild("lens", ModelPartBuilder.create().uv(140, 115).cuboid(-5.0F, -5.0F, -7.3F, 10.0F, 10.0F, 1.0F), ModelTransform.NONE);
        // the screw behind, in a ring
        root.addChild("stern", ModelPartBuilder.create().uv(124, 90).cuboid(-3.0F, -14.0F, 27.0F, 6.0F, 6.0F, 7.0F).uv(244, 36).cuboid(-1.0F, -9.0F, 29.0F, 2.0F, 8.0F, 4.0F), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        ModelPartData hub = root.addChild("hub", ModelPartBuilder.create().uv(188, 118).cuboid(-2.0F, -2.0F, -1.0F, 4.0F, 4.0F, 6.0F).uv(182, 76).cuboid(-1.0F, -1.0F, 5.0F, 2.0F, 2.0F, 2.0F), ModelTransform.pivot(0.0F, 13.0F, 35.0F));
        hub.addChild("limb0_blade", ModelPartBuilder.create().uv(194, 38).cuboid(-2.0F, -11.0F, -0.5F, 4.0F, 10.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 2.0F, 0.0F, 0.0F, 0.0F));
        hub.addChild("limb1_blade", ModelPartBuilder.create().uv(194, 38).cuboid(-2.0F, -11.0F, -0.5F, 4.0F, 10.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 2.0F, 0.0F, 0.0F, 1.5708F));
        hub.addChild("limb2_blade", ModelPartBuilder.create().uv(194, 38).cuboid(-2.0F, -11.0F, -0.5F, 4.0F, 10.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 2.0F, 0.0F, 0.0F, 3.1416F));
        hub.addChild("limb3_blade", ModelPartBuilder.create().uv(194, 38).cuboid(-2.0F, -11.0F, -0.5F, 4.0F, 10.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 2.0F, 0.0F, 0.0F, 4.7124F));
        root.addChild("limb0_ring", ModelPartBuilder.create().uv(0, 133).cuboid(-5.5F, -14.0F, -3.0F, 11.0F, 1.0F, 7.0F), ModelTransform.of(0.0F, 13.0F, 37.0F, 0.0F, 0.0F, 0.0F));
        root.addChild("limb1_ring", ModelPartBuilder.create().uv(0, 133).cuboid(-5.5F, -14.0F, -3.0F, 11.0F, 1.0F, 7.0F), ModelTransform.of(0.0F, 13.0F, 37.0F, 0.0F, 0.0F, 0.7854F));
        root.addChild("limb2_ring", ModelPartBuilder.create().uv(0, 133).cuboid(-5.5F, -14.0F, -3.0F, 11.0F, 1.0F, 7.0F), ModelTransform.of(0.0F, 13.0F, 37.0F, 0.0F, 0.0F, 1.5708F));
        root.addChild("limb3_ring", ModelPartBuilder.create().uv(0, 133).cuboid(-5.5F, -14.0F, -3.0F, 11.0F, 1.0F, 7.0F), ModelTransform.of(0.0F, 13.0F, 37.0F, 0.0F, 0.0F, 2.3562F));
        root.addChild("limb4_ring", ModelPartBuilder.create().uv(0, 133).cuboid(-5.5F, -14.0F, -3.0F, 11.0F, 1.0F, 7.0F), ModelTransform.of(0.0F, 13.0F, 37.0F, 0.0F, 0.0F, 3.1416F));
        root.addChild("limb5_ring", ModelPartBuilder.create().uv(0, 133).cuboid(-5.5F, -14.0F, -3.0F, 11.0F, 1.0F, 7.0F), ModelTransform.of(0.0F, 13.0F, 37.0F, 0.0F, 0.0F, 3.927F));
        root.addChild("limb6_ring", ModelPartBuilder.create().uv(0, 133).cuboid(-5.5F, -14.0F, -3.0F, 11.0F, 1.0F, 7.0F), ModelTransform.of(0.0F, 13.0F, 37.0F, 0.0F, 0.0F, 4.7124F));
        root.addChild("limb7_ring", ModelPartBuilder.create().uv(0, 133).cuboid(-5.5F, -14.0F, -3.0F, 11.0F, 1.0F, 7.0F), ModelTransform.of(0.0F, 13.0F, 37.0F, 0.0F, 0.0F, 5.4978F));
        // the arm at the side: its shoulder; and the lengths of its tongs and its claw, which are drawn one after another as far as it reaches
        root.addChild("shoulder", ModelPartBuilder.create().uv(220, 0).cuboid(27.0F, -17.0F, -5.0F, 5.0F, 10.0F, 10.0F).uv(62, 109).cuboid(32.0F, -15.0F, -3.0F, 4.0F, 6.0F, 6.0F), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("tong", ModelPartBuilder.create().uv(250, 0).cuboid(-1.0F, -7.0F, -0.5F, 2.0F, 14.0F, 1.0F), ModelTransform.NONE);
        root.addChild("pin", ModelPartBuilder.create().uv(58, 78).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.NONE);
        ModelPartData claw = root.addChild("claw", ModelPartBuilder.create().uv(22, 114).cuboid(-2.0F, -2.0F, -1.0F, 4.0F, 4.0F, 4.0F), ModelTransform.NONE);
        claw.addChild("limb0_finger", ModelPartBuilder.create().uv(60, 134).cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F).uv(194, 49).cuboid(-1.0F, -1.0F, 5.0F, 2.0F, 4.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 2.0F, 0.0F, 0.0F, 0.0F));
        claw.addChild("limb1_finger", ModelPartBuilder.create().uv(60, 134).cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F).uv(194, 49).cuboid(-1.0F, -1.0F, 5.0F, 2.0F, 4.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 2.0F, 0.0F, 0.0F, 2.0944F));
        claw.addChild("limb2_finger", ModelPartBuilder.create().uv(60, 134).cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F).uv(194, 49).cuboid(-1.0F, -1.0F, 5.0F, 2.0F, 4.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 2.0F, 0.0F, 0.0F, 4.1888F));
        // the gun, which runs on a rail about the cornice and is drawn by itself; its muzzle to the north
        root.addChild("gun", ModelPartBuilder.create().uv(208, 135).cuboid(-2.0F, 1.0F, -2.0F, 4.0F, 3.0F, 4.0F).uv(220, 20).cuboid(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 13.0F).uv(90, 97).cuboid(-2.0F, -2.0F, -9.0F, 4.0F, 4.0F, 2.0F).uv(244, 106).cuboid(-1.0F, -1.0F, 6.0F, 2.0F, 3.0F, 4.0F).uv(76, 134).cuboid(2.0F, -2.0F, -1.0F, 3.0F, 4.0F, 4.0F), ModelTransform.NONE);
        // the sounder: a foot on the step of the dome, over it a mouth that turns
        root.addChild("sonar", ModelPartBuilder.create().uv(176, 128).cuboid(-26.0F, -60.0F, -3.0F, 6.0F, 2.0F, 6.0F).uv(164, 52).cuboid(-24.0F, -64.0F, -1.0F, 2.0F, 4.0F, 2.0F), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("dish", ModelPartBuilder.create().uv(36, 133).cuboid(-3.0F, -2.0F, -3.0F, 6.0F, 2.0F, 6.0F).uv(0, 102).cuboid(-5.0F, -4.0F, -5.0F, 10.0F, 2.0F, 10.0F).uv(134, 68).cuboid(-1.0F, -7.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.pivot(-23.0F, -40.0F, 0.0F));
        // the shelf: three boards behind, two photographs to each
        root.addChild("limb3_shelf", ModelPartBuilder.create().uv(90, 141).cuboid(-9.0F, -36.0F, -25.0F, 18.0F, 1.0F, 5.0F).uv(208, 142).cuboid(-9.0F, -37.0F, -20.5F, 18.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 2.3562F, 0.0F));
        root.addChild("limb4_shelf", ModelPartBuilder.create().uv(90, 141).cuboid(-9.0F, -36.0F, -25.0F, 18.0F, 1.0F, 5.0F).uv(208, 142).cuboid(-9.0F, -37.0F, -20.5F, 18.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
        root.addChild("limb5_shelf", ModelPartBuilder.create().uv(90, 141).cuboid(-9.0F, -36.0F, -25.0F, 18.0F, 1.0F, 5.0F).uv(208, 142).cuboid(-9.0F, -37.0F, -20.5F, 18.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 3.927F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }

    private void loose(boolean shown) {
        this.tong.visible = this.pin.visible = this.claw.visible = this.gun.visible = shown;
    }

    /** What has been made for it. */
    public void parts(int parts) {
        this.hull.forEach(p -> p.visible = (parts & Diver.HULL) != 0);
        this.hull2.forEach(p -> p.visible = (parts & Diver.HULL_2) != 0);
        this.hull3.forEach(p -> p.visible = (parts & Diver.HULL_3) != 0);
        this.sonar.forEach(p -> p.visible = (parts & Diver.SONAR) != 0);
        this.lantern.forEach(p -> p.visible = (parts & Diver.LANTERN) != 0);
        this.screw.forEach(p -> p.visible = (parts & Diver.SCREW) != 0);
        this.arm.forEach(p -> p.visible = (parts & Diver.ARM) != 0);
        this.shelf.forEach(p -> p.visible = (parts & Diver.SHELF) != 0);
    }

    /** lever: -1 down to 1 up. turned: how far the screw has turned. run: how much chain has gone through, in blocks. yaw, pitch: of the lamp, as it sits on the bell. */
    public void pose(float lever, float turned, float run, float yaw, float pitch) {
        this.leftLever.pitch = lever * 0.55F;
        this.rightLever.pitch = lever * 0.55F;
        this.valve.yaw = run * 0.8F;
        this.hub.roll = turned;
        this.firstWheel.pitch = run * 5.3F;
        this.secondWheel.pitch = -run * 5.3F;
        this.fork.yaw = yaw;
        this.lamp.pitch = pitch;
    }

    /** How far round the mouth of the sounder has turned, in radians. */
    public void listens(float turn) {
        this.dish.yaw = turn;
    }

    /** The gun by itself: the matrices stand where it stands, and it points to the north. */
    public void gun(MatrixStack matrices, VertexConsumer to, int light, int overlay) {
        this.loose(true);
        this.gun.render(matrices, to, light, overlay);
        this.loose(false);
    }

    /** All but the glass, or the glass alone. */
    public void render(MatrixStack matrices, VertexConsumer to, int light, int overlay, boolean panes, float red, float green, float blue, float alpha) {
        if (!panes) {
            this.glass.forEach(p -> p.visible = false);
            this.root.render(matrices, to, light, overlay, red, green, blue, alpha);
            this.glass.forEach(p -> p.visible = true);
            return;
        }
        matrices.push();
        this.root.rotate(matrices);
        for (int i = 0; i < 8; i++) {
            matrices.push();
            this.sides[i].rotate(matrices);
            this.glass.get(i).render(matrices, to, light, overlay, red, green, blue, alpha);
            matrices.pop();
        }
        matrices.pop();
    }

    /** One pair of crossed lengths of the tongs, a pin where they cross; matrices stand at the pin, the arm goes along z. spread: how far they are drawn apart, in radians. */
    public void tongs(MatrixStack matrices, VertexConsumer to, int light, int overlay, float spread) {
        this.loose(true);
        this.tong.pitch = spread;
        this.tong.pivotX = 0.6F;
        this.tong.render(matrices, to, light, overlay);
        this.tong.pitch = -spread;
        this.tong.pivotX = -0.6F;
        this.tong.render(matrices, to, light, overlay);
        this.pin.render(matrices, to, light, overlay);
        this.loose(false);
    }

    /** The claw at the end of it. open: 0 shut, 1 wide. */
    public void claw(MatrixStack matrices, VertexConsumer to, int light, int overlay, float open) {
        this.loose(true);
        for (ModelPart p : this.fingers) {
            p.pitch = 0.0F;
            p.yaw = 0.0F;
        }
        for (int i = 0; i < 3; i++) {
            // each finger bends away from the middle, whichever way round it sits
            float a = i * 2.0944F;
            this.fingers[i].pitch = (float)Math.cos(a) * (0.15F + open * 0.75F);
            this.fingers[i].yaw = (float)Math.sin(a) * (0.15F + open * 0.75F);
        }
        this.claw.render(matrices, to, light, overlay);
        this.loose(false);
    }
}
