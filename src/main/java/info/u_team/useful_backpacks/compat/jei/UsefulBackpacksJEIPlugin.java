package info.u_team.useful_backpacks.compat.jei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nullable;

import info.u_team.useful_backpacks.enums.EnumBackPacks;
import info.u_team.useful_backpacks.gui.GuiBackPack;
import info.u_team.useful_backpacks.init.UsefulBackPacksItems;
import info.u_team.useful_backpacks.util.BackpackColorUtil;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.ISubtypeRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.gui.IAdvancedGuiHandler;
import mezz.jei.api.recipe.VanillaRecipeCategoryUid;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.NonNullList;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.CraftingHelper.ShapedPrimer;

@JEIPlugin
public class UsefulBackpacksJEIPlugin implements IModPlugin {

	@Override
	public void registerItemSubtypes(ISubtypeRegistry subtypeRegistry) {
		subtypeRegistry.registerSubtypeInterpreter(UsefulBackPacksItems.backpack, stack -> {
			final int meta = stack.getMetadata();
			if (UsefulBackPacksItems.backpack.hasColor(stack)) {
				return meta + ":" + Integer.toHexString(UsefulBackPacksItems.backpack.getColor(stack));
			}
			return meta + ":default";
		});
	}

	@Override
	public void register(IModRegistry registry) {
		registry.addAdvancedGuiHandlers(new IAdvancedGuiHandler<GuiBackPack>() {
			@Override
			public Class<GuiBackPack> getGuiContainerClass() {
				return GuiBackPack.class;
			}

			@Nullable
			@Override
			public List<Rectangle> getGuiExtraAreas(GuiBackPack guiContainer) {
				return Collections.emptyList();
			}

			@Nullable
			@Override
			public Object getIngredientUnderMouse(GuiBackPack guiContainer, int mouseX, int mouseY) {
				return null;
			}
		});

		registry.addRecipes(buildColoredJeiRecipes(), VanillaRecipeCategoryUid.CRAFTING);
	}

	private static List<IRecipe> buildColoredJeiRecipes() {
		final List<IRecipe> recipes = new ArrayList<>();

		for (final EnumDyeColor color : EnumDyeColor.values()) {
			final int rgb = BackpackColorUtil.getDyeRgb(color);
			final ItemStack wool = new ItemStack(Blocks.WOOL, 1, color.getMetadata());
			final ItemStack dye = new ItemStack(Items.DYE, 1, color.getDyeDamage());

			if (color != EnumDyeColor.WHITE) {
				final ItemStack smallOut = createColoredBackpack(EnumBackPacks.SMALL, rgb);
				final ShapedPrimer smallPrimer = CraftingHelper.parseShaped(
						"WLW", "LSL", "WLW",
						'W', wool,
						'L', "leather",
						'S', "string"
				);
				recipes.add(new ShapedRecipes("usefulbackpacks:small_colored", smallPrimer.width, smallPrimer.height, smallPrimer.input, smallOut));

				final ItemStack mediumOut = createColoredBackpack(EnumBackPacks.MEDIUM, rgb);
				final ShapedPrimer mediumPrimer = CraftingHelper.parseShaped(
						"WLW", "LBL", "WLW",
						'W', wool,
						'L', "leather",
						'B', new ItemStack(UsefulBackPacksItems.backpack, 1, EnumBackPacks.SMALL.getMetadata())
				);
				recipes.add(new ShapedRecipes("usefulbackpacks:medium_colored", mediumPrimer.width, mediumPrimer.height, mediumPrimer.input, mediumOut));

				final ItemStack largeOut = createColoredBackpack(EnumBackPacks.LARGE, rgb);
				final ShapedPrimer largePrimer = CraftingHelper.parseShaped(
						"WLW", "LBL", "WLW",
						'W', wool,
						'L', "leather",
						'B', new ItemStack(UsefulBackPacksItems.backpack, 1, EnumBackPacks.MEDIUM.getMetadata())
				);
				recipes.add(new ShapedRecipes("usefulbackpacks:large_colored", largePrimer.width, largePrimer.height, largePrimer.input, largeOut));
			}

			for (final EnumBackPacks type : EnumBackPacks.values()) {
				final ItemStack baseBackpack = new ItemStack(UsefulBackPacksItems.backpack, 1, type.getMetadata());
				final ItemStack dyedOut = createColoredBackpack(type, rgb);
				final NonNullList<Ingredient> inputs = NonNullList.create();
				inputs.add(Ingredient.fromStacks(baseBackpack));
				inputs.add(Ingredient.fromStacks(dye));
				recipes.add(new ShapelessRecipes("usefulbackpacks:dye", dyedOut, inputs));
			}
		}

		return recipes;
	}

	private static ItemStack createColoredBackpack(EnumBackPacks type, int rgb) {
		final ItemStack stack = new ItemStack(UsefulBackPacksItems.backpack, 1, type.getMetadata());
		UsefulBackPacksItems.backpack.setColor(stack, rgb);
		return stack;
	}

}
