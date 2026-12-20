package com.skycommand.client;

import com.skycommand.SkyCommandMod;
import com.skycommand.entity.SkyShipEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Canonnière orbitale : coque grise, ailes en flèche, deux moteurs, accents cyan. Le nez pointe vers -Z. */
public class SkyShipModel extends EntityModel<SkyShipEntity> {
	public static final EntityModelLayer LAYER =
		new EntityModelLayer(Identifier.of(SkyCommandMod.MOD_ID, "sky_ship"), "main");

	private final ModelPart root;

	public SkyShipModel(ModelPart root) {
		this.root = root;
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData r = data.getRoot();

		// Coque (zone grise de la texture : v = 0)
		r.addChild("fuselage", ModelPartBuilder.create().uv(0, 0).cuboid(-3, -2, -14, 6, 4, 28), ModelTransform.NONE);
		r.addChild("nose", ModelPartBuilder.create().uv(0, 0).cuboid(-2, -1.5f, -22, 4, 3, 8), ModelTransform.NONE);
		r.addChild("wing_l", ModelPartBuilder.create().uv(0, 0).cuboid(-18, -0.5f, -2, 15, 1, 14), ModelTransform.NONE);
		r.addChild("wing_r", ModelPartBuilder.create().uv(0, 0).cuboid(3, -0.5f, -2, 15, 1, 14), ModelTransform.NONE);
		r.addChild("tip_l", ModelPartBuilder.create().uv(0, 0).cuboid(-24, -0.5f, 6, 6, 1, 8), ModelTransform.NONE);
		r.addChild("tip_r", ModelPartBuilder.create().uv(0, 0).cuboid(18, -0.5f, 6, 6, 1, 8), ModelTransform.NONE);
		r.addChild("fin", ModelPartBuilder.create().uv(0, 0).cuboid(-0.5f, -9, 6, 1, 7, 8), ModelTransform.NONE);
		r.addChild("engine_l", ModelPartBuilder.create().uv(0, 0).cuboid(-8, -2, 6, 4, 4, 10), ModelTransform.NONE);
		r.addChild("engine_r", ModelPartBuilder.create().uv(0, 0).cuboid(4, -2, 6, 4, 4, 10), ModelTransform.NONE);

		// Accents cyan (zone cyan de la texture : v = 64)
		r.addChild("canopy", ModelPartBuilder.create().uv(0, 64).cuboid(-2, -4, -12, 4, 2, 8), ModelTransform.NONE);
		r.addChild("nozzle_l", ModelPartBuilder.create().uv(0, 64).cuboid(-7.5f, -1.5f, 16, 3, 3, 1), ModelTransform.NONE);
		r.addChild("nozzle_r", ModelPartBuilder.create().uv(0, 64).cuboid(4.5f, -1.5f, 16, 3, 3, 1), ModelTransform.NONE);
		r.addChild("belly_gun", ModelPartBuilder.create().uv(0, 64).cuboid(-1.5f, 2, -6, 3, 2, 10), ModelTransform.NONE);
		r.addChild("stripe_l", ModelPartBuilder.create().uv(0, 64).cuboid(-17, -0.7f, 0, 12, 0.3f, 2), ModelTransform.NONE);
		r.addChild("stripe_r", ModelPartBuilder.create().uv(0, 64).cuboid(5, -0.7f, 0, 12, 0.3f, 2), ModelTransform.NONE);

		return TexturedModelData.of(data, 128, 128);
	}

	@Override
	public void setAngles(SkyShipEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
		root.render(matrices, vertices, light, overlay, color);
	}
}
