package net.mcreator.mchol.music;

import org.jspecify.annotations.Nullable;

import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.level.Level;
import net.minecraft.sounds.Music;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.Minecraft;

import net.mcreator.mchol.McholMod;

/**
 * Zephyr Paradise music through the vanilla music manager: only one copy ever plays, it repeats after a short pause
 * and stops when the player leaves the dimension.
 * Copies started any other way (an MCreator procedure used to do that) are cancelled so they cannot pile up on top of each other.
 */
@EventBusSubscriber(Dist.CLIENT)
public class ZephyrMusic {
	private static final ResourceKey<Level> ZEPHYR_PARADISE = ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(McholMod.MODID, "zephyr_paradise"));
	private static final Identifier TRACK = Identifier.fromNamespaceAndPath(McholMod.MODID, "zephyrtobacco");
	/** Pause between two plays: 1 to 10 seconds. Replaces the vanilla music right away when entering the dimension. */
	@Nullable
	private static Music music;

	/** Null while the mod has no sound "zephyrtobacco" (it can be removed or added again in MCreator). */
	@Nullable
	private static Music music() {
		if (music == null)
			BuiltInRegistries.SOUND_EVENT.get(TRACK).ifPresent(sound -> music = new Music(sound, 20, 200, true));
		return music;
	}

	private static boolean inZephyr(Minecraft mc) {
		return mc.level != null && mc.level.dimension() == ZEPHYR_PARADISE;
	}

	@SubscribeEvent
	public static void onSelectMusic(SelectMusicEvent event) {
		if (music() != null && inZephyr(Minecraft.getInstance()))
			event.overrideMusic(music());
	}

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		// the vanilla music of other dimensions does not replace a running track, so stop it ourselves
		if (music() != null && !inZephyr(mc))
			mc.getMusicManager().stopPlaying(music());
	}

	@SubscribeEvent
	public static void onPlaySound(PlaySoundEvent event) {
		SoundInstance sound = event.getSound();
		// the music manager plays without attenuation; anything else with this track comes from the old procedure
		if (sound != null && TRACK.equals(sound.getIdentifier()) && sound.getAttenuation() != SoundInstance.Attenuation.NONE)
			event.setSound(null);
	}
}
