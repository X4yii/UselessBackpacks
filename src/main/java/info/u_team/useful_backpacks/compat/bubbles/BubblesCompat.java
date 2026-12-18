package info.u_team.useful_backpacks.compat.bubbles;

import net.minecraftforge.fml.common.Loader;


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
