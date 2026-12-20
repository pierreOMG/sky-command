package com.skycommand;

import com.skycommand.item.Guns;
import com.skycommand.item.MoreStratagems;
import com.skycommand.item.StratagemBeaconItem;
import com.skycommand.item.SupportWeapons;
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

	/** Obus visibles qui tombent du vaisseau. */
	public static final Item ORBITAL_SHELL = new Item(new Item.Settings());
	public static final Item INCENDIARY_SHELL = new Item(new Item.Settings());
	/** Munitions pour recharger les armes. */
	public static final Item AMMO_PACK = new Item(new Item.Settings().maxCount(16));
	/** Balise obtenue après saisie d'un code de stratagème. */
	public static final Item BEACON = new StratagemBeaconItem();
	/** Codes à saisir avec les flèches : U = haut, D = bas, L = gauche, R = droite. */
	public static final Map<String, String> STRATAGEM_CODES = new LinkedHashMap<>();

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

		STRATAGEM_CODES.put("orbital_lance", "UURD");
		STRATAGEM_CODES.put("falcon_run", "RULD");
		STRATAGEM_CODES.put("hailstorm", "DDRU");
		STRATAGEM_CODES.put("supply_cache", "ULRD");
		STRATAGEM_CODES.put("firestorm", "LLDU");
		STRATAGEM_CODES.put("smoke_screen", "DUDL");
		STRATAGEM_CODES.put("mend_beacon", "RDLU");
		STRATAGEM_CODES.put("guard_squad", "LDRR");
		STRATAGEM_CODES.put("orbital_laser", "RRDL");

		STRATAGEMS.put("precision_strike", new MoreStratagems.PrecisionStrike());
		STRATAGEM_CODES.put("precision_strike", "RRUDU");
		STRATAGEMS.put("colossus_lance", new MoreStratagems.ColossusLance());
		STRATAGEM_CODES.put("colossus_lance", "UUDUL");
		STRATAGEMS.put("meteor_shower", new MoreStratagems.MeteorShower());
		STRATAGEM_CODES.put("meteor_shower", "ULRLU");
		STRATAGEMS.put("cluster_strike", new MoreStratagems.ClusterStrike());
		STRATAGEM_CODES.put("cluster_strike", "DLULU");
		STRATAGEMS.put("carpet_bombing", new MoreStratagems.CarpetBombing());
		STRATAGEM_CODES.put("carpet_bombing", "RDULR");
		STRATAGEMS.put("strafing_run", new MoreStratagems.StrafingRun());
		STRATAGEM_CODES.put("strafing_run", "RLRDL");
		STRATAGEMS.put("napalm_wall", new MoreStratagems.NapalmWall());
		STRATAGEM_CODES.put("napalm_wall", "DDLUR");
		STRATAGEMS.put("shockwave", new MoreStratagems.Shockwave());
		STRATAGEM_CODES.put("shockwave", "RLULU");
		STRATAGEMS.put("gravity_well", new MoreStratagems.GravityWell());
		STRATAGEM_CODES.put("gravity_well", "RLLDD");
		STRATAGEMS.put("emp_pulse", new MoreStratagems.EmpPulse());
		STRATAGEM_CODES.put("emp_pulse", "DRUUL");
		STRATAGEMS.put("toxic_cloud", new MoreStratagems.ToxicCloud());
		STRATAGEM_CODES.put("toxic_cloud", "LRLLU");
		STRATAGEMS.put("sweeping_laser", new MoreStratagems.SweepingLaser());
		STRATAGEM_CODES.put("sweeping_laser", "LRLDU");
		STRATAGEMS.put("sentry_turret", new MoreStratagems.SentryTurret());
		STRATAGEM_CODES.put("sentry_turret", "DLULR");
		STRATAGEMS.put("mortar_post", new MoreStratagems.MortarPost());
		STRATAGEM_CODES.put("mortar_post", "DRUDL");
		STRATAGEMS.put("shield_dome", new MoreStratagems.ShieldDome());
		STRATAGEM_CODES.put("shield_dome", "DRLUR");
		STRATAGEMS.put("mine_field", new MoreStratagems.MineField());
		STRATAGEM_CODES.put("mine_field", "URULL");
		STRATAGEMS.put("ammo_crate", new MoreStratagems.AmmoCrate());
		STRATAGEM_CODES.put("ammo_crate", "LUULR");
		STRATAGEMS.put("gear_crate", new MoreStratagems.GearCrate());
		STRATAGEM_CODES.put("gear_crate", "LDLRL");
		STRATAGEMS.put("medical_crate", new MoreStratagems.MedicalCrate());
		STRATAGEM_CODES.put("medical_crate", "URLDR");

		STRATAGEMS.put("support_rail", new SupportWeapons.RailDrop());
		STRATAGEM_CODES.put("support_rail", "RDLDR");
		STRATAGEMS.put("support_flame", new SupportWeapons.FlameDrop());
		STRATAGEM_CODES.put("support_flame", "DRDLD");
		STRATAGEMS.put("support_grenade", new SupportWeapons.GrenadeDrop());
		STRATAGEM_CODES.put("support_grenade", "LULDR");
		STRATAGEMS.put("support_arc", new SupportWeapons.ArcDrop());
		STRATAGEM_CODES.put("support_arc", "UDDLD");
		STRATAGEMS.put("support_scatter", new SupportWeapons.ScatterDrop());
		STRATAGEM_CODES.put("support_scatter", "URDLL");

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
		reg("orbital_shell", ORBITAL_SHELL);
		reg("incendiary_shell", INCENDIARY_SHELL);
		reg("ammo_pack", AMMO_PACK);
		reg("stratagem_beacon", BEACON);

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
				.entries((ctx, entries) -> {
					WEAPONS.values().forEach(i -> entries.add(i));
					entries.add(AMMO_PACK);
				})
				.build());
	}
}
