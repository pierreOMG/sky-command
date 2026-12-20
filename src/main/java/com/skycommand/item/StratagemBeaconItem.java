package com.skycommand.item;

import com.skycommand.ModItems;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import com.skycommand.entity.PayloadEntity;

/** Balise obtenue après la saisie d'un code : on la lance, et le stratagème arrive là où elle atterrit. */
public class StratagemBeaconItem extends Item {
	public StratagemBeaconItem() {
		super(new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON));
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		if (world instanceof ServerWorld w && player instanceof ServerPlayerEntity sp) {
			String id = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt().getString("stratagem");
			Item it = ModItems.STRATAGEMS.get(id);
			if (!(it instanceof StratagemItem st)) {
				sp.sendMessage(Text.translatable("message.skycommand.bad_beacon").formatted(Formatting.RED), true);
				return TypedActionResult.fail(stack);
			}
			Vec3d dir = sp.getRotationVec(1.0f);
			PayloadEntity.drop(w, sp.getEyePos().add(dir.multiply(0.6)), dir.multiply(1.5), ModItems.BEACON, e -> {
				if (!sp.isRemoved()) {
					st.trigger(w, sp, e.impact());
				}
			});
			w.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ENTITY_SNOWBALL_THROW,
				SoundCategory.PLAYERS, 1.0f, 0.8f);
			if (!sp.isCreative()) {
				stack.decrement(1);
			}
		}
		return TypedActionResult.success(stack, world.isClient());
	}
}
