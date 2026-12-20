package com.skycommand.net;

import com.skycommand.ModItems;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class ServerHandlers {
	private ServerHandlers() {}

	public static void register() {
		ServerPlayNetworking.registerGlobalReceiver(CallStratagemPayload.ID,
			(payload, context) -> handle(context.player(), payload.id()));
	}

	private static boolean hasItem(ServerPlayerEntity p, Item item) {
		for (int i = 0; i < p.getInventory().size(); i++) {
			if (p.getInventory().getStack(i).isOf(item)) {
				return true;
			}
		}
		return false;
	}

	private static void handle(ServerPlayerEntity p, String id) {
		Item item = ModItems.STRATAGEMS.get(id);
		if (item == null) {
			return;
		}
		if (!p.isCreative() && !hasItem(p, item)) {
			p.sendMessage(Text.translatable("message.skycommand.no_module").formatted(Formatting.RED), true);
			return;
		}
		if (p.getItemCooldownManager().isCoolingDown(item)) {
			p.sendMessage(Text.translatable("message.skycommand.cooldown").formatted(Formatting.RED), true);
			return;
		}
		ItemStack beacon = new ItemStack(ModItems.BEACON);
		NbtCompound nbt = new NbtCompound();
		nbt.putString("stratagem", id);
		beacon.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
		beacon.set(DataComponentTypes.CUSTOM_NAME,
			Text.translatable("item.skycommand.stratagem_beacon.named", Text.translatable("item.skycommand." + id))
				.styled(s -> s.withItalic(false)));
		p.getInventory().offerOrDrop(beacon);
		p.sendMessage(Text.translatable("message.skycommand.beacon_ready").formatted(Formatting.GREEN), true);
	}
}
