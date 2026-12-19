package com.skycommand;

import com.skycommand.item.Guns;
import com.skycommand.item.Stratagems;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ModItems {
	public static final Map<String, Item> STRATAGEMS = new LinkedHashMap<>();
	public static final Map<String, Item> WEAPONS = new LinkedHashMap<>();

	static {
		STRATAGEMS.put("orbital_lance", new Stratagems.OrbitalLance());
		STRATAGEMS.put("falcon_run", new Stratagems.FalconRun());
		STRATAGEMS.put("hailstorm", new Stratagems.Hailstorm());
		STRATAGEMS.put("supply_cache", new Stratagems.SupplyCache());
		STRATAGEMS.put("firestorm", new Stratagems.Firestorm());
		STRATAGEMS.put("smoke_screen", new Stratagems.SmokeScreen());
		STRATAGEMS.put("mend_beacon", new Stratagems.MendBeacon());
		STRATAGEMS.put("guard_squad", new Stratagems.GuardSquad());
		STRATAGEMS.put("orbital_laser", new Stratagems.OrbitalLaser());

		WEAPONS.put("pulse_rifle", new Guns.PulseRifle());
		WEAPONS.put("sidearm", new Guns.Sidearm());
		WEAPONS.put("scatter_gun", new Guns.ScatterGun());
		WEAPONS.put("arc_caster", new Guns.ArcCaster());
		WEAPONS.put("rail_cannon", new Guns.RailCannon());
		WEAPONS.put("flamethrower", new Guns.Flamethrower());
		WEAPONS.put("grenade_launcher", new Guns.GrenadeLauncher());
		WEAPONS.put("stun_baton", new Guns.StunBaton());
	}

	private ModItems() {}

	private static void reg(String name, Item item) {
		Registry.register(Registries.ITEM, Identifier.of(SkyCommandMod.MOD_ID, name), item);
	}

	public static void register() {
		STRATAGEMS.forEach(ModItems::reg);
		WEAPONS.forEach(ModItems::reg);

		Registry.register(Registries.ITEM_GROUP, Identifier.of(SkyCommandMod.MOD_ID, "stratagems"),
			FabricItemGroup.builder()
				.icon(() -> new ItemStack(STRATAGEMS.get("orbital_lance")))
				.displayName(Text.translatable("itemGroup.skycommand.stratagems"))
				.entries((ctx, entries) -> STRATAGEMS.values().forEach(i -> entries.add(i)))
				.build());

		Registry.register(Registries.ITEM_GROUP, Identifier.of(SkyCommandMod.MOD_ID, "weapons"),
			FabricItemGroup.builder()
				.icon(() -> new ItemStack(WEAPONS.get("pulse_rifle")))
				.displayName(Text.translatable("itemGroup.skycommand.weapons"))
				.entries((ctx, entries) -> WEAPONS.values().forEach(i -> entries.add(i)))
				.build());
	}
}
