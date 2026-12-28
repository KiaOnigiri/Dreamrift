package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;

/** The diving suit on whoever wears it: as on the divers of the Street, but cut to fit a player, piece by piece. */
public class SuitModel extends BipedEntityModel<LivingEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_suit"), "main");
    private final ModelPart helmet, coat, belt, rightSleeve, leftSleeve, rightTrouser, leftTrouser, rightBoot, leftBoot;

    public SuitModel(ModelPart part) {
        super(part);
        this.helmet = this.head.getChild("helmet");
        this.coat = this.body.getChild("coat");
        this.belt = this.body.getChild("belt");
        this.rightSleeve = this.rightArm.getChild("right_sleeve");
        this.leftSleeve = this.leftArm.getChild("left_sleeve");
        this.rightTrouser = this.rightLeg.getChild("right_trouser");
        this.leftTrouser = this.leftLeg.getChild("left_trouser");
        this.rightBoot = this.rightLeg.getChild("right_boot");
        this.leftBoot = this.leftLeg.getChild("left_boot");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData head = root.addChild("head", ModelPartBuilder.create(), ModelTransform.NONE);
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
        ModelPartData body = root.addChild("body", ModelPartBuilder.create(), ModelTransform.NONE);
        ModelPartData rightArm = root.addChild("right_arm", ModelPartBuilder.create(), ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        ModelPartData leftArm = root.addChild("left_arm", ModelPartBuilder.create(), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        ModelPartData rightLeg = root.addChild("right_leg", ModelPartBuilder.create(), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        ModelPartData leftLeg = root.addChild("left_leg", ModelPartBuilder.create(), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        ModelPartData helmet = head.addChild("helmet", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0F, -9.0F, -5.0F, 10.0F, 10.0F, 10.0F), ModelTransform.NONE);
        helmet.addChild("crown", ModelPartBuilder.create().uv(40, 17).cuboid(-3.5F, -10.5F, -3.5F, 7.0F, 2.0F, 7.0F), ModelTransform.NONE);
        helmet.addChild("window", ModelPartBuilder.create().uv(68, 25).cuboid(-3.5F, -8.0F, -6.4F, 7.0F, 7.0F, 2.0F), ModelTransform.NONE);
        helmet.addChild("window_left", ModelPartBuilder.create().uv(108, 0).cuboid(4.2F, -7.0F, -3.0F, 2.0F, 6.0F, 6.0F), ModelTransform.NONE);
        helmet.addChild("window_right", ModelPartBuilder.create().uv(108, 0).mirrored().cuboid(-6.2F, -7.0F, -3.0F, 2.0F, 6.0F, 6.0F), ModelTransform.NONE);
        ModelPartData coat = body.addChild("coat", ModelPartBuilder.create().uv(40, 0).cuboid(-4.5F, -0.4F, -2.5F, 9.0F, 12.0F, 5.0F, new Dilation(0.04F)), ModelTransform.NONE);
        coat.addChild("collar", ModelPartBuilder.create().uv(68, 14).cuboid(-5.5F, -0.8F, -3.5F, 11.0F, 4.0F, 7.0F), ModelTransform.NONE);
        coat.addChild("weight", ModelPartBuilder.create().uv(32, 26).cuboid(-2.0F, 4.0F, -4.0F, 4.0F, 5.0F, 2.0F), ModelTransform.NONE);
        coat.addChild("weight_back", ModelPartBuilder.create().uv(86, 25).cuboid(-3.0F, 3.4F, 2.2F, 6.0F, 7.0F, 2.0F), ModelTransform.NONE);
        body.addChild("belt", ModelPartBuilder.create().uv(0, 20).cuboid(-5.0F, 9.4F, -3.0F, 10.0F, 3.0F, 6.0F, new Dilation(0.04F)), ModelTransform.NONE);
        ModelPartData rightSleeve = rightArm.addChild("right_sleeve", ModelPartBuilder.create().uv(68, 0).cuboid(-3.5F, -2.4F, -2.5F, 5.0F, 9.0F, 5.0F), ModelTransform.NONE);
        rightSleeve.addChild("right_cuff", ModelPartBuilder.create().uv(102, 25).cuboid(-4.0F, 6.0F, -3.0F, 6.0F, 2.0F, 6.0F), ModelTransform.NONE);
        ModelPartData leftSleeve = leftArm.addChild("left_sleeve", ModelPartBuilder.create().uv(68, 0).mirrored().cuboid(-1.5F, -2.4F, -2.5F, 5.0F, 9.0F, 5.0F), ModelTransform.NONE);
        leftSleeve.addChild("left_cuff", ModelPartBuilder.create().uv(102, 25).mirrored().cuboid(-2.0F, 6.0F, -3.0F, 6.0F, 2.0F, 6.0F), ModelTransform.NONE);
        rightLeg.addChild("right_trouser", ModelPartBuilder.create().uv(88, 0).cuboid(-2.45F, -0.5F, -2.5F, 5.0F, 9.0F, 5.0F, new Dilation(0.04F)), ModelTransform.NONE);
        leftLeg.addChild("left_trouser", ModelPartBuilder.create().uv(88, 0).mirrored().cuboid(-2.55F, -0.5F, -2.5F, 5.0F, 9.0F, 5.0F), ModelTransform.NONE);
        ModelPartData rightBoot = rightLeg.addChild("right_boot", ModelPartBuilder.create().uv(104, 14).cuboid(-2.9F, 7.0F, -3.0F, 6.0F, 5.0F, 6.0F, new Dilation(0.08F)), ModelTransform.NONE);
        rightBoot.addChild("right_toe", ModelPartBuilder.create().uv(44, 26).cuboid(-2.4F, 9.0F, -5.0F, 5.0F, 3.0F, 3.0F, new Dilation(0.04F)), ModelTransform.NONE);
        ModelPartData leftBoot = leftLeg.addChild("left_boot", ModelPartBuilder.create().uv(104, 14).mirrored().cuboid(-3.1F, 7.0F, -3.0F, 6.0F, 5.0F, 6.0F, new Dilation(0.04F)), ModelTransform.NONE);
        leftBoot.addChild("left_toe", ModelPartBuilder.create().uv(44, 26).mirrored().cuboid(-2.6F, 9.0F, -5.0F, 5.0F, 3.0F, 3.0F), ModelTransform.NONE);
        return TexturedModelData.of(data, 128, 64);
    }

    /** Only the piece worn in this slot. */
    public void only(EquipmentSlot slot) {
        this.helmet.visible = slot == EquipmentSlot.HEAD;
        this.coat.visible = this.rightSleeve.visible = this.leftSleeve.visible = slot == EquipmentSlot.CHEST;
        this.belt.visible = this.rightTrouser.visible = this.leftTrouser.visible = slot == EquipmentSlot.LEGS;
        this.rightBoot.visible = this.leftBoot.visible = slot == EquipmentSlot.FEET;
    }
}
