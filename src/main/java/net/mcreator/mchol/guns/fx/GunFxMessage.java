package net.mcreator.mchol.guns.fx;

import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import net.mcreator.mchol.McholMod;

import java.util.List;
import java.util.ArrayList;

/**
 * Server to client: something happened that needs a gun effect. The client draws everything itself (GunFxClient),
 * so one small packet replaces the hundreds of particle packets used before.
 *
 * @param style    FxStyle ordinal, or AltFire ordinal for ALT_SHOT, FIELD and BURST
 * @param entity   shooter, target or projectile id (-1 = none)
 * @param dir      shot direction, surface normal or portal direction
 */
@EventBusSubscriber
public record GunFxMessage(int kind, int style, int entity, Vec3 pos, Vec3 dir, float size, int duration, List<Vec3> points) implements CustomPacketPayload {
	/** SHOT: muzzle flash. IMPACT: size > 0 = also draw a tracer from the shooter (duration = target entity id + 1). ALT_SHOT: marks a projectile as ability shot. ARCS: duration = bit per point, set = it hit something. */
	public static final int SHOT = 0, IMPACT = 1, ALT_SHOT = 2, BURST = 3, FIELD = 4, TENDRIL = 5, PORTAL_SHOT = 6, HYPNO = 7, ARCS = 8, POP = 9, CHARGE = 10, DOME = 11;

	private static final int MAX_POINTS = 32;

	public static final Type<GunFxMessage> TYPE = new Type<>(Identifier.fromNamespaceAndPath(McholMod.MODID, "gun_fx"));
	public static final StreamCodec<RegistryFriendlyByteBuf, GunFxMessage> STREAM_CODEC = StreamCodec.of(GunFxMessage::write, GunFxMessage::read);

	private static void write(RegistryFriendlyByteBuf buffer, GunFxMessage m) {
		buffer.writeByte(m.kind);
		buffer.writeByte(m.style);
		buffer.writeVarInt(m.entity + 1);
		writeVec(buffer, m.pos);
		buffer.writeFloat((float) m.dir.x);
		buffer.writeFloat((float) m.dir.y);
		buffer.writeFloat((float) m.dir.z);
		buffer.writeFloat(m.size);
		buffer.writeVarInt(m.duration);
		int count = Math.min(m.points.size(), MAX_POINTS);
		buffer.writeByte(count);
		for (int i = 0; i < count; i++)
			writeVec(buffer, m.points.get(i));
	}

	private static GunFxMessage read(RegistryFriendlyByteBuf buffer) {
		int kind = buffer.readByte();
		int style = buffer.readByte();
		int entity = buffer.readVarInt() - 1;
		Vec3 pos = readVec(buffer);
		Vec3 dir = new Vec3(buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
		float size = buffer.readFloat();
		int duration = buffer.readVarInt();
		int count = Math.min(buffer.readByte(), MAX_POINTS);
		List<Vec3> points = new ArrayList<>();
		for (int i = 0; i < count; i++)
			points.add(readVec(buffer));
		return new GunFxMessage(kind, style, entity, pos, dir, size, duration, points);
	}

	private static void writeVec(RegistryFriendlyByteBuf buffer, Vec3 v) {
		buffer.writeDouble(v.x);
		buffer.writeDouble(v.y);
		buffer.writeDouble(v.z);
	}

	private static Vec3 readVec(RegistryFriendlyByteBuf buffer) {
		return new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
	}

	@Override
	public Type<GunFxMessage> type() {
		return TYPE;
	}

	public static void handleData(final GunFxMessage message, final IPayloadContext context) {
		if (context.flow() == PacketFlow.CLIENTBOUND)
			context.enqueueWork(() -> GunFxClient.handle(message));
	}

	@SubscribeEvent
	public static void registerMessage(FMLCommonSetupEvent event) {
		McholMod.addNetworkMessage(GunFxMessage.TYPE, GunFxMessage.STREAM_CODEC, GunFxMessage::handleData);
	}
}
