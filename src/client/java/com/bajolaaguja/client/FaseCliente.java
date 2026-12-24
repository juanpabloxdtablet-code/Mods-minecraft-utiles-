package com.bajolaaguja.client;

/** Estado de fase sincronizado desde el servidor para efectos visuales y narrativos. */
public final class FaseCliente {
	public static int fase = 0;
	public static int vigiasDerrotados = 0;

	private FaseCliente() { }

	public static void aplicar(int nuevaFase, int vigias) {
		fase = Math.max(0, Math.min(4, nuevaFase));
		vigiasDerrotados = Math.max(0, vigias);
	}

	public static void reiniciar() {
		fase = 0;
		vigiasDerrotados = 0;
	}

	/** Colores de cielo y niebla por fase (ARGB). */
	public static int colorCielo() {
		return switch (fase) {
			case 1 -> 0xFF8FA7C0;
			case 2 -> 0xFF735F8E;
			case 3 -> 0xFF5B3B6E;
			case 4 -> 0xFF2E1248;
			default -> 0xFFFFFFFF;
		};
	}

	public static int colorNiebla() {
		return switch (fase) {
			case 1 -> 0xFF8AA2BC;
			case 2 -> 0xFF4E3E6E;
			case 3 -> 0xFF3C2356;
			case 4 -> 0xFF1B0B2E;
			default -> 0xFFFFFFFF;
		};
	}
}
