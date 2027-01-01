package net.mcreator.mchol.procedures;

import net.minecraft.world.entity.Entity;

public class PortpProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		if (entity.isAlive()) {
			net.mcreator.mchol.portal.BH9KPortal.select(entity, "mchol:port_terenne");
		}
	}
}