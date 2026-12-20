package com.skycommand.client;

import com.skycommand.SkyCommandMod;
import com.skycommand.entity.SkyShipEntity;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public class SkyShipRenderer extends EntityRenderer<SkyShipEntity> {
	private static final Identifier TEXTURE = Identifier.of(SkyCommandMod.MOD_ID, "textures/entity/sky_ship.png");
	private final SkyShipModel model;

	public SkyShipRenderer(EntityRendererFactory.Context ctx) {
		super(ctx);
		this.model = new SkyShipModel(ctx.getPart(SkyShipModel.LAYER));
	}

	@Override
	public Identifier getTexture(SkyShipEntity entity) {
		return TEXTURE;
	}

	/** Toujours dessiner le vaisseau, même si sa petite boîte de collision n'est pas à l'écran. */
	public boolean shouldRender(SkyShipEntity entity, Frustum frustum, double x, double y, double z) {
		return true;
	}

	@Override
	public void render(SkyShipEntity entity, float yaw, float tickDelta, MatrixStack matrices,
					   VertexConsumerProvider vertexConsumers, int light) {
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - yaw));
		matrices.scale(-1.0f, -1.0f, 1.0f);
		VertexConsumer vc = vertexConsumers.getBuffer(this.model.getLayer(TEXTURE));
		this.model.render(matrices, vc, light, OverlayTexture.DEFAULT_UV, -1);
		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}
}
