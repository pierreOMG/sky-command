package com.skycommand;

import com.skycommand.entity.PayloadEntity;
import com.skycommand.entity.SkyShipEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModEntities {
	public static final EntityType<SkyShipEntity> SKY_SHIP = Registry.register(Registries.ENTITY_TYPE,
		Identifier.of(SkyCommandMod.MOD_ID, "sky_ship"),
		EntityType.Builder.<SkyShipEntity>create(SkyShipEntity::new, SpawnGroup.MISC)
			.dimensions(6.0f, 2.0f)
			.maxTrackingRange(24)
			.trackingTickInterval(2)
			.build("sky_ship"));

	public static final EntityType<PayloadEntity> PAYLOAD = Registry.register(Registries.ENTITY_TYPE,
		Identifier.of(SkyCommandMod.MOD_ID, "payload"),
		EntityType.Builder.<PayloadEntity>create(PayloadEntity::new, SpawnGroup.MISC)
			.dimensions(0.5f, 0.5f)
			.maxTrackingRange(16)
			.trackingTickInterval(1)
			.build("payload"));

	private ModEntities() {}

	/** Appeler cette méthode force le chargement de la classe, donc l'enregistrement. */
	public static void register() {}
}
