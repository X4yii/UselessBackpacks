package info.u_team.useful_backpacks.proxy;

import info.u_team.useful_backpacks.UsefulBackpacksMod;
import info.u_team.useful_backpacks.handler.UsefulBackPacksGuiHandler;
import info.u_team.useful_backpacks.init.UsefulBackPacksRecipes;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;

public class CommonProxy {

	public void preinit(FMLPreInitializationEvent event) {
	}

	public void init(FMLInitializationEvent event) {
		UsefulBackPacksRecipes.init();
		NetworkRegistry.INSTANCE.registerGuiHandler(UsefulBackpacksMod.getInstance(), new UsefulBackPacksGuiHandler());
	}

	public void postinit(FMLPostInitializationEvent event) {
	}

}
