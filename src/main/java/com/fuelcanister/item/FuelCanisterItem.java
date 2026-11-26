package com.fuelcanister.item;

import com.fuelcanister.FuelCanisterMod;
import com.fuelcanister.Reference;
import com.fuelcanister.client.TooltipHelper;
import com.fuelcanister.container.GuiHandler;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class FuelCanisterItem extends Item {

    /** Maximum fuel the canister can hold, in furnace ticks. */
    public static final int MAX_FUEL = 10000000;
    /** One furnace "use" (one smelted item) consumes this many ticks from the canister. */
    public static final int MINIMUM_TICKS_CONSUMED = 200;

    public static final String NBT_FUEL_LEVEL = "FuelCanisterFuelLevel";

    public FuelCanisterItem() {
        setRegistryName(Reference.MOD_ID, "fuel_canister");
        setTranslationKey(Reference.MOD_ID + ".fuel_canister");
        setCreativeTab(CreativeTabs.MISC);
        setMaxStackSize(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack heldStack = player.getHeldItem(hand);
        if (!world.isRemote) {
            player.openGui(FuelCanisterMod.INSTANCE, GuiHandler.GUI_FUEL_CANISTER, world, hand == EnumHand.MAIN_HAND ? 0 : 1, 0, 0);
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, heldStack);
    }

    @Override
    public int getItemBurnTime(ItemStack itemStack) {
        return getFuelLevel(itemStack) >= MINIMUM_TICKS_CONSUMED ? MINIMUM_TICKS_CONSUMED : 0;
    }

    @Override
    public boolean hasContainerItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getContainerItem(ItemStack itemStack) {
        ItemStack copy = new ItemStack(this);
        NBTTagCompound tag = itemStack.getTagCompound();
        if (tag != null) {
            copy.setTagCompound(tag.copy());
        }
        decrementFuel(copy);
        return copy;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        super.addInformation(stack, worldIn, tooltip, flagIn);
        int fuelLevel = getFuelLevel(stack);
        if (GuiScreen.isShiftKeyDown()) {
            tooltip.add(TextFormatting.DARK_RED + I18n.format(
                    "fuelcanister.amount.ticks",
                    TooltipHelper.formatNumber(fuelLevel)
            ));
        } else {
            tooltip.add(TextFormatting.DARK_RED + I18n.format(
                    "fuelcanister.amount.items",
                    TooltipHelper.formatNumber(fuelLevel / (double) MINIMUM_TICKS_CONSUMED)
            ));
            TooltipHelper.appendShiftForInfo(stack, tooltip);
        }
    }

    public static int getFuelLevel(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        return tag == null ? 0 : tag.getInteger(NBT_FUEL_LEVEL);
    }

    public static void setFuelLevel(ItemStack stack, int fuelLevel) {
        getOrCreateTag(stack).setInteger(NBT_FUEL_LEVEL, Math.max(0, Math.min(MAX_FUEL, fuelLevel)));
    }

    public static void decrementFuel(ItemStack stack) {
        setFuelLevel(stack, getFuelLevel(stack) - MINIMUM_TICKS_CONSUMED);
    }

    /**
     * Moves as many items as fit from {@code fuelStack} into the canister. The stack is shrunk by
     * the number of items consumed; anything that does not fit is left in the stack.
     */
    public static void incrementFuel(ItemStack canister, ItemStack fuelStack) {
        int fuelPerPiece = FuelBurnHelper.getBurnTime(fuelStack);
        if (fuelPerPiece <= 0) {
            return;
        }

        int currentFuel = getFuelLevel(canister);
        int totalAddedFuel = 0;

        while (!fuelStack.isEmpty() && (long) currentFuel + totalAddedFuel + fuelPerPiece <= MAX_FUEL) {
            totalAddedFuel += fuelPerPiece;
            fuelStack.shrink(1);
        }

        if (totalAddedFuel <= 0) {
            return;
        }

        setFuelLevel(canister, currentFuel + totalAddedFuel);
    }

    private static NBTTagCompound getOrCreateTag(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        return tag;
    }
}
