package net.mcreator.mchol.sandworm;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import net.mcreator.mchol.McholMod;

/** Exported from Blockbench (~/Belgeler/blockbench-ai/sandworm), animation code written by hand. */
public class SandwormModel extends EntityModel<SandwormRenderState> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(McholMod.MODID, "sandworm"), "main");
	/** How far the neck moves down to vanish into the sand, in model pixels. */
	private static final float DEPTH = 118;

	private static final int TAIL = 7;
	/** Size of each tail segment compared to the one before. */
	private static final float TAIL_TAPER = 0.85f;

	private final ModelPart[] tail = new ModelPart[TAIL];
	private final ModelPart base;
	private final ModelPart[] necks = new ModelPart[5];
	private final ModelPart head;
	private final ModelPart jawLeft;
	private final ModelPart jawRight;
	private final KeyframeAnimation idle;
	private final KeyframeAnimation emerge;

	public SandwormModel(ModelPart root) {
		super(root);
		this.base = root.getChild("base");
		ModelPart part = this.base;
		for (int i = 0; i < this.necks.length; i++)
			this.necks[i] = part = part.getChild("neck" + (i + 1));
		this.head = part.getChild("head");
		ModelPart end = this.necks[0];
		for (int i = 0; i < TAIL; i++)
			this.tail[i] = end = end.getChild("tail" + (i + 1));
		this.jawLeft = this.head.getChild("jaw_left");
		this.jawRight = this.head.getChild("jaw_right");
		this.idle = SandwormAnimations.idle.bake(root);
		this.emerge = SandwormAnimations.emerge.bake(root);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 202).addBox(10.0F, -4.0F, -9.5F, 8.0F, 4.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(476, 188).addBox(-17.5F, -3.0F, -1.0F, 9.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(56, 188).addBox(-8.0F, -5.0F, 9.5F, 10.0F, 5.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(360, 202).addBox(5.5F, -3.0F, 9.0F, 7.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(190, 213).addBox(-12.0F, -2.0F, -16.5F, 6.0F, 2.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(70, 202).addBox(-0.5F, -2.0F, -18.0F, 9.0F, 2.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(486, 202).addBox(-18.5F, -5.0F, -10.0F, 5.0F, 5.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(452, 213).addBox(14.5F, -2.0F, 4.0F, 5.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition neck1 = base.addOrReplaceChild("neck1", CubeListBuilder.create().texOffs(232, 87).addBox(-8.5F, -14.019F, -4.0F, 17.0F, 15.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(66, 0).addBox(-4.0F, -14.019F, -8.5F, 8.0F, 15.0F, 17.0F, new CubeDeformation(0.0F))
		.texOffs(236, 0).addBox(-6.0F, -14.019F, -7.5F, 12.0F, 15.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(114, 33).addBox(-7.5F, -14.019F, -6.0F, 15.0F, 15.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(180, 171).addBox(-10.5F, -5.76F, -4.5F, 21.0F, 5.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(338, 33).addBox(-4.5F, -5.76F, -10.5F, 9.0F, 5.0F, 21.0F, new CubeDeformation(0.0F))
		.texOffs(356, 61).addBox(-7.5F, -5.76F, -9.0F, 15.0F, 5.0F, 18.0F, new CubeDeformation(0.0F))
		.texOffs(0, 132).addBox(-9.0F, -5.76F, -7.5F, 18.0F, 5.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(180, 202).addBox(-6.5F, -6.76F, 9.0F, 13.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(212, 213).addBox(-6.0F, -5.26F, -11.5F, 12.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(240, 171).addBox(-10.5F, -12.279F, -4.5F, 21.0F, 5.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(398, 33).addBox(-4.5F, -12.279F, -10.5F, 9.0F, 5.0F, 21.0F, new CubeDeformation(0.0F))
		.texOffs(422, 61).addBox(-7.5F, -12.279F, -9.0F, 15.0F, 5.0F, 18.0F, new CubeDeformation(0.0F))
		.texOffs(66, 132).addBox(-9.0F, -12.279F, -7.5F, 18.0F, 5.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(212, 202).addBox(-6.5F, -13.279F, 9.0F, 13.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(240, 213).addBox(-6.0F, -11.779F, -11.5F, 12.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(0, 213).addBox(-1.5F, -9.823F, 11.0F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(40, 222).addBox(-1.0F, -6.823F, 15.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, -0.0768F, 0.0F, 0.0F));

		PartDefinition neck2 = neck1.addOrReplaceChild("neck2", CubeListBuilder.create().texOffs(218, 110).addBox(-8.0F, -14.076F, -3.5F, 16.0F, 15.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(116, 0).addBox(-3.5F, -14.076F, -8.0F, 7.0F, 15.0F, 16.0F, new CubeDeformation(0.0F))
		.texOffs(406, 0).addBox(-6.0F, -14.076F, -7.0F, 12.0F, 15.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(168, 33).addBox(-7.0F, -14.076F, -6.0F, 14.0F, 15.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(300, 171).addBox(-10.0F, -5.788F, -4.5F, 20.0F, 5.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(44, 61).addBox(-4.5F, -5.788F, -10.0F, 9.0F, 5.0F, 20.0F, new CubeDeformation(0.0F))
		.texOffs(0, 87).addBox(-7.0F, -5.788F, -9.0F, 14.0F, 5.0F, 18.0F, new CubeDeformation(0.0F))
		.texOffs(446, 132).addBox(-9.0F, -5.788F, -7.0F, 18.0F, 5.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(244, 202).addBox(-6.0F, -6.788F, 8.5F, 12.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(268, 213).addBox(-5.5F, -5.288F, -11.0F, 11.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(358, 171).addBox(-10.0F, -12.365F, -4.5F, 20.0F, 5.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(102, 61).addBox(-4.5F, -12.365F, -10.0F, 9.0F, 5.0F, 20.0F, new CubeDeformation(0.0F))
		.texOffs(64, 87).addBox(-7.0F, -12.365F, -9.0F, 14.0F, 5.0F, 18.0F, new CubeDeformation(0.0F))
		.texOffs(0, 152).addBox(-9.0F, -12.365F, -7.0F, 18.0F, 5.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(274, 202).addBox(-6.0F, -13.365F, 8.5F, 12.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(294, 213).addBox(-5.5F, -11.865F, -11.0F, 11.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(16, 213).addBox(-1.5F, -9.892F, 10.5F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(50, 222).addBox(-1.0F, -6.892F, 14.5F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -13.038F, 0.0F, -0.0759F, 0.0F, 0.0F));

		PartDefinition neck3 = neck2.addOrReplaceChild("neck3", CubeListBuilder.create().texOffs(264, 110).addBox(-7.5F, -14.019F, -3.5F, 15.0F, 15.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(290, 0).addBox(-3.5F, -14.019F, -7.5F, 7.0F, 15.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(458, 0).addBox(-5.5F, -14.019F, -6.5F, 11.0F, 15.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(458, 33).addBox(-6.5F, -14.019F, -5.5F, 13.0F, 15.0F, 11.0F, new CubeDeformation(0.0F))
		.texOffs(416, 171).addBox(-9.5F, -5.76F, -4.5F, 19.0F, 5.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(200, 61).addBox(-4.5F, -5.76F, -9.5F, 9.0F, 5.0F, 19.0F, new CubeDeformation(0.0F))
		.texOffs(402, 87).addBox(-7.0F, -5.76F, -8.5F, 14.0F, 5.0F, 17.0F, new CubeDeformation(0.0F))
		.texOffs(64, 152).addBox(-8.5F, -5.76F, -7.0F, 17.0F, 5.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(304, 202).addBox(-5.5F, -6.76F, 8.0F, 11.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(320, 213).addBox(-5.0F, -5.26F, -10.5F, 10.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(0, 188).addBox(-9.5F, -12.279F, -4.5F, 19.0F, 5.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(256, 61).addBox(-4.5F, -12.279F, -9.5F, 9.0F, 5.0F, 19.0F, new CubeDeformation(0.0F))
		.texOffs(0, 110).addBox(-7.0F, -12.279F, -8.5F, 14.0F, 5.0F, 17.0F, new CubeDeformation(0.0F))
		.texOffs(126, 152).addBox(-8.5F, -12.279F, -7.0F, 17.0F, 5.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(332, 202).addBox(-5.5F, -13.279F, 8.0F, 11.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(344, 213).addBox(-5.0F, -11.779F, -10.5F, 10.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(32, 213).addBox(-1.5F, -9.823F, 10.0F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(60, 222).addBox(-1.0F, -6.823F, 14.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -13.153F, 0.0F, 0.2293F, 0.0F, 0.0F));

		PartDefinition neck4 = neck3.addOrReplaceChild("neck4", CubeListBuilder.create().texOffs(368, 132).addBox(-7.0F, -13.185F, -3.0F, 14.0F, 14.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(0, 33).addBox(-3.0F, -13.185F, -7.0F, 6.0F, 14.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(0, 61).addBox(-5.0F, -13.185F, -6.0F, 10.0F, 14.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(312, 61).addBox(-6.0F, -13.185F, -5.0F, 12.0F, 14.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(132, 188).addBox(-9.0F, -5.592F, -4.0F, 18.0F, 5.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(128, 87).addBox(-4.0F, -5.592F, -9.0F, 8.0F, 5.0F, 18.0F, new CubeDeformation(0.0F))
		.texOffs(384, 110).addBox(-6.5F, -5.592F, -8.0F, 13.0F, 5.0F, 16.0F, new CubeDeformation(0.0F))
		.texOffs(188, 152).addBox(-8.0F, -5.592F, -6.5F, 16.0F, 5.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(386, 202).addBox(-5.0F, -6.592F, 7.5F, 10.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(368, 213).addBox(-4.5F, -5.092F, -10.0F, 9.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(184, 188).addBox(-9.0F, -11.777F, -4.0F, 18.0F, 5.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(180, 87).addBox(-4.0F, -11.777F, -9.0F, 8.0F, 5.0F, 18.0F, new CubeDeformation(0.0F))
		.texOffs(442, 110).addBox(-6.5F, -11.777F, -8.0F, 13.0F, 5.0F, 16.0F, new CubeDeformation(0.0F))
		.texOffs(246, 152).addBox(-8.0F, -11.777F, -6.5F, 16.0F, 5.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(412, 202).addBox(-5.0F, -12.777F, 7.5F, 10.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(390, 213).addBox(-4.5F, -11.277F, -10.0F, 9.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(48, 213).addBox(-1.5F, -9.422F, 9.5F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(70, 222).addBox(-1.0F, -6.422F, 13.5F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -13.038F, 0.0F, 0.1682F, 0.0F, 0.0F));

		CubeListBuilder segment = CubeListBuilder.create().texOffs(408, 132).addBox(-6.5F, -13.042F, -3.0F, 13.0F, 14.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(220, 33).addBox(-3.0F, -13.042F, -6.5F, 6.0F, 14.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(160, 61).addBox(-4.5F, -13.042F, -5.5F, 9.0F, 14.0F, 11.0F, new CubeDeformation(0.0F))
		.texOffs(282, 87).addBox(-5.5F, -13.042F, -4.5F, 11.0F, 14.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(236, 188).addBox(-8.5F, -5.521F, -4.0F, 17.0F, 5.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(118, 110).addBox(-4.0F, -5.521F, -8.5F, 8.0F, 5.0F, 17.0F, new CubeDeformation(0.0F))
		.texOffs(260, 132).addBox(-6.0F, -5.521F, -7.5F, 12.0F, 5.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(366, 152).addBox(-7.5F, -5.521F, -6.0F, 15.0F, 5.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(438, 202).addBox(-4.5F, -6.521F, 7.0F, 9.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(412, 213).addBox(-4.0F, -5.021F, -9.5F, 8.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(286, 188).addBox(-8.5F, -11.562F, -4.0F, 17.0F, 5.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(168, 110).addBox(-4.0F, -11.562F, -8.5F, 8.0F, 5.0F, 17.0F, new CubeDeformation(0.0F))
		.texOffs(314, 132).addBox(-6.0F, -11.562F, -7.5F, 12.0F, 5.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(420, 152).addBox(-7.5F, -11.562F, -6.0F, 15.0F, 5.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(462, 202).addBox(-4.5F, -12.562F, 7.0F, 9.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(432, 213).addBox(-4.0F, -11.062F, -9.5F, 8.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(64, 213).addBox(-1.5F, -9.25F, 9.0F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(80, 222).addBox(-1.0F, -6.25F, 13.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F));

		PartDefinition neck5 = neck4.addOrReplaceChild("neck5", segment, PartPose.offsetAndRotation(0.0F, -12.369F, 0.0F, 0.1817F, 0.0F, 0.0F));

		PartDefinition head = neck5.addOrReplaceChild("head", CubeListBuilder.create().texOffs(132, 132).addBox(-11.5F, -8.0F, -5.0F, 23.0F, 10.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-5.0F, -8.0F, -11.5F, 10.0F, 10.0F, 23.0F, new CubeDeformation(0.0F))
		.texOffs(162, 0).addBox(-8.5F, -8.0F, -10.0F, 17.0F, 10.0F, 20.0F, new CubeDeformation(0.0F))
		.texOffs(40, 33).addBox(-10.0F, -8.0F, -8.5F, 20.0F, 10.0F, 17.0F, new CubeDeformation(0.0F))
		.texOffs(68, 171).addBox(-12.5F, -11.0F, -5.5F, 25.0F, 4.0F, 11.0F, new CubeDeformation(0.0F))
		.texOffs(334, 0).addBox(-5.5F, -11.0F, -12.5F, 11.0F, 4.0F, 25.0F, new CubeDeformation(0.0F))
		.texOffs(258, 33).addBox(-9.0F, -11.0F, -11.0F, 18.0F, 4.0F, 22.0F, new CubeDeformation(0.0F))
		.texOffs(322, 87).addBox(-11.0F, -11.0F, -9.0F, 22.0F, 4.0F, 18.0F, new CubeDeformation(0.0F))
		.texOffs(380, 188).addBox(-9.5F, -13.0F, -4.5F, 19.0F, 3.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(62, 110).addBox(-4.5F, -13.0F, -9.5F, 9.0F, 3.0F, 19.0F, new CubeDeformation(0.0F))
		.texOffs(198, 132).addBox(-7.0F, -13.0F, -8.5F, 14.0F, 3.0F, 17.0F, new CubeDeformation(0.0F))
		.texOffs(304, 152).addBox(-8.5F, -13.0F, -7.0F, 17.0F, 3.0F, 14.0F, new CubeDeformation(0.0F))
		.texOffs(152, 213).addBox(-6.5F, -13.5F, -3.0F, 13.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(94, 188).addBox(-3.0F, -13.5F, -6.5F, 6.0F, 1.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(436, 188).addBox(-4.5F, -13.5F, -5.5F, 9.0F, 1.0F, 11.0F, new CubeDeformation(0.0F))
		.texOffs(30, 202).addBox(-5.5F, -13.5F, -4.5F, 11.0F, 1.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(490, 213).addBox(-8.228F, -16.5F, 1.349F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(90, 222).addBox(-5.467F, -16.0F, 5.149F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(498, 213).addBox(-1.0F, -16.5F, 6.6F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(98, 222).addBox(3.467F, -16.0F, 5.149F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(0, 222).addBox(6.228F, -16.5F, 1.349F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(106, 222).addBox(6.228F, -16.0F, -3.349F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(8, 222).addBox(3.467F, -16.5F, -7.149F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(114, 222).addBox(-1.0F, -16.0F, -8.6F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(16, 222).addBox(-5.467F, -16.5F, -7.149F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(122, 222).addBox(-8.228F, -16.0F, -3.349F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(30, 171).addBox(-7.5F, -10.0F, 9.5F, 15.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(104, 202).addBox(6.0F, -5.0F, 12.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(108, 213).addBox(7.46F, 0.0F, 15.0F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(120, 202).addBox(-2.0F, -5.0F, 12.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(120, 213).addBox(-1.5F, 0.0F, 15.0F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(144, 213).addBox(-1.0F, 5.0F, 18.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(136, 202).addBox(-10.0F, -5.0F, 12.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(132, 213).addBox(-10.46F, 0.0F, 15.0F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(470, 213).addBox(10.8F, -3.5F, -4.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(146, 222).addBox(10.8F, -7.0F, -5.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(480, 213).addBox(-12.8F, -3.5F, -4.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(154, 222).addBox(-12.8F, -7.0F, -5.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -12.083F, 0.0F, 0.7952F, 0.0F, 0.0F));

		PartDefinition jaw_left = head.addOrReplaceChild("jaw_left", CubeListBuilder.create().texOffs(308, 110).addBox(-1.0F, -7.5F, -6.5F, 6.0F, 9.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(140, 171).addBox(4.5F, -6.0F, -4.5F, 1.0F, 6.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(474, 152).addBox(0.0F, -13.5F, -5.0F, 5.0F, 7.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(152, 202).addBox(4.5F, -12.0F, -3.0F, 1.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(336, 188).addBox(-1.5F, -18.5F, -3.5F, 4.0F, 6.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(24, 222).addBox(2.0F, -17.0F, -1.5F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(80, 213).addBox(-4.0F, -22.0F, -2.0F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(162, 222).addBox(-1.5F, -20.5F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(174, 222).addBox(-3.0F, -5.0F, -3.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(182, 222).addBox(-3.0F, -5.0F, 2.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(190, 222).addBox(-2.5F, -9.0F, -3.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(198, 222).addBox(-2.5F, -9.0F, 2.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(206, 222).addBox(-2.5F, -13.0F, -3.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(214, 222).addBox(-2.5F, -13.0F, 2.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(222, 222).addBox(-4.0F, -17.5F, -3.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(230, 222).addBox(-4.0F, -17.5F, 2.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(130, 222).addBox(-5.5F, -23.5F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(10.0F, -8.0F, -1.0F));

		PartDefinition jaw_right = head.addOrReplaceChild("jaw_right", CubeListBuilder.create().texOffs(346, 110).addBox(-5.0F, -7.5F, -6.5F, 6.0F, 9.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(160, 171).addBox(-5.5F, -6.0F, -4.5F, 1.0F, 6.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(0, 171).addBox(-5.0F, -13.5F, -5.0F, 5.0F, 7.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(166, 202).addBox(-5.5F, -12.0F, -3.0F, 1.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(358, 188).addBox(-2.5F, -18.5F, -3.5F, 4.0F, 6.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(32, 222).addBox(-3.0F, -17.0F, -1.5F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(94, 213).addBox(1.0F, -22.0F, -2.0F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(168, 222).addBox(0.5F, -20.5F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(238, 222).addBox(0.0F, -5.0F, -3.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(246, 222).addBox(0.0F, -5.0F, 2.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(254, 222).addBox(-0.5F, -9.0F, -3.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(262, 222).addBox(-0.5F, -9.0F, 2.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(270, 222).addBox(-0.5F, -13.0F, -3.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(278, 222).addBox(-0.5F, -13.0F, 2.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(286, 222).addBox(1.0F, -17.5F, -3.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(294, 222).addBox(1.0F, -17.5F, 2.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(138, 222).addBox(3.5F, -23.5F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-10.0F, -8.0F, -1.0F));

		// the tail: ever smaller copies of the last neck segment, hanging below the first one
		PartDefinition tail = neck1;
		for (int i = 1; i <= TAIL; i++)
			tail = tail.addOrReplaceChild("tail" + i, segment, PartPose.offset(0.0F, 13.0F * TAIL_TAPER, 0.0F).scaled(TAIL_TAPER));

		return LayerDefinition.create(meshdefinition, 512, 256);
	}

	@Override
	public void setupAnim(SandwormRenderState state) {
		super.setupAnim(state);
		float ticks = state.phaseTicks;
		float sink = 0;
		switch (state.phase) {
			case SandwormEntity.EMERGE -> this.emerge.apply((long) (Math.min(ticks / SandwormEntity.EMERGE_TICKS, 1) * 1600), 1.0f);
			case SandwormEntity.BITE -> strike(ticks);
			case SandwormEntity.SINK -> sink = Mth.clamp(ticks / SandwormEntity.SINK_TICKS, 0, 1);
			case SandwormEntity.LEAP -> fly(state.leapBend, ticks);
			default -> this.idle.apply((long) (state.ageInTicks * 50), 1.0f);
		}
		if (state.dying > 0)
			sink = Mth.clamp(state.dying / SandwormEntity.DEATH_TICKS, 0, 1);
		if (sink > 0)
			this.necks[0].y += DEPTH * sink * sink;
		this.base.visible = state.phase != SandwormEntity.BURIED && state.phase != SandwormEntity.TUNNEL && sink < 1;
		// underground except in the air
		this.tail[0].visible = state.phase == SandwormEntity.LEAP;
		// no sand mound around it while it is in the air
		this.base.skipDraw = state.phase == SandwormEntity.LEAP;
	}

	/** Rears back, slams its head into the ground in front of it and pulls up again. */
	private void strike(float ticks) {
		float k;
		if (ticks < 8)
			k = -Mth.sin(ticks / 8 * Mth.HALF_PI);
		else if (ticks < 11)
			k = -1 + 2 * (ticks - 8) / 3;
		else if (ticks < 16)
			k = 1;
		else
			k = Mth.clamp((SandwormEntity.BITE_TICKS - ticks) / 6, 0, 1);
		float bend = k * (k > 0 ? 22 : 7) * Mth.DEG_TO_RAD;
		for (ModelPart neck : this.necks)
			neck.xRot += bend;
		if (k > 0)
			this.head.xRot -= k * 85 * Mth.DEG_TO_RAD;
		jaws(ticks < 10 ? 60 * Math.min(1, ticks / 6) : ticks < 16 ? -10 : 0);
	}

	/** Stretched out along the leap, the body curving after the head. */
	private void fly(float bend, float ticks) {
		float total = bend * Mth.DEG_TO_RAD;
		this.necks[0].xRot += -total * 0.4f;
		for (int i = 1; i < this.necks.length; i++)
			this.necks[i].xRot += total * 0.2f;
		this.head.xRot += total * 0.1f - 0.8f;
		for (int i = 0; i < TAIL; i++)
			this.tail[i].xRot += -total * 0.08f + Mth.sin(ticks * 0.6f - i * 0.8f) * 0.09f;
		jaws(ticks < SandwormEntity.LEAP_ARC - 2 ? 55 * Math.min(1, ticks / 5) : Math.max(-10, 55 - (ticks - SandwormEntity.LEAP_ARC + 2) * 25));
	}

	private void jaws(float degrees) {
		for (ModelPart jaw : new ModelPart[]{this.jawLeft, this.jawRight})
			jaw.zRot += Math.signum(jaw.x) * degrees * Mth.DEG_TO_RAD;
	}
}
