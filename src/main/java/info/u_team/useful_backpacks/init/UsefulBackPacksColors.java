package info.u_team.useful_backpacks.init;

import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = UsefulBackPacksConstants.MODID, value = Side.CLIENT)
public final class UsefulBackPacksColors {

	@SubscribeEvent
	public static void onRegisterItemColors(ColorHandlerEvent.Item event) {
		event.getItemColors().registerItemColorHandler(
				(stack, tintIndex) -> UsefulBackPacksItems.backpack.getColor(stack),
				UsefulBackPacksItems.backpack
		);
	}

	private UsefulBackPacksColors() {
	}

}
