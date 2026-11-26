package com.fuelcanister.client;

import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

@SideOnly(Side.CLIENT)
public final class TooltipHelper {

    private static final NumberFormat INTEGER_FORMAT = NumberFormat.getIntegerInstance(Locale.ROOT);
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private TooltipHelper() {
    }

    public static void appendShiftForInfo(ItemStack stack, List<String> tooltip) {
        tooltip.add(TextFormatting.GRAY + I18n.format("fuelcanister.shiftmoreinfo"));
    }

    public static String formatNumber(double value) {
        if (Math.rint(value) == value) {
            return INTEGER_FORMAT.format((long) value);
        }
        return DECIMAL_FORMAT.format(value);
    }
}
