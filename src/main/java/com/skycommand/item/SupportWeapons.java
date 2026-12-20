package com.skycommand.item;

import com.skycommand.ModItems;
import com.skycommand.Scheduler;
import com.skycommand.entity.SkyShipEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.Vec3d;

/** Stratagèmes de livraison d'armes de soutien : le vaisseau largue une caisse avec l'arme et 4 packs de munitions. */
public final class SupportWeapons {
	private SupportWeapons() {}

	public abstract static class WeaponDrop extends StratagemItem {
		private final String weaponId;

		protected WeaponDrop(String weaponId, int cooldownTicks, Rarity rarity) {
			super(cooldownTicks, rarity);
			this.weaponId = weaponId;
		}

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			Vec3d dir = dirOf(player);
			double alt = altitude(w, t, 38);
			double speed = 2.0;
			double dist = 110;
			Vec3d start = t.add(dir.multiply(-dist)).add(0, alt, 0);
			SkyShipEntity.spawn(w, start, dir.multiply(speed), SkyShipEntity.yawOf(dir), (int) (2 * dist / speed) + 10);
			marker(w, t, (int) (dist / speed) + 40);
			Scheduler.schedule((int) (dist / speed), () -> drop(w, new Vec3d(t.x, t.y + alt - 2.5, t.z), Items.BARREL, e -> {
				Item weapon = ModItems.WEAPONS.get(weaponId);
				MoreStratagems.crate(w, e, new ItemStack(weapon), new ItemStack(ModItems.AMMO_PACK, 4));
			}));
		}
	}

	public static class RailDrop extends WeaponDrop {
		public RailDrop() { super("rail_cannon", 20 * 120, Rarity.EPIC); }
	}

	public static class FlameDrop extends WeaponDrop {
		public FlameDrop() { super("flamethrower", 20 * 90, Rarity.RARE); }
	}

	public static class GrenadeDrop extends WeaponDrop {
		public GrenadeDrop() { super("grenade_launcher", 20 * 90, Rarity.RARE); }
	}

	public static class ArcDrop extends WeaponDrop {
		public ArcDrop() { super("arc_caster", 20 * 90, Rarity.RARE); }
	}

	public static class ScatterDrop extends WeaponDrop {
		public ScatterDrop() { super("scatter_gun", 20 * 60, Rarity.UNCOMMON); }
	}
}
