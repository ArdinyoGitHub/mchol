package net.mcreator.mchol.client.model;

import net.minecraft.util.Mth;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.EntityModel;

// Made with Blockbench 5.2.2
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports
public class ModelG3Goon extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("mchol", "model_g_3_goon"), "main");
	public final ModelPart body;
	public final ModelPart head;
	public final ModelPart jaw;
	public final ModelPart arm_left;
	public final ModelPart fore_left;
	public final ModelPart arm_right;
	public final ModelPart fore_right;
	public final ModelPart leg_left;
	public final ModelPart leg_right;

	public ModelG3Goon(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = this.body.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.arm_left = this.body.getChild("arm_left");
		this.fore_left = this.arm_left.getChild("fore_left");
		this.arm_right = this.body.getChild("arm_right");
		this.fore_right = this.arm_right.getChild("fore_right");
		this.leg_left = root.getChild("leg_left");
		this.leg_right = root.getChild("leg_right");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition body = partdefinition.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(64, 0).addBox(-8.0F, -8.0F, -5.0F, 16.0F, 8.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-9.0F, -13.0F, -7.0F, 18.0F, 10.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(70, 82)
						.addBox(-7.0F, -12.0F, -9.0F, 14.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(0, 24).addBox(-7.0F, -18.0F, -5.0F, 14.0F, 5.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(28, 109)
						.addBox(-6.0F, -14.0F, -6.0F, 12.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 15.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(88, 69).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(74, 24).addBox(-6.5F, -8.0F, -7.0F, 13.0F, 4.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(0, 82)
						.addBox(-5.0F, -10.0F, -5.0F, 10.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(12, 113).addBox(3.5F, -4.0F, -6.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(16, 113)
						.addBox(1.5F, -4.0F, -6.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(20, 113).addBox(-0.5F, -4.0F, -6.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 113)
						.addBox(-2.5F, -4.0F, -6.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(28, 113).addBox(-4.5F, -4.0F, -6.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 109)
						.addBox(-6.0F, -4.0F, 2.0F, 12.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(36, 82).addBox(-4.5F, -11.0F, -5.0F, 9.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(36, 69)
						.addBox(-3.5F, -16.0F, -5.5F, 7.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(14, 102).addBox(-2.5F, -17.0F, -4.5F, 5.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -18.0F, 0.0F));
		PartDefinition jaw = head.addOrReplaceChild("jaw",
				CubeListBuilder.create().texOffs(0, 55).addBox(-6.0F, 1.0F, -7.0F, 12.0F, 3.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(32, 113).addBox(3.0F, 0.0F, -6.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(36, 113)
						.addBox(1.0F, 0.0F, -6.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(40, 113).addBox(-2.0F, 0.0F, -6.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(44, 113)
						.addBox(-4.0F, 0.0F, -6.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -3.0F, 0.0F));
		PartDefinition arm_left = body.addOrReplaceChild("arm_left", CubeListBuilder.create().texOffs(46, 55).addBox(-1.0F, -2.0F, -3.0F, 6.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(8.0F, -16.0F, 0.0F));
		PartDefinition fore_left = arm_left.addOrReplaceChild("fore_left",
				CubeListBuilder.create().texOffs(0, 40).addBox(-2.0F, -2.0F, -9.0F, 5.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(70, 92).addBox(-2.5F, -2.0F, -13.0F, 6.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(82, 102)
						.addBox(-3.0F, -1.0F, -13.0F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(90, 92).addBox(-0.5F, -2.0F, -13.0F, 2.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(118, 109)
						.addBox(0.0F, 0.0F, -15.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(48, 113).addBox(0.0F, -1.0F, -14.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(64, 69)
						.addBox(-2.0F, -7.0F, -16.0F, 5.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(0, 102).addBox(-1.5F, -6.5F, -9.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(72, 102)
						.addBox(-0.5F, -6.0F, -6.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(102, 109).addBox(0.0F, -8.0F, -4.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 92)
						.addBox(-2.5F, -8.0F, -22.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(100, 92).addBox(-2.5F, -3.0F, -21.0F, 6.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(106, 109)
						.addBox(-2.0F, -5.0F, -17.0F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 109).addBox(2.5F, -5.0F, -22.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(52, 113)
						.addBox(2.5F, -4.0F, -21.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 113).addBox(1.0F, -5.5F, -22.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(56, 113)
						.addBox(1.0F, -4.0F, -21.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(4, 113).addBox(-1.0F, -5.5F, -22.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(60, 113)
						.addBox(-1.0F, -4.0F, -21.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(8, 113).addBox(-2.5F, -5.0F, -22.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(64, 113)
						.addBox(-2.5F, -4.0F, -21.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(68, 113).addBox(2.5F, -5.0F, -20.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(72, 113)
						.addBox(-2.5F, -5.0F, -20.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(76, 113).addBox(2.5F, -5.0F, -18.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(80, 113)
						.addBox(-2.5F, -5.0F, -18.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(90, 102).addBox(-0.5F, -10.0F, -16.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(34, 102)
						.addBox(-1.0F, -12.5F, -16.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(46, 102).addBox(0.0F, -9.0F, -13.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(56, 102)
						.addBox(3.0F, -6.0F, -14.0F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(64, 102).addBox(-3.0F, -6.0F, -14.0F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.0F, 4.0F, 0.0F, 0.0F, -0.3491F, 0.0F));
		PartDefinition arm_right = body.addOrReplaceChild("arm_right", CubeListBuilder.create().texOffs(50, 24).addBox(-5.0F, -2.0F, -3.0F, 6.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.0F, -16.0F, 0.0F, 0.0F, 0.0F, 0.2443F));
		PartDefinition fore_right = arm_right.addOrReplaceChild("fore_right",
				CubeListBuilder.create().texOffs(86, 40).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(48, 92).addBox(-3.0F, 8.0F, -3.0F, 6.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(98, 102)
						.addBox(1.0F, 12.0F, -2.5F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(106, 102).addBox(-1.0F, 12.0F, -2.5F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(114, 102)
						.addBox(-3.0F, 12.0F, -2.5F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.0F, 7.0F, 0.0F, -0.2443F, 0.0F, -0.0698F));
		PartDefinition leg_left = partdefinition.addOrReplaceChild("leg_left",
				CubeListBuilder.create().texOffs(30, 40).addBox(-3.0F, -2.0F, -3.0F, 7.0F, 8.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(102, 82).addBox(-2.0F, 5.0F, -3.0F, 6.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(70, 55)
						.addBox(-3.0F, 8.0F, -7.0F, 8.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(54, 109).addBox(-3.0F, 9.0F, -9.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(62, 109)
						.addBox(0.0F, 9.0F, -9.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(70, 109).addBox(3.0F, 9.0F, -9.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.0F, 13.0F, 1.0F, 0.0F, -0.1745F, 0.0F));
		PartDefinition leg_right = partdefinition.addOrReplaceChild("leg_right",
				CubeListBuilder.create().texOffs(58, 40).addBox(-4.0F, -2.0F, -3.0F, 7.0F, 8.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(0, 92).addBox(-4.0F, 5.0F, -3.0F, 6.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 69)
						.addBox(-5.0F, 8.0F, -7.0F, 8.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(78, 109).addBox(1.0F, 9.0F, -9.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(86, 109)
						.addBox(-2.0F, 9.0F, -9.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(94, 109).addBox(-5.0F, 9.0F, -9.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.0F, 13.0F, 1.0F, 0.0F, 0.1745F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		float walk = limbSwing * 0.6662F;
		float breath = Mth.sin(ageInTicks * 0.09F);
		this.head.yRot = 0.0000F + netHeadYaw * ((float) Math.PI / 180F) * 0.6F;
		this.head.xRot = 0.0000F + headPitch * ((float) Math.PI / 180F) * 0.5F;
		this.jaw.xRot = 0.0000F + 0.06F + breath * 0.06F;
		this.leg_right.xRot = 0.0000F + Mth.cos(walk) * 1.0F * limbSwingAmount;
		this.leg_left.xRot = 0.0000F + Mth.cos(walk + (float) Math.PI) * 1.0F * limbSwingAmount;
		this.body.zRot = 0.0000F + Mth.cos(walk) * 0.08F * limbSwingAmount;
		this.body.y = 15.0000F + breath * 0.2F;
		this.arm_left.xRot = 0.0000F + headPitch * ((float) Math.PI / 180F);
		this.arm_right.xRot = 0.0000F + Mth.cos(walk) * 0.6F * limbSwingAmount;
		this.arm_right.zRot = 0.2443F + breath * 0.04F;
	}

}