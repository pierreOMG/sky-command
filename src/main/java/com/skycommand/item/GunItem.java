package com.skycommand.item;

import com.skycommand.ModItems;
import com.skycommand.net.RecoilPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/**
 * Arme à distance avec chargeur, rechargement (Maj + clic droit, consomme un « pack de munitions »),
 * recul et flash de bouche. Les armes automatiques tirent tant que le clic droit est maintenu.
 */
public abstract class GunItem extends Item {
	private static final int MAX_USE = 72000;
	private final int magSize;
	private final int reloadTicks;
	private final int fireInterval;
	private final boolean automatic;
	private final float recoil;

	protected GunItem(Rarity rarity, int magSize, int reloadTicks, int fireInterval, boolean automatic, float recoil) {
		super(new Item.Settings().maxCount(1).rarity(rarity));
		this.magSize = magSize;
		this.reloadTicks = reloadTicks;
		this.fireInterval = fireInterval;
		this.automatic = automatic;
		this.recoil = recoil;
	}

	/** L'effet du tir (rayon, projectile, flammes...). */
	protected abstract void fire(ServerWorld world, ServerPlayerEntity player);

	// ---------- munitions ----------
	public int getAmmo(ItemStack stack) {
		NbtCompound nbt = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
		return nbt.contains("ammo") ? nbt.getInt("ammo") : magSize;
	}

	private void setAmmo(ItemStack stack, int ammo) {
		NbtCompound nbt = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
		nbt.putInt("ammo", ammo);
		stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
	}

	private static boolean takeAmmoPack(PlayerEntity player) {
		Inventory inv = player.getInventory();
		for (int i = 0; i < inv.size(); i++) {
			ItemStack s = inv.getStack(i);
			if (s.isOf(ModItems.AMMO_PACK)) {
				s.decrement(1);
				return true;
			}
		}
		return false;
	}

	// ---------- utilisation ----------
	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);

		if (player.isSneaking()) {
			return reload(world, player, stack);
		}
		if (automatic) {
			player.setCurrentHand(hand);
			return TypedActionResult.consume(stack);
		}
		if (world instanceof ServerWorld sw && player instanceof ServerPlayerEntity sp) {
			tryFire(sw, sp, stack);
		}
		player.getItemCooldownManager().set(this, fireInterval);
		return TypedActionResult.success(stack, world.isClient());
	}

	private TypedActionResult<ItemStack> reload(World world, PlayerEntity player, ItemStack stack) {
		if (getAmmo(stack) >= magSize) {
			return TypedActionResult.fail(stack);
		}
		if (!world.isClient) {
			if (!player.isCreative() && !takeAmmoPack(player)) {
				player.sendMessage(Text.translatable("message.skycommand.no_ammo_pack").formatted(Formatting.RED), true);
				return TypedActionResult.fail(stack);
			}
			setAmmo(stack, magSize);
			world.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE, SoundCategory.PLAYERS, 1.0f, 1.3f);
			player.sendMessage(Text.translatable("message.skycommand.reloaded"), true);
		}
		player.getItemCooldownManager().set(this, reloadTicks);
		return TypedActionResult.success(stack, world.isClient());
	}

	private boolean tryFire(ServerWorld w, ServerPlayerEntity p, ItemStack stack) {
		int ammo = getAmmo(stack);
		if (ammo <= 0) {
			w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BLOCK_DISPENSER_FAIL,
				SoundCategory.PLAYERS, 0.8f, 1.4f);
			p.sendMessage(Text.translatable("message.skycommand.empty").formatted(Formatting.RED), true);
			return false;
		}
		fire(w, p);
		muzzleFlash(w, p);
		if (recoil > 0.0f) {
			ServerPlayNetworking.send(p, new RecoilPayload(recoil));
		}
		setAmmo(stack, ammo - 1);
		p.sendMessage(Text.translatable("message.skycommand.ammo", ammo - 1, magSize), true);
		return true;
	}

	@Override
	public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
		if (!automatic) {
			return;
		}
		if (!(world instanceof ServerWorld sw) || !(user instanceof ServerPlayerEntity sp)) {
			return;
		}
		int used = MAX_USE - remainingUseTicks;
		if (used % fireInterval == 0) {
			if (!tryFire(sw, sp, stack)) {
				sp.stopUsingItem();
			}
		}
	}

	@Override
	public UseAction getUseAction(ItemStack stack) {
		return UseAction.NONE;
	}

	// Selon la version, la méthode a un ou deux paramètres : on fournit les deux.
	public int getMaxUseTime(ItemStack stack) {
		return MAX_USE;
	}

	public int getMaxUseTime(ItemStack stack, LivingEntity user) {
		return MAX_USE;
	}

	/** Évite l'animation « on ressort l'arme » à chaque tir (le nombre de munitions change l'objet). */
	public boolean allowComponentsUpdateAnimation(PlayerEntity player, Hand hand, ItemStack oldStack, ItemStack newStack) {
		return false;
	}

	// ---------- barre de munitions ----------
	@Override
	public boolean isItemBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getItemBarStep(ItemStack stack) {
		return Math.round(13.0f * getAmmo(stack) / (float) magSize);
	}

	@Override
	public int getItemBarColor(ItemStack stack) {
		return getAmmo(stack) > 0 ? 0x4FC3F7 : 0xE53935;
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable(this.getTranslationKey() + ".tooltip").formatted(Formatting.GRAY));
		tooltip.add(Text.translatable("tooltip.skycommand.ammo", getAmmo(stack), magSize).formatted(Formatting.AQUA));
		tooltip.add(Text.translatable("tooltip.skycommand.reload").formatted(Formatting.DARK_GRAY));
	}

	// ---------- effets ----------
	protected static void sound(ServerWorld w, ServerPlayerEntity p, SoundEvent s, float volume, float pitch) {
		w.playSound(null, p.getX(), p.getEyeY(), p.getZ(), s, SoundCategory.PLAYERS, volume, pitch);
	}

	protected static void muzzleFlash(ServerWorld w, ServerPlayerEntity p) {
		Vec3d dir = p.getRotationVec(1.0f);
		Vec3d right = dir.crossProduct(new Vec3d(0, 1, 0)).normalize();
		Vec3d m = p.getEyePos().add(dir.multiply(1.0)).add(right.multiply(0.28)).add(0, -0.18, 0);
		w.spawnParticles(ParticleTypes.FLAME, m.x, m.y, m.z, 2, 0.02, 0.02, 0.02, 0.01);
		w.spawnParticles(ParticleTypes.SMOKE, m.x, m.y, m.z, 2, 0.03, 0.03, 0.03, 0.01);
	}
}
