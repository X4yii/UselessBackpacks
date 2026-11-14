package info.u_team.useful_backpacks.network;

import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class PacketHandler {

	public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(UsefulBackPacksConstants.MODID);

	private static int nextId = 0;

	public static void init() {
		INSTANCE.registerMessage(PacketOpenBackpack.Handler.class, PacketOpenBackpack.class, nextId++, Side.SERVER);
		INSTANCE.registerMessage(PacketSyncBackpackSlot.Handler.class, PacketSyncBackpackSlot.class, nextId++, Side.CLIENT);
		INSTANCE.registerMessage(PacketInteractBackpackSlot.Handler.class, PacketInteractBackpackSlot.class, nextId++, Side.SERVER);
	}

	private PacketHandler() {
	}

}
