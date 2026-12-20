package com.skycommand.client;

import com.skycommand.ModItems;
import com.skycommand.net.CallStratagemPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.Map;

/**
 * Terminal tactique : maintenez la touche (V par défaut), saisissez le code avec les flèches du clavier.
 * Quand le code est bon, une balise est ajoutée à l'inventaire : lancez-la avec le clic droit.
 */
public final class TerminalClient {
	public static final KeyBinding KEY = KeyBindingHelper.registerKeyBinding(
		new KeyBinding("key.skycommand.terminal", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "category.skycommand"));

	private static final int[] ARROWS = {GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT};
	private static final char[] CHARS = {'U', 'D', 'L', 'R'};
	private static final boolean[] PREV = new boolean[4];
	private static final StringBuilder INPUT = new StringBuilder();
	private static boolean active = false;

	private TerminalClient() {}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(TerminalClient::tick);
		HudRenderCallback.EVENT.register(TerminalClient::render);
	}

	private static void tick(MinecraftClient mc) {
		active = false;
		if (mc.player == null || mc.currentScreen != null || !KEY.isPressed()) {
			INPUT.setLength(0);
			return;
		}
		active = true;
		long window = mc.getWindow().getHandle();
		for (int i = 0; i < 4; i++) {
			boolean down = InputUtil.isKeyPressed(window, ARROWS[i]);
			if (down && !PREV[i]) {
				press(mc, CHARS[i]);
			}
			PREV[i] = down;
		}
	}

	private static void press(MinecraftClient mc, char c) {
		INPUT.append(c);
		String s = INPUT.toString();
		String match = null;
		boolean prefix = false;
		for (Map.Entry<String, String> e : ModItems.STRATAGEM_CODES.entrySet()) {
			if (e.getValue().equals(s)) {
				match = e.getKey();
			}
			if (e.getValue().startsWith(s)) {
				prefix = true;
			}
		}
		if (match != null) {
			ClientPlayNetworking.send(new CallStratagemPayload(match));
			INPUT.setLength(0);
			mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.6f, 1.4f);
		} else if (!prefix) {
			INPUT.setLength(0);
			mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.4f, 0.6f);
		} else {
			mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.4f, 1.8f);
		}
	}

	private static String arrows(String code) {
		StringBuilder sb = new StringBuilder();
		for (char c : code.toCharArray()) {
			sb.append(switch (c) {
				case 'U' -> "\u2191";
				case 'D' -> "\u2193";
				case 'L' -> "\u2190";
				default -> "\u2192";
			});
		}
		return sb.toString();
	}

	private static boolean owns(MinecraftClient mc, Item item) {
		if (mc.player.isCreative()) {
			return true;
		}
		for (int i = 0; i < mc.player.getInventory().size(); i++) {
			if (mc.player.getInventory().getStack(i).isOf(item)) {
				return true;
			}
		}
		return false;
	}

	private static void render(DrawContext ctx, RenderTickCounter tickCounter) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (!active || mc.player == null) {
			return;
		}
		TextRenderer tr = mc.textRenderer;
		int x0 = 12;
		int y = 36;
		int colW = 244;
		int perCol = 17;
		int total = ModItems.STRATAGEM_CODES.size();
		int cols = (total + perCol - 1) / perCol;
		int rowsShown = Math.min(total, perCol);
		ctx.fill(x0 - 6, y - 6, x0 + cols * colW - 6, y + 18 + rowsShown * 12 + 18, 0xB0101418);
		ctx.drawText(tr, Text.translatable("hud.skycommand.terminal"), x0, y, 0xFFD34D, true);
		String typed = INPUT.toString();
		int index = 0;
		for (Map.Entry<String, String> e : ModItems.STRATAGEM_CODES.entrySet()) {
			int col = index / perCol;
			int row = index % perCol;
			int x = x0 + col * colW;
			int ry = y + 16 + row * 12;
			Item item = ModItems.STRATAGEMS.get(e.getKey());
			boolean cooling = mc.player.getItemCooldownManager().isCoolingDown(item);
			boolean owned = owns(mc, item);
			boolean possible = e.getValue().startsWith(typed);
			int nameColor = (!owned || cooling) ? 0x777777 : (possible ? 0xFFFFFF : 0x666666);
			ctx.drawText(tr, Text.translatable("item.skycommand." + e.getKey()), x, ry, nameColor, false);
			String full = arrows(e.getValue());
			int done = possible ? typed.length() : 0;
			String doneStr = full.substring(0, done);
			String restStr = full.substring(done);
			int cx = x + 152;
			ctx.drawText(tr, doneStr, cx, ry, 0xFFD34D, false);
			ctx.drawText(tr, restStr, cx + tr.getWidth(doneStr), ry, possible ? 0xCCCCCC : 0x555555, false);
			if (cooling) {
				ctx.drawText(tr, "\u231B", x + 215, ry, 0x999999, false);
			} else if (!owned) {
				ctx.drawText(tr, "\u2716", x + 215, ry, 0xAA4444, false);
			}
			index++;
		}
		ctx.drawText(tr, Text.translatable("hud.skycommand.input", arrows(typed)), x0, y + 20 + rowsShown * 12, 0x9BE564, false);
	}
}
