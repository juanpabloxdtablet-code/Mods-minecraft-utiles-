package com.bajolaaguja.client.render;

import com.bajolaaguja.BajoLaAguja;
import com.bajolaaguja.entity.VigiaAgujaEntity;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class VigiaAgujaRenderer extends MobRenderer<VigiaAgujaEntity, ZombieModel<VigiaAgujaEntity>> {
	private static final ResourceLocation TEXTURA = BajoLaAguja.id("textures/entity/vigia_aguja.png");

	public VigiaAgujaRenderer(EntityRendererProvider.Context context) {
		super(context, new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.6f);
	}

	@Override
	public ResourceLocation getTextureLocation(VigiaAgujaEntity entity) {
		return TEXTURA;
	}
}
