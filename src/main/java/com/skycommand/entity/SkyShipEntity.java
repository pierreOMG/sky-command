package com.skycommand.entity;

import com.skycommand.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Vaisseau de soutien : purement visuel, il traverse le ciel ou plane au-dessus de la cible. */
public class SkyShipEntity extends Entity {
	private int maxAge = 200;

	public SkyShipEntity(EntityType<? extends SkyShipEntity> type, World world) {
		super(type, world);
		this.noClip = true;
		this.setNoGravity(true);
	}

	public static float yawOf(Vec3d dir) {
		return (float) (MathHelper.atan2(-dir.x, dir.z) * 57.29577951308232);
	}

	public static SkyShipEntity spawn(ServerWorld w, Vec3d pos, Vec3d vel, float yaw, int maxAge) {
		SkyShipEntity ship = new SkyShipEntity(ModEntities.SKY_SHIP, w);
		ship.setPosition(pos);
		ship.setVelocity(vel);
		ship.setYaw(yaw);
		ship.prevYaw = yaw;
		ship.maxAge = maxAge;
		w.spawnEntity(ship);
		w.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENTITY_ENDER_DRAGON_FLAP, SoundCategory.NEUTRAL, 6.0f, 0.5f);
		return ship;
	}

	@Override
	public void tick() {
		super.tick();
		this.setPosition(this.getPos().add(this.getVelocity()));
		World world = this.getWorld();
		if (world.isClient) {
			Vec3d vel = this.getVelocity();
			Vec3d dir = vel.lengthSquared() > 1.0E-6 ? vel.normalize() : Vec3d.fromPolar(0.0f, this.getYaw());
			Vec3d right = new Vec3d(-dir.z, 0.0, dir.x);
			for (int s = -1; s <= 1; s += 2) {
				Vec3d p = this.getPos().subtract(dir.multiply(17.0)).add(right.multiply(6.0 * s));
				world.addParticle(ParticleTypes.FLAME, p.x, p.y, p.z, -dir.x * 0.3, 0.0, -dir.z * 0.3);
				world.addParticle(ParticleTypes.SMOKE, p.x, p.y, p.z, -dir.x * 0.1, 0.0, -dir.z * 0.1);
			}
		} else {
			if (this.age % 15 == 0) {
				world.playSound(null, getX(), getY(), getZ(), SoundEvents.ENTITY_ENDER_DRAGON_FLAP,
					SoundCategory.NEUTRAL, 4.0f, 0.5f);
			}
			if (this.age >= this.maxAge) {
				this.discard();
			}
		}
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {}

	/** Le vaisseau est immense : on l'affiche même quand sa petite boîte de collision est hors champ. */
	public boolean shouldRender(double distance) {
		return true;
	}

	/** Éphémère : ne jamais le sauvegarder. */
	public boolean shouldSave() {
		return false;
	}
}
