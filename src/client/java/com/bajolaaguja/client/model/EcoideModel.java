package com.bajolaaguja.client.model;

import com.bajolaaguja.entity.EcoideEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Modelo propio del Ecoide: cuerpo de cristal flotante con núcleo y apéndices oscilantes. */
public class EcoideModel extends EntityModel<EcoideEntity> {
	private final ModelPart root;
	private final ModelPart cuerpo;
	private final ModelPart nucleo;
	private final ModelPart brazoIzq;
	private final ModelPart brazoDer;

	public EcoideModel(ModelPart root) {
		this.root = root;
		this.cuerpo = root.getChild("cuerpo");
		this.nucleo = cuerpo.getChild("nucleo");
		this.brazoIzq = cuerpo.getChild("brazo_izq");
		this.brazoDer = cuerpo.getChild("brazo_der");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition r = mesh.getRoot();
		PartDefinition cuerpo = r.addOrReplaceChild("cuerpo",
			CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5.0f, -7.0f, -4.0f, 10.0f, 14.0f, 8.0f)
				.texOffs(0, 22).addBox(-3.0f, -9.0f, -3.0f, 6.0f, 3.0f, 6.0f),
			PartPose.offset(0.0f, 15.0f, 0.0f));
		cuerpo.addOrReplaceChild("nucleo",
			CubeListBuilder.create().texOffs(32, 0).addBox(-2.5f, -2.5f, -4.2f, 5.0f, 5.0f, 1.0f),
			PartPose.offset(0.0f, -2.0f, 0.0f));
		cuerpo.addOrReplaceChild("brazo_izq",
			CubeListBuilder.create().texOffs(0, 32).addBox(2.0f, -5.0f, -1.5f, 5.0f, 10.0f, 3.0f),
			PartPose.offset(-5.0f, -1.0f, 0.0f));
		cuerpo.addOrReplaceChild("brazo_der",
			CubeListBuilder.create().texOffs(0, 32).addBox(-7.0f, -5.0f, -1.5f, 5.0f, 10.0f, 3.0f),
			PartPose.offset(5.0f, -1.0f, 0.0f));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(EcoideEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		float t = ageInTicks * (0.08f + e.getCargaResonante() * 0.015f);
		this.cuerpo.y = 15.0f + net.minecraft.util.Mth.sin(t) * 0.8f;
		this.cuerpo.yRot = net.minecraft.util.Mth.sin(t * 0.7f) * 0.12f;
		this.brazoIzq.zRot = 0.35f + net.minecraft.util.Mth.sin(t * 1.3f) * 0.35f;
		this.brazoDer.zRot = -0.35f - net.minecraft.util.Mth.sin(t * 1.3f) * 0.35f;
		this.nucleo.y = -2.0f + net.minecraft.util.Mth.cos(t * 2.0f) * 0.4f;
	}

	@Override
	public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
		this.root.render(pose, buffer, packedLight, packedOverlay, color);
	}
}
