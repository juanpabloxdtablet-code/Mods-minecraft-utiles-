package com.bajolaaguja.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Opciones locales de accesibilidad/rendimiento para reducir efectos sin shaders. */
public class Config {
	public boolean reducirEfectos = false;
	public boolean nieblaPorFase = true;
	public boolean cieloPorFase = true;
	public boolean particulasAmbiente = true;
	public boolean overlayNarrativo = true;
	public float intensidad = 1.0f;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Config instancia;

	public static Config get() {
		if (instancia == null) instancia = cargar();
		return instancia;
	}

	public static Config cargar() {
		Path ruta = FabricLoader.getInstance().getConfigDir().resolve("bajolaaguja.json");
		Config cfg = new Config();
		try {
			if (Files.exists(ruta)) {
				Config leida = GSON.fromJson(Files.readString(ruta), Config.class);
				if (leida != null) cfg = leida;
			} else {
				Files.createDirectories(ruta.getParent());
				Files.writeString(ruta, GSON.toJson(cfg));
			}
		} catch (IOException e) {
			LoggerFactory.getLogger("bajolaaguja-client").warn("No se pudo leer config/bajolaaguja.json", e);
		}
		instancia = cfg;
		return cfg;
	}

	public void guardar() {
		Path ruta = FabricLoader.getInstance().getConfigDir().resolve("bajolaaguja.json");
		try {
			Files.createDirectories(ruta.getParent());
			Files.writeString(ruta, GSON.toJson(this));
		} catch (IOException e) {
			LoggerFactory.getLogger("bajolaaguja-client").warn("No se pudo guardar config/bajolaaguja.json", e);
		}
	}
}
