package com.skycommand.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/** Base des armes à distance : clic droit pour tirer (maintenir pour la cadence). */
public abstract class GunItem extends Item {
	private final int cooldownTicks;

	protected GunItem(int cooldownTicks, Rarity rarity) {
		super(new Item.Settings().maxCount(1).rarity(rarity));
		this.cooldownTicks = cooldownTicks;
	}

	protected abstract void fire(ServerWorld world, ServerPlayerEntity player);

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		if (world instanceof ServerWorld sw && player instanceof ServerPlayerEntity sp) {
			fire(sw, sp);
		}
		player.getItemCooldownManager().set(this, cooldownTicks);
		return TypedActionResult.success(stack, world.isClient());
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable(this.getTranslationKey() + ".tooltip").formatted(Formatting.GRAY));
	}

	protected static void sound(ServerWorld w, ServerPlayerEntity p, SoundEvent s, float volume, float pitch) {
		w.playSound(null, p.getX(), p.getEyeY(), p.getZ(), s, SoundCategory.PLAYERS, volume, pitch);
	}
}
