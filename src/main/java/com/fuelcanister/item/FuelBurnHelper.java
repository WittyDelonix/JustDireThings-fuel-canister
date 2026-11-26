package com.fuelcanister.item;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;

public final class FuelBurnHelper {

    private FuelBurnHelper() {
    }

    /** Furnace burn time of the stack (one item), in ticks. Respects other mods' fuel values. */
    public static int getBurnTime(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        return TileEntityFurnace.getItemBurnTime(stack);
    }

    public static boolean hasContainerRemainder(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem().hasContainerItem(stack);
    }

    /** Items that can never be put into a canister, regardless of burn time. */
    public static boolean isDenied(Item item) {
        return item == Items.LAVA_BUCKET;
    }
}
