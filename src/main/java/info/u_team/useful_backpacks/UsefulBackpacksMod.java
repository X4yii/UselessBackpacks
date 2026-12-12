package info.u_team.useful_backpacks;

import static info.u_team.useful_backpacks.UsefulBackPacksConstants.*;

import info.u_team.useful_backpacks.compat.baubles.LegacyBaublesSlotProvider;
import info.u_team.useful_backpacks.compat.bubbles.BubblesSlotProvider;
import info.u_team.useful_backpacks.proxy.CommonProxy;
import info.u_team.useful_backpacks.slot.BackpackSlotManager;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLConstructionEvent;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = MODID, name = NAME, version = VERSION, acceptedMinecraftVersions = MCVERSION, dependencies = DEPENDENCIES)
public class UsefulBackpacksMod {

	@Instance(MODID)
	private static UsefulBackpacksMod instance;

	public static UsefulBackpacksMod getInstance() {
		return instance;
	}

	@SidedProxy(serverSide = COMMONPROXY, clientSide = CLIENTPROXY)
	private static CommonProxy proxy;

	@EventHandler
	public void construction(FMLConstructionEvent event) {
		BackpackSlotManager.registerProvider(new BubblesSlotProvider());
		BackpackSlotManager.registerProvider(new LegacyBaublesSlotProvider());
		BackpackSlotManager.onConstruction();
	}

	@EventHandler
	public void preinit(FMLPreInitializationEvent event) {
		proxy.preinit(event);
	}

	@EventHandler
	public void init(FMLInitializationEvent event) {
		proxy.init(event);
	}

	@EventHandler
	public void postinit(FMLPostInitializationEvent event) {
		proxy.postinit(event);
	}

}
