package com.skycommand.item;

import com.skycommand.ModItems;
import com.skycommand.Scheduler;
import com.skycommand.entity.PayloadEntity;
import com.skycommand.entity.SkyShipEntity;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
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
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** 19 stratagèmes supplémentaires : frappes, soutien aérien, défenses, caisses. */
public final class MoreStratagems {
	private MoreStratagems() {}

	// ================= outils =================

	/** Passage du vaisseau au-dessus de la cible, dans la direction du joueur. */
	private static final class Pass {
		final ServerWorld w;
		final Vec3d target;
		final Vec3d dir;
		final Vec3d side;
		final double alt;
		final double speed;
		final double dist;

		Pass(ServerWorld w, ServerPlayerEntity p, Vec3d t, double wantedAlt, double speed, double dist) {
			this.w = w;
			this.target = t;
			this.dir = StratagemItem.dirOf(p);
			this.side = new Vec3d(-this.dir.z, 0.0, this.dir.x);
			this.alt = StratagemItem.altitude(w, t, wantedAlt);
			this.speed = speed;
			this.dist = dist;
			Vec3d start = t.add(this.dir.multiply(-dist)).add(0, this.alt, 0);
			SkyShipEntity.spawn(w, start, this.dir.multiply(speed), SkyShipEntity.yawOf(this.dir), (int) (2 * dist / speed) + 10);
			StratagemItem.marker(w, t, (int) (dist / speed) + 30);
		}

		int tickAt(double along) {
			return Math.max(0, (int) ((dist + along) / speed));
		}

		Vec3d ground(double along, double lateral) {
			return target.add(dir.multiply(along)).add(side.multiply(lateral));
		}

		Vec3d air(double along, double lateral) {
			Vec3d g = ground(along, lateral);
			return new Vec3d(g.x, target.y + alt - 2.5, g.z);
		}
	}

	/** Vaisseau qui plane au-dessus de la zone. */
	private static final class Hover {
		final Vec3d pos;
		final Vec3d muzzle;
		final Vec3d dir;
		final double alt;

		Hover(ServerWorld w, ServerPlayerEntity p, Vec3d t, double wantedAlt, double back, int life) {
			this.dir = StratagemItem.dirOf(p);
			this.alt = StratagemItem.altitude(w, t, wantedAlt);
			this.pos = t.add(this.dir.multiply(-back)).add(0, this.alt, 0);
			this.muzzle = this.pos.add(0, -3, 0);
			SkyShipEntity.spawn(w, this.pos, Vec3d.ZERO, SkyShipEntity.yawOf(this.dir), life);
		}

		Vec3d above(Vec3d t) {
			return new Vec3d(t.x, t.y + alt - 3.0, t.z);
		}
	}

	private static void repeat(int every, int total, int start, Runnable r) {
		for (int i = 0; i < total; i += every) {
			Scheduler.schedule(start + i, r);
		}
	}

	private static double surface(ServerWorld w, double x, double z) {
		return w.getTopY(Heightmap.Type.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
	}

	static void crate(ServerWorld w, PayloadEntity e, ItemStack... loot) {
		Vec3d ip = e.impact();
		BlockPos bp = e.impactBlock();
		boolean placed = false;
		if (w.getBlockState(bp).isAir()) {
			w.setBlockState(bp, Blocks.BARREL.getDefaultState());
			BlockEntity be = w.getBlockEntity(bp);
			if (be instanceof Inventory inv) {
				for (int i = 0; i < loot.length && i < inv.size(); i++) {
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

	private static void turret(ServerWorld w, PayloadEntity e, Block top, boolean mortar) {
		BlockPos bp = e.impactBlock();
		if (!w.getBlockState(bp).isAir() || !w.getBlockState(bp.up()).isAir()) {
			Vec3d ip = e.impact();
			w.spawnParticles(ParticleTypes.POOF, ip.x, ip.y + 0.5, ip.z, 10, 0.3, 0.3, 0.3, 0.05);
			return;
		}
		w.setBlockState(bp, Blocks.IRON_BLOCK.getDefaultState());
		w.setBlockState(bp.up(), top.getDefaultState());
		Vec3d gun = Vec3d.ofCenter(bp.up());
		int period = mortar ? 50 : 8;
		int life = mortar ? 1000 : 800;
		double range = mortar ? 45.0 : 20.0;
		repeat(period, life, period, () -> {
			if (!w.getBlockState(bp).isOf(Blocks.IRON_BLOCK)) {
				return;
			}
			Box box = new Box(gun.x - range, gun.y - range, gun.z - range, gun.x + range, gun.y + range, gun.z + range);
			LivingEntity best = null;
			double bestDist = Double.MAX_VALUE;
			for (LivingEntity m : w.getEntitiesByClass(LivingEntity.class, box, x -> x instanceof Monster && x.isAlive())) {
				double d = m.squaredDistanceTo(gun);
				if (d < bestDist && d <= range * range) {
					bestDist = d;
					best = m;
				}
			}
			if (best == null) {
				return;
			}
			if (mortar) {
				Vec3d tp = best.getPos();
				StratagemItem.drop(w, new Vec3d(tp.x, gun.y + 45, tp.z), ModItems.ORBITAL_SHELL,
					ev -> StratagemItem.boom(w, ev.impact().x, ev.impact().y, ev.impact().z, 3.0f));
			} else {
				Vec3d tp = best.getEyePos();
				Hitscan.line(w, gun, tp, ParticleTypes.ELECTRIC_SPARK);
				best.damage(w.getDamageSources().magic(), 3.5f);
				w.playSound(null, gun.x, gun.y, gun.z, SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.BLOCKS, 0.8f, 1.8f);
			}
		});
		Scheduler.schedule(period + life, () -> {
			if (w.getBlockState(bp).isOf(Blocks.IRON_BLOCK)) {
				w.setBlockState(bp, Blocks.AIR.getDefaultState());
			}
			if (w.getBlockState(bp.up()).isOf(top)) {
				w.setBlockState(bp.up(), Blocks.AIR.getDefaultState());
			}
			w.spawnParticles(ParticleTypes.POOF, gun.x, gun.y, gun.z, 20, 0.4, 0.4, 0.4, 0.05);
		});
	}

	private static void mines(ServerWorld w, Vec3d c) {
		List<BlockPos> mines = new ArrayList<>();
		for (int i = 0; i < 8; i++) {
			double a = w.random.nextDouble() * Math.PI * 2;
			double r = 3 + w.random.nextDouble() * 6;
			int x = (int) Math.floor(c.x + Math.cos(a) * r);
			int z = (int) Math.floor(c.z + Math.sin(a) * r);
			int y = w.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
			BlockPos pos = new BlockPos(x, y, z);
			if (w.getBlockState(pos).isAir() && w.getBlockState(pos.down()).isSolidBlock(w, pos.down())) {
				w.setBlockState(pos, Blocks.STONE_PRESSURE_PLATE.getDefaultState());
				mines.add(pos);
			}
		}
		repeat(5, 1200, 20, () -> {
			Iterator<BlockPos> it = mines.iterator();
			while (it.hasNext()) {
				BlockPos m = it.next();
				if (!w.getBlockState(m).isOf(Blocks.STONE_PRESSURE_PLATE)) {
					it.remove();
					continue;
				}
				Box box = new Box(m).expand(1.0);
				if (!w.getEntitiesByClass(LivingEntity.class, box, x -> !(x instanceof PlayerEntity) && x.isAlive()).isEmpty()) {
					w.setBlockState(m, Blocks.AIR.getDefaultState());
					it.remove();
					StratagemItem.boom(w, m.getX() + 0.5, m.getY() + 0.2, m.getZ() + 0.5, 3.0f);
				}
			}
		});
		Scheduler.schedule(1230, () -> {
			for (BlockPos m : mines) {
				if (w.getBlockState(m).isOf(Blocks.STONE_PRESSURE_PLATE)) {
					w.setBlockState(m, Blocks.AIR.getDefaultState());
				}
			}
		});
	}

	private static void dome(ServerWorld w, Vec3d c) {
		repeat(2, 300, 0, () -> {
			Box box = new Box(c.x - 9, c.y - 3, c.z - 9, c.x + 9, c.y + 11, c.z + 9);
			for (ProjectileEntity pr : w.getEntitiesByClass(ProjectileEntity.class, box,
				x -> !(x instanceof PayloadEntity) && !(x.getOwner() instanceof PlayerEntity))) {
				if (pr.getPos().squaredDistanceTo(c) < 81.0) {
					w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, pr.getX(), pr.getY(), pr.getZ(), 8, 0.2, 0.2, 0.2, 0.1);
					pr.discard();
				}
			}
			for (ServerPlayerEntity sp : w.getPlayers(pl -> pl.squaredDistanceTo(c) < 81.0)) {
				sp.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 40, 1));
			}
		});
		repeat(10, 300, 0, () -> {
			for (int k = 0; k < 40; k++) {
				double a = w.random.nextDouble() * Math.PI * 2;
				double b = w.random.nextDouble() * Math.PI / 2;
				double r = 8.5;
				w.spawnParticles(ParticleTypes.ELECTRIC_SPARK,
					c.x + r * Math.cos(b) * Math.cos(a), c.y + r * Math.sin(b), c.z + r * Math.cos(b) * Math.sin(a),
					1, 0, 0, 0, 0);
			}
		});
	}

	// ================= frappes orbitales =================

	/** Petite frappe orbitale rapide. */
	public static class PrecisionStrike extends StratagemItem {
		public PrecisionStrike() { super(20 * 15, Rarity.UNCOMMON); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Hover h = new Hover(w, p, t, 60, 20, 90);
			marker(w, t, 30);
			for (int i = 0; i < 30; i += 3) {
				Scheduler.schedule(i, () -> beam(w, h.muzzle, t, ParticleTypes.ELECTRIC_SPARK, 2.0));
			}
			Scheduler.schedule(30, () -> {
				beam(w, h.muzzle, t, ParticleTypes.END_ROD, 0.8);
				lightning(w, t.x, t.y, t.z);
				boom(w, t.x, t.y, t.z, 5.0f);
			});
		}
	}

	/** Très longue charge, destruction massive. */
	public static class ColossusLance extends StratagemItem {
		public ColossusLance() { super(20 * 180, Rarity.EPIC); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Hover h = new Hover(w, p, t, 90, 30, 260);
			marker(w, t, 160);
			for (int i = 0; i < 160; i += 5) {
				Scheduler.schedule(i, () -> beam(w, h.muzzle, t, ParticleTypes.ELECTRIC_SPARK, 2.5));
			}
			for (int i = 0; i < 160; i += 40) {
				Scheduler.schedule(i, () ->
					w.playSound(null, t.x, t.y, t.z, SoundEvents.BLOCK_BEACON_AMBIENT, SoundCategory.BLOCKS, 4.0f, 0.6f));
			}
			Scheduler.schedule(160, () -> {
				beam(w, h.muzzle, t, ParticleTypes.END_ROD, 0.5);
				lightning(w, t.x, t.y, t.z);
				boom(w, t.x, t.y, t.z, 14.0f);
			});
			for (int k = 0; k < 6; k++) {
				double a = k * Math.PI / 3;
				Scheduler.schedule(166 + k * 3, () -> boom(w, t.x + Math.cos(a) * 9, t.y, t.z + Math.sin(a) * 9, 5.0f));
			}
		}
	}

	/** 8 météores enflammés. */
	public static class MeteorShower extends StratagemItem {
		public MeteorShower() { super(20 * 120, Rarity.EPIC); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Hover h = new Hover(w, p, t, 85, 0, 60 + 8 * 14 + 90);
			marker(w, t, 60);
			for (int i = 0; i < 8; i++) {
				Scheduler.schedule(60 + i * 14, () -> {
					double a = w.random.nextDouble() * Math.PI * 2;
					double r = w.random.nextDouble() * 14.0;
					Vec3d from = new Vec3d(t.x + Math.cos(a) * r, t.y + h.alt - 3, t.z + Math.sin(a) * r);
					drop(w, from, Items.MAGMA_BLOCK, e -> w.createExplosion(null, e.impact().x, e.impact().y,
						e.impact().z, 5.5f, true, World.ExplosionSourceType.TNT));
				});
			}
		}
	}

	/** Un obus qui éclate en 8 explosions en couronne. */
	public static class ClusterStrike extends StratagemItem {
		public ClusterStrike() { super(20 * 40, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Hover h = new Hover(w, p, t, 55, 15, 160);
			marker(w, t, 50);
			Scheduler.schedule(50, () -> drop(w, h.above(t), ModItems.ORBITAL_SHELL, e -> {
				Vec3d c = e.impact();
				boom(w, c.x, c.y, c.z, 3.0f);
				for (int k = 0; k < 8; k++) {
					double a = k * Math.PI / 4;
					Scheduler.schedule(4 + k * 3, () -> boom(w, c.x + Math.cos(a) * 6, c.y, c.z + Math.sin(a) * 6, 2.5f));
				}
			}));
		}
	}

	/** Le vaisseau passe et sème 16 bombes en tapis. */
	public static class CarpetBombing extends StratagemItem {
		public CarpetBombing() { super(20 * 70, Rarity.EPIC); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Pass ps = new Pass(w, p, t, 45, 2.8, 140);
			for (int i = 0; i < 16; i++) {
				double along = (i - 7.5) * 3.5;
				double lat = (w.random.nextDouble() - 0.5) * 4.0;
				Vec3d from = ps.air(along, lat);
				Scheduler.schedule(ps.tickAt(along), () -> drop(w, from, ModItems.ORBITAL_SHELL,
					e -> boom(w, e.impact().x, e.impact().y, e.impact().z, 3.0f)));
			}
		}
	}

	/** Mitraillage : 30 petites explosions qui ne détruisent pas les blocs. */
	public static class StrafingRun extends StratagemItem {
		public StrafingRun() { super(20 * 35, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Pass ps = new Pass(w, p, t, 30, 3.0, 120);
			for (int i = 0; i < 30; i++) {
				double along = (i - 14.5) * 2.2;
				double lat = (i % 2 == 0) ? 1.5 : -1.5;
				Vec3d g = ps.ground(along, lat);
				Vec3d a = ps.air(along, lat);
				Scheduler.schedule(ps.tickAt(along), () -> {
					double y = surface(w, g.x, g.z);
					beam(w, a, new Vec3d(g.x, y, g.z), ParticleTypes.CRIT, 1.5);
					w.createExplosion(null, g.x, y, g.z, 1.6f, World.ExplosionSourceType.NONE);
				});
			}
		}
	}

	/** Un mur d'obus incendiaires en travers de la trajectoire. */
	public static class NapalmWall extends StratagemItem {
		public NapalmWall() { super(20 * 60, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Pass ps = new Pass(w, p, t, 35, 2.4, 110);
			int tick = ps.tickAt(0);
			for (int i = 0; i < 12; i++) {
				Vec3d from = ps.air(0, (i - 5.5) * 2.2);
				Scheduler.schedule(tick + i, () -> drop(w, from, ModItems.INCENDIARY_SHELL,
					e -> w.createExplosion(null, e.impact().x, e.impact().y, e.impact().z, 2.2f, true,
						World.ExplosionSourceType.TNT)));
			}
		}
	}

	// ================= effets spéciaux =================

	/** Onde de choc : projette tout ce qui n'est pas un joueur. */
	public static class Shockwave extends StratagemItem {
		public Shockwave() { super(20 * 50, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Hover h = new Hover(w, p, t, 40, 15, 130);
			marker(w, t, 40);
			Scheduler.schedule(40, () -> drop(w, h.above(t), Items.ANVIL, e -> {
				Vec3d c = e.impact();
				w.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 1, c.z, 1, 0, 0, 0, 0);
				w.playSound(null, c.x, c.y, c.z, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.HOSTILE, 4.0f, 0.7f);
				Box box = new Box(c.x - 14, c.y - 5, c.z - 14, c.x + 14, c.y + 8, c.z + 14);
				for (LivingEntity en : w.getEntitiesByClass(LivingEntity.class, box, x -> !(x instanceof PlayerEntity))) {
					Vec3d away = en.getPos().subtract(c);
					Vec3d v = away.normalize().multiply(2.2).add(0, 0.9, 0);
					en.setVelocity(v);
					en.velocityModified = true;
					en.damage(w.getDamageSources().magic(), 6.0f);
				}
			}));
		}
	}

	/** Puits gravitationnel : attire les créatures pendant 5 s, puis explose. */
	public static class GravityWell extends StratagemItem {
		public GravityWell() { super(20 * 90, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Hover h = new Hover(w, p, t, 40, 15, 260);
			marker(w, t, 40);
			Scheduler.schedule(40, () -> drop(w, h.above(t), Items.CRYING_OBSIDIAN, e -> {
				Vec3d c = e.impact();
				repeat(2, 100, 0, () -> {
					Box box = new Box(c.x - 14, c.y - 6, c.z - 14, c.x + 14, c.y + 10, c.z + 14);
					for (LivingEntity en : w.getEntitiesByClass(LivingEntity.class, box, x -> !(x instanceof PlayerEntity))) {
						Vec3d to = c.add(0, 1, 0).subtract(en.getPos());
						if (to.lengthSquared() > 1.0) {
							en.setVelocity(en.getVelocity().multiply(0.6).add(to.normalize().multiply(0.35)));
							en.velocityModified = true;
						}
					}
					w.spawnParticles(ParticleTypes.PORTAL, c.x, c.y + 1, c.z, 30, 2.5, 2.5, 2.5, 0.5);
				});
				Scheduler.schedule(104, () -> boom(w, c.x, c.y + 1, c.z, 6.0f));
			}));
		}
	}

	/** Impulsion EMP : paralyse presque les créatures proches pendant 10 s. */
	public static class EmpPulse extends StratagemItem {
		public EmpPulse() { super(20 * 60, Rarity.UNCOMMON); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Hover h = new Hover(w, p, t, 40, 15, 130);
			marker(w, t, 40);
			Scheduler.schedule(40, () -> drop(w, h.above(t), Items.LIGHTNING_ROD, e -> {
				Vec3d c = e.impact();
				for (int k = -1; k <= 1; k++) {
					lightning(w, c.x + k * 3, c.y, c.z);
				}
				w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y + 1, c.z, 150, 6, 2, 6, 0.2);
				Box box = new Box(c.x - 14, c.y - 5, c.z - 14, c.x + 14, c.y + 8, c.z + 14);
				for (LivingEntity en : w.getEntitiesByClass(LivingEntity.class, box, x -> !(x instanceof PlayerEntity))) {
					en.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 200, 4));
					en.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 200, 1));
					en.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 200, 0));
				}
			}));
		}
	}

	/** Nuage toxique : empoisonne les créatures (pas les joueurs) pendant 10 s. */
	public static class ToxicCloud extends StratagemItem {
		public ToxicCloud() { super(20 * 60, Rarity.UNCOMMON); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Hover h = new Hover(w, p, t, 35, 15, 130);
			marker(w, t, 40);
			Scheduler.schedule(40, () -> drop(w, h.above(t), Items.SPIDER_EYE, e -> {
				Vec3d c = e.impact();
				repeat(10, 200, 0, () -> {
					w.spawnParticles(ParticleTypes.SNEEZE, c.x, c.y + 1.2, c.z, 50, 3.5, 1.2, 3.5, 0.01);
					Box box = new Box(c.x - 8, c.y - 3, c.z - 8, c.x + 8, c.y + 5, c.z + 8);
					for (LivingEntity en : w.getEntitiesByClass(LivingEntity.class, box, x -> !(x instanceof PlayerEntity))) {
						en.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 60, 1));
						en.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0));
					}
				});
			}));
		}
	}

	/** Laser qui balaie la zone sur 24 blocs pendant 10 s. */
	public static class SweepingLaser extends StratagemItem {
		public SweepingLaser() { super(20 * 100, Rarity.EPIC); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Hover h = new Hover(w, p, t, 70, 20, 40 + 200 + 60);
			marker(w, t, 40);
			for (int i = 0; i < 200; i += 2) {
				double along = -12 + 24.0 * i / 200.0;
				Vec3d c = t.add(h.dir.multiply(along));
				Scheduler.schedule(40 + i, () -> {
					beam(w, h.muzzle, c, ParticleTypes.END_ROD, 2.0);
					w.spawnParticles(ParticleTypes.FLAME, c.x, c.y + 0.2, c.z, 6, 0.8, 0.2, 0.8, 0.02);
					Box box = new Box(c.x - 3.5, c.y - 2, c.z - 3.5, c.x + 3.5, c.y + 4, c.z + 3.5);
					for (LivingEntity en : w.getEntitiesByClass(LivingEntity.class, box, x -> !(x instanceof PlayerEntity))) {
						en.damage(w.getDamageSources().magic(), 2.5f);
						en.setOnFireFor(3);
					}
				});
			}
		}
	}

	// ================= défenses =================

	/** Tourelle automatique : tire sur les monstres à 20 blocs pendant 40 s. */
	public static class SentryTurret extends StratagemItem {
		public SentryTurret() { super(20 * 120, Rarity.UNCOMMON); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Hover h = new Hover(w, p, t, 35, 15, 140);
			marker(w, t, 40);
			Scheduler.schedule(40, () -> drop(w, h.above(t), Items.DISPENSER, e -> turret(w, e, Blocks.DISPENSER, false)));
		}
	}

	/** Mortier automatique : bombarde les monstres à 45 blocs pendant 50 s. */
	public static class MortarPost extends StratagemItem {
		public MortarPost() { super(20 * 120, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Hover h = new Hover(w, p, t, 35, 15, 140);
			marker(w, t, 40);
			Scheduler.schedule(40, () -> drop(w, h.above(t), Items.CAULDRON, e -> turret(w, e, Blocks.CAULDRON, true)));
		}
	}

	/** Dôme de bouclier : détruit les projectiles hostiles pendant 15 s. */
	public static class ShieldDome extends StratagemItem {
		public ShieldDome() { super(20 * 90, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Hover h = new Hover(w, p, t, 35, 15, 140);
			marker(w, t, 40);
			Scheduler.schedule(40, () -> drop(w, h.above(t), Items.HEART_OF_THE_SEA, e -> dome(w, e.impact())));
		}
	}

	/** Champ de mines : 8 plaques de pression explosives. */
	public static class MineField extends StratagemItem {
		public MineField() { super(20 * 90, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Hover h = new Hover(w, p, t, 35, 15, 140);
			marker(w, t, 40);
			Scheduler.schedule(40, () -> drop(w, h.above(t), Items.TNT, e -> mines(w, e.impact())));
		}
	}

	// ================= caisses =================

	public static class AmmoCrate extends StratagemItem {
		public AmmoCrate() { super(20 * 45, Rarity.UNCOMMON); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Pass ps = new Pass(w, p, t, 38, 2.0, 110);
			Scheduler.schedule(ps.tickAt(0), () -> drop(w, ps.air(0, 0), Items.BARREL, e -> crate(w, e,
				new ItemStack(ModItems.AMMO_PACK, 16), new ItemStack(Items.ARROW, 64), new ItemStack(Items.GUNPOWDER, 16))));
		}
	}

	public static class GearCrate extends StratagemItem {
		public GearCrate() { super(20 * 120, Rarity.RARE); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Pass ps = new Pass(w, p, t, 38, 2.0, 110);
			Scheduler.schedule(ps.tickAt(0), () -> drop(w, ps.air(0, 0), Items.BARREL, e -> crate(w, e,
				new ItemStack(Items.IRON_HELMET), new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.IRON_LEGGINGS),
				new ItemStack(Items.IRON_BOOTS), new ItemStack(Items.SHIELD), new ItemStack(Items.IRON_SWORD),
				new ItemStack(Items.GOLDEN_APPLE, 2), new ItemStack(ModItems.AMMO_PACK, 4))));
		}
	}

	public static class MedicalCrate extends StratagemItem {
		public MedicalCrate() { super(20 * 90, Rarity.UNCOMMON); }

		@Override
		protected void activate(ServerWorld w, ServerPlayerEntity p, Vec3d t) {
			Pass ps = new Pass(w, p, t, 38, 2.0, 110);
			Scheduler.schedule(ps.tickAt(0), () -> drop(w, ps.air(0, 0), Items.BARREL, e -> crate(w, e,
				new ItemStack(Items.GOLDEN_APPLE, 6), new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1),
				new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.MILK_BUCKET, 2),
				new ItemStack(Items.GLISTERING_MELON_SLICE, 8))));
		}
	}
}
