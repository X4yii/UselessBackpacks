package info.u_team.useful_backpacks.proxy;

import info.u_team.useful_backpacks.client.KeyHandler;
import info.u_team.useful_backpacks.slot.BackpackSlotManager;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy {

	@Override
	public void preinit(FMLPreInitializationEvent event) {
		super.preinit(event);
	}

	@Override
	public void init(FMLInitializationEvent event) {
		super.init(event);
		KeyHandler.init();
		BackpackSlotManager.onClientInit();
	}

	@Override
	public void postinit(FMLPostInitializationEvent event) {
		super.postinit(event);
	}

}
