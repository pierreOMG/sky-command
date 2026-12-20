package com.skycommand.client;

import com.skycommand.ModEntities;
import com.skycommand.net.RecoilPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class SkyCommandClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		TerminalClient.init();
		EntityModelLayerRegistry.registerModelLayer(SkyShipModel.LAYER, SkyShipModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.SKY_SHIP, SkyShipRenderer::new);
		EntityRendererRegistry.register(ModEntities.PAYLOAD, FlyingItemEntityRenderer::new);

		ClientPlayNetworking.registerGlobalReceiver(RecoilPayload.ID, (payload, context) -> {
			PlayerEntity player = context.player();
			player.setPitch(MathHelper.clamp(player.getPitch() - payload.pitch(), -90.0f, 90.0f));
		});
	}
}
