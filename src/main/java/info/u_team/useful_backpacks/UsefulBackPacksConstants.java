package info.u_team.useful_backpacks;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class UsefulBackPacksConstants {

	public static final String MODID = "usefulbackpacks";
	public static final String NAME = "uselessbackpack";
	public static final String VERSION = "2.0.0";
	public static final String MCVERSION = "[1.12.2]";
	public static final String DEPENDENCIES = "required-after:forge@[14.23.5.2847,);after:baubles;after:jei;after:bogosorter;after:inventorytweaks;";

	public static final String COMMONPROXY = "info.u_team.useful_backpacks.proxy.CommonProxy";
	public static final String CLIENTPROXY = "info.u_team.useful_backpacks.proxy.ClientProxy";

	public static final Logger LOGGER = LogManager.getLogger(NAME);

	private UsefulBackPacksConstants() {
	}

}
