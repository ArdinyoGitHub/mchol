package net.mcreator.mchol.sandworm;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.IEventBus;

import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;

import net.mcreator.mchol.init.McholModTabs;
import net.mcreator.mchol.McholMod;

/** Hand-written registrations, called from the "mod init" user code block of McholMod. */
@EventBusSubscriber
public class SandwormRegistry {
	private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, McholMod.MODID);
	private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(McholMod.MODID);

	public static final DeferredHolder<EntityType<?>, EntityType<SandwormEntity>> SANDWORM = ENTITIES.register("sandworm",
			() -> EntityType.Builder.<SandwormEntity>of(SandwormEntity::new, MobCategory.MONSTER).setTrackingRange(8).setUpdateInterval(1).notInPeaceful()
					.fireImmune().sized(2.5f, 6.5f).eyeHeight(4.7f)
					.build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(McholMod.MODID, "sandworm"))));
	public static final DeferredItem<SpawnEggItem> SPAWN_EGG = ITEMS.registerItem("sandworm_spawn_egg",
			properties -> new SpawnEggItem(properties), () -> new Item.Properties().spawnEgg(SANDWORM.get()));

	public static void register(IEventBus bus) {
		ENTITIES.register(bus);
		ITEMS.register(bus);
	}

	@SubscribeEvent
	public static void attributes(EntityAttributeCreationEvent event) {
		event.put(SANDWORM.get(), SandwormEntity.createAttributes().build());
	}

	@SubscribeEvent
	public static void creativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTab() == McholModTabs.HIGH_ON_LIFE.get())
			event.accept(SPAWN_EGG.get());
	}
}
