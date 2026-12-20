package com.skycommand.item;

import com.skycommand.Scheduler;
import com.skycommand.entity.PayloadEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;
import java.util.function.Consumer;

/** Base d'un stratagème : clic droit sur un bloc visé (100 blocs max) pour lancer la balise. */
public abstract class StratagemItem extends Item {
	private static final double RANGE = 100.0;
	private final int cooldownTicks;

	protected StratagemItem(int cooldownTicks, Rarity rarity) {
		super(new Item.Settings().maxCount(1).rarity(rarity));
		this.cooldownTicks = cooldownTicks;
	}

	/** Appelé côté serveur une fois la cible validée. */
	protected abstract void activate(ServerWorld world, ServerPlayerEntity player, Vec3d target);

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		HitResult hit = player.raycast(RANGE, 0.0f, false);

		if (hit.getType() != HitResult.Type.BLOCK) {
			if (!world.isClient) {
				player.sendMessage(Text.translatable("message.skycommand.no_target").formatted(Formatting.RED), true);
			}
			return TypedActionResult.fail(stack);
		}

		if (world instanceof ServerWorld serverWorld && player instanceof ServerPlayerEntity sp) {
			trigger(serverWorld, sp, hit.getPos());
		}

		player.getItemCooldownManager().set(this, cooldownTicks);
		return TypedActionResult.success(stack, world.isClient());
	}

	/** Déclenche le stratagème sur la cible donnée (clic droit direct ou balise lancée). */
	public void trigger(ServerWorld world, ServerPlayerEntity player, Vec3d target) {
		world.playSound(null, player.getX(), player.getY(), player.getZ(),
			SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 1.0f, 1.4f);
		player.sendMessage(Text.translatable("message.skycommand.inbound", this.getName())
			.formatted(Formatting.YELLOW), true);
		activate(world, player, target);
		player.getItemCooldownManager().set(this, cooldownTicks);
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable(this.getTranslationKey() + ".tooltip").formatted(Formatting.GRAY));
	}

	// ---------- outils communs ----------

	/** Direction horizontale dans laquelle regarde le joueur. */
	protected static Vec3d dirOf(ServerPlayerEntity p) {
		return Vec3d.fromPolar(0.0f, p.getYaw()).normalize();
	}

	/** Altitude du vaisseau au-dessus de la cible, limitée par le plafond du monde. */
	protected static double altitude(ServerWorld w, Vec3d t, double wanted) {
		return Math.max(12.0, Math.min(wanted, w.getTopY() - 4 - t.y));
	}

	/** Fumée + flammes sur la balise pendant la durée donnée. */
	protected static void marker(ServerWorld w, Vec3d t, int durationTicks) {
		for (int i = 0; i < durationTicks; i += 4) {
			Scheduler.schedule(i, () -> {
				w.spawnParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, t.x, t.y + 0.1, t.z, 2, 0.1, 0.0, 0.1, 0.01);
				w.spawnParticles(ParticleTypes.FLAME, t.x, t.y + 0.1, t.z, 3, 0.15, 0.05, 0.15, 0.02);
			});
		}
	}

	/** Trace une ligne de particules (faisceau) entre deux points. */
	protected static void beam(ServerWorld w, Vec3d a, Vec3d b, ParticleEffect fx, double step) {
		Vec3d d = b.subtract(a);
		double len = d.length();
		if (len < 0.01) return;
		Vec3d s = d.normalize().multiply(step);
		int n = (int) (len / step);
		Vec3d c = a;
		for (int i = 0; i < n; i++) {
			w.spawnParticles(fx, c.x, c.y, c.z, 1, 0, 0, 0, 0);
			c = c.add(s);
		}
	}

	/** Largue une charge visible depuis le vaisseau ; l'action s'exécute à l'impact. */
	protected static void drop(ServerWorld w, Vec3d from, Item item, Consumer<PayloadEntity> impact) {
		PayloadEntity.drop(w, from, new Vec3d(0, -0.8, 0), item, impact);
		w.playSound(null, from.x, from.y, from.z, SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH,
			SoundCategory.HOSTILE, 4.0f, 0.5f);
	}

	protected static void boom(ServerWorld w, double x, double y, double z, float power) {
		w.createExplosion(null, x, y, z, power, World.ExplosionSourceType.TNT);
	}

	protected static void lightning(ServerWorld w, double x, double y, double z) {
		LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(w);
		if (bolt != null) {
			bolt.refreshPositionAfterTeleport(x, y, z);
			bolt.setCosmetic(true);
			w.spawnEntity(bolt);
		}
	}
}
