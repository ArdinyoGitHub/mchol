package net.mcreator.mchol.portal;

import org.jspecify.annotations.Nullable;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;

import net.mcreator.mchol.McholMod;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;

/**
 * The purple wormhole. The opening is a flat grid, but every grid point looks up where the line from the camera through it would
 * hit the wall of a tunnel behind the portal, so the tunnel has real depth and parallax from every angle.
 * Only vanilla render types are used (no own shader), which keeps it working with Iris shader packs.
 */
public class BH9KPortalRenderer implements BlockEntityRenderer<BH9KPortalBlockEntity, BH9KPortalRenderer.State> {
	private static final Identifier BASE = texture("wormhole_base");
	private static final Identifier STREAKS = texture("wormhole_streaks");
	private static final Identifier SPARKS = texture("wormhole_sparks");
	private static final Identifier RIM = texture("wormhole_rim");
	private static final int RIM_COLUMNS = 6;
	private static final int RIM_ROWS = 4;

	private static final float HALF_WIDTH = 1F;
	private static final float BOTTOM = 1 / 16F;
	private static final float TOP = 3F;
	private static final float CENTER_Y = (BOTTOM + TOP) / 2;
	private static final float HALF_HEIGHT = (TOP - BOTTOM) / 2;
	/** Tunnel radii: the ellipse through the corners of the opening. */
	private static final float RADIUS_X = HALF_WIDTH * Mth.SQRT_OF_TWO;
	private static final float RADIUS_Y = HALF_HEIGHT * Mth.SQRT_OF_TWO;
	private static final float MAX_DEPTH = 80F;
	private static final int FULL_BRIGHT = 15728880;

	public static class State extends BlockEntityRenderState {
		public Direction facing = Direction.NORTH;
		/** Camera relative to the centre of the opening: along the viewer's right, up, and distance in front of the plane. */
		public float cameraRight, cameraUp, cameraDistance;
		/** Side of the portal the camera is on. */
		public Direction side = Direction.NORTH;
		public float time;
	}

	@EventBusSubscriber(value = Dist.CLIENT)
	public static class Registration {
		@SubscribeEvent
		public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
			event.registerBlockEntityRenderer(BH9KPortal.BLOCK_ENTITY.get(), BH9KPortalRenderer::new);
		}
	}

	public BH9KPortalRenderer(BlockEntityRendererProvider.Context context) {
	}

	private static Identifier texture(String name) {
		return Identifier.fromNamespaceAndPath(McholMod.MODID, "textures/portal/" + name + ".png");
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public AABB getRenderBoundingBox(BH9KPortalBlockEntity portal) {
		BlockPos pos = portal.getBlockPos();
		return AABB.encapsulatingFullBlocks(pos, pos.relative(portal.getBlockState().getValue(BH9KPortalBlock.FACING).getClockWise()).above(2));
	}

	@Override
	public int getViewDistance() {
		return 128;
	}

	@Override
	public void extractRenderState(BH9KPortalBlockEntity portal, State state, float partialTicks, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(portal, state, partialTicks, camera, breakProgress);
		state.facing = portal.getBlockState().getValue(BH9KPortalBlock.FACING);
		Direction across = state.facing.getClockWise();
		BlockPos pos = portal.getBlockPos();
		double x = camera.x - (pos.getX() + 0.5 + across.getStepX() * 0.5);
		double y = camera.y - (pos.getY() + CENTER_Y);
		double z = camera.z - (pos.getZ() + 0.5 + across.getStepZ() * 0.5);
		double front = x * state.facing.getStepX() + z * state.facing.getStepZ();
		state.side = front >= 0 ? state.facing : state.facing.getOpposite();
		Direction right = state.side.getCounterClockWise();
		state.cameraRight = (float) (x * right.getStepX() + z * right.getStepZ());
		state.cameraUp = (float) y;
		state.cameraDistance = Math.max((float) Math.abs(front), 0.05F);
		state.time = portal.getLevel() == null ? 0 : (portal.getLevel().getGameTime() % 72000L + partialTicks) / 20F;
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		boolean near = state.cameraDistance * state.cameraDistance + state.cameraRight * state.cameraRight < 40 * 40;
		int columns = near ? 20 : 8;
		int rows = near ? 30 : 12;
		// dark opaque back plate first: it writes depth, the glowing layers do not
		collector.order(0).submitCustomGeometry(poseStack, RenderTypes.entitySolid(BASE), (pose, buffer) -> {
			corner(state, pose, buffer, 0F, -1, -1, 0, 1, 0xFFFFFFFF);
			corner(state, pose, buffer, 0F, 1, -1, 1, 1, 0xFFFFFFFF);
			corner(state, pose, buffer, 0F, 1, 1, 1, 0, 0xFFFFFFFF);
			corner(state, pose, buffer, 0F, -1, 1, 0, 0, 0xFFFFFFFF);
		});
		collector.order(1).submitCustomGeometry(poseStack, RenderTypes.eyes(STREAKS), (pose, buffer) -> tunnel(state, pose, buffer, 0.01F, columns, rows, 1, 0.42F, 0.30F, 0.10F, 0.16F, 0.20F));
		collector.order(2).submitCustomGeometry(poseStack, RenderTypes.eyes(SPARKS), (pose, buffer) -> tunnel(state, pose, buffer, 0.02F, columns, rows, 1, 0.50F, 0.62F, -0.06F, 0.10F, 0.12F));
		collector.order(3).submitCustomGeometry(poseStack, RenderTypes.eyes(RIM), (pose, buffer) -> {
			int frame = (int) (state.time * 12F) % (RIM_COLUMNS * RIM_ROWS);
			float u = (frame % RIM_COLUMNS) / (float) RIM_COLUMNS;
			float v = (frame / RIM_COLUMNS) / (float) RIM_ROWS;
			float du = 1F / RIM_COLUMNS;
			float dv = 1F / RIM_ROWS;
			corner(state, pose, buffer, 0.03F, -1, -1, u, v + dv, 0xFFFFFFFF);
			corner(state, pose, buffer, 0.03F, 1, -1, u + du, v + dv, 0xFFFFFFFF);
			corner(state, pose, buffer, 0.03F, 1, 1, u + du, v, 0xFFFFFFFF);
			corner(state, pose, buffer, 0.03F, -1, 1, u, v, 0xFFFFFFFF);
		});
	}

	/**
	 * @param repeats how often the texture wraps around the tunnel
	 * @param stretch texture length per unit of log depth
	 * @param speed   flow towards the viewer
	 * @param spin    rotation of the whole tunnel
	 * @param twist   extra rotation with depth
	 * @param fade    how fast the walls disappear into the dark
	 */
	private static void tunnel(State state, PoseStack.Pose pose, VertexConsumer buffer, float offset, int columns, int rows, int repeats, float stretch, float speed, float spin, float twist, float fade) {
		int stride = columns + 1;
		float[] us = new float[stride * (rows + 1)];
		float[] vs = new float[us.length];
		int[] colors = new int[us.length];
		for (int row = 0; row <= rows; row++)
			for (int column = 0; column <= columns; column++) {
				float px = (column * 2F / columns - 1F) * HALF_WIDTH;
				float py = (row * 2F / rows - 1F) * HALF_HEIGHT;
				// direction of the view ray per block of depth, everything scaled so the tunnel wall is the unit circle
				float dx = (px - state.cameraRight) / state.cameraDistance / RADIUS_X;
				float dy = (py - state.cameraUp) / state.cameraDistance / RADIUS_Y;
				float x = px / RADIUS_X;
				float y = py / RADIUS_Y;
				float depth = wallDepth(x, y, dx, dy);
				// the tunnel bends: shift its centre with depth and look the wall up again
				float bend = 0.55F * depth / (depth + 7F);
				float centerX = Mth.sin(state.time * 0.5F + depth * 0.10F) * bend;
				float centerY = Mth.cos(state.time * 0.37F + depth * 0.08F) * bend * 0.7F;
				depth = wallDepth(x - centerX, y - centerY, dx, dy);
				float hitX = x - centerX + dx * depth;
				float hitY = y - centerY + dy * depth;
				float logDepth = (float) Math.log(1F + depth);
				int i = row * stride + column;
				us[i] = (float) (Mth.atan2(hitY, hitX) / (Math.PI * 2)) + twist * logDepth + spin * state.time;
				vs[i] = stretch * logDepth + speed * state.time;
				int alpha = Mth.clamp((int) (255 * Math.exp(-depth * fade * 0.6F)), 0, 255);
				colors[i] = alpha << 24 | 0xFFFFFF;
			}
		for (int row = 0; row < rows; row++)
			for (int column = 0; column < columns; column++) {
				int a = row * stride + column;
				int[] corners = {a, a + 1, a + 1 + stride, a + stride};
				float u0 = us[a];
				for (int k = 0; k < 4; k++) {
					int i = corners[k];
					float u = us[i];
					u -= Math.round(u - u0); // stay on the same side of the seam where the angle wraps
					float px = (k == 1 || k == 2 ? column + 1 : column) * 2F / columns - 1F;
					float py = (k >= 2 ? row + 1 : row) * 2F / rows - 1F;
					corner(state, pose, buffer, offset, px, py, u * repeats, vs[i], colors[i]);
				}
			}
	}

	/** Distance along the ray (x, y) + t * (dx, dy) until it leaves the unit circle. */
	private static float wallDepth(float x, float y, float dx, float dy) {
		float a = dx * dx + dy * dy;
		float c = x * x + y * y - 1F;
		if (c >= 0)
			return 0F;
		if (a < 1.0E-6F)
			return MAX_DEPTH;
		float b = x * dx + y * dy;
		return Math.min((float) (-b + Math.sqrt(b * b - a * c)) / a, MAX_DEPTH);
	}

	/** One vertex of the opening; px and py go from -1 to 1 as seen by the viewer, so the order (-,-) (+,-) (+,+) (-,+) faces them. */
	private static void corner(State state, PoseStack.Pose pose, VertexConsumer buffer, float offset, float px, float py, float u, float v, int color) {
		Direction across = state.facing.getClockWise();
		Direction right = state.side.getCounterClockWise();
		float x = 0.5F + across.getStepX() * 0.5F + right.getStepX() * px * HALF_WIDTH + state.side.getStepX() * offset;
		float y = CENTER_Y + py * HALF_HEIGHT;
		float z = 0.5F + across.getStepZ() * 0.5F + right.getStepZ() * px * HALF_WIDTH + state.side.getStepZ() * offset;
		buffer.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, 0F, 1F, 0F);
	}
}
