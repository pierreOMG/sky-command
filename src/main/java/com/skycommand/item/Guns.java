package com.skycommand.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/** Les 8 armes de Sky Command. Constructeur : rareté, chargeur, rechargement, cadence, automatique, recul. */
public final class Guns {
	private Guns() {}

	/** Fusil automatique précis. */
	public static class PulseRifle extends GunItem {
		public PulseRifle() { super(Rarity.UNCOMMON, 30, 50, 4, true, 0.7f); }

		@Override
		protected void fire(ServerWorld w, ServerPlayerEntity p) {
			Hitscan.shoot(w, p, p.getRotationVec(1.0f), 70, 6.0f, ParticleTypes.ELECTRIC_SPARK);
			sound(w, p, SoundEvents.ENTITY_BLAZE_SHOOT, 0.5f, 2.0f);
		}
	}

	/** Arme de poing, semi-automatique. */
	public static class Sidearm extends GunItem {
		public Sidearm() { super(Rarity.COMMON, 12, 30, 7, false, 1.2f); }

		@Override
		protected void fire(ServerWorld w, ServerPlayerEntity p) {
			Hitscan.shoot(w, p, p.getRotationVec(1.0f), 40, 4.5f, ParticleTypes.CRIT);
			sound(w, p, SoundEvents.ENTITY_ARROW_SHOOT, 0.6f, 1.6f);
		}
	}

	/** 8 plombs, très fort de près. */
	public static class ScatterGun extends GunItem {
		public ScatterGun() { super(Rarity.UNCOMMON, 6, 60, 25, false, 4.0f); }

		@Override
		protected void fire(ServerWorld w, ServerPlayerEntity p) {
			Vec3d fwd = p.getRotationVec(1.0f);
			for (int i = 0; i < 8; i++) {
				Vec3d d = fwd.add(w.random.nextGaussian() * 0.07, w.random.nextGaussian() * 0.07, w.random.nextGaussian() * 0.07).normalize();
				Hitscan.shoot(w, p, d, 24, 3.0f, ParticleTypes.SMOKE);
			}
			sound(w, p, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 0.5f, 1.8f);
		}
	}

	/** Décharge électrique qui rebondit sur 3 monstres proches. */
	public static class ArcCaster extends GunItem {
		public ArcCaster() { super(Rarity.RARE, 12, 60, 18, false, 1.5f); }

		@Override
		protected void fire(ServerWorld w, ServerPlayerEntity p) {
			Hitscan.Hit hit = Hitscan.shoot(w, p, p.getRotationVec(1.0f), 40, 7.0f, ParticleTypes.ELECTRIC_SPARK);
			if (hit.entity() != null) {
				LivingEntity first = hit.entity();
				List<LivingEntity> near = w.getEntitiesByClass(LivingEntity.class, first.getBoundingBox().expand(6.0),
					e -> e instanceof Monster && e != first && e.isAlive());
				int n = 0;
				for (LivingEntity e : near) {
					if (n++ >= 3) break;
					Hitscan.line(w, hit.pos(), e.getPos().add(0, e.getHeight() / 2, 0), ParticleTypes.ELECTRIC_SPARK);
					e.damage(w.getDamageSources().playerAttack(p), 5.0f);
				}
			}
			sound(w, p, SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, 0.4f, 2.0f);
		}
	}

	/** Un seul tir très puissant, portée énorme, repousse la cible. */
	public static class RailCannon extends GunItem {
		public RailCannon() { super(Rarity.EPIC, 3, 90, 70, false, 6.0f); }

		@Override
		protected void fire(ServerWorld w, ServerPlayerEntity p) {
			Vec3d dir = p.getRotationVec(1.0f);
			Hitscan.Hit hit = Hitscan.shoot(w, p, dir, 120, 28.0f, ParticleTypes.END_ROD);
			if (hit.entity() != null) {
				hit.entity().takeKnockback(1.5, -dir.x, -dir.z);
			}
			w.createExplosion(null, hit.pos().x, hit.pos().y, hit.pos().z, 1.2f, World.ExplosionSourceType.NONE);
			sound(w, p, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 0.6f, 2.0f);
		}
	}

	/** Cône de flammes : maintenez le clic droit. */
	public static class Flamethrower extends GunItem {
		public Flamethrower() { super(Rarity.RARE, 100, 80, 2, true, 0.0f); }

		@Override
		protected void fire(ServerWorld w, ServerPlayerEntity p) {
			Vec3d eye = p.getEyePos();
			Vec3d dir = p.getRotationVec(1.0f);
			for (int i = 1; i <= 8; i++) {
				Vec3d pos = eye.add(dir.multiply(i));
				w.spawnParticles(ParticleTypes.FLAME, pos.x, pos.y - 0.2, pos.z, 4, 0.12 * i / 3.0, 0.12 * i / 3.0, 0.12 * i / 3.0, 0.01);
			}
			for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(8.0), x -> x != p && x.isAlive())) {
				Vec3d to = e.getPos().add(0, e.getHeight() / 2, 0).subtract(eye);
				if (to.length() <= 8.0 && to.normalize().dotProduct(dir) > 0.85) {
					e.setOnFireFor(4);
				}
			}
			sound(w, p, SoundEvents.ITEM_FIRECHARGE_USE, 0.5f, 1.2f);
		}
	}

	/** Lance une grenade qui explose après 1,5 s. */
	public static class GrenadeLauncher extends GunItem {
		public GrenadeLauncher() { super(Rarity.RARE, 4, 70, 40, false, 3.0f); }

		@Override
		protected void fire(ServerWorld w, ServerPlayerEntity p) {
			Vec3d eye = p.getEyePos();
			Vec3d dir = p.getRotationVec(1.0f);
			TntEntity grenade = new TntEntity(w, eye.x, eye.y - 0.2, eye.z, p);
			grenade.setFuse(30);
			grenade.setVelocity(dir.multiply(1.6));
			w.spawnEntity(grenade);
			sound(w, p, SoundEvents.ENTITY_SNOWBALL_THROW, 1.0f, 0.6f);
		}
	}

	/** Matraque de mêlée : ralentit et affaiblit la cible. */
	public static class StunBaton extends SwordItem {
		public StunBaton() {
			super(ToolMaterials.IRON, new Item.Settings()
				.rarity(Rarity.UNCOMMON)
				.attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.IRON, 3, -2.4f)));
		}

		@Override
		public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
			target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 3));
			target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 60, 1));
			return super.postHit(stack, target, attacker);
		}

		@Override
		public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
			tooltip.add(Text.translatable(this.getTranslationKey() + ".tooltip").formatted(Formatting.GRAY));
		}
	}
}
