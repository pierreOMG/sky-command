package com.skycommand.item;

import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** Tir instantané : un rayon qui s'arrête au premier bloc ou à la première créature touchée. */
public final class Hitscan {
	public record Hit(Vec3d pos, LivingEntity entity) {}

	private Hitscan() {}

	public static Hit shoot(ServerWorld w, PlayerEntity p, Vec3d dir, double range, float damage, ParticleEffect trail) {
		Vec3d start = p.getEyePos();
		Vec3d end = start.add(dir.multiply(range));
		BlockHitResult bh = w.raycast(new RaycastContext(start, end,
			RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, p));
		Vec3d blockEnd = bh.getType() == HitResult.Type.MISS ? end : bh.getPos();

		EntityHitResult eh = ProjectileUtil.raycast(p, start, blockEnd,
			new Box(start, blockEnd).expand(1.0),
			e -> !e.isSpectator() && e.isAlive() && e instanceof LivingEntity,
			blockEnd.squaredDistanceTo(start));

		Vec3d hitPos = eh != null ? eh.getPos() : blockEnd;
		LivingEntity target = null;
		if (eh != null && eh.getEntity() instanceof LivingEntity le) {
			target = le;
			le.timeUntilRegen = 0; // permet aux tirs rapprochés (plombs, cadence) de tous compter
			le.damage(w.getDamageSources().playerAttack(p), damage);
			w.spawnParticles(ParticleTypes.CRIT, hitPos.x, hitPos.y, hitPos.z, 4, 0.1, 0.1, 0.1, 0.1);
		} else if (bh.getType() == HitResult.Type.BLOCK) {
			// Éclats du bloc touché
			BlockState state = w.getBlockState(bh.getBlockPos());
			w.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, state),
				hitPos.x, hitPos.y, hitPos.z, 8, 0.08, 0.08, 0.08, 0.05);
			w.spawnParticles(ParticleTypes.SMOKE, hitPos.x, hitPos.y, hitPos.z, 1, 0.0, 0.0, 0.0, 0.01);
		}
		line(w, start.add(dir.multiply(0.8)).add(0, -0.1, 0), hitPos, trail);
		return new Hit(hitPos, target);
	}

	public static void line(ServerWorld w, Vec3d a, Vec3d b, ParticleEffect fx) {
		Vec3d d = b.subtract(a);
		double len = d.length();
		if (len < 0.01) return;
		Vec3d step = d.normalize().multiply(0.6);
		int n = (int) (len / 0.6);
		Vec3d cur = a;
		for (int i = 0; i < n; i++) {
			w.spawnParticles(fx, cur.x, cur.y, cur.z, 1, 0, 0, 0, 0);
			cur = cur.add(step);
		}
	}
}
