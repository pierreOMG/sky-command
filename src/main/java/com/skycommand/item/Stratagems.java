package com.skycommand.item;

import com.skycommand.ModItems;
import com.skycommand.Scheduler;
import com.skycommand.entity.PayloadEntity;
import com.skycommand.entity.SkyShipEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Les 9 stratagèmes : un vaisseau visible arrive, puis les charges tombent réellement du ciel. */
public final class Stratagems {
	private Stratagems() {}

	/** Le vaisseau plane en hauteur et tire un faisceau de charge, puis un impact unique. */
	public static class OrbitalLance extends StratagemItem {
		public OrbitalLance() { super(20 * 30, Rarity.EPIC); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			Vec3d dir = dirOf(player);
			double alt = altitude(w, t, 75);
			Vec3d pos = t.add(dir.multiply(-25)).add(0, alt, 0);
			SkyShipEntity.spawn(w, pos, Vec3d.ZERO, SkyShipEntity.yawOf(dir), 140);
			Vec3d muzzle = pos.add(0, -3, 0);
			marker(w, t, 60);
			for (int i = 0; i < 60; i += 3) {
				Scheduler.schedule(i, () -> beam(w, muzzle, t, ParticleTypes.ELECTRIC_SPARK, 2.0));
			}
			Scheduler.schedule(60, () -> {
				beam(w, muzzle, t, ParticleTypes.END_ROD, 0.7);
				lightning(w, t.x, t.y, t.z);
				boom(w, t.x, t.y, t.z, 8.0f);
			});
		}
	}

	/** Le vaisseau traverse le ciel en larguant 7 bombes en ligne. */
	public static class FalconRun extends StratagemItem {
		public FalconRun() { super(20 * 20, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			Vec3d dir = dirOf(player);
			double alt = altitude(w, t, 42);
			double speed = 2.6;
			double dist = 130;
			Vec3d start = t.add(dir.multiply(-dist)).add(0, alt, 0);
			SkyShipEntity.spawn(w, start, dir.multiply(speed), SkyShipEntity.yawOf(dir), (int) (2 * dist / speed) + 10);
			marker(w, t, (int) (dist / speed) + 25);
			for (int i = -3; i <= 3; i++) {
				Vec3d p = t.add(dir.multiply(i * 3.0));
				int tick = (int) ((dist + i * 3.0) / speed);
				Scheduler.schedule(tick, () -> drop(w, new Vec3d(p.x, t.y + alt - 2.5, p.z), ModItems.ORBITAL_SHELL,
					e -> boom(w, e.impact().x, e.impact().y, e.impact().z, 3.5f)));
			}
		}
	}

	/** Le vaisseau plane et fait pleuvoir 14 obus dans un rayon de 12 blocs. */
	public static class Hailstorm extends StratagemItem {
		public Hailstorm() { super(20 * 60, Rarity.EPIC); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			Vec3d dir = dirOf(player);
			double alt = altitude(w, t, 60);
			Vec3d pos = t.add(0, alt + 8, 0);
			SkyShipEntity.spawn(w, pos, dir.multiply(0.12), SkyShipEntity.yawOf(dir), 80 + 14 * 9 + 80);
			marker(w, t, 80);
			for (int i = 0; i < 14; i++) {
				Scheduler.schedule(80 + i * 9, () -> {
					double angle = w.random.nextDouble() * Math.PI * 2;
					double radius = w.random.nextDouble() * 12.0;
					Vec3d from = new Vec3d(t.x + Math.cos(angle) * radius, t.y + alt, t.z + Math.sin(angle) * radius);
					drop(w, from, ModItems.ORBITAL_SHELL, e -> boom(w, e.impact().x, e.impact().y, e.impact().z, 4.5f));
				});
			}
		}
	}

	/** Le vaisseau larguer une vraie caisse (tonneau) remplie de matériel. */
	public static class SupplyCache extends StratagemItem {
		public SupplyCache() { super(20 * 60, Rarity.UNCOMMON); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			Vec3d dir = dirOf(player);
			double alt = altitude(w, t, 38);
			double speed = 2.0;
			double dist = 110;
			Vec3d start = t.add(dir.multiply(-dist)).add(0, alt, 0);
			SkyShipEntity.spawn(w, start, dir.multiply(speed), SkyShipEntity.yawOf(dir), (int) (2 * dist / speed) + 10);
			marker(w, t, (int) (dist / speed) + 40);
			Scheduler.schedule((int) (dist / speed),
				() -> drop(w, new Vec3d(t.x, t.y + alt - 2.5, t.z), Items.BARREL, e -> crate(w, e)));
		}

		private static void crate(ServerWorld w, PayloadEntity e) {
			ItemStack[] loot = {
				new ItemStack(Items.COOKED_BEEF, 16),
				new ItemStack(Items.GOLDEN_APPLE, 3),
				new ItemStack(Items.ARROW, 32),
				new ItemStack(Items.IRON_INGOT, 8),
				new ItemStack(Items.GUNPOWDER, 8),
				new ItemStack(Items.TNT, 8),
				new ItemStack(ModItems.AMMO_PACK, 8)
			};
			Vec3d ip = e.impact();
			BlockPos bp = e.impactBlock();
			boolean placed = false;
			if (w.getBlockState(bp).isAir()) {
				w.setBlockState(bp, Blocks.BARREL.getDefaultState());
				BlockEntity be = w.getBlockEntity(bp);
				if (be instanceof Inventory inv) {
					for (int i = 0; i < loot.length; i++) {
						inv.setStack(i, loot[i]);
					}
					be.markDirty();
					placed = true;
				}
			}
			if (!placed) {
				for (ItemStack s : loot) {
					w.spawnEntity(new ItemEntity(w, ip.x, ip.y + 0.5, ip.z, s));
				}
			}
			w.spawnParticles(ParticleTypes.CLOUD, ip.x, ip.y + 0.5, ip.z, 25, 0.5, 0.4, 0.5, 0.05);
			w.playSound(null, ip.x, ip.y, ip.z, SoundEvents.BLOCK_BARREL_CLOSE, SoundCategory.BLOCKS, 2.0f, 0.7f);
		}
	}

	/** Le vaisseau traverse le ciel en larguant des obus incendiaires. */
	public static class Firestorm extends StratagemItem {
		public Firestorm() { super(20 * 45, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			Vec3d dir = dirOf(player);
			Vec3d side = new Vec3d(-dir.z, 0.0, dir.x);
			double alt = altitude(w, t, 40);
			double speed = 2.2;
			double dist = 120;
			Vec3d start = t.add(dir.multiply(-dist)).add(0, alt, 0);
			SkyShipEntity.spawn(w, start, dir.multiply(speed), SkyShipEntity.yawOf(dir), (int) (2 * dist / speed) + 10);
			marker(w, t, (int) (dist / speed) + 30);
			for (int i = 0; i < 10; i++) {
				double along = (i - 4.5) * 4.0;
				double lateral = (w.random.nextDouble() - 0.5) * 12.0;
				Vec3d p = t.add(dir.multiply(along)).add(side.multiply(lateral));
				int tick = (int) ((dist + along) / speed);
				Scheduler.schedule(tick, () -> drop(w, new Vec3d(p.x, t.y + alt - 2.5, p.z), ModItems.INCENDIARY_SHELL,
					e -> w.createExplosion(null, e.impact().x, e.impact().y, e.impact().z, 2.5f, true,
						World.ExplosionSourceType.TNT)));
			}
		}
	}

	/** Le vaisseau largue une cartouche fumigène : nuage qui ralentit et affaiblit les créatures 10 s. */
	public static class SmokeScreen extends StratagemItem {
		public SmokeScreen() { super(20 * 40, Rarity.UNCOMMON); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			Vec3d dir = dirOf(player);
			double alt = altitude(w, t, 30);
			double speed = 2.2;
			double dist = 100;
			Vec3d start = t.add(dir.multiply(-dist)).add(0, alt, 0);
			SkyShipEntity.spawn(w, start, dir.multiply(speed), SkyShipEntity.yawOf(dir), (int) (2 * dist / speed) + 10);
			marker(w, t, (int) (dist / speed) + 30);
			Scheduler.schedule((int) (dist / speed), () -> drop(w, new Vec3d(t.x, t.y + alt - 2.5, t.z),
				Items.FIREWORK_STAR, e -> cloud(w, e.impact())));
		}

		private static void cloud(ServerWorld w, Vec3d c) {
			for (int i = 0; i < 200; i += 10) {
				Scheduler.schedule(i, () -> {
					w.spawnParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y + 1.5, c.z, 60, 3.5, 1.5, 3.5, 0.01);
					Box box = new Box(c.x - 7, c.y - 3, c.z - 7, c.x + 7, c.y + 5, c.z + 7);
					for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, box, x -> !(x instanceof PlayerEntity))) {
						e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 1));
						e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 40, 0));
					}
				});
			}
		}
	}

	/** Le vaisseau largue une balise de soin : régénération et résistance aux joueurs proches, 10 s. */
	public static class MendBeacon extends StratagemItem {
		public MendBeacon() { super(20 * 60, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			Vec3d dir = dirOf(player);
			double alt = altitude(w, t, 30);
			double speed = 2.2;
			double dist = 100;
			Vec3d start = t.add(dir.multiply(-dist)).add(0, alt, 0);
			SkyShipEntity.spawn(w, start, dir.multiply(speed), SkyShipEntity.yawOf(dir), (int) (2 * dist / speed) + 10);
			marker(w, t, (int) (dist / speed) + 30);
			Scheduler.schedule((int) (dist / speed), () -> drop(w, new Vec3d(t.x, t.y + alt - 2.5, t.z),
				Items.ENCHANTED_GOLDEN_APPLE, e -> zone(w, e.impact())));
		}

		private static void zone(ServerWorld w, Vec3d c) {
			for (int i = 0; i < 200; i += 20) {
				Scheduler.schedule(i, () -> {
					w.spawnParticles(ParticleTypes.HAPPY_VILLAGER, c.x, c.y + 1, c.z, 25, 3, 1, 3, 0.0);
					for (ServerPlayerEntity sp : w.getPlayers(pl -> pl.squaredDistanceTo(c) < 64)) {
						sp.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 60, 1));
						sp.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 60, 0));
					}
				});
			}
		}
	}

	/** Le vaisseau largue deux nacelles : à l'impact, deux golems de fer sortent. */
	public static class GuardSquad extends StratagemItem {
		public GuardSquad() { super(20 * 90, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			Vec3d dir = dirOf(player);
			Vec3d side = new Vec3d(-dir.z, 0.0, dir.x);
			double alt = altitude(w, t, 35);
			double speed = 2.0;
			double dist = 100;
			Vec3d start = t.add(dir.multiply(-dist)).add(0, alt, 0);
			SkyShipEntity.spawn(w, start, dir.multiply(speed), SkyShipEntity.yawOf(dir), (int) (2 * dist / speed) + 10);
			marker(w, t, (int) (dist / speed) + 40);
			for (int i = 0; i < 2; i++) {
				Vec3d p = t.add(side.multiply(i == 0 ? -2.0 : 2.0));
				Scheduler.schedule((int) (dist / speed) + i * 6, () -> drop(w, new Vec3d(p.x, t.y + alt - 2.5, p.z),
					Items.IRON_BLOCK, e -> {
						Vec3d ip = e.impact();
						lightning(w, ip.x, ip.y, ip.z);
						IronGolemEntity g = EntityType.IRON_GOLEM.create(w);
						if (g != null) {
							g.refreshPositionAndAngles(ip.x, ip.y, ip.z, 0f, 0f);
							g.setPlayerCreated(true);
							w.spawnEntity(g);
						}
					}));
			}
		}
	}

	/** Le vaisseau plane et tire un faisceau continu pendant 10 s : brûle tout sauf les joueurs. */
	public static class OrbitalLaser extends StratagemItem {
		public OrbitalLaser() { super(20 * 90, Rarity.EPIC); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			Vec3d dir = dirOf(player);
			double alt = altitude(w, t, 70);
			Vec3d pos = t.add(dir.multiply(-20)).add(0, alt, 0);
			SkyShipEntity.spawn(w, pos, Vec3d.ZERO, SkyShipEntity.yawOf(dir), 40 + 200 + 80);
			Vec3d muzzle = pos.add(0, -3, 0);
			marker(w, t, 40);
			for (int i = 0; i < 200; i += 3) {
				Scheduler.schedule(40 + i, () -> beam(w, muzzle, t, ParticleTypes.END_ROD, 1.5));
			}
			for (int i = 0; i < 200; i += 5) {
				Scheduler.schedule(40 + i, () -> {
					Box box = new Box(t.x - 5, t.y - 2, t.z - 5, t.x + 5, t.y + 6, t.z + 5);
					for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, box, x -> !(x instanceof PlayerEntity))) {
						e.damage(w.getDamageSources().magic(), 4.0f);
						e.setOnFireFor(3);
					}
				});
			}
			for (int i = 0; i < 200; i += 20) {
				Scheduler.schedule(40 + i, () ->
					w.playSound(null, t.x, t.y, t.z, SoundEvents.BLOCK_BEACON_AMBIENT, SoundCategory.BLOCKS, 3.0f, 1.5f));
			}
		}
	}
}
