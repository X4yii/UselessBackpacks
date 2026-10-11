package info.u_team.useful_backpacks.util;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public final class BackpackColorUtil {

	public static final int DEFAULT_COLOR = 0x816040;

	private static final String[] WOOL_ORE_NAMES = {
			"woolWhite",
			"woolOrange",
			"woolMagenta",
			"woolLightBlue",
			"woolYellow",
			"woolLime",
			"woolPink",
			"woolGray",
			"woolLightGray",
			"woolCyan",
			"woolPurple",
			"woolBlue",
			"woolBrown",
			"woolGreen",
			"woolRed",
			"woolBlack"
	};

	private BackpackColorUtil() {
	}

	public static int getDyeRgb(EnumDyeColor color) {
		if (color == null) {
			return DEFAULT_COLOR;
		}
		final float[] rgb = color.getColorComponentValues();
		final int r = Math.min(255, Math.max(0, Math.round(rgb[0] * 255.0F)));
		final int g = Math.min(255, Math.max(0, Math.round(rgb[1] * 255.0F)));
		final int b = Math.min(255, Math.max(0, Math.round(rgb[2] * 255.0F)));
		return (r << 16) | (g << 8) | b;
	}

	@Nullable
	public static EnumDyeColor detectWoolColor(ItemStack stack) {
		if (stack.isEmpty()) {
			return null;
		}
		if (Block.getBlockFromItem(stack.getItem()) == Blocks.WOOL) {
			return EnumDyeColor.byMetadata(stack.getMetadata());
		}
		for (final int oreId : OreDictionary.getOreIDs(stack)) {
			final String oreName = OreDictionary.getOreName(oreId);
			for (int i = 0; i < WOOL_ORE_NAMES.length; i++) {
				if (WOOL_ORE_NAMES[i].equals(oreName)) {
					return EnumDyeColor.byMetadata(i);
				}
			}
		}
		return null;
	}

	public static int mixColors(Integer baseColor, List<float[]> addedRgbComponents) {
		int sumR = 0;
		int sumG = 0;
		int sumB = 0;
		int maxBrightnessSum = 0;
		int count = 0;

		if (baseColor != null) {
			final int r = (baseColor >> 16) & 255;
			final int g = (baseColor >> 8) & 255;
			final int b = baseColor & 255;
			maxBrightnessSum += Math.max(r, Math.max(g, b));
			sumR += r;
			sumG += g;
			sumB += b;
			count++;
		}

		if (addedRgbComponents != null) {
			for (final float[] rgb : addedRgbComponents) {
				if (rgb == null || rgb.length < 3) {
					continue;
				}
				final int r = Math.min(255, Math.max(0, Math.round(rgb[0] * 255.0F)));
				final int g = Math.min(255, Math.max(0, Math.round(rgb[1] * 255.0F)));
				final int b = Math.min(255, Math.max(0, Math.round(rgb[2] * 255.0F)));
				maxBrightnessSum += Math.max(r, Math.max(g, b));
				sumR += r;
				sumG += g;
				sumB += b;
				count++;
			}
		}

		if (count == 0) {
			return DEFAULT_COLOR;
		}

		int avgR = Math.round((float) sumR / (float) count);
		int avgG = Math.round((float) sumG / (float) count);
		int avgB = Math.round((float) sumB / (float) count);
		final float avgMax = (float) maxBrightnessSum / (float) count;
		final float currentMax = Math.max(avgR, Math.max(avgG, avgB));

		if (currentMax > 0.0F) {
			avgR = Math.min(255, Math.round(avgR * avgMax / currentMax));
			avgG = Math.min(255, Math.round(avgG * avgMax / currentMax));
			avgB = Math.min(255, Math.round(avgB * avgMax / currentMax));
		}

		return (avgR << 16) | (avgG << 8) | avgB;
	}

	public static boolean areAllWhite(List<EnumDyeColor> colors) {
		if (colors == null || colors.isEmpty()) {
			return true;
		}
		for (final EnumDyeColor color : colors) {
			if (color != EnumDyeColor.WHITE) {
				return false;
			}
		}
		return true;
	}

}
