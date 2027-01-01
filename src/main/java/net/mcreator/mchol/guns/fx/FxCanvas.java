package net.mcreator.mchol.guns.fx;

import org.joml.Vector3f;
import org.joml.Quaternionf;

import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;

import net.mcreator.mchol.McholMod;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;

/**
 * Drawing tools for the gun effects: glowing sprites, ribbons and spheres from one atlas (tools/gun_fx_assets.py), all in one vanilla
 * render type, so there is a single draw call and Iris shader packs treat it as a glowing surface.
 */
public class FxCanvas {
	private static final Identifier ATLAS = Identifier.fromNamespaceAndPath(McholMod.MODID, "textures/fx/gun_fx.png");

	public static final int GLOW = 0, STAR = 1, RING = 2, STREAK = 3, BLOB = 4, SHINE = 5, SHARD = 6, BOLT = 7, SPLAT = 8, DECAL = 16, SPARK = 18, PUFF = 19, DROP = 20, BUBBLE = 21, SCORCH = 22, SOLID = 23;
	/** 128 px cells. */
	public static final int SPIRAL = 100, FILM = 101, CLOUD = 102, PORTAL = 103, HYPNO = 104;

	private static final int FULL_BRIGHT = 15728880;

	private final PoseStack.Pose pose;
	private final VertexConsumer buffer;
	/** World position of the pose's origin, and of the camera. */
	private final double ox, oy, oz;
	public final Vec3 camera;
	public final Vec3 right, up;

	public FxCanvas(PoseStack.Pose pose, VertexConsumer buffer, Vec3 origin, Vec3 camera, Quaternionf orientation) {
		this.pose = pose;
		this.buffer = buffer;
		this.ox = origin.x;
		this.oy = origin.y;
		this.oz = origin.z;
		this.camera = camera;
		this.right = new Vec3(orientation.transform(new Vector3f(1, 0, 0)));
		this.up = new Vec3(orientation.transform(new Vector3f(0, 1, 0)));
	}

	public static RenderType renderType() {
		return RenderTypes.eyes(ATLAS);
	}

	public static int alpha(int rgb, float alpha) {
		return Mth.clamp((int) (alpha * 255), 0, 255) << 24 | rgb & 0xFFFFFF;
	}

	public static int mix(int a, int b, float t) {
		t = Mth.clamp(t, 0, 1);
		int r = (int) Mth.lerp(t, a >> 16 & 255, b >> 16 & 255), g = (int) Mth.lerp(t, a >> 8 & 255, b >> 8 & 255), bl = (int) Mth.lerp(t, a & 255, b & 255);
		return r << 16 | g << 8 | bl;
	}

	/** Repeatable random number 0..1, so an effect looks the same in every frame without storing anything. */
	public static float rnd(int seed, int index) {
		int h = seed * 0x9E3779B1 + index * 0x85EBCA6B;
		h = (h ^ h >>> 15) * 0x2C1B3C6D;
		h = (h ^ h >>> 12) * 0x297A2D39;
		return ((h ^ h >>> 15) & 0xFFFFFF) / (float) 0x1000000;
	}

	/** Random direction on the unit sphere. */
	public static Vec3 rndDir(int seed, int index) {
		float y = rnd(seed, index * 2) * 2 - 1, a = rnd(seed, index * 2 + 1) * Mth.TWO_PI, r = Mth.sqrt(1 - y * y);
		return new Vec3(r * Mth.cos(a), y, r * Mth.sin(a));
	}

	/** Any vector at a right angle to n. */
	public static Vec3 side(Vec3 n) {
		Vec3 s = Math.abs(n.y) > 0.95 ? n.cross(new Vec3(1, 0, 0)) : n.cross(new Vec3(0, 1, 0));
		return s.normalize();
	}

	private void vertex(Vec3 p, float u, float v, int argb) {
		buffer.addVertex(pose, (float) (p.x - ox), (float) (p.y - oy), (float) (p.z - oz)).setColor(argb).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, 0F, 1F, 0F);
	}

	/** Quad with the corners bottom left, bottom right, top right, top left of the sprite. Always turned so the camera sees its front. */
	public void quad(int cell, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int ca, int cb, int cc, int cd) {
		if (((ca | cb | cc | cd) >>> 24) == 0)
			return;
		float size, u0, v0;
		if (cell >= 100) {
			size = 128 / 512F;
			u0 = (cell - 100) % 4 * size;
			v0 = 0.5F + (cell - 100) / 4 * size;
		} else {
			size = 64 / 512F;
			u0 = cell % 8 * size;
			v0 = cell / 8 * size;
		}
		float inset = 0.6F / 512F, u1 = u0 + size - inset, v1 = v0 + size - inset;
		u0 += inset;
		v0 += inset;
		quad(a, b, c, d, u0, v0, u1, v1, ca, cb, cc, cd);
	}

	private void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, float u0, float v0, float u1, float v1, int ca, int cb, int cc, int cd) {
		boolean front = c.subtract(a).cross(d.subtract(b)).dot(camera.subtract(a)) >= 0;
		if (front) {
			vertex(a, u0, v1, ca);
			vertex(b, u1, v1, cb);
			vertex(c, u1, v0, cc);
			vertex(d, u0, v0, cd);
		} else {
			vertex(d, u0, v0, cd);
			vertex(c, u1, v0, cc);
			vertex(b, u1, v1, cb);
			vertex(a, u0, v1, ca);
		}
	}

	/** Sprite facing the camera. size = half width; lift = blocks towards the camera, to put layers on top of each other. */
	public void sprite(int cell, Vec3 pos, float size, float rotation, float lift, int argb) {
		sprite(cell, pos, size, size, rotation, lift, argb);
	}

	public void sprite(int cell, Vec3 pos, float width, float height, float rotation, float lift, int argb) {
		if (lift != 0) {
			Vec3 to = camera.subtract(pos);
			double distance = to.length();
			if (distance > 0.01)
				pos = pos.add(to.scale(Math.min(lift, distance * 0.5) / distance));
		}
		float cos = Mth.cos(rotation), sin = Mth.sin(rotation);
		plane(cell, pos, right.scale(cos).add(up.scale(sin)).scale(width), up.scale(cos).subtract(right.scale(sin)).scale(height), argb);
	}

	/** Sprite in any plane, x and y are the half axes. */
	public void plane(int cell, Vec3 pos, Vec3 x, Vec3 y, int argb) {
		quad(cell, pos.subtract(x).subtract(y), pos.add(x).subtract(y), pos.add(x).add(y), pos.subtract(x).add(y), argb, argb, argb, argb);
	}

	/** Sprite lying on a surface with the given normal. */
	public void flat(int cell, Vec3 pos, Vec3 normal, float size, float rotation, int argb) {
		Vec3 s = side(normal), t = normal.cross(s);
		float cos = Mth.cos(rotation) * size, sin = Mth.sin(rotation) * size;
		plane(cell, pos, s.scale(cos).add(t.scale(sin)), t.scale(cos).subtract(s.scale(sin)), argb);
	}

	/** Ribbon from a (left end of the sprite) to b (right end) that turns around its axis to face the camera. */
	public void ribbon(int cell, Vec3 a, Vec3 b, float widthA, float widthB, int colorA, int colorB) {
		Vec3 axis = b.subtract(a);
		Vec3 w = axis.cross(camera.subtract(a.add(b).scale(0.5)));
		double length = w.length();
		if (length < 1.0E-6)
			return;
		w = w.scale(1 / length);
		Vec3 wa = w.scale(widthA), wb = w.scale(widthB);
		quad(cell, a.subtract(wa), b.subtract(wb), b.add(wb), a.add(wa), colorA, colorB, colorB, colorA);
	}

	/** Ribbon through many points whose pieces share their corners, so bends have no gaps. Alpha falls from alpha to alpha * (1 - fade). */
	public void strip(int cell, Vec3[] points, float width, int rgb, float alpha, float fade) {
		int n = points.length - 1;
		Vec3[] sides = new Vec3[n];
		for (int i = 0; i < n; i++) {
			Vec3 w = points[i + 1].subtract(points[i]).cross(camera.subtract(points[i].add(points[i + 1]).scale(0.5)));
			sides[i] = w.lengthSqr() < 1.0E-12 ? up : w.normalize();
			if (i > 0 && sides[i].dot(sides[i - 1]) < -0.5)
				sides[i] = sides[i].scale(-1);
		}
		Vec3 before = sides[0].scale(width);
		int colorBefore = alpha(rgb, alpha);
		for (int i = 0; i < n; i++) {
			Vec3 after = sides[i];
			if (i < n - 1) {
				Vec3 sum = sides[i].add(sides[i + 1]);
				if (sum.lengthSqr() > 0.05) {
					sum = sum.normalize();
					after = sum.scale(Math.min(1.8, 1 / Math.max(0.3, sum.dot(sides[i])))); // keeps the width in bends
				}
			}
			after = after.scale(width);
			int colorAfter = alpha(rgb, alpha * (1 - fade * (i + 1) / n));
			quad(cell, points[i].subtract(before), points[i + 1].subtract(after), points[i + 1].add(after), points[i].add(before), colorBefore, colorAfter, colorAfter, colorBefore);
			before = after;
			colorBefore = colorAfter;
		}
	}

	public interface SphereColor {
		/** @param normal point on the unit sphere, @param rim 0 in the middle of the sphere as seen by the camera, 1 at its outline */
		int at(Vec3 normal, float rim);
	}

	public void sphere(int cell, Vec3 center, float radius, int segments, int rings, float spin, SphereColor color) {
		Vec3[][] points = new Vec3[rings + 1][segments + 1];
		int[][] colors = new int[rings + 1][segments + 1];
		for (int i = 0; i <= rings; i++) {
			float polar = Mth.PI * i / rings - Mth.HALF_PI, y = Mth.sin(polar), r = Mth.cos(polar);
			for (int j = 0; j <= segments; j++) {
				float a = Mth.TWO_PI * j / segments + spin;
				Vec3 n = new Vec3(r * Mth.cos(a), y, r * Mth.sin(a));
				Vec3 p = center.add(n.scale(radius));
				Vec3 view = camera.subtract(p).normalize();
				points[i][j] = p;
				colors[i][j] = color.at(n, 1 - (float) Math.abs(view.dot(n)));
			}
		}
		// the texture covers the sphere 4 x 2 times, mirrored so the borders match
		for (int i = 0; i < rings; i++)
			for (int j = 0; j < segments; j++) {
				if (((colors[i][j] | colors[i][j + 1] | colors[i + 1][j] | colors[i + 1][j + 1]) >>> 24) == 0)
					continue;
				float s = 128 / 512F, u = (cell - 100) % 4 * s, v = 0.5F + (cell - 100) / 4 * s, in = 1 / 512F;
				float u0 = u + in + (s - 2 * in) * fold(j * 4F / segments), u1 = u + in + (s - 2 * in) * fold((j + 1) * 4F / segments);
				float v0 = v + in + (s - 2 * in) * fold((i + 1) * 2F / rings), v1 = v + in + (s - 2 * in) * fold(i * 2F / rings);
				quad(points[i][j], points[i][j + 1], points[i + 1][j + 1], points[i + 1][j], u0, v0, u1, v1, colors[i][j], colors[i][j + 1], colors[i + 1][j + 1], colors[i + 1][j]);
			}
	}

	private static float fold(float t) {
		t = t % 2;
		return t <= 1 ? t : 2 - t;
	}
}
