package com.skycommand.item;

import com.skycommand.Scheduler;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Les 9 stratagèmes de Sky Command. */
public final class Stratagems {
	private Stratagems() {}

	/** Un seul impact énorme, avec foudre. */
	public static class OrbitalLance extends StratagemItem {
		public OrbitalLance() { super(20 * 30, Rarity.EPIC); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			marker(w, t, 60);
			Scheduler.schedule(60, () -> {
				lightning(w, t.x, t.y, t.z);
				boom(w, t.x, t.y, t.z, 8.0f);
			});
		}
	}

	/** Passage de bombes en ligne, dans la direction du joueur. */
	public static class FalconRun extends StratagemItem {
		public FalconRun() { super(20 * 20, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			Vec3d dir = Vec3d.fromPolar(0.0f, player.getYaw()).normalize();
			marker(w, t, 40);
			for (int i = -3; i <= 3; i++) {
				Vec3d p = t.add(dir.multiply(i * 3.0));
				Scheduler.schedule(40 + (i + 3) * 4, () -> boom(w, p.x, p.y, p.z, 3.5f));
			}
		}
	}

	/** Pluie d'obus aléatoires dans un rayon de 12 blocs. */
	public static class Hailstorm extends StratagemItem {
		public Hailstorm() { super(20 * 60, Rarity.EPIC); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			marker(w, t, 80);
			for (int i = 0; i < 14; i++) {
				Scheduler.schedule(80 + i * 10, () -> {
					double angle = w.random.nextDouble() * Math.PI * 2;
					double radius = w.random.nextDouble() * 12.0;
					boom(w, t.x + Math.cos(angle) * radius, t.y, t.z + Math.sin(angle) * radius, 4.5f);
				});
			}
		}
	}

	/** Matériel livré du ciel. */
	public static class SupplyCache extends StratagemItem {
		public SupplyCache() { super(20 * 60, Rarity.UNCOMMON); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			marker(w, t, 60);
			Scheduler.schedule(60, () -> {
				w.playSound(null, t.x, t.y, t.z, SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.PLAYERS, 2.0f, 0.8f);
				w.spawnParticles(ParticleTypes.CLOUD, t.x, t.y + 1, t.z, 20, 0.5, 0.5, 0.5, 0.05);
				drop(w, t, new ItemStack(Items.COOKED_BEEF, 16));
				drop(w, t, new ItemStack(Items.GOLDEN_APPLE, 3));
				drop(w, t, new ItemStack(Items.ARROW, 32));
				drop(w, t, new ItemStack(Items.IRON_INGOT, 8));
				drop(w, t, new ItemStack(Items.GUNPOWDER, 8));
				drop(w, t, new ItemStack(Items.TNT, 8));
			});
		}

		private static void drop(ServerWorld w, Vec3d t, ItemStack stack) {
			ItemEntity e = new ItemEntity(w, t.x, t.y + 25.0, t.z, stack);
			e.setVelocity(0, 0, 0);
			w.spawnEntity(e);
		}
	}

	/** Explosions incendiaires dans un rayon de 8 blocs. */
	public static class Firestorm extends StratagemItem {
		public Firestorm() { super(20 * 45, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			marker(w, t, 60);
			for (int i = 0; i < 10; i++) {
				Scheduler.schedule(60 + i * 6, () -> {
					double angle = w.random.nextDouble() * Math.PI * 2;
					double radius = w.random.nextDouble() * 8.0;
					w.createExplosion(null, t.x + Math.cos(angle) * radius, t.y, t.z + Math.sin(angle) * radius,
						2.5f, true, World.ExplosionSourceType.TNT);
				});
			}
		}
	}

	/** Nuage de fumée qui ralentit et affaiblit les créatures (sauf les joueurs) pendant 10 s. */
	public static class SmokeScreen extends StratagemItem {
		public SmokeScreen() { super(20 * 40, Rarity.UNCOMMON); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			marker(w, t, 20);
			for (int i = 20; i < 220; i += 10) {
				Scheduler.schedule(i, () -> {
					w.spawnParticles(ParticleTypes.LARGE_SMOKE, t.x, t.y + 1.5, t.z, 60, 3.5, 1.5, 3.5, 0.01);
					Box box = new Box(t.x - 7, t.y - 3, t.z - 7, t.x + 7, t.y + 5, t.z + 7);
					for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, box, x -> !(x instanceof PlayerEntity))) {
						e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 1));
						e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 40, 0));
					}
				});
			}
		}
	}

	/** Zone de soin : régénération et résistance aux joueurs proches pendant 10 s. */
	public static class MendBeacon extends StratagemItem {
		public MendBeacon() { super(20 * 60, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			marker(w, t, 20);
			for (int i = 20; i < 220; i += 20) {
				Scheduler.schedule(i, () -> {
					w.spawnParticles(ParticleTypes.HAPPY_VILLAGER, t.x, t.y + 1, t.z, 25, 3, 1, 3, 0.0);
					for (ServerPlayerEntity sp : w.getPlayers(pl -> pl.squaredDistanceTo(t) < 64)) {
						sp.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 60, 1));
						sp.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 60, 0));
					}
				});
			}
		}
	}

	/** Deux golems de fer alliés. */
	public static class GuardSquad extends StratagemItem {
		public GuardSquad() { super(20 * 90, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			marker(w, t, 40);
			Scheduler.schedule(40, () -> {
				lightning(w, t.x, t.y, t.z);
				for (int i = 0; i < 2; i++) {
					IronGolemEntity g = EntityType.IRON_GOLEM.create(w);
					if (g != null) {
						g.refreshPositionAndAngles(t.x + (i == 0 ? -1.5 : 1.5), t.y, t.z, 0f, 0f);
						g.setPlayerCreated(true);
						w.spawnEntity(g);
					}
				}
			});
		}
	}

	/** Faisceau laser pendant 10 s : blesse et enflamme tout ce qui n'est pas un joueur. */
	public static class OrbitalLaser extends StratagemItem {
		public OrbitalLaser() { super(20 * 90, Rarity.EPIC); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity player, Vec3d t) {
			marker(w, t, 40);
			for (int i = 0; i < 200; i += 5) {
				Scheduler.schedule(40 + i, () -> {
					for (int h = 0; h < 30; h++) {
						w.spawnParticles(ParticleTypes.END_ROD, t.x, t.y + h, t.z, 2, 0.15, 0.0, 0.15, 0.0);
					}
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
