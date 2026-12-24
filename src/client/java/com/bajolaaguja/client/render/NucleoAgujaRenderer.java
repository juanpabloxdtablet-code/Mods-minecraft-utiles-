package com.bajolaaguja.client.render;

import com.bajolaaguja.BajoLaAguja;
import com.bajolaaguja.block.entity.NucleoAgujaBlockEntity;
import com.bajolaaguja.client.Config;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;

/**
 * Modelo 3D propio (sin bloques vanilla) de la máquina sobre el Núcleo:
 * corona de cobre, engranaje giratorio, brazos articulados, cristal de eco
 * y aguja cónica que desciende con el progreso de perforación.
 */
public class NucleoAgujaRenderer implements BlockEntityRenderer<NucleoAgujaBlockEntity> {
	private static final ResourceLocation TEXTURA = BajoLaAguja.id("block/modelo_aguja");
	private static final RandomSource AZAR = RandomSource.create();

	// Paleta original: cobre, acero, cristal cian, avería roja
	private static final int COBRE = 0xFFB87333;
	private static final int COBRE_OSCURO = 0xFF7B4A22;
	private static final int ACERO = 0xFF8C99A6;
	private static final int ACERO_OSCURO = 0xFF4C5865;
	private static final int CRISTAL = 0xFF7FE9FF;
	private static final int CRISTAL_AVERIA = 0xFFFF5A4A;

	public NucleoAgujaRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public boolean shouldRender(NucleoAgujaBlockEntity be, Vec3 cameraPos) {
		return be.getLevel() != null
			&& cameraPos.distanceToSqr(be.getBlockPos().getX() + 0.5,
				be.getBlockPos().getY() + 0.5, be.getBlockPos().getZ() + 0.5) < 4096.0;
	}

	@Override
	public void render(NucleoAgujaBlockEntity be, float partialTick, PoseStack poseStack,
					   MultiBufferSource buffer, int light, int overlay) {
		long tiempo = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
		float t = tiempo + partialTick;
		boolean activa = be.getModo() == NucleoAgujaBlockEntity.Modo.ESCUCHANDO
			|| be.getModo() == NucleoAgujaBlockEntity.Modo.PERFORANDO;
		boolean averiada = be.getModo() == NucleoAgujaBlockEntity.Modo.AVERIADA;
		float progreso = be.getProgresoPerforacion() / 100.0f;
		int etapa = be.etapa();
		int pulso = (int) (Math.sin(t * 0.12f) * 18.0f);
		int luzCristal = Math.max(light, 0x00F000F0);

		VertexConsumer vc = buffer.getBuffer(RenderType.entitySolid(TEXTURA));

		poseStack.pushPose();
		poseStack.translate(0.5, 0.5, 0.5);
		if (averiada) {
			poseStack.translate(Math.sin(t * 0.9f) * 0.012f, 0.0, Math.cos(t * 0.7f) * 0.012f);
		}

		// 1. Corona base octogonal (4 esquinas + 4 tramos)
		box(vc, poseStack, -0.42f, 0.42f, -0.42f, -0.30f, 0.56f, -0.30f, COBRE_OSCURO, light, overlay);
		box(vc, poseStack,  0.30f, 0.42f, -0.42f,  0.42f, 0.56f, -0.30f, COBRE_OSCURO, light, overlay);
		box(vc, poseStack, -0.42f, 0.42f,  0.30f, -0.30f, 0.56f,  0.42f, COBRE_OSCURO, light, overlay);
		box(vc, poseStack,  0.30f, 0.42f,  0.30f,  0.42f, 0.56f,  0.42f, COBRE_OSCURO, light, overlay);
		box(vc, poseStack, -0.34f, 0.46f, -0.36f,  0.34f, 0.52f, -0.32f, COBRE, light, overlay);
		box(vc, poseStack, -0.34f, 0.46f,  0.32f,  0.34f, 0.52f,  0.36f, COBRE, light, overlay);
		box(vc, poseStack, -0.36f, 0.46f, -0.34f, -0.32f, 0.52f,  0.34f, COBRE, light, overlay);
		box(vc, poseStack,  0.32f, 0.46f, -0.34f,  0.36f, 0.52f,  0.34f, COBRE, light, overlay);

		// 2. Engranaje giratorio (dientes radiales) sobre la corona
		poseStack.pushPose();
		poseStack.translate(0.0f, 0.62f, 0.0f);
		poseStack.mulPose(new Quaternionf(new AxisAngle4f(activa ? t * 0.035f : 0.0f, 0.0f, 1.0f, 0.0f)));
		box(vc, poseStack, -0.26f, -0.05f, -0.26f, 0.26f, 0.05f, 0.26f, ACERO_OSCURO, light, overlay);
		for (int i = 0; i < 8; i++) {
			poseStack.pushPose();
			poseStack.mulPose(new Quaternionf(new AxisAngle4f(i * (float) (Math.PI / 4.0), 0.0f, 1.0f, 0.0f)));
			box(vc, poseStack, -0.045f, -0.04f, 0.24f, 0.045f, 0.04f, 0.34f, ACERO, light, overlay);
			poseStack.popPose();
		}
		poseStack.popPose();

		// 3. Brazos articulados: aparecen con la etapa 2/3 y se abren al perforar
		int brazos = etapa >= 3 ? 4 : (etapa == 2 ? 2 : 0);
		float apertura = activa ? 0.18f + (float) Math.sin(t * 0.08f) * 0.05f : 0.06f;
		for (int i = 0; i < brazos; i++) {
			poseStack.pushPose();
			poseStack.mulPose(new Quaternionf(new AxisAngle4f(
				i * (float) (Math.PI / 2.0), 0.0f, 1.0f, 0.0f)));
			poseStack.translate(0.0f, 0.72f, 0.28f + apertura);
			poseStack.mulPose(new Quaternionf(new AxisAngle4f(
				activa ? -0.45f : -0.15f, 1.0f, 0.0f, 0.0f)));
			box(vc, poseStack, -0.05f, -0.05f, -0.04f, 0.05f, 0.05f, 0.34f, COBRE, light, overlay);
			box(vc, poseStack, -0.03f, -0.03f, 0.30f, 0.03f, 0.03f, 0.40f, CRISTAL, luzCristal, overlay);
			poseStack.popPose();
		}

		// 4. Cristal de eco en lo alto: late con la máquina
		int colorCristal = averiada ? CRISTAL_AVERIA
			: tint(CRISTAL, activa ? pulso : -24);
		poseStack.pushPose();
		poseStack.translate(0.0f, 0.86f, 0.0f);
		piramide(vc, poseStack, 0.13f, 0.24f, colorCristal, luzCristal, overlay);
		piramideInvertida(vc, poseStack, 0.13f, 0.10f, colorCristal, luzCristal, overlay);
		poseStack.popPose();

		// 5. Aguja cónica que desciende con el progreso (y se retrae apagada)
		float descenso = be.getModo() == NucleoAgujaBlockEntity.Modo.APAGADA
			? 0.0f : progreso * 1.15f;
		float vibracion = activa ? (float) Math.sin(t * 0.45f) * 0.008f : 0.0f;
		poseStack.pushPose();
		poseStack.translate(vibracion, 0.44f - descenso, vibracion);
		// Vástago superior
		box(vc, poseStack, -0.09f, 0.0f, -0.09f, 0.09f, 0.34f, 0.09f, ACERO, light, overlay);
		// Collar de la aguja
		box(vc, poseStack, -0.13f, -0.04f, -0.13f, 0.13f, 0.04f, 0.13f, COBRE, light, overlay);
		// Cuerpo cónico hasta la punta (por debajo del bloque al perforar)
		cono(vc, poseStack, 0.11f, 0.78f, tint(ACERO, activa ? pulso / 2 : -10),
			tint(COBRE, activa ? pulso / 3 : 0), light, overlay);
		poseStack.popPose();

		poseStack.popPose();

		// Partículas de resonancia (solo si el jugador no ha reducido efectos)
		if (activa && !Config.get().reducirEfectos && Config.get().particulasAmbiente
			&& be.getLevel() instanceof net.minecraft.client.multiplayer.ClientLevel cl
			&& tiempo % 20 == 0 && AZAR.nextFloat() < 0.5f) {
			var pos = be.getBlockPos();
			cl.addParticle(be.getModo() == NucleoAgujaBlockEntity.Modo.PERFORANDO
					? ParticleTypes.CRIT : ParticleTypes.ELECTRIC_SPARK,
				pos.getX() + 0.5 + (AZAR.nextDouble() - 0.5) * 0.6,
				pos.getY() + 1.05,
				pos.getZ() + 0.5 + (AZAR.nextDouble() - 0.5) * 0.6,
				0.0, 0.05, 0.0);
		}
	}

	private static int tint(int argb, int delta) {
		int a = argb & 0xFF000000;
		int r = Math.max(0, Math.min(255, ((argb >> 16) & 0xFF) + delta));
		int g = Math.max(0, Math.min(255, ((argb >> 8) & 0xFF) + delta));
		int b = Math.max(0, Math.min(255, (argb & 0xFF) + delta));
		return a | (r << 16) | (g << 8) | b;
	}

	private static void vertice(VertexConsumer vc, PoseStack pose, float x, float y, float z,
								int color, float u, float v, int light, int overlay,
								float nx, float ny, float nz) {
		vc.addVertex(pose.last(), x, y, z)
			.setColor(color)
			.setUv(u, v)
			.setOverlay(overlay)
			.setLight(light)
			.setNormal(pose.last(), nx, ny, nz);
	}

	private static void quad(VertexConsumer vc, PoseStack pose,
							 float[] a, float[] b, float[] c, float[] d,
							 int color, int light, int overlay) {
		float nx = (b[1] - a[1]) * (c[2] - a[2]) - (b[2] - a[2]) * (c[1] - a[1]);
		float ny = (b[2] - a[2]) * (c[0] - a[0]) - (b[0] - a[0]) * (c[2] - a[2]);
		float nz = (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]);
		float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
		if (len > 0.0001f) { nx /= len; ny /= len; nz /= len; }
		vertice(vc, pose, a[0], a[1], a[2], color, 0, 0, light, overlay, nx, ny, nz);
		vertice(vc, pose, b[0], b[1], b[2], color, 1, 0, light, overlay, nx, ny, nz);
		vertice(vc, pose, c[0], c[1], c[2], color, 1, 1, light, overlay, nx, ny, nz);
		vertice(vc, pose, d[0], d[1], d[2], color, 0, 1, light, overlay, nx, ny, nz);
	}

	private static void box(VertexConsumer vc, PoseStack pose,
							float x0, float y0, float z0, float x1, float y1, float z1,
							int color, int light, int overlay) {
		quad(vc, pose, new float[]{x0,y1,z0}, new float[]{x0,y1,z1}, new float[]{x1,y1,z1}, new float[]{x1,y1,z0}, color, light, overlay);
		quad(vc, pose, new float[]{x0,y0,z0}, new float[]{x1,y0,z0}, new float[]{x1,y0,z1}, new float[]{x0,y0,z1}, color, light, overlay);
		quad(vc, pose, new float[]{x0,y0,z1}, new float[]{x1,y0,z1}, new float[]{x1,y1,z1}, new float[]{x0,y1,z1}, color, light, overlay);
		quad(vc, pose, new float[]{x1,y0,z0}, new float[]{x0,y0,z0}, new float[]{x0,y1,z0}, new float[]{x1,y1,z0}, color, light, overlay);
		quad(vc, pose, new float[]{x1,y0,z1}, new float[]{x1,y0,z0}, new float[]{x1,y1,z0}, new float[]{x1,y1,z1}, color, light, overlay);
		quad(vc, pose, new float[]{x0,y0,z0}, new float[]{x0,y0,z1}, new float[]{x0,y1,z1}, new float[]{x0,y1,z0}, color, light, overlay);
	}

	/** Pirámide apuntando hacia +Y (cristal superior). */
	private static void piramide(VertexConsumer vc, PoseStack pose,
								 float r, float h, int color, int light, int overlay) {
		float[] p = { 0, h, 0 };
		quad(vc, pose, new float[]{-r,0,-r}, new float[]{-r,0,r}, p, p, color, light, overlay);
		quad(vc, pose, new float[]{r,0,r}, new float[]{r,0,-r}, p, p, color, light, overlay);
		quad(vc, pose, new float[]{r,0,-r}, new float[]{-r,0,-r}, p, p, color, light, overlay);
		quad(vc, pose, new float[]{-r,0,r}, new float[]{r,0,r}, p, p, color, light, overlay);
	}

	private static void piramideInvertida(VertexConsumer vc, PoseStack pose,
										  float r, float h, int color, int light, int overlay) {
		float[] p = { 0, -h, 0 };
		quad(vc, pose, new float[]{-r,0,r}, new float[]{-r,0,-r}, p, p, color, light, overlay);
		quad(vc, pose, new float[]{r,0,-r}, new float[]{r,0,r}, p, p, color, light, overlay);
		quad(vc, pose, new float[]{-r,0,-r}, new float[]{r,0,-r}, p, p, color, light, overlay);
		quad(vc, pose, new float[]{r,0,r}, new float[]{-r,0,r}, p, p, color, light, overlay);
	}

	/** Aguja cónica octogonal: base metálica y punta de cobre. */
	private static void cono(VertexConsumer vc, PoseStack pose,
							 float r, float h, int cuerpo, int punta, int light, int overlay) {
		int lados = 8;
		float rPunta = 0.012f;
		for (int i = 0; i < lados; i++) {
			float a0 = i * (float) (Math.PI * 2.0 / lados);
			float a1 = (i + 1) * (float) (Math.PI * 2.0 / lados);
			float x0 = (float) Math.cos(a0) * r, z0 = (float) Math.sin(a0) * r;
			float x1 = (float) Math.cos(a1) * r, z1 = (float) Math.sin(a1) * r;
			float px0 = (float) Math.cos(a0) * rPunta, pz0 = (float) Math.sin(a0) * rPunta;
			float px1 = (float) Math.cos(a1) * rPunta, pz1 = (float) Math.sin(a1) * rPunta;
			float ySplit = -h * 0.72f;
			float rSplit = r * 0.28f;
			float sx0 = (float) Math.cos(a0) * rSplit, sz0 = (float) Math.sin(a0) * rSplit;
			float sx1 = (float) Math.cos(a1) * rSplit, sz1 = (float) Math.sin(a1) * rSplit;
			quad(vc, pose, new float[]{x1,0,z1}, new float[]{x0,0,z0},
				new float[]{sx0,ySplit,sz0}, new float[]{sx1,ySplit,sz1}, cuerpo, light, overlay);
			quad(vc, pose, new float[]{sx1,ySplit,sz1}, new float[]{sx0,ySplit,sz0},
				new float[]{px0,-h,pz0}, new float[]{px1,-h,pz1}, punta, light, overlay);
		}
	}
}
