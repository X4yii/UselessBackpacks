package info.u_team.useful_backpacks.proxy;

import info.u_team.useful_backpacks.UsefulBackpacksMod;
import info.u_team.useful_backpacks.capability.BackpackSlotHandler;
import info.u_team.useful_backpacks.compat.bogosorter.BogoSorterCompat;
import info.u_team.useful_backpacks.handler.UsefulBackPacksGuiHandler;
import info.u_team.useful_backpacks.network.PacketHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;

public class CommonProxy {

	public void preinit(FMLPreInitializationEvent event) {
		BackpackSlotHandler.register();
		PacketHandler.init();
	}

	public void init(FMLInitializationEvent event) {
		NetworkRegistry.INSTANCE.registerGuiHandler(UsefulBackpacksMod.getInstance(), new UsefulBackPacksGuiHandler());
		BogoSorterCompat.init();
	}

	public void postinit(FMLPostInitializationEvent event) {
	}

}
