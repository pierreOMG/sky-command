package com.skycommand.net;

import com.skycommand.SkyCommandMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Envoyé par le client quand le joueur a saisi un code de stratagème valide. */
public record CallStratagemPayload(String id) implements CustomPayload {
	public static final CustomPayload.Id<CallStratagemPayload> ID =
		new CustomPayload.Id<>(Identifier.of(SkyCommandMod.MOD_ID, "call_stratagem"));
	public static final PacketCodec<RegistryByteBuf, CallStratagemPayload> CODEC =
		PacketCodec.tuple(PacketCodecs.STRING, CallStratagemPayload::id, CallStratagemPayload::new);

	@Override
	public CustomPayload.Id<? extends CustomPayload> getId() {
		return ID;
	}
}
