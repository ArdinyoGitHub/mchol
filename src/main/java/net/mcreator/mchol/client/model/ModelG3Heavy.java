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
public class ModelG3Heavy extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("mchol", "model_g_3_heavy"), "main");
	public final ModelPart body;
	public final ModelPart gut;
	public final ModelPart chest;
	public final ModelPart head;
	public final ModelPart brow_l;
	public final ModelPart brow_r;
	public final ModelPart jaw;
	public final ModelPart arm_right;
	public final ModelPart fore_right;
	public final ModelPart hand_right;
	public final ModelPart arm_left;
	public final ModelPart fore_left;
	public final ModelPart hand_left;
	public final ModelPart cannon;
	public final ModelPart leg_left;
	public final ModelPart shin_left;
	public final ModelPart foot_left;
	public final ModelPart leg_right;
	public final ModelPart shin_right;
	public final ModelPart foot_right;

	public ModelG3Heavy(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.gut = this.body.getChild("gut");
		this.chest = this.body.getChild("chest");
		this.head = this.chest.getChild("head");
		this.brow_l = this.head.getChild("brow_l");
		this.brow_r = this.head.getChild("brow_r");
		this.jaw = this.head.getChild("jaw");
		this.arm_right = this.chest.getChild("arm_right");
		this.fore_right = this.arm_right.getChild("fore_right");
		this.hand_right = this.fore_right.getChild("hand_right");
		this.arm_left = this.chest.getChild("arm_left");
		this.fore_left = this.arm_left.getChild("fore_left");
		this.hand_left = this.fore_left.getChild("hand_left");
		this.cannon = this.chest.getChild("cannon");
		this.leg_left = root.getChild("leg_left");
		this.shin_left = this.leg_left.getChild("shin_left");
		this.foot_left = this.shin_left.getChild("foot_left");
		this.leg_right = root.getChild("leg_right");
		this.shin_right = this.leg_right.getChild("shin_right");
		this.foot_right = this.shin_right.getChild("foot_right");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition body = partdefinition.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(120, 146).addBox(-9.5F, -5.5F, -2.5F, 19.0F, 9.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(144, 90).addBox(-7.5F, -3.5F, -6.5F, 15.0F, 5.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(0, 66)
						.addBox(-5.5F, -7.5F, -4.5F, 11.0F, 13.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(0, 146).addBox(-9.5F, -3.5F, -4.5F, 19.0F, 5.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(446, 39)
						.addBox(-5.5F, -5.5F, -6.5F, 11.0F, 9.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(264, 90).addBox(-7.5F, -7.5F, -2.5F, 15.0F, 13.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 2.0F, 2.0F));
		PartDefinition gut = body.addOrReplaceChild("gut",
				CubeListBuilder.create().texOffs(0, 39).addBox(-12.5F, -8.5F, -8.0F, 25.0F, 17.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(132, 0).addBox(-10.5F, -4.5F, -14.0F, 21.0F, 9.0F, 22.0F, new CubeDeformation(0.0F)).texOffs(70, 0)
						.addBox(-6.5F, -10.5F, -12.0F, 13.0F, 21.0F, 18.0F, new CubeDeformation(0.0F)).texOffs(404, 0).addBox(-12.5F, -4.5F, -12.0F, 25.0F, 9.0F, 18.0F, new CubeDeformation(0.0F)).texOffs(0, 0)
						.addBox(-6.5F, -8.5F, -14.0F, 13.0F, 17.0F, 22.0F, new CubeDeformation(0.0F)).texOffs(218, 0).addBox(-10.5F, -10.5F, -8.0F, 21.0F, 21.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(172, 146)
						.addBox(-9.5F, -3.5F, -10.5F, 19.0F, 11.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(204, 90).addBox(-7.5F, -0.5F, -15.5F, 15.0F, 5.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(118, 39)
						.addBox(-4.5F, -5.5F, -13.5F, 9.0F, 15.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(60, 146).addBox(-9.5F, -0.5F, -13.5F, 19.0F, 5.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(70, 39)
						.addBox(-4.5F, -3.5F, -15.5F, 9.0F, 11.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(308, 90).addBox(-7.5F, -5.5F, -10.5F, 15.0F, 15.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(224, 238)
						.addBox(-1.0F, 3.0F, -16.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -8.0F, -3.0F, -0.1396F, 0.0F, 0.0F));
		PartDefinition chest = body.addOrReplaceChild("chest",
				CubeListBuilder.create().texOffs(78, 90).addBox(-13.0F, -9.5F, -3.5F, 26.0F, 13.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(310, 39).addBox(-11.0F, -6.5F, -8.5F, 22.0F, 7.0F, 17.0F, new CubeDeformation(0.0F)).texOffs(346, 0)
						.addBox(-8.0F, -11.5F, -6.5F, 16.0F, 17.0F, 13.0F, new CubeDeformation(0.0F)).texOffs(0, 90).addBox(-13.0F, -6.5F, -6.5F, 26.0F, 7.0F, 13.0F, new CubeDeformation(0.0F)).texOffs(280, 0)
						.addBox(-8.0F, -9.5F, -8.5F, 16.0F, 13.0F, 17.0F, new CubeDeformation(0.0F)).texOffs(388, 39).addBox(-11.0F, -11.5F, -3.5F, 22.0F, 17.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(138, 178)
						.addBox(-11.0F, -13.5F, -0.5F, 22.0F, 7.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(66, 110).addBox(-9.0F, -11.5F, -4.5F, 18.0F, 3.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(102, 66)
						.addBox(-7.0F, -15.5F, -2.5F, 14.0F, 11.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(72, 178).addBox(-11.0F, -11.5F, -2.5F, 22.0F, 3.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(44, 66)
						.addBox(-7.0F, -13.5F, -4.5F, 14.0F, 7.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(132, 110).addBox(-9.0F, -15.5F, -0.5F, 18.0F, 11.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(136, 229)
						.addBox(-0.5F, -5.5F, -6.5F, 13.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(78, 219).addBox(0.5F, -3.5F, -9.5F, 11.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(392, 178)
						.addBox(2.5F, -6.5F, -8.5F, 7.0F, 9.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(164, 229).addBox(-12.5F, -5.5F, -6.5F, 13.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(114, 219)
						.addBox(-11.5F, -3.5F, -9.5F, 11.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(416, 178).addBox(-9.5F, -6.5F, -8.5F, 7.0F, 9.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(50, 129)
						.addBox(-20.0F, -12.0F, -3.5F, 14.0F, 10.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(224, 66).addBox(-18.0F, -10.0F, -7.5F, 10.0F, 6.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(242, 39)
						.addBox(-16.0F, -14.0F, -5.5F, 6.0F, 14.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(418, 110).addBox(-20.0F, -10.0F, -5.5F, 14.0F, 6.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(158, 39)
						.addBox(-16.0F, -12.0F, -7.5F, 6.0F, 10.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(400, 66).addBox(-18.0F, -14.0F, -3.5F, 10.0F, 14.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(92, 129)
						.addBox(6.0F, -12.0F, -3.5F, 14.0F, 10.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(274, 66).addBox(8.0F, -10.0F, -7.5F, 10.0F, 6.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(276, 39)
						.addBox(10.0F, -14.0F, -5.5F, 6.0F, 14.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(0, 129).addBox(6.0F, -10.0F, -5.5F, 14.0F, 6.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(200, 39)
						.addBox(10.0F, -12.0F, -7.5F, 6.0F, 10.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(434, 66).addBox(8.0F, -14.0F, -3.5F, 10.0F, 14.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -19.0F, -3.0F, 0.3142F, 0.0F, 0.0F));
		PartDefinition head = chest.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(386, 146).addBox(-6.5F, -10.0F, -7.0F, 13.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(182, 110).addBox(-5.5F, -8.0F, -10.0F, 11.0F, 6.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(190, 66)
						.addBox(-3.5F, -11.0F, -9.0F, 7.0F, 12.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(220, 146).addBox(-6.5F, -8.0F, -9.0F, 13.0F, 6.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(152, 66)
						.addBox(-3.5F, -10.0F, -10.0F, 7.0F, 10.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(272, 110).addBox(-5.5F, -11.0F, -7.0F, 11.0F, 12.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(40, 219)
						.addBox(-7.0F, -4.0F, -7.5F, 14.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(52, 206).addBox(-6.0F, -2.0F, -10.5F, 12.0F, 1.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(424, 146)
						.addBox(-4.0F, -5.0F, -9.5F, 8.0F, 7.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(230, 238).addBox(-3.72F, -7.0F, -10.8F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(250, 238)
						.addBox(-2.71F, -6.1F, -11.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(236, 238).addBox(1.72F, -7.0F, -10.8F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(254, 238)
						.addBox(1.71F, -6.1F, -11.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(110, 238).addBox(-1.5F, -6.0F, -11.5F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(120, 238)
						.addBox(-3.5F, -2.5F, -11.1F, 7.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(242, 238).addBox(3.5F, -3.5F, -11.1F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(246, 238)
						.addBox(-4.5F, -3.5F, -11.1F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(258, 238).addBox(2.0F, -2.5F, -11.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(262, 238)
						.addBox(0.3F, -2.5F, -11.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(266, 238).addBox(-1.3F, -2.5F, -11.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(270, 238)
						.addBox(-3.0F, -2.5F, -11.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.081F, -5.136F, -0.3142F, 0.0F, 0.0F));
		PartDefinition brow_l = head.addOrReplaceChild("brow_l",
				CubeListBuilder.create().texOffs(70, 238).addBox(-3.5F, -1.0F, -1.5F, 7.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(196, 238).addBox(-2.5F, 0.7F, -1.4F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.4F, -8.5F, -10.0F, 0.0F, 0.0F, 0.2443F));
		PartDefinition brow_r = head.addOrReplaceChild("brow_r",
				CubeListBuilder.create().texOffs(90, 238).addBox(-3.5F, -1.0F, -1.5F, 7.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(210, 238).addBox(-2.5F, 0.7F, -1.4F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.4F, -8.5F, -10.0F, 0.0F, 0.0F, -0.2443F));
		PartDefinition jaw = head.addOrReplaceChild("jaw",
				CubeListBuilder.create().texOffs(252, 219).addBox(-6.0F, 1.0F, -6.5F, 12.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(198, 206).addBox(-5.0F, 2.0F, -8.5F, 10.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(220, 193)
						.addBox(-4.0F, 0.0F, -7.5F, 8.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(274, 238).addBox(1.5F, -0.5F, -8.9F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(278, 238)
						.addBox(-0.5F, -0.5F, -8.9F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(282, 238).addBox(-2.5F, -0.5F, -8.9F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -1.0F, -4.0F));
		PartDefinition arm_right = chest.addOrReplaceChild("arm_right",
				CubeListBuilder.create().texOffs(294, 129).addBox(-5.5F, 0.061F, -4.0F, 11.0F, 9.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 110).addBox(-4.5F, 1.061F, -6.0F, 9.0F, 7.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(468, 66)
						.addBox(-3.5F, -0.939F, -5.0F, 7.0F, 11.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(266, 146).addBox(-6.0F, 7.15F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(228, 110)
						.addBox(-5.0F, 8.15F, -6.0F, 10.0F, 6.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(348, 90).addBox(-4.0F, 6.15F, -5.0F, 8.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(330, 206)
						.addBox(-4.5F, 15.043F, -2.5F, 9.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(252, 193).addBox(-3.5F, 16.043F, -4.5F, 7.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(0, 178)
						.addBox(-2.5F, 14.043F, -3.5F, 5.0F, 8.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-16.0F, -6.348F, 3.114F, -0.2466F, 0.107F, 0.337F));
		PartDefinition fore_right = arm_right.addOrReplaceChild("fore_right",
				CubeListBuilder.create().texOffs(358, 206).addBox(-4.5F, 0.056F, -2.5F, 9.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(284, 193).addBox(-3.5F, 1.056F, -4.5F, 7.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(24, 178)
						.addBox(-2.5F, -0.944F, -3.5F, 5.0F, 8.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(196, 178).addBox(-5.5F, 5.232F, -3.5F, 11.0F, 7.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(306, 146)
						.addBox(-4.5F, 6.232F, -5.5F, 9.0F, 5.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(306, 110).addBox(-3.5F, 4.232F, -4.5F, 7.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(244, 229)
						.addBox(-4.0F, 12.408F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(184, 219).addBox(-3.0F, 13.408F, -4.0F, 6.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(178, 206)
						.addBox(-2.0F, 11.408F, -3.0F, 4.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 20.273F, 0.0F, -0.4587F, -0.0171F, -0.3526F));
		PartDefinition hand_right = fore_right.addOrReplaceChild("hand_right",
				CubeListBuilder.create().texOffs(386, 206).addBox(-4.5F, 0.0F, -2.5F, 9.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(316, 193).addBox(-3.5F, 1.0F, -4.5F, 7.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(48, 178)
						.addBox(-2.5F, -1.0F, -3.5F, 5.0F, 8.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(238, 206).addBox(-4.5F, 1.0F, -3.5F, 9.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(308, 162)
						.addBox(-2.5F, 0.0F, -4.5F, 5.0F, 6.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(438, 193).addBox(-3.5F, -1.0F, -2.5F, 7.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(268, 229)
						.addBox(1.5F, 5.5F, -3.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(136, 238).addBox(2.0F, 10.0F, -3.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(280, 229)
						.addBox(-1.5F, 5.5F, -3.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(144, 238).addBox(-1.0F, 10.0F, -3.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(292, 229)
						.addBox(-4.5F, 5.5F, -3.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(152, 238).addBox(-4.0F, 10.0F, -3.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(304, 229)
						.addBox(3.5F, 1.5F, -4.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 17.464F, 0.0F, 0.6198F, -0.0419F, 0.096F));
		PartDefinition arm_left = chest.addOrReplaceChild("arm_left",
				CubeListBuilder.create().texOffs(232, 178).addBox(-5.5F, 0.33F, -3.5F, 11.0F, 7.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(346, 146).addBox(-4.5F, 1.33F, -5.5F, 9.0F, 5.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(338, 110)
						.addBox(-3.5F, -0.67F, -4.5F, 7.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(98, 206).addBox(-4.5F, 7.295F, -2.5F, 9.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(268, 178)
						.addBox(-3.5F, 8.295F, -4.5F, 7.0F, 5.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(28, 162).addBox(-2.5F, 6.295F, -3.5F, 5.0F, 9.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(16.0F, -5.397F, 2.805F, -0.474F, -0.1827F, -0.6051F));
		PartDefinition fore_left = arm_left.addOrReplaceChild("fore_left",
				CubeListBuilder.create().texOffs(336, 162).addBox(-4.5F, 0.086F, -2.5F, 9.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(332, 129).addBox(-3.5F, 1.086F, -4.5F, 7.0F, 8.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(42, 110)
						.addBox(-2.5F, -0.914F, -3.5F, 5.0F, 12.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(154, 206).addBox(-4.0F, 9.408F, -2.0F, 8.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(364, 178)
						.addBox(-3.0F, 10.408F, -4.0F, 6.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(52, 162).addBox(-2.0F, 8.408F, -3.0F, 4.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 13.928F, 0.0F, -0.7189F, 0.0529F, -2.8988F));
		PartDefinition hand_left = fore_left.addOrReplaceChild("hand_left",
				CubeListBuilder.create().texOffs(28, 229).addBox(-4.0F, -2.5F, -2.0F, 8.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(414, 206).addBox(-3.0F, -1.5F, -4.0F, 6.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 206)
						.addBox(-2.0F, -3.5F, -3.0F, 4.0F, 7.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(480, 219).addBox(-4.0F, -1.5F, -3.0F, 8.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(462, 193)
						.addBox(-2.0F, -2.5F, -4.0F, 4.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(468, 206).addBox(-3.0F, -3.5F, -2.0F, 6.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(24, 238)
						.addBox(-5.5F, -4.5F, -4.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(34, 238).addBox(-5.5F, -4.5F, -1.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(44, 238)
						.addBox(-5.5F, -4.5F, 2.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 18.493F, 0.0F, -0.4773F, 0.1817F, -2.8054F));
		PartDefinition cannon = chest.addOrReplaceChild("cannon",
				CubeListBuilder.create().texOffs(0, 229).addBox(-4.5F, -2.0F, 12.0F, 9.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(464, 178).addBox(-2.0F, -4.5F, 12.0F, 4.0F, 9.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(486, 193)
						.addBox(-3.0F, -4.0F, 12.0F, 6.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(442, 206).addBox(-4.0F, -3.0F, 12.0F, 8.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(150, 219)
						.addBox(-6.0F, -2.5F, 7.0F, 12.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(424, 129).addBox(-2.5F, -6.0F, 7.0F, 5.0F, 12.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(458, 146)
						.addBox(-4.5F, -5.5F, 7.0F, 9.0F, 11.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(300, 178).addBox(-5.5F, -4.5F, 7.0F, 11.0F, 9.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(324, 219)
						.addBox(-7.0F, -3.0F, 4.0F, 14.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(444, 129).addBox(-3.0F, -7.0F, 4.0F, 6.0F, 14.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(416, 162)
						.addBox(-5.0F, -6.0F, 4.0F, 10.0F, 12.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(348, 193).addBox(-6.0F, -5.0F, 4.0F, 12.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(392, 219)
						.addBox(-6.0F, -2.5F, 0.0F, 12.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(72, 162).addBox(-2.5F, -6.0F, 0.0F, 5.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(442, 162)
						.addBox(-4.5F, -5.5F, 0.0F, 9.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(378, 193).addBox(-5.5F, -4.5F, 0.0F, 11.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(288, 219)
						.addBox(-7.5F, -3.0F, -3.0F, 15.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(400, 110).addBox(-3.0F, -7.5F, -3.0F, 6.0F, 15.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(0, 162)
						.addBox(-5.5F, -6.5F, -3.0F, 11.0F, 13.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(332, 178).addBox(-6.5F, -5.5F, -3.0F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(358, 219)
						.addBox(-6.5F, -2.5F, -7.0F, 13.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(462, 129).addBox(-2.5F, -6.5F, -7.0F, 5.0F, 13.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(468, 162)
						.addBox(-4.5F, -5.5F, -7.0F, 9.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(408, 193).addBox(-5.5F, -4.5F, -7.0F, 11.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(0, 219)
						.addBox(-8.5F, -3.5F, -10.0F, 17.0F, 7.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(384, 90).addBox(-3.5F, -8.5F, -10.0F, 7.0F, 17.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(370, 110)
						.addBox(-6.0F, -7.5F, -10.0F, 12.0F, 15.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(272, 162).addBox(-7.5F, -6.0F, -10.0F, 15.0F, 12.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(192, 229)
						.addBox(-4.0F, -9.5F, -14.5F, 8.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(218, 229).addBox(-4.0F, 6.5F, -14.5F, 8.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(20, 206)
						.addBox(-9.5F, -4.0F, -14.5F, 3.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(36, 206).addBox(6.5F, -4.0F, -14.5F, 3.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(52, 229)
						.addBox(-7.5F, -7.5F, -14.5F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(70, 229).addBox(3.5F, -7.5F, -14.5F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(88, 229)
						.addBox(-7.5F, 3.5F, -14.5F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(106, 229).addBox(3.5F, 3.5F, -14.5F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(328, 229)
						.addBox(-7.5F, -3.0F, -11.0F, 15.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(90, 162).addBox(-3.0F, -7.5F, -11.0F, 6.0F, 15.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(440, 178)
						.addBox(-5.5F, -6.5F, -11.0F, 11.0F, 13.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(126, 206).addBox(-6.5F, -5.5F, -11.0F, 13.0F, 11.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(160, 238)
						.addBox(-3.5F, -6.5F, -14.0F, 7.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(178, 238).addBox(-3.5F, 5.5F, -14.0F, 7.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(124, 229)
						.addBox(-6.5F, -3.5F, -14.0F, 1.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(130, 229).addBox(5.5F, -3.5F, -14.0F, 1.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(494, 229)
						.addBox(-2.0F, -2.0F, -12.5F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(316, 229).addBox(-1.5F, -11.5F, 1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(54, 238)
						.addBox(-2.0F, -10.0F, 8.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(360, 229).addBox(5.5F, -4.5F, 4.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(0, 238)
						.addBox(-8.5F, 0.5F, 0.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(12, 238).addBox(4.5F, 3.5F, -6.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(62, 238)
						.addBox(-7.0F, -8.0F, -7.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(17.0F, -19.33F, 5.229F, -0.563F, -0.166F, 0.0545F));
		PartDefinition leg_left = partdefinition.addOrReplaceChild("leg_left",
				CubeListBuilder.create().texOffs(134, 129).addBox(-6.0F, -0.425F, -4.5F, 12.0F, 8.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(404, 90).addBox(-5.0F, 0.575F, -6.5F, 10.0F, 6.0F, 13.0F, new CubeDeformation(0.0F)).texOffs(324, 66)
						.addBox(-4.0F, -1.425F, -5.5F, 8.0F, 10.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(84, 193).addBox(-5.0F, 7.075F, -3.5F, 10.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(196, 162)
						.addBox(-4.0F, 8.075F, -5.5F, 8.0F, 4.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(364, 129).addBox(-3.0F, 6.075F, -4.5F, 6.0F, 8.0F, 9.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(7.0F, 1.0F, 2.0F, -0.2328F, 0.0F, -0.3217F));
		PartDefinition shin_left = leg_left.addOrReplaceChild("shin_left",
				CubeListBuilder.create().texOffs(270, 206).addBox(-4.5F, 0.587F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(118, 193).addBox(-3.5F, 1.587F, -5.0F, 7.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(364, 162)
						.addBox(-2.5F, -0.413F, -4.0F, 5.0F, 7.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(374, 229).addBox(-4.0F, 6.362F, -2.0F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(424, 219)
						.addBox(-3.0F, 6.862F, -4.0F, 6.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(212, 219).addBox(-2.0F, 5.362F, -3.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, 0.5463F, -0.0607F, 0.2594F));
		PartDefinition foot_left = shin_left.addOrReplaceChild("foot_left",
				CubeListBuilder.create().texOffs(0, 193).addBox(-5.5F, -1.0F, -8.0F, 11.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(104, 162).addBox(-4.5F, 0.0F, -10.0F, 9.0F, 1.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(218, 129)
						.addBox(-3.5F, -2.0F, -9.0F, 7.0F, 5.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(422, 229).addBox(2.0F, 0.0F, -12.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(434, 229)
						.addBox(-1.5F, 0.0F, -12.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(446, 229).addBox(-5.0F, 0.0F, -12.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.055F, 8.237F, -0.634F, -0.3285F, -0.2142F, 0.1309F));
		PartDefinition leg_right = partdefinition.addOrReplaceChild("leg_right",
				CubeListBuilder.create().texOffs(176, 129).addBox(-6.0F, -0.425F, -4.5F, 12.0F, 8.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(450, 90).addBox(-5.0F, 0.575F, -6.5F, 10.0F, 6.0F, 13.0F, new CubeDeformation(0.0F)).texOffs(362, 66)
						.addBox(-4.0F, -1.425F, -5.5F, 8.0F, 10.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(152, 193).addBox(-5.0F, 7.075F, -3.5F, 10.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(234, 162)
						.addBox(-4.0F, 8.075F, -5.5F, 8.0F, 4.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(394, 129).addBox(-3.0F, 6.075F, -4.5F, 6.0F, 8.0F, 9.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-7.0F, 1.0F, 2.0F, -0.2328F, 0.0F, 0.3217F));
		PartDefinition shin_right = leg_right.addOrReplaceChild("shin_right",
				CubeListBuilder.create().texOffs(300, 206).addBox(-4.5F, 0.587F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(186, 193).addBox(-3.5F, 1.587F, -5.0F, 7.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(390, 162)
						.addBox(-2.5F, -0.413F, -4.0F, 5.0F, 7.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(398, 229).addBox(-4.0F, 6.362F, -2.0F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(452, 219)
						.addBox(-3.0F, 6.862F, -4.0F, 6.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(232, 219).addBox(-2.0F, 5.362F, -3.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, 0.5463F, 0.0607F, -0.2594F));
		PartDefinition foot_right = shin_right.addOrReplaceChild("foot_right",
				CubeListBuilder.create().texOffs(42, 193).addBox(-5.5F, -1.0F, -8.0F, 11.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(150, 162).addBox(-4.5F, 0.0F, -10.0F, 9.0F, 1.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(256, 129)
						.addBox(-3.5F, -2.0F, -9.0F, 7.0F, 5.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(458, 229).addBox(2.0F, 0.0F, -12.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(470, 229)
						.addBox(-1.5F, 0.0F, -12.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(482, 229).addBox(-5.0F, 0.0F, -12.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.055F, 8.237F, -0.634F, -0.3285F, 0.2142F, -0.1309F));
		return LayerDefinition.create(meshdefinition, 512, 256);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		float walk = limbSwing * 0.5F;
		float breath = Mth.sin(ageInTicks * 0.07F);
		this.head.yRot = 0.0000F + netHeadYaw * ((float) Math.PI / 180F) * 0.5F;
		this.head.xRot = -0.3142F + headPitch * ((float) Math.PI / 180F) * 0.4F;
		this.jaw.xRot = 0.0000F + 0.05F + breath * 0.05F;
		this.leg_right.xRot = -0.2328F + Mth.cos(walk) * 0.8F * limbSwingAmount;
		this.leg_left.xRot = -0.2328F + Mth.cos(walk + (float) Math.PI) * 0.8F * limbSwingAmount;
		this.body.zRot = 0.0000F + Mth.cos(walk) * 0.07F * limbSwingAmount;
		this.chest.y = -19.0000F + breath * 0.35F;
		this.cannon.xRot = -0.5630F + headPitch * ((float) Math.PI / 180F) * 0.6F;
		this.arm_right.xRot = -0.2466F + Mth.cos(walk) * 0.45F * limbSwingAmount;
		this.fore_right.xRot = -0.4587F + Mth.cos(walk - 0.6F) * 0.25F * limbSwingAmount;
		this.arm_right.zRot = 0.3370F + breath * 0.03F;
	}

}