package info.u_team.useful_backpacks.init;

import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import info.u_team.useful_backpacks.crafting.RecipesBackPackDyes;
import info.u_team.useful_backpacks.crafting.RecipesCopyBackPack;
import info.u_team.useful_backpacks.crafting.RecipesSmallBackPack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = UsefulBackPacksConstants.MODID)
public final class UsefulBackPacksRecipes {

	@SubscribeEvent
	public static void onRegisterRecipes(RegistryEvent.Register<IRecipe> event) {
		event.getRegistry().registerAll(
				withName("recipespackpackdyes", new RecipesBackPackDyes()),
				withName("backpack_small", new RecipesSmallBackPack()),
				withName("backpack_medium", new RecipesCopyBackPack(false)),
				withName("backpack_large", new RecipesCopyBackPack(true))
		);
	}

	private static IRecipe withName(String name, IRecipe recipe) {
		return recipe.setRegistryName(new ResourceLocation(UsefulBackPacksConstants.MODID, name));
	}

	private UsefulBackPacksRecipes() {
	}

}
