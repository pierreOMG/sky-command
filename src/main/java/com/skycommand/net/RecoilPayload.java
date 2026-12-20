package com.skycommand.net;

import com.skycommand.SkyCommandMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Envoyé par le serveur pour faire relever légèrement la caméra du joueur qui tire. */
public record RecoilPayload(float pitch) implements CustomPayload {
	public static final CustomPayload.Id<RecoilPayload> ID =
		new CustomPayload.Id<>(Identifier.of(SkyCommandMod.MOD_ID, "recoil"));
	public static final PacketCodec<RegistryByteBuf, RecoilPayload> CODEC =
		PacketCodec.tuple(PacketCodecs.FLOAT, RecoilPayload::pitch, RecoilPayload::new);

	@Override
	public CustomPayload.Id<? extends CustomPayload> getId() {
		return ID;
	}
}
