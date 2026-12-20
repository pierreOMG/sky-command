package com.skycommand.entity;

import com.skycommand.ModEntities;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.function.Consumer;

/** Charge qui tombe du ciel (obus, caisse, nacelle). À l'impact, elle déclenche l'action donnée. */
public class PayloadEntity extends ThrownItemEntity {
	private Consumer<PayloadEntity> onImpact;
	private Vec3d impactPos = Vec3d.ZERO;
	private BlockPos impactBlock = BlockPos.ORIGIN;

	public PayloadEntity(EntityType<? extends PayloadEntity> type, World world) {
		super(type, world);
	}

	public static PayloadEntity drop(ServerWorld w, Vec3d pos, Vec3d vel, Item item, Consumer<PayloadEntity> onImpact) {
		PayloadEntity e = new PayloadEntity(ModEntities.PAYLOAD, w);
		e.setPosition(pos);
		e.setVelocity(vel);
		e.setItem(new ItemStack(item));
		e.onImpact = onImpact;
		w.spawnEntity(e);
		return e;
	}

	/** Point exact de l'impact. */
	public Vec3d impact() {
		return impactPos;
	}

	/** Bloc libre juste au-dessus de la surface touchée. */
	public BlockPos impactBlock() {
		return impactBlock;
	}

	@Override
	protected Item getDefaultItem() {
		return Items.FIRE_CHARGE;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.getWorld() instanceof ServerWorld sw) {
			if (this.onImpact == null || this.age > 600) {
				this.discard();
				return;
			}
			sw.spawnParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 2, 0.05, 0.05, 0.05, 0.0);
			sw.spawnParticles(ParticleTypes.FLAME, getX(), getY() + 0.3, getZ(), 1, 0.02, 0.02, 0.02, 0.0);
		}
	}

	@Override
	protected void onCollision(HitResult hit) {
		super.onCollision(hit);
		if (this.getWorld().isClient) {
			return;
		}
		this.impactPos = hit.getPos();
		if (hit instanceof BlockHitResult b) {
			this.impactBlock = b.getBlockPos().offset(b.getSide());
		} else {
			this.impactBlock = BlockPos.ofFloored(hit.getPos());
		}
		Consumer<PayloadEntity> handler = this.onImpact;
		this.onImpact = null;
		this.discard();
		if (handler != null) {
			handler.accept(this);
		}
	}
}
