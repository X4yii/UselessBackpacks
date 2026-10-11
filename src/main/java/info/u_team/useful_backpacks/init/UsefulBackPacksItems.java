package info.u_team.useful_backpacks.init;

import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import info.u_team.useful_backpacks.enums.EnumBackPacks;
import info.u_team.useful_backpacks.item.ItemBackPack;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod.EventBusSubscriber(modid = UsefulBackPacksConstants.MODID)
public final class UsefulBackPacksItems {

	public static final ItemBackPack backpack = new ItemBackPack("backpack");

	@SubscribeEvent
	public static void onRegisterItems(RegistryEvent.Register<Item> event) {
		event.getRegistry().register(backpack);
	}

	@SideOnly(Side.CLIENT)
	@SubscribeEvent
	public static void onRegisterModels(ModelRegistryEvent event) {
		for (final EnumBackPacks type : EnumBackPacks.values()) {
			final ResourceLocation location = new ResourceLocation(UsefulBackPacksConstants.MODID, "backpack_" + type.getName());
			ModelLoader.setCustomModelResourceLocation(backpack, type.getMetadata(), new ModelResourceLocation(location, "inventory"));
		}
	}

	private UsefulBackPacksItems() {
	}

}
