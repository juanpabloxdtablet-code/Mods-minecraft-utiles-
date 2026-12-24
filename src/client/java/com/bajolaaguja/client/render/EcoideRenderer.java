package com.bajolaaguja.client.render;

import com.bajolaaguja.BajoLaAguja;
import com.bajolaaguja.client.model.EcoideModel;
import com.bajolaaguja.entity.EcoideEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.model.geom.ModelLayerLocation;

public class EcoideRenderer extends MobRenderer<EcoideEntity, EcoideModel> {
	public static final ModelLayerLocation CAPA = new ModelLayerLocation(BajoLaAguja.id("ecoide"), "main");
	private static final ResourceLocation TEXTURA = BajoLaAguja.id("textures/entity/ecoide.png");

	public EcoideRenderer(EntityRendererProvider.Context context) {
		super(context, new EcoideModel(context.bakeLayer(
			CAPA)), 0.5f);
	}

	@Override
	public ResourceLocation getTextureLocation(EcoideEntity entity) {
		return TEXTURA;
	}
}
