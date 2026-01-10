package com.example;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import org.lwjgl.glfw.GLFW;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.EntityHitResult;





public class ExampleModClient implements ClientModInitializer {

	KeyMapping.Category CATEGORY = new KeyMapping.Category(
			Identifier.fromNamespaceAndPath(ExampleMod.MOD_ID, "get_entities_around")
	);

	@Override
	public void onInitializeClient() {
		KeyMapping manageTamedMobsKey = KeyBindingHelper.registerKeyBinding(
				new KeyMapping(
						"key.tamed_mobs_manager",
						InputConstants.Type.KEYSYM,
						GLFW.GLFW_KEY_G,
						CATEGORY
				)
		);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (manageTamedMobsKey.consumeClick()) {
				if (client.player != null) {
					String targetType = "";
					String mobName = "All Mobs";
					HitResult hit = client.hitResult;
					if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
						EntityHitResult entityHit = (EntityHitResult) hit;
						Entity entity = entityHit.getEntity();
						mobName = entity.getDisplayName().getString();

						targetType = BuiltInRegistries.ENTITY_TYPE.getKey(entityHit.getEntity().getType()).toString();
					}

					ExampleMod.ScanChunkPayload payload = new ExampleMod.ScanChunkPayload(targetType);
					ClientPlayNetworking.send(payload);
					client.player.displayClientMessage(Component.literal("Toggle Sit: " + mobName), true);
				}
			}
		});
	}
}