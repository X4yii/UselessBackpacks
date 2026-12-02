package info.u_team.useful_backpacks.compat.bogosorter;

import net.minecraftforge.fml.common.Loader;

public final class BogoSorterCompat {

	public static final String MODID = "bogosorter";

	public static void init() {
		if (Loader.isModLoaded(MODID)) {
			BogoSorterCompatImpl.register();
		}
	}

	private BogoSorterCompat() {
	}

}
