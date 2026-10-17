package info.u_team.useful_backpacks.config;

import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = UsefulBackPacksConstants.MODID)
public final class ConfigSyncHandler {

	@SubscribeEvent
	public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
		if (UsefulBackPacksConstants.MODID.equals(event.getModID())) {
			ConfigManager.sync(UsefulBackPacksConstants.MODID, Config.Type.INSTANCE);
			UselessBackpacksConfig.invalidateCaches();
		}
	}

	private ConfigSyncHandler() {
	}

}
