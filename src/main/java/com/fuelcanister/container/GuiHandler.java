package com.fuelcanister.container;

import com.fuelcanister.client.GuiFuelCanister;
import com.fuelcanister.item.FuelCanisterItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {

    public static final int GUI_FUEL_CANISTER = 0;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == GUI_FUEL_CANISTER) {
            ItemStack canister = findCanister(player, x);
            return canister.isEmpty() ? null : new ContainerFuelCanister(player.inventory, canister);
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == GUI_FUEL_CANISTER) {
            ItemStack canister = findCanister(player, x);
            return canister.isEmpty()
                    ? null
                    : new GuiFuelCanister(player.inventory, new ContainerFuelCanister(player.inventory, canister));
        }
        return null;
    }

    /** {@code handIndex} 0 = main hand, 1 = off hand (passed through the GUI x coordinate). */
    private static ItemStack findCanister(EntityPlayer player, int handIndex) {
        ItemStack stack = player.getHeldItem(handIndex == 1 ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND);
        if (!stack.isEmpty() && stack.getItem() instanceof FuelCanisterItem) {
            return stack;
        }
        return ItemStack.EMPTY;
    }
}
