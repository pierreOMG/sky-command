package com.skycommand;

import com.skycommand.net.CallStratagemPayload;
import com.skycommand.net.RecoilPayload;
import com.skycommand.net.ServerHandlers;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class SkyCommandMod implements ModInitializer {
	public static final String MOD_ID = "skycommand";

	@Override
	public void onInitialize() {
		ModEntities.register();
		ModItems.register();
		PayloadTypeRegistry.playS2C().register(RecoilPayload.ID, RecoilPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(CallStratagemPayload.ID, CallStratagemPayload.CODEC);
		ServerHandlers.register();
		ServerTickEvents.END_SERVER_TICK.register(Scheduler::tick);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> Scheduler.clear());
	}
}
