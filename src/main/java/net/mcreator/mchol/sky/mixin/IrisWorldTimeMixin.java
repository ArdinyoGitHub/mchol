package net.mcreator.mchol.sky.mixin;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.Minecraft;

import net.mcreator.mchol.McholMod;

/**
 * Iris reports worldTime = 0 (sunrise) in every fixed-time dimension. Shader packs that read worldTime instead of the sun
 * position (Complementary with shadows off, BSL-style packs) would then light a permanent-night mchol dimension (Gatlus) as if
 * it were morning. For mchol fixed-time dimensions the time is derived from the dimension's fixed sun angle instead
 * (sun angle 0 = tick 6000 / noon, 180 = tick 18000 / midnight, same as minecraft:day).
 * Iris is optional (@Pseudo): without it this mixin is never applied.
 */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.uniforms.WorldTimeUniforms", remap = false)
public abstract class IrisWorldTimeMixin {
	@Inject(method = "getWorldDayTime", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
	private static void mchol$fixedTimeFromSunAngle(CallbackInfoReturnable<Integer> cir) {
		Minecraft mc = Minecraft.getInstance();
		ClientLevel level = mc.level;
		if (level == null || !level.dimensionType().hasFixedTime() || !McholMod.MODID.equals(level.dimension().identifier().getNamespace()))
			return;
		float sunAngle = mc.gameRenderer.mainCamera().attributeProbe().getValue(EnvironmentAttributes.SUN_ANGLE, 1.0F);
		int ticks = Math.floorMod(Math.round(6000.0F + sunAngle / 360.0F * 24000.0F), 24000);
		cir.setReturnValue(ticks);
	}
}
