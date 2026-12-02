package cz.anythinggear;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public class AnythingGear implements ModInitializer {
	public static final String MOD_ID = "anythinggear";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	/** Paket klient -> server: hrac zmacknul klavesu schopnosti (F). */
	public record PowerPayload() implements CustomPacketPayload {
		public static final CustomPacketPayload.Type<PowerPayload> TYPE = new CustomPacketPayload.Type<>(id("power"));
		public static final StreamCodec<ByteBuf, PowerPayload> CODEC = StreamCodec.unit(new PowerPayload());

		@Override
		public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	@Override
	public void onInitialize() {
		ModItems.init();
		PayloadTypeRegistry.serverboundPlay().register(PowerPayload.TYPE, PowerPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(PowerPayload.TYPE,
			(payload, context) -> Abilities.onPowerKey(context.player()));
		Abilities.init();
	}
}
