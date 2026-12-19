package com.skycommand;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public class SkyCommandMod implements ModInitializer {
	public static final String MOD_ID = "skycommand";

	@Override
	public void onInitialize() {
		ModItems.register();
		ServerTickEvents.END_SERVER_TICK.register(Scheduler::tick);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> Scheduler.clear());
	}
}
