package info.u_team.useful_backpacks.client;

import org.lwjgl.input.Keyboard;

import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import info.u_team.useful_backpacks.network.PacketHandler;
import info.u_team.useful_backpacks.network.PacketOpenBackpack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = UsefulBackPacksConstants.MODID, value = Side.CLIENT)
public final class KeyHandler {

	public static final KeyBinding KEY_OPEN_BACKPACK = new KeyBinding(
			"key.usefulbackpacks.open",
			Keyboard.KEY_F4,
			"key.categories.usefulbackpacks"
	);

	public static void init() {
		ClientRegistry.registerKeyBinding(KEY_OPEN_BACKPACK);
	}

	@SubscribeEvent
	public static void onKeyInput(InputEvent.KeyInputEvent event) {
		final Minecraft mc = Minecraft.getMinecraft();
		if (mc.player != null && mc.currentScreen == null && KEY_OPEN_BACKPACK.isPressed()) {
			PacketHandler.INSTANCE.sendToServer(new PacketOpenBackpack());
		}
	}

	private KeyHandler() {
	}

}
