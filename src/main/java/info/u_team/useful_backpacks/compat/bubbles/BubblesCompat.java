package info.u_team.useful_backpacks.compat.bubbles;

import net.minecraftforge.fml.common.Loader;

/**
 * Safe runtime detector for Bubbles (the modern Curios-like Baubles fork for 1.12.2).
 * Uses reflective class checks so legacy Baubles 1.5.2 / Baubles-LTS never triggers ClassNotFoundError.
 */
public final class BubblesCompat {

	private static Boolean available;

	private BubblesCompat() {
	}

	public static boolean isAvailable() {
		if (available != null) {
			return available;
		}
		if (!Loader.isModLoaded("baubles")) {
			available = Boolean.FALSE;
			return false;
		}
		try {
			Class.forName("baubles.api.IBaubleType", false, BubblesCompat.class.getClassLoader());
			Class.forName("baubles.common.init.BaubleTypes$Register", false, BubblesCompat.class.getClassLoader());
			available = Boolean.TRUE;
		} catch (Throwable ignored) {
			available = Boolean.FALSE;
		}
		return available;
	}

}
