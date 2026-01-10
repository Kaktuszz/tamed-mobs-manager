package com.example;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;


public class ExampleMod implements ModInitializer {

	public static final String MOD_ID = "tamed_mobs_manager";

	public record ScanChunkPayload(String targetType) implements CustomPacketPayload {
		public static final CustomPacketPayload.Type<ScanChunkPayload> ID =
				new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(MOD_ID, "scan_chunk"));

		public static final StreamCodec<RegistryFriendlyByteBuf, ScanChunkPayload> CODEC =
				StreamCodec.composite(
						ByteBufCodecs.STRING_UTF8, ScanChunkPayload::targetType,
						ScanChunkPayload::new
				);

		@Override
		public Type<? extends CustomPacketPayload> type() { return ID; }
	}

	private static List<TamableAnimal> getTamedMobsInChunk(ServerLevel world, Player player) {

		double radius = 20.0;
		double x = player.getX();
		double y = player.getY();
		double z = player.getZ();

		AABB playerAround = new AABB(
				x - radius, y - radius, z - radius,
				x + radius, y + radius, z + radius
		);



		return new ArrayList<>(
				world.getEntitiesOfClass(
						TamableAnimal.class,
						playerAround,
						TamableAnimal::isTame
				)
		);
	}

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playC2S().register(ScanChunkPayload.ID, ScanChunkPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(
				ScanChunkPayload.ID,
				((payload, context) -> {
					context.server().execute(() -> {
						Player player = context.player();

						player.level();
						handleScanRequest((ServerLevel) player.level(), player, payload);
					});
				})
		);
	}

	private static void handleScanRequest(ServerLevel level, Player player, ScanChunkPayload payload) {
		List<TamableAnimal> tamedMobs = getTamedMobsInChunk(level, player);
		String targetId = payload.targetType();

		for (TamableAnimal mob : tamedMobs) {
			if (mob.isOwnedBy(player)) {
				String mobId = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
				if (targetId.isEmpty() || targetId.equals(mobId)) {
						boolean currentSitState = mob.isOrderedToSit();
						mob.setOrderedToSit(!currentSitState);
						mob.getNavigation().stop();
				}
			}
		}
	}
}